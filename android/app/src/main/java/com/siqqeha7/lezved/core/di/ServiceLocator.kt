package com.siqqeha7.lezved.core.di

import android.content.Context
import com.siqqeha7.lezved.data.local.PreferencesStore
import com.siqqeha7.lezved.data.repository.ProgressRepositoryImpl
import com.siqqeha7.lezved.data.repository.SettingsRepositoryImpl
import com.siqqeha7.lezved.domain.repository.ProgressRepository
import com.siqqeha7.lezved.domain.repository.SettingsRepository
import com.siqqeha7.lezved.domain.usecase.ApplyDriftUseCase
import com.siqqeha7.lezved.domain.usecase.GenerateSequenceUseCase
import com.siqqeha7.lezved.domain.usecase.JudgeTapUseCase
import com.siqqeha7.lezved.domain.usecase.ScoreTapUseCase

object ServiceLocator {

    private var progressRepositoryRef: ProgressRepository? = null
    private var settingsRepositoryRef: SettingsRepository? = null

    val generateSequence = GenerateSequenceUseCase()
    val judgeTap = JudgeTapUseCase()
    val applyDrift = ApplyDriftUseCase()
    val scoreTap = ScoreTapUseCase()

    fun init(context: Context) {
        if (progressRepositoryRef == null || settingsRepositoryRef == null) {
            val store = PreferencesStore(context)
            progressRepositoryRef = ProgressRepositoryImpl(store)
            settingsRepositoryRef = SettingsRepositoryImpl(store)
        }
    }

    fun progressRepository(): ProgressRepository {
        val existing = progressRepositoryRef
        if (existing != null) return existing
        throw IllegalStateException("ServiceLocator is not initialised")
    }

    fun settingsRepository(): SettingsRepository {
        val existing = settingsRepositoryRef
        if (existing != null) return existing
        throw IllegalStateException("ServiceLocator is not initialised")
    }
}
