package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import com.example.R
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val RoyalActiveBlue = Color(0xFF4465F4)
private val RoyalActiveLight = Color(0xFF6682FF)
private val CyberCardTopGlow = Color(0xFF3E5CB8)
private val CyberCardFillTop = Color(0xFF0B1126)
private val CyberCardFillBottom = Color(0xFF060914)
private val CyberBallRed = Color(0xFFEB2335)
private val CyberBallRedDark = Color(0xFFB50E1E)
private val CyberBallGreen = Color(0xFF15C85C)
private val CyberBallGreenDark = Color(0xFF0B853B)
private val CyberBallViolet = Color(0xFF8C3BFF)

enum class PredictionDisplayMode {
    BIG_SMALL,
    NUMBER
}

/**
 * Dual mode pill switcher matching the reference screenshot:
 * Left: BIG / SMALL with its own distinct icon.
 * Right: NUMBER with its own miniature 3D ball icon.
 * Active tab fills with glowing royal electric blue.
 */
@Composable
fun CyberModeSwitchBar(
    selectedMode: PredictionDisplayMode,
    onSelectMode: (PredictionDisplayMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color(0xFF0A0F1F).copy(alpha = 0.92f),
        border = BorderStroke(1.2.dp, Color(0xFF233252)),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("cyber_mode_switch_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CyberModeTabItem(
                label = "BIG / SMALL",
                selected = selectedMode == PredictionDisplayMode.BIG_SMALL,
                isNumberMode = false,
                onClick = { onSelectMode(PredictionDisplayMode.BIG_SMALL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_tab_big_small")
            )
            CyberModeTabItem(
                label = "NUMBER",
                selected = selectedMode == PredictionDisplayMode.NUMBER,
                isNumberMode = true,
                onClick = { onSelectMode(PredictionDisplayMode.NUMBER) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_tab_number")
            )
        }
    }
}

@Composable
private fun CyberModeTabItem(
    label: String,
    selected: Boolean,
    isNumberMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color(0xFF8B98B5),
        animationSpec = tween(220),
        label = "mode_tab_text_color"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(RoyalActiveBlue, RoyalActiveLight, RoyalActiveBlue))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) Color(0xFF8EA5FF).copy(alpha = 0.7f) else Color.Transparent,
                shape = RoundedCornerShape(999.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (isNumberMode) {
                // Separate miniature 3D ball icon for NUMBER mode
                LotteryBallMiniIcon(
                    color = if (selected) Color.White else CyberBallRed,
                    innerColor = if (selected) RoyalActiveBlue else Color.White
                )
            } else {
                // Separate icon for BIG / SMALL mode
                Icon(
                    imageVector = Icons.Default.CompareArrows,
                    contentDescription = "Big Small Mode",
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp,
                    fontSize = 13.sp
                ),
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LotteryBallMiniIcon(
    color: Color,
    innerColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f
        drawCircle(color = color, radius = r, center = c)
        drawCircle(color = innerColor, radius = r * 0.56f, center = c)
        drawCircle(color = color, radius = r * 0.24f, center = c)
    }
}

/**
 * Hero "PERIOD NUMBER" banner matching the user's attached screenshot:
 * - Curved blue radar/speedometer tick arc behind title
 * - Hooded blue-cyan skull with red eyes on the left
 * - Slanted bold white "PERIOD" over cyan "NUMBER"
 * - Floating dark pill countdown timer ("00:22") on top-right
 * - Glowing chamfered hexagon plaque directly underneath with full Period ID
 */
@Composable
fun CyberPeriodNumberBanner(
    periodId: String,
    formattedCountdown: String,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "period_banner_glow")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "banner_glow_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cyber_period_number_banner"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper section: Arc + Skull + PERIOD / NUMBER + Countdown Pill
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            contentAlignment = Alignment.Center
        ) {
            // Curved glowing blue speedometer arc & tick marks behind text
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(84.dp)
                    .align(Alignment.TopCenter)
            ) {
                val arcRectTopLeft = Offset(size.width * 0.12f, size.height * 0.14f)
                val arcSize = Size(size.width * 0.76f, size.height * 1.45f)
                drawArc(
                    color = NeonBlue.copy(alpha = 0.25f * glowAlpha),
                    startAngle = 205f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = arcRectTopLeft,
                    size = arcSize,
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, RoyalActiveLight, HyperCyan, Color.Transparent)
                    ),
                    startAngle = 205f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = arcRectTopLeft,
                    size = arcSize,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
                // Small speedometer ticks along the arc
                val centerX = size.width / 2f
                val centerY = arcRectTopLeft.y + arcSize.height / 2f
                val rx = arcSize.width / 2f
                val ry = arcSize.height / 2f
                for (i in 0..14) {
                    val deg = 210.0 + i * (120.0 / 14.0)
                    val rad = deg * PI / 180.0
                    val innerScale = if (i % 2 == 0) 0.88f else 0.92f
                    drawLine(
                        color = HyperCyan.copy(alpha = 0.42f * glowAlpha),
                        start = Offset(
                            centerX + (rx * innerScale * cos(rad)).toFloat(),
                            centerY + (ry * innerScale * sin(rad)).toFloat()
                        ),
                        end = Offset(
                            centerX + (rx * 0.98f * cos(rad)).toFloat(),
                            centerY + (ry * 0.98f * sin(rad)).toFloat()
                        ),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Hooded Skull Emblem (cropped cleanly to focus on the glowing cyan skull head)
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .border(2.dp, HyperCyan.copy(alpha = 0.82f * glowAlpha), CircleShape)
                        .background(ObsidianBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_predictor_logo_v5),
                        contentDescription = "Predictor Skull Emblem",
                        contentScale = ContentScale.Crop,
                        alignment = BiasAlignment(0f, -0.45f),
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Slanted PERIOD / NUMBER Typography
                Column(
                    verticalArrangement = Arrangement.spacedBy((-6).dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "PERIOD",
                        style = TextStyle(
                            fontSize = 31.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 1.2.sp,
                            color = Color.White
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "NUMBER",
                        style = TextStyle(
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 1.6.sp,
                            color = Color(0xFF1EC8FF)
                        ),
                        maxLines = 1
                    )
                }
            }

            // Floating countdown pill badge anchored top-right
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF0A1426).copy(alpha = 0.96f),
                border = BorderStroke(1.3.dp, Color(0xFF39C8FF).copy(alpha = 0.88f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .testTag("cyber_period_countdown_pill")
            ) {
                Text(
                    text = formattedCountdown,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.8.sp,
                        fontSize = 16.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Chamfered Hexagon Period Number Plaque directly underneath!
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(40.dp)
                .offset(y = (-6).dp)
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val cut = h * 0.48f
                    val hexPath = Path().apply {
                        moveTo(cut, 0f)
                        lineTo(w - cut, 0f)
                        lineTo(w, h / 2f)
                        lineTo(w - cut, h)
                        lineTo(cut, h)
                        lineTo(0f, h / 2f)
                        close()
                    }
                    // Soft cyan ambient outer glow
                    drawPath(
                        path = hexPath,
                        color = Color(0xFF00C2FF).copy(alpha = 0.24f * glowAlpha),
                        style = Stroke(width = 7.dp.toPx())
                    )
                    // Dark glass inner fill
                    drawPath(
                        path = hexPath,
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF0A1A33), Color(0xFF050B18))
                        )
                    )
                    // Crisp glowing neon cyan border
                    drawPath(
                        path = hexPath,
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF00A8FF), Color(0xFF66F0FF), Color(0xFF00A8FF))
                        ),
                        style = Stroke(width = 2.dp.toPx())
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = periodId,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.0.sp,
                    fontSize = 15.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier.testTag("cyber_period_id_plaque_text")
            )
        }
    }
}

/**
 * Chamfered dark-glass card matching the screenshot's "3.0 API / LIVE SERVER" panel,
 * adapted to "5.0 API / LIVE SERVER" with a pulsing neon-green pill badge.
 */
@Composable
fun CyberApiLiveServerCard(
    modifier: Modifier = Modifier,
    apiLabel: String = "5.0 API",
    serverStatusLabel: String = "LIVE SERVER",
    isLive: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val badgeColor = if (isLive) NeonGreen else NeonRed
    val infinite = rememberInfiniteTransition(label = "live_server_pulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_server_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val w = size.width
                val h = size.height
                val chamfer = 18.dp.toPx()
                val r = 14.dp.toPx()
                val cardPath = Path().apply {
                    moveTo(chamfer, 0f)
                    lineTo(w - r, 0f)
                    quadraticTo(w, 0f, w, r)
                    lineTo(w, h - r)
                    quadraticTo(w, h, w - r, h)
                    lineTo(r, h)
                    quadraticTo(0f, h, 0f, h - r)
                    lineTo(0f, chamfer)
                    close()
                }
                // Fill
                drawPath(
                    path = cardPath,
                    brush = Brush.verticalGradient(
                        listOf(CyberCardFillTop, CyberCardFillBottom)
                    )
                )
                // Soft side/border stroke
                drawPath(
                    path = cardPath,
                    brush = Brush.verticalGradient(
                        listOf(
                            CyberCardTopGlow.copy(alpha = 0.9f),
                            Color(0xFF1A2542).copy(alpha = 0.55f),
                            Color(0xFF10182E).copy(alpha = 0.35f)
                        )
                    ),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                // Top glowing accent rim beam
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFF5678FF).copy(alpha = 0.8f),
                            Color(0xFF8AA8FF),
                            Color(0xFF5678FF).copy(alpha = 0.8f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(chamfer, 1.dp.toPx()),
                    end = Offset(w - r, 1.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )
            }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("cyber_api_live_server_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header row: "5.0 API" left, glowing green "LIVE SERVER" pill right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = apiLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp,
                        fontSize = 15.sp
                    ),
                    color = Color(0xFFE6EEFF)
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.3.dp, badgeColor.copy(alpha = 0.85f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Live Server",
                            tint = badgeColor,
                            modifier = Modifier
                                .size(14.dp)
                                .alpha(pulseAlpha)
                        )
                        Text(
                            text = serverStatusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.5.sp
                            ),
                            color = badgeColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

/**
 * Glossy 3D Casino / Lottery Number Ball matching the attached screenshot:
 * - Soft ambient glow halo
 * - Red (even 2,4,6,8), Green (odd 1,3,7,9), Red+Violet (0), Green+Violet (5)
 * - 4 scalloped white semicircular rim dots (top, bottom, left, right)
 * - Specular top arc gloss + off-white center disc with bold colored digit
 */
@Composable
fun LotteryBall3D(
    digit: Int,
    size: Dp = 136.dp,
    modifier: Modifier = Modifier
) {
    val safeDigit = digit.coerceIn(0, 9)
    val isViolet = safeDigit == 0 || safeDigit == 5
    val mainColor = when (safeDigit) {
        0, 2, 4, 6, 8 -> CyberBallRed
        else -> CyberBallGreen
    }
    val darkColor = when (safeDigit) {
        0, 2, 4, 6, 8 -> CyberBallRedDark
        else -> CyberBallGreenDark
    }
    val haloColor = if (isViolet) CyberBallViolet else Color(0xFF4CAEFF)

    Box(
        modifier = modifier
            .size(size)
            .testTag("lottery_ball_3d_$safeDigit"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val ballR = (minOf(w, h) / 2f) * 0.82f

            // Ambient glowing sphere halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        haloColor.copy(alpha = 0.36f),
                        mainColor.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = ballR * 1.24f
                ),
                radius = ballR * 1.24f,
                center = center
            )

            // Main 3D glossy colored ball body
            val bodyPath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = center.x - ballR,
                        top = center.y - ballR,
                        right = center.x + ballR,
                        bottom = center.y + ballR
                    )
                )
            }
            if (isViolet) {
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(mainColor, CyberBallViolet, darkColor),
                        start = Offset(center.x - ballR, center.y - ballR),
                        end = Offset(center.x + ballR, center.y + ballR)
                    ),
                    radius = ballR,
                    center = center
                )
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.25f),
                            mainColor,
                            darkColor
                        ),
                        center = Offset(center.x - ballR * 0.28f, center.y - ballR * 0.32f),
                        radius = ballR * 1.35f
                    ),
                    radius = ballR,
                    center = center
                )
            }

            // 4 iconic white scalloped rim spots (top, bottom, left, right) clipped to ball
            drawContext.canvas.save()
            drawContext.canvas.clipPath(bodyPath)
            val spotR = ballR * 0.32f
            val spotOffset = ballR * 1.02f
            drawCircle(color = Color.White.copy(alpha = 0.90f), radius = spotR, center = Offset(center.x, center.y - spotOffset))
            drawCircle(color = Color.White.copy(alpha = 0.84f), radius = spotR, center = Offset(center.x, center.y + spotOffset))
            drawCircle(color = Color.White.copy(alpha = 0.88f), radius = spotR, center = Offset(center.x - spotOffset, center.y))
            drawCircle(color = Color.White.copy(alpha = 0.88f), radius = spotR, center = Offset(center.x + spotOffset, center.y))

            // Subtle glossy top crescent sheen
            drawArc(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)
                ),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - ballR * 0.78f, center.y - ballR * 0.86f),
                size = Size(ballR * 1.56f, ballR * 1.0f),
                style = Stroke(width = ballR * 0.14f, cap = StrokeCap.Round)
            )
            drawContext.canvas.restore()

            // Crisp off-white center disc
            val innerR = ballR * 0.56f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFF3F0F4), Color(0xFFDCD8E0)),
                    center = Offset(center.x - innerR * 0.22f, center.y - innerR * 0.24f),
                    radius = innerR * 1.35f
                ),
                radius = innerR,
                center = center
            )

            // Crisp dark-tinted rim ring around inner circle
            drawCircle(
                color = mainColor.copy(alpha = 0.22f),
                radius = innerR,
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        Text(
            text = safeDigit.toString(),
            style = TextStyle(
                fontSize = (size.value * 0.31f).sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isViolet) CyberBallViolet else mainColor
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("lottery_ball_digit_text")
        )
    }
}

/**
 * Matching glossy 3D BIG / SMALL emblem orb displaying ONLY "BIG" or "SMALL"
 * (never any digit number).
 */
@Composable
fun BigSmallOrb3D(
    outcome: String,
    size: Dp = 136.dp,
    modifier: Modifier = Modifier
) {
    val isBig = outcome.equals("BIG", ignoreCase = true)
    val label = if (isBig) "BIG" else "SMALL"
    val primary = if (isBig) CyberBallGreen else CyberBallViolet
    val dark = if (isBig) CyberBallGreenDark else Color(0xFF491B9B)

    Box(
        modifier = modifier
            .size(size)
            .testTag("big_small_orb_3d_$label"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val ballR = (this.size.minDimension / 2f) * 0.82f

            // Ambient halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.40f), Color.Transparent),
                    center = center,
                    radius = ballR * 1.24f
                ),
                radius = ballR * 1.24f,
                center = center
            )

            // Glossy sphere shell
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.25f), primary, dark),
                    center = Offset(center.x - ballR * 0.28f, center.y - ballR * 0.32f),
                    radius = ballR * 1.35f
                ),
                radius = ballR,
                center = center
            )

            // Top specular highlight
            drawArc(
                color = Color.White.copy(alpha = 0.45f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(center.x - ballR * 0.78f, center.y - ballR * 0.84f),
                size = Size(ballR * 1.56f, ballR * 0.96f),
                style = Stroke(width = ballR * 0.12f, cap = StrokeCap.Round)
            )

            // Center dark-glass disc
            val innerR = ballR * 0.64f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFFFFF), Color(0xFFEDF2FA), Color(0xFFD2DCEB)),
                    center = Offset(center.x - innerR * 0.2f, center.y - innerR * 0.2f),
                    radius = innerR * 1.35f
                ),
                radius = innerR,
                center = center
            )
            drawCircle(
                color = primary.copy(alpha = 0.4f),
                radius = innerR,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Text(
            text = label,
            style = TextStyle(
                fontSize = (if (isBig) size.value * 0.22f else size.value * 0.165f).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp,
                color = if (isBig) CyberBallGreenDark else Color(0xFF5D1BD4)
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.testTag("big_small_orb_label_text")
        )
    }
}

/**
 * Compact dark-glass standby orb inside the CyberApiLiveServerCard before predicting.
 */
@Composable
fun StandbyCyberOrb(
    label: String,
    accentColor: Color = HyperCyan,
    size: Dp = 118.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "standby_orb_pulse")
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "standby_ring_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(accentColor.copy(alpha = 0.20f), VoidDeep.copy(alpha = 0.94f))
                    )
                )
                .border(2.2.dp, accentColor.copy(alpha = ringAlpha), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "?",
                style = TextStyle(
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            ),
            color = TextMuted,
            textAlign = TextAlign.Center
        )
    }
}
