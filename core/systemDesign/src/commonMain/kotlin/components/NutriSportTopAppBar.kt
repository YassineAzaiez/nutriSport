package components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.back
import nutrisport.core.systemdesign.generated.resources.close_menu
import nutrisport.core.systemdesign.generated.resources.open_menu
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import resource.Resource
import theme.NutriSportTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutriSportQuantityTopAppBar(
    title: String,
    quantity: Int,
    onQuantityIncrement: () -> Unit,
    onQuantityDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    onGoBack: (() -> Unit)? = null,
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.displayMedium,
            )
        },
        navigationIcon = {
            onGoBack?.let { callback ->
                IconButton(onClick = callback) {
                    Icon(
                        painter = painterResource(Resource.Icon.BackArrow),
                        contentDescription = stringResource(Res.string.back),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        actions = {
            NutriSportQuantityStepper(
                quantity = quantity,
                onIncrement = onQuantityIncrement,
                onDecrement = onQuantityDecrement,
                modifier = Modifier.padding(end = 12.dp)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface,
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutriSportTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    onGoBack: (() -> Unit)? = null,
    centerTitle: Boolean = false,
    windowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    actions: @Composable RowScope.() -> Unit = {},
) {
    val navigationIcon: @Composable () -> Unit = {
        onGoBack?.let { callback ->
            IconButton(onClick = callback) {
                Icon(
                    painter = painterResource(Resource.Icon.BackArrow),
                    contentDescription = stringResource(Res.string.back),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }

    val titleContent: @Composable () -> Unit = {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.displayMedium,
        )
    }

    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        scrolledContainerColor = MaterialTheme.colorScheme.surface,
        navigationIconContentColor = MaterialTheme.colorScheme.primary,
        titleContentColor = MaterialTheme.colorScheme.primary,
        actionIconContentColor = MaterialTheme.colorScheme.primary,
    )

    if (centerTitle) {
        CenterAlignedTopAppBar(
            modifier = modifier,
            windowInsets = windowInsets,
            title = titleContent,
            navigationIcon = navigationIcon,
            actions = actions,
            colors = colors,
        )
    } else {
        TopAppBar(
            modifier = modifier,
            windowInsets = windowInsets,
            title = titleContent,
            navigationIcon = navigationIcon,
            actions = actions,
            colors = colors,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutriSportSearchTopAppBar(
    title: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isSearchActive: Boolean,
    onSearchActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onGoBack: (() -> Unit)? = null,
    placeholder: String = "Search product by title...",
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (isSearchActive) {
        SearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onSearch = { onSearchActiveChange(false) },
                    expanded = false,
                    onExpandedChange = onSearchActiveChange,
                    placeholder = { Text(placeholder) },
                    leadingIcon = {
                        IconButton(onClick = {
                            onSearchQueryChange("")
                            onSearchActiveChange(false)
                        }) {
                            Icon(
                                painter = painterResource(Resource.Icon.BackArrow),
                                contentDescription = "Close search",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    painter = painterResource(Resource.Icon.Close),
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    },
                )
            },
            expanded = false,
            onExpandedChange = onSearchActiveChange,
            modifier = modifier.fillMaxWidth().padding(bottom = 12.dp),
        ) {
            // Content when search is expanded if needed
        }
    } else {
        NutriSportTopAppBar(
            title = title,
            modifier = modifier,
            onGoBack = onGoBack,
            actions = {
                IconButton(onClick = { onSearchActiveChange(true) }) {
                    Icon(
                        painter = painterResource(Resource.Icon.Search),
                        contentDescription = "Open search",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                actions()
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutriSportNavigationTopAppBar(
    title: String,
    isBottomBarVisible: Boolean,
    isDrawerOpened: Boolean,
    onNavigationIconClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val titleBias by animateFloatAsState(
        targetValue = if (isBottomBarVisible) 0f else -1f,
        label = "titleBias",
    )

    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = BiasAlignment(
                    horizontalBias = titleBias,
                    verticalBias = 0f,
                ),
            ) {
                AnimatedContent(
                    targetState = title,
                    label = "titleAnimation",
                ) { targetTitle ->
                    Text(
                        text = targetTitle,
                        style = MaterialTheme.typography.displayMedium,
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavigationIconClick) {
                Icon(
                    painter = painterResource(
                        when {
                            !isBottomBarVisible -> Resource.Icon.BackArrow
                            isDrawerOpened -> Resource.Icon.Close
                            else -> Resource.Icon.Menu
                        },
                    ),
                    contentDescription = stringResource(
                        when {
                            !isBottomBarVisible -> Res.string.back
                            isDrawerOpened -> Res.string.close_menu
                            else -> Res.string.open_menu
                        },
                    ),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface,
            navigationIconContentColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.primary,
            actionIconContentColor = MaterialTheme.colorScheme.primary,
        ),
    )
}

@Preview(name = "Light Mode")
@Composable
private fun NutriSportTopAppBarLightPreview() {
    NutriSportTheme(darkTheme = false) {
        Surface {
            Column {
                NutriSportTopAppBar(
                    title = "Admin Panel",
                    onGoBack = {},
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(
                                painter = painterResource(Resource.Icon.Search),
                                contentDescription = "Search",
                            )
                        }
                    },
                )
            }
        }
    }
}

@Preview(name = "Dark Mode")
@Composable
private fun NutriSportTopAppBarDarkPreview() {
    NutriSportTheme(darkTheme = true) {
        Surface {
            Column {
                NutriSportTopAppBar(
                    title = "Admin Panel",
                    onGoBack = {},
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(
                                painter = painterResource(Resource.Icon.Search),
                                contentDescription = "Search",
                            )
                        }
                    },
                )
            }
        }
    }
}

@Preview(name = "Light Mode")
@Composable
private fun NutriSportNavigationTopAppBarLightPreview() {
    NutriSportTheme(darkTheme = false) {
        Surface {
            Column {
                NutriSportNavigationTopAppBar(
                    title = "NutriSport",
                    isBottomBarVisible = true,
                    isDrawerOpened = false,
                    onNavigationIconClick = {},
                )
            }
        }
    }
}

@Preview(name = "Dark Mode")
@Composable
private fun NutriSportNavigationTopAppBarDarkPreview() {
    NutriSportTheme(darkTheme = true) {
        Surface {
            Column {
                NutriSportNavigationTopAppBar(
                    title = "NutriSport",
                    isBottomBarVisible = true,
                    isDrawerOpened = false,
                    onNavigationIconClick = {},
                )
            }
        }
    }
}

@Preview(name = "Search TopAppBar - Collapsed Light")
@Composable
private fun NutriSportSearchTopAppBarLightPreview() {
    NutriSportTheme(darkTheme = false) {
        Surface {
            Column {
                NutriSportSearchTopAppBar(
                    title = "Admin Panel",
                    searchQuery = "",
                    onSearchQueryChange = {},
                    isSearchActive = false,
                    onSearchActiveChange = {},
                    onGoBack = {},
                )
            }
        }
    }
}

@Preview(name = "Search TopAppBar - Active Light")
@Composable
private fun NutriSportSearchTopAppBarActiveLightPreview() {
    NutriSportTheme(darkTheme = true) {
        Surface {
            Column {
                NutriSportSearchTopAppBar(
                    title = "Admin Panel",
                    searchQuery = "Protein",
                    onSearchQueryChange = {},
                    isSearchActive = true,
                    onSearchActiveChange = {},
                    onGoBack = {},
                )
            }
        }
    }
}
