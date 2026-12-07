package com.example.nutrisport.navigation.utils

import androidx.navigation3.runtime.NavKey
import com.example.nutrisport.navigation.Screens
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class Navigator(val state: NavigationState) {

    private val _reselectEvents = MutableSharedFlow<NavKey>(extraBufferCapacity = 1)
    val reselectEvents = _reselectEvents.asSharedFlow()

    fun navigate(route: NavKey) {
        if (route in state.backStacks.keys) {
            state.topLevelRoute = route
        } else {
            state.backStacks[state.topLevelRoute]?.add(route)
        }
    }

    fun onReselect(route: NavKey) {
        _reselectEvents.tryEmit(route)
    }

    fun resetStacks() {
        state.backStacks.forEach { (key, stack) ->
            when {
                stack.isEmpty() -> stack.add(key)
                stack.first() != key -> {
                    stack.clear()
                    stack.add(key)
                }
                else -> while (stack.size > 1) stack.removeAt(stack.lastIndex)
            }
        }
    }

    private fun resetAndSwitchTo(route: NavKey) {
        require(route in state.backStacks.keys) {
            "$route must be a key of backStacks"
        }
        resetStacks()
        state.topLevelRoute = route
    }

    fun onLogin(homeRoute: NavKey = Screens.Home) = resetAndSwitchTo(homeRoute)

    fun onLogout(authRoute: NavKey = Screens.Auth) = resetAndSwitchTo(authRoute)

    fun goBack() {
        val currentStack = state.backStacks[state.topLevelRoute] ?: return

        if (currentStack.size > 1) {

            currentStack.removeAt(currentStack.lastIndex)
        } else if (state.topLevelRoute != state.startRoute) {

            state.topLevelRoute = state.startRoute
        }

    }
}
