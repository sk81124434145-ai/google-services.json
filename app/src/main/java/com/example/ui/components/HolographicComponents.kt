package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameModule
import com.example.ui.theme.DeepAzure
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun JarvisHudBackground(
    modifier: Modifier = Modifier,
    showBackdropArt: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val scrimBrush = Brush.radialGradient(
                    colors = listOf(
                        ObsidianBlack.copy(alpha = if (showBackdropArt) 0.34f else 0.72f),
                        VoidDeep.copy(alpha = if (showBackdropArt) 0.50f else 0.84f),
                        ObsidianBlack.copy(alpha = if (showBackdropArt) 0.68f else 0.92f)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.35f),
                    radius = size.maxDimension * 0.78f
                )
                val gridStep = 44.dp.toPx()
                val lineColor = NeonBlue.copy(alpha = 0.055f)
                val gridPath = Path().apply {
                    var x = 0f
                    while (x < size.width) {
                        moveTo(x, 0f)
                        lineTo(x, size.height)
                        x += gridStep
                    }
                    var y = 0f
                    while (y < size.height) {
                        moveTo(0f, y)
                        lineTo(size.width, y)
                        y += gridStep
                    }
                }
                val gridStroke = Stroke(width = 1f)
                onDrawBehind {
                    drawRect(brush = scrimBrush)
                    drawPath(path = gridPath, color = lineColor, style = gridStroke)
                }
            }
    ) {
        content()
    }
}

@Composable
fun SkullHologramCore(
    size: Dp = 220.dp,
    accentColor: Color = NeonBlue,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "jarvis_rings")

    // Keep as State<Float> (no delegate read in composition) so animations run purely on draw/GPU layer
    val outerRotation = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_rot"
    )

    val middleRotation = infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mid_rot"
    )

    val innerRotation = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_rot"
    )

    val tiltPhase = infiniteTransition.animateFloat(
        initialValue = -16f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt_phase"
    )

    val glowPulse = infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val borderBrush = remember(accentColor) {
        Brush.linearGradient(listOf(HyperCyan, accentColor, ElectricCobalt))
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer 3D tilted holographic orbital ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val tilt = tiltPhase.value
                    rotationX = 32f + tilt * 0.4f
                    rotationY = tilt
                    rotationZ = outerRotation.value
                    cameraDistance = 14f * density
                }
                .drawWithCache {
                    val inset = 8.dp.toPx()
                    val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
                    val topLeft = Offset(inset, inset)
                    val arcStroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    val arcColor = accentColor.copy(alpha = 0.78f)
                    val haloRadius = this.size.minDimension * 0.5f
                    val haloBrush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.28f),
                            ElectricCobalt.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        radius = haloRadius
                    )
                    onDrawBehind {
                        drawCircle(
                            brush = haloBrush,
                            radius = haloRadius,
                            alpha = glowPulse.value
                        )
                        for (i in 0 until 4) {
                            drawArc(
                                color = arcColor,
                                startAngle = i * 90f + 8f,
                                sweepAngle = 62f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = arcStroke
                            )
                        }
                    }
                }
        )

        // Middle counter-rotating 3D telemetry ring with radial ticks
        Box(
            modifier = Modifier
                .fillMaxSize(0.86f)
                .graphicsLayer {
                    val tilt = tiltPhase.value
                    rotationX = -26f + tilt * 0.3f
                    rotationY = -tilt * 0.8f
                    rotationZ = middleRotation.value
                    cameraDistance = 12f * density
                }
                .drawWithCache {
                    val radius = this.size.minDimension / 2f
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val ringStroke = Stroke(width = 1.6.dp.toPx())
                    val ringColor = HyperCyan.copy(alpha = 0.45f)
                    val ringRadius = radius - 4.dp.toPx()
                    val majorTickWidth = 2.2.dp.toPx()
                    val minorTickWidth = 1.2.dp.toPx()
                    val minorTickColor = accentColor.copy(alpha = 0.5f)
                    val majorInnerR = radius - 14.dp.toPx()
                    val minorInnerR = radius - 9.dp.toPx()
                    val outerR = radius - 3.dp.toPx()

                    val ticks = List(24) { tick ->
                        val angleRad = (tick * 15.0) * PI / 180.0
                        val cosA = cos(angleRad).toFloat()
                        val sinA = sin(angleRad).toFloat()
                        val isMajor = tick % 3 == 0
                        val innerR = if (isMajor) majorInnerR else minorInnerR
                        Triple(
                            Offset(center.x + innerR * cosA, center.y + innerR * sinA),
                            Offset(center.x + outerR * cosA, center.y + outerR * sinA),
                            isMajor
                        )
                    }

                    onDrawBehind {
                        drawCircle(
                            color = ringColor,
                            radius = ringRadius,
                            style = ringStroke
                        )
                        ticks.forEach { (start, end, isMajor) ->
                            drawLine(
                                color = if (isMajor) HyperCyan else minorTickColor,
                                start = start,
                                end = end,
                                strokeWidth = if (isMajor) majorTickWidth else minorTickWidth,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
        )

        // Inner high-speed neon ring
        Box(
            modifier = Modifier
                .fillMaxSize(0.71f)
                .graphicsLayer {
                    rotationZ = innerRotation.value
                }
                .drawWithCache {
                    val inset = 2.dp.toPx()
                    val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
                    val topLeft = Offset(inset, inset)
                    val sweepBrush = Brush.sweepGradient(
                        listOf(Color.Transparent, accentColor, HyperCyan, Color.Transparent)
                    )
                    val arcStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    onDrawBehind {
                        drawArc(
                            brush = sweepBrush,
                            startAngle = 0f,
                            sweepAngle = 220f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = arcStroke
                        )
                    }
                }
        )

        // Centered original blue-black hooded skull logo preserved intact
        Box(
            modifier = Modifier
                .size(size * 0.58f)
                .clip(CircleShape)
                .background(ObsidianBlack)
                .border(
                    width = 2.dp,
                    brush = borderBrush,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_predictor_logo_v5),
                contentDescription = "Predictor 5.0 Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun Glass3DCard(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonBlue,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "card_scale"
    )
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val borderBrush = remember(accentColor) {
        Brush.linearGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.85f),
                ElectricCobalt.copy(alpha = 0.35f),
                accentColor.copy(alpha = 0.55f)
            )
        )
    }
    val cardBgBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                GlassSurfaceElevated.copy(alpha = 0.88f),
                GlassSurface.copy(alpha = 0.84f),
                VoidDeep.copy(alpha = 0.94f)
            )
        )
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                val s = scale.value
                scaleX = s
                scaleY = s
                shadowElevation = if (isPressed) 4.dp.toPx() else 12.dp.toPx()
                ambientShadowColor = accentColor.copy(alpha = 0.45f)
                spotShadowColor = accentColor.copy(alpha = 0.65f)
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(width = 1.25.dp, brush = borderBrush)
    ) {
        Box(
            modifier = Modifier
                .background(brush = cardBgBrush)
                .drawWithCache {
                    val specularBrush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            HyperCyan.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                    val startX = 16.dp.toPx()
                    val yPos = 1.dp.toPx()
                    val strokeW = 2.dp.toPx()
                    onDrawBehind {
                        drawLine(
                            brush = specularBrush,
                            start = Offset(startX, yPos),
                            end = Offset(size.width - startX, yPos),
                            strokeWidth = strokeW
                        )
                    }
                },
            content = content
        )
    }
}

@Composable
fun NeonButton3D(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = NeonBlue,
    filled: Boolean = true,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 520f),
        label = "btn_scale"
    )
    val shape = remember { RoundedCornerShape(14.dp) }
    val borderBrush = remember(accentColor, enabled) {
        Brush.horizontalGradient(
            colors = if (enabled) {
                listOf(HyperCyan, accentColor, ElectricCobalt)
            } else {
                listOf(Color.Gray.copy(alpha = 0.35f), Color.Gray.copy(alpha = 0.2f))
            }
        )
    }
    val fillBrush = remember(accentColor, filled, enabled) {
        if (filled && enabled) {
            Brush.horizontalGradient(
                colors = listOf(
                    ElectricCobalt.copy(alpha = 0.92f),
                    accentColor.copy(alpha = 0.88f)
                )
            )
        } else {
            Brush.horizontalGradient(
                colors = listOf(
                    GlassSurfaceElevated.copy(alpha = 0.88f),
                    GlassSurface.copy(alpha = 0.88f)
                )
            )
        }
    }

    Surface(
        onClick = { if (enabled && !loading) onClick() },
        enabled = enabled && !loading,
        interactionSource = interactionSource,
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            width = if (filled) 1.5.dp else 1.25.dp,
            brush = borderBrush
        ),
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                val s = scale.value
                scaleX = s
                scaleY = s
                shadowElevation = if (filled && enabled) 12.dp.toPx() else 4.dp.toPx()
                spotShadowColor = accentColor.copy(alpha = 0.7f)
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = fillBrush)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = if (filled) ObsidianBlack else accentColor,
                    strokeWidth = 2.4.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = when {
                                !enabled -> TextSecondary
                                filled -> ObsidianBlack
                                else -> accentColor
                            },
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            !enabled -> TextSecondary
                            filled -> ObsidianBlack
                            else -> HyperCyan
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadgePill(
    label: String,
    color: Color,
    icon: ImageVector? = null,
    pulsing: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(14.dp)
                )
            } else if (pulsing) {
                val infiniteTransition = rememberInfiniteTransition(label = "badge_pulse")
                val dotAlpha = infiniteTransition.animateFloat(
                    initialValue = 0.4f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(900, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "dot_alpha"
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .graphicsLayer { alpha = dotAlpha.value }
                        .clip(CircleShape)
                        .background(color)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

@Composable
fun UniqueGameEmblem(
    game: GameModule,
    modifier: Modifier = Modifier
) {
    if (game.hasOfficialLogo) {
        val bgColor = if (game.id == "tera_l_game" || game.id == "jai_club") {
            Color.White
        } else {
            ObsidianBlack
        }
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .background(bgColor)
                .border(1.4.dp, game.accentColor.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = game.artworkRes),
                contentDescription = "${game.displayName} logo",
                contentScale = if (game.useFitScale) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (game.useFitScale) Modifier.padding(4.dp) else Modifier)
            )
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "game_emblem_${game.id}")
    val orbitAngle = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000 + game.emblemIndex * 700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "emblem_orbit"
    )
    val direction = if (game.emblemIndex % 2 == 0) 1f else -1f
    val overlayScrim = remember {
        Brush.verticalGradient(
            listOf(
                ObsidianBlack.copy(alpha = 0.25f),
                ObsidianBlack.copy(alpha = 0.72f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBlack)
            .border(1.dp, game.accentColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = game.artworkRes),
            contentDescription = "${game.displayName} artwork",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.62f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(overlayScrim)
        )
        // Unique geometric holographic sigil overlay per game (cached Path, GPU rotation)
        Box(
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer { rotationZ = orbitAngle.value * direction }
                .drawWithCache {
                    val r = size.minDimension * 0.44f
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val sides = when (game.emblemIndex % 8) {
                        0 -> 6 // Hexagon
                        1 -> 4 // Diamond
                        2 -> 3 // Delta Prism
                        3 -> 8 // Octagon
                        4 -> 5 // Pentagon
                        5 -> 6 // Hex Core
                        6 -> 4 // Quad Vector
                        else -> 8 // Star Matrix
                    }
                    val path = Path().apply {
                        val offsetAngle = if (game.emblemIndex >= 8) PI / sides else 0.0
                        for (i in 0 until sides) {
                            val angle = (2.0 * PI * i / sides) - PI / 2.0 + offsetAngle
                            val px = cx + (r * cos(angle)).toFloat()
                            val py = cy + (r * sin(angle)).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    val outerColor = game.accentColor.copy(alpha = 0.92f)
                    val outerStroke = Stroke(width = 2.dp.toPx())
                    val innerColor = HyperCyan.copy(alpha = 0.52f)
                    val innerStroke = Stroke(width = 1.25.dp.toPx())
                    val innerRadius = r * (if (game.emblemIndex % 2 == 0) 0.58f else 0.48f)
                    onDrawBehind {
                        drawPath(path = path, color = outerColor, style = outerStroke)
                        drawCircle(color = innerColor, radius = innerRadius, style = innerStroke)
                    }
                }
        )
        Text(
            text = game.codeTag.substringBefore("-"),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = HyperCyan
        )
    }
}
