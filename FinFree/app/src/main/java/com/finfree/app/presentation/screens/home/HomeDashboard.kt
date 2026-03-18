package com.finfree.app.presentation.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import com.finfree.app.data.local.dao.ExpenseDao
import com.finfree.app.data.local.entity.ExpenseEntity
import com.finfree.app.data.local.entity.GoalEntity
import com.finfree.app.data.local.entity.AccountEntity
import com.finfree.app.data.auth.FirebaseAuthHelper
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// ═══════════════════════════════════════════════════
// COLOR PALETTE (App-wide dark theme)
// ═══════════════════════════════════════════════════
private val DarkBg       = Color(0xFF000000)
private val DarkSurface  = Color(0xFF111111)
private val DarkCard     = Color(0xFF1A1A1A)
private val DarkBorder   = Color(0xFF2A2A2A)
private val TealAccent   = Color(0xFF00BFA5)
private val PurpleAccent = Color(0xFF7C4DFF)
private val GoldAccent   = Color(0xFFFFC107)
private val RedAccent    = Color(0xFFFF5252)
private val TextPrimary  = Color(0xFFFFFFFF)
private val TextSecondary= Color(0xFF9E9E9E)

// Asset Allocation donut chart colors
private val CashBlue     = Color(0xFF42A5F5)
private val EquityTeal   = Color(0xFF26A69A)
private val GoldPink     = Color(0xFFCE93D8)

// ═══════════════════════════════════════════════════
// HOME UI STATE
// ═══════════════════════════════════════════════════
data class HomeUIState(
    val userName: String = "User",
    val totalBalance: Double = 0.0,
    val monthlyIncome: Int = 0,
    val monthlyExpense: Int = 0,
    val savings: Int = 0,
    val recentTransactions: List<ExpenseEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val accounts: List<AccountEntity> = emptyList(),
    val isLoading: Boolean = true
)

// ═══════════════════════════════════════════════════
// HOME VIEWMODEL
// ═══════════════════════════════════════════════════
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val authHelper: FirebaseAuthHelper
) : ViewModel() {

    private val userId get() = authHelper.currentUser?.uid ?: ""
    private val today = LocalDate.now()
    private val monthStart = today.withDayOfMonth(1).format(DateTimeFormatter.ISO_DATE)
    private val monthEnd = today.format(DateTimeFormatter.ISO_DATE)

    private val _uiState = MutableStateFlow(HomeUIState(
        userName = authHelper.currentUser?.displayName?.split(" ")?.firstOrNull() ?: "User"
    ))
    val uiState: StateFlow<HomeUIState> = _uiState.asStateFlow()

    init {
        loadData()
        com.finfree.app.data.notifications.NotificationHelper.setTag(
            "last_active", System.currentTimeMillis().toString()
        )
    }

    private fun loadData() {
        viewModelScope.launch {
            val income = expenseDao.getExpensesByDateRangeSync(userId, monthStart, monthEnd)
                .filter { it.type == "income" }.sumOf { it.amount }
            val expense = expenseDao.getExpensesByDateRangeSync(userId, monthStart, monthEnd)
                .filter { it.type == "expense" }.sumOf { it.amount }

            _uiState.update {
                it.copy(
                    monthlyIncome = income,
                    monthlyExpense = expense,
                    savings = income - expense,
                    isLoading = false
                )
            }
        }

        viewModelScope.launch {
            expenseDao.getExpenses(userId).collect { list ->
                _uiState.update { it.copy(recentTransactions = list.take(5)) }
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// WealthViewModel  (profile switcher + member selector)
// ═══════════════════════════════════════════════════
enum class ProfileType { ME, FAMILY }

/**
 * MemberSummary represents one family member's financial snapshot.
 * [id] null = "Family Total" (aggregate of all members).
 */
data class MemberSummary(
    val id: String?,             // null → Family Total
    val name: String,
    val avatarIconKey: String,   // e.g. "person", "boy", "girl", "elderly"
    val netWorth: String,
    val income: Int,
    val expense: Int,
    val savings: Int,
    val mutualFundsBalance: String,
    val stocksBalance: String,
    val bankBalance: String
)

@HiltViewModel
class WealthViewModel @Inject constructor(
    private val familyRepository: com.finfree.app.data.repository.FamilyRepository,
    private val accountDao: com.finfree.app.data.local.dao.AccountDao,
    private val expenseDao: com.finfree.app.data.local.dao.ExpenseDao
) : ViewModel() {

    // Profile toggle: ME vs FAMILY
    var currentProfile by mutableStateOf(ProfileType.ME)
        private set

    init {
        // Restore the last saved profile from DataStore
        viewModelScope.launch {
            familyRepository.userTypeFlow.collect { savedType ->
                currentProfile = if (savedType == "family") ProfileType.FAMILY else ProfileType.ME
            }
        }
    }

    fun switchProfile(type: ProfileType) {
        currentProfile = type
        // Persist to DataStore so AccountsScreen reads the same value
        viewModelScope.launch {
            familyRepository.setUserType(if (type == ProfileType.FAMILY) "family" else "individual")
        }
    }

    // Selected member: null = Family Total / Me (aggregate)
    private val _selectedMemberId = MutableStateFlow<String?>(null)
    val selectedMemberId: StateFlow<String?> = _selectedMemberId.asStateFlow()
    fun selectMember(id: String?) { _selectedMemberId.value = id }

    private val userId: String
        get() = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val userName: String
        get() = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.displayName ?: "Me"

    // ── Real account balances from Room DB ───────────────────────────
    private val allAccounts: StateFlow<List<com.finfree.app.data.local.entity.AccountEntity>> =
        accountDao.getAllAccounts()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Real monthly expense totals from Room DB ─────────────────────
    private val _currentMonth = java.time.YearMonth.now()
    private val _monthStart   = _currentMonth.atDay(1).toString()
    private val _monthEnd     = _currentMonth.atEndOfMonth().toString()

    // ── Derived "Me" MemberSummary from real Room data ───────────────
    private val meSummary: StateFlow<MemberSummary> = allAccounts
        .map { accounts ->
            val mfBal    = accounts.filter { it.type.contains("mutual", true) || it.type.contains("fund", true) }.sumOf { it.balance }
            val stBal    = accounts.filter { it.type.contains("stock", true) || it.type.contains("equity", true) }.sumOf { it.balance }
            val bankBal  = accounts.filter { it.type.contains("bank", true) || it.type.contains("saving", true) || it.type.contains("current", true) }.sumOf { it.balance }
            val netWorth = accounts.sumOf { it.balance }
            MemberSummary(
                id                 = "me",
                name               = userName,
                avatarIconKey      = "person",
                netWorth           = formatCurrency(netWorth),
                income             = 0,   // Will be populated from real expense data
                expense            = 0,
                savings            = 0,
                mutualFundsBalance = formatCurrency(mfBal),
                stocksBalance      = formatCurrency(stBal),
                bankBalance        = formatCurrency(bankBal)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMember("me", userName))

    // ── Family members from Room DB ──────────────────────────────────
    private val _familyId = familyRepository.familyIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val familyMembers: StateFlow<List<com.finfree.app.data.local.entity.FamilyMemberEntity>> =
        _familyId.flatMapLatest { id ->
            if (id.isBlank()) kotlinx.coroutines.flow.flowOf(emptyList())
            else familyRepository.getMembersFlow(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Family Total: aggregate of all accounts ───────────────────────
    private val familyTotalSummary: StateFlow<MemberSummary> = allAccounts
        .map { accounts ->
            val net = accounts.sumOf { it.balance }
            MemberSummary(
                id                 = null,
                name               = "Family Total",
                avatarIconKey      = "family",
                netWorth           = formatCurrency(net),
                income             = 0,
                expense            = 0,
                savings            = 0,
                mutualFundsBalance = formatCurrency(accounts.filter { it.type.contains("mutual", true) || it.type.contains("fund", true) }.sumOf { it.balance }),
                stocksBalance      = formatCurrency(accounts.filter { it.type.contains("stock", true) }.sumOf { it.balance }),
                bankBalance        = formatCurrency(accounts.filter { it.type.contains("bank", true) || it.type.contains("saving", true) }.sumOf { it.balance })
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMember(null, "Family Total"))

    // ── All selector chips ───────────────────────────────────────────
    val memberChips: StateFlow<List<MemberSummary>> = combine(
        familyMembers, meSummary, familyTotalSummary
    ) { members, me, familyTotal ->
        if (currentProfile == ProfileType.ME) {
            listOf(me)
        } else {
            val dbChips = members.map { m ->
                emptyMember(m.id, m.name, m.avatarIconKey)
            }
            listOf(familyTotal, me) + dbChips
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Active member drives all home screen cards ───────────────────
    val activeMember: StateFlow<MemberSummary> = combine(
        memberChips, selectedMemberId, meSummary
    ) { chips, id, me ->
        chips.firstOrNull { it.id == id } ?: me
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMember("me", userName))

    // Legacy passthroughs for asset allocation chart
    val cashAllocation: Float   get() = 90f
    val equityAllocation: Float get() = 150f
    val goldAllocation: Float   get() = 120f

    // ── Helpers ──────────────────────────────────────────────────────
    private fun formatCurrency(amount: Double): String {
        return when {
            amount >= 10_00_000  -> "₹${"%,.0f".format(amount / 100000)}L"
            amount >= 1_000      -> "₹${"%,.0f".format(amount / 1000)}K"
            else                 -> "₹${"%,.0f".format(amount)}"
        }
    }

    private fun emptyMember(
        id: String?,
        name: String,
        avatarIconKey: String = if (id == null) "family" else "person"
    ) = MemberSummary(
        id = id, name = name, avatarIconKey = avatarIconKey,
        netWorth = "₹0", income = 0, expense = 0, savings = 0,
        mutualFundsBalance = "₹0", stocksBalance = "₹0", bankBalance = "₹0"
    )
}

// ═══════════════════════════════════════════════════
// MAIN HOME DASHBOARD
// ═══════════════════════════════════════════════════
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeDashboard(
    viewModel: HomeViewModel = hiltViewModel(),
    dashboardConfigViewModel: DashboardConfigViewModel = hiltViewModel(),
    wealthViewModel: WealthViewModel = hiltViewModel(),
    onOpenExpenseEntry: () -> Unit = {},
    onNavigateToExpenses: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToAutoExpense: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {},
    onNavigateToAiChat: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val activeMember by wealthViewModel.activeMember.collectAsState()
    val memberChips by wealthViewModel.memberChips.collectAsState()
    val selectedMemberId by wealthViewModel.selectedMemberId.collectAsState()
    var profileDropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // ── 1. HEADER ──────────────────────────────────────────
        item {
            HomeHeader(
                userName = state.userName,
                currentProfile = wealthViewModel.currentProfile,
                dropdownExpanded = profileDropdownExpanded,
                onDropdownToggle = { profileDropdownExpanded = !profileDropdownExpanded },
                onProfileSelected = { p ->
                    wealthViewModel.switchProfile(p)
                    // Reset member selection when switching profile
                    wealthViewModel.selectMember(null)
                    profileDropdownExpanded = false
                },
                onProfileClick = onNavigateToProfile,
                onNotificationClick = { onNavigateToRoute("notifications") }
            )
        }

        // ── 1b. MEMBER SELECTOR STRIP (only in Family mode) ────
        item {
            MemberSelectorStrip(
                chips = memberChips,
                selectedId = selectedMemberId,
                onSelect = { wealthViewModel.selectMember(it) },
                isVisible = wealthViewModel.currentProfile == ProfileType.FAMILY
            )
        }

        // ── 2. NET WORTH CARD (uses activeMember data) ──────────
        item {
            NetWorthCard(
                netWorth = activeMember.netWorth,
                monthlyIncome = activeMember.income,
                monthlyExpense = activeMember.expense,
                savings = activeMember.savings,
                wealthViewModel = wealthViewModel,
                onNavigateToRoute = onNavigateToRoute
            )
        }

        // ── 3. QUICK ACTIONS (no expenses) ────────────────────
        item {
            QuickActionsRow(
                onAutoTrack = onNavigateToAutoExpense,
                onGoals     = { onNavigateToRoute("goals") },
                onBills     = { onNavigateToRoute("bills") },
                onAiChat    = onNavigateToAiChat,
                onBudget    = { onNavigateToRoute("budget/overview") }
            )
        }

        // ── 4. FINANCIAL HEALTH ────────────────────────────────
        item {
            FinancialHealthCard(
                income = activeMember.income,
                expense = activeMember.expense
            )
        }

        // ── 5. LINKED ACCOUNTS (Swipeable HorizontalPager) ─────
        item {
            LinkedAccountsSection(
                wealthViewModel = wealthViewModel,
                onAddClick = { onNavigateToRoute("accounts/add") },
                onSectionClick = { onNavigateToRoute("main/accounts") }
            )
            Spacer(Modifier.height(24.dp))
        }

        // ── 6. RECENT TRANSACTIONS ─────────────────────────────
        item {
            SectionHeader(
                title = "Recent Transactions",
                actionLabel = "See all",
                onAction = onNavigateToExpenses
            )
        }
        if (state.recentTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.ReceiptLong,
                    message = "No transactions yet",
                    subMessage = "Tap + to add your first transaction"
                )
            }
        } else {
            items(state.recentTransactions) { tx ->
                TransactionRow(transaction = tx)
            }
        }
        item { Spacer(Modifier.height(12.dp)) }

        // ── 7. GOALS PREVIEW ───────────────────────────────────
        item {
            SectionHeader(title = "Savings Goals", actionLabel = "Manage", onAction = { onNavigateToRoute("goals") })
            GoalsPreviewCard(onNavigateToRoute = onNavigateToRoute)
            Spacer(Modifier.height(12.dp))
        }

        // ── 8. BILLS & SUBSCRIPTIONS ───────────────────────────
        item {
            SectionHeader(title = "Upcoming Bills", actionLabel = "View all", onAction = { onNavigateToRoute("bills") })
            UpcomingBillsCard(onNavigateToRoute = onNavigateToRoute)
            Spacer(Modifier.height(12.dp))
        }

        // ── 9. AUTO-TRACKING BANNER ────────────────────────────
        item { AutoTrackBanner(onClick = onNavigateToAutoExpense) }
    }
}

// ═══════════════════════════════════════════════════
// MEMBER SELECTOR STRIP
// Horizontal scrollable chips: Family Total + members
// ═══════════════════════════════════════════════════
@Composable
private fun MemberSelectorStrip(
    chips: List<MemberSummary>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    isVisible: Boolean
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = expandVertically() + fadeIn(),
        exit  = shrinkVertically() + fadeOut()
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chips) { member ->
                val isSelected = member.id == selectedId
                MemberChip(
                    member   = member,
                    selected = isSelected,
                    onClick  = { onSelect(member.id) }
                )
            }
        }
    }
}

@Composable
private fun MemberChip(member: MemberSummary, selected: Boolean, onClick: () -> Unit) {
    val borderBrush = if (selected)
        Brush.horizontalGradient(listOf(TealAccent, PurpleAccent))
    else
        Brush.horizontalGradient(listOf(DarkBorder, DarkBorder))

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onClick() },
        shape = RoundedCornerShape(50),
        color = if (selected) TealAccent.copy(alpha = 0.14f) else DarkCard
    ) {
        Box(
            modifier = Modifier
                .border(width = if (selected) 1.5.dp else 1.dp, brush = borderBrush, shape = RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                // Avatar icon in small circle
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (selected) TealAccent.copy(0.25f) else DarkBorder),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = memberAvatarIcon(member.avatarIconKey),
                        contentDescription = member.name,
                        tint = if (selected) TealAccent else TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = member.name,
                    color = if (selected) TealAccent else TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

private fun memberAvatarIcon(key: String): ImageVector = when (key) {
    "family"     -> Icons.Outlined.FamilyRestroom
    "boy"        -> Icons.Default.Boy
    "girl"       -> Icons.Default.Girl
    "elderly"    -> Icons.Default.Elderly
    "elder_woman"-> Icons.Default.ElderlyWoman
    "face"       -> Icons.Default.Face
    else         -> Icons.Outlined.Person
}

// ═══════════════════════════════════════════════════
// HEADER
// ═══════════════════════════════════════════════════
@Composable
private fun HomeHeader(
    userName: String,
    currentProfile: ProfileType,
    dropdownExpanded: Boolean,
    onDropdownToggle: () -> Unit,
    onProfileSelected: (ProfileType) -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: greeting + profile switcher
        Column {
            Text(
                text = "Good ${greeting()}",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onDropdownToggle() }
                ) {
                    Text(
                        text = if (currentProfile == ProfileType.ME) {
                            userName.ifBlank { "User" }
                        } else {
                            "${userName.ifBlank { "User" }}'s Family"
                        },
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(Icons.Default.KeyboardArrowDown, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { onDropdownToggle() },
                    modifier = Modifier.background(DarkCard)
                ) {
                    DropdownMenuItem(
                        text = { Text("Me", color = TextPrimary, fontSize = 14.sp) },
                        onClick = { onProfileSelected(ProfileType.ME) },
                        leadingIcon = { Icon(Icons.Outlined.Person, null, tint = TextSecondary, modifier = Modifier.size(18.dp)) }
                    )
                    DropdownMenuItem(
                        text = { Text("Family", color = TextPrimary, fontSize = 14.sp) },
                        onClick = { onProfileSelected(ProfileType.FAMILY) },
                        leadingIcon = { Icon(Icons.Outlined.FamilyRestroom, null, tint = TextSecondary, modifier = Modifier.size(18.dp)) }
                    )
                }
            }
        }

        // Right: notification + profile icon
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onNotificationClick) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DarkCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Notifications, null, tint = TextSecondary, modifier = Modifier.size(22.dp))
                }
            }
            IconButton(onClick = onProfileClick) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(TealAccent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = TealAccent, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// NET WORTH CARD (Tap to expand → Asset Allocation)
// ═══════════════════════════════════════════════════
@Composable
private fun NetWorthCard(
    netWorth: String,
    monthlyIncome: Int,
    monthlyExpense: Int,
    savings: Int,
    wealthViewModel: WealthViewModel,
    onNavigateToRoute: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(300),
        label = "arrow_rotation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(Color(0xFF1A0A3A), Color(0xFF0A2A1A))),
                    RoundedCornerShape(24.dp)
                )
                .padding(24.dp)
        ) {
            Column {
                // Header row with expand arrow
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Net Worth", color = TextSecondary, fontSize = 13.sp)
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = TextSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(rotationAngle)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(netWorth, color = TextPrimary, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))

                // Monthly stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniStatItem("Income", "₹${formatAmount(monthlyIncome)}", TealAccent, Icons.Outlined.TrendingUp)
                    VerticalDividerLine()
                    MiniStatItem("Expense", "₹${formatAmount(monthlyExpense)}", RedAccent, Icons.Outlined.TrendingDown)
                    VerticalDividerLine()
                    MiniStatItem("Savings", "₹${formatAmount(if (savings > 0) savings else 0)}", GoldAccent, Icons.Outlined.Savings)
                }

                // ── Expandable Asset Allocation Section ──
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(animationSpec = tween(400)),
                    exit = shrinkVertically(animationSpec = tween(300))
                ) {
                    AssetAllocationSection(
                        wealthViewModel = wealthViewModel,
                        onNavigateToRoute = onNavigateToRoute
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(20.dp))
}

// ═══════════════════════════════════════════════════
// ASSET ALLOCATION DONUT CHART
// ═══════════════════════════════════════════════════
data class AllocationSegment(
    val label: String,
    val percentage: Float,
    val color: Color,
    val riskType: String
)

@Composable
private fun AssetAllocationSection(
    wealthViewModel: WealthViewModel,
    onNavigateToRoute: (String) -> Unit
) {
    val activeMember by wealthViewModel.activeMember.collectAsState()
    val totalAllocation = wealthViewModel.cashAllocation +
            wealthViewModel.equityAllocation +
            wealthViewModel.goldAllocation

    val segments = listOf(
        AllocationSegment("Cash", wealthViewModel.cashAllocation / totalAllocation * 100f, CashBlue, "low"),
        AllocationSegment("Equity", wealthViewModel.equityAllocation / totalAllocation * 100f, EquityTeal, "high"),
        AllocationSegment("Gold", wealthViewModel.goldAllocation / totalAllocation * 100f, GoldPink, "high")
    )

    val highRiskPct = segments.filter { it.riskType == "high" }.sumOf { it.percentage.toDouble() }.toInt()
    val lowRiskPct = segments.filter { it.riskType == "low" }.sumOf { it.percentage.toDouble() }.toInt()

    var selectedFilter by remember { mutableStateOf("All") }

    Column(modifier = Modifier.padding(top = 24.dp)) {
        HorizontalDivider(color = DarkBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
        Spacer(Modifier.height(20.dp))

        Text("Asset allocation", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        // Filter chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "All" to "",
                "High risk" to " $highRiskPct%",
                "Low risk" to " $lowRiskPct%"
            ).forEach { (label, suffix) ->
                val isSelected = selectedFilter == label
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) PurpleAccent.copy(alpha = 0.3f) else Color.Transparent,
                    border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, DarkBorder) else null,
                    modifier = Modifier.clickable { selectedFilter = label }
                ) {
                    Text(
                        text = "$label$suffix",
                        color = if (isSelected) TextPrimary else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        val filteredSegments = when (selectedFilter) {
            "High risk" -> segments.filter { it.riskType == "high" }
            "Low risk" -> segments.filter { it.riskType == "low" }
            else -> segments
        }

        Box(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            DonutChart(segments = filteredSegments, modifier = Modifier.size(180.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(activeMember.netWorth, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Legend
        // Legend — each row navigates to the relevant add screen
        val segmentRoutes = mapOf(
            "Cash"   to "accounts/add",
            "Equity" to "accounts/add?type=Stocks+%26+ETFs",
            "Gold"   to "accounts/add?type=Gold"
        )
        val legendItems = filteredSegments.chunked(2)
        legendItems.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { segment ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateToRoute(segmentRoutes[segment.label] ?: "accounts/add") }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(segment.color))
                        Spacer(Modifier.width(8.dp))
                        Text("${segment.label} – ${segment.percentage.toInt()}%", color = TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.KeyboardArrowRight, null, tint = segment.color, modifier = Modifier.size(16.dp))
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DonutChart(segments: List<AllocationSegment>, modifier: Modifier = Modifier) {
    val totalPct = segments.sumOf { it.percentage.toDouble() }.toFloat()
    val gapDegrees = 6f
    val totalGap = gapDegrees * segments.size
    val availableDegrees = 360f - totalGap

    val animatedFractions = segments.map { segment ->
        animateFloatAsState(
            targetValue = if (totalPct > 0f) segment.percentage / totalPct else 0f,
            animationSpec = tween(800),
            label = "donut_${segment.label}"
        )
    }

    Canvas(modifier = modifier) {
        val strokeWidth = 28.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2f
        val topLeft = Offset(
            (size.width - 2 * radius - strokeWidth) / 2f + strokeWidth / 2f,
            (size.height - 2 * radius - strokeWidth) / 2f + strokeWidth / 2f
        )
        val arcSize = Size(radius * 2, radius * 2)
        var startAngle = -90f

        segments.forEachIndexed { index, segment ->
            val sweepAngle = animatedFractions[index].value * availableDegrees
            drawArc(
                color = segment.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            startAngle += sweepAngle + gapDegrees
        }
    }
}

@Composable
private fun MiniStatItem(label: String, value: String, color: Color, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Text(label, color = TextSecondary, fontSize = 11.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text(value, color = color, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun VerticalDividerLine() {
    Box(
        modifier = Modifier
            .height(32.dp)
            .width(1.dp)
            .background(DarkBorder)
    )
}

// ═══════════════════════════════════════════════════
// QUICK ACTIONS ROW (No expenses, Material Icons only)
// ═══════════════════════════════════════════════════
@Composable
private fun QuickActionsRow(
    onAutoTrack: () -> Unit,
    onGoals: () -> Unit,
    onBills: () -> Unit,
    onAiChat: () -> Unit,
    onBudget: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text("Quick Actions", color = TextSecondary, fontSize = 12.sp, letterSpacing = 0.5.sp)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickActionBtn("AI Coach", Icons.Outlined.Psychology, PurpleAccent, onAiChat)
            QuickActionBtn("SMS Scan", Icons.Outlined.Sms, GoldAccent, onAutoTrack)
            QuickActionBtn("Budget", Icons.Outlined.PieChart, Color(0xFF42A5F5), onBudget)
            QuickActionBtn("Goals", Icons.Outlined.TrackChanges, RedAccent, onGoals)
            QuickActionBtn("Bills", Icons.Outlined.Receipt, TealAccent, onBills)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun QuickActionBtn(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(56.dp)
        )
    }
}

// ═══════════════════════════════════════════════════
// FINANCIAL HEALTH CARD (Material Icons)
// ═══════════════════════════════════════════════════
@Composable
private fun FinancialHealthCard(income: Int, expense: Int) {
    val savingsRate = if (income > 0) ((income - expense).toFloat() / income.toFloat()).coerceIn(0f, 1f) else 0f
    val score = (savingsRate * 100).toInt()
    val animatedProgress by animateFloatAsState(targetValue = savingsRate, animationSpec = tween(1000))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Financial Health", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("This month's savings rate", color = TextSecondary, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                score >= 30 -> TealAccent.copy(alpha = 0.2f)
                                score >= 10 -> GoldAccent.copy(alpha = 0.2f)
                                else -> RedAccent.copy(alpha = 0.2f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            score >= 30 -> Icons.Outlined.SentimentVerySatisfied
                            score >= 10 -> Icons.Outlined.SentimentNeutral
                            else -> Icons.Outlined.SentimentDissatisfied
                        },
                        contentDescription = "Financial health indicator",
                        tint = when {
                            score >= 30 -> TealAccent
                            score >= 10 -> GoldAccent
                            else -> RedAccent
                        },
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(DarkBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    when {
                                        score >= 30 -> TealAccent
                                        score >= 10 -> GoldAccent
                                        else -> RedAccent
                                    },
                                    PurpleAccent
                                )
                            )
                        )
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0%", color = TextSecondary, fontSize = 11.sp)
                Text("Savings Rate: $score%", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Text("100%", color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// SECTION HEADER
// ═══════════════════════════════════════════════════
@Composable
private fun SectionHeader(title: String, actionLabel: String = "", onAction: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        if (actionLabel.isNotEmpty()) {
            Text(
                text = actionLabel,
                color = TealAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onAction() }
            )
        }
    }
}

// ═══════════════════════════════════════════════════
// LINKED ACCOUNT CARD (Material Icons)
// ═══════════════════════════════════════════════════
@Composable
private fun LinkedAccountCard(title: String, balance: String, accentColor: Color, icon: ImageVector) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(24.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
            Column {
                Text(title, color = TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    balance,
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AddAccountCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Add, null, tint = TealAccent, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text("Add Account", color = TealAccent, fontSize = 12.sp)
        }
    }
}

// ═══════════════════════════════════════════════════
// TRANSACTION ROW (Material Icons)
// ═══════════════════════════════════════════════════
@Composable
private fun TransactionRow(transaction: ExpenseEntity) {
    val isIncome = transaction.type == "income"
    val color = if (isIncome) TealAccent else RedAccent
    val amountPrefix = if (isIncome) "+" else "-"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(DarkCard)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                categoryIcon(transaction.category),
                contentDescription = transaction.category,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                transaction.category.replaceFirstChar { it.uppercase() },
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            if (transaction.note.isNotEmpty()) {
                Text(
                    transaction.note,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                "$amountPrefix₹${formatAmount(transaction.amount)}",
                color = color,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                transaction.date.takeLast(5),
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

// ═══════════════════════════════════════════════════
// GOALS PREVIEW CARD (Empty state, no mock data)
// ═══════════════════════════════════════════════════
@Composable
private fun GoalsPreviewCard(onNavigateToRoute: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { onNavigateToRoute("goals") },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Outlined.TrackChanges,
                contentDescription = "Goals",
                tint = PurpleAccent,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text("Set your savings goals", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text("Track your financial targets", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                "Manage Goals",
                color = PurpleAccent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onNavigateToRoute("goals") }
            )
        }
    }
}

// ═══════════════════════════════════════════════════
// UPCOMING BILLS CARD (Empty state, no mock data)
// ═══════════════════════════════════════════════════
@Composable
private fun UpcomingBillsCard(onNavigateToRoute: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { onNavigateToRoute("bills") },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Outlined.Receipt,
                contentDescription = "Bills",
                tint = GoldAccent,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text("Stay ahead of payments", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text("Add your recurring bills", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                "View All Bills",
                color = GoldAccent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onNavigateToRoute("bills") }
            )
        }
    }
}

// ═══════════════════════════════════════════════════
// AUTO-TRACK BANNER (Material Icon)
// ═══════════════════════════════════════════════════
@Composable
private fun AutoTrackBanner(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(Color(0xFF003322), Color(0xFF1A0033))),
                    RoundedCornerShape(20.dp)
                )
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Sms,
                    contentDescription = "SMS Auto-Detection",
                    tint = TealAccent,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("SMS Auto-Detection", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("Auto-detect expenses from bank SMS messages", color = TextSecondary, fontSize = 12.sp)
                }
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.KeyboardArrowRight, null, tint = TealAccent)
            }
        }
    }
}

// ═══════════════════════════════════════════════════
// EMPTY STATE CARD (Material Icon)
// ═══════════════════════════════════════════════════
@Composable
private fun EmptyStateCard(icon: ImageVector, message: String, subMessage: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(8.dp))
            Text(message, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subMessage, color = TextSecondary, fontSize = 13.sp)
        }
    }
}

// ═══════════════════════════════════════════════════
// HELPERS
// ═══════════════════════════════════════════════════
private fun greeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Morning"
        hour < 17 -> "Afternoon"
        else -> "Evening"
    }
}

private fun formatAmount(amount: Int): String {
    return if (amount >= 1000) {
        val k = amount / 1000
        val r = (amount % 1000) / 100
        if (r > 0) "${k}.${r}K" else "${k}K"
    } else amount.toString()
}

private fun iconForAccountType(type: String): ImageVector = when (type.lowercase()) {
    "mutual funds" -> Icons.Outlined.TrendingUp
    "stocks" -> Icons.Outlined.BarChart
    "bank" -> Icons.Outlined.AccountBalance
    else -> Icons.Outlined.CreditCard
}

private fun categoryIcon(category: String): ImageVector = when (category.lowercase()) {
    "food", "food & dining", "food & drink" -> Icons.Outlined.Fastfood
    "shopping" -> Icons.Outlined.ShoppingBag
    "transport", "travel" -> Icons.Outlined.DirectionsCar
    "entertainment" -> Icons.Outlined.Movie
    "bills", "bills & utilities", "utilities" -> Icons.Outlined.ElectricBolt
    "health", "medical" -> Icons.Outlined.MedicalServices
    "education" -> Icons.Outlined.School
    "salary", "income" -> Icons.Outlined.Payments
    "groceries" -> Icons.Outlined.ShoppingCart
    "rent" -> Icons.Outlined.Home
    "insurance" -> Icons.Outlined.Shield
    "investment" -> Icons.Outlined.TrendingUp
    else -> Icons.Outlined.Category
}

// ═══════════════════════════════════════════════════
// LINKED ACCOUNTS SECTION (New Design)
// ═══════════════════════════════════════════════════
@Composable
private fun LinkedAccountsSection(
    wealthViewModel: WealthViewModel,
    onAddClick: () -> Unit,
    onSectionClick: () -> Unit
) {
    val activeMember by wealthViewModel.activeMember.collectAsState()

    // Data rows: icon, label, balance from real ViewModel
    val items = listOf(
        Triple(Icons.Outlined.TrendingUp,     "Mutual funds",     activeMember.mutualFundsBalance),
        Triple(Icons.Outlined.BarChart,       "Stocks",           activeMember.stocksBalance),
        Triple(Icons.Outlined.AccountBalance, "Bank accounts",    activeMember.bankBalance)
    )

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Linked accounts",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "+ Add",
                color = PurpleAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onAddClick)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Card with 3 columns
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onSectionClick),
            shape = RoundedCornerShape(20.dp),
            color = DarkCard.copy(alpha = 0.9f),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEach { (icon, label, balance) ->
                    LinkedAccountItem(icon = icon, label = label, balance = balance)
                }
            }
        }
    }
}

@Composable
private fun LinkedAccountItem(
    icon: ImageVector,
    label: String,
    balance: String
) {
    val mintGreen = Color(0xFF00E5A0)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Glowing circle icon
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(elevation = 0.dp, shape = CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(mintGreen.copy(alpha = 0.2f), Color.Transparent),
                        radius = 90f
                    ),
                    shape = CircleShape
                )
                .border(1.dp, mintGreen.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = mintGreen,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Text(
            text = balance,
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
