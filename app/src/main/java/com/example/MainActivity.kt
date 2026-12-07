package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.LedgerEntryType
import com.example.data.remote.FarmRepository
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOut
import com.example.ui.components.DaveBrandHeader
import com.example.ui.components.FarmAlertsDialog
import com.example.ui.components.FarmHelpDialog
import com.example.ui.i18n.FarmStrings
import com.example.ui.screens.AddBatchDialog
import com.example.ui.screens.AddLedgerDialog
import com.example.ui.screens.AddYieldDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BatchesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.MeProfileScreen
import com.example.ui.screens.YieldScreen
import com.example.ui.theme.DaveCreamBg
import com.example.ui.theme.DaveGoldAccent
import com.example.ui.theme.DaveGreenDark
import com.example.ui.theme.DaveGreenPrimary
import com.example.ui.theme.DaveLimeSoft
import com.example.ui.theme.DaveFarmTheme
import com.example.ui.viewmodel.DaveFarmViewModel
import com.example.ui.viewmodel.FarmTab
import com.example.ui.viewmodel.UiState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Firebase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DaveFarmTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { })
    } else {
        key(user.uid) {
            DaveFarmShell(
                currentUserId = user.uid,
                userEmail = user.email,
                ownerDisplayName = user.displayName
            )
        }
    }
}

private data class NavDestination(
    val tab: FarmTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun DaveFarmShell(
    currentUserId: String,
    userEmail: String?,
    ownerDisplayName: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: DaveFarmViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                DaveFarmViewModel(
                    repository = FarmRepository(db),
                    currentUserId = currentUserId,
                    ownerDisplayName = ownerDisplayName
                )
            }
        }
    )

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val language by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val batchesState by viewModel.batchesState.collectAsStateWithLifecycle()
    val yieldsState by viewModel.yieldsState.collectAsStateWithLifecycle()
    val ledgerState by viewModel.ledgerState.collectAsStateWithLifecycle()
    val selectedBatchCategory by viewModel.selectedBatchCategory.collectAsStateWithLifecycle()
    val metrics by viewModel.metricsSummary.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var showAddBatchDialog by remember { mutableStateOf(false) }
    var showAddYieldDialog by remember { mutableStateOf(false) }
    var addLedgerInitialType by remember { mutableStateOf<LedgerEntryType?>(null) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }

    if (activeTab != FarmTab.HOME) {
        BackHandler {
            viewModel.selectTab(FarmTab.HOME)
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val batches = (batchesState as? UiState.Success)?.data.orEmpty()
    val yields = (yieldsState as? UiState.Success)?.data.orEmpty()
    val ledger = (ledgerState as? UiState.Success)?.data.orEmpty()
    val hasAnyRecords = batches.isNotEmpty() || yields.isNotEmpty() || ledger.isNotEmpty()

    val destinations = listOf(
        NavDestination(
            tab = FarmTab.HOME,
            label = FarmStrings.tabHome(language),
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            testTag = "nav_home"
        ),
        NavDestination(
            tab = FarmTab.BATCHES,
            label = FarmStrings.tabBatches(language),
            selectedIcon = Icons.Filled.Agriculture,
            unselectedIcon = Icons.Outlined.Agriculture,
            testTag = "nav_batches"
        ),
        NavDestination(
            tab = FarmTab.YIELD,
            label = FarmStrings.tabYield(language),
            selectedIcon = Icons.Filled.WaterDrop,
            unselectedIcon = Icons.Outlined.WaterDrop,
            testTag = "nav_yield"
        ),
        NavDestination(
            tab = FarmTab.LEDGER,
            label = FarmStrings.tabLedger(language),
            selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
            unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
            testTag = "nav_ledger"
        ),
        NavDestination(
            tab = FarmTab.ME,
            label = FarmStrings.tabMe(language),
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person,
            testTag = "nav_me"
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = DaveCreamBg,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = DaveGreenPrimary,
                        contentColor = Color.White,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        destinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DaveGreenDark,
                                    selectedTextColor = DaveGoldAccent,
                                    indicatorColor = DaveLimeSoft,
                                    unselectedIconColor = Color.White.copy(alpha = 0.85f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.85f)
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = DaveGreenPrimary,
                        contentColor = Color.White,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        destinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DaveGreenDark,
                                    selectedTextColor = DaveGoldAccent,
                                    indicatorColor = DaveLimeSoft,
                                    unselectedIconColor = Color.White.copy(alpha = 0.85f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.85f)
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    DaveBrandHeader(
                        language = language,
                        attentionCount = metrics.attentionBatchCount,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onOpenHelp = { showHelpDialog = true },
                        onOpenAlerts = { showAlertsDialog = true }
                    )

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (activeTab) {
                            FarmTab.HOME -> HomeScreen(
                                language = language,
                                profile = profile,
                                batches = batches,
                                metrics = metrics,
                                hasAnyRecords = hasAnyRecords,
                                isMutating = isMutating,
                                onOpenDivision = { category -> viewModel.openBatchesWithFilter(category) },
                                onOpenAddBatch = { showAddBatchDialog = true },
                                onOpenLogYield = { showAddYieldDialog = true },
                                onOpenAddLedger = { addLedgerInitialType = LedgerEntryType.INCOME },
                                onOpenLedgerTab = { viewModel.selectTab(FarmTab.LEDGER) },
                                onOpenYieldTab = { viewModel.selectTab(FarmTab.YIELD) },
                                onOpenHelp = { showHelpDialog = true },
                                onSeedStarterData = { viewModel.seedStarterData() }
                            )
                            FarmTab.BATCHES -> BatchesScreen(
                                language = language,
                                batchesState = batchesState,
                                selectedCategory = selectedBatchCategory,
                                onSelectCategory = { viewModel.setBatchCategoryFilter(it) },
                                onOpenAddBatch = { showAddBatchDialog = true },
                                onCycleHealthStatus = { batch, next -> viewModel.updateBatchStatus(batch, next) },
                                onDeleteBatch = { viewModel.deleteBatch(it) }
                            )
                            FarmTab.YIELD -> YieldScreen(
                                language = language,
                                yieldsState = yieldsState,
                                metrics = metrics,
                                onOpenLogYield = { showAddYieldDialog = true },
                                onDeleteYield = { viewModel.deleteYield(it) }
                            )
                            FarmTab.LEDGER -> LedgerScreen(
                                language = language,
                                ledgerState = ledgerState,
                                metrics = metrics,
                                onOpenAddLedger = { addLedgerInitialType = LedgerEntryType.INCOME },
                                onDeleteLedgerEntry = { viewModel.deleteLedgerEntry(it) }
                            )
                            FarmTab.ME -> MeProfileScreen(
                                language = language,
                                currentUserId = currentUserId,
                                userEmail = userEmail,
                                profile = profile,
                                metrics = metrics,
                                isMutating = isMutating,
                                onUpdateProfile = { farm, owner, loc, lang, done ->
                                    viewModel.updateProfileDetails(farm, owner, loc, lang, done)
                                },
                                onQuickAddLedger = { type -> addLedgerInitialType = type },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onSignOut = { signOut(credentialManager, scope) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddBatchDialog) {
        AddBatchDialog(
            language = language,
            isSaving = isMutating,
            onDismiss = { showAddBatchDialog = false },
            onConfirm = { name, category, quantity, unit, status, notes ->
                viewModel.addBatch(name, category, quantity, unit, status, notes) {
                    showAddBatchDialog = false
                }
            }
        )
    }

    if (showAddYieldDialog) {
        AddYieldDialog(
            language = language,
            batches = batches,
            isSaving = isMutating,
            onDismiss = { showAddYieldDialog = false },
            onConfirm = { batchId, batchName, category, amount, unit, notes ->
                viewModel.addYield(batchId, batchName, category, amount, unit, notes) {
                    showAddYieldDialog = false
                }
            }
        )
    }

    val initialLedgerType = addLedgerInitialType
    if (initialLedgerType != null) {
        AddLedgerDialog(
            language = language,
            initialType = initialLedgerType,
            isSaving = isMutating,
            onDismiss = { addLedgerInitialType = null },
            onConfirm = { title, entryType, category, amountMYR, partyName, notes ->
                viewModel.addLedgerEntry(title, entryType, category, amountMYR, partyName, notes) {
                    addLedgerInitialType = null
                }
            }
        )
    }

    if (showHelpDialog) {
        FarmHelpDialog(
            language = language,
            onDismiss = { showHelpDialog = false }
        )
    }

    if (showAlertsDialog) {
        FarmAlertsDialog(
            language = language,
            batches = batches,
            metrics = metrics,
            onGoToBatches = { viewModel.selectTab(FarmTab.BATCHES) },
            onDismiss = { showAlertsDialog = false }
        )
    }
}
