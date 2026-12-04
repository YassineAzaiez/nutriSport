package com.example.home.ui.productDetails

import com.example.domain.entities.Product

data class ProductDetailsUiState(
    val isLoading: Boolean = false,
    val product: Product? = null,
    val quantity: Int = 1,
    val selectedFlavor: String? = null,
    val error: String? = null,
    val isAddedSuccessfully: Boolean = false,
)
