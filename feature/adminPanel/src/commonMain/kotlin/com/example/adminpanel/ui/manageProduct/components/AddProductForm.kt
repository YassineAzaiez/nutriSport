package com.example.adminpanel.ui.manageProduct.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.adminpanel.ui.manageProduct.components.ImagePicker
import com.example.adminpanel.ui.manageProduct.uiState.NewProductState
import com.example.domain.enums.ProductCategory
import components.CustomTextField
import components.NutriSportButton
import nutrisport.feature.adminpanel.generated.resources.Res
import nutrisport.feature.adminpanel.generated.resources.add_product_button
import nutrisport.feature.adminpanel.generated.resources.update_product_button
import org.jetbrains.compose.resources.stringResource
import resource.Resource

@Composable
fun AddProductScreenContent(
    state: NewProductState,
    onStateChange: (NewProductState) -> Unit,
    onPickImage: () -> Unit,
    onDeleteImage: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    isSaving: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 12.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ImagePicker(
                modifier = Modifier.fillMaxWidth(),
                image = state.form.imageFile.takeIf { it.isNotBlank() },
                isLoading = state.isUploadingImage,
                errorMessage = state.uploadingError?.asStringComposable(),
                onPick = onPickImage,
                onDelete = onDeleteImage,
                onRetry = onPickImage
            )
            CustomTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.form.imageFile,
                onValueChange = { onStateChange(state.copy(form = state.form.copy(title = it))) },
                placeholder = "Title",
                error = state.showTitleError
            )
            CustomTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp),
                value = state.form.description,
                onValueChange = { onStateChange(state.copy(form = state.form.copy(description = it))) },
                placeholder = "Description",
                expanded = true,
                error = state.showDescriptionError
            )
            CustomDropdown(
                modifier = Modifier.fillMaxWidth(),
                items = ProductCategory.entries,
                selectedItem = state.form.category,
                onItemSelect = { onStateChange(state.copy(form = state.form.copy(category = it))) },
                itemLabel = { it.name },
                placeholder = "Category",
                error = state.showCategoryError
            )
            CustomTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.form.weight,
                onValueChange = {
                    onStateChange(
                        state.copy(
                            form = state.form.copy(
                                weight = it.filter(
                                    Char::isDigit
                                )
                            )
                        )
                    )
                },
                placeholder = "Weight",
                error = state.showWeightError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            CustomTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.form.flavors.joinToString(","),
                onValueChange = {
                    onStateChange(
                        state.copy(
                            form = state.form.copy(
                                flavors = it.split(
                                    ","
                                )
                            )
                        )
                    )
                },
                placeholder = "Flavors",
                error = state.showFlavorsError
            )
            CustomTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.form.price,
                onValueChange = { onStateChange(state.copy(form = state.form.copy(price = it))) },
                placeholder = "Price",
                error = state.showPriceError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            SwitchRow(
                label = "New",
                checked = state.form.isNew,
                onCheckedChange = { onStateChange(state.copy(form = state.form.copy(isNew = it))) }
            )
            SwitchRow(
                label = "Popular",
                checked = state.form.isPopular,
                onCheckedChange = { onStateChange(state.copy(form = state.form.copy(isPopular = it))) }
            )
            SwitchRow(
                label = "Discounted",
                checked = state.form.isDiscounted,
                onCheckedChange = { onStateChange(state.copy(form = state.form.copy(isDiscounted = it))) }
            )

            Spacer(modifier = Modifier.height(80.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topEnd = 12.dp, topStart = 12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(all = 16.dp)
        ) {
            NutriSportButton(
                modifier = Modifier.fillMaxWidth(),
                text = if (state.isEditMode) {
                    stringResource(Res.string.update_product_button)
                } else {
                    stringResource(
                        Res.string.add_product_button
                    )
                },
                icon = Resource.Icon.Plus,
                enabled = !isSaving && (!state.isEditMode || state.hasChanges),
                onClick = {
                    if (state.isValid) onSubmit() else onStateChange(state.validate())
                }
            )
        }
    }
}
