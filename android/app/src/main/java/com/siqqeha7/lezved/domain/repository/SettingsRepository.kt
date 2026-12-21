package com.siqqeha7.lezved.domain.repository

import com.siqqeha7.lezved.domain.model.GameSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<GameSettings>
    fun setTempoAssist(enabled: Boolean)
    fun setBeatRing(enabled: Boolean)
}
