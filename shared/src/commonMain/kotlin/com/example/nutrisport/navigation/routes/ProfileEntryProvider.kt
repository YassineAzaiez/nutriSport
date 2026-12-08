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
import com.example.nutrisport.navigation.Screens
import com.example.nutrisport.navigation.slideTransitions
import com.example.profile.ui.ProfileScreen

fun EntryProviderScope<NavKey>.profileEntryProvider(modifier: Modifier = Modifier) {
    entry<Screens.Profile>(
        metadata = slideTransitions
    ) { _ ->
        ProfileScreen(modifier)
    }
}
