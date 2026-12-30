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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KeyVerificationOutcome
import com.example.data.PlayerProfileStore
import com.example.ui.components.AnimatedCyberEntrance
import com.example.ui.components.AnimatedDiscoStarSkull
import com.example.ui.components.CyberOutlinedPillButton
import com.example.ui.components.CyberWarpedGridBackground
import com.example.ui.components.DiagonalStripedBlueButton
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonButton3D
import com.example.ui.components.TelegramSupportSectionCard
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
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
    val savedName = remember(context, userEmail) {
        PlayerProfileStore.getSavedName(context)
            ?: userEmail?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "PLAYER"
    }

    if (!embeddedInHub) {
        // Full-screen Screenshot 3 layout ("HELLO, <NAME>!" + disco skull + Submit / Get Key)
        CyberWarpedGridBackground(showTrendGraph = true) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 14.dp)
                    .widthIn(max = 460.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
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

                Spacer(modifier = Modifier.weight(0.55f))

                AnimatedCyberEntrance(delayMillis = 60, slideOffsetY = -24) {
                    AnimatedDiscoStarSkull(
                        drawableRes = R.drawable.img_skull_disco_key_1798599124292,
                        size = 190.dp,
                        contentDescription = "Enter Access Key Skull"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedCyberEntrance(delayMillis = 160) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) {
                                append("HELLO, ")
                            }
                            withStyle(SpanStyle(color = HyperCyan)) {
                                append("${savedName.uppercase()}!")
                            }
                        },
                        style = TextStyle(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 25.sp,
                            letterSpacing = 1.4.sp
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                AnimatedCyberEntrance(delayMillis = 240) {
                    Text(
                        text = "ENTER YOUR ACCESS KEY",
                        style = TextStyle(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            letterSpacing = 2.6.sp,
                            color = HyperCyan
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                AnimatedCyberEntrance(delayMillis = 320, slideOffsetY = 44) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = {
                            keyInput = it.uppercase()
                            onClearError()
                        },
                        placeholder = {
                            Text(
                                text = "Paste your Access Key!",
                                style = TextStyle(
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    color = Color(0xFF6B85A6)
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            letterSpacing = 1.2.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        ),
                        singleLine = true,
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
                            unfocusedBorderColor = Color(0xFF28588E),
                            focusedContainerColor = Color(0xFF040E21).copy(alpha = 0.85f),
                            unfocusedContainerColor = Color(0xFF030B1B).copy(alpha = 0.72f),
                            cursorColor = HyperCyan
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("access_key_input")
                    )

                    if (verificationOutcome is KeyVerificationOutcome.Denied) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusDisconnectedRed.copy(alpha = 0.16f),
                            border = BorderStroke(1.2.dp, StatusDisconnectedRed.copy(alpha = 0.85f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Key Error",
                                    tint = StatusDisconnectedRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = verificationOutcome.reason,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = StatusDisconnectedRed,
                                    modifier = Modifier.testTag("key_error_text")
                                )
                            }
                        }
                    }

                    DiagonalStripedBlueButton(
                        text = "Submit",
                        enabled = keyInput.trim().length >= 4 && !isVerifying,
                        loading = isVerifying,
                        onClick = { onVerifyKey(keyInput) },
                        modifier = Modifier.testTag("enter_key_verify_button")
                    )

                    CyberOutlinedPillButton(
                        text = "Get Key",
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl)))
                            }
                        },
                        modifier = Modifier.testTag("gate_get_key_button")
                    )

                    if (isAdmin) {
                        NeonButton3D(
                            text = "OPEN ADMIN DASHBOARD",
                            icon = Icons.Default.AdminPanelSettings,
                            accentColor = StatusVerifiedCyan,
                            filled = false,
                            onClick = onOpenAdminPanel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gate_verified_admin_dashboard_button")
                        )
                    }
                }
                }
            }
        }
        return
    }

    // Embedded Settings tab variant
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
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

        TelegramSupportSectionCard(modifier = Modifier.fillMaxWidth())
    }
}
