package com.example.adminpanel.ui.manageProduct.uiState

import resource.UiText

sealed interface ManageProductUiEvent {
    data class ShowSuccess(val message: UiText) : ManageProductUiEvent
    data class ShowError(val message: UiText) : ManageProductUiEvent
    data object NavigateBack : ManageProductUiEvent
}
