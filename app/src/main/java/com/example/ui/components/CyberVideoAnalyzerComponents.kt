package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.example.R
import com.example.data.GameHistoryEntry
import com.example.data.GameModule
import com.example.data.TimerInterval
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import kotlinx.coroutines.delay
import kotlin.math.abs

private val StripePurpleDark = Color(0xFF7B2FF7)
private val StripeMagenta = Color(0xFFC44DFF)
private val StripePinkLight = Color(0xFFE9A8FF)
private val GoldBright = Color(0xFFFFE066)
private val GoldDeep = Color(0xFFD98200)

/**
 * Signature purple/magenta diagonal-striped glowing pill button seen throughout
 * the reference video ("WINGO 30S", "GET PREDICTION", "ANALYZING...").
 */
@Composable
fun DiagonalStripedCyberButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    locked: Boolean = false,
    height: Dp = 52.dp,
    cornerRadius: Dp = 12.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp,
    letterSpacing: androidx.compose.ui.unit.TextUnit = 1.6.sp
) {
    val infinite = rememberInfiniteTransition(label = "striped_btn_anim")
    val stripeShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (loading) 650 else 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stripe_shift"
    )

    val baseStart = when {
        locked -> Color(0xFF7A4B00)
        !enabled && !loading -> Color(0xFF3E2963)
        else -> StripePurpleDark
    }
    val baseEnd = when {
        locked -> Color(0xFFB36B00)
        !enabled && !loading -> Color(0xFF533682)
        else -> StripeMagenta
    }
    val borderColor = when {
        locked -> StatusWarningAmber
        loading -> HyperCyan
        else -> Color(0xFFE0B3FF)
    }

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(baseStart, baseEnd, baseStart)))
            .drawBehind {
                val stripeW = 22.dp.toPx()
                val period = stripeW * 2f
                val offsetPx = stripeShift * period
                val stripeColor = Color.White.copy(alpha = if (loading) 0.30f else 0.18f)
                var x = -size.height - period + offsetPx
                while (x < size.width + size.height + period) {
                    val p = Path().apply {
                        moveTo(x, size.height)
                        lineTo(x + stripeW * 0.72f, size.height)
                        lineTo(x + size.height * 0.65f + stripeW * 0.72f, 0f)
                        lineTo(x + size.height * 0.65f, 0f)
                        close()
                    }
                    drawPath(path = p, color = stripeColor)
                    x += period
                }
            }
            .border(1.3.dp, borderColor.copy(alpha = if (enabled || loading) 0.9f else 0.45f), shape)
            .clickable(enabled = enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (locked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = letterSpacing,
                    fontSize = fontSize
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Exact "SELECT GAME MODE" dialog shown at 00:00 of the reference video:
 * Game logo + title + green SERVER CONNECTED badge + stacked diagonal-striped
 * WINGO 30S / WINGO 1M / WINGO 2M buttons + CANCEL.
 */
@Composable
fun SelectGameModeDialog(
    game: GameModule,
    onSelectInterval: (TimerInterval) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            securePolicy = SecureFlagPolicy.SecureOff
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0A0F24), Color(0xFF050712), Color(0xFF090B1C))
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = StripeMagenta.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(horizontal = 22.dp, vertical = 22.dp)
                    .testTag("select_game_mode_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UniqueGameEmblem(
                    game = game,
                    modifier = Modifier.size(64.dp)
                )

                Text(
                    text = game.displayName.uppercase(),
                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.4.sp,
                        color = HyperCyan
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "SELECT GAME MODE",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                // Green SERVER CONNECTED badge
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NeonGreen.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, NeonGreen.copy(alpha = 0.85f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Server Connected",
                            tint = NeonGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "SERVER CONNECTED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.0.sp
                            ),
                            color = NeonGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Stacked diagonal-striped WINGO mode buttons
                listOf(
                    TimerInterval.SEC_30 to "WINGO 30S",
                    TimerInterval.MIN_1 to "WINGO 1M",
                    TimerInterval.MIN_2 to "WINGO 2M"
                ).forEach { (interval, title) ->
                    DiagonalStripedCyberButton(
                        text = title,
                        height = 50.dp,
                        onClick = { onSelectInterval(interval) },
                        modifier = Modifier.testTag("select_mode_${interval.seconds}s")
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Color(0xFF47577A)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                        .testTag("select_mode_cancel_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "CANCEL",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            ),
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Standby dormant skull emblem matching 00:01–00:02 of the reference video:
 * Glowing hooded skull silhouette + "TAP BELOW TO GET NEXT PREDICTION".
 */
@Composable
fun StandbySkullPromptStage(
    promptText: String = "TAP BELOW TO GET NEXT\nPREDICTION",
    accentColor: Color = HyperCyan,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "standby_skull_glow")
    val pulseScale by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skull_pulse_scale"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skull_glow_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(116.dp)
                .scale(pulseScale),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                accentColor.copy(alpha = 0.34f * glowAlpha),
                                NeonBlue.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Image(
                painter = painterResource(id = R.drawable.img_predictor_logo_v5),
                contentDescription = "Predictor Skull Standby",
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, -0.45f),
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .border(2.dp, accentColor.copy(alpha = glowAlpha), CircleShape)
            )
        }

        Text(
            text = promptText,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.2.sp,
                lineHeight = 19.sp
            ),
            color = Color(0xFFD5E2FF),
            textAlign = TextAlign.Center
        )
    }
}

private data class SimulatedScanRow(
    val periodSuffix: String,
    val digit: Int,
    val isBig: Boolean,
    val isViolet: Boolean,
    val isGreen: Boolean
)

/**
 * Exact video-matched Live Server History Analyzer (00:02–00:04):
 * - Sweeping neon progress bar across the top
 * - 6 flickering/scrolling server history rows (PERIOD | DIGIT | B/S | COLOR DOT)
 * - Horizontal cyan/purple laser scan highlight moving row-by-row
 * - Bottom cycling status ("ANALYZING LIVE HISTORY...")
 */
@Composable
fun VideoHistoryAnalyzerStage(
    periodId: String,
    accentColor: Color = HyperCyan,
    totalDurationMs: Long = 2250L,
    onAnalysisFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusMessages = remember {
        listOf(
            "CONNECTING SERVER HISTORY...",
            "ANALYZING LIVE HISTORY...",
            "SCANNING PATTERN MATRIX...",
            "CALCULATING BIG / SMALL & NUMBER...",
            "LOCKING ROUND SIGNAL..."
        )
    }

    var progressTarget by remember(periodId) { mutableFloatStateOf(0.08f) }
    var tick by remember(periodId) { mutableIntStateOf(0) }
    var statusIndex by remember(periodId) { mutableIntStateOf(0) }

    val smoothProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "video_analyzer_progress"
    )

    // Fast scrolling server rows ticker
    LaunchedEffect(periodId) {
        while (true) {
            tick += 1
            delay(110L)
        }
    }

    // Progress & completion driver
    LaunchedEffect(periodId) {
        val steps = statusMessages.size
        val stepDelay = (totalDurationMs / steps).coerceAtLeast(320L)
        for (i in 0 until steps) {
            statusIndex = i
            progressTarget = ((i + 1).toFloat() / steps.toFloat()).coerceIn(0.15f, 1f)
            delay(stepDelay)
        }
        onAnalysisFinished()
    }

    val infinite = rememberInfiniteTransition(label = "video_scan_effects")
    val shimmerX by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bar_shimmer"
    )
    val basePeriodNum = remember(periodId) { abs(periodId.takeLast(5).toIntOrNull() ?: 30208) }
    val scanRowIndex = tick % 6

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("video_history_analyzer_stage"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Horizontal neon scanning progress bar with bright shimmer
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
        ) {
            val cr = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(color = Color(0xFF101B36), size = size, cornerRadius = cr)
            val fillW = size.width * smoothProgress.coerceIn(0.08f, 1f)
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(NeonGreen, accentColor, StripeMagenta)),
                size = Size(fillW, size.height),
                cornerRadius = cr
            )
            val beamW = (fillW * 0.30f).coerceAtLeast(20.dp.toPx())
            val beamLeft = (fillW + beamW) * shimmerX - beamW
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.85f), Color.Transparent),
                    startX = beamLeft,
                    endX = beamLeft + beamW
                ),
                topLeft = Offset(beamLeft.coerceAtLeast(0f), 0f),
                size = Size(
                    width = ((beamLeft + beamW).coerceAtMost(fillW) - beamLeft.coerceAtLeast(0f)).coerceAtLeast(0f),
                    height = size.height
                )
            )
        }

        // 6-Row Live Scrolling Server History Matrix
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF040814).copy(alpha = 0.92f))
                .border(1.dp, Color(0xFF1E325C), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            for (r in 0 until 6) {
                val seed = abs((basePeriodNum - r + tick * 7) * 31 + r * 17)
                val digit = seed % 10
                val isBig = digit >= 5
                val isViolet = digit == 0 || digit == 5
                val isGreen = digit % 2 == 1
                val rowPeriod = (basePeriodNum - (r + 1) + (tick / 3)).coerceAtLeast(10000)
                val isHighlighted = r == scanRowIndex

                val rowBg = if (isHighlighted) {
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.24f),
                            NeonGreen.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    )
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(rowBg)
                        .border(
                            width = if (isHighlighted) 0.9.dp else 0.dp,
                            color = if (isHighlighted) accentColor.copy(alpha = 0.72f) else Color.Transparent,
                            shape = RoundedCornerShape(5.dp)
                        )
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Period ID
                    Text(
                        text = "...$rowPeriod",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isHighlighted) FontWeight.Black else FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = if (isHighlighted) Color.White else Color(0xFF7D93BD),
                        modifier = Modifier.weight(1.2f)
                    )

                    // Number digit
                    Text(
                        text = digit.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        ),
                        color = if (isGreen) NeonGreen else NeonRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(0.6f)
                    )

                    // B / S indicator
                    Text(
                        text = if (isBig) "B" else "S",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        color = if (isBig) NeonGold else Color(0xFF79A7FF),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(0.6f)
                    )

                    // Glowing color dot(s)
                    Row(
                        modifier = Modifier.weight(0.8f),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (isGreen) NeonGreen else NeonRed)
                        )
                        if (isViolet) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(NeonPurple)
                            )
                        }
                    }
                }
            }
        }

        // Bottom live status caption matching video ("ANALYZING LIVE HISTORY...")
        Text(
            text = statusMessages[statusIndex.coerceIn(0, statusMessages.lastIndex)],
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.4.sp,
                fontSize = 12.5.sp
            ),
            color = Color(0xFFDFEBFF),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * Epic hooded skull + winged BIG / SMALL emblem matching frame 00:05 of the video!
 * Displays ONLY "BIG" or "SMALL" — zero digit numbers.
 */
@Composable
fun SkullBigSmallRevealEmblem(
    outcome: String,
    modifier: Modifier = Modifier
) {
    val isBig = outcome.equals("BIG", ignoreCase = true)
    val label = if (isBig) "BIG" else "SMALL"
    val primaryGlow = if (isBig) GoldBright else Color(0xFFC47BFF)
    val secondaryGlow = if (isBig) HyperCyan else Color(0xFF47B8FF)
    val deepBorder = if (isBig) GoldDeep else Color(0xFF5D1BD4)

    val infinite = rememberInfiniteTransition(label = "skull_reveal_glow")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "reveal_glow_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(166.dp)
            .testTag("skull_big_small_emblem_$label"),
        contentAlignment = Alignment.Center
    ) {
        // Winged electric shield glow canvas behind skull & banner
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.56f

            // Ambient halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryGlow.copy(alpha = 0.36f * glowPulse),
                        primaryGlow.copy(alpha = 0.14f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy - 12.dp.toPx()),
                    radius = size.minDimension * 0.62f
                ),
                radius = size.minDimension * 0.62f,
                center = Offset(cx, cy - 12.dp.toPx())
            )

            // Stylized left & right cyber wings
            val wingSpread = 114.dp.toPx()
            val leftWing = Path().apply {
                moveTo(cx - 28.dp.toPx(), cy + 2.dp.toPx())
                lineTo(cx - wingSpread, cy - 18.dp.toPx())
                lineTo(cx - wingSpread + 18.dp.toPx(), cy + 12.dp.toPx())
                lineTo(cx - wingSpread + 8.dp.toPx(), cy + 26.dp.toPx())
                lineTo(cx - 28.dp.toPx(), cy + 32.dp.toPx())
                close()
            }
            val rightWing = Path().apply {
                moveTo(cx + 28.dp.toPx(), cy + 2.dp.toPx())
                lineTo(cx + wingSpread, cy - 18.dp.toPx())
                lineTo(cx + wingSpread - 18.dp.toPx(), cy + 12.dp.toPx())
                lineTo(cx + wingSpread - 8.dp.toPx(), cy + 26.dp.toPx())
                lineTo(cx + 28.dp.toPx(), cy + 32.dp.toPx())
                close()
            }
            val wingBrush = Brush.horizontalGradient(
                listOf(secondaryGlow, primaryGlow, secondaryGlow)
            )
            drawPath(leftWing, color = Color(0xFF0A142E))
            drawPath(rightWing, color = Color(0xFF0A142E))
            drawPath(leftWing, brush = wingBrush, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))
            drawPath(rightWing, brush = wingBrush, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Hooded skull perched above the BIG / SMALL winged plaque
            Image(
                painter = painterResource(id = R.drawable.img_predictor_logo_v5),
                contentDescription = "Predictor Skull Reveal",
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, -0.45f),
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .border(2.2.dp, primaryGlow.copy(alpha = glowPulse), CircleShape)
            )

            // Chamfered bold glowing BIG / SMALL banner overlapping skull bottom
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF060B1A).copy(alpha = 0.96f),
                border = BorderStroke(2.2.dp, primaryGlow),
                modifier = Modifier
                    .offset(y = (-14).dp)
                    .testTag("big_small_orb_label_text")
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(deepBorder.copy(alpha = 0.45f), Color.Transparent, deepBorder.copy(alpha = 0.45f))
                            )
                        )
                        .padding(horizontal = 28.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontSize = if (isBig) 36.sp else 29.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 2.8.sp,
                            brush = Brush.verticalGradient(
                                if (isBig) listOf(Color.White, GoldBright, Color(0xFFFF9F1C))
                                else listOf(Color.White, Color(0xFFD5A6FF), Color(0xFF8C3BFF))
                            )
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Compact "GAME RECORDS" table directly under the prediction button matching
 * the bottom section of the user's video (PERIOD | NUMBER | BIG/SMALL | COLOR).
 */
@Composable
fun CompactGameRecordsTable(
    periodState: PeriodClockState,
    historyEntries: List<GameHistoryEntry> = emptyList(),
    maxRows: Int = 4,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF060A18).copy(alpha = 0.92f))
            .border(1.dp, Color(0xFF1F3054), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("compact_game_records_table"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "GAME RECORDS",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.4.sp,
                fontSize = 11.5.sp
            ),
            color = Color(0xFFE6EEFF),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0D152E), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PERIOD",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                color = TextMuted,
                modifier = Modifier.weight(1.3f)
            )
            Text(
                text = "NUMBER",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(0.75f)
            )
            Text(
                text = "BIG/SMALL",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1.0f)
            )
            Text(
                text = "COLOR",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                color = TextMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.7f)
            )
        }

        // Build rows from saved history first, or deterministic previous rounds matching DemoPeriodClock
        val displayRows = remember(periodState.previousPeriodIds, historyEntries) {
            val saved = historyEntries.take(maxRows).map { entry ->
                val d = entry.resultNumber.toInt().coerceIn(0, 9)
                Triple(entry.periodCode.takeLast(5), d, entry.outcome)
            }
            if (saved.isNotEmpty()) {
                saved
            } else {
                periodState.previousPeriodIds.take(maxRows).map { pid ->
                    val d = DemoPeriodClock.syncedDemoDigitForPeriod(pid)
                    Triple(pid.takeLast(5), d, if (d >= 5) "BIG" else "SMALL")
                }
            }
        }

        displayRows.forEach { (shortPeriod, digit, outcome) ->
            val isGreen = digit % 2 == 1
            val isViolet = digit == 0 || digit == 5
            val isBig = outcome.equals("BIG", ignoreCase = true)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "...$shortPeriod",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = TextSecondary,
                    modifier = Modifier.weight(1.3f)
                )
                Text(
                    text = digit.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    ),
                    color = if (isGreen) NeonGreen else NeonRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(0.75f)
                )
                Text(
                    text = if (isBig) "BIG" else "SMALL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp
                    ),
                    color = if (isBig) NeonGold else Color(0xFF79A7FF),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1.0f)
                )
                Row(
                    modifier = Modifier.weight(0.7f),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (isGreen) NeonGreen else NeonRed)
                    )
                    if (isViolet) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(NeonPurple)
                        )
                    }
                }
            }
        }
    }
}
