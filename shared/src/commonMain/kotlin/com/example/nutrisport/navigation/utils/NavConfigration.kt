package com.example.nutrisport.navigation.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.home.ui.model.BottomBarDestination
import com.example.nutrisport.navigation.Screens
import kotlin.collections.plus
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.cart_title
import nutrisport.core.systemdesign.generated.resources.categories_title
import nutrisport.core.systemdesign.generated.resources.home_title
import nutrisport.core.systemdesign.generated.resources.profile_text
import org.jetbrains.compose.resources.StringResource

@OptIn(ExperimentalSerializationApi::class)
val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclassesOfSealed<Screens>()
        }
    }
}

@Composable
fun NavigationState.toEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): SnapshotStateList<NavEntry<NavKey>> {
    val decoratedEntries = backStacks.mapValues { (_, stack) ->
        val decorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberViewModelStoreNavEntryDecorator()
        )
        rememberDecoratedNavEntries(
            backStack = stack,
            entryDecorators = decorators,
            entryProvider = entryProvider
        )
    }

    val stacksInUse =
        if (topLevelRoute == startRoute) {
            listOf(startRoute)
        } else {
            listOf(startRoute, topLevelRoute)
        }

    return stacksInUse
        .flatMap { decoratedEntries[it].orEmpty() }
        .toMutableStateList()
}

val topLevelDestination = setOf<NavKey>(Screens.Home, Screens.Cart, Screens.Categories)
val destinationWithTopAppBar = topLevelDestination + Screens.Profile
val destinationWithBottomBar = topLevelDestination

val NavKey.bottomBarDestination: BottomBarDestination
    get() = when (this) {
        Screens.Home -> BottomBarDestination.Home
        Screens.Cart -> BottomBarDestination.Cart
        Screens.Categories -> BottomBarDestination.Categories
        else -> BottomBarDestination.Home
    }

val NavKey.title: StringResource
    get() = when (this) {
        Screens.Home -> Res.string.home_title
        Screens.Cart -> Res.string.cart_title
        Screens.Categories -> Res.string.categories_title
        Screens.Profile -> Res.string.profile_text
        else -> Res.string.home_title
    }

val BottomBarDestination.screen: NavKey
    get() = when (this) {
        BottomBarDestination.Home -> Screens.Home
        BottomBarDestination.Cart -> Screens.Cart
        BottomBarDestination.Categories -> Screens.Categories
    }
