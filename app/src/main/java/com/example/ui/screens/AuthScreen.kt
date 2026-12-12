package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    adminLoginPending: Boolean = false,
    onPrepareAdminLogin: () -> Unit = {},
    onPrepareUserLogin: () -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isAdminLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                label = if (adminLoginPending) "ADMIN LOGIN MODE" else "SECURE HOLOGRAPHIC UPLINK",
                color = if (adminLoginPending) StatusVerifiedCyan else NeonBlue,
                icon = if (adminLoginPending) Icons.Default.AdminPanelSettings else Icons.Default.Shield
            )

            Spacer(modifier = Modifier.height(22.dp))

            SkullHologramCore(size = 200.dp)

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.brand_header),
                style = MaterialTheme.typography.displayMedium,
                color = HyperCyan,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (adminLoginPending) {
                    "Sign in with your authorized Administrator Google account to open the Admin Dashboard."
                } else {
                    "Authenticate with Google to verify your access key or open the Admin Dashboard."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Glass3DCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "IDENTITY AUTHENTICATION",
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonBlue
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    NeonButton3D(
                        text = stringResource(R.string.sign_in_google),
                        icon = Icons.Default.Login,
                        loading = isLoading,
                        enabled = !isAdminLoading,
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            if (!adminLoginPending) {
                                onPrepareUserLogin()
                            }
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = { diagnostic ->
                                    isLoading = false
                                    errorMessage = diagnostic
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_sign_in_button")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    NeonButton3D(
                        text = "ADMIN DASHBOARD LOGIN",
                        icon = Icons.Default.AdminPanelSettings,
                        filled = false,
                        accentColor = StatusVerifiedCyan,
                        loading = isAdminLoading,
                        enabled = !isLoading,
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
