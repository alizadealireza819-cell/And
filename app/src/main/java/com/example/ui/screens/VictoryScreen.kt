package com.example.ui.screens

import androidx.compose.animation.core.EaseInOutSine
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ItemId
import com.example.ui.components.AmbientFirefliesOverlay
import com.example.ui.components.ItemIconCanvas
import com.example.ui.components.MansionPrimaryButton
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepTurquoise
import com.example.ui.theme.GlowTurquoise
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianPanel
import com.example.ui.theme.SubtleBrassBorder
import com.example.ui.theme.WarmParchment
import com.example.util.formatElapsedTimeFa
import com.example.util.toPersianDigits

@Composable
fun VictoryScreen(
    elapsedSeconds: Int,
    hintsUsed: Int,
    discoveryCount: Int,
    onPlayAgain: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "jewel_glow")
    val scale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jewel_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A242D), MidnightAbyss, Color(0xFF090F1B))
                )
            )
    ) {
        AmbientFirefliesOverlay(count = 36)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(168.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(GlowTurquoise.copy(alpha = 0.35f), DeepTurquoise.copy(alpha = 0.2f), Color.Transparent)
                        )
                    )
                    .border(2.dp, AntiqueBrass.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                ItemIconCanvas(item = ItemId.TURQUOISE_JEWEL, modifier = Modifier.size(116.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(id = R.string.victory_title),
                style = MaterialTheme.typography.displayMedium,
                color = BurnishedGold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(id = R.string.victory_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = WarmParchment.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 380.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Completion stats card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp),
                shape = RoundedCornerShape(20.dp),
                color = ObsidianPanel,
                border = BorderStroke(1.2.dp, SubtleBrassBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatColumn(
                        label = stringResource(id = R.string.stat_time),
                        value = formatElapsedTimeFa(elapsedSeconds)
                    )
                    StatColumn(
                        label = stringResource(id = R.string.stat_discoveries),
                        value = discoveryCount.toPersianDigits()
                    )
                    StatColumn(
                        label = stringResource(id = R.string.stat_hints),
                        value = hintsUsed.toPersianDigits()
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            MansionPrimaryButton(
                label = stringResource(id = R.string.btn_play_again),
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp)
                    .height(54.dp),
                testTag = "play_again_button"
            )
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = GlowTurquoise
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MutedParchment
        )
    }
}
