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
import com.example.auth.ui.screens.AuthScreen
import com.example.nutrisport.navigation.Screens
import com.example.nutrisport.navigation.slideTransitions
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.authEntryProvider(modifier: Modifier = Modifier) {
    entry<Screens.Auth>(
        metadata = slideTransitions
    ) { _ ->
        AuthScreen(
            modifier = modifier,
            viewModel = koinViewModel()

        )
    }
}
