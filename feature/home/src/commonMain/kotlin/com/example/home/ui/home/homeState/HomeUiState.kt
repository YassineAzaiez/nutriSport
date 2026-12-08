package com.example.home.ui.home.homeState

import com.example.domain.entities.Product

data class HomeUiState(
    val newProducts: SectionState<Product> = SectionState(isLoading = true),
    val discountedProducts: SectionState<Product> = SectionState(isLoading = true),
)