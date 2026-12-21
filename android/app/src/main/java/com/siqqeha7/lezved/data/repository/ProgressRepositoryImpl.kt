package com.siqqeha7.lezved.data.repository

import com.siqqeha7.lezved.core.config.GameConfig
import com.siqqeha7.lezved.data.local.PreferencesStore
import com.siqqeha7.lezved.domain.model.Progress
import com.siqqeha7.lezved.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProgressRepositoryImpl(private val store: PreferencesStore) : ProgressRepository {

    private val _progress = MutableStateFlow(load())
    override val progress: StateFlow<Progress> = _progress.asStateFlow()

    private fun load(): Progress = Progress(
        bestScore = store.readInt(PreferencesStore.KEY_BEST_SCORE, 0),
        bestChain = store.readInt(PreferencesStore.KEY_BEST_CHAIN, 0),
        lanternsLit = store.readInt(PreferencesStore.KEY_LANTERNS_LIT, 0),
        unlockedRooms = store.readInt(PreferencesStore.KEY_UNLOCKED_ROOMS, 1)
            .coerceIn(1, GameConfig.ROOM_COUNT)
    )

    override fun recordRound(score: Int, chain: Int, lanternsLit: Int) {
        _progress.update { current ->
            val bestScore = if (score > current.bestScore) score else current.bestScore
            val bestChain = if (chain > current.bestChain) chain else current.bestChain
            val totalLit = current.lanternsLit + lanternsLit
            store.writeInt(PreferencesStore.KEY_BEST_SCORE, bestScore)
            store.writeInt(PreferencesStore.KEY_BEST_CHAIN, bestChain)
            store.writeInt(PreferencesStore.KEY_LANTERNS_LIT, totalLit)
            current.copy(bestScore = bestScore, bestChain = bestChain, lanternsLit = totalLit)
        }
    }

    override fun unlockRoom(roomIndex: Int) {
        val unlocked = (roomIndex + 1).coerceIn(1, GameConfig.ROOM_COUNT)
        _progress.update { current ->
            if (unlocked <= current.unlockedRooms) {
                current
            } else {
                store.writeInt(PreferencesStore.KEY_UNLOCKED_ROOMS, unlocked)
                current.copy(unlockedRooms = unlocked)
            }
        }
    }
}
