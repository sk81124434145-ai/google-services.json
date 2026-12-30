package com.example

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.DeviceMonitor
import com.example.data.DeviceTelemetry
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.data.KeyVerificationOutcome
import com.example.data.PredictorRepository
import com.example.data.TimerInterval
import com.example.data.UiState
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.overlay.OverlayController
import com.example.ui.components.BlinkingApiOnlineBadge
import com.example.ui.components.ConnectUidLedBadge
import com.example.ui.components.ConnectedUserProfileAvatarButton
import com.example.ui.components.ConnectedUserProfileDialog
import com.example.ui.components.JarvisHudBackground
import com.example.ui.components.LoopingVideoBackdrop
import com.example.ui.screens.AccessKeyGateScreen
import com.example.ui.screens.AdminDashboardPage
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BigSmallPredictionScreen
import com.example.ui.screens.DeviceNotSupportedScreen
import com.example.ui.screens.GameDashboardScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.NumberPredictionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PredictorTheme
import com.example.ui.theme.StatusConnectedBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import com.example.viewmodel.AppDestination
import com.example.viewmodel.HubTab
import com.example.viewmodel.PredictorViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        allowScreenshotsAlways()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            PredictorTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    LoopingVideoBackdrop(
                        rawResId = R.raw.bg_neon_tunnel,
                        modifier = Modifier.fillMaxSize()
                    )
                    PredictorRoot(
                        onAllowScreenCaptureChanged = { _ ->
                            allowScreenshotsAlways()
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        allowScreenshotsAlways()
    }

    private fun allowScreenshotsAlways() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(true)
        }
    }

    private fun isRunningOnEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT.lowercase()
        val model = Build.MODEL.lowercase()
        val hardware = Build.HARDWARE.lowercase()
        val product = Build.PRODUCT.lowercase()
        val device = Build.DEVICE.lowercase()
        val board = Build.BOARD.lowercase()
        val brand = Build.BRAND.lowercase()
        val manufacturer = Build.MANUFACTURER.lowercase()

        return fingerprint.startsWith("generic") ||
            fingerprint.startsWith("unknown") ||
            fingerprint.contains("emulator") ||
            fingerprint.contains("cuttlefish") ||
            fingerprint.contains("vsoc") ||
            model.contains("google_sdk") ||
            model.contains("emulator") ||
            model.contains("android sdk built for") ||
            model.contains("cuttlefish") ||
            model.contains("vsoc") ||
            hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            hardware.contains("cutf") ||
            hardware.contains("vsoc") ||
            product.contains("sdk_gphone") ||
            product.contains("google_sdk") ||
            product.contains("emulator") ||
            product.contains("simulator") ||
            product.contains("cf_x86") ||
            product.contains("cf_arm") ||
            product.contains("aosp_cf") ||
            product.contains("sdk_x86") ||
            product.contains("vbox86p") ||
            device.startsWith("generic") ||
            device.startsWith("emulator") ||
            device.startsWith("emu64") ||
            device.contains("vsoc") ||
            board.contains("goldfish") ||
            board.contains("ranchu") ||
            board.contains("cutf") ||
            board.contains("vsoc") ||
            manufacturer.contains("genymotion") ||
            (brand.startsWith("generic") && device.startsWith("generic"))
    }
}

@Composable
private fun PredictorRoot(
    onAllowScreenCaptureChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val firebaseReady = remember(context) {
        try {
            FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
        } catch (_: Exception) {
            false
        }
    }

    if (!firebaseReady) {
        LaunchedEffect(Unit) { onAllowScreenCaptureChanged(false) }
        FirebaseConfigMissingScreen()
        return
    }

    val auth = Firebase.auth
    val authFlow = remember(auth) { auth.authStateFlow() }
    val flowUser by authFlow.collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var immediateUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }
    LaunchedEffect(flowUser) {
        immediateUser = flowUser
    }
    var returnToAdminAfterSignIn by rememberSaveable { mutableStateOf(false) }
    var pendingKeyAfterSignIn by rememberSaveable { mutableStateOf<String?>(null) }

    val user = flowUser ?: immediateUser ?: auth.currentUser
    if (user == null) {
        LaunchedEffect(Unit) { onAllowScreenCaptureChanged(false) }
        AuthScreen(
            adminLoginPending = returnToAdminAfterSignIn,
            onPrepareAdminLogin = {
                returnToAdminAfterSignIn = true
                pendingKeyAfterSignIn = null
            },
            onPrepareUserLogin = {
                returnToAdminAfterSignIn = false
                pendingKeyAfterSignIn = null
            },
            onPrepareKeyLogin = { keyCode ->
                returnToAdminAfterSignIn = false
                pendingKeyAfterSignIn = keyCode
            },
            onAuthSuccess = {
                immediateUser = auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedPredictorApp(
                user = user,
                startInAdmin = returnToAdminAfterSignIn,
                pendingKeyCode = pendingKeyAfterSignIn,
                onConsumeStartInAdmin = { returnToAdminAfterSignIn = false },
                onConsumePendingKey = { pendingKeyAfterSignIn = null },
                onRequestAdminAccountSwitch = {
                    returnToAdminAfterSignIn = true
                    pendingKeyAfterSignIn = null
                },
                onAllowScreenCaptureChanged = onAllowScreenCaptureChanged,
                onSignedOut = {
                    onAllowScreenCaptureChanged(false)
                    immediateUser = null
                    pendingKeyAfterSignIn = null
                }
            )
        }
    }
}

@Composable
private fun FirebaseConfigMissingScreen() {
    JarvisHudBackground {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Firebase configuration missing",
                tint = StatusDisconnectedRed,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "FIREBASE CONFIG MISSING",
                style = MaterialTheme.typography.headlineMedium,
                color = HyperCyan
            )
            Text(
                text = "This APK was compiled without app/google-services.json. Add app/google-services.json to your repository (or GitHub Secret GOOGLE_SERVICES_JSON) and rebuild the APK so Google Sign-In and Firestore can initialize.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun AuthenticatedPredictorApp(
    user: FirebaseUser,
    startInAdmin: Boolean,
    pendingKeyCode: String?,
    onConsumeStartInAdmin: () -> Unit,
    onConsumePendingKey: () -> Unit,
    onRequestAdminAccountSwitch: () -> Unit,
    onAllowScreenCaptureChanged: (Boolean) -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val initialPendingKey = remember(user.uid) { pendingKeyCode?.takeIf { it.isNotBlank() } }

    val viewModel: PredictorViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PredictorViewModel(
                    repository = PredictorRepository(db),
                    databaseId = databaseId,
                    currentUserId = user.uid,
                    userEmail = user.email,
                    emailVerified = user.isEmailVerified,
                    userDisplayName = user.displayName ?: user.email?.substringBefore("@") ?: "Operator",
                    startInAdmin = startInAdmin,
                    hasPendingKeyToVerify = initialPendingKey != null
                )
            }
        }
    )

    LaunchedEffect(startInAdmin) {
        if (startInAdmin) {
            onConsumeStartInAdmin()
        }
    }

    var telemetry by remember { mutableStateOf(DeviceMonitor.initialPlaceholder()) }
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminCheckDone by viewModel.adminCheckDone.collectAsStateWithLifecycle()
    val activeKeyCode by viewModel.activeKeyCode.collectAsStateWithLifecycle()
    val boundPlayerName by viewModel.activeBoundPlayerName.collectAsStateWithLifecycle()
    val boundGameUid by viewModel.activeBoundGameUid.collectAsStateWithLifecycle()
    val keyVerification by viewModel.keyVerification.collectAsStateWithLifecycle()
    val historyState by viewModel.gameHistoryState.collectAsStateWithLifecycle()
    val adminKeysState by viewModel.adminKeysState.collectAsStateWithLifecycle()
    val connectedDevicesState by viewModel.connectedDevicesState.collectAsStateWithLifecycle()
    val backendHealth by viewModel.backendHealth.collectAsStateWithLifecycle()
    val isCheckingBackend by viewModel.isCheckingBackend.collectAsStateWithLifecycle()
    val isRecheckingPermission by viewModel.isRecheckingPermission.collectAsStateWithLifecycle()
    val isAdminMutating by viewModel.isAdminMutating.collectAsStateWithLifecycle()
    val lastGeneratedKey by viewModel.lastGeneratedKey.collectAsStateWithLifecycle()
    val adminFeedback by viewModel.adminFeedback.collectAsStateWithLifecycle()

    // Screenshots & screen recording are allowed across all screens.
    val unlockedWithKey = !activeKeyCode.isNullOrBlank() && (
        destination is AppDestination.WelcomeSequence ||
            destination is AppDestination.MainHub ||
            destination is AppDestination.GameInterface
        )
    LaunchedEffect(unlockedWithKey) {
        onAllowScreenCaptureChanged(true)
        if (!unlockedWithKey) {
            OverlayController.stopOverlay(context)
        }
    }

    LaunchedEffect(user.uid) {
        val loaded = withContext(Dispatchers.IO) { DeviceMonitor.readTelemetry(context) }
        telemetry = loaded
        viewModel.syncDeviceTelemetry(loaded)
        if (initialPendingKey != null) {
            onConsumePendingKey()
            viewModel.verifyAccessKey(initialPendingKey, loaded)
        }
    }

    val refreshTelemetry: () -> Unit = {
        scope.launch {
            val loaded = withContext(Dispatchers.IO) { DeviceMonitor.readTelemetry(context) }
            telemetry = loaded
            viewModel.syncDeviceTelemetry(loaded)
        }
    }

    val performSignOut: () -> Unit = {
        signOutUser(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = onSignedOut
        )
    }

    val performAdminAccountSwitch: () -> Unit = {
        onRequestAdminAccountSwitch()
        signOutUser(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = onSignedOut
        )
    }

    AnimatedContent(
        targetState = destination,
        transitionSpec = {
            (fadeIn(tween(320)) + scaleIn(initialScale = 0.96f, animationSpec = tween(320)))
                .togetherWith(fadeOut(tween(240)))
        },
        label = "predictor_route_transition"
    ) { target ->
        when (target) {
            AppDestination.LoadingSession -> {
                JarvisHudBackground {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = NeonBlue)
                        Text(
                            text = "SYNCING HOLOGRAPHIC SESSION...",
                            style = MaterialTheme.typography.labelMedium,
                            color = HyperCyan
                        )
                    }
                }
            }

            AppDestination.DeviceNotSupported -> {
                DeviceNotSupportedScreen(
                    telemetry = telemetry,
                    userEmail = user.email,
                    isChecking = isRecheckingPermission,
                    onRecheckPermission = viewModel::recheckDevicePermission,
                    onSignOut = performSignOut
                )
            }

            AppDestination.KeyGate -> {
                AccessKeyGateScreen(
                    userEmail = user.email,
                    activeKeyCode = activeKeyCode,
                    isAdmin = isAdmin,
                    verificationOutcome = keyVerification,
                    onVerifyKey = { code -> viewModel.verifyAccessKey(code, telemetry) },
                    onClearError = viewModel::clearKeyVerificationError,
                    onOpenAdminPanel = viewModel::openStandaloneAdmin,
                    onSignOut = performSignOut,
                    embeddedInHub = false
                )
            }

            AppDestination.WelcomeSequence -> {
                WelcomeScreen(
                    activeKeyCode = activeKeyCode,
                    boundPlayerName = boundPlayerName,
                    boundGameUid = boundGameUid,
                    onFinished = viewModel::onWelcomeAnimationFinished
                )
            }

            AppDestination.StandaloneAdmin -> {
                AdminDashboardPage(
                    currentAdminUid = user.uid,
                    userEmail = user.email,
                    isAdmin = isAdmin,
                    adminCheckDone = adminCheckDone,
                    keysState = adminKeysState,
                    connectedDevicesState = connectedDevicesState,
                    backendHealth = backendHealth,
                    isCheckingBackend = isCheckingBackend,
                    isMutating = isAdminMutating,
                    lastGeneratedKey = lastGeneratedKey,
                    feedback = adminFeedback,
                    onCreateKey = viewModel::createAccessKey,
                    onExpireKey = viewModel::expireAccessKey,
                    onRevokeKey = viewModel::revokeAccessKey,
                    onReactivateKey = viewModel::reactivateAccessKey,
                    onDeleteKey = viewModel::deleteAccessKey,
                    onSetDevicePermission = viewModel::setDevicePermission,
                    onRevokeDevice = viewModel::revokeConnectedDevice,
                    onRunBackendVerification = viewModel::runBackendVerification,
                    onDismissFeedback = viewModel::dismissAdminFeedback,
                    onAdminReauthenticate = performAdminAccountSwitch,
                    onBack = viewModel::navigateBackFromStandaloneAdmin
                )
            }

            is AppDestination.GameInterface -> {
                val entries = (historyState as? UiState.Success)?.data.orEmpty()
                GameDetailScreen(
                    game = target.game,
                    history = entries,
                    onBack = viewModel::closeGameToDashboard,
                    onRecordResult = { period, interval, outcome, digit, source, note ->
                        viewModel.recordGameResult(
                            game = target.game,
                            periodCode = period,
                            timerInterval = interval,
                            outcome = outcome,
                            resultNumber = digit,
                            sourceType = source,
                            note = note
                        )
                    },
                    onDeleteEntry = viewModel::deleteGameResult
                )
            }

            is AppDestination.MainHub -> {
                val entries = (historyState as? UiState.Success)?.data.orEmpty()
                MainHubScaffold(
                    activeTab = target.tab,
                    telemetry = telemetry,
                    userEmail = user.email,
                    activeKeyCode = activeKeyCode,
                    boundPlayerName = boundPlayerName,
                    boundGameUid = boundGameUid,
                    isAdmin = isAdmin,
                    historyEntries = entries,
                    keyVerification = keyVerification,
                    onSelectTab = viewModel::selectHubTab,
                    onSelectGame = viewModel::openGame,
                    onRecordResult = { game, period, interval, outcome, digit, source, note ->
                        viewModel.recordGameResult(
                            game = game,
                            periodCode = period,
                            timerInterval = interval,
                            outcome = outcome,
                            resultNumber = digit,
                            sourceType = source,
                            note = note
                        )
                    },
                    onDeleteEntry = viewModel::deleteGameResult,
                    onRefreshTelemetry = refreshTelemetry,
                    onVerifyKey = { code -> viewModel.verifyAccessKey(code, telemetry) },
                    onClearKeyError = viewModel::clearKeyVerificationError,
                    onOpenAdminDashboard = viewModel::openStandaloneAdmin,
                    onSignOut = performSignOut
                )
            }
        }
    }
}

private data class NavItemSpec(
    val tab: HubTab,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
private fun MainHubScaffold(
    activeTab: HubTab,
    telemetry: DeviceTelemetry,
    userEmail: String?,
    activeKeyCode: String?,
    boundPlayerName: String?,
    boundGameUid: String?,
    isAdmin: Boolean,
    historyEntries: List<GameHistoryEntry>,
    keyVerification: KeyVerificationOutcome,
    onSelectTab: (HubTab) -> Unit,
    onSelectGame: (GameModule) -> Unit,
    onRecordResult: (
        game: GameModule,
        periodCode: String,
        interval: TimerInterval,
        outcome: String,
        digit: Int,
        sourceType: String,
        note: String
    ) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onRefreshTelemetry: () -> Unit,
    onVerifyKey: (String) -> Unit,
    onClearKeyError: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignOut: () -> Unit
) {
    val navItems = remember {
        listOf(
            NavItemSpec(HubTab.HOME, "Home", Icons.Default.Home, "nav_tab_home"),
            NavItemSpec(HubTab.NUMBERS, "Numbers", Icons.Default.Numbers, "nav_tab_numbers"),
            NavItemSpec(HubTab.BIG_SMALL, "Big Small", Icons.Default.CompareArrows, "nav_tab_big_small"),
            NavItemSpec(HubTab.HISTORY, "History", Icons.Default.History, "nav_tab_history"),
            NavItemSpec(HubTab.SETTINGS, "Settings", Icons.Default.Settings, "nav_tab_settings")
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        JarvisHudBackground {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    PredictorTopHudBar(
                        telemetry = telemetry,
                        activeKeyCode = activeKeyCode,
                        boundPlayerName = boundPlayerName,
                        boundGameUid = boundGameUid,
                        isAdmin = isAdmin,
                        onOpenAdminPanel = onOpenAdminDashboard,
                        onSignOut = onSignOut
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = VoidDeep.copy(alpha = 0.96f),
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navItems.forEach { item ->
                                NavigationBarItem(
                                    selected = activeTab == item.tab,
                                    onClick = { onSelectTab(item.tab) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianBlack,
                                        selectedTextColor = HyperCyan,
                                        indicatorColor = NeonBlue,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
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
                            containerColor = VoidDeep.copy(alpha = 0.96f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navItems.forEach { item ->
                                NavigationRailItem(
                                    selected = activeTab == item.tab,
                                    onClick = { onSelectTab(item.tab) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianBlack,
                                        selectedTextColor = HyperCyan,
                                        indicatorColor = NeonBlue,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                (fadeIn(tween(240)) + scaleIn(initialScale = 0.98f, animationSpec = tween(240)))
                                    .togetherWith(fadeOut(tween(180)))
                            },
                            label = "predictor_hub_tab_transition"
                        ) { tab ->
                            when (tab) {
                                HubTab.HOME -> {
                                    GameDashboardScreen(
                                        telemetry = telemetry,
                                        activeKeyCode = activeKeyCode,
                                        boundPlayerName = boundPlayerName,
                                        boundGameUid = boundGameUid,
                                        isAdmin = isAdmin,
                                        historyEntries = historyEntries,
                                        onSelectGame = onSelectGame,
                                        onRecordResult = onRecordResult,
                                        onOpenNumbersTab = { onSelectTab(HubTab.NUMBERS) },
                                        onOpenBigSmallTab = { onSelectTab(HubTab.BIG_SMALL) },
                                        onOpenHistoryTab = { onSelectTab(HubTab.HISTORY) },
                                        onOpenAdminPanel = onOpenAdminDashboard,
                                        onSignOut = onSignOut,
                                        userEmail = userEmail
                                    )
                                }

                                HubTab.NUMBERS -> {
                                    NumberPredictionScreen(
                                        historyEntries = historyEntries,
                                        onRecordResult = onRecordResult
                                    )
                                }

                                HubTab.BIG_SMALL -> {
                                    BigSmallPredictionScreen(
                                        historyEntries = historyEntries,
                                        onRecordResult = onRecordResult
                                    )
                                }

                                HubTab.HISTORY -> {
                                    HistoryScreen(
                                        historyEntries = historyEntries,
                                        onDeleteEntry = onDeleteEntry
                                    )
                                }

                                HubTab.SETTINGS -> {
                                    SettingsScreen(
                                        telemetry = telemetry,
                                        userEmail = userEmail,
                                        activeKeyCode = activeKeyCode,
                                        boundPlayerName = boundPlayerName,
                                        boundGameUid = boundGameUid,
                                        isAdmin = isAdmin,
                                        keyVerification = keyVerification,
                                        onRefreshTelemetry = onRefreshTelemetry,
                                        onVerifyKey = onVerifyKey,
                                        onClearKeyError = onClearKeyError,
                                        onOpenAdminDashboard = onOpenAdminDashboard,
                                        onSignOut = onSignOut
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PredictorTopHudBar(
    telemetry: DeviceTelemetry,
    activeKeyCode: String?,
    boundPlayerName: String?,
    boundGameUid: String?,
    isAdmin: Boolean,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit
) {
    var showProfileDialog by remember { mutableStateOf(false) }
    val apiOnline = telemetry.networkConnected
    val indicatorColor = if (apiOnline) NeonGreen else StatusDisconnectedRed
    val adminColor = if (isAdmin) StatusVerifiedCyan else NeonBlue
    val topBarContextForName = LocalContext.current
    val savedLocalName = remember(topBarContextForName, boundPlayerName) {
        com.example.data.PlayerProfileStore.getSavedName(topBarContextForName)
    }
    val effectivePlayerName = boundPlayerName?.takeIf { it.isNotBlank() } ?: savedLocalName
    val topHeading = if (!effectivePlayerName.isNullOrBlank()) {
        "WELCOME TO ${effectivePlayerName.uppercase()}"
    } else {
        stringResource(R.string.brand_header)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(VoidDeep.copy(alpha = 0.92f))
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Image(
                    painter = painterResource(id = R.drawable.img_predictor_logo_v5),
                    contentDescription = "Predictor 5.0 Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, indicatorColor, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(indicatorColor)
                        .border(1.5.dp, VoidDeep, CircleShape)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = topHeading,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = HyperCyan,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "OFFICIAL 5.0",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = NeonGreen
                        ),
                        maxLines = 1
                    )
                    if (!boundGameUid.isNullOrBlank()) {
                        ConnectUidLedBadge(gameUid = boundGameUid, compact = true)
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isAdmin) {
                Surface(
                    onClick = onOpenAdminPanel,
                    shape = RoundedCornerShape(12.dp),
                    color = adminColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, adminColor.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("top_bar_admin_panel_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = adminColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.admin_panel_title),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = HyperCyan
                        )
                    }
                }
            }

            val overlayRunning by OverlayController.isOverlayRunning.collectAsStateWithLifecycle()
            val topBarContext = LocalContext.current
            IconButton(
                onClick = {
                    if (overlayRunning) {
                        OverlayController.stopOverlay(topBarContext)
                    } else {
                        OverlayController.startOverlay(topBarContext, startExpanded = true)
                    }
                },
                modifier = Modifier.testTag("top_bar_overlay_toggle_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Layers,
                    contentDescription = if (overlayRunning) "Stop Floating Overlay" else "Launch Floating Overlay",
                    tint = if (overlayRunning) NeonGreen else HyperCyan
                )
            }

            // Separate circular connected-user avatar icon button
            ConnectedUserProfileAvatarButton(
                boundPlayerName = boundPlayerName,
                boundGameUid = boundGameUid,
                onClick = { showProfileDialog = true }
            )

            IconButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("top_bar_sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Sign Out",
                    tint = TextSecondary
                )
            }
        }
    }

    if (showProfileDialog) {
        ConnectedUserProfileDialog(
            playerName = boundPlayerName,
            gameUid = boundGameUid,
            activeKeyCode = activeKeyCode,
            onDismiss = { showProfileDialog = false }
        )
    }
}
