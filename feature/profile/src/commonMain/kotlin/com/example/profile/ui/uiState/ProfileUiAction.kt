package com.example.profile.ui.uiState

import enums.Countries
import components.nutriSportForm.NutriSportFromState

sealed interface ProfileUiAction {
    data class OnFormChange(val formState: NutriSportFromState) : ProfileUiAction
    data class OnCountrySelect(val country: Countries) : ProfileUiAction
    data class OnCountryPickerToggle(val isOpen: Boolean) : ProfileUiAction
    data object OnUpdateClick : ProfileUiAction
}
