package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.example.data.AccessKey
import com.example.data.BackendHealthReport
import com.example.data.KeyLifecycleStatus
import com.example.data.PredictorRepository
import com.example.data.UiState
import com.example.data.UserSession
import com.example.ui.components.Glass3DCard
import com.example.ui.components.JarvisHudBackground
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.StatusConnectedBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AdminFeedback
import java.text.SimpleDateFormat
import java.util.Locale

private enum class AdminRegistryTab {
    ACTIVE_KEYS,
    EXPIRED_KEYS,
    REVOKED_KEYS,
    CONNECTED_DEVICES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardPage(
    currentAdminUid: String,
    userEmail: String?,
    isAdmin: Boolean,
    adminCheckDone: Boolean,
    keysState: UiState<List<AccessKey>>,
    connectedDevicesState: UiState<List<UserSession>>,
    backendHealth: BackendHealthReport?,
    isCheckingBackend: Boolean,
    isMutating: Boolean,
    lastGeneratedKey: String?,
    feedback: AdminFeedback?,
    onCreateKey: (
        customCode: String?,
        label: String,
        boundPlayerName: String,
        boundGameUid: String,
        expiresAtMillis: Long
    ) -> Unit,
    onExpireKey: (String) -> Unit,
    onRevokeKey: (String) -> Unit,
    onReactivateKey: (String) -> Unit,
    onDeleteKey: (String) -> Unit,
    onSetDevicePermission: (userId: String, deviceName: String, allow: Boolean) -> Unit,
    onRevokeDevice: (userId: String, boundKeyCode: String, deviceName: String) -> Unit,
    onRunBackendVerification: () -> Unit,
    onDismissFeedback: () -> Unit,
    onAdminReauthenticate: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val clipboard = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf<String?>(null) }
    var customKeyInput by rememberSaveable { mutableStateOf(PredictorRepository.generateSecureKeyCode()) }
    var playerNameInput by rememberSaveable { mutableStateOf("") }
    var gameUidInput by rememberSaveable { mutableStateOf("") }
    var labelInput by rememberSaveable { mutableStateOf("") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedExpiryMillis by rememberSaveable {
        mutableLongStateOf(System.currentTimeMillis() + 7L * 86_400_000L)
    }
    var activeRegistryTab by rememberSaveable { mutableStateOf(AdminRegistryTab.ACTIVE_KEYS) }
    var compactSection by rememberSaveable { mutableIntStateOf(0) } // 0=Keys, 1=Generate, 2=Devices, 3=Verify
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US) }

    val allKeys = (keysState as? UiState.Success)?.data.orEmpty()
    val filteredKeys = remember(allKeys, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allKeys else allKeys.filter {
            it.keyCode.contains(q, ignoreCase = true) ||
                it.label.contains(q, ignoreCase = true) ||
                it.boundPlayerName.contains(q, ignoreCase = true) ||
                it.boundGameUid.contains(q, ignoreCase = true) ||
                it.claimedDeviceName.contains(q, ignoreCase = true)
        }
    }
    val activeKeys = remember(filteredKeys) {
        filteredKeys.filter { it.effectiveStatus() == KeyLifecycleStatus.ACTIVE }
    }
    val expiredKeys = remember(filteredKeys) {
        filteredKeys.filter { it.effectiveStatus() == KeyLifecycleStatus.EXPIRED }
    }
    val revokedKeys = remember(filteredKeys) {
        filteredKeys.filter { it.effectiveStatus() == KeyLifecycleStatus.REVOKED }
    }

    val totalActiveCount = remember(allKeys) { allKeys.count { it.effectiveStatus() == KeyLifecycleStatus.ACTIVE } }
    val totalExpiredCount = remember(allKeys) { allKeys.count { it.effectiveStatus() == KeyLifecycleStatus.EXPIRED } }
    val totalRevokedCount = remember(allKeys) { allKeys.count { it.effectiveStatus() == KeyLifecycleStatus.REVOKED } }
    val allDevices = (connectedDevicesState as? UiState.Success)?.data.orEmpty()

    val submitNewKey: () -> Unit = {
        onCreateKey(
            customKeyInput,
            labelInput,
            playerNameInput,
            gameUidInput,
            selectedExpiryMillis
        )
        customKeyInput = PredictorRepository.generateSecureKeyCode()
        playerNameInput = ""
        gameUidInput = ""
        labelInput = ""
    }

    JarvisHudBackground {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .testTag("admin_dashboard_page")
        ) {
            val isExpandedLayout = maxWidth >= 760.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Separate Admin Dashboard Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("admin_dashboard_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Predictor 5.0",
                                tint = HyperCyan
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (isAdmin) StatusVerifiedCyan else StatusDisconnectedRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "ADMIN DASHBOARD",
                                style = MaterialTheme.typography.headlineMedium,
                                color = HyperCyan
                            )
                            Text(
                                text = userEmail ?: "Unverified session",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isAdmin) {
                            StatusBadgePill(
                                label = "ADMIN",
                                color = StatusVerifiedCyan,
                                icon = Icons.Default.VerifiedUser,
                                pulsing = false
                            )
                        }
                        IconButton(
                            onClick = onAdminReauthenticate,
                            modifier = Modifier.testTag("admin_switch_account_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Switch Administrator Account",
                                tint = TextSecondary
                            )
                        }
                    }
                }

                if (!adminCheckDone) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = NeonBlue)
                            Text(
                                text = "VERIFYING SERVER ADMIN CLEARANCE...",
                                style = MaterialTheme.typography.labelSmall,
                                color = HyperCyan
                            )
                        }
                    }
                } else if (!isAdmin) {
                    // Server-enforced Admin Authentication Gate
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .align(Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        item {
                            AdminDeniedCard(onSwitchAdminAccount = onAdminReauthenticate)
                        }
                        item {
                            BackendVerificationCard(
                                health = backendHealth,
                                isChecking = isCheckingBackend,
                                onRunVerification = onRunBackendVerification
                            )
                        }
                    }
                } else {
                    // Instant Feedback / Last Generated Key Copy Banner
                    if (feedback != null || copiedNotice != null) {
                        val msg = copiedNotice ?: feedback?.message.orEmpty()
                        val isErr = copiedNotice == null && feedback?.isError == true
                        Glass3DCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = if (isErr) StatusDisconnectedRed else StatusVerifiedCyan
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isErr) StatusDisconnectedRed else StatusVerifiedCyan,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!isErr && !lastGeneratedKey.isNullOrBlank() && copiedNotice == null) {
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(lastGeneratedKey))
                                            copiedNotice = "Copied $lastGeneratedKey to clipboard"
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy generated key",
                                            tint = HyperCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        copiedNotice = null
                                        onDismissFeedback()
                                    }
                                ) {
                                    Text("OK", color = HyperCyan)
                                }
                            }
                        }
                    }

                    // 4 Live KPI Counters (Active, Expired, Revoked, Connected Devices)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminMetricCard(
                            label = "ACTIVE",
                            value = totalActiveCount.toString(),
                            color = StatusVerifiedCyan,
                            modifier = Modifier.weight(1f)
                        )
                        AdminMetricCard(
                            label = "EXPIRED",
                            value = totalExpiredCount.toString(),
                            color = StatusWarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                        AdminMetricCard(
                            label = "REVOKED",
                            value = totalRevokedCount.toString(),
                            color = StatusDisconnectedRed,
                            modifier = Modifier.weight(1f)
                        )
                        AdminMetricCard(
                            label = "DEVICES",
                            value = allDevices.size.toString(),
                            color = StatusConnectedBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (isExpandedLayout) {
                        // TABLET / WIDE TWO-PANE ADMIN DASHBOARD
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(0.43f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(bottom = 18.dp)
                            ) {
                                item {
                                    GenerateKeySectionCard(
                                        keyCodeInput = customKeyInput,
                                        onKeyCodeChange = { customKeyInput = it },
                                        onRandomizeKey = {
                                            customKeyInput = PredictorRepository.generateSecureKeyCode()
                                        },
                                        playerNameInput = playerNameInput,
                                        onPlayerNameChange = { playerNameInput = it },
                                        gameUidInput = gameUidInput,
                                        onGameUidChange = { gameUidInput = it },
                                        labelInput = labelInput,
                                        onLabelChange = { labelInput = it },
                                        expiryMillis = selectedExpiryMillis,
                                        dateFormatter = dateFormatter,
                                        onSelectPresetDays = { days ->
                                            selectedExpiryMillis = System.currentTimeMillis() + days * 86_400_000L
                                        },
                                        onOpenDatePicker = { showDatePicker = true },
                                        isMutating = isMutating,
                                        onCreateKey = submitNewKey
                                    )
                                }
                                item {
                                    BackendVerificationCard(
                                        health = backendHealth,
                                        isChecking = isCheckingBackend,
                                        onRunVerification = onRunBackendVerification
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(0.57f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AdminSectionTabChip(
                                        label = "ACTIVE ($totalActiveCount)",
                                        selected = activeRegistryTab == AdminRegistryTab.ACTIVE_KEYS,
                                        accent = StatusVerifiedCyan,
                                        onClick = { activeRegistryTab = AdminRegistryTab.ACTIVE_KEYS },
                                        modifier = Modifier.weight(1f).testTag("admin_tab_active")
                                    )
                                    AdminSectionTabChip(
                                        label = "EXPIRED ($totalExpiredCount)",
                                        selected = activeRegistryTab == AdminRegistryTab.EXPIRED_KEYS,
                                        accent = StatusWarningAmber,
                                        onClick = { activeRegistryTab = AdminRegistryTab.EXPIRED_KEYS },
                                        modifier = Modifier.weight(1f).testTag("admin_tab_expired")
                                    )
                                    AdminSectionTabChip(
                                        label = "REVOKED ($totalRevokedCount)",
                                        selected = activeRegistryTab == AdminRegistryTab.REVOKED_KEYS,
                                        accent = StatusDisconnectedRed,
                                        onClick = { activeRegistryTab = AdminRegistryTab.REVOKED_KEYS },
                                        modifier = Modifier.weight(1f).testTag("admin_tab_revoked")
                                    )
                                    AdminSectionTabChip(
                                        label = "DEVICES (${allDevices.size})",
                                        selected = activeRegistryTab == AdminRegistryTab.CONNECTED_DEVICES,
                                        accent = StatusConnectedBlue,
                                        onClick = { activeRegistryTab = AdminRegistryTab.CONNECTED_DEVICES },
                                        modifier = Modifier.weight(1f).testTag("admin_tab_devices")
                                    )
                                }

                                if (activeRegistryTab != AdminRegistryTab.CONNECTED_DEVICES) {
                                    AdminKeySearchField(
                                        query = searchQuery,
                                        onQueryChange = { searchQuery = it }
                                    )
                                }

                                AdminRegistryList(
                                    tab = activeRegistryTab,
                                    currentAdminUid = currentAdminUid,
                                    keysState = keysState,
                                    activeKeys = activeKeys,
                                    expiredKeys = expiredKeys,
                                    revokedKeys = revokedKeys,
                                    devicesState = connectedDevicesState,
                                    dateFormatter = dateFormatter,
                                    onCopyKey = { code ->
                                        clipboard.setText(AnnotatedString(code))
                                        copiedNotice = "Copied $code to clipboard"
                                    },
                                    onExpireKey = onExpireKey,
                                    onRevokeKey = onRevokeKey,
                                    onReactivateKey = onReactivateKey,
                                    onDeleteKey = onDeleteKey,
                                    onSetDevicePermission = onSetDevicePermission,
                                    onRevokeDevice = onRevokeDevice,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        // PHONE COMPACT LAYOUT: 4 Clean Section Tabs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AdminSectionTabChip(
                                label = "KEYS",
                                selected = compactSection == 0,
                                accent = StatusVerifiedCyan,
                                onClick = { compactSection = 0 },
                                modifier = Modifier.weight(1f).testTag("admin_mobile_tab_keys")
                            )
                            AdminSectionTabChip(
                                label = "GENERATE",
                                selected = compactSection == 1,
                                accent = NeonBlue,
                                onClick = { compactSection = 1 },
                                modifier = Modifier.weight(1f).testTag("admin_mobile_tab_generate")
                            )
                            AdminSectionTabChip(
                                label = "DEVICES",
                                selected = compactSection == 2,
                                accent = StatusConnectedBlue,
                                onClick = { compactSection = 2 },
                                modifier = Modifier.weight(1f).testTag("admin_mobile_tab_devices")
                            )
                            AdminSectionTabChip(
                                label = "VERIFY",
                                selected = compactSection == 3,
                                accent = HyperCyan,
                                onClick = { compactSection = 3 },
                                modifier = Modifier.weight(1f).testTag("admin_mobile_tab_verify")
                            )
                        }

                        when (compactSection) {
                            0 -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AdminSectionTabChip(
                                        label = "ACTIVE ($totalActiveCount)",
                                        selected = activeRegistryTab == AdminRegistryTab.ACTIVE_KEYS ||
                                            activeRegistryTab == AdminRegistryTab.CONNECTED_DEVICES,
                                        accent = StatusVerifiedCyan,
                                        onClick = { activeRegistryTab = AdminRegistryTab.ACTIVE_KEYS },
                                        modifier = Modifier.weight(1f).testTag("admin_tab_active")
                                    )
                                    AdminSectionTabChip(
                                        label = "EXPIRED ($totalExpiredCount)",
                                        selected = activeRegistryTab == AdminRegistryTab.EXPIRED_KEYS,
                                        accent = StatusWarningAmber,
                                        onClick = { activeRegistryTab = AdminRegistryTab.EXPIRED_KEYS },
                                        modifier = Modifier.weight(1f).testTag("admin_tab_expired")
                                    )
                                    AdminSectionTabChip(
                                        label = "REVOKED ($totalRevokedCount)",
                                        selected = activeRegistryTab == AdminRegistryTab.REVOKED_KEYS,
                                        accent = StatusDisconnectedRed,
                                        onClick = { activeRegistryTab = AdminRegistryTab.REVOKED_KEYS },
                                        modifier = Modifier.weight(1f).testTag("admin_tab_revoked")
                                    )
                                }
                                AdminKeySearchField(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it }
                                )
                                val effectiveTab = when (activeRegistryTab) {
                                    AdminRegistryTab.EXPIRED_KEYS -> AdminRegistryTab.EXPIRED_KEYS
                                    AdminRegistryTab.REVOKED_KEYS -> AdminRegistryTab.REVOKED_KEYS
                                    else -> AdminRegistryTab.ACTIVE_KEYS
                                }
                                AdminRegistryList(
                                    tab = effectiveTab,
                                    currentAdminUid = currentAdminUid,
                                    keysState = keysState,
                                    activeKeys = activeKeys,
                                    expiredKeys = expiredKeys,
                                    revokedKeys = revokedKeys,
                                    devicesState = connectedDevicesState,
                                    dateFormatter = dateFormatter,
                                    onCopyKey = { code ->
                                        clipboard.setText(AnnotatedString(code))
                                        copiedNotice = "Copied $code to clipboard"
                                    },
                                    onExpireKey = onExpireKey,
                                    onRevokeKey = onRevokeKey,
                                    onReactivateKey = onReactivateKey,
                                    onDeleteKey = onDeleteKey,
                                    onSetDevicePermission = onSetDevicePermission,
                                    onRevokeDevice = onRevokeDevice,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            1 -> {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(bottom = 20.dp)
                                ) {
                                    item {
                                        GenerateKeySectionCard(
                                            keyCodeInput = customKeyInput,
                                            onKeyCodeChange = { customKeyInput = it },
                                            onRandomizeKey = {
                                                customKeyInput = PredictorRepository.generateSecureKeyCode()
                                            },
                                            playerNameInput = playerNameInput,
                                            onPlayerNameChange = { playerNameInput = it },
                                            gameUidInput = gameUidInput,
                                            onGameUidChange = { gameUidInput = it },
                                            labelInput = labelInput,
                                            onLabelChange = { labelInput = it },
                                            expiryMillis = selectedExpiryMillis,
                                            dateFormatter = dateFormatter,
                                            onSelectPresetDays = { days ->
                                                selectedExpiryMillis = System.currentTimeMillis() + days * 86_400_000L
                                            },
                                            onOpenDatePicker = { showDatePicker = true },
                                            isMutating = isMutating,
                                            onCreateKey = {
                                                submitNewKey()
                                                activeRegistryTab = AdminRegistryTab.ACTIVE_KEYS
                                                compactSection = 0
                                            }
                                        )
                                    }
                                }
                            }

                            2 -> {
                                AdminRegistryList(
                                    tab = AdminRegistryTab.CONNECTED_DEVICES,
                                    currentAdminUid = currentAdminUid,
                                    keysState = keysState,
                                    activeKeys = activeKeys,
                                    expiredKeys = expiredKeys,
                                    revokedKeys = revokedKeys,
                                    devicesState = connectedDevicesState,
                                    dateFormatter = dateFormatter,
                                    onCopyKey = {},
                                    onExpireKey = onExpireKey,
                                    onRevokeKey = onRevokeKey,
                                    onReactivateKey = onReactivateKey,
                                    onDeleteKey = onDeleteKey,
                                    onSetDevicePermission = onSetDevicePermission,
                                    onRevokeDevice = onRevokeDevice,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            else -> {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(bottom = 20.dp)
                                ) {
                                    item {
                                        BackendVerificationCard(
                                            health = backendHealth,
                                            isChecking = isCheckingBackend,
                                            onRunVerification = onRunBackendVerification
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

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = selectedExpiryMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOff),
            confirmButton = {
                TextButton(
                    onClick = {
                        val chosen = pickerState.selectedDateMillis
                        if (chosen != null) {
                            val endOfDay = chosen + (23 * 3600 + 59 * 60) * 1000L
                            selectedExpiryMillis = maxOf(endOfDay, System.currentTimeMillis() + 3600_000L)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("SET EXPIRY", color = HyperCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun AdminKeySearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search key code, label, or device...", style = MaterialTheme.typography.bodySmall) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = NeonBlue,
                modifier = Modifier.size(18.dp)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HyperCyan,
            unfocusedBorderColor = GlassOutline,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = GlassSurface.copy(alpha = 0.55f),
            unfocusedContainerColor = GlassSurface.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_key_search_input")
    )
}

@Composable
private fun AdminRegistryList(
    tab: AdminRegistryTab,
    currentAdminUid: String,
    keysState: UiState<List<AccessKey>>,
    activeKeys: List<AccessKey>,
    expiredKeys: List<AccessKey>,
    revokedKeys: List<AccessKey>,
    devicesState: UiState<List<UserSession>>,
    dateFormatter: SimpleDateFormat,
    onCopyKey: (String) -> Unit,
    onExpireKey: (String) -> Unit,
    onRevokeKey: (String) -> Unit,
    onReactivateKey: (String) -> Unit,
    onDeleteKey: (String) -> Unit,
    onSetDevicePermission: (userId: String, deviceName: String, allow: Boolean) -> Unit,
    onRevokeDevice: (userId: String, boundKeyCode: String, deviceName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sessionsByUid = remember(devicesState) {
        (devicesState as? UiState.Success)?.data
            ?.associateBy { it.userId.ifBlank { it.id } }
            .orEmpty()
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        if (tab == AdminRegistryTab.CONNECTED_DEVICES) {
            when (devicesState) {
                is UiState.Loading -> item {
                    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NeonBlue)
                    }
                }

                is UiState.Error -> item {
                    Glass3DCard(Modifier.fillMaxWidth(), accentColor = StatusDisconnectedRed) {
                        Text(
                            text = devicesState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusDisconnectedRed,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                is UiState.Success -> {
                    if (devicesState.data.isEmpty()) {
                        item {
                            Glass3DCard(Modifier.fillMaxWidth(), accentColor = GlassOutline) {
                                Text(
                                    text = "No connected devices recorded in Firestore yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(22.dp)
                                )
                            }
                        }
                    } else {
                        items(devicesState.data, key = { it.id }) { session ->
                            val uid = session.userId.ifBlank { session.id }
                            val devName = session.deviceName.ifBlank { "Device" }
                            ConnectedDeviceCard(
                                session = session,
                                isOwnAdminDevice = uid == currentAdminUid,
                                dateFormatter = dateFormatter,
                                onSetDevicePermission = { allow ->
                                    onSetDevicePermission(uid, devName, allow)
                                },
                                onRevokeDevice = {
                                    onRevokeDevice(uid, session.activeKeyCode, devName)
                                }
                            )
                        }
                    }
                }
            }
        } else {
            when (keysState) {
                is UiState.Loading -> item {
                    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NeonBlue)
                    }
                }

                is UiState.Error -> item {
                    Glass3DCard(Modifier.fillMaxWidth(), accentColor = StatusDisconnectedRed) {
                        Text(
                            text = keysState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusDisconnectedRed,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                is UiState.Success -> {
                    val list = when (tab) {
                        AdminRegistryTab.ACTIVE_KEYS -> activeKeys
                        AdminRegistryTab.EXPIRED_KEYS -> expiredKeys
                        AdminRegistryTab.REVOKED_KEYS -> revokedKeys
                        AdminRegistryTab.CONNECTED_DEVICES -> emptyList()
                    }
                    if (list.isEmpty()) {
                        val emptyMsg = when (tab) {
                            AdminRegistryTab.ACTIVE_KEYS -> "No active keys found. Use Generate to create a new access key."
                            AdminRegistryTab.EXPIRED_KEYS -> "No expired keys."
                            AdminRegistryTab.REVOKED_KEYS -> "No revoked keys."
                            AdminRegistryTab.CONNECTED_DEVICES -> ""
                        }
                        item {
                            Glass3DCard(Modifier.fillMaxWidth(), accentColor = GlassOutline) {
                                Text(
                                    text = emptyMsg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(22.dp)
                                )
                            }
                        }
                    } else {
                        items(list, key = { it.id }) { key ->
                            val boundSession = key.claimedByUid.takeIf { it.isNotBlank() }?.let { sessionsByUid[it] }
                            AdminKeyItemCard(
                                accessKey = key,
                                boundSession = boundSession,
                                isOwnAdminDevice = key.claimedByUid.isNotBlank() && key.claimedByUid == currentAdminUid,
                                dateFormatter = dateFormatter,
                                onCopy = { onCopyKey(key.keyCode) },
                                onExpire = { onExpireKey(key.keyCode) },
                                onRevoke = { onRevokeKey(key.keyCode) },
                                onReactivate = { onReactivateKey(key.keyCode) },
                                onDelete = { onDeleteKey(key.keyCode) },
                                onSetDevicePermission = onSetDevicePermission
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
