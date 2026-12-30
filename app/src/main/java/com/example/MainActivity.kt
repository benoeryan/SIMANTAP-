package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.FirestoreSyncRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutWithCredentials
import com.example.data.model.AppLanguage
import com.example.data.model.PortalMode
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.SimantapRepository
import com.example.data.seed.SeedData
import com.example.data.theme.AppThemeConfig
import com.example.data.theme.ThemeConfigRepository
import com.example.ui.SimantapViewModel
import com.example.ui.components.AdaptiveCenteredPane
import com.example.ui.components.PortalTopBar
import com.example.ui.components.WindowTier
import com.example.ui.components.resolveWindowTier
import com.example.ui.screens.AdminDocJobMatchingTab
import com.example.ui.screens.AdminDocMitraTab
import com.example.ui.screens.AdminDocRirekishoTab
import com.example.ui.screens.AdminSiswaMasterTab
import com.example.ui.screens.AssessmentModuleTab
import com.example.ui.screens.BrandStudioModalContent
import com.example.ui.screens.CandidatesCloudTab
import com.example.ui.screens.DepartureFinancingTab
import com.example.ui.screens.FinancingContractTab
import com.example.ui.screens.LandingAuthScreen
import com.example.ui.screens.MarketingDashboardTab
import com.example.ui.screens.MarketingLeadsTab
import com.example.ui.screens.MarketingTeamCampaignsTab
import com.example.ui.screens.MedicalCheckupTab
import com.example.ui.screens.MitraDashboardTab
import com.example.ui.screens.MitraSubmitJobTab
import com.example.ui.screens.MitraSubmitStudentTab
import com.example.ui.screens.MitraTrackerTab
import com.example.ui.screens.StudentJobsTab
import com.example.ui.screens.StudentProfileTab
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.SimantapTheme
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

import kotlinx.coroutines.launch

private data class PortalTabItem(
    val label: String,
    val labelJa: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeRepo = remember { ThemeConfigRepository(applicationContext) }
            val themeConfig by themeRepo.themeConfig.collectAsStateWithLifecycle()
            SimantapTheme(themeConfig = themeConfig) {
                SimantapRoot(themeRepo = themeRepo, themeConfig = themeConfig)
            }
        }
    }
}

@Composable
fun SimantapRoot(
    themeRepo: ThemeConfigRepository,
    themeConfig: AppThemeConfig
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var pendingPortal by rememberSaveable { mutableStateOf(PortalMode.ADMIN_SISWA) }
    var landingLanguage by rememberSaveable { mutableStateOf(AppLanguage.ID) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val showcaseSnapshot = remember { SeedData.initialSnapshot() }

    val triggerGoogleSignIn: (PortalMode) -> Unit = { portal ->
        pendingPortal = portal
        authError = null
        isSigningIn = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {
                isSigningIn = false
                authError = null
            },
            onAuthError = { msg ->
                isSigningIn = false
                authError = msg
            },
            onAuthCancelled = {
                isSigningIn = false
            }
        )
    }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { },
                onUnauthenticated = { }
            )
        }
    }

    val user = currentUser
    if (user == null) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Slate50
        ) { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
            ) {
                LandingAuthScreen(
                    snapshot = showcaseSnapshot,
                    language = landingLanguage,
                    isSigningIn = isSigningIn,
                    authError = authError,
                    onToggleLanguage = {
                        landingLanguage = if (landingLanguage == AppLanguage.ID) AppLanguage.JA else AppLanguage.ID
                    },
                    onClearAuthError = { authError = null },
                    onRequestGoogleSignIn = triggerGoogleSignIn
                )
            }
        }
        return
    }

    key(user.uid) {
        val viewModel: SimantapViewModel = viewModel(
            key = user.uid,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                    }
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    SimantapViewModel(
                        repository = SimantapRepository(app),
                        firestoreSync = FirestoreSyncRepository(db),
                        currentUserId = user.uid
                    )
                }
            }
        )

        LaunchedEffect(user.uid) {
            viewModel.bindFirebaseUser(user, pendingPortal)
            themeRepo.syncFromCloud(user.uid)
        }

        SimantapAuthenticatedApp(
            firebaseUserUid = user.uid,
            fallbackUser = UserProfile(
                uid = user.uid,
                email = user.email.orEmpty(),
                displayName = user.displayName ?: "Pengguna IJEF",
                role = UserRole.ADMIN,
                isSuperAdmin = true
            ),
            viewModel = viewModel,
            themeRepo = themeRepo,
            themeConfig = themeConfig,
            onSignOut = {
                viewModel.stopCloudSync()
                signOutWithCredentials(credentialManager, scope)
            }
        )
    }
}

@Composable
private fun SimantapAuthenticatedApp(
    firebaseUserUid: String,
    fallbackUser: UserProfile,
    viewModel: SimantapViewModel,
    themeRepo: ThemeConfigRepository,
    themeConfig: AppThemeConfig,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val appScope = rememberCoroutineScope()
    var showBrandStudio by remember { mutableStateOf(false) }
    var isPublishingBrand by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val user = uiState.user ?: fallbackUser

    var selectedTab by rememberSaveable(uiState.activePortal) { mutableIntStateOf(0) }
    var showAddStudentSheet by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    val tabs = remember(uiState.activePortal) {
        when (uiState.activePortal) {
            PortalMode.ADMIN_SISWA -> listOf(
                PortalTabItem("Siswa", "生徒", Icons.Default.People),
                PortalTabItem("MCU", "健診", Icons.Default.HealthAndSafety),
                PortalTabItem("Asesmen", "適性", Icons.Default.Psychology),
                PortalTabItem("Dana", "資金", Icons.Default.AccountBalanceWallet),
                PortalTabItem("Cloud", "候補者", Icons.Default.CloudDone)
            )
            PortalMode.ADMIN_DOC -> listOf(
                PortalTabItem("CV JIS", "履歴書", Icons.Default.Description),
                PortalTabItem("Matching", "求人", Icons.Default.WorkOutline),
                PortalTabItem("Biaya", "費用", Icons.Default.AccountBalanceWallet),
                PortalTabItem("Mitra", "提携", Icons.Default.Groups)
            )
            PortalMode.MARKETING_CRM -> listOf(
                PortalTabItem("Dashboard", "分析", Icons.Default.Dashboard),
                PortalTabItem("Pipeline", "見込客", Icons.Default.TrackChanges),
                PortalTabItem("Tim & Promo", "施策", Icons.Default.Leaderboard)
            )
            PortalMode.MITRA_PORTAL -> listOf(
                PortalTabItem("Ringkasan", "概要", Icons.Default.Dashboard),
                PortalTabItem("Siswa+", "生徒登録", Icons.Default.GroupAdd),
                PortalTabItem("Job+", "求人登録", Icons.Default.WorkOutline),
                PortalTabItem("Tracker", "状況", Icons.Default.AssignmentTurnedIn)
            )
            PortalMode.SISWA_PORTAL -> listOf(
                PortalTabItem("Profil", "情報", Icons.Default.Person),
                PortalTabItem("Asesmen", "適性", Icons.Default.Psychology),
                PortalTabItem("Dana", "資金", Icons.Default.AccountBalanceWallet),
                PortalTabItem("Lowongan", "求人", Icons.Default.WorkOutline)
            )
        }
    }

    val portalTitle = when (uiState.activePortal) {
        PortalMode.ADMIN_SISWA -> "Admin Siswa (SIM-SB)"
        PortalMode.ADMIN_DOC -> "Admin Doc (CV JIS)"
        PortalMode.MARKETING_CRM -> "Marketing & CRM"
        PortalMode.MITRA_PORTAL -> "Portal Mitra LPK"
        PortalMode.SISWA_PORTAL -> "Portal Calon Siswa"
    }

    val showFab = uiState.activePortal == PortalMode.ADMIN_SISWA && selectedTab == 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val windowTier = resolveWindowTier(maxWidth)
        val useRail = windowTier != WindowTier.COMPACT

        Scaffold(
            containerColor = Slate50,
            contentWindowInsets = WindowInsets.navigationBars,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Box(modifier = Modifier.statusBarsPadding()) {
                    PortalTopBar(
                        title = portalTitle,
                        subtitle = user.displayName,
                        user = user,
                        language = uiState.language,
                        activePortal = uiState.activePortal,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onSwitchPortal = {
                            selectedTab = 0
                            viewModel.switchPortal(it)
                        },
                        onLogout = onSignOut,
                        onResetData = { showResetDialog = true },
                        onOpenBrandStudio = { showBrandStudio = true },
                        cloudSyncStatus = uiState.cloudSyncStatus
                    )
                }
            },
            floatingActionButton = {
                if (showFab) {
                    FloatingActionButton(
                        onClick = { showAddStudentSheet = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_student_fab")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Siswa")
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = Color.White) {
                        tabs.forEachIndexed { idx, item ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = {
                                    Text(if (uiState.language == AppLanguage.JA) item.labelJa else item.label)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Indigo600,
                                    selectedTextColor = Indigo600,
                                    indicatorColor = Indigo100,
                                    unselectedIconColor = Slate500,
                                    unselectedTextColor = Slate500
                                )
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
                        containerColor = Color.White,
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Crimson600),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "IJEF",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                            }
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        tabs.forEachIndexed { idx, item ->
                            NavigationRailItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = {
                                    Text(
                                        text = if (uiState.language == AppLanguage.JA) item.labelJa else item.label,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Indigo600,
                                    selectedTextColor = Indigo600,
                                    indicatorColor = Indigo100,
                                    unselectedIconColor = Slate500,
                                    unselectedTextColor = Slate500
                                )
                            )
                        }
                    }
                    VerticalDivider(color = Slate200)
                }

                AdaptiveCenteredPane(
                    maxWidth = if (windowTier == WindowTier.EXPANDED) 1160.dp else 960.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    when (uiState.activePortal) {
                        PortalMode.ADMIN_SISWA -> when (selectedTab) {
                            0 -> AdminSiswaMasterTab(
                                snapshot = snapshot,
                                language = uiState.language,
                                onSelectStudent = viewModel::selectStudent,
                                onSaveStudent = viewModel::saveStudent,
                                showAddSheet = showAddStudentSheet,
                                onDismissAddSheet = { showAddStudentSheet = false },
                                onJumpTab = { selectedTab = it }
                            )
                            1 -> MedicalCheckupTab(snapshot, uiState.selectedStudentId, viewModel)
                            2 -> AssessmentModuleTab(snapshot, uiState.selectedStudentId, showStudentPicker = true, viewModel = viewModel)
                            3 -> FinancingContractTab(snapshot, uiState.selectedStudentId, uiState.language, isAdmin = true, viewModel = viewModel)
                            else -> CandidatesCloudTab(
                                currentUserId = firebaseUserUid,
                                onMessage = viewModel::showMessage
                            )
                        }
                        PortalMode.ADMIN_DOC -> when (selectedTab) {
                            0 -> AdminDocRirekishoTab(snapshot, uiState.language, viewModel)
                            1 -> AdminDocJobMatchingTab(snapshot, uiState.selectedStudentId, viewModel)
                            2 -> DepartureFinancingTab(snapshot)
                            else -> AdminDocMitraTab(snapshot, viewModel)
                        }
                        PortalMode.MARKETING_CRM -> when (selectedTab) {
                            0 -> MarketingDashboardTab(snapshot)
                            1 -> MarketingLeadsTab(snapshot, viewModel)
                            else -> MarketingTeamCampaignsTab(snapshot, viewModel)
                        }
                        PortalMode.MITRA_PORTAL -> when (selectedTab) {
                            0 -> MitraDashboardTab(snapshot, user, uiState.selectedStudentId, viewModel)
                            1 -> MitraSubmitStudentTab(viewModel)
                            2 -> MitraSubmitJobTab(viewModel)
                            else -> MitraTrackerTab(snapshot, user)
                        }
                        PortalMode.SISWA_PORTAL -> when (selectedTab) {
                            0 -> StudentProfileTab(snapshot, uiState.selectedStudentId, viewModel)
                            1 -> AssessmentModuleTab(snapshot, uiState.selectedStudentId, showStudentPicker = false, viewModel = viewModel)
                            2 -> FinancingContractTab(snapshot, uiState.selectedStudentId, uiState.language, isAdmin = false, viewModel = viewModel)
                            else -> StudentJobsTab(snapshot, uiState.selectedStudentId, viewModel)
                        }
                    }
                }
            }
        }
    }

    if (showBrandStudio) {
        Dialog(
            onDismissRequest = { if (!isPublishingBrand) showBrandStudio = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            BrandStudioModalContent(
                currentConfig = themeConfig,
                isPublishing = isPublishingBrand,
                onDismiss = { showBrandStudio = false },
                onPublish = { updated ->
                    isPublishingBrand = true
                    appScope.launch {
                        val res = themeRepo.publishConfig(updated, firebaseUserUid)
                        isPublishingBrand = false
                        res.onSuccess {
                            showBrandStudio = false
                            viewModel.showMessage("Branding berhasil dipublikasikan & disinkronkan ke Firestore.")
                        }.onFailure { err ->
                            viewModel.showMessage("Tema diterapkan lokal. Gagal sinkron cloud: ${err.localizedMessage}")
                        }
                    }
                },
                onResetDefault = {
                    val reset = themeRepo.resetToDefaultLocal()
                    appScope.launch {
                        themeRepo.publishConfig(reset, firebaseUserUid)
                        viewModel.showMessage("Warna & branding dikembalikan ke default IJEF (#DC2626).")
                    }
                }
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Sinkronkan Ulang Data Asli?") },
            text = {
                Text("Dataset lokal akan dimuat ulang ke data asli bawaan dan disinkronkan ke Firebase Firestore Anda.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetToSeedData()
                        showResetDialog = false
                    }
                ) {
                    Text("Sinkronkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
