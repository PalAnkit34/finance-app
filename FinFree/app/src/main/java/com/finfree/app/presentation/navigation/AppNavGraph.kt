package com.finfree.app.presentation.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.finfree.app.presentation.screens.auth.*
import com.finfree.app.presentation.screens.expenses.AddTransactionScreen
import com.finfree.app.presentation.screens.home.DataSaveViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.presentation.screens.expenses.ExpenseListScreen
import com.finfree.app.presentation.screens.home.HomeDashboard
import com.finfree.app.presentation.screens.expenses.BankSelectionScreen
import com.finfree.app.presentation.screens.profile.ProfileSettingsScreen
import com.finfree.app.presentation.screens.banking.BankAccountLinkingScreen
import com.finfree.app.presentation.screens.challenges.CreateChallengeScreen
import com.finfree.app.presentation.screens.challenges.ChallengeDetailScreen
import com.finfree.app.presentation.screens.budget.BudgetScreen
import com.finfree.app.presentation.screens.accounts.AccountsScreen
import com.finfree.app.presentation.screens.accounts.AddAccountScreen
import com.finfree.app.presentation.screens.reports.ReportsScreen
import com.finfree.app.presentation.screens.search.SearchScreen
import com.finfree.app.presentation.screens.settings.ThemeScreen
import com.finfree.app.presentation.screens.family.AddMemberStep1Screen
import com.finfree.app.presentation.screens.family.AddMemberStep2Screen
import com.finfree.app.presentation.screens.family.AddMemberStep3Screen
import com.finfree.app.presentation.screens.family.AddMemberStep4Screen
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.firstOrNull

sealed class Screen(val route: String) {
    // Auth
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object OnboardingStep1 : Screen("onboarding/step1")
    object CurrencySelection : Screen("onboarding/currency")
    object OnboardingStep2 : Screen("onboarding/step2")
    object OnboardingStep3 : Screen("onboarding/step3")
    object OnboardingStep4 : Screen("onboarding/step4")
    object OnboardingStep5 : Screen("onboarding/step5")
    object TermsOfService : Screen("onboarding/terms")
    object OTPVerification : Screen("otp-verify/{phone}/{verificationId}") {
        fun createRoute(phone: String, verificationId: String) = "otp-verify/$phone/$verificationId"
    }
    object OnboardingComplete : Screen("onboarding/complete/{name}") {
        fun createRoute(name: String) = "onboarding/complete/$name"
    }
    object Permissions : Screen("permissions")

    // Main tabs
    object MainHome : Screen("main/home")
    object MainExpenses : Screen("main/expenses")
    object MainAccounts : Screen("main/accounts")
    object MainReports : Screen("main/reports")
    object MainSearch : Screen("main/search")

    // Sub-screens
    object Profile : Screen("profile")
    object AutoExpense : Screen("auto_expense")
    object GoalDashboard : Screen("goals")
    object GoalDetail : Screen("goals/detail/{goalId}") {
        fun createRoute(goalId: String) = "goals/detail/$goalId"
    }
    object AddEditGoal : Screen("goals/add_edit")
    
    // AI Chat
    object AiChat : Screen("ai_chat")

    // ========== P2 Screens ==========
    object AssetSelection : Screen("asset_selection")
    object AddAccount : Screen("accounts/add")
    object BankLinking : Screen("bank/linking")
    object SavingsChallenges : Screen("challenges")
    object CreateChallenge : Screen("challenges/create")
    object ChallengeDetail : Screen("challenges/detail/{challengeId}") {
        fun createRoute(challengeId: String) = "challenges/detail/$challengeId"
    }
    object PinSetup : Screen("security/pin-setup")
    object ExportData : Screen("export")
    object ThemeSettings : Screen("settings/theme")
    object AddTransaction : Screen("add_transaction")
    object AccountAnalysis : Screen("account/analysis/{accountId}") {
        fun createRoute(accountId: String) = "account/analysis/$accountId"
    }
    object SharedBudget : Screen("shared-budget")
    object Loans : Screen("loans")

    // ========== SMS AUTO-DETECTION ==========
    object SmsScan : Screen("sms-scan")
    object AddAccountFromSms : Screen("accounts/add-from-sms/{prefillBankName}/{prefillSenderIds}/{prefillType}") {
        fun createRoute(bankName: String, senderIds: String, type: String): String {
            val encodedName = java.net.URLEncoder.encode(bankName, "UTF-8")
            val encodedSids = java.net.URLEncoder.encode(senderIds, "UTF-8")
            return "accounts/add-from-sms/$encodedName/$encodedSids/$type"
        }
    }

    // ========== BUDGET ==========
    object BudgetOverview : Screen("budget/overview")
    object BudgetCreationEntry : Screen("budget/create")
    object BudgetChat : Screen("budget/chat/{mode}") {
        fun createRoute(mode: String) = "budget/chat/$mode"
    }
    object StrictModeSettings : Screen("budget/settings/strict-mode")

    // ========== RECURRING BILLS ==========
    object RecurringBills : Screen("bills")

    // ========== FAMILY MEMBER ONBOARDING ==========
    object Notifications : Screen("notifications")
    object AddMemberStep1 : Screen("family/member/step1")
    object AddMemberStep2 : Screen("family/member/step2")
    object AddMemberStep3 : Screen("family/member/step3")
    object AddMemberStep4 : Screen("family/member/step4")
}

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    deepLinkScreen: String? = null
) {
    val isLoggedIn = remember { FirebaseAuth.getInstance().currentUser != null }
    val startDestination = if (isLoggedIn) Screen.MainHome.route else Screen.Welcome.route
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val familyPreferences = remember { com.finfree.app.data.preferences.FamilyPreferences(context) }

    // Handle deep link from notification tap
    LaunchedEffect(deepLinkScreen) {
        if (!deepLinkScreen.isNullOrEmpty() && isLoggedIn) {
            // Map notification screen keys to routes
            val route = when (deepLinkScreen) {
                "home" -> Screen.MainHome.route
                "expenses" -> Screen.MainExpenses.route
                "accounts" -> Screen.MainAccounts.route
                "reports" -> Screen.MainReports.route
                "profile" -> Screen.Profile.route
                "challenges" -> Screen.SavingsChallenges.route
                "search" -> Screen.MainSearch.route
                "export" -> Screen.ExportData.route
                "theme" -> Screen.ThemeSettings.route
                "add_account" -> Screen.AddAccount.route
                "add_expense" -> Screen.MainExpenses.route
                "ai" -> Screen.AiChat.route
                else -> deepLinkScreen // Try as raw route
            }
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    val dataSaveViewModel: DataSaveViewModel = hiltViewModel()
    val coroutineScope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // ========== AUTH FLOW ==========
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToOnboarding = { navController.navigate(Screen.OnboardingStep1.route) }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateBack = { navController.popBackStack() },
                onLoginSuccess = {
                    navController.navigate(Screen.MainHome.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onNavigateToOtp = { phone, verificationId ->
                    navController.navigate(Screen.OTPVerification.createRoute(phone, verificationId))
                }
            )
        }

        composable(Screen.OnboardingStep1.route) {
            OnboardingStep1(
                onBack = { navController.popBackStack() },
                onContinue = { name, lang, avatarKey ->
                    // Save name and avatar to DataStore for use across all screens
                    scope.launch {
                        familyPreferences.setUserName(name)
                        familyPreferences.setUserAvatar(avatarKey)
                    }
                    navController.navigate(Screen.CurrencySelection.route)
                }
            )
        }

        composable(Screen.CurrencySelection.route) {
            CurrencySelectionScreen(
                onBack = { navController.popBackStack() },
                onContinue = { _ ->
                    navController.navigate(Screen.OnboardingStep2.route)
                }
            )
        }

        composable(Screen.OnboardingStep2.route) {
            OnboardingStep2(
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(Screen.OnboardingStep3.route) }
            )
        }

        composable(Screen.OnboardingStep3.route) {
            OnboardingStep3(
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(Screen.OnboardingStep4.route) }
            )
        }

        composable(Screen.OnboardingStep4.route) {
            OnboardingStep4(
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(Screen.TermsOfService.route) }
            )
        }

        composable(Screen.TermsOfService.route) {
            TermsOfServiceScreen(
                onBack = { navController.popBackStack() },
                onAccepted = { navController.navigate(Screen.OnboardingStep5.route) }
            )
        }

        composable(Screen.OnboardingStep5.route) {
            val userName = navController.previousBackStackEntry
                ?.savedStateHandle?.get<String>("userName") ?: "User"
            OnboardingStep5(
                onBack = { navController.popBackStack() },
                onCreateAccount = { phone, verificationId ->
                    navController.navigate(Screen.OTPVerification.createRoute(phone, verificationId))
                },
                onGoogleSignInComplete = {
                    // Google sign-in done → go directly to complete screen
                    navController.navigate(Screen.OnboardingComplete.createRoute(userName)) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.OTPVerification.route,
            arguments = listOf(
                navArgument("phone") { type = NavType.StringType },
                navArgument("verificationId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val phone = backStackEntry.arguments?.getString("phone") ?: ""
            val verificationId = backStackEntry.arguments?.getString("verificationId") ?: ""
            val userName = navController.previousBackStackEntry
                ?.savedStateHandle?.get<String>("userName") ?: "User"
            OTPVerificationScreen(
                phoneNumber = phone,
                verificationId = verificationId,
                onBack = { navController.popBackStack() },
                onVerifySuccess = {
                    navController.navigate(Screen.OnboardingComplete.createRoute(userName)) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.OnboardingComplete.route,
            arguments = listOf(navArgument("name") { type = NavType.StringType })
        ) { backStackEntry ->
            val nameFromRoute = backStackEntry.arguments?.getString("name") ?: ""
            var displayName by remember { mutableStateOf(nameFromRoute) }
            // Also read from DataStore in case route param is empty
            LaunchedEffect(Unit) {
                val saved = familyPreferences.userNameFlow.firstOrNull()
                if (!saved.isNullOrBlank()) displayName = saved
            }
            OnboardingCompleteScreen(
                userName = displayName.ifBlank { "Friend" },
                onNavigateToHome = {
                    navController.navigate(Screen.Permissions.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Permissions.route) {
            PermissionsScreen(
                onContinue = {
                    navController.navigate(Screen.MainHome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ========== MAIN FLOW (with Bottom Nav) ==========
        composable(Screen.MainHome.route) {
            MainScaffold(navController = navController) { paddingValues ->
                HomeDashboard(
                    onNavigateToExpenses = {
                        navController.navigate(Screen.AddTransaction.route)
                    },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                    onNavigateToAutoExpense = { navController.navigate(Screen.SmsScan.route) },
                    onNavigateToRoute = { route -> navController.navigate(route) },
                    onNavigateToAiChat = { navController.navigate(Screen.AiChat.route) }
                )
            }
        }

        composable(Screen.MainExpenses.route) {
            MainScaffold(navController = navController) { _ ->
                AddTransactionScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToAddAccount = { navController.navigate(Screen.AddAccount.route) }
                )
            }
        }

        // ========== NEW BOTTOM NAV TABS ==========
        composable(Screen.MainAccounts.route) {
            MainScaffold(navController = navController) { _ ->
                AccountsScreen(
                    onNavigateToRoute = { route -> navController.navigate(route) }
                )
            }
        }
        
        composable(Screen.AddAccount.route) {
            AddAccountScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // SMS Auto-Detection Scan Screen
        composable(Screen.SmsScan.route) {
            com.finfree.app.presentation.screens.smsimport.SmsScanScreen(
                onBack = { navController.popBackStack() },
                onAddBank = { bankName, senderIds, accountType ->
                    navController.navigate(
                        Screen.AddAccountFromSms.createRoute(bankName, senderIds, accountType)
                    )
                }
            )
        }

        // Add Account pre-filled from SMS scan (one-click onboarding)
        composable(
            route = Screen.AddAccountFromSms.route,
            arguments = listOf(
                navArgument("prefillBankName") { type = NavType.StringType },
                navArgument("prefillSenderIds") { type = NavType.StringType },
                navArgument("prefillType") { type = NavType.StringType }
            )
        ) {
            AddAccountScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.MainReports.route) {
            MainScaffold(navController = navController) { _ ->
                ReportsScreen(
                    onNavigateToRoute = { route -> navController.navigate(route) }
                )
            }
        }

        composable(Screen.MainSearch.route) {
            MainScaffold(navController = navController) { _ ->
                SearchScreen(
                    onNavigateToRoute = { route -> navController.navigate(route) }
                )
            }
        }

        // ========== BUDGET ==========
        composable(Screen.BudgetOverview.route) {
            BudgetScreen(
                onBack = { navController.popBackStack() },
                onCreateBudget = { navController.navigate(Screen.BudgetCreationEntry.route) }
            )
        }

        // Budget Creation Entry (Manual vs AI picker)
        composable(Screen.BudgetCreationEntry.route) {
            com.finfree.app.presentation.screens.budget.BudgetCreationEntryScreen(
                onBack = { navController.popBackStack() },
                onManualMode = { navController.popBackStack() }, // Return to budget screen with add sheet
                onAiMode = { navController.navigate(Screen.BudgetChat.createRoute("normal")) }
            )
        }

        // AI Conversational Budget Chat
        composable(
            route = Screen.BudgetChat.route,
            arguments = listOf(navArgument("mode") { type = NavType.StringType })
        ) { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "normal"
            com.finfree.app.presentation.screens.budget.chat.BudgetChatScreen(
                mode = mode,
                onBack = { navController.popBackStack() },
                onBudgetCreated = {
                    navController.navigate(Screen.BudgetOverview.route) {
                        popUpTo(Screen.BudgetCreationEntry.route) { inclusive = true }
                    }
                }
            )
        }

        // Strict Mode Settings (deeply nested by design)
        composable(Screen.StrictModeSettings.route) {
            com.finfree.app.presentation.screens.budget.strictmode.StrictModeSettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ========== RECURRING BILLS ==========
        composable(Screen.RecurringBills.route) {
            com.finfree.app.presentation.screens.recurring.RecurringSubscriptionsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ========== GOALS ==========
        composable(Screen.GoalDashboard.route) {
            com.finfree.app.presentation.screens.goals.GoalDashboardScreen(
                onNavigateToGoalDetails = { goalId ->
                    navController.navigate(Screen.GoalDetail.createRoute(goalId))
                }
            )
        }

        composable(
            route = Screen.GoalDetail.route,
            arguments = listOf(navArgument("goalId") { type = NavType.StringType })
        ) { backStackEntry ->
            val goalId = backStackEntry.arguments?.getString("goalId") ?: ""
            com.finfree.app.presentation.screens.goals.GoalDetailScreen(
                goalId = goalId,
                onBackClick = { navController.popBackStack() },
                onAddContributionClick = { id ->
                    // For now, route back to add/edit or a contribution sheet equivalent.
                    // This can be expanded later.
                    navController.navigate(Screen.AddEditGoal.route)
                }
            )
        }

        composable(Screen.AddEditGoal.route) {
            com.finfree.app.presentation.screens.goals.AddEditGoalScreen(
                onBackClick = { navController.popBackStack() },
                onSaveClick = {
                    navController.popBackStack()
                }
            )
        }


        composable(Screen.Profile.route) {
            ProfileSettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToRoute = { route -> navController.navigate(route) }
            )
        }

        // ========== AUTO EXPENSE TRACKING ==========
        composable(Screen.AutoExpense.route) {
            BankSelectionScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ========== P2: BANK ACCOUNT LINKING (removed) ==========

        // ========== P2: SAVINGS CHALLENGES ==========
        composable(Screen.SavingsChallenges.route) {
            // Challenges removed
        }

        // ========== CHALLENGE: CREATE ==========
        composable(Screen.CreateChallenge.route) {
            CreateChallengeScreen(onBack = { navController.popBackStack() })
        }

        // ========== CHALLENGE: DETAIL ==========
        composable(
            route = Screen.ChallengeDetail.route,
            arguments = listOf(navArgument("challengeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val challengeId = backStackEntry.arguments?.getString("challengeId") ?: ""
            ChallengeDetailScreen(
                challengeId = challengeId,
                onBack = { navController.popBackStack() },
                onLeaderboard = { /* Removed */ }
            )
        }

        // ========== SECURITY: PIN SETUP ==========
        composable(Screen.PinSetup.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val securityPreferences = remember { com.finfree.app.data.security.SecurityPreferences(context) }
            val coroutineScope = rememberCoroutineScope()
            com.finfree.app.presentation.screens.security.PinSetupScreen(
                onBack = { navController.popBackStack() },
                onPinCreated = { pin ->
                    coroutineScope.launch {
                        securityPreferences.savePin(pin)
                        navController.popBackStack()
                    }
                }
            )
        }

        // ========== EXPORT DATA ==========
        composable(Screen.ExportData.route) {
            com.finfree.app.presentation.screens.export.ExportScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ========== THEME SETTINGS ==========
        composable(Screen.ThemeSettings.route) {
            ThemeScreen(
                onBack = { navController.popBackStack() }
            )
        }
        // ========== ADD TRANSACTION (Full Screen) ==========
        composable(Screen.AddTransaction.route) {
            AddTransactionScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddAccount = {
                    navController.navigate(Screen.AddAccount.route)
                }
            )
        }

        // ========== ASSET SELECTION MODULE ==========
        composable(Screen.AssetSelection.route) {
            com.finfree.app.presentation.screens.accounts.AssetSelectionScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ========== ADD ACCOUNT (Standalone) ==========
        composable(Screen.AddAccount.route) {
            com.finfree.app.presentation.screens.accounts.AddAccountScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ========== ACCOUNT ANALYSIS ==========
        composable(
            route = Screen.AccountAnalysis.route,
            arguments = listOf(navArgument("accountId") { type = NavType.StringType })
        ) { backStackEntry ->
            val accountId = backStackEntry.arguments?.getString("accountId") ?: ""
            com.finfree.app.presentation.screens.accounts.AccountAnalysisScreen(
                accountId = accountId,
                onBack = { navController.popBackStack() }
            )
        }

        // ========== AI CHAT ==========
        composable(Screen.AiChat.route) {
            com.finfree.app.presentation.screens.ai.AiChatScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ========== NOTIFICATIONS ==========
        composable(Screen.Notifications.route) {
            com.finfree.app.presentation.screens.notifications.NotificationsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ========== FAMILY MEMBER ONBOARDING (4 Steps) ==========
        composable(Screen.AddMemberStep1.route) {
            AddMemberStep1Screen(
                onBack = { navController.popBackStack() },
                onNext  = { navController.navigate(Screen.AddMemberStep2.route) }
            )
        }

        composable(Screen.AddMemberStep2.route) {
            AddMemberStep2Screen(
                onBack = { navController.popBackStack() },
                onNext  = { navController.navigate(Screen.AddMemberStep3.route) }
            )
        }

        composable(Screen.AddMemberStep3.route) {
            AddMemberStep3Screen(
                onBack = { navController.popBackStack() },
                onNext  = { navController.navigate(Screen.AddMemberStep4.route) }
            )
        }

        composable(Screen.AddMemberStep4.route) {
            AddMemberStep4Screen(
                onBack = { navController.popBackStack() },
                onDone = {
                    // Pop all 4 steps and go back to accounts screen
                    navController.navigate(Screen.MainAccounts.route) {
                        popUpTo(Screen.AddMemberStep1.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
