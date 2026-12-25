package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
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
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val ProtocolCardBgTop = Color(0xFF061633)
private val ProtocolCardBgMid = Color(0xFF040D22)
private val ProtocolCardBgBot = Color(0xFF071A3C)
private val ProtocolBorderBlue = Color(0xFF2E8CFF)
private val ProtocolRowBg = Color(0xFF06132B)
private val ProtocolBadgeBlue = Color(0xFF1F6FEB)
private val ScamHighlightAmber = Color(0xFFFF8C42)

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
        source.takeLast(6).uppercase().ifBlank { "DEV001" }
    }
}

/**
 * Top greeting strip matching 00:00 of the reference video:
 * Left: "HEY, <NAME>" + "Gold PLAN"
 * Right: Blinking "API ONLINE" pill + "TO EXIT" chip + "DEVICE ID : XXXXXX"
 */
@Composable
fun VideoDashboardHeaderCard(
    telemetry: DeviceTelemetry,
    boundPlayerName: String?,
    isAdmin: Boolean,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deviceId = rememberShortDeviceId(telemetry)
    val greetingName = boundPlayerName?.trim()?.takeIf { it.isNotEmpty() }?.uppercase()
        ?: if (isAdmin) "ADMIN" else "OPERATOR"
    val planLabel = if (isAdmin) "ADMIN PLAN" else "Gold PLAN"
    val planColor = if (isAdmin) HyperCyan else NeonGold

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF050E22).copy(alpha = 0.94f),
                        Color(0xFF040917).copy(alpha = 0.90f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        ProtocolBorderBlue.copy(alpha = 0.6f),
                        NeonBlue.copy(alpha = 0.25f),
                        ProtocolBorderBlue.copy(alpha = 0.5f)
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("video_dashboard_header_card"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HEY, $greetingName",
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp,
                    letterSpacing = 0.8.sp,
                    color = Color.White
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
                    color = Color(0xFF142038),
                    border = BorderStroke(1.dp, Color(0xFF425982)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 32.dp)
                        .testTag("header_to_exit_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "EXIT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                letterSpacing = 0.6.sp
                            ),
                            color = TextSecondary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Exit session",
                            tint = TextSecondary,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }

        // Bottom metadata bar: "Gold PLAN" on left, "DEVICE ID : XXXXXX" on right
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            planColor.copy(alpha = 0.55f),
                            ProtocolBorderBlue.copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    )
                )
        )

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
            Text(
                text = "DEVICE ID : $deviceId",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    letterSpacing = 0.9.sp,
                    color = TextSecondary
                )
            )
        }
    }
}

/**
 * Exact "SYSTEM PROTOCOLS" card from 00:00 of the uploaded video:
 * Deep sapphire card with bright electric-blue frame, header icon + "OFFICIAL 5.0" pill,
 * and numbered protocol rows (01, 02, 03) with a tappable official admin support link.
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
                width = 1.6.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        HyperCyan.copy(alpha = 0.85f),
                        ProtocolBorderBlue.copy(alpha = 0.9f),
                        ProtocolBorderBlue.copy(alpha = 0.55f)
                    )
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .drawBehind {
                // Subtle corner sci-fi brackets
                val stroke = 2.dp.toPx()
                val len = 14.dp.toPx()
                val pad = 5.dp.toPx()
                val c = HyperCyan.copy(alpha = 0.7f)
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
            // Card Header: Hex Shield Icon + SYSTEM PROTOCOLS + OFFICIAL 5.0 Pill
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
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ProtocolBadgeBlue.copy(alpha = 0.25f))
                            .border(1.2.dp, HyperCyan.copy(alpha = 0.8f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "System Protocols",
                            tint = HyperCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "SYSTEM",
                            style = TextStyle(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                letterSpacing = 1.4.sp,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "PROTOCOLS",
                            style = TextStyle(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                letterSpacing = 1.4.sp,
                                color = HyperCyan
                            )
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0A2757),
                    border = BorderStroke(1.2.dp, ProtocolBorderBlue)
                ) {
                    Text(
                        text = "OFFICIAL 5.0",
                        style = TextStyle(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 1.0.sp,
                            color = Color.White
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
                                HyperCyan.copy(alpha = 0.7f),
                                ProtocolBorderBlue.copy(alpha = 0.35f),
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
                            color = ScamHighlightAmber,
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

            // Row 03 with direct tappable Official Admin Support button (keeps raw handle hidden)
            ProtocolNumberRow(number = "03") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val styledText = buildAnnotatedString {
                        append("For genuine access, purchase ")
                        withStyle(
                            SpanStyle(
                                color = Color.White,
                                fontWeight = FontWeight.Black
                            )
                        ) {
                            append("ONLY")
                        }
                        append(" from our official admins:")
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
                    Surface(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl)))
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = ProtocolBadgeBlue.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, HyperCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("protocol_official_admin_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Contact Official Admin",
                                tint = HyperCyan,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Official Admin Support",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = HyperCyan,
                                    letterSpacing = 0.5.sp
                                )
                            )
                        }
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
            .background(ProtocolRowBg.copy(alpha = 0.92f))
            .border(
                width = 1.dp,
                color = ProtocolBorderBlue.copy(alpha = 0.38f),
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
                        listOf(Color(0xFF1F75FE), Color(0xFF0A3D91))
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
 * Chamfered glowing "SELECT YOUR GAME" section banner from 00:01 of the uploaded video.
 */
@Composable
fun SelectYourGameBanner(
    title: String = "SELECT YOUR GAME",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left neon wing line
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, ProtocolBorderBlue.copy(alpha = 0.9f), HyperCyan)
                    )
                )
        )

        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .drawBehind {
                    val cut = 12.dp.toPx()
                    val path = Path().apply {
                        moveTo(cut, 0f)
                        lineTo(size.width - cut, 0f)
                        lineTo(size.width, size.height / 2f)
                        lineTo(size.width - cut, size.height)
                        lineTo(cut, size.height)
                        lineTo(0f, size.height / 2f)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF0B2552), Color(0xFF06132B))
                        )
                    )
                    drawPath(
                        path = path,
                        brush = Brush.horizontalGradient(
                            listOf(HyperCyan, ProtocolBorderBlue, HyperCyan)
                        ),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }
                .padding(horizontal = 24.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    letterSpacing = 1.8.sp,
                    color = Color.White
                ),
                maxLines = 1
            )
        }

        // Right neon wing line
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(HyperCyan, ProtocolBorderBlue.copy(alpha = 0.9f), Color.Transparent)
                    )
                )
        )
    }
}

/**
 * 2-column game card faithfully matching 00:01 of the uploaded video:
 * Glowing accent border + centered glossy emblem + bold game name +
 * green blinking "SERVER CONNECTED" status + diagonal-striped "START PREDICTION" CTA.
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
            // Centered glossy logo area with subtle radial accent aura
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

            // Game title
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

            // Green "SERVER CONNECTED" row (with blinking LED dot)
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

            // Signature diagonal-striped purple/magenta "START PREDICTION" CTA button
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
