package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GamePhase
import com.example.ui.GameViewModel
import com.example.ui.screens.GameScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.screens.VictoryScreen
import com.example.ui.theme.GlassMansionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GlassMansionTheme {
                    val vm: GameViewModel = viewModel()
                    val state by vm.uiState.collectAsStateWithLifecycle()

                    Crossfade(
                        targetState = state.phase,
                        animationSpec = tween(durationMillis = 480),
                        label = "phase_transition"
                    ) { phase ->
                        when (phase) {
                            GamePhase.TITLE -> TitleScreen(
                                onStartGame = vm::startGame
                            )
                            GamePhase.PLAYING -> GameScreen(
                                state = state,
                                onEmptySceneTap = vm::onEmptySceneTap,
                                onHotspotTap = vm::onHotspotTap,
                                onInventoryItemClick = vm::onInventoryItemClick,
                                onInspectItem = vm::inspectItem,
                                onToggleSound = vm::toggleSound,
                                onToggleMarkers = vm::toggleHotspotMarkers,
                                onHintClick = vm::triggerHint,
                                onOpenRoomMap = vm::openRoomMap,
                                onCloseModal = vm::closeModal,
                                onNavigateRoom = vm::navigateToRoom,
                                onPressBook = vm::pressBookColor,
                                onStepChestDigit = vm::stepChestDigit,
                                onSubmitChest = vm::submitChestCode,
                                onRotateClockHour = vm::rotateClockHour,
                                onRotateClockMinute = vm::rotateClockMinute,
                                onMoveTelescope = vm::moveTelescope,
                                onRotateSundialRing = vm::rotateSundialRing,
                                onPressVaultGem = vm::pressVaultGem
                            )
                            GamePhase.VICTORY -> VictoryScreen(
                                elapsedSeconds = state.elapsedSeconds,
                                hintsUsed = state.hintsUsed,
                                discoveryCount = state.discoveryCount,
                                onPlayAgain = vm::restartGame
                            )
                        }
                    }
                }
            }
        }
    }
}
