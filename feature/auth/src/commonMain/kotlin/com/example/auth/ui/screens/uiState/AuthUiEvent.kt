package com.example.auth.ui.screens.uiState

import resource.UiText

sealed interface AuthUiEvent {
    data class ShowSuccess(val message: UiText) : AuthUiEvent
    data class ShowError(val message: UiText) : AuthUiEvent
}
