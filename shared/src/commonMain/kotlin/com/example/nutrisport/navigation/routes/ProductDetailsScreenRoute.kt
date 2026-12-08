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
import com.example.home.ui.productDetails.ProductDetailsScreen
import com.example.home.ui.productDetails.ProductDetailsViewModel
import com.example.nutrisport.navigation.Screens
import com.example.nutrisport.navigation.slideTransitions
import com.example.nutrisport.navigation.utils.Navigator
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.productDetailsEntryProvider(navigator: Navigator, modifier: Modifier = Modifier) {
    entry<Screens.ProductDetails>(
        metadata = slideTransitions
    ) { key ->
        val screen = key as Screens.ProductDetails
        val viewModel: ProductDetailsViewModel = koinViewModel(parameters = { parametersOf(screen.productId) })
        ProductDetailsScreen(
            modifier = modifier,
            viewModel = viewModel,
            onGoBack = { navigator.goBack() }
        )
    }
}
