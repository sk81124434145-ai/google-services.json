package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.ui.components.Glass3DCard
import com.example.ui.components.JarvisHudBackground
import com.example.ui.components.NeonButton3D
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonRed
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep

@Composable
fun DeviceNotSupportedScreen(
    telemetry: DeviceTelemetry,
    userEmail: String?,
    isChecking: Boolean,
    onRecheckPermission: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val telegramUrl = stringResource(R.string.telegram_url)

    JarvisHudBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .testTag("device_not_supported_screen"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    NeonRed.copy(alpha = 0.34f),
                                    VoidDeep.copy(alpha = 0.92f)
                                )
                            )
                        )
                        .border(2.dp, NeonRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GppBad,
                        contentDescription = "Device Not Supported",
                        tint = NeonRed,
                        modifier = Modifier.size(48.dp)
                    )
                }

                StatusBadgePill(
                    label = "ERROR · DEVICE NOT SUPPORTED",
                    color = StatusDisconnectedRed,
                    pulsing = true
                )

                Text(
                    text = "DEVICE NOT SUPPORTED",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = NeonRed,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "This device has been removed or is not permitted to run PREDICTOR 5.0. Once the administrator grants permission for this device, the app will automatically unlock.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Glass3DCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = NeonRed
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Devices,
                                contentDescription = null,
                                tint = NeonRed,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "DETECTED DEVICE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Text(
                                    text = telemetry.deviceName.ifBlank { "Android Device" },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NeonRed.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "STATUS: DEVICE NOT SUPPORTED (ADMIN REMOVED)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NeonRed
                                )
                                if (!userEmail.isNullOrBlank()) {
                                    Text(
                                        text = "Account: $userEmail",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = "Live Sync Active — Waiting for Admin Permission...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HyperCyan
                                )
                            }
                        }
                    }
                }

                NeonButton3D(
                    text = "CHECK PERMISSION",
                    icon = Icons.Default.Refresh,
                    accentColor = NeonBlue,
                    loading = isChecking,
                    onClick = onRecheckPermission,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("device_not_supported_recheck_button")
                )

                NeonButton3D(
                    text = "CONTACT ADMIN ON TELEGRAM",
                    icon = Icons.AutoMirrored.Filled.Send,
                    accentColor = HyperCyan,
                    filled = false,
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl)))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("device_not_supported_telegram_button")
                )

                Spacer(modifier = Modifier.height(4.dp))

                NeonButton3D(
                    text = "SIGN OUT / SWITCH ACCOUNT",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    accentColor = StatusDisconnectedRed,
                    filled = false,
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("device_not_supported_sign_out_button")
                )
            }
        }
    }
}
