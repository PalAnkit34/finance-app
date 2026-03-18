package com.finfree.app.presentation.screens.budget.chat

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetChatScreen(
    mode: String = "normal",
    onBack: () -> Unit,
    onBudgetCreated: () -> Unit = {},
    viewModel: BudgetChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    var textInput by remember { mutableStateOf("") }
    var multiSelectItems by remember { mutableStateOf(setOf<String>()) }

    // Auto-scroll to bottom on new messages
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    // Navigate back when completed
    LaunchedEffect(uiState.currentStep) {
        if (uiState.currentStep == BudgetStep.COMPLETED) {
            onBudgetCreated()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            if (uiState.isSessionMode == "specific") "AI Budget Assistant" else "Budget Setup",
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (uiState.showSkip && uiState.currentStep != BudgetStep.BUDGET_TYPE) {
                            TextButton(onClick = { viewModel.onSkipStep() }) {
                                Text("Skip")
                            }
                        }
                    }
                )

                // Progress bar
                LinearProgressIndicator(
                    progress = { uiState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Chat messages
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(uiState.messages, key = { it.id }) { message ->
                    when {
                        message.widget is MessageWidget.BudgetTable -> {
                            BudgetPreviewTable(
                                items = uiState.budgetPreview ?: message.widget.items,
                                onEdit = { id, amount -> viewModel.onBudgetItemEdit(id, amount) },
                                onConfirm = { viewModel.onConfirmBudget() }
                            )
                        }
                        message.widget is MessageWidget.TransportPassTable -> {
                            TransportPassInput(
                                modes = uiState.transportPassData,
                                onSubmit = { viewModel.onTransportPassSubmit(it) }
                            )
                        }
                        message.isUser -> {
                            UserBubble(text = message.text)
                        }
                        else -> {
                            AiBubble(text = message.text)
                        }
                    }
                }

                // Typing indicator
                if (uiState.isAiThinking) {
                    item { TypingIndicator() }
                }
            }

            // Input area
            AnimatedVisibility(
                visible = uiState.inputType != InputType.NONE && uiState.currentStep != BudgetStep.COMPLETED,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Surface(
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    when (uiState.inputType) {
                        InputType.CHIPS -> {
                            ChipSelector(
                                options = uiState.chipOptions,
                                onSelected = { viewModel.onUserResponse(it) }
                            )
                        }
                        InputType.MULTI_SELECT -> {
                            MultiSelectChips(
                                options = uiState.chipOptions,
                                selected = multiSelectItems,
                                onToggle = { value ->
                                    multiSelectItems = if (value in multiSelectItems) {
                                        multiSelectItems - value
                                    } else {
                                        multiSelectItems + value
                                    }
                                },
                                onDone = { selected ->
                                    viewModel.onMultiSelectDone(selected)
                                    multiSelectItems = emptySet()
                                }
                            )
                        }
                        InputType.TEXT, InputType.NUMBER -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = textInput,
                                    onValueChange = { textInput = it },
                                    modifier = Modifier.weight(1f),
                                    placeholder = {
                                        Text(
                                            if (uiState.inputType == InputType.NUMBER) "Enter amount"
                                            else "Type your message..."
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = if (uiState.inputType == InputType.NUMBER) KeyboardType.Number else KeyboardType.Text,
                                        imeAction = ImeAction.Send
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onSend = {
                                            if (textInput.isNotBlank()) {
                                                if (uiState.currentStep == BudgetStep.AI_THINKING) {
                                                    viewModel.onAiFollowUpResponse(textInput.trim())
                                                } else {
                                                    viewModel.onUserResponse(textInput.trim())
                                                }
                                                textInput = ""
                                            }
                                        }
                                    ),
                                    singleLine = true,
                                    shape = RoundedCornerShape(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                FilledIconButton(
                                    onClick = {
                                        if (textInput.isNotBlank()) {
                                            if (uiState.currentStep == BudgetStep.AI_THINKING) {
                                                viewModel.onAiFollowUpResponse(textInput.trim())
                                            } else {
                                                viewModel.onUserResponse(textInput.trim())
                                            }
                                            textInput = ""
                                        }
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                                }
                            }
                        }
                        InputType.DATE -> {
                            // Simple date text input (can be replaced with DatePicker)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = textInput,
                                    onValueChange = { textInput = it },
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text("DD/MM/YYYY") },
                                    label = { Text("Select Date") },
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            if (textInput.isNotBlank()) {
                                                viewModel.onUserResponse(textInput.trim())
                                                textInput = ""
                                            }
                                        }
                                    ),
                                    singleLine = true,
                                    shape = RoundedCornerShape(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                FilledIconButton(
                                    onClick = {
                                        if (textInput.isNotBlank()) {
                                            viewModel.onUserResponse(textInput.trim())
                                            textInput = ""
                                        }
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                                }
                            }
                        }
                        InputType.TRANSPORT_PASS -> {
                            TransportPassInput(
                                modes = uiState.transportPassData,
                                onSubmit = { viewModel.onTransportPassSubmit(it) }
                            )
                        }
                        InputType.NONE -> { /* No input */ }
                    }
                }
            }
        }
    }
}
