package com.example.cart.ui

import com.example.domain.entities.CartItemEntity
import resource.UiText

data class CartUiState(
    val cartItems: List<CartItemEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null,
)
