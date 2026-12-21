package com.siqqeha7.lezved.presentation.menu

import com.siqqeha7.lezved.core.config.GameConfig

data class MenuUiState(
    val bestScore: Int = 0,
    val bestChain: Int = 0,
    val unlockedRooms: Int = 1,
    val roomCount: Int = GameConfig.ROOM_COUNT,
    val tempoAssist: Boolean = false,
    val beatRing: Boolean = true
) {
    val visibleStats: Int
        get() {
            var count = 0
            if (bestScore > 0) count += 1
            if (bestChain > 0) count += 1
            if (unlockedRooms > 1) count += 1
            return count
        }
}
