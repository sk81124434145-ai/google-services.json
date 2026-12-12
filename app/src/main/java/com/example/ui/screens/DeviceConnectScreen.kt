package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceMonitor
import com.example.data.DeviceTelemetry
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonButton3D
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.StatusConnectedBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DeviceConnectScreen(
    telemetry: DeviceTelemetry,
    activeKeyCode: String?,
    onRefreshTelemetry: () -> Unit
) {
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        onRefreshTelemetry()
        val allGranted = results.values.all { it }
        permissionMessage = if (allGranted) {
            "All requested device telemetry permissions granted."
        } else {
            "Some optional device permissions were declined. Core device telemetry remains active."
        }
    }

    val isConnectedAndSupported = telemetry.isHealthyAndConnected
    val indicatorColor = if (isConnectedAndSupported) StatusConnectedBlue else StatusDisconnectedRed

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Primary Device Status 3D Hologram Card
        Glass3DCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = indicatorColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(indicatorColor.copy(alpha = 0.16f))
                        .border(2.dp, indicatorColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isConnectedAndSupported) Icons.Default.PhoneAndroid else Icons.Default.ErrorOutline,
                        contentDescription = "Device connection status",
                        tint = indicatorColor,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = telemetry.deviceName.uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    modifier = Modifier.testTag("connected_device_name")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadgePill(
                        label = when {
                            !telemetry.deviceSupported -> stringResource(R.string.status_device_unsupported)
                            telemetry.networkConnected -> stringResource(R.string.status_device_connected)
                            else -> stringResource(R.string.status_device_disconnected)
                        },
                        color = indicatorColor,
                        icon = if (isConnectedAndSupported) Icons.Default.CheckCircle else Icons.Default.WifiOff,
                        modifier = Modifier.testTag("device_connection_badge")
                    )

                    if (isConnectedAndSupported && !activeKeyCode.isNullOrBlank()) {
                        StatusBadgePill(
                            label = stringResource(R.string.status_access_granted),
                            color = StatusVerifiedCyan,
                            icon = Icons.Default.Security,
                            modifier = Modifier.testTag("device_access_granted_badge")
                        )
                    }
                }

                Text(
                    text = if (isConnectedAndSupported) {
                        "Blue Indicator Active — Supported Android hardware connected via ${telemetry.networkTypeLabel}."
                    } else {
                        "Red Indicator Active — Device is offline or running an unsupported Android environment."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // Hardware Telemetry Breakdown
        Glass3DCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = NeonBlue
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "HARDWARE TELEMETRY",
                    style = MaterialTheme.typography.titleSmall,
                    color = HyperCyan
                )
                TelemetryRow(
                    icon = Icons.Default.PhoneAndroid,
                    label = "DEVICE MODEL",
                    value = telemetry.deviceName
                )
                TelemetryRow(
                    icon = Icons.Default.Memory,
                    label = "ANDROID OS",
                    value = "Android ${telemetry.androidVersion} (API ${telemetry.sdkInt})"
                )
                TelemetryRow(
                    icon = if (telemetry.networkConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
                    label = "NETWORK UPLINK",
                    value = telemetry.networkTypeLabel,
                    valueColor = if (telemetry.networkConnected) StatusConnectedBlue else StatusDisconnectedRed
                )
                TelemetryRow(
                    icon = Icons.Default.Bluetooth,
                    label = "BLUETOOTH HARDWARE",
                    value = if (telemetry.bluetoothAdapterReady) "AVAILABLE" else "UNAVAILABLE"
                )
            }
        }

        // Runtime Permissions Control Card
        Glass3DCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = HyperCyan
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "DEVICE PERMISSIONS",
                    style = MaterialTheme.typography.titleSmall,
                    color = HyperCyan
                )
                PermissionStatusRow(
                    icon = Icons.Default.Bluetooth,
                    title = "Bluetooth Connect",
                    subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "Android 12+ hardware link check" else "Granted automatically on this Android version",
                    granted = telemetry.bluetoothPermissionGranted
                )
                PermissionStatusRow(
                    icon = Icons.Default.NotificationsActive,
                    title = "Telemetry Alerts",
                    subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) "Android 13+ notification permission" else "Granted automatically on this Android version",
                    granted = telemetry.notificationsPermissionGranted
                )

                if (permissionMessage != null) {
                    Text(
                        text = permissionMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = HyperCyan
                    )
                }

                val neededPermissions = remember { DeviceMonitor.requiredRuntimePermissions() }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeonButton3D(
                        text = "REQUEST PERMISSIONS",
                        icon = Icons.Default.Security,
                        onClick = {
                            if (neededPermissions.isNotEmpty()) {
                                permissionsLauncher.launch(neededPermissions)
                            } else {
                                onRefreshTelemetry()
                                permissionMessage = "All permissions are already granted on API ${Build.VERSION.SDK_INT}."
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("request_device_permissions_button")
                    )
                    NeonButton3D(
                        text = "SCAN",
                        icon = Icons.Default.Refresh,
                        filled = false,
                        onClick = onRefreshTelemetry,
                        modifier = Modifier.testTag("refresh_device_telemetry_button")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun TelemetryRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = TextPrimary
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
                imageVector = icon,
                contentDescription = null,
                tint = NeonBlue,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = valueColor
        )
    }
}

@Composable
private fun PermissionStatusRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) StatusConnectedBlue else StatusDisconnectedRed,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
        StatusBadgePill(
            label = if (granted) "GRANTED" else "NEEDED",
            color = if (granted) StatusConnectedBlue else StatusDisconnectedRed,
            pulsing = !granted
        )
    }
}
