package com.siqqeha7.lezved.presentation.rooms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.data.sample.SampleData
import com.siqqeha7.lezved.domain.model.Room
import com.siqqeha7.lezved.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RoomsUiState(
    val rooms: List<Room> = SampleData.rooms,
    val unlockedRooms: Int = 1,
    val chainToUnlock: Int = GameConfig.CHAIN_TO_UNLOCK
)

class RoomsViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    val uiState: StateFlow<RoomsUiState> = progressRepository.progress
        .map { progress ->
            RoomsUiState(
                rooms = SampleData.rooms,
                unlockedRooms = progress.unlockedRooms,
                chainToUnlock = GameConfig.CHAIN_TO_UNLOCK
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = RoomsUiState()
        )
}
