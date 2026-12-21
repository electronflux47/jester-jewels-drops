package com.siqqeha7.lezved.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.siqqeha7.lezved.presentation.app.AppViewModel
import com.siqqeha7.lezved.presentation.game.GameViewModel
import com.siqqeha7.lezved.presentation.gameover.GameOverViewModel
import com.siqqeha7.lezved.presentation.menu.MenuViewModel
import com.siqqeha7.lezved.presentation.rooms.RoomsViewModel
import com.siqqeha7.lezved.presentation.splash.SplashViewModel

object AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) ->
                AppViewModel()

            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel()

            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(
                    ServiceLocator.progressRepository(),
                    ServiceLocator.settingsRepository()
                )

            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    ServiceLocator.progressRepository(),
                    ServiceLocator.settingsRepository(),
                    ServiceLocator.generateSequence,
                    ServiceLocator.judgeTap,
                    ServiceLocator.applyDrift,
                    ServiceLocator.scoreTap
                )

            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(ServiceLocator.progressRepository())

            modelClass.isAssignableFrom(RoomsViewModel::class.java) ->
                RoomsViewModel(ServiceLocator.progressRepository())

            else -> throw IllegalArgumentException("Unknown ViewModel " + modelClass.name)
        }
        return created as T
    }
}
