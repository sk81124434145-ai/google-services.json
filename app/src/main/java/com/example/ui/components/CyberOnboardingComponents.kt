package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.RajdhaniFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CyberBlueStart = Color(0xFF0C74FF)
private val CyberCyanEnd = Color(0xFF00B9DE)
private val CyberDisabledStart = Color(0xFF0C345E)
private val CyberDisabledEnd = Color(0xFF0B4657)

/**
 * Staggered slide+fade+scale entrance wrapper so onboarding elements arrive
 * sequentially with lively spring physics.
 */
@Composable
fun AnimatedCyberEntrance(
    delayMillis: Long,
    modifier: Modifier = Modifier,
    slideOffsetY: Int = 36,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMillis)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(durationMillis = 380, easing = FastOutSlowInEasing)) +
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { slideOffsetY }
            ) +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
            )
    ) {
        content()
    }
}

/**
 * Animated warped perspective cyber grid background matching BOTH uploaded screenrecordings:
 * - Scrolling horizontal grid lines
 * - Intermittent crackling cyan electric lightning bolts (Video 1: 00:04–00:07)
 * - Optional faint drifting live trend/chart line behind skull stickers (Video 2)
 * - Sweeping vertical neon scanline & twinkling rising particles
 */
@Composable
fun CyberWarpedGridBackground(
    modifier: Modifier = Modifier,
    showTrendGraph: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "warped_grid_anim")
    val gridScroll by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "grid_scroll"
    )
    val scanY by infinite.animateFloat(
        initialValue = -0.15f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_y"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.44f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val particleDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_drift"
    )
    val boltCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lightning_cycle"
    )
    val trendPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "trend_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF031026),
                        Color(0xFF020919),
                        Color(0xFF01050D)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.34f
            val lineColor = Color(0xFF1558B0).copy(alpha = 0.28f)
            val stroke = Stroke(width = 1.dp.toPx())

            // Breathing ambient radial glow behind top-center hero
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color(0xFF0A5FE0).copy(alpha = glowPulse),
                        Color(0xFF042254).copy(alpha = glowPulse * 0.42f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.96f
                ),
                center = Offset(cx, cy),
                radius = w * 0.96f
            )

            // Vertical curved perspective lines
            val cols = 10
            for (i in 0..cols) {
                val t = (i.toFloat() / cols) * 2f - 1f
                val path = Path().apply {
                    val steps = 20
                    for (s in 0..steps) {
                        val fy = s.toFloat() / steps
                        val distY = (fy - 0.34f)
                        val bow = 1f + (1f - (distY * distY) * 1.15f).coerceAtLeast(0f) * 0.16f
                        val x = cx + t * (w * 0.56f) * bow
                        val y = fy * h
                        if (s == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(path = path, color = lineColor, style = stroke)
            }

            // Scrolling horizontal curved perspective lines
            val rows = 18
            for (r in 0..rows) {
                val fy = ((r.toFloat() + gridScroll) / rows) % 1.0f
                val path = Path().apply {
                    val steps = 16
                    for (s in 0..steps) {
                        val fx = s.toFloat() / steps
                        val t = fx * 2f - 1f
                        val curve = (t * t) * 18.dp.toPx() * (0.45f - fy)
                        val x = fx * w
                        val y = fy * h - curve
                        if (s == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                val edgeFade = (fy * 4f).coerceIn(0f, 1f) * ((1f - fy) * 4f).coerceIn(0f, 1f)
                drawPath(
                    path = path,
                    color = Color(0xFF1E75E6).copy(alpha = 0.25f * edgeFade),
                    style = stroke
                )
            }

            // Faint animated live stock/chart trend line (Video 2 behind the skull!)
            if (showTrendGraph) {
                val baseY = h * 0.36f
                val amp = 22.dp.toPx()
                val trendPath = Path()
                val segments = 32
                for (i in 0..segments) {
                    val fx = i.toFloat() / segments
                    val x = fx * w
                    val angle = fx * 4.5 * PI + trendPhase * 2.0 * PI
                    val wave = sin(angle) * 0.6 + sin(angle * 2.3 + 1.1) * 0.4
                    val slope = (0.5f - fx) * 30.dp.toPx()
                    val y = baseY + slope + wave.toFloat() * amp
                    if (i == 0) trendPath.moveTo(x, y) else trendPath.lineTo(x, y)
                }
                drawPath(
                    path = trendPath,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFF2FA8FF).copy(alpha = 0.16f),
                            HyperCyan.copy(alpha = 0.26f),
                            Color(0xFF2FA8FF).copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Crackling electric cyan lightning bolts (Video 1: 00:04–00:07!)
            val boltAlphaA = when {
                boltCycle in 0.14f..0.28f -> sin(((boltCycle - 0.14f) / 0.14f) * PI).toFloat() * 0.72f
                boltCycle in 0.62f..0.72f -> sin(((boltCycle - 0.62f) / 0.10f) * PI).toFloat() * 0.56f
                else -> 0f
            }
            val boltAlphaB = when {
                boltCycle in 0.40f..0.54f -> sin(((boltCycle - 0.40f) / 0.14f) * PI).toFloat() * 0.68f
                boltCycle in 0.80f..0.90f -> sin(((boltCycle - 0.80f) / 0.10f) * PI).toFloat() * 0.48f
                else -> 0f
            }
            if (boltAlphaA > 0.02f) {
                val bolt1 = Path().apply {
                    moveTo(w * 0.34f, h * 0.24f)
                    lineTo(w * 0.26f, h * 0.28f)
                    lineTo(w * 0.30f, h * 0.31f)
                    lineTo(w * 0.16f, h * 0.35f)
                    lineTo(w * 0.21f, h * 0.39f)
                    lineTo(w * 0.12f, h * 0.45f)
                }
                drawPath(
                    path = bolt1,
                    color = HyperCyan.copy(alpha = boltAlphaA * 0.45f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = bolt1,
                    color = Color.White.copy(alpha = boltAlphaA * 0.85f),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            if (boltAlphaB > 0.02f) {
                val bolt2 = Path().apply {
                    moveTo(w * 0.62f, h * 0.22f)
                    lineTo(w * 0.72f, h * 0.26f)
                    lineTo(w * 0.67f, h * 0.30f)
                    lineTo(w * 0.81f, h * 0.33f)
                    lineTo(w * 0.76f, h * 0.39f)
                    lineTo(w * 0.88f, h * 0.44f)
                }
                drawPath(
                    path = bolt2,
                    color = HyperCyan.copy(alpha = boltAlphaB * 0.45f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = bolt2,
                    color = Color.White.copy(alpha = boltAlphaB * 0.82f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Sweeping neon cyber scanline beam
            val beamCenterY = scanY * h
            val beamHeight = 76.dp.toPx()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        HyperCyan.copy(alpha = 0.07f),
                        HyperCyan.copy(alpha = 0.13f),
                        HyperCyan.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    startY = beamCenterY - beamHeight / 2f,
                    endY = beamCenterY + beamHeight / 2f
                ),
                topLeft = Offset(0f, beamCenterY - beamHeight / 2f),
                size = androidx.compose.ui.geometry.Size(w, beamHeight)
            )

            // Gently rising & twinkling glowing dust particles
            val seeds = listOf(
                0.14f to 0.18f, 0.82f to 0.14f, 0.30f to 0.38f, 0.72f to 0.50f,
                0.20f to 0.68f, 0.86f to 0.62f, 0.48f to 0.22f, 0.10f to 0.52f,
                0.62f to 0.80f, 0.38f to 0.88f, 0.90f to 0.34f, 0.26f to 0.12f
            )
            seeds.forEachIndexed { idx, (px, pyBase) ->
                val yNorm = (pyBase - particleDrift * (0.4f + (idx % 3) * 0.18f) + 2f) % 1f
                val phase = ((particleDrift * 6f * PI) + idx * 0.85).toFloat()
                val twinkle = (0.2f + 0.8f * ((sin(phase) + 1f) / 2f)).coerceIn(0.15f, 1f)
                val r = (1.5f + (idx % 3) * 0.7f).dp.toPx()
                drawCircle(
                    color = HyperCyan.copy(alpha = twinkle * 0.6f),
                    radius = r,
                    center = Offset(w * px, h * yNorm)
                )
            }
        }

        content()
    }
}

/**
 * Full-width glossy blue-to-cyan diagonal-striped pill button with:
 * - Smooth sliding diagonal stripes
 * - Periodic glossy white light-sheen sweep
 * - Spring press-scale tactile feedback
 */
@Composable
fun DiagonalStripedBlueButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    height: Dp = 52.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !loading) 0.955f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "btn_press_scale"
    )

    val infinite = rememberInfiniteTransition(label = "striped_blue_btn")
    val stripeShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (loading) 650 else 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stripe_shift"
    )
    val sheenProgress by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_progress"
    )
    val borderGlow by infinite.animateFloat(
        initialValue = 0.58f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_glow"
    )

    val active = enabled || loading
    val startColor = if (active) CyberBlueStart else CyberDisabledStart
    val endColor = if (active) CyberCyanEnd else CyberDisabledEnd
    val borderColor = if (active) HyperCyan.copy(alpha = borderGlow) else Color(0xFF1E5278)
    val contentColor = if (active) Color.White else Color(0xFF5F89AA)

    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(startColor, endColor)))
            .drawBehind {
                val stripeW = 24.dp.toPx()
                val period = stripeW * 2f
                val offsetPx = if (active) stripeShift * period else 0f
                val stripeAlpha = if (active) 0.14f else 0.08f
                var x = -size.height - period + offsetPx
                while (x < size.width + size.height + period) {
                    val p = Path().apply {
                        moveTo(x, size.height)
                        lineTo(x + stripeW * 0.75f, size.height)
                        lineTo(x + size.height * 0.6f + stripeW * 0.75f, 0f)
                        lineTo(x + size.height * 0.6f, 0f)
                        close()
                    }
                    drawPath(path = p, color = Color.Black.copy(alpha = stripeAlpha))
                    x += period
                }

                if (active) {
                    val sheenX = sheenProgress * size.width
                    val sheenW = size.width * 0.24f
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.26f),
                                Color.Transparent
                            ),
                            startX = sheenX - sheenW,
                            endX = sheenX + sheenW
                        )
                    )
                }
            }
            .border(1.2.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !loading,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 0.6.sp
                ),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Dark translucent outlined pill button with breathing cyan border and tactile
 * spring press animation ("Join Telegram", "Get Key").
 */
@Composable
fun CyberOutlinedPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 50.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "outline_btn_scale"
    )
    val infinite = rememberInfiniteTransition(label = "outline_glow")
    val borderAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outline_border_alpha"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(50),
        color = Color(0xFF040D1F).copy(alpha = 0.80f),
        border = BorderStroke(1.1.dp, Color(0xFF2882D6).copy(alpha = borderAlpha)),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    letterSpacing = 0.5.sp
                ),
                color = Color(0xFFCDE5FF),
                maxLines = 1
            )
        }
    }
}

/**
 * Animated floating skull sticker for Step 2 ("CHOOSE YOUR NAME"):
 * zero-gravity bobbing, subtle tilt sway, expanding sonar glow waves, and breathing aura.
 */
@Composable
fun CyberOnboardingSkullImage(
    @DrawableRes drawableRes: Int,
    glowColor: Color,
    size: Dp,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "onboarding_skull_anim")
    val floatY by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val tiltDeg by infinite.animateFloat(
        initialValue = -3.2f,
        targetValue = 3.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt_deg"
    )
    val breatheScale by infinite.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe_scale"
    )
    val ring1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar_ring_1"
    )
    val ring2 by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sonar_ring_2"
    )
    val auraAlpha by infinite.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.58f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_alpha"
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        glowColor.copy(alpha = auraAlpha),
                        glowColor.copy(alpha = auraAlpha * 0.28f),
                        Color.Transparent
                    )
                )
            )
            val baseR = this.size.minDimension * 0.34f
            val maxR = this.size.minDimension * 0.50f
            listOf(ring1, ring2 % 1f).forEach { progress ->
                val r = baseR + (maxR - baseR) * progress
                val a = ((1f - progress) * 0.45f).coerceIn(0f, 0.45f)
                drawCircle(
                    color = glowColor.copy(alpha = a),
                    radius = r,
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
        }

        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.84f)
                .graphicsLayer {
                    translationY = floatY.dp.toPx()
                    rotationZ = tiltDeg
                    scaleX = breatheScale
                    scaleY = breatheScale
                }
                .clip(CircleShape)
                .border(1.3.dp, glowColor.copy(alpha = auraAlpha), CircleShape)
        )
    }
}

/**
 * Playful animated disco-ball skull matching Video 2 (`Screenrecording_20261230_083151`):
 * - Smooth 3D head-turn oscillation (rotationY left ↔ right with perspective camera)
 * - Popping shiny golden 5-point star eyes that burst forward right as the skull faces center!
 * - Twinkling white 4-point sparkle glint on the upper left cheek
 * - Expanding cyan aura ring + floating zero-gravity motion
 */
@Composable
fun AnimatedDiscoStarSkull(
    @DrawableRes drawableRes: Int,
    size: Dp,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "disco_star_skull_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disco_phase"
    )
    val floatY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "disco_float_y"
    )
    val auraAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.56f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "disco_aura_alpha"
    )

    // Smooth left-right 3D head turn (-24° .. +24°)
    val rotY = (sin(phase * 2.0 * PI) * 24.0).toFloat()
    val tiltZ = (sin(phase * 2.0 * PI + 0.6) * 4.5).toFloat()

    // Golden star eyes pop out twice per cycle right as the skull faces the viewer (Video 2: 00:01 & 00:04)
    val starPulse = when {
        phase in 0.12f..0.40f -> {
            val t = (phase - 0.12f) / 0.28f
            sin(t * PI).toFloat()
        }
        phase in 0.62f..0.88f -> {
            val t = (phase - 0.62f) / 0.26f
            sin(t * PI).toFloat()
        }
        else -> 0f
    }.coerceIn(0f, 1f)

    // White 4-point sparkle glint
    val glintScale = (0.35f + 0.65f * ((sin(phase * 6.0 * PI) + 1.0) / 2.0)).toFloat()

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        HyperCyan.copy(alpha = auraAlpha),
                        Color(0xFF0A6BFF).copy(alpha = auraAlpha * 0.35f),
                        Color.Transparent
                    )
                )
            )
            val waveR = this.size.minDimension * (0.38f + 0.12f * starPulse)
            drawCircle(
                color = HyperCyan.copy(alpha = 0.25f + 0.35f * starPulse),
                radius = waveR,
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        // 3D turning disco-ball skull + animated golden star eyes + sparkle glint
        Box(
            modifier = Modifier
                .size(size * 0.84f)
                .graphicsLayer {
                    translationY = floatY.dp.toPx()
                    rotationY = rotY
                    rotationZ = tiltZ
                    cameraDistance = 14f * density
                },
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = drawableRes,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(1.4.dp, HyperCyan.copy(alpha = auraAlpha + 0.15f), CircleShape)
            )

            // Popping Golden 5-point Star Eyes + White Sparkle overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                if (starPulse > 0.04f) {
                    val outerR = w * 0.165f * (0.3f + 0.78f * starPulse)
                    val innerR = outerR * 0.46f
                    val eyeY = h * 0.46f
                    val leftEyeX = w * 0.38f
                    val rightEyeX = w * 0.62f

                    drawStarEye(center = Offset(leftEyeX, eyeY), outerR = outerR, innerR = innerR, alpha = starPulse, tilt = -12f)
                    drawStarEye(center = Offset(rightEyeX, eyeY), outerR = outerR, innerR = innerR, alpha = starPulse, tilt = 12f)
                }

                // Crisp white 4-point star sparkle on upper-left cheek
                val gx = w * 0.30f
                val gy = h * 0.32f
                val gr = w * 0.095f * glintScale
                val glintPath = Path().apply {
                    moveTo(gx, gy - gr)
                    lineTo(gx + gr * 0.24f, gy - gr * 0.24f)
                    lineTo(gx + gr, gy)
                    lineTo(gx + gr * 0.24f, gy + gr * 0.24f)
                    lineTo(gx, gy + gr)
                    lineTo(gx - gr * 0.24f, gy + gr * 0.24f)
                    lineTo(gx - gr, gy)
                    lineTo(gx - gr * 0.24f, gy - gr * 0.24f)
                    close()
                }
                drawPath(path = glintPath, color = Color.White.copy(alpha = 0.75f * glintScale))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStarEye(
    center: Offset,
    outerR: Float,
    innerR: Float,
    alpha: Float,
    tilt: Float
) {
    val path = Path()
    val rotRad = Math.toRadians(tilt.toDouble() - 90.0)
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = rotRad + i * (PI / 5.0)
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()

    // Soft gold outer glow
    drawCircle(
        brush = Brush.radialGradient(
            listOf(NeonGold.copy(alpha = alpha * 0.55f), Color.Transparent),
            center = center,
            radius = outerR * 1.45f
        ),
        center = center,
        radius = outerR * 1.45f
    )
    // Glossy yellow-gold star body
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            listOf(Color(0xFFFFF59D).copy(alpha = alpha), NeonGold.copy(alpha = alpha), Color(0xFFFFA000).copy(alpha = alpha)),
            startY = center.y - outerR,
            endY = center.y + outerR
        )
    )
    // Crisp dark gold-amber outline
    drawPath(
        path = path,
        color = Color(0xFF9C5700).copy(alpha = alpha * 0.9f),
        style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round)
    )
    // Tiny white specular dot inside star
    drawCircle(
        color = Color.White.copy(alpha = alpha * 0.8f),
        radius = outerR * 0.16f,
        center = Offset(center.x - outerR * 0.22f, center.y - outerR * 0.22f)
    )
}
