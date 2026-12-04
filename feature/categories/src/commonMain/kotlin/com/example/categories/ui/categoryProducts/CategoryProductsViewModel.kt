package com.example.categories.ui.categoryProducts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminpanel.domain.repository.AdminPanelRepository
import com.example.domain.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import resource.UiText

class CategoryProductsViewModel(
    private val categoryName: String,
    private val adminPanelRepository: AdminPanelRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryProductsUiState())
    val uiState: StateFlow<CategoryProductsUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = adminPanelRepository.getProducts(query = _uiState.value.searchQuery.ifEmpty { null })) {
                is Result.Success -> {
                    val filtered = result.data.filter { product ->
                        product.category.equals(categoryName, ignoreCase = true)
                    }
                    _uiState.update { it.copy(products = filtered, isLoading = false) }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = UiText.DynamicString("Failed to load products"),
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadProducts()
    }

    fun toggleSearch(active: Boolean) {
        if (!active) {
            _uiState.update { it.copy(isSearchActive = false, searchQuery = "") }
            loadProducts()
        } else {
            _uiState.update { it.copy(isSearchActive = true) }
        }
    }
}
