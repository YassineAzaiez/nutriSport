package com.example.categories.ui.categoryProducts

import com.example.domain.entities.Product
import resource.UiText

data class CategoryProductsUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
)
