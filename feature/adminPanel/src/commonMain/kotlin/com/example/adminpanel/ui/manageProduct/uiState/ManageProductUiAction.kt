package com.example.adminpanel.ui.manageProduct.uiState

import com.example.adminpanel.domain.model.ImageFile

sealed interface ManageProductUiAction {
    data class OnStateChange(val state: NewProductState) : ManageProductUiAction
    data class OnImageSelected(val file: ImageFile?) : ManageProductUiAction
    data object OnDeleteThumbnail : ManageProductUiAction
    data object OnSubmit : ManageProductUiAction
    data object OnDeleteProduct : ManageProductUiAction
}
