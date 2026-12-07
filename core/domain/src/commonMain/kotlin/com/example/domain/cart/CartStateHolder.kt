package com.example.domain.cart

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CartStateHolder {
    private val _hasItems = MutableStateFlow(false)
    val hasItems: StateFlow<Boolean> = _hasItems.asStateFlow()

    fun updateBadge(hasItems: Boolean) {
        _hasItems.value = hasItems
    }
}
