package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveModal
import com.example.model.BookColor
import com.example.model.CelestialSymbol
import com.example.model.GameUiState
import com.example.model.ItemId
import com.example.model.RoomId
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.DeepTurquoise
import com.example.ui.theme.ElevatedChamber
import com.example.ui.theme.GlowTurquoise
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianPanel
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.RubyWax
import com.example.ui.theme.SlateChamber
import com.example.ui.theme.SubtleBrassBorder
import com.example.ui.theme.WarmParchment
import com.example.util.toPersianDigits
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PuzzleModalHost(
    state: GameUiState,
    onClose: () -> Unit,
    onPressBook: (BookColor) -> Unit,
    onStepChestDigit: (Int, Int) -> Unit,
    onSubmitChest: () -> Unit,
    onRotateClockHour: () -> Unit,
    onRotateClockMinute: () -> Unit,
    onMoveTelescope: (Float, Float) -> Unit,
    onRotateSundialRing: (Int) -> Unit,
    onPressVaultGem: (BookColor) -> Unit,
    onNavigateRoom: (RoomId) -> Unit
) {
    val modal = state.activeModal
    if (modal is ActiveModal.None) return

    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.puzzleErrorPulse) {
        if (state.puzzleErrorPulse > 0) {
            shake.snapTo(0f)
            repeat(3) {
                shake.animateTo(12f, tween(45))
                shake.animateTo(-12f, tween(45))
            }
            shake.animateTo(0f, tween(45))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8060912))
            .clickable(onClick = onClose)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .offset { IntOffset(shake.value.roundToInt(), 0) }
                .clickable(enabled = false) { /* absorb clicks */ },
            shape = RoundedCornerShape(24.dp),
            color = ObsidianPanel,
            border = BorderStroke(1.5.dp, AntiqueBrass.copy(alpha = 0.7f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header row with close button
                val title = when (modal) {
                    is ActiveModal.InspectItem -> modal.item.titleFa
                    ActiveModal.CluePoolInscription -> "کتیبه کف حوض"
                    ActiveModal.ClueStainedGlass -> "شیشه‌های ارسی"
                    ActiveModal.PuzzleBookshelf -> "قفسه کتاب‌های رنگی"
                    ActiveModal.PuzzleBrassChest -> "صندوق رمزدار برنجی"
                    ActiveModal.PuzzleClock -> "ساعت نیمه‌شب"
                    ActiveModal.PuzzleTelescope -> "چشمی تلسکوپ"
                    ActiveModal.PuzzleSundial -> "صفحه خورشیدی"
                    ActiveModal.PuzzleCrystalVault -> "مهر بلورین اسطرلاب"
                    ActiveModal.RoomMap -> "اتاق‌های عمارت"
                    ActiveModal.None -> ""
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = BurnishedGold
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("modal_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "بستن پنجره",
                            tint = WarmParchment,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (modal) {
                    is ActiveModal.InspectItem -> InspectItemContent(modal.item, onClose)
                    ActiveModal.CluePoolInscription -> PoolInscriptionContent(onClose)
                    ActiveModal.ClueStainedGlass -> StainedGlassClueContent(onClose)
                    ActiveModal.PuzzleBookshelf -> BookshelfPuzzleContent(
                        selected = state.bookshelfInput,
                        onPress = onPressBook
                    )
                    ActiveModal.PuzzleBrassChest -> BrassChestPuzzleContent(
                        digits = state.chestDigits,
                        onStep = onStepChestDigit,
                        onSubmit = onSubmitChest
                    )
                    ActiveModal.PuzzleClock -> ClockPuzzleContent(
                        hourStep = state.clockHourStep,
                        minuteStep = state.clockMinuteStep,
                        onRotateHour = onRotateClockHour,
                        onRotateMinute = onRotateClockMinute
                    )
                    ActiveModal.PuzzleTelescope -> TelescopePuzzleContent(
                        offsetX = state.telescopeOffsetX,
                        offsetY = state.telescopeOffsetY,
                        solved = state.telescopeSolved,
                        onMove = onMoveTelescope,
                        onClose = onClose
                    )
                    ActiveModal.PuzzleSundial -> SundialPuzzleContent(
                        rings = state.sundialRings,
                        onRotateRing = onRotateSundialRing
                    )
                    ActiveModal.PuzzleCrystalVault -> CrystalVaultPuzzleContent(
                        input = state.vaultSequenceInput,
                        onPressGem = onPressVaultGem
                    )
                    ActiveModal.RoomMap -> RoomMapContent(
                        currentRoom = state.currentRoom,
                        unlockedRooms = state.unlockedRooms,
                        onSelectRoom = onNavigateRoom
                    )
                    ActiveModal.None -> Unit
                }
            }
        }
    }
}

@Composable
private fun InspectItemContent(item: ItemId, onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(listOf(ElevatedChamber, MidnightAbyss))
            )
            .border(1.5.dp, SubtleBrassBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        ItemIconCanvas(item = item, modifier = Modifier.size(84.dp))
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = item.descriptionFa,
        style = MaterialTheme.typography.bodyLarge,
        color = WarmParchment,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(18.dp))
    MansionPrimaryButton(label = "فهمیدم", onClick = onClose, testTag = "inspect_ok_button")
}

@Composable
private fun PoolInscriptionContent(onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(listOf(DeepTurquoise, Color(0xFF0B3B3C)))
            )
            .border(1.5.dp, GlowTurquoise.copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "۳  -  ۷  -  ۱",
                style = MaterialTheme.typography.displayLarge,
                color = GlowTurquoise,
                letterSpacing = 4.sp
            )
            Text(
                text = "حک‌شده بر کاشی فیروزه‌ای کف حوض",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmParchment.copy(alpha = 0.85f)
            )
        }
    }
    Spacer(modifier = Modifier.height(14.dp))
    Text(
        text = "این عدد احتمالاً رمز یک قفل سه‌رقمی درون عمارت است.",
        style = MaterialTheme.typography.bodyMedium,
        color = MutedParchment,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(16.dp))
    MansionPrimaryButton(label = "به‌خاطر سپردم", onClick = onClose, testTag = "pool_clue_ok")
}

@Composable
private fun StainedGlassClueContent(onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        val panes = listOf(
            Triple("۱", "فیروزه", PersianTurquoise),
            Triple("۲", "کهربا", AntiqueBrass),
            Triple("۳", "یاقوت", RubyWax)
        )
        panes.forEach { (num, name, color) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(width = 72.dp, height = 112.dp)
                        .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                        .background(
                            Brush.verticalGradient(listOf(color.copy(alpha = 0.95f), color.copy(alpha = 0.35f)))
                        )
                        .border(2.dp, BurnishedGold.copy(alpha = 0.75f), RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomStart = 8.dp, bottomEnd = 8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = num,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MidnightAbyss
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = name, style = MaterialTheme.typography.labelLarge, color = WarmParchment)
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text = "نور شیشه‌های ارسی همیشه به این ترتیب می‌تابد: اول فیروزه، سپس کهربا، و در آخر یاقوت.",
        style = MaterialTheme.typography.bodyMedium,
        color = MutedParchment,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(16.dp))
    MansionPrimaryButton(label = "بستن", onClick = onClose, testTag = "glass_clue_ok")
}

@Composable
private fun BookshelfPuzzleContent(
    selected: List<BookColor>,
    onPress: (BookColor) -> Unit
) {
    Text(
        text = "سه کتاب را به ترتیب رنگ‌های شیشه ارسی فشار دهید:",
        style = MaterialTheme.typography.bodyMedium,
        color = MutedParchment,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(12.dp))

    // Progress dots
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(3) { i ->
            val filledColor = selected.getOrNull(i)?.let { bookDisplayColor(it) } ?: SlateChamber
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(filledColor)
                    .border(1.5.dp, AntiqueBrass, CircleShape)
            )
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF231810))
            .border(1.5.dp, DeepBronze, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        BookColor.entries.forEach { book ->
            val color = bookDisplayColor(book)
            val isPressed = book in selected
            Surface(
                onClick = { onPress(book) },
                modifier = Modifier
                    .width(64.dp)
                    .height(132.dp)
                    .offset(y = if (isPressed) (-8).dp else 0.dp)
                    .testTag("book_${book.name.lowercase()}"),
                shape = RoundedCornerShape(8.dp),
                color = color,
                border = BorderStroke(
                    width = if (isPressed) 2.5.dp else 1.5.dp,
                    color = if (isPressed) BurnishedGold else Color(0x66F4E9D2)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(BurnishedGold.copy(alpha = 0.7f))
                    )
                    Text(
                        text = book.labelFa,
                        style = MaterialTheme.typography.labelLarge,
                        color = MidnightAbyss,
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(BurnishedGold.copy(alpha = 0.7f))
                    )
                }
            }
        }
    }
}

@Composable
private fun BrassChestPuzzleContent(
    digits: List<Int>,
    onStep: (Int, Int) -> Unit,
    onSubmit: () -> Unit
) {
    Text(
        text = "رمز سه‌رقمی را تنظیم کنید تا قفل صندوق باز شود:",
        style = MaterialTheme.typography.bodyMedium,
        color = MutedParchment,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(16.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        digits.forEachIndexed { idx, value ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateChamber)
                    .border(1.5.dp, AntiqueBrass.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .padding(vertical = 6.dp, horizontal = 8.dp)
            ) {
                IconButton(
                    onClick = { onStep(idx, +1) },
                    modifier = Modifier.testTag("chest_inc_$idx")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "افزایش رقم",
                        tint = BurnishedGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = value.toPersianDigits(),
                    style = MaterialTheme.typography.displayMedium,
                    color = WarmParchment
                )
                IconButton(
                    onClick = { onStep(idx, -1) },
                    modifier = Modifier.testTag("chest_dec_$idx")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "کاهش رقم",
                        tint = BurnishedGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))
    MansionPrimaryButton(label = "باز کردن قفل", onClick = onSubmit, testTag = "chest_submit_button")
}

@Composable
private fun ClockPuzzleContent(
    hourStep: Int,
    minuteStep: Int,
    onRotateHour: () -> Unit,
    onRotateMinute: () -> Unit
) {
    Text(
        text = "هر دو عقربه را دقیقاً روی نیمه‌شب (۱۲:۰۰) قرار دهید:",
        style = MaterialTheme.typography.bodyMedium,
        color = MutedParchment,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(12.dp))

    Canvas(modifier = Modifier.size(210.dp)) {
        val r = size.minDimension * 0.44f
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF2B2218), Color(0xFF101521))),
            radius = r,
            center = center
        )
        drawCircle(
            brush = Brush.sweepGradient(listOf(BurnishedGold, DeepBronze, AntiqueBrass, BurnishedGold)),
            radius = r,
            center = center,
            style = Stroke(width = 10f)
        )
        for (i in 0 until 12) {
            val angle = (i * 30.0 - 90.0) * PI / 180.0
            val p1 = Offset(
                center.x + (cos(angle) * r * 0.80f).toFloat(),
                center.y + (sin(angle) * r * 0.80f).toFloat()
            )
            val p2 = Offset(
                center.x + (cos(angle) * r * 0.91f).toFloat(),
                center.y + (sin(angle) * r * 0.91f).toFloat()
            )
            drawLine(
                color = if (i == 0) GlowTurquoise else BurnishedGold,
                start = p1,
                end = p2,
                strokeWidth = if (i == 0) 7f else 3.5f,
                cap = StrokeCap.Round
            )
        }
        // Hour hand
        rotate(hourStep * 30f, pivot = center) {
            drawLine(
                color = AntiqueBrass,
                start = center,
                end = Offset(center.x, center.y - r * 0.50f),
                strokeWidth = 10f,
                cap = StrokeCap.Round
            )
        }
        // Minute hand
        rotate(minuteStep * 30f, pivot = center) {
            drawLine(
                color = if (minuteStep == 0) GlowTurquoise else WarmParchment,
                start = center,
                end = Offset(center.x, center.y - r * 0.74f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }
        drawCircle(color = BurnishedGold, radius = 10f, center = center)
    }

    Spacer(modifier = Modifier.height(10.dp))
    val hh = (if (hourStep == 0) 12 else hourStep).toString().padStart(2, '0').toPersianDigits()
    val mm = (minuteStep * 5).toString().padStart(2, '0').toPersianDigits()
    Text(
        text = "$hh:$mm",
        style = MaterialTheme.typography.headlineSmall,
        color = if (hourStep == 0 && minuteStep == 0) GlowTurquoise else BurnishedGold
    )
    Spacer(modifier = Modifier.height(14.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MansionPrimaryButton(
            label = "ساعت‌شمار",
            onClick = onRotateHour,
            modifier = Modifier.weight(1f),
            testTag = "clock_hour_btn"
        )
        MansionSecondaryButton(
            label = "دقیقه‌شمار",
            onClick = onRotateMinute,
            modifier = Modifier.weight(1f),
            testTag = "clock_minute_btn"
        )
    }
}

@Composable
private fun TelescopePuzzleContent(
    offsetX: Float,
    offsetY: Float,
    solved: Boolean,
    onMove: (Float, Float) -> Unit,
    onClose: () -> Unit
) {
    Text(
        text = if (solved) {
            "صورت فلکی آشکار شد! ترتیب نمادهای صفحه خورشیدی:"
        } else {
            "انگشت خود را روی عدسی بکشید تا هلال ماه و ستاره در مرکز قرار بگیرند:"
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MutedParchment,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(12.dp))

    Box(
        modifier = Modifier
            .size(220.dp)
            .clip(CircleShape)
            .background(Color(0xFF071022))
            .border(3.dp, AntiqueBrass, CircleShape)
            .pointerInput(solved) {
                if (!solved) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onMove(dragAmount.x / 360f, dragAmount.y / 360f)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val target = Offset(
                center.x + offsetX * size.width,
                center.y + offsetY * size.height
            )
            // Star field
            val stars = listOf(
                0.2f to 0.3f, 0.78f to 0.24f, 0.25f to 0.75f,
                0.8f to 0.72f, 0.62f to 0.16f, 0.14f to 0.52f
            )
            stars.forEach { (sx, sy) ->
                drawCircle(
                    color = WarmParchment.copy(alpha = 0.55f),
                    radius = 2.5f,
                    center = Offset(
                        ((sx + offsetX * 0.5f) % 1f) * size.width,
                        ((sy + offsetY * 0.5f) % 1f) * size.height
                    )
                )
            }
            // Glowing target beacon (crescent moon + star)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(GlowTurquoise.copy(alpha = 0.65f), Color.Transparent),
                    center = target,
                    radius = 52f
                ),
                radius = 52f,
                center = target
            )
            drawCircle(color = BurnishedGold, radius = 14f, center = target)
            // Reticle crosshair
            val retColor = if (solved) GlowTurquoise else AntiqueBrass.copy(alpha = 0.65f)
            drawCircle(color = retColor, radius = 34f, center = center, style = Stroke(2f))
            drawLine(retColor, Offset(center.x - 50f, center.y), Offset(center.x + 50f, center.y), 1.5f)
            drawLine(retColor, Offset(center.x, center.y - 50f), Offset(center.x, center.y + 50f), 1.5f)
        }
    }

    Spacer(modifier = Modifier.height(14.dp))
    if (solved) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SlateChamber)
                .border(1.dp, GlowTurquoise.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(CelestialSymbol.MOON, CelestialSymbol.STAR, CelestialSymbol.SUN).forEachIndexed { idx, sym ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CelestialSymbolCanvas(symbol = sym, tint = GlowTurquoise, modifier = Modifier.size(34.dp))
                    Text(
                        text = "${(idx + 1).toPersianDigits()}. ${sym.labelFa}",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmParchment
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        MansionPrimaryButton(label = "به‌خاطر سپردم", onClick = onClose, testTag = "telescope_done_btn")
    } else {
        Text(
            text = "راهنما: نقطه طلایی را به وسط ضربدر بیاورید",
            style = MaterialTheme.typography.labelLarge,
            color = AntiqueBrass
        )
    }
}

@Composable
private fun SundialPuzzleContent(
    rings: List<Int>,
    onRotateRing: (Int) -> Unit
) {
    Text(
        text = "هر حلقه را لمس کنید تا نمادها به ترتیب درست قرار بگیرند:",
        style = MaterialTheme.typography.bodyMedium,
        color = MutedParchment,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(14.dp))

    val ringLabels = listOf("حلقه اول", "حلقه دوم", "حلقه سوم")
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rings.forEachIndexed { idx, symIndex ->
            val symbol = CelestialSymbol.entries[symIndex]
            Surface(
                onClick = { onRotateRing(idx) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sundial_ring_$idx"),
                shape = RoundedCornerShape(16.dp),
                color = SlateChamber,
                border = BorderStroke(1.5.dp, AntiqueBrass.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = ringLabels[idx],
                        style = MaterialTheme.typography.titleMedium,
                        color = MutedParchment
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = symbol.labelFa,
                            style = MaterialTheme.typography.titleLarge,
                            color = BurnishedGold
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        CelestialSymbolCanvas(
                            symbol = symbol,
                            tint = GlowTurquoise,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrystalVaultPuzzleContent(
    input: List<BookColor>,
    onPressGem: (BookColor) -> Unit
) {
    Text(
        text = "سه نگین را به همان ترتیب نور پنجره ارسی بیدار کنید:",
        style = MaterialTheme.typography.bodyMedium,
        color = MutedParchment,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(14.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(3) { i ->
            val c = input.getOrNull(i)?.let { bookDisplayColor(it) } ?: SlateChamber
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(c)
                    .border(1.5.dp, BurnishedGold, CircleShape)
            )
        }
    }
    Spacer(modifier = Modifier.height(20.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        listOf(BookColor.AMBER, BookColor.RUBY, BookColor.TURQUOISE).forEach { gem ->
            val color = bookDisplayColor(gem)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    onClick = { onPressGem(gem) },
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("vault_gem_${gem.name.lowercase()}"),
                    shape = CircleShape,
                    color = color.copy(alpha = 0.25f),
                    border = BorderStroke(2.5.dp, color)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(listOf(Color.White.copy(alpha = 0.7f), color))
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = gem.labelFa, style = MaterialTheme.typography.labelLarge, color = WarmParchment)
            }
        }
    }
}

@Composable
private fun RoomMapContent(
    currentRoom: RoomId,
    unlockedRooms: Set<RoomId>,
    onSelectRoom: (RoomId) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RoomId.entries.forEach { room ->
            val unlocked = room in unlockedRooms
            val active = room == currentRoom
            Surface(
                onClick = { if (unlocked) onSelectRoom(room) },
                enabled = unlocked,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("room_map_${room.name.lowercase()}"),
                shape = RoundedCornerShape(16.dp),
                color = if (active) ElevatedChamber else SlateChamber,
                border = BorderStroke(
                    width = if (active) 2.dp else 1.dp,
                    color = when {
                        active -> BurnishedGold
                        unlocked -> SubtleBrassBorder
                        else -> Color(0x33FFFFFF)
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = room.titleFa,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (unlocked) WarmParchment else MutedParchment.copy(alpha = 0.5f)
                        )
                        Text(
                            text = if (unlocked) room.subtitleFa else "هنوز قفل است",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedParchment.copy(alpha = if (unlocked) 0.8f else 0.45f)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = when {
                            active -> Icons.Rounded.CheckCircle
                            unlocked -> Icons.Rounded.LockOpen
                            else -> Icons.Rounded.Lock
                        },
                        contentDescription = null,
                        tint = when {
                            active -> GlowTurquoise
                            unlocked -> AntiqueBrass
                            else -> MutedParchment.copy(alpha = 0.4f)
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

private fun bookDisplayColor(color: BookColor): Color = when (color) {
    BookColor.TURQUOISE -> PersianTurquoise
    BookColor.AMBER -> AntiqueBrass
    BookColor.RUBY -> RubyWax
    BookColor.SAPPHIRE -> Color(0xFF476DC4)
}

@Composable
fun MansionPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AntiqueBrass,
            contentColor = MidnightAbyss
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun MansionSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ElevatedChamber,
            contentColor = WarmParchment
        ),
        border = BorderStroke(1.dp, SubtleBrassBorder)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
