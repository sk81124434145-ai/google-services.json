package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.TextSecondary

private val ProtocolCardBgTop = Color(0xFF06152E)
private val ProtocolCardBgMid = Color(0xFF030B1B)
private val ProtocolCardBgBot = Color(0xFF061735)
private val ProtocolBorderBlue = Color(0xFF1F7AE0)
private val ProtocolRowBg = Color(0xFF051126)
private val ProtocolBadgeBlue = Color(0xFF1E88FF)
private val VerifiedBlue = Color(0xFF2EA8FF)

/**
 * Computes a short, stable, real device identifier from ANDROID_ID or model hash
 * for display inside the "DEVICE ID : XXXXXX" HUD slot.
 */
@Composable
fun rememberShortDeviceId(telemetry: DeviceTelemetry): String {
    val context = LocalContext.current
    return remember(context, telemetry.model) {
        val raw = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty()
        val source = if (raw.isNotBlank()) raw else "${telemetry.manufacturer}_${telemetry.model}"
        source.takeLast(8).uppercase().ifBlank { "DEV00001" }
    }
}

private fun openOfficialTelegram(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

/**
 * Post-login top header matching the uploaded reference screenshot:
 * Row 1: "HEY, " (white) + "<USERNAME>" (cyan) | API ONLINE pill | EXIT button
 * Row 2: "Gold PLAN" | Copyable "DEVICE ID : XXXXXXXX" pill
 */
@Composable
fun VideoDashboardHeaderCard(
    telemetry: DeviceTelemetry,
    boundPlayerName: String?,
    fallbackUsername: String? = null,
    isAdmin: Boolean,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val deviceId = rememberShortDeviceId(telemetry)
    val greetingName = boundPlayerName?.trim()?.takeIf { it.isNotEmpty() }?.uppercase()
        ?: fallbackUsername?.substringBefore("@")?.trim()?.takeIf { it.isNotEmpty() }?.uppercase()
        ?: if (isAdmin) "ADMIN" else "PLAYER"
    val planLabel = if (isAdmin) "ADMIN PLAN" else "Gold PLAN"
    val planColor = if (isAdmin) HyperCyan else NeonGold

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF040D20).copy(alpha = 0.96f),
                        Color(0xFF030814).copy(alpha = 0.94f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        ProtocolBorderBlue.copy(alpha = 0.65f),
                        HyperCyan.copy(alpha = 0.3f),
                        ProtocolBorderBlue.copy(alpha = 0.55f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("video_dashboard_header_card"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: HEY, <USERNAME> | API ONLINE | EXIT
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) {
                        append("HEY, ")
                    }
                    withStyle(SpanStyle(color = HyperCyan)) {
                        append(greetingName)
                    }
                },
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    letterSpacing = 0.8.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BlinkingApiOnlineBadge(online = telemetry.networkConnected, compact = true)

                Surface(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0D1D38),
                    border = BorderStroke(1.dp, ProtocolBorderBlue.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 32.dp)
                        .testTag("header_to_exit_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "LOGOUT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = TextSecondary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout session",
                            tint = HyperCyan,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }

        // Subtle glowing divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            HyperCyan.copy(alpha = 0.4f),
                            ProtocolBorderBlue.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Row 2: Gold PLAN | Copyable DEVICE ID pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = planLabel,
                style = TextStyle(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    letterSpacing = 1.0.sp,
                    color = planColor
                )
            )

            Surface(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Device ID", deviceId))
                    Toast.makeText(context, "Device ID copied: $deviceId", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(50),
                color = Color(0xFF06152E),
                border = BorderStroke(1.dp, ProtocolBorderBlue.copy(alpha = 0.55f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("copy_device_id_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "DEVICE ID : $deviceId",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.7.sp,
                            color = TextSecondary
                        )
                    )
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Device ID",
                        tint = HyperCyan,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

/**
 * Slim status ticker bar right below the header matching the uploaded reference:
 * "@lAnimeshTrader ✓  •  SECURE CONNECTION ESTABLISHED"
 */
@Composable
fun SecureConnectionTickerBar(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val telegramUrl = stringResource(R.string.telegram_url)
    val infinite = rememberInfiniteTransition(label = "secure_conn_pulse")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF051733), Color(0xFF030E21), Color(0xFF051733))
                )
            )
            .border(
                width = 1.dp,
                color = ProtocolBorderBlue.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp)
            )
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("secure_connection_ticker_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { openOfficialTelegram(context, telegramUrl) }
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = "@lAnimeshTrader",
                style = TextStyle(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = HyperCyan
                )
            )
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = "Verified Official Admin",
                tint = VerifiedBlue,
                modifier = Modifier.size(14.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(4.dp)
                .alpha(glowAlpha)
                .clip(CircleShape)
                .background(HyperCyan)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "Secure connection",
                tint = HyperCyan.copy(alpha = glowAlpha),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "SECURE CONNECTION ESTABLISHED",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    letterSpacing = 0.9.sp,
                    color = Color(0xFFCDE6FF)
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Large glowing hooded skull hero card matching the exact left panel of the uploaded screenshot:
 * Centered skull emblem with cyan radial aura + "PREDICTOR 5.0" + "OFFICIAL GAME HUB".
 */
@Composable
fun OfficialGameHubHeroCard(
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "hub_hero_glow")
    val auraAlpha by infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.64f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_alpha"
    )
    val floatY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_float_y"
    )
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_orbit"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF040D21), Color(0xFF020714), Color(0xFF051129))
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        HyperCyan.copy(alpha = 0.55f),
                        ProtocolBorderBlue.copy(alpha = 0.45f),
                        ProtocolBorderBlue.copy(alpha = 0.25f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(vertical = 22.dp, horizontal = 16.dp)
            .testTag("official_game_hub_hero_card"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(144.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                NeonBlue.copy(alpha = auraAlpha),
                                ProtocolBorderBlue.copy(alpha = auraAlpha * 0.42f),
                                Color.Transparent
                            )
                        )
                    )
                    val c = Offset(this.size.width / 2f, this.size.height / 2f)
                    val r = this.size.minDimension * 0.46f
                    val topLeft = Offset(c.x - r, c.y - r)
                    val arcSize = androidx.compose.ui.geometry.Size(r * 2f, r * 2f)
                    drawArc(
                        color = HyperCyan.copy(alpha = 0.6f),
                        startAngle = orbitAngle,
                        sweepAngle = 78f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                    drawArc(
                        color = ProtocolBorderBlue.copy(alpha = 0.55f),
                        startAngle = orbitAngle + 180f,
                        sweepAngle = 68f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.img_predictor_logo_v5),
                    contentDescription = "Predictor 5.0 Official Emblem",
                    contentScale = ContentScale.Crop,
                    alignment = BiasAlignment(0f, -0.42f),
                    modifier = Modifier
                        .size(114.dp)
                        .graphicsLayer {
                            translationY = floatY.dp.toPx()
                        }
                        .clip(CircleShape)
                        .border(1.4.dp, HyperCyan.copy(alpha = auraAlpha), CircleShape)
                )
            }

            Text(
                text = "PREDICTOR 5.0",
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    letterSpacing = 2.6.sp,
                    color = Color.White
                ),
                textAlign = TextAlign.Center
            )

            Text(
                text = "OFFICIAL GAME HUB",
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp,
                    letterSpacing = 3.2.sp,
                    color = Color(0xFF9AC2EC)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Exact "SYSTEM PROTOCOLS" card matching both panels of the uploaded screenshot:
 * `#` icon box + SYSTEM PROTOCOLS + OFFICIAL 5.0 pill + rows 01, 02, 03 with
 * red highlighted SCAM and verified clickable `@lAnimeshTrader ✓`.
 */
@Composable
fun SystemProtocolsCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val telegramUrl = stringResource(R.string.telegram_url)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(ProtocolCardBgTop, ProtocolCardBgMid, ProtocolCardBgBot)
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        HyperCyan.copy(alpha = 0.72f),
                        ProtocolBorderBlue.copy(alpha = 0.75f),
                        ProtocolBorderBlue.copy(alpha = 0.42f)
                    )
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .drawBehind {
                val stroke = 1.8.dp.toPx()
                val len = 12.dp.toPx()
                val pad = 5.dp.toPx()
                val c = HyperCyan.copy(alpha = 0.55f)
                drawLine(c, Offset(pad, pad), Offset(pad + len, pad), stroke, StrokeCap.Round)
                drawLine(c, Offset(pad, pad), Offset(pad, pad + len), stroke, StrokeCap.Round)
                drawLine(c, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), stroke, StrokeCap.Round)
                drawLine(c, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), stroke, StrokeCap.Round)
                drawLine(c, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), stroke, StrokeCap.Round)
                drawLine(c, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), stroke, StrokeCap.Round)
                drawLine(c, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), stroke, StrokeCap.Round)
                drawLine(c, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), stroke, StrokeCap.Round)
            }
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("system_protocols_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(ProtocolBadgeBlue.copy(alpha = 0.22f))
                            .border(1.1.dp, HyperCyan.copy(alpha = 0.72f), RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tag,
                            contentDescription = "System Protocols",
                            tint = HyperCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "SYSTEM",
                            style = TextStyle(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.5.sp,
                                letterSpacing = 1.6.sp,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "PROTOCOLS",
                            style = TextStyle(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.5.sp,
                                letterSpacing = 1.6.sp,
                                color = HyperCyan
                            )
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0A244D),
                    border = BorderStroke(1.dp, ProtocolBorderBlue.copy(alpha = 0.85f))
                ) {
                    Text(
                        text = "OFFICIAL 5.0",
                        style = TextStyle(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 1.0.sp,
                            color = Color(0xFFE6F4FF)
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                HyperCyan.copy(alpha = 0.65f),
                                ProtocolBorderBlue.copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Row 01
            ProtocolNumberRow(number = "01") {
                Text(
                    text = "We never ask for game deposits or promote third-party gambling websites.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        lineHeight = 16.5.sp
                    ),
                    color = Color(0xFFD6EAFF)
                )
            }

            // Row 02
            ProtocolNumberRow(number = "02") {
                val styledText = buildAnnotatedString {
                    append("Versions 4.0 or older are deprecated. Anyone selling them as current is a ")
                    withStyle(
                        SpanStyle(
                            color = NeonRed,
                            fontWeight = FontWeight.Black
                        )
                    ) {
                        append("SCAM")
                    }
                    append(".")
                }
                Text(
                    text = styledText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        lineHeight = 16.5.sp
                    ),
                    color = Color(0xFFD6EAFF)
                )
            }

            // Row 03 with verified clickable official admin handle
            ProtocolNumberRow(number = "03") {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = buildAnnotatedString {
                            append("For genuine access, purchase ")
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Black)) {
                                append("ONLY")
                            }
                            append(" from our official admin:")
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            lineHeight = 16.5.sp
                        ),
                        color = Color(0xFFD6EAFF)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { openOfficialTelegram(context, telegramUrl) }
                            .padding(vertical = 2.dp, horizontal = 2.dp)
                            .testTag("protocol_official_admin_button")
                    ) {
                        Text(
                            text = "@lAnimeshTrader",
                            style = TextStyle(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = VerifiedBlue
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Official Admin",
                            tint = VerifiedBlue,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProtocolNumberRow(
    number: String,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ProtocolRowBg.copy(alpha = 0.94f))
            .border(
                width = 1.dp,
                color = ProtocolBorderBlue.copy(alpha = 0.36f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2896FF), Color(0xFF0A4CA8))
                    )
                )
                .border(1.dp, HyperCyan.copy(alpha = 0.7f), RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = Color.White
                )
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

/**
 * Exact "SELECT YOUR GAME" panel matching the right side of the uploaded screenshot:
 * Rounded dark navy box with thin cyan border + bold title + pulsing double cyan down chevrons.
 */
@Composable
fun SelectYourGameBanner(
    title: String = "SELECT YOUR GAME",
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "select_game_chevron")
    val bounceY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chevron_bounce"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chevron_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF071733), Color(0xFF030B1D))
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        ProtocolBorderBlue.copy(alpha = 0.4f),
                        HyperCyan.copy(alpha = 0.85f),
                        ProtocolBorderBlue.copy(alpha = 0.4f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            style = TextStyle(
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                letterSpacing = 2.0.sp,
                color = Color.White
            ),
            maxLines = 1
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .offset(y = bounceY.dp)
                .alpha(glowAlpha)
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = HyperCyan,
                modifier = Modifier
                    .size(20.dp)
                    .offset(y = 4.dp)
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = ProtocolBorderBlue,
                modifier = Modifier
                    .size(22.dp)
                    .offset(y = (-8).dp)
            )
        }
    }
}

/**
 * 2-column game card matching the uploaded reference:
 * Maan.win (amber/gold glow) & JAI CLUB (violet/purple glow) + green SERVER CONNECTED +
 * diagonal-striped START PREDICTION CTA button.
 */
@Composable
fun VideoGamePlatformCard(
    game: GameModule,
    loggedCount: Int,
    latestEntry: GameHistoryEntry?,
    instantTapResult: InstantTapPrediction?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "server_dot_${game.id}")
    val dotAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 560, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    val cardAccent = when (game) {
        GameModule.MANWIN -> NeonGold
        GameModule.JAI_CLUB -> NeonPurple
        else -> game.accentColor
    }

    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        cardAccent.copy(alpha = 0.16f),
                        Color(0xFF070C1F),
                        Color(0xFF050814)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        cardAccent.copy(alpha = 0.92f),
                        cardAccent.copy(alpha = 0.42f),
                        Color(0xFF7B2FF7).copy(alpha = 0.65f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("game_card_${game.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(cardAccent.copy(alpha = 0.28f), Color.Transparent)
                            )
                        )
                )
                UniqueGameEmblem(
                    game = game,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = game.displayName,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    letterSpacing = 0.4.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(NeonGreen)
                )
                Text(
                    text = "SERVER CONNECTED",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        letterSpacing = 0.5.sp,
                        color = NeonGreen
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            DiagonalStripedCyberButton(
                text = "START PREDICTION",
                height = 38.dp,
                cornerRadius = 9.dp,
                fontSize = 10.sp,
                letterSpacing = 0.7.sp,
                onClick = onClick,
                modifier = Modifier.testTag("start_prediction_${game.id}")
            )
        }
    }
}
