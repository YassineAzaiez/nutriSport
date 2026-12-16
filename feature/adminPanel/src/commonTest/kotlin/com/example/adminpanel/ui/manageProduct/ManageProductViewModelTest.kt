package com.example.adminpanel.ui.manageProduct

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import assertk.assertions.matches
import assertk.assertions.single
import com.example.adminpanel.domain.model.ImageFile
import com.example.adminpanel.fakes.FakeAdminPanelRepository
import com.example.adminpanel.fakes.product
import com.example.adminpanel.fakes.validForm
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiAction
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiEvent
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiState
import com.example.adminpanel.ui.manageProduct.uiState.NewProductState
import com.example.adminpanel.ui.manageProduct.uiState.ProductForm
import com.example.adminpanel.ui.manageProduct.uiState.toProductRequest
import com.example.adminpanel.utils.ProductChangeBus
import com.example.domain.Result
import com.example.domain.entities.Product
import com.example.domain.enums.ProductCategory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import nutrisport.feature.adminpanel.generated.resources.Res
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_add_product
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_delete_product
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_load_product
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_retrieve_url
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_update_product
import nutrisport.feature.adminpanel.generated.resources.error_image_deletion
import nutrisport.feature.adminpanel.generated.resources.error_image_selection
import nutrisport.feature.adminpanel.generated.resources.error_image_upload
import nutrisport.feature.adminpanel.generated.resources.error_image_upload_timeout
import nutrisport.feature.adminpanel.generated.resources.image_deleted_successfully
import nutrisport.feature.adminpanel.generated.resources.product_added_successfully
import nutrisport.feature.adminpanel.generated.resources.product_deleted_successfully
import nutrisport.feature.adminpanel.generated.resources.product_updated_successfully
import resource.UiText

@OptIn(ExperimentalCoroutinesApi::class)
class ManageProductViewModelTest {

    private val repository = FakeAdminPanelRepository()
    private val changeBus = ProductChangeBus()
    private val picked = ImageFile("content://media/picked.jpg")

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /** The add form, empty. */
    private fun newProduct() = ManageProductViewModel(repository, productId = null, changeBus = changeBus)

    /** The add form, filled with [form]. */
    private fun adding(form: ProductForm = validForm) = newProduct().apply {
        onAction(ManageProductUiAction.OnStateChange(NewProductState(form = form)))
    }

    /** The edit form of [existing], loaded. */
    private fun opened(existing: Product = product("p1")): ManageProductViewModel {
        repository.productByIdResult = Result.Success(existing)
        return ManageProductViewModel(repository, productId = existing.id, changeBus = changeBus)
    }

    private fun ManageProductViewModel.edit(transform: ProductForm.() -> ProductForm) {
        val state = uiState.value.state
        onAction(ManageProductUiAction.OnStateChange(state.copy(form = state.form.transform())))
    }

    // ---- Adding a product

    @Test
    fun `a new product starts as an empty add form without loading`() {
        val state = ManageProductViewModel(repository, null, ProductChangeBus()).uiState.value

        assertThat(state).isEqualTo(ManageProductUiState())
        assertThat(state.state.isEditMode).isFalse()
        assertThat(repository.calls).isEmpty()
    }

    @Test
    fun `submitting an invalid form shows the field errors and saves nothing`() = runTest {
        val viewModel = adding(validForm.copy(title = "ab"))

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnSubmit)

            assertThat(viewModel.uiState.value.state.showTitleError).isTrue()
            assertThat(viewModel.uiState.value.state.showPriceError).isFalse()
            assertThat(repository.added).isEmpty()
            expectNoEvents()
        }
    }

    @Test
    fun `a successful add saves the form, confirms, resets the form and goes back`() = runTest {
        val viewModel = adding(validForm.copy(title = "  Whey Protein "))

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnSubmit)

            assertThat(awaitItem()).isEqualTo(
                ManageProductUiEvent.ShowSuccess(UiText.Resource(Res.string.product_added_successfully))
            )
            assertThat(viewModel.uiState.value).isEqualTo(ManageProductUiState())
            assertThat(awaitItem()).isEqualTo(ManageProductUiEvent.NavigateBack)
        }
        assertThat(repository.added).single().transform { it.title }.isEqualTo("Whey Protein")
    }

    @Test
    fun `a failure with a server message shows that message and keeps the form`() = runTest {
        repository.addResult = Result.Error.Unknown("Quota exceeded")
        val viewModel = adding()

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnSubmit)

            assertThat(awaitItem()).isEqualTo(
                ManageProductUiEvent.ShowError(UiText.DynamicString("Quota exceeded"))
            )
            expectNoEvents()
        }
        assertThat(viewModel.uiState.value.isLoading).isFalse()
        assertThat(viewModel.uiState.value.state.form).isEqualTo(validForm)
    }

    @Test
    fun `a failure without a usable message shows the generic add error`() = runTest {
        val generic = ManageProductUiEvent.ShowError(UiText.Resource(Res.string.error_failed_to_add_product))
        listOf(Result.Error.Network, Result.Error.Unknown(null), Result.Error.Unknown("   ")).forEach { error ->
            repository.addResult = error
            val viewModel = adding()

            viewModel.uiEvent.test {
                viewModel.onAction(ManageProductUiAction.OnSubmit)

                assertThat(awaitItem(), name = "error=$error").isEqualTo(generic)
            }
            assertThat(viewModel.uiState.value.isLoading, name = "error=$error").isFalse()
        }
    }

    @Test
    fun `submitting twice while saving adds the product once`() {
        repository.pendingAdd = CompletableDeferred()
        val viewModel = adding()

        viewModel.onAction(ManageProductUiAction.OnSubmit)
        assertThat(viewModel.uiState.value.isLoading).isTrue()
        viewModel.onAction(ManageProductUiAction.OnSubmit)
        repository.pendingAdd!!.complete(Result.Success(Unit))

        assertThat(repository.added).hasSize(1)
    }

    @Test
    fun `adding a product refreshes the list`() = runTest {
        adding().onAction(ManageProductUiAction.OnSubmit)

        changeBus.events.test { awaitItem() }
    }

    // ---- Editing and deleting a product

    @Test
    fun `opening a product shows it loading in edit mode until it arrives`() {
        repository.pendingProductById = CompletableDeferred()

        val viewModel = ManageProductViewModel(repository, productId = "p1", changeBus = changeBus)

        assertThat(viewModel.uiState.value.isLoading).isTrue()
        assertThat(viewModel.uiState.value.state.isEditMode).isTrue()
        assertThat(repository.calls).containsExactly("getProductById:p1")
    }

    @Test
    fun `an opened product fills the form with its values and has no changes`() {
        val existing = product("p1").copy(
            category = "creatine",
            weight = 250,
            flavors = listOf("Lemon", "Mango"),
            price = 19.5,
            isNew = true,
            isDiscounted = true
        )

        val state = opened(existing).uiState.value

        assertThat(state.isLoading).isFalse()
        assertThat(state.state.form).isEqualTo(
            ProductForm(
                title = existing.title,
                description = existing.description,
                category = ProductCategory.Creatine,
                weight = "250",
                flavors = listOf("Lemon", "Mango"),
                price = "19.5",
                imageFile = "https://storage/p1.jpg",
                isNew = true,
                isDiscounted = true
            )
        )
        assertThat(state.state.hasChanges).isFalse()
        assertThat(state.state.createdAt).isEqualTo(existing.createdAt)
    }

    @Test
    fun `a product with an unknown category opens as Protein`() {
        val state = opened(product("p1").copy(category = "Gainer")).uiState.value

        assertThat(state.state.form.category).isEqualTo(ProductCategory.Protein)
    }

    @Test
    fun `missing weight, flavours and image open as empty fields`() {
        val form = opened(product("p1").copy(weight = null, flavors = null, thumbnail = null)).uiState.value.state.form

        assertThat(form.weight).isEqualTo("")
        assertThat(form.flavors).isEmpty()
        assertThat(form.imageFile).isEqualTo("")
    }

    @Test
    fun `a failed load shows the server message, or the generic load error, and stops loading`() = runTest {
        mapOf(
            Result.Error.Unknown("Not allowed") to UiText.DynamicString("Not allowed"),
            Result.Error.NotFound to UiText.Resource(Res.string.error_failed_to_load_product)
        ).forEach { (error, message) ->
            val pending = CompletableDeferred<Result<Product>>()
            repository.pendingProductById = pending
            val viewModel = ManageProductViewModel(repository, productId = "p1", changeBus = changeBus)

            viewModel.uiEvent.test {
                pending.complete(error)

                assertThat(awaitItem(), name = "error=$error").isEqualTo(ManageProductUiEvent.ShowError(message))
            }
            assertThat(viewModel.uiState.value.isLoading, name = "error=$error").isFalse()
        }
    }

    @Test
    fun `saving an edit updates the product, confirms, refreshes the list and goes back`() = runTest {
        val viewModel = opened()
        viewModel.edit { copy(price = "35") }

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnSubmit)

            assertThat(awaitItem()).isEqualTo(
                ManageProductUiEvent.ShowSuccess(UiText.Resource(Res.string.product_updated_successfully))
            )
            assertThat(awaitItem()).isEqualTo(ManageProductUiEvent.NavigateBack)
        }
        changeBus.events.test { awaitItem() }
        val (id, request) = repository.updated.single()
        assertThat(id).isEqualTo("p1")
        assertThat(request.price).isEqualTo(35.0)
        assertThat(request.createdAt).isEqualTo(1_000L)
        assertThat(request.modifiedAt).isNotNull()
        assertThat(viewModel.uiState.value.isLoading).isFalse()
    }

    @Test
    fun `an invalid edit shows the field errors and updates nothing`() {
        val viewModel = opened()
        viewModel.edit { copy(description = "short") }

        viewModel.onAction(ManageProductUiAction.OnSubmit)

        assertThat(viewModel.uiState.value.state.showDescriptionError).isTrue()
        assertThat(repository.updated).isEmpty()
    }

    @Test
    fun `a failed update shows the error, stays on screen and does not refresh the list`() = runTest {
        mapOf(
            Result.Error.Unknown("Conflict") to UiText.DynamicString("Conflict"),
            Result.Error.PermissionDenied to UiText.Resource(Res.string.error_failed_to_update_product)
        ).forEach { (error, message) ->
            repository.updateResult = error
            val viewModel = opened()

            viewModel.uiEvent.test {
                viewModel.onAction(ManageProductUiAction.OnSubmit)

                assertThat(awaitItem(), name = "error=$error").isEqualTo(ManageProductUiEvent.ShowError(message))
                expectNoEvents()
            }
            changeBus.events.test { expectNoEvents() }
            assertThat(viewModel.uiState.value.isLoading, name = "error=$error").isFalse()
        }
    }

    @Test
    fun `deleting removes the product, then its image, refreshes the list and goes back`() = runTest {
        val viewModel = opened()

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteProduct)

            assertThat(awaitItem()).isEqualTo(
                ManageProductUiEvent.ShowSuccess(UiText.Resource(Res.string.product_deleted_successfully))
            )
            assertThat(awaitItem()).isEqualTo(ManageProductUiEvent.NavigateBack)
        }
        changeBus.events.test { awaitItem() }
        assertThat(repository.calls.drop(1)).containsExactly("deleteProduct:p1", "deleteImage:https://storage/p1.jpg")
    }

    @Test
    fun `deleting a product without an image only deletes the product`() = runTest {
        val viewModel = opened(product("p1").copy(thumbnail = null))

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteProduct)
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(repository.calls.drop(1)).containsExactly("deleteProduct:p1")
    }

    @Test
    fun `a failed product delete keeps the product image`() = runTest {
        repository.deleteResult = Result.Error.Network
        val viewModel = opened()

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteProduct)
            cancelAndIgnoreRemainingEvents()
        }

        // The product still exists, so its image must too.
        assertThat(repository.calls.filter { it.startsWith("delete") }).containsExactly("deleteProduct:p1")
    }

    @Test
    fun `a failed image delete does not stop the product delete`() = runTest {
        repository.deleteImageResult = Result.Error.Network
        val viewModel = opened()

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteProduct)
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(repository.deleted).containsExactly("p1")
    }

    @Test
    fun `a failed delete shows the error, stays on screen and does not refresh the list`() = runTest {
        mapOf(
            Result.Error.Unknown("Locked") to UiText.DynamicString("Locked"),
            Result.Error.Timeout to UiText.Resource(Res.string.error_failed_to_delete_product)
        ).forEach { (error, message) ->
            repository.deleteResult = error
            val viewModel = opened()

            viewModel.uiEvent.test {
                viewModel.onAction(ManageProductUiAction.OnDeleteProduct)

                assertThat(awaitItem(), name = "error=$error").isEqualTo(ManageProductUiEvent.ShowError(message))
                expectNoEvents()
            }
            changeBus.events.test { expectNoEvents() }
            assertThat(viewModel.uiState.value.isLoading, name = "error=$error").isFalse()
        }
    }

    @Test
    fun `deleting without a product id does nothing`() = runTest {
        val viewModel = ManageProductViewModel(repository, productId = null, changeBus = changeBus)

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteProduct)
            expectNoEvents()
        }

        assertThat(repository.calls).isEmpty()
        assertThat(viewModel.uiState.value.isLoading).isFalse()
    }

    @Test
    fun `submitting twice while saving updates the product once`() {
        repository.pendingUpdate = CompletableDeferred()
        val viewModel = opened()
        viewModel.edit { copy(price = "35") }

        viewModel.onAction(ManageProductUiAction.OnSubmit)
        assertThat(viewModel.uiState.value.isLoading).isTrue()
        viewModel.onAction(ManageProductUiAction.OnSubmit)
        repository.pendingUpdate!!.complete(Result.Success(Unit))

        assertThat(repository.updated).hasSize(1)
    }

    // ---- Product image

    @Test
    fun `no picked file shows the selection error and uploads nothing`() = runTest {
        val viewModel = newProduct()

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnImageSelected(null))

            assertThat(awaitItem()).isEqualTo(
                ManageProductUiEvent.ShowError(UiText.Resource(Res.string.error_image_selection))
            )
        }
        assertThat(repository.uploaded).isEmpty()
        assertThat(viewModel.uiState.value.state.isUploadingImage).isFalse()
    }

    @Test
    fun `the image shows as uploading until the upload finishes`() {
        val upload = CompletableDeferred<Result<String>>()
        repository.pendingUpload = upload
        val viewModel = newProduct()

        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))
        assertThat(viewModel.uiState.value.state.isUploadingImage).isTrue()

        upload.complete(Result.Success("https://storage/new.jpg"))
        assertThat(viewModel.uiState.value.state.isUploadingImage).isFalse()
        assertThat(viewModel.uiState.value.state.uploadingError).isNull()
    }

    @Test
    fun `a new product's image gets a new file name`() {
        newProduct().onAction(ManageProductUiAction.OnImageSelected(picked))

        val (file, name) = repository.uploaded.single()
        assertThat(file).isEqualTo(picked)
        assertThat(name).matches(Regex("product_\\d+\\.jpg"))
    }

    @Test
    fun `a successful upload refreshes the product list`() = runTest {
        newProduct().onAction(ManageProductUiAction.OnImageSelected(picked))

        changeBus.events.test { awaitItem() }
    }

    @Test
    fun `an upload without a download URL shows the URL error`() = runTest {
        repository.uploadResult = Result.Success("")
        val viewModel = newProduct()

        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

        assertThat(viewModel.uiState.value.state.uploadingError).isEqualTo(
            UiText.Resource(Res.string.error_failed_to_retrieve_url)
        )
        assertThat(viewModel.uiState.value.state.isUploadingImage).isFalse()
        changeBus.events.test { expectNoEvents() }
    }

    @Test
    fun `a timed-out upload shows the timeout error and other failures the upload error`() = runTest {
        mapOf(
            Result.Error.Timeout to Res.string.error_image_upload_timeout,
            Result.Error.Network to Res.string.error_image_upload,
            Result.Error.Unknown("quota") to Res.string.error_image_upload
        ).forEach { (error, message) ->
            repository.uploadResult = error
            val viewModel = newProduct()

            viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

            val state = viewModel.uiState.value.state
            assertThat(state.uploadingError, name = "error=$error").isEqualTo(UiText.Resource(message))
            assertThat(state.isUploadingImage, name = "error=$error").isFalse()
        }
        changeBus.events.test { expectNoEvents() }
    }

    @Test
    fun `a new upload clears the previous upload error`() {
        repository.uploadResult = Result.Error.Timeout
        val viewModel = newProduct()
        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

        repository.uploadResult = Result.Success("https://storage/new.jpg")
        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

        assertThat(viewModel.uiState.value.state.uploadingError).isNull()
    }

    @Test
    fun `removing the image of an existing product does not delete it from storage`() = runTest {
        val viewModel = opened()

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteThumbnail)
            expectNoEvents()
        }
        assertThat(repository.calls.filter { it.startsWith("deleteImage") }).isEmpty()
    }

    @Test
    fun `removing the image of an existing product clears it from the form`() {
        val viewModel = opened()

        viewModel.onAction(ManageProductUiAction.OnDeleteThumbnail)

        val state = viewModel.uiState.value.state
        assertThat(state.form.imageFile).isEqualTo("")
        assertThat(state.hasChanges).isTrue()
    }

    @Test
    fun `replacing an existing product's image overwrites its storage file`() {
        val viewModel = opened()

        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

        // The data source reads the storage path from the URL, so the saved file is replaced.
        assertThat(repository.uploaded.single().second).isEqualTo("https://storage/p1.jpg")
    }

    @Test
    fun `a second upload of a new product overwrites the first one`() {
        val viewModel = newProduct()
        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

        assertThat(repository.uploaded.last().second).isEqualTo("https://storage/product.jpg")
    }

    @Test
    fun `removing a new product's uploaded image deletes it from storage and confirms`() = runTest {
        val viewModel = newProduct()
        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteThumbnail)

            assertThat(awaitItem()).isEqualTo(
                ManageProductUiEvent.ShowSuccess(UiText.Resource(Res.string.image_deleted_successfully))
            )
        }
        assertThat(repository.calls.filter { it.startsWith("deleteImage") })
            .containsExactly("deleteImage:https://storage/product.jpg")
        assertThat(viewModel.uiState.value.state.form.imageFile).isEqualTo("")
    }

    @Test
    fun `a failed image delete shows the deletion error`() = runTest {
        repository.deleteImageResult = Result.Error.Network
        val viewModel = newProduct()
        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteThumbnail)

            assertThat(awaitItem()).isEqualTo(
                ManageProductUiEvent.ShowError(UiText.Resource(Res.string.error_image_deletion))
            )
        }
        assertThat(viewModel.uiState.value.state.form.imageFile).isEqualTo("https://storage/product.jpg")
    }

    @Test
    fun `an uploaded image is shown in the form and saved with the product`() {
        val viewModel = adding()

        viewModel.onAction(ManageProductUiAction.OnImageSelected(picked))

        val state = viewModel.uiState.value.state
        // AddProductForm shows state.form.imageFile; the request saves form.imageFile.
        assertThat(state.form.imageFile).isEqualTo("https://storage/product.jpg")
        assertThat(state.toProductRequest().thumbnail).isEqualTo("https://storage/product.jpg")
    }
}
