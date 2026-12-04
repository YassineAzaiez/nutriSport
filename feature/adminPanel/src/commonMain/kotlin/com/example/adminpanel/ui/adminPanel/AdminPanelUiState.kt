package com.example.adminpanel.ui.adminPanel

import androidx.compose.runtime.Immutable
import com.example.domain.entities.Product
import resource.UiText

@Immutable
data class AdminPanelUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
)
