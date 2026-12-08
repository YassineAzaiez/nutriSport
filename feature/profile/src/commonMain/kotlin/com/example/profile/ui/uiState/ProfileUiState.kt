package com.example.profile.ui.uiState

import enums.Countries
import com.example.domain.entities.CustomerEntity
import components.nutriSportForm.NutriSportFromState

data class ProfileUiState(
    val user: CustomerEntity? = null,
    val formState: NutriSportFromState = NutriSportFromState(),
    val selectedCountry: Countries = Countries.Serbia,
    val isCountryPickerOpen: Boolean = false,
    val isLoading: Boolean = false,
)
