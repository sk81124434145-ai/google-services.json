package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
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
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep

/**
 * Reusable circular user avatar image matching the neon-green silhouette asset
 * passed to every user when they sign in with an admin-issued access key.
 */
@Composable
fun ConnectedUserAvatarImage(
    size: Dp = 44.dp,
    connected: Boolean = true,
    contentDescription: String = "Connected User Profile Avatar",
    modifier: Modifier = Modifier
) {
    val accent = if (connected) NeonGreen else StatusWarningAmber
    val infinite = rememberInfiniteTransition(label = "connected_avatar_ring")
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatar_ring_alpha"
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = if (size >= 64.dp) 2.5.dp else 1.5.dp,
                color = accent.copy(alpha = ringAlpha),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_user_connected_avatar),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
        )
    }
}

/**
 * Dedicated clickable circular avatar icon button placed in the top bar.
 * Opens [ConnectedUserProfileDialog] showing the user's avatar, name,
 * connected Game UID with blinking LED, and active access key.
 */
@Composable
fun ConnectedUserProfileAvatarButton(
    boundPlayerName: String?,
    boundGameUid: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasProfile = !boundPlayerName.isNullOrBlank() || !boundGameUid.isNullOrBlank()
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("connected_user_profile_icon_button"),
        contentAlignment = Alignment.Center
    ) {
        ConnectedUserAvatarImage(
            size = 36.dp,
            connected = hasProfile,
            contentDescription = if (!boundPlayerName.isNullOrBlank()) {
                "Connected User: $boundPlayerName"
            } else {
                "Connected User Profile"
            }
        )
    }
}

/**
 * Full neon HUD profile modal opened by tapping the separate user avatar icon.
 * Screenshots are explicitly allowed via [SecureFlagPolicy.SecureOff].
 */
@Composable
fun ConnectedUserProfileDialog(
    playerName: String?,
    gameUid: String?,
    activeKeyCode: String?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasName = !playerName.isNullOrBlank()
    val hasUid = !gameUid.isNullOrBlank()
    val accent = if (hasUid || hasName) NeonGreen else NeonBlue

    val infinite = rememberInfiniteTransition(label = "profile_dialog_led")
    val blinkAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "profile_led_alpha"
    )
    val haloScale by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 760, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "profile_led_halo"
    )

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
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Glass3DCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .testTag("connected_user_profile_dialog"),
                accentColor = accent,
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "USER KEY PROFILE",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = HyperCyan
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("profile_dialog_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Profile",
                                tint = TextSecondary
                            )
                        }
                    }

                    // Large neon-green user avatar
                    ConnectedUserAvatarImage(
                        size = 104.dp,
                        connected = hasUid || hasName,
                        contentDescription = "Connected User Avatar"
                    )

                    // Personalized welcome heading
                    Text(
                        text = if (hasName) "WELCOME TO ${playerName!!.uppercase()}" else "CONNECTED OPERATOR",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = HyperCyan,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("profile_dialog_welcome_name")
                    )

                    // Connected UID + Blinking LED Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBlack.copy(alpha = 0.9f),
                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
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
                                        text = "CONNECT USER ID",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.7.sp
                                        ),
                                        color = accent
                                    )
                                }
                                Text(
                                    text = if (hasUid) "UID: $gameUid" else "UID NOT ASSIGNED",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    color = if (hasUid) TextPrimary else TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("profile_dialog_uid_text")
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = accent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = if (hasUid) "CONNECTED" else "STANDBY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Active Access Key Card with copy action
                    if (!activeKeyCode.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VoidDeep.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, GlassOutline.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Key,
                                        contentDescription = null,
                                        tint = NeonBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "ACTIVE KEY",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = TextMuted
                                        )
                                        Text(
                                            text = activeKeyCode,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = HyperCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        clipboard?.setPrimaryClip(ClipData.newPlainText("Access Key", activeKeyCode))
                                        Toast.makeText(context, "Key copied!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("profile_dialog_copy_key_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy Access Key",
                                        tint = NeonBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    NeonButton3D(
                        text = "DONE",
                        accentColor = accent,
                        filled = false,
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    )
                }
            }
        }
    }
}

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
 * Prominent Home Dashboard card showcasing the separate user avatar icon,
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
                // Exact user-provided neon-green avatar image
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(accent.copy(alpha = 0.28f), VoidDeep.copy(alpha = 0.9f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ConnectedUserAvatarImage(
                        size = 50.dp,
                        connected = hasUid,
                        contentDescription = "Connect UID User Avatar"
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

