package com.siqqeha7.lezved.data.repository

import com.siqqeha7.lezved.data.local.PreferencesStore
import com.siqqeha7.lezved.domain.model.GameSettings
import com.siqqeha7.lezved.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsRepositoryImpl(private val store: PreferencesStore) : SettingsRepository {

    private val _settings = MutableStateFlow(
        GameSettings(
            tempoAssist = store.readBoolean(PreferencesStore.KEY_TEMPO_ASSIST, false),
            beatRing = store.readBoolean(PreferencesStore.KEY_BEAT_RING, true)
        )
    )
    override val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    override fun setTempoAssist(enabled: Boolean) {
        store.writeBoolean(PreferencesStore.KEY_TEMPO_ASSIST, enabled)
        _settings.update { it.copy(tempoAssist = enabled) }
    }

    override fun setBeatRing(enabled: Boolean) {
        store.writeBoolean(PreferencesStore.KEY_BEAT_RING, enabled)
        _settings.update { it.copy(beatRing = enabled) }
    }
}
