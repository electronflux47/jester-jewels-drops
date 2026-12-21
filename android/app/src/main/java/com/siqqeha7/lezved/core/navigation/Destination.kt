package com.siqqeha7.lezved.core.navigation

import com.siqqeha7.lezved.domain.model.RoundResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val session: Int) : Screen
    data class GameOver(val result: RoundResult) : Screen
    data object Rooms : Screen
}
