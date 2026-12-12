package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.Glass3DCard
import com.example.ui.components.JarvisHudBackground
import com.example.ui.components.NeonButton3D
import com.example.ui.components.SkullHologramCore
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    adminLoginPending: Boolean = false,
    onPrepareAdminLogin: () -> Unit = {},
    onPrepareUserLogin: () -> Unit = {},
    onPrepareKeyLogin: (String) -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var accessKeyInput by rememberSaveable { mutableStateOf("") }
    var isKeyLoading by remember { mutableStateOf(false) }
    var isAdminLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var logoTapCount by remember { mutableStateOf(0) }
    var lastLogoTapMillis by remember { mutableStateOf(0L) }
    var adminShortcutRevealed by remember(adminLoginPending) { mutableStateOf(adminLoginPending) }
    val showAdminLogin = adminLoginPending || adminShortcutRevealed
    val anyLoading = isKeyLoading || isAdminLoading

    LaunchedEffect(Unit) {
        // Allow MainActivity's initial frame SurfaceSyncGroup to commit before launching CredentialManager
        delay(250L)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    val telegramUrl = stringResource(R.string.telegram_url)

    val triggerKeyUnlock: () -> Unit = {
        val cleaned = accessKeyInput.trim().uppercase()
        if (cleaned.length < 4) {
            errorMessage = "Please enter your access key first (e.g. PRED-XXXX-XXXX)."
        } else {
            errorMessage = null
            isKeyLoading = true
            onPrepareKeyLogin(cleaned)
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isKeyLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isKeyLoading = false
                    errorMessage = msg
                },
                scope = scope,
                onAuthCancelled = { diagnostic ->
                    isKeyLoading = false
                    errorMessage = diagnostic
                }
            )
        }
    }

    JarvisHudBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            StatusBadgePill(
                label = if (showAdminLogin) "ADMIN LOGIN MODE" else "ACCESS KEY REQUIRED",
                color = if (showAdminLogin) StatusVerifiedCyan else NeonBlue,
                icon = if (showAdminLogin) Icons.Default.AdminPanelSettings else Icons.Default.Shield
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val now = System.currentTimeMillis()
                        if (now - lastLogoTapMillis > 2500L) {
                            logoTapCount = 1
                        } else {
                            logoTapCount += 1
                        }
                        lastLogoTapMillis = now
                        if (logoTapCount >= 5) {
                            adminShortcutRevealed = true
                            onPrepareAdminLogin()
                            logoTapCount = 0
                        }
                    }
                    .testTag("auth_skull_logo_core")
            ) {
                SkullHologramCore(size = 186.dp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.brand_header),
                style = MaterialTheme.typography.displayMedium,
                color = HyperCyan,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (showAdminLogin) {
                    "Sign in with your authorized Administrator Google account to open the Admin Dashboard."
                } else {
                    "Enter your verified access key to unlock the holographic dashboard."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            Glass3DCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.enter_key_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonBlue
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = accessKeyInput,
                        onValueChange = { next ->
                            accessKeyInput = next.uppercase()
                            if (errorMessage != null) errorMessage = null
                        },
                        label = { Text(stringResource(R.string.access_key_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                tint = HyperCyan
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { triggerKeyUnlock() }),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HyperCyan,
                            unfocusedBorderColor = GlassOutline,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = HyperCyan,
                            unfocusedLabelColor = TextMuted,
                            focusedContainerColor = VoidDeep.copy(alpha = 0.72f),
                            unfocusedContainerColor = VoidDeep.copy(alpha = 0.52f),
                            cursorColor = HyperCyan
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_enter_key_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    NeonButton3D(
                        text = stringResource(R.string.verify_key_action),
                        icon = Icons.Default.LockOpen,
                        loading = isKeyLoading,
                        enabled = !anyLoading || isKeyLoading,
                        onClick = triggerKeyUnlock,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_verify_key_button")
                    )

                    if (showAdminLogin) {
                        Spacer(modifier = Modifier.height(12.dp))

                        NeonButton3D(
                            text = "ADMIN DASHBOARD LOGIN",
                            icon = Icons.Default.AdminPanelSettings,
                            filled = false,
                            accentColor = StatusVerifiedCyan,
                            loading = isAdminLoading,
                            enabled = !anyLoading || isAdminLoading,
                            onClick = {
                                errorMessage = null
                                isAdminLoading = true
                                onPrepareAdminLogin()
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isAdminLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isAdminLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { diagnostic ->
                                        isAdminLoading = false
                                        errorMessage = diagnostic
                                    }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_admin_dashboard_button")
                        )
                    }

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusDisconnectedRed,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Glass3DCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = HyperCyan
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.get_key_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = HyperCyan
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Need an access key? Contact the official Telegram channel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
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
                            .testTag("auth_get_key_telegram_button")
                    )
                }
            }
        }
    }
}
