package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GlassOutline
import com.example.ui.theme.HyperCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidDeep

@Composable
fun PredictorShowcaseFooterCard(
    modifier: Modifier = Modifier
) {
    val highlights = listOf(
        "⚡ Fast & Easy Experience",
        "🎯 Smart Prediction System",
        "📊 Result History & Analysis",
        "🔐 Secure User Access",
        "👑 Premium Admin Control",
        "📱 User-Friendly Dashboard"
    )

    val features = listOf(
        "➤ Clean & Professional Design",
        "➤ Smooth Performance",
        "➤ Real-Time Result Updates",
        "➤ Easy Navigation",
        "➤ Connected Device Management"
    )

    Glass3DCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_predictor_showcase_footer"),
        accentColor = HyperCyan,
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "꧁༺ 🔥 𝐏𝐑𝐄𝐃𝐈𝐂𝐓𝐎𝐑 𝟓.𝟎 🔥 ༻꧂",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                ),
                color = HyperCyan,
                textAlign = TextAlign.Center
            )

            Text(
                text = "🚀 𝐖𝐄𝐋𝐂𝐎𝐌𝐄 𝐓𝐎 𝐏𝐑𝐄𝐃𝐈𝐂𝐓𝐎𝐑 𝟓.𝟎",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = NeonBlue.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.65f))
            ) {
                Text(
                    text = "💎 𝐒𝐌𝐀𝐑𝐓 𝐒𝐘𝐒𝐓𝐄𝐌 | 𝐌𝐎𝐃𝐄𝐑𝐍 𝐈𝐍𝐓𝐄𝐑𝐅𝐀𝐂𝐄",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = HyperCyan,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Neon Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, HyperCyan.copy(alpha = 0.7f), Color.Transparent)
                        )
                    )
            )

            // Highlights Container
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VoidDeep.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, GlassOutline.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    highlights.forEach { item ->
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = TextPrimary
                        )
                    }
                }
            }

            // Our Features Container
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VoidDeep.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "🔥 𝐎𝐔𝐑 𝐅𝐄𝐀𝐓𝐔𝐑𝐄𝐒",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = NeonGreen,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    features.forEach { item ->
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Neon Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, NeonBlue.copy(alpha = 0.7f), Color.Transparent)
                        )
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "💠 𝐏𝐑𝐄𝐃𝐈𝐂𝐓𝐎𝐑 𝟓.𝟎",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = HyperCyan,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "🚀 𝐒𝐌𝐀𝐑𝐓 𝐓𝐇𝐈𝐍𝐊𝐈𝐍𝐆 • 𝐒𝐌𝐀𝐑𝐓",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = NeonGreen.copy(alpha = 0.14f),
                border = BorderStroke(1.2.dp, NeonGreen.copy(alpha = 0.8f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "👑 𝐏𝐎𝐖𝐄𝐑𝐄𝐃 𝐁𝐘 𝐏𝐑𝐄𝐃𝐈𝐂𝐓𝐎𝐑 𝟓.𝟎",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = NeonGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
        }
    }
}
