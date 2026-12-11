package com.example.adminpanel.ui.manageProduct.uiState

import androidx.compose.runtime.Immutable
import com.example.adminpanel.domain.ProductRequest
import com.example.domain.enums.ProductCategory
import kotlin.time.Clock
import resource.UiText

@Immutable
data class NewProductState(
    val productId: String? = null,
    val createdAt: Long? = null,
    val modifiedAt: Long? = null,
    val isEditMode: Boolean = false,
    val form: ProductForm = ProductForm(),
    val initialForm: ProductForm = form,
    val originalImageFile: String = "",
    val isUploadingImage: Boolean = false,
    val uploadingError: UiText? = null,
    val isFormValidated: Boolean = false
) {
    val isValid get() = form.isValid

    val hasChanges: Boolean
        get() = !isEditMode || form.normalized() != initialForm.normalized()

    val showTitleError get() = isFormValidated && !form.isTitleValid
    val showDescriptionError get() = isFormValidated && !form.isDescriptionValid
    val showCategoryError get() = isFormValidated && !form.isCategoryValid
    val showWeightError get() = isFormValidated && !form.isWeightValid
    val showFlavorsError get() = isFormValidated && !form.isFlavorsValid
    val showPriceError get() = isFormValidated && !form.isPriceValid

    fun validate() = copy(isFormValidated = true)
    fun updateForm(transform: ProductForm.() -> ProductForm) = copy(form = form.transform())
}

@Immutable
data class ProductForm(
    val title: String = "",
    val description: String = "",
    val category: ProductCategory? = ProductCategory.Protein,
    val weight: String = "",
    val flavors: List<String> = emptyList(),
    val price: String = "",
    val imageFile: String = "",
    val isNew: Boolean = false,
    val isPopular: Boolean = false,
    val isDiscounted: Boolean = false
) {
    val isTitleValid get() = title.trim().length in 3..100
    val isDescriptionValid get() = description.trim().length in 10..1000
    val isCategoryValid get() = category != null
    val isWeightValid get() = weight.toIntOrNull()?.let { it > 0 } == true
    val isFlavorsValid get() = flavors.any { it.isNotBlank() }
    val isPriceValid get() = price.toDoubleOrNull()?.let { it.isFinite() && it > 0.0 } == true

    val isValid
        get() = isTitleValid && isDescriptionValid && isCategoryValid &&
            isWeightValid && isFlavorsValid && isPriceValid

    fun normalized() = copy(
        title = title.trim(),
        description = description.trim(),
        flavors = flavors.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    )
}

private const val DEFAULT_THUMBNAIL_URL =
    "https://m.media-amazon.com/images/I/71ufL7Ow-kL._AC_SL1500_.jpg"

fun NewProductState.toProductRequest(): ProductRequest {
    val f = form.normalized()
    return ProductRequest(
        createdAt = createdAt ?: Clock.System.now().toEpochMilliseconds(),
        modifiedAt = if (isEditMode) Clock.System.now().toEpochMilliseconds() else null,
        title = f.title,
        description = f.description,
        thumbnail = f.imageFile.ifBlank { DEFAULT_THUMBNAIL_URL },
        category = (f.category ?: ProductCategory.Protein).name,
        flavors = f.flavors,
        weight = f.weight.toIntOrNull() ?: 0,
        price = f.price.toDoubleOrNull() ?: 0.0,
        isPopular = f.isPopular,
        isDiscounted = f.isDiscounted,
        isNew = f.isNew
    )
}
