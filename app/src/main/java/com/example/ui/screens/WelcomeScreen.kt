package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProfileStore
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.OrbitronFontFamily
import kotlinx.coroutines.delay
import kotlin.math.sin

private val WelcomeElectricBlue = Color(0xFF0A7AFF)

/**
 * Step 4 (Screenshot 4): Animated pitch-black welcome splash displaying:
 * "Hey <NAME>!"
 * "Welcome to"
 * "PREDICTOR 5.0"
 * with floating particles, breathing spotlight aura, shimmer text sweep,
 * bouncy staggered entrances, and sleek progress laser bar.
 */
@Composable
fun WelcomeScreen(
    activeKeyCode: String?,
    boundPlayerName: String? = null,
    boundGameUid: String? = null,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val resolvedName = remember(context, boundPlayerName) {
        boundPlayerName?.trim()?.takeIf { it.isNotEmpty() }?.uppercase()
            ?: PlayerProfileStore.getSavedName(context)?.uppercase()
            ?: "PLAYER"
    }

    var showLine1 by remember { mutableStateOf(false) }
    var showLine2 by remember { mutableStateOf(false) }
    var showLine3 by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "welcome_splash_anim")
    val spotlightAlpha by infinite.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spotlight_alpha"
    )
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "welcome_drift"
    )
    val textFloatY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "text_float_y"
    )
    val shimmer by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "text_shimmer"
    )

    LaunchedEffect(Unit) {
        delay(140)
        showLine1 = true
        delay(260)
        showLine2 = true
        delay(260)
        showLine3 = true
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1650, easing = FastOutSlowInEasing)
        )
        delay(180)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .safeDrawingPadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("welcome_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle breathing spotlight & rising blue particles on pure black
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        WelcomeElectricBlue.copy(alpha = spotlightAlpha),
                        Color(0xFF003B8A).copy(alpha = spotlightAlpha * 0.3f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = w * 0.72f
                ),
                center = Offset(w * 0.5f, h * 0.48f),
                radius = w * 0.72f
            )

            val dots = listOf(
                0.15f to 0.72f, 0.28f to 0.85f, 0.45f to 0.68f,
                0.62f to 0.90f, 0.78f to 0.75f, 0.86f to 0.58f,
                0.22f to 0.42f, 0.74f to 0.32f, 0.52f to 0.22f
            )
            dots.forEachIndexed { idx, (px, baseY) ->
                val yNorm = (baseY - drift * (0.45f + (idx % 3) * 0.16f) + 2f) % 1f
                val tw = (0.2f + 0.8f * ((sin(drift * 6f * Math.PI + idx) + 1.0) / 2.0)).toFloat()
                drawCircle(
                    color = if (idx % 2 == 0) HyperCyan.copy(alpha = tw * 0.55f) else WelcomeElectricBlue.copy(alpha = tw * 0.55f),
                    radius = (1.6f + (idx % 2) * 1.1f).dp.toPx(),
                    center = Offset(w * px, h * yNorm)
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .graphicsLayer { translationY = textFloatY.dp.toPx() },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedVisibility(
                visible = showLine1,
                enter = fadeIn(tween(380)) +
                    slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialOffsetY = { 48 }
                    ) +
                    scaleIn(initialScale = 0.86f, animationSpec = tween(380))
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White)) {
                            append("Hey ")
                        }
                        withStyle(SpanStyle(color = WelcomeElectricBlue)) {
                            append("$resolvedName!")
                        }
                    },
                    style = TextStyle(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 30.sp,
                        letterSpacing = 1.2.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("welcome_title_text")
                )
            }

            AnimatedVisibility(
                visible = showLine2,
                enter = fadeIn(tween(380)) +
                    slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialOffsetY = { 40 }
                    ) +
                    scaleIn(initialScale = 0.88f, animationSpec = tween(380))
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = WelcomeElectricBlue)) {
                            append("Welcome ")
                        }
                        withStyle(SpanStyle(color = Color.White)) {
                            append("to")
                        }
                    },
                    style = TextStyle(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        letterSpacing = 1.0.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(
                visible = showLine3,
                enter = fadeIn(tween(420)) +
                    slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialOffsetY = { 42 }
                    ) +
                    scaleIn(initialScale = 0.82f, animationSpec = tween(420))
            ) {
                val brandBrush = Brush.linearGradient(
                    colors = listOf(WelcomeElectricBlue, HyperCyan, WelcomeElectricBlue),
                    start = Offset(shimmer * 480f - 120f, 0f),
                    end = Offset(shimmer * 480f + 120f, 40f)
                )
                Text(
                    text = "PREDICTOR 5.0",
                    style = TextStyle(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 31.sp,
                        letterSpacing = 1.8.sp,
                        brush = brandBrush
                    ),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sleek animated cyan progress laser bar
            Box(
                modifier = Modifier
                    .width(168.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF0E2340))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(listOf(WelcomeElectricBlue, HyperCyan))
                        )
                )
            }
        }
    }
}
