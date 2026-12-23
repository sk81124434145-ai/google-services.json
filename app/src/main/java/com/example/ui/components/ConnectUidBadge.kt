package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.material.icons.filled.Badge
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep

/**
 * Dedicated "CONNECT UID" badge/icon with a continuously blinking glowing LED
 * directly in front of the label to indicate the key-bound Game UID link.
 */
@Composable
fun ConnectUidLedBadge(
    gameUid: String?,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hasUid = !gameUid.isNullOrBlank()
    val ledColor = if (hasUid) NeonGreen else StatusWarningAmber

    val infinite = rememberInfiniteTransition(label = "connect_uid_led_blink")
    val ledAlpha by infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "led_alpha"
    )
    val ledHaloScale by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 780, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "led_halo_scale"
    )

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = ledColor.copy(alpha = if (compact) 0.14f else 0.16f),
        border = BorderStroke(1.dp, ledColor.copy(alpha = if (hasUid) 0.72f else 0.55f)),
        modifier = modifier.testTag("connect_uid_led_badge")
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 5.dp else 8.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
        ) {
            // Blinking glowing LED in front of "CONNECT UID"
            Box(
                modifier = Modifier.size(if (compact) 14.dp else 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 12.dp else 16.dp)
                        .scale(ledHaloScale)
                        .clip(CircleShape)
                        .background(ledColor.copy(alpha = 0.34f * ledAlpha))
                )
                Box(
                    modifier = Modifier
                        .size(if (compact) 8.dp else 10.dp)
                        .alpha(ledAlpha)
                        .clip(CircleShape)
                        .background(ledColor)
                )
            }

            Text(
                text = if (hasUid) {
                    if (compact) "CONNECT UID • $gameUid" else "CONNECT UID"
                } else {
                    "CONNECT UID"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    fontSize = if (compact) 10.sp else 11.sp
                ),
                color = ledColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Prominent Home Dashboard card showcasing the separate CONNECT UID icon,
 * blinking live LED, bound Game UID number, and personalized player name.
 */
@Composable
fun ConnectUidHudCard(
    playerName: String?,
    gameUid: String?,
    modifier: Modifier = Modifier
) {
    val hasUid = !gameUid.isNullOrBlank()
    val accent = if (hasUid) NeonGreen else StatusWarningAmber

    val infinite = rememberInfiniteTransition(label = "connect_uid_card_led")
    val blinkAlpha by infinite.animateFloat(
        initialValue = 0.22f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_led_alpha"
    )
    val haloScale by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 760, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_led_halo"
    )

    Glass3DCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("connect_uid_hud_card"),
        accentColor = accent,
        cornerRadius = 18.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Separate glowing icon tile for CONNECT UID
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(accent.copy(alpha = 0.28f), VoidDeep.copy(alpha = 0.9f))
                            )
                        )
                        .border(1.4.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = "Connect UID",
                        tint = accent,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        // Blinking LED right in front of "CONNECT UID"
                        Box(
                            modifier = Modifier.size(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .scale(haloScale)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.36f * blinkAlpha))
                            )
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .alpha(blinkAlpha)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                        }
                        Text(
                            text = "CONNECT UID",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = accent,
                            maxLines = 1
                        )
                    }

                    Text(
                        text = if (hasUid) "UID: $gameUid" else "No Game UID linked to this key",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = if (hasUid) HyperCyan else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("connect_uid_value_text")
                    )

                    if (!playerName.isNullOrBlank()) {
                        Text(
                            text = "Member: $playerName",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
            ) {
                Text(
                    text = if (hasUid) "LINKED" else "WAIT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    ),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
