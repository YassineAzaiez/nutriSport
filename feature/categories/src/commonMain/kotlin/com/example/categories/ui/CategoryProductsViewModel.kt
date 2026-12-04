package com.example.categories.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.Result
import com.example.domain.usecase.GetProductsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import resource.UiText

class CategoryProductsViewModel(
    private val categoryName: String,
    private val getProductsUseCase: GetProductsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryProductsScreenUiState())
    val uiState: StateFlow<CategoryProductsScreenUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    init {
        loadProducts()

        viewModelScope.launch {
            searchQueryFlow.collect { loadProducts() }
        }

    }


    fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val query = _uiState.value.searchQuery.ifEmpty { null }
            when (val result = getProductsUseCase(query = query, category = categoryName)) {
                is Result.Success -> {
                    _uiState.update { it.copy(products = result.data, isLoading = false) }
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
        _uiState.value = _uiState.value.copy(searchQuery = query)
        searchQueryFlow.value = query
    }

    fun toggleSearch(active: Boolean) {
        if (!active) {
            _uiState.value = _uiState.value.copy(isSearchActive = false, searchQuery = "")
            searchQueryFlow.value = ""
        } else {
            _uiState.value = _uiState.value.copy(isSearchActive = true)
        }
    }
}
