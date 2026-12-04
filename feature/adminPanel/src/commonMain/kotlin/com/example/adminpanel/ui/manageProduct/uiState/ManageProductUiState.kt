package com.example.adminpanel.ui.manageProduct.uiState

data class ManageProductUiState(
    val state: NewProductState = NewProductState(),
    val isLoading: Boolean = false,
)
