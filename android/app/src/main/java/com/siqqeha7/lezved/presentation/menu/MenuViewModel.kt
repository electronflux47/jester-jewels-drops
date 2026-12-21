package com.siqqeha7.lezved.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.domain.repository.ProgressRepository
import com.siqqeha7.lezved.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<MenuUiState> =
        combine(progressRepository.progress, settingsRepository.settings) { progress, settings ->
            MenuUiState(
                bestScore = progress.bestScore,
                bestChain = progress.bestChain,
                unlockedRooms = progress.unlockedRooms,
                roomCount = GameConfig.ROOM_COUNT,
                tempoAssist = settings.tempoAssist,
                beatRing = settings.beatRing
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MenuUiState()
        )

    fun toggleTempoAssist() {
        settingsRepository.setTempoAssist(!uiState.value.tempoAssist)
    }

    fun toggleBeatRing() {
        settingsRepository.setBeatRing(!uiState.value.beatRing)
    }
}
