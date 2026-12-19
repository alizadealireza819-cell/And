package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

enum class GamePhase {
    TITLE,
    PLAYING,
    VICTORY
}

enum class RoomId(
    val titleFa: String,
    val subtitleFa: String,
    @DrawableRes val imageRes: Int
) {
    COURTYARD(
        titleFa = "حیاط مهتابی",
        subtitleFa = "آرامش حوض فیروزه در انتظار یک شعله است",
        imageRes = com.example.R.drawable.img_room_courtyard_1797719404837
    ),
    HALL(
        titleFa = "تالار ارسی و ساعت",
        subtitleFa = "ساعت بزرگ سال‌هاست روی نیمه‌شب متوقف شده",
        imageRes = com.example.R.drawable.img_room_hall_1797719404531
    ),
    OBSERVATORY(
        titleFa = "رصدخانه راز",
        subtitleFa = "آسمان زیر گنبد شیشه‌ای آخرین کلید را پنهان کرده",
        imageRes = com.example.R.drawable.img_room_observatory_1797719407518
    )
}

enum class ItemId(
    val titleFa: String,
    val shortNameFa: String,
    val descriptionFa: String,
    val inspectable: Boolean = false
) {
    MATCHES(
        titleFa = "کبریت کهنه",
        shortNameFa = "کبریت",
        descriptionFa = "یک قوطی کبریت چوبی که هنوز خشک مانده است. برای روشن کردن فانوس‌ها کاربرد دارد."
    ),
    BRASS_KEY(
        titleFa = "کلید برنجی حیاط",
        shortNameFa = "کلید حیاط",
        descriptionFa = "کلیدی قدیمی و زنگارزده که از کف حوض فیروزه‌ای بیرون آمد. روی آن نقش در چوبی حک شده."
    ),
    OLD_NOTE(
        titleFa = "یادداشت ساعت‌ساز",
        shortNameFa = "یادداشت",
        descriptionFa = "«در تالار، رنگِ شیشه‌های ارسی را از آب تا آتش دنبال کن: فیروزه، کهربا، یاقوت. نیمه‌شب درِ آسمان گشوده می‌شود.»",
        inspectable = true
    ),
    SILVER_LENS(
        titleFa = "عدسی نقره‌ای",
        shortNameFa = "عدسی",
        descriptionFa = "عدسی تراش‌خورده و شفافی که در کشوی میز تحریر پنهان شده بود. به تلسکوپ می‌خورد."
    ),
    BRASS_GEAR(
        titleFa = "چرخ‌دنده برنجی",
        shortNameFa = "چرخ‌دنده",
        descriptionFa = "چرخ‌دنده دقیق یک ساعت بزرگ. دندانه‌هایش هنوز مثل روز اول می‌درخشند."
    ),
    CLOCK_LEVER(
        titleFa = "عقربه و اهرم ساعت",
        shortNameFa = "اهرم ساعت",
        descriptionFa = "عقربه‌های برنجی ظریف که درون صندوق رمزدار نگهداری می‌شدند."
    ),
    STAR_KEY(
        titleFa = "کلید ستاره",
        shortNameFa = "کلید ستاره",
        descriptionFa = "کلیدی درخشان با نشان ماه و ستاره که از دل صفحه خورشیدی بیرون افتاد."
    ),
    TURQUOISE_JEWEL(
        titleFa = "نگین فیروزه",
        shortNameFa = "نگین",
        descriptionFa = "قلب تپنده عمارت شیشه! نوری گرم و فیروزه‌ای از درون آن می‌تابد."
    )
}

enum class HotspotId {
    // Courtyard
    COURTYARD_POT,
    COURTYARD_LANTERN,
    COURTYARD_POOL,
    COURTYARD_WINDOW,
    COURTYARD_DOOR,

    // Hall
    HALL_WINDOW,
    HALL_DESK,
    HALL_BOOKSHELF,
    HALL_CHEST,
    HALL_CLOCK,

    // Observatory
    OBS_SKYLIGHT,
    OBS_TELESCOPE,
    OBS_DESK,
    OBS_SUNDIAL,
    OBS_ASTROLABE
}

@Immutable
data class HotspotDef(
    val id: HotspotId,
    val roomId: RoomId,
    val labelFa: String,
    val xFraction: Float,
    val yFraction: Float,
    val radiusFraction: Float = 0.095f
)

enum class BookColor(val labelFa: String) {
    TURQUOISE("فیروزه"),
    AMBER("کهربا"),
    RUBY("یاقوت"),
    SAPPHIRE("لاجورد")
}

enum class CelestialSymbol(val labelFa: String) {
    MOON("ماه"),
    STAR("ستاره"),
    SUN("خورشید"),
    COMET("دنباله‌دار")
}

sealed interface ActiveModal {
    data object None : ActiveModal
    data class InspectItem(val item: ItemId) : ActiveModal
    data object CluePoolInscription : ActiveModal
    data object ClueStainedGlass : ActiveModal
    data object PuzzleBookshelf : ActiveModal
    data object PuzzleBrassChest : ActiveModal
    data object PuzzleClock : ActiveModal
    data object PuzzleTelescope : ActiveModal
    data object PuzzleSundial : ActiveModal
    data object PuzzleCrystalVault : ActiveModal
    data object RoomMap : ActiveModal
}

@Immutable
data class TapRipple(
    val id: Long,
    val xFraction: Float,
    val yFraction: Float,
    val isSuccess: Boolean
)

@Immutable
data class FloatingCallout(
    val id: Long,
    val text: String,
    val xFraction: Float,
    val yFraction: Float,
    val isPositive: Boolean
)

@Immutable
data class GameUiState(
    val phase: GamePhase = GamePhase.TITLE,
    val currentRoom: RoomId = RoomId.COURTYARD,
    val unlockedRooms: Set<RoomId> = setOf(RoomId.COURTYARD),
    val inventory: List<ItemId> = emptyList(),
    val selectedItem: ItemId? = null,
    val narrativeText: String = "نسیم خنک شب از میان شاخه‌ها می‌گذرد. به اطراف دقت کنید...",
    val narrativeTonePositive: Boolean = false,
    val activeModal: ActiveModal = ActiveModal.None,
    val soundEnabled: Boolean = true,
    val showHotspotMarkers: Boolean = true,
    val hintedHotspot: HotspotId? = null,
    val elapsedSeconds: Int = 0,
    val hintsUsed: Int = 0,
    val discoveryCount: Int = 0,

    // Courtyard state
    val matchesFound: Boolean = false,
    val lanternLit: Boolean = false,
    val courtyardKeyFound: Boolean = false,
    val courtyardDoorUnlocked: Boolean = false,

    // Hall state
    val deskSearched: Boolean = false,
    val bookshelfSolved: Boolean = false,
    val chestSolved: Boolean = false,
    val gearInstalled: Boolean = false,
    val leverInstalled: Boolean = false,
    val clockSolved: Boolean = false,

    // Observatory state
    val lensInstalled: Boolean = false,
    val telescopeSolved: Boolean = false,
    val sundialSolved: Boolean = false,
    val vaultUnlockedWithKey: Boolean = false,
    val vaultSolved: Boolean = false,

    // Interactive puzzle live states
    val bookshelfInput: List<BookColor> = emptyList(),
    val chestDigits: List<Int> = listOf(0, 0, 0),
    val clockHourStep: Int = 3,    // 0..11, target = 0 (12 o'clock)
    val clockMinuteStep: Int = 6,  // 0..11, target = 0 (00 min)
    val telescopeOffsetX: Float = 0.28f,
    val telescopeOffsetY: Float = -0.22f,
    val sundialRings: List<Int> = listOf(2, 3, 1), // indices into CelestialSymbol (target: 0=MOON, 1=STAR, 2=SUN)
    val vaultSequenceInput: List<BookColor> = emptyList(),

    // Juice & feedback
    val tapRipples: List<TapRipple> = emptyList(),
    val floatingCallout: FloatingCallout? = null,
    val puzzleErrorPulse: Int = 0,
    val roomTransitionFlash: Boolean = false
) {
    val totalDiscoveries: Int = 10
    val selectedItemObj: ItemId? get() = selectedItem
}
