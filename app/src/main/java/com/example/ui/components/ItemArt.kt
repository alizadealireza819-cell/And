package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.CelestialSymbol
import com.example.model.ItemId
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.DeepTurquoise
import com.example.ui.theme.GlowTurquoise
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.RubyWax
import com.example.ui.theme.WarmParchment
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ItemIconCanvas(
    item: ItemId,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (item) {
            ItemId.MATCHES -> drawMatches()
            ItemId.BRASS_KEY -> drawBrassKey()
            ItemId.OLD_NOTE -> drawOldNote()
            ItemId.SILVER_LENS -> drawSilverLens()
            ItemId.BRASS_GEAR -> drawBrassGear()
            ItemId.CLOCK_LEVER -> drawClockLever()
            ItemId.STAR_KEY -> drawStarKey()
            ItemId.TURQUOISE_JEWEL -> drawTurquoiseJewel()
        }
    }
}

private fun DrawScope.drawMatches() {
    val w = size.width
    val h = size.height
    // Matchbox body
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(DeepBronze, Color(0xFF4A3114))),
        topLeft = Offset(w * 0.16f, h * 0.34f),
        size = Size(w * 0.56f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    // Matchbox strike strip
    drawRect(
        color = RubyWax,
        topLeft = Offset(w * 0.18f, h * 0.42f),
        size = Size(w * 0.52f, h * 0.34f)
    )
    // Matchstick sticking out
    drawLine(
        color = WarmParchment,
        start = Offset(w * 0.62f, h * 0.55f),
        end = Offset(w * 0.78f, h * 0.18f),
        strokeWidth = w * 0.07f,
        cap = StrokeCap.Round
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(BurnishedGold, RubyWax)),
        radius = w * 0.09f,
        center = Offset(w * 0.79f, h * 0.18f)
    )
    // Flame emblem on box
    drawCircle(
        color = BurnishedGold.copy(alpha = 0.85f),
        radius = w * 0.09f,
        center = Offset(w * 0.44f, h * 0.59f)
    )
}

private fun DrawScope.drawBrassKey() {
    val w = size.width
    val h = size.height
    rotate(-35f, pivot = center) {
        // Shaft
        drawLine(
            brush = Brush.verticalGradient(listOf(BurnishedGold, DeepBronze)),
            start = Offset(w * 0.50f, h * 0.32f),
            end = Offset(w * 0.50f, h * 0.86f),
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Round
        )
        // Teeth
        drawRect(
            color = AntiqueBrass,
            topLeft = Offset(w * 0.50f, h * 0.68f),
            size = Size(w * 0.19f, h * 0.07f)
        )
        drawRect(
            color = BurnishedGold,
            topLeft = Offset(w * 0.50f, h * 0.78f),
            size = Size(w * 0.14f, h * 0.06f)
        )
        // Ornate bow
        drawCircle(
            color = AntiqueBrass,
            radius = w * 0.18f,
            center = Offset(w * 0.50f, h * 0.25f),
            style = Stroke(width = w * 0.09f)
        )
        drawCircle(
            color = GlowTurquoise,
            radius = w * 0.06f,
            center = Offset(w * 0.50f, h * 0.25f)
        )
    }
}

private fun DrawScope.drawOldNote() {
    val w = size.width
    val h = size.height
    rotate(-6f, pivot = center) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(WarmParchment, Color(0xFFD9C7A3))),
            topLeft = Offset(w * 0.18f, h * 0.14f),
            size = Size(w * 0.64f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        // Text lines
        for (i in 0..3) {
            val y = h * (0.30f + i * 0.11f)
            drawLine(
                color = DeepBronze.copy(alpha = 0.7f),
                start = Offset(w * 0.28f, y),
                end = Offset(w * (if (i == 3) 0.56f else 0.72f), y),
                strokeWidth = h * 0.035f,
                cap = StrokeCap.Round
            )
        }
        // Wax seal
        drawCircle(
            color = DeepCrimson,
            radius = w * 0.12f,
            center = Offset(w * 0.66f, h * 0.71f)
        )
        drawCircle(
            color = RubyWax,
            radius = w * 0.08f,
            center = Offset(w * 0.66f, h * 0.71f)
        )
    }
}

private fun DrawScope.drawSilverLens() {
    val w = size.width
    val h = size.height
    // Outer brass rim
    drawCircle(
        brush = Brush.radialGradient(
            listOf(GlowTurquoise.copy(alpha = 0.45f), Color(0xFF7FAEC8).copy(alpha = 0.65f)),
            center = Offset(w * 0.44f, h * 0.44f),
            radius = w * 0.34f
        ),
        radius = w * 0.31f,
        center = center
    )
    drawCircle(
        brush = Brush.sweepGradient(listOf(Color(0xFFDDE7F0), AntiqueBrass, Color(0xFFB5C7D8), Color(0xFFDDE7F0))),
        radius = w * 0.33f,
        center = center,
        style = Stroke(width = w * 0.09f)
    )
    // Specular highlight arc
    drawArc(
        color = Color.White.copy(alpha = 0.85f),
        startAngle = 200f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(w * 0.27f, h * 0.27f),
        size = Size(w * 0.46f, h * 0.46f),
        style = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawBrassGear() {
    val w = size.width
    val h = size.height
    val teeth = 8
    val outer = w * 0.42f
    val inner = w * 0.31f
    val path = Path()
    for (i in 0 until teeth * 2) {
        val angle = (i * PI / teeth)
        val r = if (i % 2 == 0) outer else inner
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(
        path = path,
        brush = Brush.radialGradient(listOf(BurnishedGold, AntiqueBrass, DeepBronze))
    )
    drawCircle(
        color = Color(0xFF141B29),
        radius = w * 0.14f,
        center = center
    )
    drawCircle(
        color = BurnishedGold,
        radius = w * 0.14f,
        center = center,
        style = Stroke(width = w * 0.045f)
    )
}

private fun DrawScope.drawClockLever() {
    val w = size.width
    val h = size.height
    // Hour hand
    rotate(-35f, pivot = Offset(w * 0.50f, h * 0.62f)) {
        drawLine(
            color = AntiqueBrass,
            start = Offset(w * 0.50f, h * 0.66f),
            end = Offset(w * 0.50f, h * 0.24f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
    }
    // Minute hand
    rotate(45f, pivot = Offset(w * 0.50f, h * 0.62f)) {
        drawLine(
            color = BurnishedGold,
            start = Offset(w * 0.50f, h * 0.66f),
            end = Offset(w * 0.50f, h * 0.14f),
            strokeWidth = w * 0.065f,
            cap = StrokeCap.Round
        )
    }
    // Center pin
    drawCircle(
        color = DeepBronze,
        radius = w * 0.12f,
        center = Offset(w * 0.50f, h * 0.62f)
    )
    drawCircle(
        color = GlowTurquoise,
        radius = w * 0.055f,
        center = Offset(w * 0.50f, h * 0.62f)
    )
}

private fun DrawScope.drawStarKey() {
    val w = size.width
    val h = size.height
    rotate(-30f, pivot = center) {
        // Luminous shaft
        drawLine(
            brush = Brush.verticalGradient(listOf(GlowTurquoise, BurnishedGold)),
            start = Offset(w * 0.50f, h * 0.36f),
            end = Offset(w * 0.50f, h * 0.88f),
            strokeWidth = w * 0.095f,
            cap = StrokeCap.Round
        )
        // Teeth
        drawRect(
            color = GlowTurquoise,
            topLeft = Offset(w * 0.50f, h * 0.72f),
            size = Size(w * 0.18f, h * 0.06f)
        )
        drawRect(
            color = BurnishedGold,
            topLeft = Offset(w * 0.50f, h * 0.81f),
            size = Size(w * 0.13f, h * 0.055f)
        )
        // 8-point star head
        drawStarPolygon(
            center = Offset(w * 0.50f, h * 0.26f),
            outerRadius = w * 0.22f,
            innerRadius = w * 0.10f,
            points = 8,
            color = BurnishedGold
        )
        drawCircle(
            color = GlowTurquoise,
            radius = w * 0.07f,
            center = Offset(w * 0.50f, h * 0.26f)
        )
    }
}

private fun DrawScope.drawTurquoiseJewel() {
    val w = size.width
    val h = size.height
    // Outer halo
    drawCircle(
        brush = Brush.radialGradient(
            listOf(GlowTurquoise.copy(alpha = 0.65f), Color.Transparent),
            center = center,
            radius = w * 0.50f
        ),
        radius = w * 0.50f,
        center = center
    )
    // Diamond facet gem
    val diamond = Path().apply {
        moveTo(w * 0.50f, h * 0.10f)
        lineTo(w * 0.84f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.90f)
        lineTo(w * 0.16f, h * 0.50f)
        close()
    }
    drawPath(
        path = diamond,
        brush = Brush.linearGradient(listOf(GlowTurquoise, PersianTurquoise, DeepTurquoise))
    )
    drawPath(
        path = diamond,
        color = BurnishedGold,
        style = Stroke(width = w * 0.055f)
    )
    val facet = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.68f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.56f)
        lineTo(w * 0.32f, h * 0.50f)
        close()
    }
    drawPath(path = facet, color = Color.White.copy(alpha = 0.45f))
}

@Composable
fun CelestialSymbolCanvas(
    symbol: CelestialSymbol,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = minOf(w, h) * 0.38f
        when (symbol) {
            CelestialSymbol.MOON -> {
                drawCircle(color = tint, radius = r, center = center)
                drawCircle(
                    color = Color(0xFF131B2C),
                    radius = r * 0.82f,
                    center = Offset(center.x + r * 0.38f, center.y - r * 0.12f)
                )
            }
            CelestialSymbol.STAR -> {
                drawStarPolygon(
                    center = center,
                    outerRadius = r * 1.15f,
                    innerRadius = r * 0.45f,
                    points = 5,
                    color = tint
                )
            }
            CelestialSymbol.SUN -> {
                drawCircle(color = tint, radius = r * 0.56f, center = center)
                for (i in 0 until 8) {
                    val angle = (i * PI / 4.0)
                    val s = Offset(
                        center.x + (cos(angle) * r * 0.72f).toFloat(),
                        center.y + (sin(angle) * r * 0.72f).toFloat()
                    )
                    val e = Offset(
                        center.x + (cos(angle) * r * 1.15f).toFloat(),
                        center.y + (sin(angle) * r * 1.15f).toFloat()
                    )
                    drawLine(tint, s, e, strokeWidth = r * 0.16f, cap = StrokeCap.Round)
                }
            }
            CelestialSymbol.COMET -> {
                drawCircle(
                    color = tint,
                    radius = r * 0.36f,
                    center = Offset(w * 0.66f, h * 0.34f)
                )
                val tail = Path().apply {
                    moveTo(w * 0.60f, h * 0.30f)
                    lineTo(w * 0.16f, h * 0.82f)
                    lineTo(w * 0.68f, h * 0.44f)
                    close()
                }
                drawPath(
                    path = tail,
                    brush = Brush.linearGradient(
                        listOf(tint.copy(alpha = 0.85f), Color.Transparent),
                        start = Offset(w * 0.66f, h * 0.34f),
                        end = Offset(w * 0.16f, h * 0.82f)
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawStarPolygon(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    points: Int,
    color: Color
) {
    val path = Path()
    val total = points * 2
    for (i in 0 until total) {
        val angle = (i * PI / points) - PI / 2.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
