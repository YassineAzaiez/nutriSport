package com.example.cart.ui.checkout

import enums.Countries
import androidx.compose.runtime.Immutable
import com.example.domain.entities.CustomerEntity
import components.nutriSportForm.NutriSportFromState
import resource.UiText

@Immutable
data class CheckoutUiState(
    val totalPrice: Double = 0.0,
    val formState: NutriSportFromState = NutriSportFromState(),
    val selectedCountry: Countries = Countries.Serbia,
    val isCountryPickerOpen: Boolean = false,
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val user: CustomerEntity? = null,
)
