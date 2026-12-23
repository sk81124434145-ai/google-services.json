package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.data.KeyVerificationOutcome
import com.example.ui.components.ConnectUidLedBadge
import com.example.ui.components.FloatingOverlayControlCard
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonButton3D
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.TelegramSupportSectionCard
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.StatusConnectedBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    telemetry: DeviceTelemetry,
    userEmail: String?,
    activeKeyCode: String?,
    boundPlayerName: String? = null,
    boundGameUid: String? = null,
    isAdmin: Boolean,
    keyVerification: KeyVerificationOutcome,
    onRefreshTelemetry: () -> Unit,
    onVerifyKey: (String) -> Unit,
    onClearKeyError: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val telegramUrl = stringResource(R.string.telegram_url)
    var showKeyForm by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SETTINGS & SYSTEM",
                        style = MaterialTheme.typography.headlineMedium,
                        color = HyperCyan
                    )
                    Text(
                        text = "Device Telemetry, Access Key & Support",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                StatusBadgePill(
                    label = if (telemetry.isHealthyAndConnected) "ONLINE" else "OFFLINE",
                    color = if (telemetry.isHealthyAndConnected) StatusConnectedBlue else StatusDisconnectedRed
                )
            }
        }

        // Strict single-owner Admin Panel card (ONLY visible to sk81124434145@gmail.com)
        if (isAdmin) {
            item {
                Glass3DCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = StatusVerifiedCyan
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = StatusVerifiedCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "OWNER ADMIN DASHBOARD",
                                style = MaterialTheme.typography.titleMedium,
                                color = StatusVerifiedCyan
                            )
                        }
                        Text(
                            text = "Generate new access keys, set expiry dates, revoke keys, and monitor connected devices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        NeonButton3D(
                            text = "OPEN ADMIN DASHBOARD",
                            icon = Icons.Default.AdminPanelSettings,
                            accentColor = StatusVerifiedCyan,
                            onClick = onOpenAdminDashboard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_open_admin_button")
                        )
                    }
                }
            }
        }

        // Account & Active Access Key Card
        item {
            Glass3DCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonBlue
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = HyperCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "ACCESS KEY & SESSION",
                                style = MaterialTheme.typography.titleSmall,
                                color = HyperCyan
                            )
                        }
                        StatusBadgePill(
                            label = if (!activeKeyCode.isNullOrBlank()) "VERIFIED" else "NO KEY",
                            color = if (!activeKeyCode.isNullOrBlank()) NeonGreen else NeonRed,
                            pulsing = false
                        )
                    }

                    SettingsInfoRow("ACCOUNT", userEmail ?: "Signed-in Operator")
                    if (!boundPlayerName.isNullOrBlank()) {
                        SettingsInfoRow("PLAYER NAME", boundPlayerName)
                    }
                    SettingsInfoRow("ACTIVE KEY", activeKeyCode ?: "Not linked")
                    ConnectUidLedBadge(gameUid = boundGameUid, compact = true)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeonButton3D(
                            text = if (showKeyForm) "HIDE KEY FORM" else "SWITCH KEY",
                            icon = Icons.Default.Key,
                            filled = false,
                            accentColor = NeonBlue,
                            onClick = { showKeyForm = !showKeyForm },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_toggle_key_form_button")
                        )
                        NeonButton3D(
                            text = "GET KEY",
                            icon = Icons.AutoMirrored.Filled.Send,
                            filled = false,
                            accentColor = NeonGreen,
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_get_key_telegram_button")
                        )
                    }
                }
            }
        }

        if (showKeyForm) {
            item {
                AccessKeyGateScreen(
                    userEmail = userEmail,
                    activeKeyCode = activeKeyCode,
                    isAdmin = isAdmin,
                    verificationOutcome = keyVerification,
                    onVerifyKey = onVerifyKey,
                    onClearError = onClearKeyError,
                    onOpenAdminPanel = onOpenAdminDashboard,
                    onSignOut = onSignOut,
                    embeddedInHub = true
                )
            }
        }

        // Display Over Other Apps (Floating Overlay HUD) Card
        item {
            FloatingOverlayControlCard()
        }

        // Device Connect Telemetry Card
        item {
            val deviceColor = if (telemetry.isHealthyAndConnected) NeonGreen else NeonRed
            Glass3DCard(
                modifier = Modifier.fillMaxWidth(),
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Devices,
                                contentDescription = null,
                                tint = deviceColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "DEVICE CONNECT TELEMETRY",
                                style = MaterialTheme.typography.titleSmall,
                                color = deviceColor
                            )
                        }
                        StatusBadgePill(
                            label = if (telemetry.isHealthyAndConnected) "CONNECTED" else "CHECK LINK",
                            color = deviceColor,
                            pulsing = false
                        )
                    }

                    SettingsInfoRow("DEVICE", telemetry.deviceName)
                    SettingsInfoRow("ANDROID OS", "${telemetry.androidVersion} (API ${telemetry.sdkInt})")
                    SettingsInfoRow("NETWORK", telemetry.networkTypeLabel)
                    SettingsInfoRow(
                        "BLUETOOTH",
                        if (telemetry.bluetoothAdapterReady) "Ready" else "Standby / Permission Needed"
                    )

                    NeonButton3D(
                        text = "REFRESH DEVICE LINK",
                        icon = Icons.Default.Refresh,
                        filled = false,
                        accentColor = deviceColor,
                        onClick = onRefreshTelemetry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_refresh_telemetry_button")
                    )
                }
            }
        }

        // Dedicated Official Telegram Support Section (@lAnimeshTrader)
        item {
            TelegramSupportSectionCard()
        }

        // System & Safety Policy Notice
        item {
            Glass3DCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "PREDICTOR 5.0 — SYSTEM & SAFETY POLICY",
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonPurple
                        )
                        Text(
                            text = "All number and Big/Small results in PREDICTOR 5.0 are randomly simulated or manually logged entries. This app does not claim guaranteed predictions or winning accuracy, and contains no real-money betting, deposits, or withdrawals.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Sign Out
        item {
            NeonButton3D(
                text = "SIGN OUT SESSION",
                icon = Icons.AutoMirrored.Filled.Logout,
                filled = false,
                accentColor = NeonRed,
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_sign_out_button")
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SettingsInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary
        )
    }
}
