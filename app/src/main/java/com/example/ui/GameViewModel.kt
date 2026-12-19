package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffects
import com.example.data.GameDefinitions
import com.example.model.ActiveModal
import com.example.model.BookColor
import com.example.model.CelestialSymbol
import com.example.model.FloatingCallout
import com.example.model.GamePhase
import com.example.model.GameUiState
import com.example.model.HotspotId
import com.example.model.ItemId
import com.example.model.RoomId
import com.example.model.TapRipple
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.hypot

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val sound = SoundEffects()

    private var timerJob: Job? = null
    private var rippleCounter = 0L
    private var calloutCounter = 0L
    private var hintClearJob: Job? = null

    fun startGame() {
        sound.playUnlock()
        _uiState.value = GameUiState(
            phase = GamePhase.PLAYING,
            soundEnabled = _uiState.value.soundEnabled,
            showHotspotMarkers = _uiState.value.showHotspotMarkers,
            narrativeText = "نیمه‌شب در حیاط عمارت شیشه ایستاده‌اید. فانوس خاموش است و درِ تالار قفل...",
            narrativeTonePositive = false
        )
        startTimer()
    }

    fun restartGame() {
        startGame()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                if (state.phase == GamePhase.PLAYING) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    fun toggleSound() {
        _uiState.update { state ->
            val next = !state.soundEnabled
            sound.enabled = next
            state.copy(soundEnabled = next)
        }
        if (sound.enabled) sound.playTap()
    }

    fun toggleHotspotMarkers() {
        sound.playTap()
        _uiState.update { it.copy(showHotspotMarkers = !it.showHotspotMarkers) }
    }

    fun openRoomMap() {
        sound.playTap()
        _uiState.update { it.copy(activeModal = ActiveModal.RoomMap) }
    }

    fun closeModal() {
        sound.playTap()
        _uiState.update { it.copy(activeModal = ActiveModal.None) }
    }

    fun navigateToRoom(roomId: RoomId) {
        val state = _uiState.value
        if (roomId !in state.unlockedRooms) {
            sound.playError()
            setNarrative("این مسیر هنوز قفل است.", positive = false)
            return
        }
        sound.playDoor()
        _uiState.update {
            it.copy(
                currentRoom = roomId,
                activeModal = ActiveModal.None,
                hintedHotspot = null,
                narrativeText = roomId.subtitleFa,
                narrativeTonePositive = false,
                roomTransitionFlash = true
            )
        }
        viewModelScope.launch {
            delay(360L)
            _uiState.update { it.copy(roomTransitionFlash = false) }
        }
    }

    fun onInventoryItemClick(item: ItemId) {
        sound.playTap()
        _uiState.update { state ->
            val nextSelected = if (state.selectedItem == item) null else item
            val message = if (nextSelected != null) {
                "${item.titleFa} انتخاب شد — روی مکان مناسب در اتاق ضربه بزنید."
            } else {
                "انتخاب لغو شد."
            }
            state.copy(
                selectedItem = nextSelected,
                narrativeText = message,
                narrativeTonePositive = false
            )
        }
    }

    fun inspectItem(item: ItemId) {
        sound.playTap()
        _uiState.update {
            it.copy(
                activeModal = ActiveModal.InspectItem(item),
                narrativeText = item.descriptionFa,
                narrativeTonePositive = false
            )
        }
    }

    fun onEmptySceneTap(xFraction: Float, yFraction: Float) {
        sound.playTap()
        spawnRipple(xFraction, yFraction, isSuccess = false)
        val state = _uiState.value
        if (state.selectedItem != null) {
            _uiState.update {
                it.copy(
                    selectedItem = null,
                    narrativeText = "اینجا جای مناسبی برای استفاده از این وسیله نیست.",
                    narrativeTonePositive = false
                )
            }
        } else {
            val ambientLines = when (state.currentRoom) {
                RoomId.COURTYARD -> listOf(
                    "سنگ‌فرش‌های حیاط از شبنم خیس هستند.",
                    "صدای آرام باد میان شاخه‌های پیچک می‌پیچد.",
                    "نور کم‌جان مهتاب روی دیوار آجری افتاده."
                )
                RoomId.HALL -> listOf(
                    "چوب‌های قدیمی تالار بوی زمان می‌دهند.",
                    "فرش سرخ زیر نور ماه می‌درخشد.",
                    "سکوت سنگینی اطراف شومینه موج می‌زند."
                )
                RoomId.OBSERVATORY -> listOf(
                    "ستارگان پشت شیشه گنبد آرام سوسو می‌زنند.",
                    "بوی روغن برنج و کاغذ کهنه در هواست.",
                    "گرد و غبار طلایی در پرتو مهتاب می‌چرخد."
                )
            }
            val line = ambientLines[(rippleCounter.toInt().coerceAtLeast(0)) % ambientLines.size]
            setNarrative(line, positive = false)
        }
    }

    fun onHotspotTap(id: HotspotId) {
        val state = _uiState.value
        val def = GameDefinitions.ALL_HOTSPOTS.firstOrNull { it.id == id } ?: return
        val selected = state.selectedItem

        // Clear active hint pulse when player clicks the hinted object
        if (state.hintedHotspot == id) {
            _uiState.update { it.copy(hintedHotspot = null) }
        }

        when (id) {
            // ---------------- COURTYARD ----------------
            HotspotId.COURTYARD_WINDOW -> {
                sound.playTap()
                spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                _uiState.update {
                    it.copy(
                        activeModal = ActiveModal.ClueStainedGlass,
                        narrativeText = "شیشه‌های ارسی به ترتیب خاصی می‌درخشند: فیروزه، کهربا، یاقوت.",
                        narrativeTonePositive = true
                    )
                }
            }

            HotspotId.COURTYARD_POT -> {
                if (!state.matchesFound) {
                    sound.playPickup()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    spawnCallout("+ کبریت کهنه", def.xFraction, def.yFraction - 0.08f, true)
                    _uiState.update {
                        it.copy(
                            matchesFound = true,
                            inventory = it.inventory + ItemId.MATCHES,
                            selectedItem = ItemId.MATCHES,
                            discoveryCount = it.discoveryCount + 1,
                            narrativeText = "پشت بوته‌های خشک گلدان، یک قوطی کبریت کهنه پیدا کردید!",
                            narrativeTonePositive = true
                        )
                    }
                } else {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("گلدان دیگر خالی است. فقط خاک نمناک درونش مانده.", false)
                }
            }

            HotspotId.COURTYARD_LANTERN -> {
                if (state.lanternLit) {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    setNarrative("فانوس با شعله‌ای گرم حیاط و کف حوض را روشن کرده است.", true)
                } else if (selected == ItemId.MATCHES) {
                    sound.playLanternLight()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    spawnCallout("فانوس روشن شد!", def.xFraction, def.yFraction - 0.09f, true)
                    _uiState.update {
                        it.copy(
                            lanternLit = true,
                            inventory = it.inventory - ItemId.MATCHES,
                            selectedItem = null,
                            discoveryCount = it.discoveryCount + 1,
                            narrativeText = "شعله گرم فانوس زنده شد! حالا نورش کف حوض فیروزه‌ای را روشن می‌کند.",
                            narrativeTonePositive = true
                        )
                    }
                } else if (ItemId.MATCHES in state.inventory) {
                    sound.playError()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("فانوس خاموش است. شاید «کبریت کهنه» را از جیب خود انتخاب کنید؟", false)
                } else {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("یک فانوس نفتی قدیمی و خاموش. برای روشن کردنش به کبریت نیاز دارید.", false)
                }
            }

            HotspotId.COURTYARD_POOL -> {
                if (!state.lanternLit) {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("آب حوض تاریک است و فقط بازتاب شیشه‌ها دیده می‌شود. کاش فانوس روشن بود...", false)
                } else if (!state.courtyardKeyFound) {
                    sound.playPickup()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    spawnCallout("+ کلید حیاط • رمز ۳۷۱", def.xFraction, def.yFraction - 0.09f, true)
                    _uiState.update {
                        it.copy(
                            courtyardKeyFound = true,
                            inventory = it.inventory + ItemId.BRASS_KEY,
                            selectedItem = ItemId.BRASS_KEY,
                            discoveryCount = it.discoveryCount + 1,
                            activeModal = ActiveModal.CluePoolInscription,
                            narrativeText = "در نور فانوس، کلید برنجی را از آب بیرون آوردید و عددی حک‌شده کف حوض دیدید: ۳ - ۷ - ۱!",
                            narrativeTonePositive = true
                        )
                    }
                } else {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    _uiState.update {
                        it.copy(
                            activeModal = ActiveModal.CluePoolInscription,
                            narrativeText = "روی کاشی کف حوض هنوز عدد ۳ - ۷ - ۱ برق می‌زند.",
                            narrativeTonePositive = true
                        )
                    }
                }
            }

            HotspotId.COURTYARD_DOOR -> {
                if (state.courtyardDoorUnlocked) {
                    navigateToRoom(RoomId.HALL)
                } else if (selected == ItemId.BRASS_KEY) {
                    sound.playUnlock()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    spawnCallout("در گشوده شد!", def.xFraction - 0.08f, def.yFraction - 0.12f, true)
                    _uiState.update {
                        it.copy(
                            courtyardDoorUnlocked = true,
                            unlockedRooms = it.unlockedRooms + RoomId.HALL,
                            inventory = it.inventory - ItemId.BRASS_KEY,
                            selectedItem = null,
                            discoveryCount = it.discoveryCount + 1,
                            narrativeText = "کلید در قفل چرخید! راه ورود به تالار ارسی باز شد. دوباره ضربه بزنید تا وارد شوید.",
                            narrativeTonePositive = true
                        )
                    }
                } else if (ItemId.BRASS_KEY in state.inventory) {
                    sound.playError()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("در قفل است. کلید برنجی حیاط را انتخاب کنید و دوباره بزنید.", false)
                } else {
                    sound.playError()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("در چوبی سنگین تالار قفل است. باید کلیدش را در حیاط پیدا کنید.", false)
                }
            }

            // ---------------- HALL ----------------
            HotspotId.HALL_WINDOW -> {
                sound.playTap()
                spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                _uiState.update {
                    it.copy(
                        activeModal = ActiveModal.ClueStainedGlass,
                        narrativeText = "نور ماه از شیشه‌های فیروزه، کهربا و یاقوت می‌گذرد و تالار را رنگ‌آمیزی می‌کند.",
                        narrativeTonePositive = true
                    )
                }
            }

            HotspotId.HALL_DESK -> {
                if (!state.deskSearched) {
                    sound.playPickup()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    spawnCallout("+ یادداشت و عدسی", def.xFraction + 0.08f, def.yFraction - 0.10f, true)
                    _uiState.update {
                        it.copy(
                            deskSearched = true,
                            inventory = it.inventory + listOf(ItemId.OLD_NOTE, ItemId.SILVER_LENS),
                            selectedItem = null,
                            discoveryCount = it.discoveryCount + 1,
                            activeModal = ActiveModal.InspectItem(ItemId.OLD_NOTE),
                            narrativeText = "در کشوی میز تحریر، یادداشت ساعت‌ساز و یک عدسی نقره‌ای پیدا کردید!",
                            narrativeTonePositive = true
                        )
                    }
                } else {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    _uiState.update {
                        it.copy(
                            activeModal = ActiveModal.InspectItem(ItemId.OLD_NOTE),
                            narrativeText = "یادداشت قدیمی ساعت‌ساز روی میز قرار دارد.",
                            narrativeTonePositive = false
                        )
                    }
                }
            }

            HotspotId.HALL_BOOKSHELF -> {
                sound.playTap()
                spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                if (state.bookshelfSolved) {
                    setNarrative("قفسه مخفی قبلاً باز شده و چرخ‌دنده را برداشته‌اید.", true)
                } else {
                    _uiState.update {
                        it.copy(
                            activeModal = ActiveModal.PuzzleBookshelf,
                            narrativeText = "چند کتاب رنگی کمی جلو آمده‌اند... ترتیب رنگ‌های ارسی را به یاد دارید؟",
                            narrativeTonePositive = false
                        )
                    }
                }
            }

            HotspotId.HALL_CHEST -> {
                sound.playTap()
                spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                if (state.chestSolved) {
                    setNarrative("صندوق برنجی خالی است؛ عقربه‌های ساعت را قبلاً برداشته‌اید.", true)
                } else {
                    _uiState.update {
                        it.copy(
                            activeModal = ActiveModal.PuzzleBrassChest,
                            narrativeText = "یک قفل سه‌رقمی برنجی! آیا عدد حک‌شده در حیاط را به خاطر دارید؟",
                            narrativeTonePositive = false
                        )
                    }
                }
            }

            HotspotId.HALL_CLOCK -> {
                if (state.clockSolved) {
                    navigateToRoom(RoomId.OBSERVATORY)
                } else if (selected == ItemId.BRASS_GEAR && !state.gearInstalled) {
                    sound.playClickMechanical()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    spawnCallout("چرخ‌دنده نصب شد!", def.xFraction, def.yFraction - 0.11f, true)
                    val bothReady = state.leverInstalled
                    _uiState.update {
                        it.copy(
                            gearInstalled = true,
                            inventory = it.inventory - ItemId.BRASS_GEAR,
                            selectedItem = null,
                            activeModal = if (bothReady) ActiveModal.PuzzleClock else ActiveModal.None,
                            narrativeText = if (bothReady) {
                                "هر دو قطعه جا افتادند! حالا ساعت را روی نیمه‌شب (۱۲:۰۰) تنظیم کنید."
                            } else {
                                "چرخ‌دنده برنجی دقیقاً جا افتاد! هنوز عقربه و اهرم ساعت کم است."
                            },
                            narrativeTonePositive = true
                        )
                    }
                } else if (selected == ItemId.CLOCK_LEVER && !state.leverInstalled) {
                    sound.playClickMechanical()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    spawnCallout("عقربه‌ها نصب شدند!", def.xFraction, def.yFraction - 0.11f, true)
                    val bothReady = state.gearInstalled
                    _uiState.update {
                        it.copy(
                            leverInstalled = true,
                            inventory = it.inventory - ItemId.CLOCK_LEVER,
                            selectedItem = null,
                            activeModal = if (bothReady) ActiveModal.PuzzleClock else ActiveModal.None,
                            narrativeText = if (bothReady) {
                                "مکانیزم ساعت کامل شد! حالا ساعت را روی نیمه‌شب تنظیم کنید."
                            } else {
                                "عقربه‌ها نصب شدند! حالا چرخ‌دنده برنجی را پیدا و نصب کنید."
                            },
                            narrativeTonePositive = true
                        )
                    }
                } else if (state.gearInstalled && state.leverInstalled) {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    _uiState.update {
                        it.copy(
                            activeModal = ActiveModal.PuzzleClock,
                            narrativeText = "هر دو عقربه را روی ۱۲ (نیمه‌شب) قرار دهید تا راه رصدخانه باز شود.",
                            narrativeTonePositive = true
                        )
                    }
                } else {
                    sound.playError()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    val missing = when {
                        !state.gearInstalled && !state.leverInstalled -> "چرخ‌دنده و عقربه"
                        !state.gearInstalled -> "چرخ‌دنده برنجی"
                        else -> "عقربه و اهرم ساعت"
                    }
                    setNarrative("ساعت بزرگ بالای شومینه متوقف شده است. به $missing نیاز دارد.", false)
                }
            }

            // ---------------- OBSERVATORY ----------------
            HotspotId.OBS_SKYLIGHT -> {
                sound.playTap()
                spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                setNarrative("هلال ماه و ستارگان از پشت گنبد شیشه‌ای مستقیماً روی اسطرلاب می‌تابند.", true)
            }

            HotspotId.OBS_DESK -> {
                sound.playTap()
                spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                setNarrative("نقشه‌های نجومی می‌گویند: «از میان عدسی نقره‌ای، سه نشان آسمان آشکار می‌شود.»", true)
            }

            HotspotId.OBS_TELESCOPE -> {
                if (state.lensInstalled) {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    _uiState.update {
                        it.copy(
                            activeModal = ActiveModal.PuzzleTelescope,
                            narrativeText = if (it.telescopeSolved) {
                                "آرایش آسمان مشخص شد: ماه ← ستاره ← خورشید."
                            } else {
                                "چشمی تلسکوپ را روی ستاره درخشان و هلال ماه میزان کنید."
                            },
                            narrativeTonePositive = true
                        )
                    }
                } else if (selected == ItemId.SILVER_LENS) {
                    sound.playUnlock()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    spawnCallout("عدسی نصب شد!", def.xFraction + 0.05f, def.yFraction - 0.09f, true)
                    _uiState.update {
                        it.copy(
                            lensInstalled = true,
                            inventory = it.inventory - ItemId.SILVER_LENS,
                            selectedItem = null,
                            activeModal = ActiveModal.PuzzleTelescope,
                            narrativeText = "عدسی نقره‌ای جا افتاد! حالا می‌توانید آسمان را از درون تلسکوپ ببینید.",
                            narrativeTonePositive = true
                        )
                    }
                } else if (ItemId.SILVER_LENS in state.inventory) {
                    sound.playError()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("عدسی نقره‌ای را از جیب انتخاب کنید تا روی تلسکوپ سوار شود.", false)
                } else {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("عدسی تلسکوپ افتاده است! احتمالاً آن را در تالار ارسی پیدا می‌کنید.", false)
                }
            }

            HotspotId.OBS_SUNDIAL -> {
                sound.playTap()
                spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                if (state.sundialSolved) {
                    setNarrative("صفحه خورشیدی دیگر قفل نیست؛ کلید ستاره را برداشته‌اید.", true)
                } else {
                    _uiState.update {
                        it.copy(
                            activeModal = ActiveModal.PuzzleSundial,
                            narrativeText = "حلقه‌های سنگی را بچرخانید تا ترتیب درست نمادهای آسمان ظاهر شود.",
                            narrativeTonePositive = false
                        )
                    }
                }
            }

            HotspotId.OBS_ASTROLABE -> {
                if (state.vaultSolved) {
                    sound.playVictory()
                    _uiState.update { it.copy(phase = GamePhase.VICTORY) }
                } else if (state.vaultUnlockedWithKey) {
                    sound.playTap()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    _uiState.update {
                        it.copy(
                            activeModal = ActiveModal.PuzzleCrystalVault,
                            narrativeText = "آخرین قفل بلورین! سه نگین را به ترتیب هم‌نوایی ارسی لمس کنید.",
                            narrativeTonePositive = true
                        )
                    }
                } else if (selected == ItemId.STAR_KEY) {
                    sound.playUnlock()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = true)
                    spawnCallout("صندوق بلورین گشوده شد!", def.xFraction, def.yFraction - 0.11f, true)
                    _uiState.update {
                        it.copy(
                            vaultUnlockedWithKey = true,
                            inventory = it.inventory - ItemId.STAR_KEY,
                            selectedItem = null,
                            activeModal = ActiveModal.PuzzleCrystalVault,
                            narrativeText = "کلید ستاره قفل بلورین را باز کرد! آخرین مهر را بشکنید تا نگین آزاد شود.",
                            narrativeTonePositive = true
                        )
                    }
                } else if (ItemId.STAR_KEY in state.inventory) {
                    sound.playError()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("کلید ستاره را انتخاب کنید و روی اسطرلاب ضربه بزنید.", false)
                } else {
                    sound.playError()
                    spawnRipple(def.xFraction, def.yFraction, isSuccess = false)
                    setNarrative("صندوق بلورین کنار اسطرلاب با قفل ستاره‌ای بسته شده است.", false)
                }
            }
        }
    }

    // ---------------- PUZZLE: BOOKSHELF SEQUENCE ----------------
    fun pressBookColor(color: BookColor) {
        val state = _uiState.value
        if (state.bookshelfSolved) return
        sound.playClickMechanical()

        val next = state.bookshelfInput + color
        if (next == GameDefinitions.BOOKSHELF_SEQUENCE) {
            sound.playUnlock()
            _uiState.update {
                it.copy(
                    bookshelfInput = next,
                    bookshelfSolved = true,
                    inventory = it.inventory + ItemId.BRASS_GEAR,
                    discoveryCount = it.discoveryCount + 1,
                    activeModal = ActiveModal.None,
                    narrativeText = "قفسه با صدایی کهن چرخید و یک «چرخ‌دنده برنجی» بیرون افتاد!",
                    narrativeTonePositive = true
                )
            }
            spawnCallout("+ چرخ‌دنده برنجی", 0.85f, 0.42f, true)
        } else if (next.size >= 3 || GameDefinitions.BOOKSHELF_SEQUENCE[next.lastIndex] != color) {
            sound.playError()
            _uiState.update {
                it.copy(
                    bookshelfInput = emptyList(),
                    puzzleErrorPulse = it.puzzleErrorPulse + 1,
                    narrativeText = "ترتیب درست نبود! یادداشت یا پنجره ارسی را دوباره بررسی کنید.",
                    narrativeTonePositive = false
                )
            }
        } else {
            _uiState.update { it.copy(bookshelfInput = next) }
        }
    }

    // ---------------- PUZZLE: BRASS CHEST 3-DIGIT LOCK ----------------
    fun stepChestDigit(index: Int, delta: Int) {
        sound.playClickMechanical()
        _uiState.update { state ->
            val list = state.chestDigits.toMutableList()
            list[index] = (list[index] + delta + 10) % 10
            state.copy(chestDigits = list)
        }
    }

    fun submitChestCode() {
        val state = _uiState.value
        if (state.chestDigits == GameDefinitions.CHEST_CODE) {
            sound.playUnlock()
            _uiState.update {
                it.copy(
                    chestSolved = true,
                    inventory = it.inventory + ItemId.CLOCK_LEVER,
                    discoveryCount = it.discoveryCount + 1,
                    activeModal = ActiveModal.None,
                    narrativeText = "قفل صندوق باز شد! «عقربه و اهرم ساعت» را پیدا کردید.",
                    narrativeTonePositive = true
                )
            }
            spawnCallout("+ اهرم ساعت", 0.86f, 0.63f, true)
        } else {
            sound.playError()
            _uiState.update {
                it.copy(
                    puzzleErrorPulse = it.puzzleErrorPulse + 1,
                    narrativeText = "رمز نادرست است! عدد کف حوض حیاط را به خاطر بیاورید.",
                    narrativeTonePositive = false
                )
            }
        }
    }

    // ---------------- PUZZLE: CLOCK MIDNIGHT ALIGNMENT ----------------
    fun rotateClockHour() {
        sound.playClickMechanical()
        _uiState.update { state ->
            val next = (state.clockHourStep + 1) % 12
            val updated = state.copy(clockHourStep = next)
            checkClockSolved(updated)
        }
    }

    fun rotateClockMinute() {
        sound.playClickMechanical()
        _uiState.update { state ->
            val next = (state.clockMinuteStep + 1) % 12
            val updated = state.copy(clockMinuteStep = next)
            checkClockSolved(updated)
        }
    }

    private fun checkClockSolved(state: GameUiState): GameUiState {
        if (state.clockHourStep == 0 && state.clockMinuteStep == 0 && !state.clockSolved) {
            sound.playUnlock()
            spawnCallout("رصدخانه باز شد!", 0.50f, 0.36f, true)
            return state.copy(
                clockSolved = true,
                unlockedRooms = state.unlockedRooms + RoomId.OBSERVATORY,
                discoveryCount = state.discoveryCount + 1,
                activeModal = ActiveModal.None,
                narrativeText = "صدای زنگ نیمه‌شب پیچید! دریچه مخفی رصدخانه باز شد. دوباره روی ساعت بزنید.",
                narrativeTonePositive = true
            )
        }
        return state
    }

    // ---------------- PUZZLE: TELESCOPE CONSTELLATION ----------------
    fun moveTelescope(dx: Float, dy: Float) {
        _uiState.update { state ->
            if (state.telescopeSolved) return@update state
            val nx = (state.telescopeOffsetX + dx).coerceIn(-0.42f, 0.42f)
            val ny = (state.telescopeOffsetY + dy).coerceIn(-0.42f, 0.42f)
            val dist = hypot(nx.toDouble(), ny.toDouble())
            if (dist < 0.085) {
                sound.playUnlock()
                state.copy(
                    telescopeOffsetX = 0f,
                    telescopeOffsetY = 0f,
                    telescopeSolved = true,
                    discoveryCount = state.discoveryCount + 1,
                    narrativeText = "در نور تلسکوپ، سه نشان آسمانی نمایان شد: ماه ← ستاره ← خورشید!",
                    narrativeTonePositive = true
                )
            } else {
                state.copy(telescopeOffsetX = nx, telescopeOffsetY = ny)
            }
        }
    }

    // ---------------- PUZZLE: SUNDIAL RINGS ----------------
    fun rotateSundialRing(ringIndex: Int) {
        sound.playClickMechanical()
        val count = CelestialSymbol.entries.size
        _uiState.update { state ->
            if (state.sundialSolved) return@update state
            val rings = state.sundialRings.toMutableList()
            rings[ringIndex] = (rings[ringIndex] + 1) % count
            if (rings == GameDefinitions.SUNDIAL_TARGET) {
                sound.playUnlock()
                spawnCallout("+ کلید ستاره", 0.85f, 0.46f, true)
                state.copy(
                    sundialRings = rings,
                    sundialSolved = true,
                    inventory = state.inventory + ItemId.STAR_KEY,
                    discoveryCount = state.discoveryCount + 1,
                    activeModal = ActiveModal.None,
                    narrativeText = "صفحه خورشیدی گشوده شد و «کلید ستاره» در دستان شما افتاد!",
                    narrativeTonePositive = true
                )
            } else {
                state.copy(sundialRings = rings)
            }
        }
    }

    // ---------------- PUZZLE: FINAL CRYSTAL VAULT ----------------
    fun pressVaultGem(color: BookColor) {
        val state = _uiState.value
        if (state.vaultSolved) return
        sound.playLanternLight()
        val next = state.vaultSequenceInput + color
        if (next == GameDefinitions.VAULT_RESONANCE_SEQUENCE) {
            sound.playVictory()
            _uiState.update {
                it.copy(
                    vaultSequenceInput = next,
                    vaultSolved = true,
                    inventory = it.inventory + ItemId.TURQUOISE_JEWEL,
                    discoveryCount = it.discoveryCount + 1,
                    activeModal = ActiveModal.None,
                    phase = GamePhase.VICTORY,
                    narrativeText = "نگین فیروزه آزاد شد! نور گرم سپیده‌دم تمام عمارت را در بر گرفت.",
                    narrativeTonePositive = true
                )
            }
        } else if (next.size >= 3 || GameDefinitions.VAULT_RESONANCE_SEQUENCE[next.lastIndex] != color) {
            sound.playError()
            _uiState.update {
                it.copy(
                    vaultSequenceInput = emptyList(),
                    puzzleErrorPulse = it.puzzleErrorPulse + 1,
                    narrativeText = "هم‌نوایی درست نبود! همان ترتیب رنگ‌های ارسی را لمس کنید: فیروزه، کهربا، یاقوت.",
                    narrativeTonePositive = false
                )
            }
        } else {
            _uiState.update { it.copy(vaultSequenceInput = next) }
        }
    }

    // ---------------- CONTEXT-AWARE HINT SYSTEM ----------------
    fun triggerHint() {
        val state = _uiState.value
        val (targetHotspot, hintMessage) = computeSmartHint(state)
        sound.playTap()
        _uiState.update {
            it.copy(
                hintsUsed = it.hintsUsed + 1,
                hintedHotspot = targetHotspot,
                narrativeText = "راهنما: $hintMessage",
                narrativeTonePositive = true
            )
        }
        hintClearJob?.cancel()
        hintClearJob = viewModelScope.launch {
            delay(6000L)
            _uiState.update { it.copy(hintedHotspot = null) }
        }
    }

    private fun computeSmartHint(s: GameUiState): Pair<HotspotId?, String> {
        return when (s.currentRoom) {
            RoomId.COURTYARD -> when {
                !s.matchesFound -> HotspotId.COURTYARD_POT to "گلدان سفالی گوشه چپ را بررسی کنید."
                !s.lanternLit -> HotspotId.COURTYARD_LANTERN to "کبریت را انتخاب کنید و فانوس نفتی را روشن نمایید."
                !s.courtyardKeyFound -> HotspotId.COURTYARD_POOL to "حالا که نور هست، داخل حوض فیروزه‌ای را بگردید."
                !s.courtyardDoorUnlocked -> HotspotId.COURTYARD_DOOR to "کلید حیاط را انتخاب کنید و درِ چوبی سمت راست را باز کنید."
                else -> HotspotId.COURTYARD_DOOR to "وارد تالار ارسی شوید!"
            }

            RoomId.HALL -> when {
                !s.deskSearched -> HotspotId.HALL_DESK to "کشوهای میز تحریر سمت چپ را جست‌وجو کنید."
                !s.bookshelfSolved -> HotspotId.HALL_BOOKSHELF to "در قفسه کتاب، رنگ‌های ارسی (فیروزه، کهربا، یاقوت) را به ترتیب بزنید."
                !s.chestSolved -> HotspotId.HALL_CHEST to "رمز صندوق برنجی عدد کف حوض حیاط است: ۳ - ۷ - ۱."
                !s.gearInstalled -> HotspotId.HALL_CLOCK to "چرخ‌دنده برنجی را انتخاب کنید و روی ساعت بزرگ بگذارید."
                !s.leverInstalled -> HotspotId.HALL_CLOCK to "اهرم و عقربه‌ها را روی ساعت بزرگ نصب کنید."
                !s.clockSolved -> HotspotId.HALL_CLOCK to "عقربه‌ها را روی ۱۲:۰۰ (نیمه‌شب) تنظیم کنید."
                else -> HotspotId.HALL_CLOCK to "از دریچه بالای ساعت به رصدخانه بروید!"
            }

            RoomId.OBSERVATORY -> when {
                !s.lensInstalled -> HotspotId.OBS_TELESCOPE to "عدسی نقره‌ای را از جیب انتخاب کنید و روی تلسکوپ بگذارید."
                !s.telescopeSolved -> HotspotId.OBS_TELESCOPE to "تلسکوپ را بکشید تا هلال ماه و ستاره دقیقاً در مرکز قرار بگیرند."
                !s.sundialSolved -> HotspotId.OBS_SUNDIAL to "حلقه‌های صفحه خورشیدی را به ترتیب ماه، ستاره، خورشید بچرخانید."
                !s.vaultUnlockedWithKey -> HotspotId.OBS_ASTROLABE to "کلید ستاره را انتخاب کنید و روی صندوق بلورین اسطرلاب بزنید."
                else -> HotspotId.OBS_ASTROLABE to "نگین‌ها را به ترتیب فیروزه، کهربا، یاقوت لمس کنید!"
            }
        }
    }

    private fun setNarrative(text: String, positive: Boolean) {
        _uiState.update {
            it.copy(
                narrativeText = text,
                narrativeTonePositive = positive
            )
        }
    }

    private fun spawnRipple(xFraction: Float, yFraction: Float, isSuccess: Boolean) {
        val id = ++rippleCounter
        _uiState.update {
            it.copy(tapRipples = (it.tapRipples + TapRipple(id, xFraction, yFraction, isSuccess)).takeLast(4))
        }
        viewModelScope.launch {
            delay(750L)
            _uiState.update { s ->
                s.copy(tapRipples = s.tapRipples.filterNot { it.id == id })
            }
        }
    }

    private fun spawnCallout(text: String, xFraction: Float, yFraction: Float, isPositive: Boolean) {
        val id = ++calloutCounter
        _uiState.update {
            it.copy(floatingCallout = FloatingCallout(id, text, xFraction, yFraction, isPositive))
        }
        viewModelScope.launch {
            delay(2000L)
            _uiState.update { s ->
                if (s.floatingCallout?.id == id) s.copy(floatingCallout = null) else s
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        hintClearJob?.cancel()
    }
}
