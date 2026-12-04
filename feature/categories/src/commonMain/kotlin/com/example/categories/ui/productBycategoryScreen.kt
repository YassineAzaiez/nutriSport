package com.example.categories.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import components.ErrorCard
import components.NutriSportSearchTopAppBar
import components.ProductCard

@Composable
fun ProductsByCategoryScreen(
    modifier: Modifier = Modifier,
    categoryName: String,
    viewModel: CategoryProductsViewModel,
    onGoBack: () -> Unit,
    onProductClick: (productId: String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            NutriSportSearchTopAppBar(
                title = categoryName.uppercase(),
                searchQuery = state.searchQuery,
                onSearchQueryChange = viewModel::onSearchQueryChanged,
                isSearchActive = state.isSearchActive,
                onSearchActiveChange = viewModel::toggleSearch,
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
                        ErrorCard(message = state.error?.asStringComposable() ?: "Error loading products")
                        TextButton(onClick = viewModel::loadProducts) {
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                state.products.isEmpty() -> {
                    ErrorCard(message = "No products found in this category.")
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.products,
                            key = { it.id },
                        ) { product ->
                            ProductCard(
                                product = product,
                                onClick = onProductClick,
                            )
                        }
                    }
                }
            }
        }
    }
}
