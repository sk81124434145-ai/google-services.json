package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.StatusDisconnectedRed
import com.example.ui.theme.TextSecondary

/**
 * High-visibility blinking neon-green "API ONLINE" status badge for the top HUD bar
 * and dashboard hero header.
 */
@Composable
fun BlinkingApiOnlineBadge(
    online: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val accent = if (online) NeonGreen else StatusDisconnectedRed
    val label = if (online) "API ONLINE" else "API OFFLINE"

    val infinite = rememberInfiniteTransition(label = "api_online_blink")
    val dotAlpha by infinite.animateFloat(
        initialValue = 0.18f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "api_dot_alpha"
    )
    val haloScale by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "api_halo_scale"
    )

    Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.72f)),
        modifier = modifier.testTag("api_online_status_badge")
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 5.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(if (compact) 12.dp else 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 11.dp else 13.dp)
                        .scale(haloScale)
                        .alpha(dotAlpha * 0.48f)
                        .clip(CircleShape)
                        .background(accent)
                )
                Box(
                    modifier = Modifier
                        .size(if (compact) 7.dp else 8.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1
            )
        }
    }
}

/**
 * Clean "GET KEY ACCESS" direct-message support card — hides the owner's Telegram handle
 * from the UI and opens a direct message chat immediately when tapped.
 */
@Composable
fun TelegramSupportSectionCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val telegramUrl = stringResource(R.string.telegram_url)

    Glass3DCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("telegram_support_section_card"),
        accentColor = NeonBlue,
        cornerRadius = 18.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(NeonBlue.copy(alpha = 0.16f))
                            .border(1.2.dp, NeonBlue.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VpnKey,
                            contentDescription = "Get Key Access",
                            tint = HyperCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.get_key_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = HyperCyan
                        )
                        Text(
                            text = "Tap below to message directly for your Access Key & support",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                BlinkingApiOnlineBadge(online = true, compact = true)
            }

            NeonButton3D(
                text = stringResource(R.string.open_telegram_action),
                icon = Icons.AutoMirrored.Filled.Send,
                accentColor = NeonBlue,
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(telegramUrl)))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_open_telegram_button")
            )
        }
    }
}
