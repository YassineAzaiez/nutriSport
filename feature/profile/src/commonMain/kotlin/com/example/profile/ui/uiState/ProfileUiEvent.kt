package com.example.profile.ui.uiState

import resource.UiText

sealed interface ProfileUiEvent {
    data class ShowSuccess(val message: UiText) : ProfileUiEvent
    data class ShowError(val message: UiText) : ProfileUiEvent
}
