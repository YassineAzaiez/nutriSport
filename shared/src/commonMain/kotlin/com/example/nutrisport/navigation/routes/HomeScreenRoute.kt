package com.example.nutrisport.navigation.routes

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import com.example.home.ui.home.HomeScreen
import com.example.nutrisport.navigation.Screens
import com.example.nutrisport.navigation.slideTransitions
import com.example.nutrisport.navigation.utils.Navigator
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.homeEntryProvider(navigator: Navigator, modifier: Modifier = Modifier) {
    entry<Screens.Home>(
        metadata = slideTransitions
    ) { _ ->
        HomeScreen(
            modifier = modifier,
            homeViewModel = koinViewModel(),
            navigateToDetails = { productId ->
                navigator.navigate(Screens.ProductDetails(productId))
            }
        )
    }
}
