package com.siqqeha7.lezved.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siqqeha7.lezved.core.di.AppViewModelFactory
import com.siqqeha7.lezved.core.navigation.Screen
import com.siqqeha7.lezved.core.theme.BgDeep
import com.siqqeha7.lezved.presentation.game.GameScreen
import com.siqqeha7.lezved.presentation.gameover.GameOverScreen
import com.siqqeha7.lezved.presentation.menu.MenuScreen
import com.siqqeha7.lezved.presentation.rooms.RoomsPanel
import com.siqqeha7.lezved.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            activity?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
            },
            label = "appRoot"
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.openMenu() }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { appViewModel.startRound() },
                    onRooms = { appViewModel.navigate(Screen.Rooms) }
                )

                is Screen.Game -> GameScreen(
                    session = current.session,
                    onLeave = { appViewModel.openMenu() },
                    onGameOver = { result -> appViewModel.finishRound(result) }
                )

                is Screen.GameOver -> GameOverScreen(
                    result = current.result,
                    onPlayAgain = { appViewModel.startRound() },
                    onMenu = { appViewModel.openMenu() },
                    onRooms = { appViewModel.navigate(Screen.Rooms) }
                )

                is Screen.Rooms -> RoomsPanel(
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
