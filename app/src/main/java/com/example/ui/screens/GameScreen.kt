package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameDefinitions
import com.example.model.ActiveModal
import com.example.model.BookColor
import com.example.model.GameUiState
import com.example.model.HotspotDef
import com.example.model.HotspotId
import com.example.model.ItemId
import com.example.model.RoomId
import com.example.ui.components.AmbientFirefliesOverlay
import com.example.ui.components.ItemIconCanvas
import com.example.ui.components.LanternGlowOverlay
import com.example.ui.components.PuzzleModalHost
import com.example.ui.components.TapRippleRing
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ElevatedChamber
import com.example.ui.theme.GlowTurquoise
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianPanel
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SlateChamber
import com.example.ui.theme.SubtleBrassBorder
import com.example.ui.theme.SubtleGlassOverlay
import com.example.ui.theme.WarmParchment
import com.example.util.formatElapsedTimeFa
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    state: GameUiState,
    onEmptySceneTap: (Float, Float) -> Unit,
    onHotspotTap: (HotspotId) -> Unit,
    onInventoryItemClick: (ItemId) -> Unit,
    onInspectItem: (ItemId) -> Unit,
    onToggleSound: () -> Unit,
    onToggleMarkers: () -> Unit,
    onHintClick: () -> Unit,
    onOpenRoomMap: () -> Unit,
    onCloseModal: () -> Unit,
    onNavigateRoom: (RoomId) -> Unit,
    onPressBook: (BookColor) -> Unit,
    onStepChestDigit: (Int, Int) -> Unit,
    onSubmitChest: () -> Unit,
    onRotateClockHour: () -> Unit,
    onRotateClockMinute: () -> Unit,
    onMoveTelescope: (Float, Float) -> Unit,
    onRotateSundialRing: (Int) -> Unit,
    onPressVaultGem: (BookColor) -> Unit
) {
    BackHandler(enabled = state.activeModal !is ActiveModal.None) {
        onCloseModal()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightAbyss)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // 1. Minimal Floating Top HUD Bar
            TopGameHud(
                room = state.currentRoom,
                elapsedSeconds = state.elapsedSeconds,
                soundEnabled = state.soundEnabled,
                showMarkers = state.showHotspotMarkers,
                unlockedCount = state.unlockedRooms.size,
                onToggleSound = onToggleSound,
                onToggleMarkers = onToggleMarkers,
                onHintClick = onHintClick,
                onOpenRoomMap = onOpenRoomMap
            )

            // 2. Main Interactive 3:4 Room Stage (guarantees pixel-exact hotspot alignment)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(MidnightAbyss, Color(0xFF0E1626), MidnightAbyss)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = state.currentRoom,
                    animationSpec = tween(durationMillis = 520),
                    label = "room_crossfade"
                ) { room ->
                    RoomViewport(
                        room = room,
                        state = state,
                        onEmptySceneTap = onEmptySceneTap,
                        onHotspotTap = onHotspotTap
                    )
                }

                // Quick room-switch floating pill for unlocked neighboring rooms
                if (state.unlockedRooms.size > 1) {
                    RoomQuickSwitchOverlay(
                        currentRoom = state.currentRoom,
                        unlockedRooms = state.unlockedRooms,
                        onNavigateRoom = onNavigateRoom,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                    )
                }
            }

            // 3. Narrative Feedback Banner
            NarrativeBanner(
                text = state.narrativeText,
                isPositive = state.narrativeTonePositive,
                selectedItem = state.selectedItem,
                onInspectSelected = { item -> onInspectItem(item) }
            )

            // 4. Diegetic Bottom Inventory Tray
            InventoryBar(
                items = state.inventory,
                selectedItem = state.selectedItem,
                onItemClick = onInventoryItemClick
            )
        }

        // Subtle flash on room transition
        AnimatedVisibility(
            visible = state.roomTransitionFlash,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(260))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x55060912))
            )
        }

        // Interactive Close-Up Puzzle Modals
        PuzzleModalHost(
            state = state,
            onClose = onCloseModal,
            onPressBook = onPressBook,
            onStepChestDigit = onStepChestDigit,
            onSubmitChest = onSubmitChest,
            onRotateClockHour = onRotateClockHour,
            onRotateClockMinute = onRotateClockMinute,
            onMoveTelescope = onMoveTelescope,
            onRotateSundialRing = onRotateSundialRing,
            onPressVaultGem = onPressVaultGem,
            onNavigateRoom = onNavigateRoom
        )
    }
}

@Composable
private fun TopGameHud(
    room: RoomId,
    elapsedSeconds: Int,
    soundEnabled: Boolean,
    showMarkers: Boolean,
    unlockedCount: Int,
    onToggleSound: () -> Unit,
    onToggleMarkers: () -> Unit,
    onHintClick: () -> Unit,
    onOpenRoomMap: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = SubtleGlassOverlay,
        border = BorderStroke(1.dp, SubtleBrassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                Text(
                    text = room.titleFa,
                    style = MaterialTheme.typography.headlineSmall,
                    color = BurnishedGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatElapsedTimeFa(elapsedSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedParchment
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onHintClick,
                    modifier = Modifier.testTag("hud_hint_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = stringResource(R.string.cd_hint_button),
                        tint = BurnishedGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onToggleMarkers,
                    modifier = Modifier.testTag("hud_markers_button")
                ) {
                    Icon(
                        imageVector = if (showMarkers) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = stringResource(R.string.cd_hotspot_toggle),
                        tint = if (showMarkers) GlowTurquoise else MutedParchment,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onOpenRoomMap,
                    modifier = Modifier.testTag("hud_map_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = stringResource(R.string.cd_room_map),
                            tint = if (unlockedCount > 1) PersianTurquoise else AntiqueBrass,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("hud_sound_button")
                ) {
                    Icon(
                        imageVector = if (soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        tint = if (soundEnabled) WarmParchment else MutedParchment.copy(alpha = 0.5f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomViewport(
    room: RoomId,
    state: GameUiState,
    onEmptySceneTap: (Float, Float) -> Unit,
    onHotspotTap: (HotspotId) -> Unit
) {
    val hotspots = GameDefinitions.hotspotsForRoom(room)
    val density = LocalDensity.current

    val pulseTransition = rememberInfiniteTransition(label = "hotspot_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_val"
    )

    // Wrap room stage in LTR so xFraction offsets match image left-to-right pixel coordinates
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        val frameWidth = maxWidth
        val frameHeight = maxHeight
        val targetRatio = 3f / 4f
        val useWidthLimited = (frameWidth / frameHeight) < targetRatio

        Box(
            modifier = Modifier
                .then(
                    if (useWidthLimited) Modifier.fillMaxWidth() else Modifier.fillMaxSize()
                )
                .aspectRatio(targetRatio, matchHeightConstraintsFirst = !useWidthLimited)
                .clip(RoundedCornerShape(18.dp))
                .border(1.5.dp, SubtleBrassBorder, RoundedCornerShape(18.dp))
                .pointerInput(room) {
                    detectTapGestures { offset ->
                        val xf = (offset.x / size.width).coerceIn(0f, 1f)
                        val yf = (offset.y / size.height).coerceIn(0f, 1f)
                        // Check nearest hotspot generously so taps never feel finicky
                        val hit = hotspots.minByOrNull { h ->
                            val dx = xf - h.xFraction
                            val dy = yf - h.yFraction
                            dx * dx + dy * dy
                        }?.takeIf { h ->
                            val dx = xf - h.xFraction
                            val dy = yf - h.yFraction
                            (dx * dx + dy * dy) <= (h.radiusFraction * h.radiusFraction * 1.15f)
                        }
                        if (hit != null) {
                            onHotspotTap(hit.id)
                        } else {
                            onEmptySceneTap(xf, yf)
                        }
                    }
                }
        ) {
            // 1. Hand-painted Room Illustration
            Image(
                painter = painterResource(id = room.imageRes),
                contentDescription = stringResource(id = R.string.cd_room_scene),
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Dynamic room lighting atmosphere (e.g. unlit vs lit courtyard lantern!)
            if (room == RoomId.COURTYARD) {
                if (!state.lanternLit) {
                    // Moody dark veil until lantern is lit
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x4D060A14))
                    )
                } else {
                    LanternGlowOverlay(
                        isLit = true,
                        xFraction = 0.115f,
                        yFraction = 0.49f
                    )
                }
            }

            // 3. Ambient dust motes / fireflies
            AmbientFirefliesOverlay(count = 16)

            // 4. Hotspot Glints & Labels (aligned exactly over illustrated objects)
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val wPx = with(density) { maxWidth.toPx() }
                val hPx = with(density) { maxHeight.toPx() }

                hotspots.forEach { def ->
                    val isHinted = state.hintedHotspot == def.id
                    val completed = isHotspotCompleted(def.id, state)
                    if (state.showHotspotMarkers || isHinted) {
                        HotspotMarker(
                            def = def,
                            centerX = (def.xFraction * wPx).roundToInt(),
                            centerY = (def.yFraction * hPx).roundToInt(),
                            pulse = pulse,
                            isHinted = isHinted,
                            isCompleted = completed,
                            showLabel = state.showHotspotMarkers || isHinted
                        )
                    }
                }
            }

            // 5. Tactile Tap Ripples
            state.tapRipples.forEach { ripple ->
                TapRippleRing(ripple = ripple)
            }

            // 6. Floating Discovery Callout Pill
            state.floatingCallout?.let { callout ->
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val wPx = with(density) { maxWidth.toPx() }
                    val hPx = with(density) { maxHeight.toPx() }
                    Surface(
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (callout.xFraction * wPx - with(density) { 64.dp.toPx() })
                                    .roundToInt()
                                    .coerceIn(12, (wPx - with(density) { 140.dp.toPx() }).roundToInt().coerceAtLeast(12)),
                                y = (callout.yFraction * hPx)
                                    .roundToInt()
                                    .coerceAtLeast(16)
                            )
                        },
                        shape = RoundedCornerShape(50.dp),
                        color = if (callout.isPositive) Color(0xEE103A3B) else ObsidianPanel,
                        border = BorderStroke(1.dp, if (callout.isPositive) GlowTurquoise else AntiqueBrass)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = GlowTurquoise,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = callout.text,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmParchment
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun HotspotMarker(
    def: HotspotDef,
    centerX: Int,
    centerY: Int,
    pulse: Float,
    isHinted: Boolean,
    isCompleted: Boolean,
    showLabel: Boolean
) {
    val density = LocalDensity.current
    val ringSize = if (isHinted) 54.dp else 36.dp
    val halfRingPx = with(density) { (ringSize / 2).roundToPx() }
    val glowColor = when {
        isHinted -> GlowTurquoise
        isCompleted -> Color(0x882EC4B6)
        else -> BurnishedGold
    }

    // Breathing ring centered directly on the illustrated prop
    Box(
        modifier = Modifier
            .offset { IntOffset(centerX - halfRingPx, centerY - halfRingPx) }
            .size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension * (0.28f + 0.14f * pulse)
            drawCircle(
                color = glowColor.copy(alpha = if (isHinted) 0.35f else 0.16f),
                radius = r * 1.35f
            )
            drawCircle(
                color = glowColor.copy(alpha = if (isHinted) 0.95f else 0.55f + 0.25f * pulse),
                radius = r,
                style = Stroke(width = if (isHinted) 3.5f else 2f)
            )
            drawCircle(
                color = if (isHinted) Color.White else glowColor,
                radius = if (isHinted) 5.5f else 3.5f
            )
        }
    }

    // Compact diegetic tag tucked right beneath the glint
    if (showLabel) {
        val labelYOffset = with(density) { 18.dp.roundToPx() }
        val approxHalfWidth = with(density) { 42.dp.roundToPx() }
        Box(
            modifier = Modifier.offset {
                IntOffset(
                    x = (centerX - approxHalfWidth).coerceAtLeast(8),
                    y = centerY + labelYOffset
                )
            }
        ) {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = Color(0xB80B101B),
                border = BorderStroke(
                    width = if (isHinted) 1.5.dp else 0.75.dp,
                    color = if (isHinted) GlowTurquoise else SubtleBrassBorder
                ),
                modifier = Modifier.alpha(if (isCompleted && !isHinted) 0.6f else 0.95f)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = def.labelFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isHinted) GlowTurquoise else WarmParchment,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun isHotspotCompleted(id: HotspotId, s: GameUiState): Boolean = when (id) {
    HotspotId.COURTYARD_POT -> s.matchesFound
    HotspotId.COURTYARD_LANTERN -> s.lanternLit
    HotspotId.COURTYARD_POOL -> s.courtyardKeyFound
    HotspotId.COURTYARD_DOOR -> s.courtyardDoorUnlocked
    HotspotId.HALL_DESK -> s.deskSearched
    HotspotId.HALL_BOOKSHELF -> s.bookshelfSolved
    HotspotId.HALL_CHEST -> s.chestSolved
    HotspotId.HALL_CLOCK -> s.clockSolved
    HotspotId.OBS_TELESCOPE -> s.telescopeSolved
    HotspotId.OBS_SUNDIAL -> s.sundialSolved
    HotspotId.OBS_ASTROLABE -> s.vaultSolved
    else -> false
}

@Composable
private fun RoomQuickSwitchOverlay(
    currentRoom: RoomId,
    unlockedRooms: Set<RoomId>,
    onNavigateRoom: (RoomId) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        color = Color(0xCC0D1422),
        border = BorderStroke(1.dp, SubtleBrassBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            RoomId.entries.filter { it in unlockedRooms }.forEach { room ->
                val active = room == currentRoom
                Surface(
                    onClick = { onNavigateRoom(room) },
                    shape = RoundedCornerShape(50.dp),
                    color = if (active) AntiqueBrass else Color.Transparent,
                    modifier = Modifier.testTag("quick_room_${room.name.lowercase()}")
                ) {
                    Text(
                        text = when (room) {
                            RoomId.COURTYARD -> "حیاط"
                            RoomId.HALL -> "تالار"
                            RoomId.OBSERVATORY -> "رصدخانه"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) MidnightAbyss else WarmParchment,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NarrativeBanner(
    text: String,
    isPositive: Boolean,
    selectedItem: ItemId?,
    onInspectSelected: (ItemId) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (isPositive) Color(0xDD112D32) else Color(0xDD141C2D),
        border = BorderStroke(
            width = 1.dp,
            color = if (isPositive) GlowTurquoise.copy(alpha = 0.65f) else SubtleBrassBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = text,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically { it / 3 }) togetherWith
                            (fadeOut(tween(150)) + slideOutVertically { -it / 4 })
                    },
                    label = "narrative_text"
                ) { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isPositive) GlowTurquoise.copy(alpha = 0.95f) else WarmParchment,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    )
                }
            }
            if (selectedItem != null) {
                IconButton(
                    onClick = { onInspectSelected(selectedItem) },
                    modifier = Modifier.testTag("inspect_selected_item_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = stringResource(id = R.string.cd_inspect_item),
                        tint = BurnishedGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InventoryBar(
    items: List<ItemId>,
    selectedItem: ItemId?,
    onItemClick: (ItemId) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianPanel,
        border = BorderStroke(1.2.dp, AntiqueBrass.copy(alpha = 0.5f))
    ) {
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.label_inventory_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedParchment.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(items, key = { it.name }) { item ->
                    val isSelected = item == selectedItem
                    Surface(
                        onClick = { onItemClick(item) },
                        modifier = Modifier
                            .width(82.dp)
                            .height(66.dp)
                            .testTag("inv_item_${item.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) ElevatedChamber else SlateChamber,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) BurnishedGold else SubtleBrassBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            ItemIconCanvas(item = item, modifier = Modifier.size(34.dp))
                            Text(
                                text = item.shortNameFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) BurnishedGold else WarmParchment,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
