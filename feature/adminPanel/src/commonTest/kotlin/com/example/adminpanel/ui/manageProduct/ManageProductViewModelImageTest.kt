package com.example.adminpanel.ui.manageProduct

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import assertk.assertions.matches
import com.example.adminpanel.domain.model.ImageFile
import com.example.adminpanel.fakes.FakeAdminPanelRepository
import com.example.adminpanel.fakes.product
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiAction
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiEvent
import com.example.adminpanel.utils.ProductChangeBus
import com.example.domain.Result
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
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_retrieve_url
import nutrisport.feature.adminpanel.generated.resources.error_image_deletion
import nutrisport.feature.adminpanel.generated.resources.error_image_selection
import nutrisport.feature.adminpanel.generated.resources.error_image_upload
import nutrisport.feature.adminpanel.generated.resources.error_image_upload_timeout
import nutrisport.feature.adminpanel.generated.resources.image_deleted_successfully
import resource.UiText

@OptIn(ExperimentalCoroutinesApi::class)
class ManageProductViewModelImageTest {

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

    private fun newProduct() = ManageProductViewModel(repository, productId = null, changeBus = changeBus)

    private fun existingProduct(): ManageProductViewModel {
        repository.productByIdResult = Result.Success(product("p1"))
        return ManageProductViewModel(repository, productId = "p1", changeBus = changeBus)
    }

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
        val viewModel = existingProduct()

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteThumbnail)
            expectNoEvents()
        }
        assertThat(repository.calls.filter { it.startsWith("deleteImage") }).isEmpty()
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
    }
}
