package com.example.adminpanel.ui.manageProduct

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import assertk.assertions.single
import com.example.adminpanel.fakes.FakeAdminPanelRepository
import com.example.adminpanel.fakes.validForm
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiAction
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiEvent
import com.example.adminpanel.ui.manageProduct.uiState.ManageProductUiState
import com.example.adminpanel.ui.manageProduct.uiState.NewProductState
import com.example.adminpanel.ui.manageProduct.uiState.ProductForm
import com.example.adminpanel.utils.ProductChangeBus
import com.example.domain.Result
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import nutrisport.feature.adminpanel.generated.resources.Res
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_add_product
import nutrisport.feature.adminpanel.generated.resources.product_added_successfully
import resource.UiText

@OptIn(ExperimentalCoroutinesApi::class)
class ManageProductViewModelAddTest {

    private val repository = FakeAdminPanelRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(form: ProductForm = validForm) =
        ManageProductViewModel(repository, productId = null, changeBus = ProductChangeBus()).apply {
            onAction(ManageProductUiAction.OnStateChange(NewProductState(form = form)))
        }

    @Test
    fun `a new product starts as an empty add form without loading`() {
        val state = ManageProductViewModel(repository, null, ProductChangeBus()).uiState.value

        assertThat(state).isEqualTo(ManageProductUiState())
        assertThat(state.state.isEditMode).isFalse()
        assertThat(repository.calls).isEmpty()
    }

    @Test
    fun `submitting an invalid form shows the field errors and saves nothing`() = runTest {
        val viewModel = viewModel(validForm.copy(title = "ab"))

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
        val viewModel = viewModel(validForm.copy(title = "  Whey Protein "))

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
        val viewModel = viewModel()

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
            val viewModel = viewModel()

            viewModel.uiEvent.test {
                viewModel.onAction(ManageProductUiAction.OnSubmit)

                assertThat(awaitItem(), name = "error=$error").isEqualTo(generic)
            }
            assertThat(viewModel.uiState.value.isLoading, name = "error=$error").isFalse()
        }
    }
}
