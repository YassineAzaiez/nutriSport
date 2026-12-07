package com.example.nutrisport.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.home.domain.enums.CustomDrawerState
import com.example.home.domain.enums.DrawerItem
import com.example.home.domain.enums.isOpened
import com.example.home.domain.enums.toggle
import com.example.home.ui.components.AppBottomBar
import com.example.home.ui.components.CustomDrawer
import com.example.nutrisport.navigation.routes.adminPanelEntryProvider
import com.example.nutrisport.navigation.routes.authEntryProvider
import com.example.nutrisport.navigation.routes.cartEntryProvider
import com.example.nutrisport.navigation.routes.categoriesEntryProvider
import com.example.nutrisport.navigation.routes.categoryProductsEntryProvider
import com.example.nutrisport.navigation.routes.checkoutEntryProvider
import com.example.nutrisport.navigation.routes.homeEntryProvider
import com.example.nutrisport.navigation.routes.manageProductEntryProvider
import com.example.nutrisport.navigation.routes.profileEntryProvider
import com.example.nutrisport.navigation.routes.productDetailsEntryProvider
import com.example.nutrisport.navigation.utils.NavigationState
import com.example.nutrisport.navigation.utils.Navigator
import com.example.nutrisport.navigation.utils.bottomBarDestination
import com.example.nutrisport.navigation.utils.destinationWithBottomBar
import com.example.nutrisport.navigation.utils.destinationWithTopAppBar
import com.example.nutrisport.navigation.utils.rememberNavigationState
import com.example.nutrisport.navigation.utils.screen
import com.example.nutrisport.navigation.utils.title
import com.example.nutrisport.navigation.utils.toEntries
import com.example.nutrisport.navigation.utils.topLevelDestination
import components.NutriSportNavigationTopAppBar
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import utils.noRippleClickable

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    appViewModel: AppViewModel = koinViewModel(),
) {
    val isLoggedIn by appViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val hasItems by appViewModel.hasItems.collectAsStateWithLifecycle()

    AppNavigationContent(
        isLoggedIn = isLoggedIn,
        hasItems = hasItems,
        onLogoutClicked = { appViewModel.logOut() },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppNavigationContent(
    isLoggedIn: Boolean?,
    hasItems: Boolean,
    onLogoutClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isLoggedIn == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        )
        return
    }

    val startRoute = if (isLoggedIn) Screens.Home else Screens.Auth

    val navigationState = rememberNavigationState(
        startRoute = startRoute,
        topLevelRoutes = topLevelDestination,
    )
    val navigator = remember(navigationState) { Navigator(navigationState) }

    val currentRoute = navigationState.currentBackStack.last()
    val isBottomBarVisible = currentRoute in destinationWithBottomBar
    val showTopBar = currentRoute in destinationWithTopAppBar

    val entryProvider = remember(navigator) {
        entryProvider {
            authEntryProvider()
            homeEntryProvider(navigator)
            cartEntryProvider(navigator)
            checkoutEntryProvider(navigator)
            categoriesEntryProvider(navigator)
            categoryProductsEntryProvider(navigator)
            profileEntryProvider()
            adminPanelEntryProvider(navigator)
            manageProductEntryProvider(navigator)
            productDetailsEntryProvider(navigator)
        }
    }

    var drawerState by remember { mutableStateOf(CustomDrawerState.Closed) }

    val drawerProgress = animateFloatAsState(
        targetValue = if (drawerState.isOpened()) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "drawerProgress",
    )

    val surface = MaterialTheme.colorScheme.surface
    val background = MaterialTheme.colorScheme.background

    var previousLoggedIn by rememberSaveable { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(isLoggedIn) {
        val previous = previousLoggedIn
        if (previous != null && previous != isLoggedIn) {
            if (isLoggedIn) {
                navigator.onLogin(Screens.Home)
            } else {
                navigator.onLogout(Screens.Auth)
            }
        }
        previousLoggedIn = isLoggedIn
    }


    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background)
    ) {

        Box(modifier = Modifier.systemBarsPadding()) {
            CustomDrawer { drawerItem ->
                when (drawerItem) {
                    DrawerItem.SignOut -> {
                        drawerState = CustomDrawerState.Closed
                        onLogoutClicked()
                    }

                    DrawerItem.Profile -> {
                        drawerState = CustomDrawerState.Closed
                        navigator.navigate(Screens.Profile)
                    }

                    DrawerItem.Admin -> {
                        drawerState = CustomDrawerState.Closed
                        navigator.navigate(Screens.AdminPanel)
                    }

                    else -> {}
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = drawerProgress.value
                    translationX = p * (size.width / 1.5f)
                    scaleX = 1f - 0.1f * p
                    scaleY = 1f - 0.1f * p
                    shape = RoundedCornerShape(20.dp.toPx() * p)
                    clip = true
                    shadowElevation = 20.dp.toPx() * p
                }
                .background(surface)
        ) {
            Scaffold(
                bottomBar = {
                    if (isBottomBarVisible) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(all = 12.dp)
                        ) {
                            AppBottomBar(
                                currentDestination = currentRoute.bottomBarDestination,
                                hasItems = hasItems,
                                onNavigateToDestination = { selectedDestination ->
                                    navigator.navigate(selectedDestination.screen)
                                }
                            )
                        }
                    }
                },
                topBar = {
                    if (showTopBar) {
                        NutriSportNavigationTopAppBar(
                            title = stringResource(currentRoute.title),
                            isBottomBarVisible = isBottomBarVisible,
                            isDrawerOpened = drawerState.isOpened(),
                            onNavigationIconClick = {
                                if (!isBottomBarVisible) {
                                    navigator.goBack()
                                } else {
                                    drawerState = drawerState.toggle()
                                }
                            },
                        )
                    }
                },

                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground,
            ) { innerPadding ->
                NavigationHost(
                    modifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                    navigationState = navigationState,
                    navigator = navigator,
                    entryProvider = entryProvider,
                )
            }
            if (drawerState.isOpened()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .noRippleClickable { drawerState = CustomDrawerState.Closed }
                )
            }
        }

    }
}

@Composable
private fun NavigationHost(
    navigationState: NavigationState,
    navigator: Navigator,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
    modifier: Modifier = Modifier,
) {
    val entries = navigationState.toEntries(entryProvider)

    NavDisplay(
        modifier = modifier.fillMaxSize(),
        entries = entries,
        onBack = { navigator.goBack() },
    )
}