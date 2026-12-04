package com.example.adminpanel.ui.adminPanel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import components.ErrorCard
import components.NutriSportSearchTopAppBar
import components.ProductCard
import nutrisport.feature.adminpanel.generated.resources.Res
import nutrisport.feature.adminpanel.generated.resources.add_icon_description
import nutrisport.feature.adminpanel.generated.resources.admin_panel_title
import nutrisport.feature.adminpanel.generated.resources.no_products_found
import nutrisport.feature.adminpanel.generated.resources.retry
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import resource.Resource


@Composable
fun AdminPanelScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminPanelViewModel,
    onGoBack: () -> Unit,
    onAddProductClicked: () -> Unit,
    oProductClicked: (productId: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    AdminPanelContent(
        modifier = modifier,
        state = uiState,
        onRetry = { viewModel.loadProducts() },
        onGoBack = onGoBack,
        onAddProductClicked = onAddProductClicked,
        oProductClicked = oProductClicked,
        onOpenSearch = { viewModel.toggleSearch(true) },
        onCloseSearch = { viewModel.toggleSearch(false) },
        onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
    )
}


@Composable
private fun AdminPanelContent(
    modifier: Modifier = Modifier,
    state: AdminPanelUiState,
    onRetry: () -> Unit,
    onGoBack: () -> Unit,
    onAddProductClicked: () -> Unit,
    oProductClicked: (productId: String) -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProductClicked,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.secondary,
                content = {
                    Icon(
                        painter = painterResource(Resource.Icon.Plus),
                        contentDescription = stringResource(Res.string.add_icon_description),
                    )
                },
            )
        },
        topBar = {
            NutriSportSearchTopAppBar(
                title = stringResource(Res.string.admin_panel_title),
                searchQuery = state.searchQuery,
                onSearchQueryChange = onSearchQueryChanged,
                isSearchActive = state.isSearchActive,
                onSearchActiveChange = { active ->
                    if (active) onOpenSearch() else onCloseSearch()
                },
                onGoBack = onGoBack,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            when {
                state.isLoading && state.products.isEmpty() -> {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }

                (state.error != null) && state.products.isEmpty() -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ErrorCard(message = state.error.asStringComposable())
                        TextButton(onClick = onRetry) {
                            Text(
                                text = stringResource(Res.string.retry),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                state.products.isEmpty() -> {
                    ErrorCard(message = stringResource(Res.string.no_products_found))

                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.products,
                            key = { it.id },
                        ) { product ->
                            ProductCard(
                                product = product,
                                onClick = oProductClicked
                            )
                        }
                    }
                }
            }
        }
    }
}
