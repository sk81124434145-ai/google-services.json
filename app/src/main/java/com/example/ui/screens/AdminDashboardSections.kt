package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassDisabled
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhonelinkErase
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccessKey
import com.example.data.BackendHealthReport
import com.example.data.KeyLifecycleStatus
import com.example.data.UserSession
import com.example.ui.components.ConnectUidLedBadge
import com.example.ui.components.ConnectedUserAvatarImage
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonButton3D
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.StatusConnectedBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun AdminDeniedCard(
    onSwitchAdminAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Glass3DCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = StatusDisconnectedRed
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Admin Access Denied",
                tint = StatusDisconnectedRed,
                modifier = Modifier.size(48.dp)
            )
            StatusBadgePill(
                label = "ACCESS DENIED",
                color = StatusDisconnectedRed
            )
            Text(
                text = stringResource(R.string.admin_denied_title),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.admin_denied_body),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            NeonButton3D(
                text = "ADMIN LOGIN / SWITCH ACCOUNT",
                icon = Icons.Default.AdminPanelSettings,
                accentColor = StatusDisconnectedRed,
                filled = false,
                onClick = onSwitchAdminAccount,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_login_switch_button")
            )
        }
    }
}

@Composable
fun BackendVerificationCard(
    health: BackendHealthReport?,
    isChecking: Boolean,
    onRunVerification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allHealthy = health != null &&
        health.authSignedIn &&
        health.firestoreReachable &&
        health.adminRulesVerified
    val accent = when {
        health == null -> NeonBlue
        allHealthy -> StatusVerifiedCyan
        else -> StatusWarningAmber
    }

    Glass3DCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_backend_verification_card"),
        accentColor = accent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "FIREBASE CONNECTION",
                        style = MaterialTheme.typography.titleLarge,
                        color = HyperCyan
                    )
                }
                StatusBadgePill(
                    label = when {
                        isChecking -> "CHECKING..."
                        allHealthy -> "${health?.latencyMs ?: 0} MS OK"
                        health?.firestoreReachable == true -> "CONNECTED"
                        else -> "PENDING"
                    },
                    color = accent,
                    pulsing = isChecking
                )
            }

            if (health != null) {
                DiagnosticRow(
                    icon = Icons.Default.VerifiedUser,
                    label = "FIREBASE AUTH",
                    value = if (health.authSignedIn) {
                        "${health.authProvider.uppercase()} · ${if (health.emailVerified) "VERIFIED" else "UNVERIFIED"}"
                    } else "SIGNED OUT",
                    ok = health.authSignedIn && health.emailVerified
                )
                DiagnosticRow(
                    icon = Icons.Default.CloudDone,
                    label = "FIRESTORE DB",
                    value = if (health.firestoreReachable) {
                        health.databaseId.take(26) + "..."
                    } else "UNREACHABLE",
                    ok = health.firestoreReachable
                )
                DiagnosticRow(
                    icon = Icons.Default.Shield,
                    label = "ADMIN RULES",
                    value = if (health.adminRulesVerified) {
                        "SERVER-VERIFIED · ZERO SECRETS"
                    } else "LOCKED",
                    ok = health.adminRulesVerified
                )
                Text(
                    text = health.diagnosticMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "Tap Verify Connection to test live Firebase Auth, Enterprise Firestore DB, and Admin rules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            NeonButton3D(
                text = "VERIFY CONNECTION",
                icon = Icons.Default.Refresh,
                filled = false,
                loading = isChecking,
                accentColor = accent,
                onClick = onRunVerification,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_verify_connection_button")
            )
        }
    }
}

@Composable
private fun DiagnosticRow(
    icon: ImageVector,
    label: String,
    value: String,
    ok: Boolean
) {
    val color = if (ok) StatusVerifiedCyan else StatusDisconnectedRed
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun GenerateKeySectionCard(
    keyCodeInput: String,
    onKeyCodeChange: (String) -> Unit,
    onRandomizeKey: () -> Unit,
    playerNameInput: String,
    onPlayerNameChange: (String) -> Unit,
    gameUidInput: String,
    onGameUidChange: (String) -> Unit,
    labelInput: String,
    onLabelChange: (String) -> Unit,
    expiryMillis: Long,
    dateFormatter: SimpleDateFormat,
    onSelectPresetDays: (Int) -> Unit,
    onOpenDatePicker: () -> Unit,
    isMutating: Boolean,
    onCreateKey: () -> Unit,
    modifier: Modifier = Modifier
) {
    Glass3DCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = NeonBlue
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "GENERATE KEY & EXPIRY DATE",
                style = MaterialTheme.typography.titleLarge,
                color = HyperCyan
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = keyCodeInput,
                    onValueChange = { onKeyCodeChange(it.uppercase().take(40)) },
                    label = { Text("ACCESS KEY") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelMedium.copy(color = HyperCyan),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HyperCyan,
                        unfocusedBorderColor = GlassOutline,
                        focusedContainerColor = GlassSurface.copy(alpha = 0.6f),
                        unfocusedContainerColor = GlassSurface.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_key_code_input")
                )
                Surface(
                    onClick = onRandomizeKey,
                    shape = RoundedCornerShape(12.dp),
                    color = GlassSurface,
                    border = BorderStroke(1.dp, NeonBlue),
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("admin_randomize_key_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Casino,
                            contentDescription = "Generate random key",
                            tint = HyperCyan
                        )
                    }
                }
            }

            OutlinedTextField(
                value = playerNameInput,
                onValueChange = { onPlayerNameChange(it.take(80)) },
                label = { Text("USER / PLAYER NAME (FOR WELCOME)") },
                placeholder = { Text("e.g. Rahul Sharma") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = NeonGreen,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonGreen,
                    unfocusedBorderColor = GlassOutline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_key_player_name_input")
            )

            OutlinedTextField(
                value = gameUidInput,
                onValueChange = { onGameUidChange(it.take(40)) },
                label = { Text("GAME UID (CONNECT UID LED)") },
                placeholder = { Text("e.g. 123456789") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Tag,
                        contentDescription = null,
                        tint = HyperCyan,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HyperCyan,
                    unfocusedBorderColor = GlassOutline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_key_game_uid_input")
            )

            OutlinedTextField(
                value = labelInput,
                onValueChange = { onLabelChange(it.take(80)) },
                label = { Text("EXTRA NOTE / LABEL (OPTIONAL)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HyperCyan,
                    unfocusedBorderColor = GlassOutline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_key_label_input")
            )

            Text(
                text = "EXPIRY DATE: ${dateFormatter.format(Date(expiryMillis))}",
                style = MaterialTheme.typography.labelMedium,
                color = NeonBlue
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1 to "1D", 7 to "7D", 30 to "30D", 90 to "90D").forEach { (days, tag) ->
                    Surface(
                        onClick = { onSelectPresetDays(days) },
                        shape = RoundedCornerShape(10.dp),
                        color = GlassSurface,
                        border = BorderStroke(1.dp, GlassOutline),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(tag, style = MaterialTheme.typography.labelMedium, color = HyperCyan)
                        }
                    }
                }
                Surface(
                    onClick = onOpenDatePicker,
                    shape = RoundedCornerShape(10.dp),
                    color = GlassSurface,
                    border = BorderStroke(1.dp, NeonBlue),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("admin_pick_expiry_date_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Pick custom expiry date",
                            tint = HyperCyan
                        )
                    }
                }
            }

            // Live preview of the exact User Avatar + Welcome Name + Connect UID the user will see
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VoidDeep.copy(alpha = 0.88f),
                border = BorderStroke(1.2.dp, NeonGreen.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_key_user_preview_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ConnectedUserAvatarImage(
                        size = 50.dp,
                        connected = gameUidInput.isNotBlank() || playerNameInput.isNotBlank(),
                        contentDescription = "User Key Avatar Preview"
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "USER LOGIN PREVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = if (playerNameInput.isNotBlank()) {
                                "WELCOME TO ${playerNameInput.uppercase()}"
                            } else {
                                "WELCOME TO <PLAYER NAME>"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = HyperCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ConnectUidLedBadge(
                            gameUid = gameUidInput.takeIf { it.isNotBlank() },
                            compact = true
                        )
                    }
                }
            }

            NeonButton3D(
                text = "GENERATE ACCESS KEY",
                icon = Icons.Default.Add,
                loading = isMutating,
                enabled = keyCodeInput.isNotBlank(),
                onClick = onCreateKey,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_create_key_button")
            )
        }
    }
}

@Composable
fun AdminKeyItemCard(
    accessKey: AccessKey,
    boundSession: UserSession?,
    isOwnAdminDevice: Boolean,
    dateFormatter: SimpleDateFormat,
    onCopy: () -> Unit,
    onExpire: () -> Unit,
    onRevoke: () -> Unit,
    onReactivate: () -> Unit,
    onDelete: () -> Unit,
    onSetDevicePermission: (userId: String, deviceName: String, allow: Boolean) -> Unit
) {
    val lifecycle = accessKey.effectiveStatus()
    val statusColor = when (lifecycle) {
        KeyLifecycleStatus.ACTIVE -> StatusVerifiedCyan
        KeyLifecycleStatus.EXPIRED -> StatusWarningAmber
        KeyLifecycleStatus.REVOKED -> StatusDisconnectedRed
    }
    val expiryFormatted = accessKey.expiresAt?.toDate()?.let { dateFormatter.format(it) } ?: "Unknown"
    val resolvedDeviceName = boundSession?.deviceName?.takeIf { it.isNotBlank() }
        ?: accessKey.claimedDeviceName
    val deviceBlocked = boundSession?.deviceBlocked == true
    val hasClaimedDevice = accessKey.claimedByUid.isNotBlank() || resolvedDeviceName.isNotBlank()

    Glass3DCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_key_card_${accessKey.keyCode}"),
        accentColor = statusColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = accessKey.keyCode,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = HyperCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy access key",
                            tint = NeonBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                StatusBadgePill(
                    label = lifecycle.name,
                    color = statusColor,
                    pulsing = lifecycle == KeyLifecycleStatus.ACTIVE
                )
            }

            if (accessKey.boundPlayerName.isNotBlank() || accessKey.boundGameUid.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ConnectedUserAvatarImage(
                        size = 28.dp,
                        connected = lifecycle == KeyLifecycleStatus.ACTIVE,
                        contentDescription = "Bound User Avatar"
                    )
                    if (accessKey.boundPlayerName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NeonGreen.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "USER: ${accessKey.boundPlayerName}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (accessKey.boundGameUid.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NeonBlue.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "UID: ${accessKey.boundGameUid}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = HyperCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (accessKey.label.isNotBlank() && accessKey.label != accessKey.boundPlayerName) {
                Text(
                    text = "Label: ${accessKey.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }

            Text(
                text = "Expires: $expiryFormatted",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            if (hasClaimedDevice) {
                val deviceAccent = if (deviceBlocked) StatusDisconnectedRed else NeonBlue
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = deviceAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, deviceAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Devices,
                                    contentDescription = null,
                                    tint = deviceAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Device: ${resolvedDeviceName.ifBlank { "Verified User" }}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            StatusBadgePill(
                                label = if (deviceBlocked) "BLOCKED" else "ALLOWED",
                                color = if (deviceBlocked) StatusDisconnectedRed else NeonGreen,
                                pulsing = false
                            )
                        }

                        if (accessKey.claimedByUid.isNotBlank() && !isOwnAdminDevice) {
                            AdminCompactActionButton(
                                label = if (deviceBlocked) "ALLOW DEVICE (GRANT PERMISSION)" else "REMOVE DEVICE (NOT SUPPORTED)",
                                icon = if (deviceBlocked) Icons.Default.VerifiedUser else Icons.Default.PhonelinkErase,
                                color = if (deviceBlocked) NeonGreen else StatusDisconnectedRed,
                                onClick = {
                                    onSetDevicePermission(
                                        accessKey.claimedByUid,
                                        resolvedDeviceName.ifBlank { "Device" },
                                        deviceBlocked
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("key_toggle_device_permission_${accessKey.keyCode}")
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (lifecycle == KeyLifecycleStatus.ACTIVE) {
                    AdminCompactActionButton(
                        label = "EXPIRE",
                        icon = Icons.Default.HourglassDisabled,
                        color = StatusWarningAmber,
                        onClick = onExpire,
                        modifier = Modifier.weight(1f)
                    )
                    AdminCompactActionButton(
                        label = "REVOKE KEY",
                        icon = Icons.Default.Block,
                        color = StatusDisconnectedRed,
                        onClick = onRevoke,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("revoke_key_button_${accessKey.keyCode}")
                    )
                } else {
                    AdminCompactActionButton(
                        label = "RESTORE +7D",
                        icon = Icons.Default.Refresh,
                        color = StatusVerifiedCyan,
                        onClick = onReactivate,
                        modifier = Modifier.weight(1f)
                    )
                }
                Surface(
                    onClick = onDelete,
                    shape = RoundedCornerShape(10.dp),
                    color = StatusDisconnectedRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, StatusDisconnectedRed.copy(alpha = 0.5f)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete key",
                            tint = StatusDisconnectedRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConnectedDeviceCard(
    session: UserSession,
    isOwnAdminDevice: Boolean,
    dateFormatter: SimpleDateFormat,
    onSetDevicePermission: (allow: Boolean) -> Unit,
    onRevokeDevice: () -> Unit
) {
    val isBlocked = session.deviceBlocked
    val deviceColor = when {
        isBlocked -> StatusDisconnectedRed
        session.deviceSupported -> NeonGreen
        else -> StatusDisconnectedRed
    }
    val lastSeen = (session.updatedAt ?: session.createdAt)?.toDate()?.let { dateFormatter.format(it) } ?: "Active now"
    val hasActiveKey = session.activeKeyCode.isNotBlank()

    Glass3DCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("connected_device_card_${session.id}"),
        accentColor = deviceColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isBlocked) Icons.Default.PhonelinkErase else Icons.Default.Devices,
                        contentDescription = null,
                        tint = deviceColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = session.deviceName.ifBlank { "Android Device" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "User: ${session.boundPlayerName.ifBlank { session.displayName.ifBlank { "Unknown" } }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (session.boundGameUid.isNotBlank()) {
                            Text(
                                text = "Game UID: ${session.boundGameUid}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = HyperCyan
                            )
                        }
                    }
                }
                StatusBadgePill(
                    label = when {
                        isOwnAdminDevice -> "ADMIN"
                        isBlocked -> "NOT SUPPORTED"
                        else -> "ALLOWED"
                    },
                    color = if (isOwnAdminDevice) StatusVerifiedCyan else deviceColor,
                    pulsing = !isBlocked
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (hasActiveKey) "KEY: ${session.activeKeyCode}" else "KEY: NONE BOUND",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasActiveKey) StatusVerifiedCyan else TextMuted
                )
                Text(
                    text = "Synced: $lastSeen",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            if (isOwnAdminDevice) {
                Text(
                    text = "Administrator Device — Protected from removal",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusVerifiedCyan
                )
            } else if (isBlocked) {
                Text(
                    text = "This device currently displays the 'DEVICE NOT SUPPORTED' error screen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusDisconnectedRed
                )
                AdminCompactActionButton(
                    label = "ALLOW DEVICE (GRANT PERMISSION)",
                    icon = Icons.Default.VerifiedUser,
                    color = NeonGreen,
                    onClick = { onSetDevicePermission(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("allow_device_button_${session.id}")
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminCompactActionButton(
                        label = "REMOVE DEVICE",
                        icon = Icons.Default.PhonelinkErase,
                        color = StatusDisconnectedRed,
                        onClick = { onSetDevicePermission(false) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("remove_device_button_${session.id}")
                    )
                    if (hasActiveKey) {
                        AdminCompactActionButton(
                            label = "REVOKE KEY",
                            icon = Icons.Default.Block,
                            color = StatusWarningAmber,
                            onClick = onRevokeDevice,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("revoke_device_button_${session.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMetricCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Glass3DCard(
        modifier = modifier,
        accentColor = color,
        cornerRadius = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AdminSectionTabChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else VoidDeep,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else GlassOutline),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) HyperCyan else TextMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AdminCompactActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
