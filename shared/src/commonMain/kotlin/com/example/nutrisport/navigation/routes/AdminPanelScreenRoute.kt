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
import com.example.adminpanel.ui.adminPanel.AdminPanelScreen
import com.example.adminpanel.ui.manageProduct.ManageProductScreen
import com.example.adminpanel.ui.manageProduct.ManageProductViewModel
import com.example.nutrisport.navigation.Screens
import com.example.nutrisport.navigation.utils.Navigator
import io.ktor.http.parametersOf
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.adminPanelEntryProvider(
    navigator: Navigator,
    modifier: Modifier = Modifier,
) {
    entry<Screens.AdminPanel>(
        metadata = NavDisplay.transitionSpec {
            slideInHorizontally(
                initialOffsetX = { 300 },
                animationSpec = tween(300)
            ) togetherWith fadeOut(tween(200))
        } + NavDisplay.popTransitionSpec {
            slideInHorizontally(
                initialOffsetX = { -300 },
                animationSpec = tween(300)
            ) + fadeIn(tween(200)) togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { -300 },
                        animationSpec = tween(300)
                    ) + fadeOut(tween(200))
        }
    ) { _ ->
        AdminPanelScreen(
            viewModel = koinViewModel(),
            modifier = modifier,
            onGoBack = { navigator.goBack() },
            onAddProductClicked = { navigator.navigate(Screens.ManageProduct()) },
        ) { id ->
            navigator.navigate(Screens.ManageProduct(productId = id))
        }
    }
}

fun EntryProviderScope<NavKey>.manageProductEntryProvider(
    navigator: Navigator,
    modifier: Modifier = Modifier,
) {
    entry<Screens.ManageProduct>(
        metadata = NavDisplay.transitionSpec {
            slideInHorizontally(
                initialOffsetX = { 300 },
                animationSpec = tween(300)
            ) togetherWith fadeOut(tween(200))
        } + NavDisplay.popTransitionSpec {
            slideInHorizontally(
                initialOffsetX = { -300 },
                animationSpec = tween(300)
            ) + fadeIn(tween(200)) togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { -300 },
                        animationSpec = tween(300)
                    ) + fadeOut(tween(200))
        }
    ) { key ->

        val viewModel: ManageProductViewModel = koinViewModel(
            parameters = { parametersOf(key.productId) }
        )
        ManageProductScreen(
            modifier = modifier,
            onGoBack = { navigator.goBack() },
            viewModel = viewModel
        )
    }
}
