package com.example.adminpanel.ui.manageProduct

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isTrue
import com.example.adminpanel.fakes.FakeAdminPanelRepository
import com.example.adminpanel.fakes.product
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiAction
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiEvent
import com.example.adminpanel.ui.manageProduct.uiState.ProductForm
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
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_delete_product
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_load_product
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_update_product
import nutrisport.feature.adminpanel.generated.resources.product_deleted_successfully
import nutrisport.feature.adminpanel.generated.resources.product_updated_successfully
import resource.UiText

@OptIn(ExperimentalCoroutinesApi::class)
class ManageProductViewModelEditTest {

    private val repository = FakeAdminPanelRepository()
    private val changeBus = ProductChangeBus()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun opened(existing: Product = product("p1")): ManageProductViewModel {
        repository.productByIdResult = Result.Success(existing)
        return ManageProductViewModel(repository, productId = existing.id, changeBus = changeBus)
    }

    private fun ManageProductViewModel.edit(transform: ProductForm.() -> ProductForm) {
        val state = uiState.value.state
        onAction(ManageProductUiAction.OnStateChange(state.copy(form = state.form.transform())))
    }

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
    fun `deleting removes the image first, then the product, refreshes the list and goes back`() = runTest {
        val viewModel = opened()

        viewModel.uiEvent.test {
            viewModel.onAction(ManageProductUiAction.OnDeleteProduct)

            assertThat(awaitItem()).isEqualTo(
                ManageProductUiEvent.ShowSuccess(UiText.Resource(Res.string.product_deleted_successfully))
            )
            assertThat(awaitItem()).isEqualTo(ManageProductUiEvent.NavigateBack)
        }
        changeBus.events.test { awaitItem() }
        assertThat(repository.calls.drop(1)).containsExactly("deleteImage:https://storage/p1.jpg", "deleteProduct:p1")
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
}
