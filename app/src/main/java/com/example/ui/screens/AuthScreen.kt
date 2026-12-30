package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.PlayerProfileStore
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.AnimatedCyberEntrance
import com.example.ui.components.AnimatedDiscoStarSkull
import com.example.ui.components.CyberOnboardingSkullImage
import com.example.ui.components.CyberOutlinedPillButton
import com.example.ui.components.CyberWarpedGridBackground
import com.example.ui.components.DiagonalStripedBlueButton
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGold
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.StatusVerifiedCyan
import kotlinx.coroutines.delay

private enum class OnboardingStep {
    INTRO,
    CHOOSE_NAME,
    ACCESS_KEY
}

@Composable
fun AuthScreen(
    adminLoginPending: Boolean = false,
    onPrepareAdminLogin: () -> Unit = {},
    onPrepareUserLogin: () -> Unit = {},
    onPrepareKeyLogin: (String) -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val getKeyTelegramUrl = stringResource(R.string.telegram_url)
    val joinTelegramChannelUrl = stringResource(R.string.telegram_join_channel_url)

    var step by rememberSaveable {
        mutableStateOf(if (adminLoginPending) OnboardingStep.ACCESS_KEY else OnboardingStep.INTRO)
    }
    var playerName by rememberSaveable {
        mutableStateOf(PlayerProfileStore.getSavedName(context).orEmpty())
    }
    var accessKeyInput by rememberSaveable { mutableStateOf("") }
    var isKeyLoading by remember { mutableStateOf(false) }
    var isAdminLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var logoTapCount by remember { mutableIntStateOf(0) }
    var lastLogoTapMillis by remember { mutableLongStateOf(0L) }
    var adminShortcutRevealed by remember(adminLoginPending) { mutableStateOf(adminLoginPending) }

    val showAdminLogin = adminLoginPending || adminShortcutRevealed
    val anyLoading = isKeyLoading || isAdminLoading

    LaunchedEffect(Unit) {
        delay(250L)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    val openGetKeyTelegram: () -> Unit = {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getKeyTelegramUrl)))
        }
    }

    val openJoinTelegramChannel: () -> Unit = {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(joinTelegramChannelUrl)))
        }
    }

    val triggerKeyUnlock: () -> Unit = {
        val cleaned = accessKeyInput.trim().uppercase()
        if (cleaned.length < 4) {
            errorMessage = "Please paste your access key first."
        } else {
            errorMessage = null
            isKeyLoading = true
            onPrepareKeyLogin(cleaned)
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isKeyLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isKeyLoading = false
                    errorMessage = msg
                },
                scope = scope,
                onAuthCancelled = { diagnostic ->
                    isKeyLoading = false
                    errorMessage = diagnostic
                }
            )
        }
    }

    BackHandler(enabled = step != OnboardingStep.INTRO) {
        errorMessage = null
        step = when (step) {
            OnboardingStep.ACCESS_KEY -> OnboardingStep.CHOOSE_NAME
            OnboardingStep.CHOOSE_NAME -> OnboardingStep.INTRO
            OnboardingStep.INTRO -> OnboardingStep.INTRO
        }
    }

    CyberWarpedGridBackground(showTrendGraph = step != OnboardingStep.INTRO) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (fadeIn(tween(300)) +
                    slideInHorizontally(tween(300)) { it / 5 } +
                    scaleIn(initialScale = 0.96f, animationSpec = tween(300)))
                    .togetherWith(
                        fadeOut(tween(220)) +
                            slideOutHorizontally(tween(220)) { -it / 5 } +
                            scaleOut(targetScale = 0.96f, animationSpec = tween(220))
                    )
            },
            label = "onboarding_step_transition"
        ) { currentStep ->
            when (currentStep) {
                OnboardingStep.INTRO -> {
                    IntroLandingStep(
                        onStartClick = {
                            errorMessage = null
                            step = OnboardingStep.CHOOSE_NAME
                        },
                        onJoinTelegramClick = openJoinTelegramChannel,
                        onLogoSecretTap = {
                            val now = System.currentTimeMillis()
                            logoTapCount = if (now - lastLogoTapMillis > 2500L) 1 else logoTapCount + 1
                            lastLogoTapMillis = now
                            if (logoTapCount >= 5) {
                                adminShortcutRevealed = true
                                onPrepareAdminLogin()
                                logoTapCount = 0
                                step = OnboardingStep.ACCESS_KEY
                            }
                        }
                    )
                }

                OnboardingStep.CHOOSE_NAME -> {
                    ChoosePlayerNameStep(
                        initialName = playerName,
                        onBack = { step = OnboardingStep.INTRO },
                        onSaveName = { trimmed ->
                            playerName = trimmed
                            PlayerProfileStore.saveName(context, trimmed)
                            errorMessage = null
                            step = OnboardingStep.ACCESS_KEY
                        }
                    )
                }

                OnboardingStep.ACCESS_KEY -> {
                    EnterAccessKeyStep(
                        playerName = playerName.ifBlank { "PLAYER" },
                        accessKeyInput = accessKeyInput,
                        isLoading = isKeyLoading,
                        isAdminLoading = isAdminLoading,
                        showAdminLogin = showAdminLogin,
                        errorMessage = errorMessage,
                        onBack = {
                            errorMessage = null
                            step = OnboardingStep.CHOOSE_NAME
                        },
                        onKeyChange = { next ->
                            accessKeyInput = next.uppercase()
                            if (errorMessage != null) errorMessage = null
                        },
                        onSubmit = triggerKeyUnlock,
                        onGetKey = openGetKeyTelegram,
                        onAdminLogin = {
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
                        onSkullSecretTap = {
                            val now = System.currentTimeMillis()
                            logoTapCount = if (now - lastLogoTapMillis > 2500L) 1 else logoTapCount + 1
                            lastLogoTapMillis = now
                            if (logoTapCount >= 5) {
                                adminShortcutRevealed = true
                                onPrepareAdminLogin()
                                logoTapCount = 0
                            }
                        },
                        anyLoading = anyLoading
                    )
                }
            }
        }
    }
}

/**
 * Step 1 (Screenshot 1): Fully animated PREDICTOR 5.0 intro screen:
 * Floating hooded skull with rotating holo arc & sonar pulse, sequential neon slash waves,
 * shimmering slanted "5.0" badge, traveling laser underline, and staggered spring entrances.
 */
@Composable
private fun IntroLandingStep(
    onStartClick: () -> Unit,
    onJoinTelegramClick: () -> Unit,
    onLogoSecretTap: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "intro_hero_anim")
    val floatY by infinite.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_float"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_breathe"
    )
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val ringWave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_wave"
    )
    val slashWave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "slash_wave"
    )
    val badgeSheen by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "badge_sheen"
    )
    val laserPos by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_pos"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .widthIn(max = 460.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Animated glowing hooded skull emblem with rotating arc ring + shockwave ring
        AnimatedCyberEntrance(delayMillis = 40, slideOffsetY = -28) {
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onLogoSecretTap
                    )
                    .testTag("auth_skull_logo_core"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(this.size.width / 2f, this.size.height / 2f)
                    val maxR = this.size.minDimension * 0.49f

                    // Radial glow aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                Color(0xFF0A84FF).copy(alpha = 0.44f),
                                Color(0xFF0055AA).copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )

                    // Expanding sonar ring
                    val waveR = maxR * (0.64f + 0.36f * ringWave)
                    drawCircle(
                        color = HyperCyan.copy(alpha = ((1f - ringWave) * 0.42f).coerceIn(0f, 0.42f)),
                        radius = waveR,
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    // Rotating broken holographic arc segments
                    val arcR = maxR * 0.88f
                    val topLeft = Offset(c.x - arcR, c.y - arcR)
                    val arcSize = Size(arcR * 2f, arcR * 2f)
                    drawArc(
                        color = HyperCyan.copy(alpha = 0.55f),
                        startAngle = orbitAngle,
                        sweepAngle = 72f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = NeonBlue.copy(alpha = 0.45f),
                        startAngle = orbitAngle + 180f,
                        sweepAngle = 64f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.img_predictor_logo_v5),
                    contentDescription = "Predictor 5.0 Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(198.dp)
                        .graphicsLayer {
                            translationY = floatY.dp.toPx()
                            scaleX = breathe
                            scaleY = breathe
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Left-aligned animated WELCOME TO / PREDICTOR [5.0] block
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedCyberEntrance(delayMillis = 160) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SlantedAccentBar(width = 18.dp, height = 22.dp, alpha = 0.55f + 0.45f * slashWave)
                    SlantedAccentBar(width = 18.dp, height = 22.dp, alpha = 1.0f - 0.45f * slashWave)
                }
            }

            AnimatedCyberEntrance(delayMillis = 230) {
                Text(
                    text = "WELCOME TO",
                    style = TextStyle(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 2.0.sp,
                        color = Color.White
                    )
                )
            }

            AnimatedCyberEntrance(delayMillis = 310) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "PREDICTOR",
                        style = TextStyle(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            letterSpacing = 1.6.sp,
                            color = Color.White
                        )
                    )
                    // Slanted shimmering 5.0 pill badge
                    Box(
                        modifier = Modifier
                            .drawBehind {
                                val skew = 8.dp.toPx()
                                val path = Path().apply {
                                    moveTo(skew, 0f)
                                    lineTo(size.width, 0f)
                                    lineTo(size.width - skew, size.height)
                                    lineTo(0f, size.height)
                                    close()
                                }
                                drawPath(
                                    path = path,
                                    brush = Brush.horizontalGradient(
                                        listOf(Color(0xFF0A6BFF), Color(0xFF00C2EE))
                                    )
                                )
                                val sx = badgeSheen * size.width
                                drawPath(
                                    path = path,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.45f),
                                            Color.Transparent
                                        ),
                                        startX = sx - 24f,
                                        endX = sx + 24f
                                    )
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "5.0",
                            style = TextStyle(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                        )
                    }
                }
            }

            AnimatedCyberEntrance(delayMillis = 390) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(136.dp)
                            .height(6.dp)
                    ) {
                        val y = size.height / 2f
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(HyperCyan, NeonBlue, Color.Transparent)
                            ),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        // Traveling glowing laser dot along the underline
                        drawCircle(
                            color = Color.White,
                            radius = 2.6.dp.toPx(),
                            center = Offset(size.width * 0.85f * laserPos, y)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(3) { idx ->
                            val waveAlpha = 0.22f + (((idx * 0.3f + slashWave) % 1f) * 0.65f)
                            SlantedAccentBar(
                                width = 12.dp,
                                height = 24.dp,
                                alpha = waveAlpha.coerceIn(0.2f, 0.9f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        AnimatedCyberEntrance(delayMillis = 470, slideOffsetY = 48) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White)) {
                            append("Click below to start the ")
                        }
                        withStyle(SpanStyle(color = HyperCyan, fontWeight = FontWeight.Bold)) {
                            append("predictor!")
                        }
                    },
                    style = TextStyle(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        letterSpacing = 0.4.sp
                    ),
                    textAlign = TextAlign.Center
                )

                DiagonalStripedBlueButton(
                    text = "Let's Start",
                    onClick = onStartClick,
                    modifier = Modifier.testTag("onboarding_lets_start_button")
                )

                CyberOutlinedPillButton(
                    text = "Join Telegram",
                    onClick = onJoinTelegramClick,
                    modifier = Modifier.testTag("onboarding_join_telegram_button")
                )
            }
        }
    }
}

@Composable
private fun SlantedAccentBar(
    width: Dp,
    height: Dp,
    alpha: Float = 0.9f
) {
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val skew = size.width * 0.42f
        val path = Path().apply {
            moveTo(skew, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - skew, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                listOf(
                    HyperCyan.copy(alpha = alpha),
                    Color(0xFF0A6BFF).copy(alpha = alpha * 0.85f)
                )
            )
        )
    }
}

/**
 * Step 2 (Screenshot 2): Animated gold "$$" skull sticker + staggered
 * "CHOOSE YOUR NAME" / "SET UP YOUR PLAYER PROFILE" / "Enter your name!" / "Save".
 */
@Composable
private fun ChoosePlayerNameStep(
    initialName: String,
    onBack: () -> Unit,
    onSaveName: (String) -> Unit
) {
    var nameInput by rememberSaveable { mutableStateOf(initialName) }
    val trimmed = nameInput.trim()
    val canSave = trimmed.length >= 2

    val infinite = rememberInfiniteTransition(label = "name_line_glow")
    val linePulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "line_pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .widthIn(max = 460.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("choose_name_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = HyperCyan
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.55f))

        AnimatedCyberEntrance(delayMillis = 60, slideOffsetY = -24) {
            CyberOnboardingSkullImage(
                drawableRes = R.drawable.img_skull_dollar_profile_1798599124176,
                glowColor = NeonGold,
                size = 182.dp,
                contentDescription = "Choose Your Name Skull"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedCyberEntrance(delayMillis = 160) {
            Text(
                text = "CHOOSE YOUR NAME",
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 23.sp,
                    letterSpacing = 1.4.sp,
                    color = Color.White
                ),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        AnimatedCyberEntrance(delayMillis = 240) {
            Text(
                text = "SET UP YOUR PLAYER PROFILE",
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    letterSpacing = 2.6.sp,
                    color = HyperCyan
                ),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        AnimatedCyberEntrance(delayMillis = 320, slideOffsetY = 44) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    BasicTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 24) nameInput = it },
                        singleLine = true,
                        cursorBrush = SolidColor(HyperCyan),
                        textStyle = TextStyle(
                            fontFamily = RajdhaniFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = 0.6.sp,
                            color = Color.White
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (canSave) onSaveName(trimmed) }
                        ),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                if (nameInput.isEmpty()) {
                                    Text(
                                        text = "Enter your name!",
                                        style = TextStyle(
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 20.sp,
                                            color = Color(0xFF6B85A6)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("choose_name_input")
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (canSave) 2.dp else 1.4.dp)
                            .background(
                                if (canSave) {
                                    Brush.horizontalGradient(
                                        listOf(
                                            NeonBlue.copy(alpha = linePulse),
                                            HyperCyan,
                                            NeonBlue.copy(alpha = linePulse)
                                        )
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF1F5FA8), Color(0xFF1F5FA8))
                                    )
                                }
                            )
                    )
                }

                DiagonalStripedBlueButton(
                    text = "Save",
                    enabled = canSave,
                    onClick = { onSaveName(trimmed) },
                    modifier = Modifier.testTag("choose_name_save_button")
                )
            }
        }
    }
}

/**
 * Step 3 (Screenshot 3): Animated cyan disco-ball skull sticker + staggered
 * "HELLO, <NAME>!" / "ENTER YOUR ACCESS KEY" / "Paste your Access Key!" / "Submit" / "Get Key".
 */
@Composable
private fun EnterAccessKeyStep(
    playerName: String,
    accessKeyInput: String,
    isLoading: Boolean,
    isAdminLoading: Boolean,
    showAdminLogin: Boolean,
    errorMessage: String?,
    anyLoading: Boolean,
    onBack: () -> Unit,
    onKeyChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onGetKey: () -> Unit,
    onAdminLogin: () -> Unit,
    onSkullSecretTap: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .widthIn(max = 460.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("access_key_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = HyperCyan
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.55f))

        AnimatedCyberEntrance(delayMillis = 60, slideOffsetY = -24) {
            Box(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onSkullSecretTap
                    )
            ) {
                AnimatedDiscoStarSkull(
                    drawableRes = R.drawable.img_skull_disco_key_1798599124292,
                    size = 190.dp,
                    contentDescription = "Enter Access Key Skull"
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedCyberEntrance(delayMillis = 160) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) {
                        append("HELLO, ")
                    }
                    withStyle(SpanStyle(color = HyperCyan)) {
                        append("${playerName.uppercase()}!")
                    }
                },
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 25.sp,
                    letterSpacing = 1.4.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        AnimatedCyberEntrance(delayMillis = 240) {
            Text(
                text = "ENTER YOUR ACCESS KEY",
                style = TextStyle(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    letterSpacing = 2.6.sp,
                    color = HyperCyan
                ),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        AnimatedCyberEntrance(delayMillis = 320, slideOffsetY = 44) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = accessKeyInput,
                    onValueChange = onKeyChange,
                    placeholder = {
                        Text(
                            text = "Paste your Access Key!",
                            style = TextStyle(
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp,
                                color = Color(0xFF6B85A6)
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        letterSpacing = 1.2.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HyperCyan,
                        unfocusedBorderColor = Color(0xFF28588E),
                        focusedContainerColor = Color(0xFF040E21).copy(alpha = 0.85f),
                        unfocusedContainerColor = Color(0xFF030B1B).copy(alpha = 0.72f),
                        cursorColor = HyperCyan
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_enter_key_input")
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StatusDisconnectedRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DiagonalStripedBlueButton(
                    text = "Submit",
                    enabled = accessKeyInput.trim().length >= 4 && (!anyLoading || isLoading),
                    loading = isLoading,
                    onClick = onSubmit,
                    modifier = Modifier.testTag("auth_verify_key_button")
                )

                CyberOutlinedPillButton(
                    text = "Get Key",
                    onClick = onGetKey,
                    modifier = Modifier.testTag("onboarding_get_key_button")
                )

                if (showAdminLogin) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, StatusVerifiedCyan.copy(alpha = 0.75f), RoundedCornerShape(50))
                            .clickable(enabled = !anyLoading || isAdminLoading, onClick = onAdminLogin)
                            .minimumInteractiveComponentSize()
                            .padding(vertical = 10.dp)
                            .testTag("auth_admin_dashboard_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Login",
                            tint = StatusVerifiedCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAdminLoading) "SIGNING IN..." else "ADMIN LOGIN",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = StatusVerifiedCyan
                            )
                        )
                    }
                }
            }
        }
    }
}
