package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.overlay.OverlayController
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextSecondary

@Composable
fun FloatingOverlayControlCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isOverlayRunning by OverlayController.isOverlayRunning.collectAsStateWithLifecycle()
    var hasPermission by remember { mutableStateOf(OverlayController.hasOverlayPermission(context)) }
    var pendingExpandStart by remember { mutableStateOf<Boolean?>(null) }

    // Re-check overlay permission immediately when returning from Android Settings
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = OverlayController.hasOverlayPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        val expand = pendingExpandStart ?: true
        pendingExpandStart = null
        if (OverlayController.startOverlay(context, startExpanded = expand)) {
            Toast.makeText(
                context,
                "Floating HUD active over display",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val launchOverlaySafely: (Boolean) -> Unit = { startExpanded ->
        hasPermission = OverlayController.hasOverlayPermission(context)
        if (!hasPermission) {
            OverlayController.requestOverlayPermission(context)
            Toast.makeText(
                context,
                "Allow 'Display over other apps' then tap Launch again",
                Toast.LENGTH_LONG
            ).show()
        } else {
            val needsNotifPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            if (needsNotifPermission) {
                pendingExpandStart = startExpanded
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                if (OverlayController.startOverlay(context, startExpanded = startExpanded)) {
                    Toast.makeText(
                        context,
                        "Floating HUD active over display",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val accentColor = when {
        isOverlayRunning -> NeonGreen
        hasPermission -> HyperCyan
        else -> StatusWarningAmber
    }
    val statusLabel = when {
        isOverlayRunning -> stringResource(R.string.overlay_status_active)
        hasPermission -> stringResource(R.string.overlay_status_ready)
        else -> stringResource(R.string.overlay_status_needed)
    }

    Glass3DCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("floating_overlay_control_card"),
        accentColor = accentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(21.dp)
                    )
                    Column {
                        Text(
                            text = "DISPLAY OVER OTHER APPS",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = accentColor
                        )
                        Text(
                            text = "Floating Radar Analyzer Bubble & Live Clock",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                StatusBadgePill(
                    label = if (isOverlayRunning) "LIVE" else if (hasPermission) "READY" else "LOCKED",
                    color = accentColor,
                    pulsing = isOverlayRunning
                )
            }

            Text(
                text = if (isOverlayRunning) {
                    "Overlay HUD is floating on screen. Drag the bubble to any edge, tap to expand the neural analyzer, or press Stop anytime."
                } else if (hasPermission) {
                    "Permission granted! Launch the draggable floating HUD to analyze live periods while using any app."
                } else {
                    "Grant 'Display over other apps' permission once so Predictor 5.0 can float as a live analyzer bubble over your screen."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (isOverlayRunning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonButton3D(
                        text = "EXPAND HUD",
                        icon = Icons.Default.OpenInNew,
                        filled = false,
                        accentColor = NeonBlue,
                        onClick = { launchOverlaySafely(true) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("overlay_expand_button")
                    )
                    NeonButton3D(
                        text = stringResource(R.string.overlay_stop_hud),
                        icon = Icons.Default.Close,
                        filled = true,
                        accentColor = NeonRed,
                        onClick = { OverlayController.stopOverlay(context) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("overlay_stop_button")
                    )
                }
            } else if (hasPermission) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonButton3D(
                        text = stringResource(R.string.overlay_launch_hud),
                        icon = Icons.Default.Layers,
                        filled = true,
                        accentColor = NeonGreen,
                        onClick = { launchOverlaySafely(true) },
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("overlay_launch_button")
                    )
                    NeonButton3D(
                        text = "BUBBLE",
                        icon = Icons.Default.RadioButtonChecked,
                        filled = false,
                        accentColor = NeonPurple,
                        onClick = { launchOverlaySafely(false) },
                        modifier = Modifier
                            .weight(0.75f)
                            .testTag("overlay_bubble_button")
                    )
                }
            } else {
                NeonButton3D(
                    text = stringResource(R.string.overlay_enable_permission),
                    icon = Icons.Default.Layers,
                    filled = true,
                    accentColor = StatusWarningAmber,
                    onClick = {
                        OverlayController.requestOverlayPermission(context)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("overlay_enable_permission_button")
                )
            }
        }
    }
}
