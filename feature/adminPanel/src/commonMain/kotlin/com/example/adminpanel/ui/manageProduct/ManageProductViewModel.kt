package com.example.adminpanel.ui.manageProduct

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminpanel.domain.model.ImageFile
import com.example.adminpanel.domain.repository.AdminPanelRepository
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiAction
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiEvent
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiState
import com.example.adminpanel.ui.manageProduct.uiState.ProductForm
import com.example.adminpanel.ui.manageProduct.uiState.toProductRequest
import com.example.adminpanel.utils.ProductChangeBus
import com.example.domain.Result
import com.example.domain.enums.ProductCategory
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nutrisport.feature.adminpanel.generated.resources.Res as AdminRes
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_add_product
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_delete_product
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_load_product
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_retrieve_url
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_update_product
import nutrisport.feature.adminpanel.generated.resources.error_image_deletion
import nutrisport.feature.adminpanel.generated.resources.error_image_selection
import nutrisport.feature.adminpanel.generated.resources.error_image_upload
import nutrisport.feature.adminpanel.generated.resources.error_image_upload_timeout
import nutrisport.feature.adminpanel.generated.resources.error_unknown
import nutrisport.feature.adminpanel.generated.resources.image_deleted_successfully
import nutrisport.feature.adminpanel.generated.resources.product_added_successfully
import nutrisport.feature.adminpanel.generated.resources.product_deleted_successfully
import nutrisport.feature.adminpanel.generated.resources.product_updated_successfully
import resource.UiText

class ManageProductViewModel(
    private val repository: AdminPanelRepository,
    private val productId: String?,
    private val changeBus: ProductChangeBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageProductUiState())
    val uiState: StateFlow<ManageProductUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<ManageProductUiEvent>()
    val uiEvent: SharedFlow<ManageProductUiEvent> = _uiEvent.asSharedFlow()

    init {
        if (productId != null) {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                state = _uiState.value.state.copy(
                    productId = productId,
                    isEditMode = true
                )
            )
            getProductById(productId)
        }
    }

    fun onAction(action: ManageProductUiAction) {
        when (action) {
            is ManageProductUiAction.OnStateChange -> {
                _uiState.value = _uiState.value.copy(state = action.state)
            }

            is ManageProductUiAction.OnSubmit -> {
                // A save is already running: a second tap must not save again.
                if (_uiState.value.isLoading) return
                if (_uiState.value.state.isEditMode) {
                    updateProduct()
                } else {
                    addProduct()
                }
            }

            is ManageProductUiAction.OnImageSelected -> {
                uploadImageToStorage(action.file)
            }

            is ManageProductUiAction.OnDeleteThumbnail -> {
                val imageUrl = _uiState.value.state.initialForm.imageFile
                deleteImageFromStorage(imageUrl)
            }

            is ManageProductUiAction.OnDeleteProduct -> {
                deleteProduct()
            }
        }
    }

    private fun getProductById(productId: String) = viewModelScope.launch {
        when (val result = repository.getProductById(productId)) {
            is Result.Success -> {
                val product = result.data
                val form = ProductForm(
                    title = product.title,
                    description = product.description,
                    category = ProductCategory.entries.find {
                        it.name.equals(product.category, ignoreCase = true)
                    } ?: ProductCategory.Protein,
                    weight = product.weight?.toString().orEmpty(),
                    flavors = product.flavors.orEmpty(),
                    price = product.price.toString(),
                    imageFile = product.thumbnail.orEmpty(),
                    isNew = product.isNew,
                    isPopular = product.isPopular,
                    isDiscounted = product.isDiscounted
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        state = it.state.copy(
                            productId = product.id,
                            createdAt = product.createdAt,
                            isEditMode = true,
                            form = form,
                            initialForm = form, // snapshot
                            originalImageFile = form.imageFile
                        )
                    )
                }
            }

            is Result.Error -> {
                _uiState.value = _uiState.value.copy(isLoading = false)
                val msg = (result as? Result.Error.Unknown)?.message
                if (!msg.isNullOrBlank()) {
                    _uiEvent.emit(ManageProductUiEvent.ShowError(UiText.DynamicString(msg)))
                } else {
                    _uiEvent.emit(
                        ManageProductUiEvent.ShowError(
                            UiText.Resource(AdminRes.string.error_failed_to_load_product)
                        )
                    )
                }
            }
        }
    }

    private fun updateProduct() {
        val currentState = _uiState.value
        val validatedState = currentState.state.validate()

        if (!validatedState.isValid) {
            _uiState.value = currentState.copy(state = validatedState)
            return
        }

        val productId = currentState.state.productId
        if (productId.isNullOrBlank()) {
            viewModelScope.launch {
                _uiEvent.emit(
                    ManageProductUiEvent.ShowError(
                        UiText.Resource(AdminRes.string.error_unknown)
                    )
                )
            }
            return
        }

        val productEntity = validatedState.toProductRequest()
        _uiState.value = currentState.copy(isLoading = true)

        viewModelScope.launch {
            when (val result = repository.updateProduct(productId, productEntity)) {
                is Result.Success -> {
                    _uiEvent.emit(
                        ManageProductUiEvent.ShowSuccess(
                            UiText.Resource(AdminRes.string.product_updated_successfully)
                        )
                    )
                    changeBus.notifyChanged()
                    delay(600.milliseconds)
                    _uiEvent.emit(ManageProductUiEvent.NavigateBack)
                }

                is Result.Error -> {
                    val msg = (result as? Result.Error.Unknown)?.message
                    if (!msg.isNullOrBlank()) {
                        _uiEvent.emit(ManageProductUiEvent.ShowError(UiText.DynamicString(msg)))
                    } else {
                        _uiEvent.emit(
                            ManageProductUiEvent.ShowError(
                                UiText.Resource(AdminRes.string.error_failed_to_update_product)
                            )
                        )
                    }
                }
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    private fun addProduct() {
        val currentState = _uiState.value
        val validatedState = currentState.state.validate()

        if (!validatedState.isValid) {
            _uiState.value = currentState.copy(state = validatedState)
            return
        }

        val productEntity = validatedState.toProductRequest()
        _uiState.value = currentState.copy(isLoading = true)

        viewModelScope.launch {
            when (val result = repository.addProduct(productEntity)) {
                is Result.Success -> {
                    _uiEvent.emit(
                        ManageProductUiEvent.ShowSuccess(
                            UiText.Resource(AdminRes.string.product_added_successfully)
                        )
                    )
                    _uiState.value = ManageProductUiState()
                    delay(600.milliseconds)
                    _uiEvent.emit(ManageProductUiEvent.NavigateBack)
                }

                is Result.Error -> {
                    val msg = (result as? Result.Error.Unknown)?.message
                    if (!msg.isNullOrBlank()) {
                        _uiEvent.emit(ManageProductUiEvent.ShowError(UiText.DynamicString(msg)))
                    } else {
                        _uiEvent.emit(
                            ManageProductUiEvent.ShowError(
                                UiText.Resource(AdminRes.string.error_failed_to_add_product)
                            )
                        )
                    }
                }
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    private fun deleteProduct() {
        val currentState = _uiState.value
        val productId = currentState.state.productId
        val imageUrl = currentState.state.initialForm.imageFile

        if (productId.isNullOrBlank()) {
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true)

            when (val result = repository.deleteProduct(productId)) {
                is Result.Success -> {
                    // Only once the product is gone: a failed delete must keep its image.
                    // A failed image delete leaves an unused file, which is not worth an error.
                    if (imageUrl.isNotBlank()) {
                        repository.deleteImageFromStorage(imageUrl)
                    }
                    _uiEvent.emit(
                        ManageProductUiEvent.ShowSuccess(
                            UiText.Resource(AdminRes.string.product_deleted_successfully)
                        )
                    )
                    changeBus.notifyChanged()
                    delay(600.milliseconds)
                    _uiEvent.emit(ManageProductUiEvent.NavigateBack)
                }

                is Result.Error -> {
                    val msg = (result as? Result.Error.Unknown)?.message
                    if (!msg.isNullOrBlank()) {
                        _uiEvent.emit(ManageProductUiEvent.ShowError(UiText.DynamicString(msg)))
                    } else {
                        _uiEvent.emit(
                            ManageProductUiEvent.ShowError(
                                UiText.Resource(AdminRes.string.error_failed_to_delete_product)
                            )
                        )
                    }
                }
            }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    private fun deleteImageFromStorage(imageUrl: String) = viewModelScope.launch {
        if (_uiState.value.state.isEditMode) {
            _uiState.value = _uiState.value.copy(
                state = _uiState.value.state.copy(
                    initialForm = _uiState.value.state.initialForm.copy(imageFile = "")
                )
            )
            return@launch
        }

        when (repository.deleteImageFromStorage(imageUrl)) {
            is Result.Success -> {
                _uiState.value = _uiState.value.copy(
                    state = _uiState.value.state.copy(
                        initialForm = _uiState.value.state.initialForm.copy(imageFile = ""),
                        originalImageFile = ""
                    )
                )
                _uiEvent.emit(
                    ManageProductUiEvent.ShowSuccess(
                        UiText.Resource(AdminRes.string.image_deleted_successfully)
                    )
                )
            }

            is Result.Error -> {
                _uiEvent.emit(
                    ManageProductUiEvent.ShowError(
                        UiText.Resource(AdminRes.string.error_image_deletion)
                    )
                )
            }
        }
    }

    private fun uploadImageToStorage(file: ImageFile?) = viewModelScope.launch {
        if (file == null) {
            _uiEvent.emit(
                ManageProductUiEvent.ShowError(
                    UiText.Resource(AdminRes.string.error_image_selection)
                )
            )
            return@launch
        }

        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            state = currentState.state.copy(
                isUploadingImage = true,
                uploadingError = null
            )
        )

        val imageFileInState = currentState.state.initialForm.imageFile.ifBlank {
            currentState.state.originalImageFile
        }
        val fileName = imageFileInState.ifBlank {
            "product_${Clock.System.now().toEpochMilliseconds()}.jpg"
        }

        when (val result = repository.uploadImageToStorage(file, fileName)) {
            is Result.Success -> {
                val downloadUrl = result.data
                if (downloadUrl.isNotBlank()) {
                    _uiState.value = _uiState.value.copy(
                        state = _uiState.value.state.copy(
                            initialForm = _uiState.value.state.initialForm.copy(imageFile = downloadUrl),
                            originalImageFile = downloadUrl,
                            isUploadingImage = false,
                            uploadingError = null
                        )
                    )
                    changeBus.notifyChanged()
                } else {
                    _uiState.value = _uiState.value.copy(
                        state = _uiState.value.state.copy(
                            isUploadingImage = false,
                            uploadingError = UiText.Resource(AdminRes.string.error_failed_to_retrieve_url)
                        )
                    )
                }
            }

            is Result.Error -> {
                val errorResource = when (result) {
                    is Result.Error.Timeout -> AdminRes.string.error_image_upload_timeout
                    else -> AdminRes.string.error_image_upload
                }
                _uiState.value = _uiState.value.copy(
                    state = _uiState.value.state.copy(
                        isUploadingImage = false,
                        uploadingError = UiText.Resource(errorResource)
                    )
                )
            }
        }
    }
}
