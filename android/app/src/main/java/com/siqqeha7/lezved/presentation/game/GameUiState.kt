package com.siqqeha7.lezved.presentation.game

import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.domain.model.GamePhase
import com.siqqeha7.lezved.domain.model.TapVerdict

data class GameUiState(
    val roomIndex: Int = 0,
    val roomNameRes: Int = 0,
    val lanternCount: Int = 4,
    val sequenceLength: Int = GameConfig.START_SEQUENCE_LENGTH,
    val step: Int = 0,
    val phase: GamePhase = GamePhase.Demo,
    val demoLantern: Int = -1,
    val litLanterns: Set<Int> = emptySet(),
    val lastVerdict: TapVerdict? = null,
    val lastVerdictLantern: Int = -1,
    val verdictTick: Int = 0,
    val score: Int = 0,
    val multiplierText: String = "1.00",
    val favour: Int = 0,
    val candles: Int = GameConfig.CANDLES_MAX,
    val chain: Int = 0,
    val beatMs: Long = GameConfig.BASE_BEAT_MS,
    val driftTick: Int = 0,
    val encoreReady: Boolean = false,
    val beatRingVisible: Boolean = true,
    val paused: Boolean = false,
    val unlockTick: Int = 0,
    val seed: Long = 0L
) {
    val demoRunning: Boolean get() = phase == GamePhase.Demo
}
