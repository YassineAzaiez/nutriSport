package com.example.adminpanel.ui.adminPanel

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.example.adminpanel.fakes.FakeAdminPanelRepository
import com.example.adminpanel.fakes.product
import com.example.adminpanel.utils.ProductChangeBus
import com.example.domain.Result
import com.example.domain.entities.Product
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import nutrisport.feature.adminpanel.generated.resources.Res
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_load_products
import resource.UiText

@OptIn(ExperimentalCoroutinesApi::class)
class AdminPanelViewModelTest {

    private val repository = FakeAdminPanelRepository()
    private val changeBus = ProductChangeBus()
    private val loadError = UiText.Resource(Res.string.error_failed_to_load_products)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = AdminPanelViewModel(repository, changeBus)

    @Test
    fun `opening the screen shows every product without a query`() {
        repository.productsResult = Result.Success(listOf(product("a"), product("b")))

        val state = viewModel().uiState.value

        assertThat(state.products).containsExactly(product("a"), product("b"))
        assertThat(state.isLoading).isFalse()
        assertThat(state.error).isNull()
        assertThat(repository.productQueries.last()).isNull()
    }

    @Test
    fun `an empty catalogue is a loaded empty list not an error`() {
        val state = viewModel().uiState.value

        assertThat(state.products).isEmpty()
        assertThat(state.error).isNull()
        assertThat(state.isLoading).isFalse()
    }

    @Test
    fun `a failed load shows the load error and stops loading`() {
        repository.productsResult = Result.Error.Network

        val state = viewModel().uiState.value

        assertThat(state.error).isEqualTo(loadError)
        assertThat(state.isLoading).isFalse()
    }

    @Test
    fun `a failed refresh keeps the products already shown`() {
        repository.productsResult = Result.Success(listOf(product("a")))
        val viewModel = viewModel()

        repository.productsResult = Result.Error.Timeout
        viewModel.loadProducts()

        assertThat(viewModel.uiState.value.products).containsExactly(product("a"))
        assertThat(viewModel.uiState.value.error).isEqualTo(loadError)
    }

    @Test
    fun `a successful retry clears the previous error`() {
        repository.productsResult = Result.Error.Unknown("offline")
        val viewModel = viewModel()

        repository.productsResult = Result.Success(listOf(product("a")))
        viewModel.loadProducts()

        assertThat(viewModel.uiState.value.error).isNull()
        assertThat(viewModel.uiState.value.products).containsExactly(product("a"))
    }

    @Test
    fun `typing a query shows it and reloads with exactly what was typed`() {
        val viewModel = viewModel()

        viewModel.onSearchQueryChanged("Whey 🍫")

        assertThat(viewModel.uiState.value.searchQuery).isEqualTo("Whey 🍫")
        assertThat(repository.productQueries.last()).isEqualTo("Whey 🍫")
    }

    @Test
    fun `clearing the query by typing reloads without a query`() {
        val viewModel = viewModel()
        viewModel.onSearchQueryChanged("whey")

        viewModel.onSearchQueryChanged("")

        assertThat(repository.productQueries.last()).isNull()
    }

    @Test
    fun `opening search does not reload or change the query`() {
        val viewModel = viewModel()
        val loadsBefore = repository.productQueries.size

        viewModel.toggleSearch(true)

        assertThat(viewModel.uiState.value.isSearchActive).isTrue()
        assertThat(viewModel.uiState.value.searchQuery).isEqualTo("")
        assertThat(repository.productQueries.size).isEqualTo(loadsBefore)
    }

    @Test
    fun `closing search clears the query and reloads every product`() {
        val viewModel = viewModel()
        viewModel.toggleSearch(true)
        viewModel.onSearchQueryChanged("whey")

        viewModel.toggleSearch(false)

        assertThat(viewModel.uiState.value.isSearchActive).isFalse()
        assertThat(viewModel.uiState.value.searchQuery).isEqualTo("")
        assertThat(repository.productQueries.last()).isNull()
    }

    @Test
    fun `a product change elsewhere reloads the list`() {
        val viewModel = viewModel()
        repository.productsResult = Result.Success(listOf(product("new")))

        changeBus.notifyChanged()

        assertThat(viewModel.uiState.value.products).containsExactly(product("new"))
    }

    @Test
    fun `a slow result for an old query does not replace the newer query's results`() {
        val slowWhey = CompletableDeferred<Result<List<Product>>>()
        repository.pendingProducts["whey"] = slowWhey
        repository.productsResult = Result.Success(listOf(product("bar", "Protein Bar")))
        val viewModel = viewModel()

        viewModel.onSearchQueryChanged("whey")
        viewModel.onSearchQueryChanged("bar")
        slowWhey.complete(Result.Success(listOf(product("whey"))))

        assertThat(viewModel.uiState.value.searchQuery).isEqualTo("bar")
        assertThat(viewModel.uiState.value.products).containsExactly(product("bar", "Protein Bar"))
        assertThat(viewModel.uiState.value.isLoading).isFalse()
    }

    @Test
    fun `opening the screen loads the products once`() {
        viewModel()

        assertThat(repository.productQueries).containsExactly(null)
    }

    @Test
    fun `typing only spaces does not reload the list`() {
        val viewModel = viewModel()

        viewModel.onSearchQueryChanged("   ")

        assertThat(viewModel.uiState.value.searchQuery).isEqualTo("   ")
        assertThat(repository.productQueries).containsExactly(null)
    }
}
