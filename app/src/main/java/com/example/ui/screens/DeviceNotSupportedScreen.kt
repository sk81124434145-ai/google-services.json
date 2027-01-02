package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.PhonelinkErase
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.ui.components.Glass3DCard
import com.example.ui.components.NeonButton3D
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusWarningAmber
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
    val upgradeUrl = stringResource(R.string.telegram_upgrade_device_url)

    val infinite = rememberInfiniteTransition(label = "red_alert_transition")
    val alertPulse by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alert_pulse"
    )
    val sonarWave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar_wave"
    )
    val orbitDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_deg"
    )
    val scanY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_y"
    )
    val sheenOffset by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_offset"
    )

    val openUpgradeTelegram: () -> Unit = {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upgradeUrl)))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1F040A),
                        ObsidianBlack,
                        Color(0xFF160308)
                    )
                )
            )
            .testTag("device_not_supported_screen")
    ) {
        // Animated Red Alert radial wash, subtle hazard grid & sweeping crimson scanline
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonRed.copy(alpha = 0.24f * alertPulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.22f),
                    radius = w * 0.92f
                ),
                radius = w * 0.92f,
                center = Offset(w * 0.5f, h * 0.22f)
            )

            // Bottom crimson alert glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonRed.copy(alpha = 0.16f * alertPulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.95f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.5f, h * 0.95f)
            )

            // Sweeping red radar scanline
            val y = scanY * h
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        NeonRed.copy(alpha = 0.18f),
                        NeonRed.copy(alpha = 0.5f),
                        Color.Transparent
                    ),
                    startY = y - 22f,
                    endY = y + 22f
                ),
                topLeft = Offset(0f, y - 22f),
                size = Size(w, 44f)
            )

            // Thin subtle grid lines
            val step = 58.dp.toPx()
            var gx = 0f
            while (gx <= w) {
                drawLine(
                    color = NeonRed.copy(alpha = 0.06f),
                    start = Offset(gx, 0f),
                    end = Offset(gx, h),
                    strokeWidth = 1f
                )
                gx += step
            }
            var gy = 0f
            while (gy <= h) {
                drawLine(
                    color = NeonRed.copy(alpha = 0.06f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1f
                )
                gy += step
            }
        }

        // Flashing perimeter Red Alert border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(6.dp)
                .border(
                    width = 1.5.dp,
                    color = NeonRed.copy(alpha = 0.25f + 0.55f * alertPulse),
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top blinking RED ALERT banner bar
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NeonRed.copy(alpha = 0.16f + 0.1f * alertPulse),
                    border = BorderStroke(1.5.dp, NeonRed.copy(alpha = 0.7f + 0.3f * alertPulse)),
                    modifier = Modifier.testTag("red_alert_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .graphicsLayer { alpha = 0.35f + 0.65f * alertPulse }
                                .clip(CircleShape)
                                .background(NeonRed)
                        )
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Red Alert",
                            tint = NeonRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "RED ALERT · SYSTEM LOCKED",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.4.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                // Custom Animated Upgrade / Device Not Supported Logo
                UpgradeDeviceBlockedLogo(
                    sonarWave = sonarWave,
                    orbitDeg = orbitDeg,
                    alertPulse = alertPulse
                )

                // Bold headline
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "DEVICE NOT SUPPORTED",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        ),
                        color = NeonRed,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "UPGRADE REQUIRED TO UNLOCK THIS DEVICE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = NeonGold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "This device has been paused or removed from supported hardware access. Upgrade device support to restore full PREDICTOR 5.0 access instantly.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = RajdhaniFontFamily),
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                // Premium ₹1,499 Upgrade Price Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = VoidDeep.copy(alpha = 0.94f),
                    border = BorderStroke(
                        width = 1.6.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                NeonRed,
                                NeonGold,
                                NeonRed.copy(alpha = 0.85f)
                            )
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("device_upgrade_price_card")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Diagonal crimson-gold glow sheen
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val sx = sheenOffset * size.width
                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        NeonGold.copy(alpha = 0.14f),
                                        Color.Transparent
                                    ),
                                    start = Offset(sx - 90f, 0f),
                                    end = Offset(sx + 90f, size.height)
                                ),
                                start = Offset(sx - 50f, -40f),
                                end = Offset(sx + 50f, size.height + 40f),
                                strokeWidth = 110f
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Upgrade,
                                        contentDescription = null,
                                        tint = NeonGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "DEVICE SUPPORT UPGRADE",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = OrbitronFontFamily,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = NeonRed.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.8f))
                                ) {
                                    Text(
                                        text = "ALERT",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = OrbitronFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 9.sp
                                        ),
                                        color = NeonRed,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            // Big price highlight: ₹1,499
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF1D060C),
                                border = BorderStroke(1.2.dp, NeonGold.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "UPGRADE PRICE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = OrbitronFontFamily,
                                            letterSpacing = 1.6.sp
                                        ),
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "₹1,499",
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = OrbitronFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 42.sp,
                                            letterSpacing = 1.5.sp
                                        ),
                                        color = NeonGold,
                                        modifier = Modifier.testTag("upgrade_price_text")
                                    )
                                    Text(
                                        text = "ONE-TIME DEVICE SUPPORT ACTIVATION",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = NeonGreen
                                    )
                                }
                            }

                            // Feature bullets
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                UpgradeChecklistRow("Instant unlock on this blocked device")
                                UpgradeChecklistRow("Full access to all 21 PREDICTOR 5.0 modules")
                                UpgradeChecklistRow("Verified activation via @lAnimeshTrader")
                            }

                            // Striped crimson Upgrade CTA button
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NeonRed,
                                border = BorderStroke(1.4.dp, NeonGold.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = openUpgradeTelegram)
                                    .testTag("device_not_supported_telegram_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stripeW = 22f
                                        var x = -size.height
                                        while (x < size.width + size.height) {
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.14f),
                                                start = Offset(x, size.height),
                                                end = Offset(x + size.height, 0f),
                                                strokeWidth = stripeW
                                            )
                                            x += stripeW * 2.2f
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Upgrade Device Support",
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Text(
                                            text = "UPGRADE NOW — ₹1,499",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = OrbitronFontFamily,
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 1.1.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Detected Device Status Card
                Glass3DCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = NeonRed
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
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
                            color = NeonRed.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.55f)),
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
                                    text = "Live Sync Active — Auto-unlocks after upgrade approval",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HyperCyan
                                )
                            }
                        }
                    }
                }

                // Check Permission button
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

                // Sign Out button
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

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun UpgradeDeviceBlockedLogo(
    sonarWave: Float,
    orbitDeg: Float,
    alertPulse: Float
) {
    Box(
        modifier = Modifier
            .size(164.dp)
            .testTag("upgrade_device_not_supported_logo"),
        contentAlignment = Alignment.Center
    ) {
        // Expanding sonar rings + rotating warning arc + glowing crimson shield
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val baseR = size.minDimension * 0.34f

            // Expanding outer sonar shockwave
            val waveR = baseR + sonarWave * size.minDimension * 0.16f
            drawCircle(
                color = NeonRed.copy(alpha = (1f - sonarWave) * 0.55f),
                radius = waveR,
                center = c,
                style = Stroke(width = 3f)
            )

            // Secondary glowing halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonRed.copy(alpha = 0.35f * alertPulse),
                        Color.Transparent
                    ),
                    center = c,
                    radius = size.minDimension * 0.48f
                ),
                radius = size.minDimension * 0.48f,
                center = c
            )

            // Orbiting crimson/gold warning arcs
            rotate(degrees = orbitDeg, pivot = c) {
                val arcSize = size.minDimension * 0.80f
                val topLeft = Offset(c.x - arcSize / 2f, c.y - arcSize / 2f)
                drawArc(
                    color = NeonRed,
                    startAngle = 0f,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = NeonGold,
                    startAngle = 120f,
                    sweepAngle = 48f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = NeonRed.copy(alpha = 0.85f),
                    startAngle = 210f,
                    sweepAngle = 82f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                )
            }

            // Sharp warning triangle shield silhouette behind phone-block icon
            val shieldPath = Path().apply {
                moveTo(c.x, c.y - baseR * 0.98f)
                lineTo(c.x + baseR * 0.92f, c.y - baseR * 0.56f)
                lineTo(c.x + baseR * 0.78f, c.y + baseR * 0.42f)
                lineTo(c.x, c.y + baseR * 1.02f)
                lineTo(c.x - baseR * 0.78f, c.y + baseR * 0.42f)
                lineTo(c.x - baseR * 0.92f, c.y - baseR * 0.56f)
                close()
            }
            drawPath(
                path = shieldPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF420916), Color(0xFF1A040A))
                )
            )
            drawPath(
                path = shieldPath,
                color = NeonRed.copy(alpha = 0.65f + 0.35f * alertPulse),
                style = Stroke(width = 4.5f, join = StrokeJoin.Round)
            )
        }

        // Inner blocked phone emblem
        Icon(
            imageVector = Icons.Default.PhonelinkErase,
            contentDescription = "Upgrade Device Not Supported Logo",
            tint = NeonRed,
            modifier = Modifier
                .size(48.dp)
                .graphicsLayer {
                    val s = 0.96f + 0.08f * alertPulse
                    scaleX = s
                    scaleY = s
                }
        )

        // Floating top-right UPGRADE arrow chip
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = NeonGold,
            border = BorderStroke(1.5.dp, Color.White),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Upgrade",
                    tint = Color(0xFF2B1300),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "UPGRADE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 8.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = Color(0xFF2B1300)
                )
            }
        }

        // Bottom blocked shield badge
        Surface(
            shape = CircleShape,
            color = StatusWarningAmber,
            border = BorderStroke(1.5.dp, Color(0xFF1F040A)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.GppBad,
                    contentDescription = "Blocked",
                    tint = Color(0xFF2A050B),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun UpgradeChecklistRow(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = NeonGreen,
            modifier = Modifier.size(17.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            ),
            color = TextPrimary
        )
    }
}
