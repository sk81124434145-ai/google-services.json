package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KeyVerificationOutcome
import com.example.ui.components.Glass3DCard
import com.example.ui.components.JarvisHudBackground
import com.example.ui.components.NeonButton3D
import com.example.ui.components.SkullHologramCore
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AccessKeyGateScreen(
    userEmail: String?,
    activeKeyCode: String?,
    isAdmin: Boolean,
    verificationOutcome: KeyVerificationOutcome,
    onVerifyKey: (String) -> Unit,
    onClearError: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
    embeddedInHub: Boolean = false
) {
    val context = LocalContext.current
    val telegramUrl = stringResource(R.string.telegram_url)
    var keyInput by rememberSaveable { mutableStateOf(activeKeyCode.orEmpty()) }
    val isVerifying = verificationOutcome is KeyVerificationOutcome.Verifying

    val contentColumn: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (!embeddedInHub) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadgePill(
                        label = userEmail?.take(20) ?: "SIGNED IN",
                        color = NeonBlue
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isAdmin) {
                            Surface(
                                onClick = onOpenAdminPanel,
                                shape = RoundedCornerShape(12.dp),
                                color = StatusVerifiedCyan.copy(alpha = 0.14f),
                                border = BorderStroke(1.2.dp, StatusVerifiedCyan.copy(alpha = 0.8f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("gate_admin_panel_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = StatusVerifiedCyan,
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
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("gate_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign Out",
                                tint = TextSecondary
                            )
                        }
                    }
                }

                SkullHologramCore(size = 148.dp)

                Text(
                    text = stringResource(R.string.brand_header),
                    style = MaterialTheme.typography.headlineLarge,
                    color = HyperCyan,
                    textAlign = TextAlign.Center
                )

                if (isAdmin) {
                    NeonButton3D(
                        text = "OPEN ADMIN DASHBOARD",
                        icon = Icons.Default.AdminPanelSettings,
                        accentColor = StatusVerifiedCyan,
                        onClick = onOpenAdminPanel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gate_verified_admin_dashboard_button")
                    )
                }
            }

            if (!activeKeyCode.isNullOrBlank()) {
                Glass3DCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = StatusVerifiedCyan
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.status_key_verified),
                                style = MaterialTheme.typography.labelLarge,
                                color = StatusVerifiedCyan
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activeKeyCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verified Key",
                            tint = StatusVerifiedCyan,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // SECTION 1: ENTER KEY
            Glass3DCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonBlue
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VpnKey,
                            contentDescription = null,
                            tint = NeonBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.enter_key_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = HyperCyan
                            )
                            Text(
                                text = "Verify your access key through the secure Firestore backend",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = {
                            keyInput = it.uppercase()
                            onClearError()
                        },
                        label = { Text("ACCESS KEY CODE") },
                        placeholder = { Text("PRED-XXXX-XXXX-XXXX") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                tint = NeonBlue
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = HyperCyan),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (keyInput.isNotBlank()) onVerifyKey(keyInput) }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HyperCyan,
                            unfocusedBorderColor = GlassOutline,
                            focusedLabelColor = HyperCyan,
                            unfocusedLabelColor = TextSecondary,
                            cursorColor = HyperCyan,
                            focusedContainerColor = GlassSurface.copy(alpha = 0.65f),
                            unfocusedContainerColor = GlassSurface.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("access_key_input")
                    )

                    if (verificationOutcome is KeyVerificationOutcome.Denied) {
                        Text(
                            text = verificationOutcome.reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusDisconnectedRed,
                            modifier = Modifier.testTag("key_error_text")
                        )
                    }

                    NeonButton3D(
                        text = stringResource(R.string.verify_key_action),
                        icon = Icons.Default.LockOpen,
                        loading = isVerifying,
                        enabled = keyInput.isNotBlank(),
                        onClick = { onVerifyKey(keyInput) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enter_key_verify_button")
                    )
                }
            }

            // SECTION 2: GET KEY (TELEGRAM)
            Glass3DCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = HyperCyan
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = HyperCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.get_key_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = HyperCyan
                            )
                            Text(
                                text = "Official key provider on Telegram: @lAnimeshTrader",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    NeonButton3D(
                        text = stringResource(R.string.open_telegram_action),
                        icon = Icons.AutoMirrored.Filled.Send,
                        filled = false,
                        accentColor = HyperCyan,
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl))
                            context.startActivity(intent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("get_key_telegram_button")
                    )
                }
            }

            if (!embeddedInHub && isAdmin) {
                Glass3DCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = StatusVerifiedCyan
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.admin_panel_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = StatusVerifiedCyan
                        )
                        Text(
                            text = "Admin clearance verified — manage access keys, expiry dates, and connected devices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        NeonButton3D(
                            text = stringResource(R.string.admin_panel_title),
                            icon = Icons.Default.AdminPanelSettings,
                            filled = false,
                            accentColor = StatusVerifiedCyan,
                            onClick = onOpenAdminPanel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_admin_portal_button")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (embeddedInHub) {
        contentColumn()
    } else {
        JarvisHudBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                contentColumn()
            }
        }
    }
}
