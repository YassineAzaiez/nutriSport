package com.example.adminpanel.ui.manageProduct.uiState

import dev.gitlive.firebase.storage.File

sealed interface ManageProductUiAction {
    data class OnStateChange(val state: NewProductState) : ManageProductUiAction
    data class OnImageSelected(val file: File?) : ManageProductUiAction
    data object OnDeleteThumbnail : ManageProductUiAction
    data object OnSubmit : ManageProductUiAction
    data object OnDeleteProduct : ManageProductUiAction
}
