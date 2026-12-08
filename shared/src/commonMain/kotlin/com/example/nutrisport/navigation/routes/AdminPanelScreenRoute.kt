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
import com.example.nutrisport.navigation.slideTransitions
import com.example.nutrisport.navigation.utils.Navigator
import io.ktor.http.parametersOf
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.adminPanelEntryProvider(navigator: Navigator, modifier: Modifier = Modifier) {
    entry<Screens.AdminPanel>(
        metadata = slideTransitions
    ) { _ ->
        AdminPanelScreen(
            viewModel = koinViewModel(),
            modifier = modifier,
            onGoBack = { navigator.goBack() },
            onAddProductClick = { navigator.navigate(Screens.ManageProduct()) },
            onProductClick = { id -> navigator.navigate(Screens.ManageProduct(productId = id)) }
        )
    }
}

fun EntryProviderScope<NavKey>.manageProductEntryProvider(navigator: Navigator, modifier: Modifier = Modifier) {
    entry<Screens.ManageProduct>(
        metadata = slideTransitions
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
