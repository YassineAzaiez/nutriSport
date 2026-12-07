package com.example.nutrisport.navigation.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import kotlinx.serialization.PolymorphicSerializer

@Composable
fun rememberNavigationState(
    startRoute: NavKey,
    topLevelRoutes: Set<NavKey>,
): NavigationState {

    val allRouteKeys = remember(startRoute, topLevelRoutes) {
        topLevelRoutes + startRoute
    }

    val backStacks = allRouteKeys.associateWith { routeKey ->
        key(routeKey) {
            rememberNavBackStack(navConfig, routeKey)
        }
    }

    val topLevelRoute = rememberSerializable(
        stateSerializer = PolymorphicSerializer(NavKey::class),
        configuration = navConfig
    ) {
        mutableStateOf(startRoute)
    }

    LaunchedEffect(startRoute) {
        if (topLevelRoute.value != startRoute && topLevelRoute.value !in topLevelRoutes) {
            topLevelRoute.value = startRoute
        }
    }

    backStacks.forEach { (key, stack) ->
        if (stack.isEmpty()) {
            stack.add(key)
        }
    }

    if (topLevelRoute.value !in backStacks) {
        topLevelRoute.value = startRoute
    }

    return remember(startRoute, topLevelRoutes, backStacks) {
        NavigationState(
            startRoute = startRoute,
            topLevelRoute = topLevelRoute,
            backStacks = backStacks,
        )
    }
}


@Stable
class NavigationState(
    val startRoute: NavKey,
    topLevelRoute: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>,
) {
    var topLevelRoute: NavKey by topLevelRoute

    val currentBackStack: List<NavKey>
        get() {
            val stack = backStacks[topLevelRoute]
            return if (!stack.isNullOrEmpty()) {
                stack
            } else {
                backStacks[startRoute]?.takeIf { it.isNotEmpty() } ?: listOf(startRoute)
            }
        }


    internal fun displayedKeys(): List<NavKey> =
        if (topLevelRoute == startRoute) listOf(startRoute)
        else listOf(startRoute, topLevelRoute)
}


