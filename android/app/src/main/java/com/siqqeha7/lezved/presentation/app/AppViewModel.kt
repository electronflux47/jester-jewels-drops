package com.siqqeha7.lezved.presentation.app

import androidx.lifecycle.ViewModel
import com.siqqeha7.lezved.core.navigation.Screen
import com.siqqeha7.lezved.domain.model.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayDeque<Screen>()
    private var session = 0

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun navigate(target: Screen) {
        backStack.addLast(_screen.value)
        _screen.value = target
    }

    fun startRound() {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        session += 1
        _screen.value = Screen.Game(session)
    }

    fun finishRound(result: RoundResult) {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        _screen.value = Screen.GameOver(result)
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }
}
