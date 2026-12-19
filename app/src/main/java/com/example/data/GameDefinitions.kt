package com.example.data

import com.example.model.BookColor
import com.example.model.CelestialSymbol
import com.example.model.HotspotDef
import com.example.model.HotspotId
import com.example.model.RoomId

object GameDefinitions {

    // Puzzle solutions (referenced in-game by clues!)
    val BOOKSHELF_SEQUENCE = listOf(BookColor.TURQUOISE, BookColor.AMBER, BookColor.RUBY)
    val CHEST_CODE = listOf(3, 7, 1) // Revealed beneath the lit courtyard pool
    val SUNDIAL_TARGET = listOf(
        CelestialSymbol.MOON.ordinal,
        CelestialSymbol.STAR.ordinal,
        CelestialSymbol.SUN.ordinal
    ) // Revealed through the repaired telescope
    val VAULT_RESONANCE_SEQUENCE = listOf(BookColor.TURQUOISE, BookColor.AMBER, BookColor.RUBY)

    // Hotspot normalized coordinates tuned directly to the generated room illustrations
    val ALL_HOTSPOTS: List<HotspotDef> = listOf(
        // Room 1: Moonlit Courtyard (img_room_courtyard)
        HotspotDef(
            id = HotspotId.COURTYARD_WINDOW,
            roomId = RoomId.COURTYARD,
            labelFa = "طاق ارسی",
            xFraction = 0.50f,
            yFraction = 0.25f,
            radiusFraction = 0.11f
        ),
        HotspotDef(
            id = HotspotId.COURTYARD_LANTERN,
            roomId = RoomId.COURTYARD,
            labelFa = "فانوس نفتی",
            xFraction = 0.12f,
            yFraction = 0.50f,
            radiusFraction = 0.10f
        ),
        HotspotDef(
            id = HotspotId.COURTYARD_POT,
            roomId = RoomId.COURTYARD,
            labelFa = "گلدان سفالی",
            xFraction = 0.15f,
            yFraction = 0.84f,
            radiusFraction = 0.11f
        ),
        HotspotDef(
            id = HotspotId.COURTYARD_POOL,
            roomId = RoomId.COURTYARD,
            labelFa = "حوض فیروزه‌ای",
            xFraction = 0.50f,
            yFraction = 0.72f,
            radiusFraction = 0.12f
        ),
        HotspotDef(
            id = HotspotId.COURTYARD_DOOR,
            roomId = RoomId.COURTYARD,
            labelFa = "در تالار",
            xFraction = 0.88f,
            yFraction = 0.62f,
            radiusFraction = 0.12f
        ),

        // Room 2: Hall of Stained Glass (img_room_hall)
        HotspotDef(
            id = HotspotId.HALL_WINDOW,
            roomId = RoomId.HALL,
            labelFa = "پنجره ارسی",
            xFraction = 0.50f,
            yFraction = 0.20f,
            radiusFraction = 0.10f
        ),
        HotspotDef(
            id = HotspotId.HALL_CLOCK,
            roomId = RoomId.HALL,
            labelFa = "ساعت بزرگ",
            xFraction = 0.50f,
            yFraction = 0.44f,
            radiusFraction = 0.11f
        ),
        HotspotDef(
            id = HotspotId.HALL_DESK,
            roomId = RoomId.HALL,
            labelFa = "میز تحریر",
            xFraction = 0.16f,
            yFraction = 0.70f,
            radiusFraction = 0.12f
        ),
        HotspotDef(
            id = HotspotId.HALL_BOOKSHELF,
            roomId = RoomId.HALL,
            labelFa = "قفسه کتاب",
            xFraction = 0.89f,
            yFraction = 0.47f,
            radiusFraction = 0.11f
        ),
        HotspotDef(
            id = HotspotId.HALL_CHEST,
            roomId = RoomId.HALL,
            labelFa = "صندوق برنجی",
            xFraction = 0.90f,
            yFraction = 0.71f,
            radiusFraction = 0.11f
        ),

        // Room 3: Secret Observatory Attic (img_room_observatory)
        HotspotDef(
            id = HotspotId.OBS_SKYLIGHT,
            roomId = RoomId.OBSERVATORY,
            labelFa = "گنبد آسمان",
            xFraction = 0.55f,
            yFraction = 0.18f,
            radiusFraction = 0.12f
        ),
        HotspotDef(
            id = HotspotId.OBS_TELESCOPE,
            roomId = RoomId.OBSERVATORY,
            labelFa = "تلسکوپ برنجی",
            xFraction = 0.22f,
            yFraction = 0.50f,
            radiusFraction = 0.11f
        ),
        HotspotDef(
            id = HotspotId.OBS_DESK,
            roomId = RoomId.OBSERVATORY,
            labelFa = "نقشه‌های نجومی",
            xFraction = 0.18f,
            yFraction = 0.70f,
            radiusFraction = 0.10f
        ),
        HotspotDef(
            id = HotspotId.OBS_ASTROLABE,
            roomId = RoomId.OBSERVATORY,
            labelFa = "اسطرلاب و صندوق بلورین",
            xFraction = 0.50f,
            yFraction = 0.55f,
            radiusFraction = 0.13f
        ),
        HotspotDef(
            id = HotspotId.OBS_SUNDIAL,
            roomId = RoomId.OBSERVATORY,
            labelFa = "صفحه خورشیدی",
            xFraction = 0.88f,
            yFraction = 0.54f,
            radiusFraction = 0.12f
        )
    )

    fun hotspotsForRoom(roomId: RoomId): List<HotspotDef> =
        ALL_HOTSPOTS.filter { it.roomId == roomId }
}
