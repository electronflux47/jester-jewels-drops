package com.siqqeha7.lezved.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GameOverUiState(
    val bestScore: Int = 0,
    val bestChainEver: Int = 0,
    val unlockedRooms: Int = 1,
    val roomCount: Int = GameConfig.ROOM_COUNT
)

class GameOverViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    val uiState: StateFlow<GameOverUiState> = progressRepository.progress
        .map { progress ->
            GameOverUiState(
                bestScore = progress.bestScore,
                bestChainEver = progress.bestChain,
                unlockedRooms = progress.unlockedRooms,
                roomCount = GameConfig.ROOM_COUNT
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = GameOverUiState()
        )
}
