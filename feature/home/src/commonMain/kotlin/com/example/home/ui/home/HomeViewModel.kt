package com.example.home.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.Result
import com.example.domain.entities.Product
import com.example.home.domain.repository.HomeRepository
import com.example.home.ui.home.homeState.HomeUiState
import com.example.home.ui.home.homeState.SectionState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nutrisport.feature.home.generated.resources.Res as HomeRes
import nutrisport.feature.home.generated.resources.error_failed_to_load_products
import resource.UiText

class HomeViewModel(
    private val homeRepository: HomeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            launch {
                loadFeatured()
            }
            launch {
                loadDiscounted()
            }
        }
    }

    private suspend fun loadSection(
        fetch: suspend () -> Result<List<Product>>,
        update: ((SectionState<Product>) -> SectionState<Product>) -> Unit,
    ) {
        update { it.copy(isLoading = true, error = null) }

        when (val result = fetch()) {
            is Result.Success -> update {
                SectionState(data = result.data, isLoading = false, error = null)
            }

            is Result.Error -> update {
                it.copy(
                    isLoading = false,
                    error = UiText.Resource(HomeRes.string.error_failed_to_load_products)
                )
            }
        }
    }

    fun retryFeatured() {
        viewModelScope.launch { loadFeatured() }
    }

    fun retryDiscounted() {
        viewModelScope.launch { loadDiscounted() }
    }

    private suspend fun loadFeatured() = loadSection(
        fetch = homeRepository::getNewProducts,
        update = { t -> _uiState.update { it.copy(newProducts = t(it.newProducts)) } }
    )

    private suspend fun loadDiscounted() = loadSection(
        fetch = homeRepository::getDiscountedProducts,
        update = { t -> _uiState.update { it.copy(discountedProducts = t(it.discountedProducts)) } }
    )


}
