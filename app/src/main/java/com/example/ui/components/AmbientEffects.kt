package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.TapRipple
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.GlowTurquoise
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class DustMote(
    val xSeed: Float,
    val ySeed: Float,
    val speed: Float,
    val radius: Float,
    val phase: Float,
    val isTurquoise: Boolean
)

@Composable
fun AmbientFirefliesOverlay(
    modifier: Modifier = Modifier,
    count: Int = 22
) {
    val motes = remember(count) {
        val rng = Random(713)
        List(count) {
            DustMote(
                xSeed = rng.nextFloat(),
                ySeed = rng.nextFloat(),
                speed = 0.04f + rng.nextFloat() * 0.08f,
                radius = 1.8f + rng.nextFloat() * 3.0f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                isTurquoise = rng.nextFloat() > 0.65f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "ambient_motes")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mote_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        for (m in motes) {
            val angle = progress * 2f * PI.toFloat() + m.phase
            val cx = ((m.xSeed + sin(angle) * 0.03f) * size.width).coerceIn(0f, size.width)
            val cy = (((m.ySeed - progress * m.speed * 2.5f) % 1f + 1f) % 1f) * size.height
            val alpha = (0.25f + 0.55f * ((sin(angle * 2f) + 1f) / 2f)).coerceIn(0.15f, 0.85f)
            val baseColor = if (m.isTurquoise) GlowTurquoise else BurnishedGold

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(baseColor.copy(alpha = alpha * 0.65f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = m.radius * 4.5f
                ),
                radius = m.radius * 4.5f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = baseColor.copy(alpha = alpha),
                radius = m.radius,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
fun LanternGlowOverlay(
    isLit: Boolean,
    xFraction: Float,
    yFraction: Float,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "lantern_flicker")
    val flicker by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flicker"
    )

    if (!isLit) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width * xFraction, size.height * yFraction)
        val radius = size.width * 0.62f * flicker
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xBBFFD175),
                    Color(0x55E0A13B),
                    Color(0x18E0902B),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
        // Bright lantern flame core
        drawCircle(
            color = Color(0xFFFFF4C2),
            radius = size.width * 0.018f * flicker,
            center = center
        )
    }
}

@Composable
fun TapRippleRing(
    ripple: TapRipple,
    modifier: Modifier = Modifier
) {
    val anim = remember(ripple.id) { Animatable(0f) }
    LaunchedEffect(ripple.id) {
        anim.animateTo(1f, animationSpec = tween(durationMillis = 680))
    }
    val progress = anim.value
    val color = if (ripple.isSuccess) GlowTurquoise else AntiqueBrass

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width * ripple.xFraction, size.height * ripple.yFraction)
        val radius = 14f + progress * 90f
        drawCircle(
            color = color.copy(alpha = (1f - progress) * 0.85f),
            radius = radius,
            center = center,
            style = Stroke(width = 3.5f * (1f - progress * 0.5f))
        )
        if (ripple.isSuccess) {
            drawCircle(
                color = BurnishedGold.copy(alpha = (1f - progress) * 0.55f),
                radius = radius * 0.62f,
                center = center,
                style = Stroke(width = 2f)
            )
        }
    }
}
