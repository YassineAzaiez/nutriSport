package com.example.adminpanel.ui.adminPanel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminpanel.domain.repository.AdminPanelRepository
import com.example.adminpanel.utils.ProductChangeBus
import com.example.domain.Result
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nutrisport.feature.adminpanel.generated.resources.Res as AdminRes
import nutrisport.feature.adminpanel.generated.resources.error_failed_to_load_products
import resource.UiText

@OptIn(FlowPreview::class)
class AdminPanelViewModel(private val repository: AdminPanelRepository, private val changeBus: ProductChangeBus) :
    ViewModel() {

    private val _uiState = MutableStateFlow(AdminPanelUiState())
    val uiState: StateFlow<AdminPanelUiState> = _uiState.asStateFlow()

    // null = no search: every product is shown.
    private val searchQueryFlow = MutableStateFlow<String?>(null)

    // Only the latest load may write the list: an older, slower one is cancelled.
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            changeBus.events.collect { loadProducts() }
        }
        viewModelScope.launch {
            // Also does the first load: a StateFlow emits its current value at once.
            searchQueryFlow.collect { loadProducts() }
        }
    }

    fun loadProducts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (
                val result =
                    repository.getProducts(query = searchQueryFlow.value)
            ) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        products = result.data
                    )
                }

                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = UiText.Resource(AdminRes.string.error_failed_to_load_products)
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        searchQueryFlow.value = query.ifBlank { null }
    }

    fun toggleSearch(active: Boolean) {
        if (!active) {
            _uiState.value = _uiState.value.copy(isSearchActive = false, searchQuery = "")
            searchQueryFlow.value = null
        } else {
            _uiState.value = _uiState.value.copy(isSearchActive = true)
        }
    }
}
