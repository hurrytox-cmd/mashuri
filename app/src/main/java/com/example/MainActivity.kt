package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutUser
import com.example.data.FinanceRepository
import com.example.data.SettingsRepository
import com.example.model.AppearanceSettings
import com.example.ui.components.AppTab
import com.example.ui.components.KasFlowBottomBar
import com.example.ui.components.QuickTransactionSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.RecapScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.KasFlowTheme
import com.example.viewmodel.FinanceUiState
import com.example.viewmodel.FinanceViewModel
import com.example.viewmodel.SettingsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        SettingsViewModel(SettingsRepository(app.applicationContext))
                    }
                }
            )
            val appearanceSettings by settingsViewModel.settings.collectAsStateWithLifecycle()

            KasFlowTheme(settings = appearanceSettings) {
                AppContent(
                    settings = appearanceSettings,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

@Composable
fun AppContent(
    settings: AppearanceSettings,
    settingsViewModel: SettingsViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = { },
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            MainAuthenticatedShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "",
                userEmail = user.email ?: "",
                settings = settings,
                settingsViewModel = settingsViewModel,
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun MainAuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    settings: AppearanceSettings,
    settingsViewModel: SettingsViewModel,
    onSignOut: () -> Unit
) {
    val financeViewModel: FinanceViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FinanceViewModel(FinanceRepository(db), currentUserId)
            }
        }
    )

    val uiState by financeViewModel.uiState.collectAsStateWithLifecycle()
    val selectedYear by financeViewModel.selectedYear.collectAsStateWithLifecycle()
    val selectedMonth by financeViewModel.selectedMonth.collectAsStateWithLifecycle()
    val recapYear by financeViewModel.recapYear.collectAsStateWithLifecycle()
    val feedback by financeViewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isBusy by financeViewModel.isActionBusy.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.DASHBOARD) }
    var showQuickAddSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            financeViewModel.clearFeedback()
        }
    }

    if (currentTab != AppTab.DASHBOARD && !showQuickAddSheet) {
        BackHandler {
            currentTab = AppTab.DASHBOARD
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 86.dp)
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                KasFlowBottomBar(
                    currentTab = currentTab,
                    onSelectTab = { currentTab = it },
                    onAddClick = { showQuickAddSheet = true },
                    modifier = Modifier.widthIn(max = 620.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                when (val state = uiState) {
                    is FinanceUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Text(
                                    text = "Memuat catatan keuangan...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                            }
                        }
                    }

                    is FinanceUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    is FinanceUiState.Ready -> {
                        val walletSummaries = remember(state.transactions, selectedYear, selectedMonth) {
                            financeViewModel.computeWalletSummaries(state.transactions, selectedYear, selectedMonth)
                        }
                        val budgetStatuses = remember(state.transactions, state.budgets, selectedYear, selectedMonth) {
                            financeViewModel.computeBudgetStatuses(state.transactions, state.budgets, selectedYear, selectedMonth)
                        }
                        val categorySlices = remember(state.transactions, selectedYear, selectedMonth) {
                            financeViewModel.computeCategorySlices(state.transactions, selectedYear, selectedMonth)
                        }
                        val dailySummaries = remember(state.transactions, selectedYear, selectedMonth) {
                            financeViewModel.computeDailySummaries(state.transactions, selectedYear, selectedMonth)
                        }
                        val annualRows = remember(state.transactions, recapYear) {
                            financeViewModel.computeAnnualRecap(state.transactions, recapYear)
                        }

                        when (currentTab) {
                            AppTab.DASHBOARD -> DashboardScreen(
                                userDisplayName = userDisplayName,
                                year = selectedYear,
                                month = selectedMonth,
                                transactions = state.transactions,
                                walletSummaries = walletSummaries,
                                budgetStatuses = budgetStatuses,
                                settings = settings,
                                isBusy = isBusy,
                                onPeriodChange = financeViewModel::selectPeriod,
                                onOpenBudgetsTab = { currentTab = AppTab.BUDGET },
                                onOpenQuickAdd = { showQuickAddSheet = true },
                                onImportNov2026 = financeViewModel::importNov2026Seed,
                                onDeleteTransaction = financeViewModel::deleteTransaction
                            )

                            AppTab.BUDGET -> BudgetScreen(
                                year = selectedYear,
                                month = selectedMonth,
                                budgetStatuses = budgetStatuses,
                                isBusy = isBusy,
                                onPeriodChange = financeViewModel::selectPeriod,
                                onSaveBudget = financeViewModel::saveBudgetCategory
                            )

                            AppTab.RECAP -> RecapScreen(
                                selectedYear = selectedYear,
                                selectedMonth = selectedMonth,
                                recapYear = recapYear,
                                transactions = state.transactions,
                                categorySlices = categorySlices,
                                dailySummaries = dailySummaries,
                                annualRows = annualRows,
                                onPeriodChange = financeViewModel::selectPeriod,
                                onRecapYearChange = financeViewModel::selectRecapYear
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                userEmail = userEmail,
                                userName = userDisplayName,
                                settings = settings,
                                isBusy = isBusy,
                                onSetThemeMode = settingsViewModel::setThemeMode,
                                onSetAccentPalette = settingsViewModel::setAccentPalette,
                                onSetFontChoice = settingsViewModel::setFontChoice,
                                onSetTextSize = settingsViewModel::setTextSizePreset,
                                onSetCardDensity = settingsViewModel::setCardDensity,
                                onSetWalletLayoutStyle = settingsViewModel::setWalletLayoutStyle,
                                onMoveSectionUp = settingsViewModel::moveSectionUp,
                                onMoveSectionDown = settingsViewModel::moveSectionDown,
                                onToggleSectionVisibility = settingsViewModel::toggleSectionVisibility,
                                onResetAppearance = settingsViewModel::resetDefaults,
                                onImportNov2026 = financeViewModel::importNov2026Seed,
                                onSignOut = onSignOut
                            )
                        }

                        if (showQuickAddSheet) {
                            QuickTransactionSheet(
                                budgets = state.budgets,
                                isBusy = isBusy,
                                defaultYear = selectedYear,
                                defaultMonth = selectedMonth,
                                onDismiss = { showQuickAddSheet = false },
                                onSubmit = { type, account, code, catName, amount, note, dateMillis, resetFn ->
                                    financeViewModel.saveTransaction(
                                        type = type,
                                        account = account,
                                        categoryCode = code,
                                        categoryName = catName,
                                        amount = amount,
                                        note = note,
                                        dateMillis = dateMillis,
                                        onSavedResetForm = resetFn
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
