package com.example.categories.ui

import androidx.compose.runtime.Immutable
import com.example.domain.entities.Product
import resource.UiText

@Immutable
data class CategoryProductsScreenUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
)
