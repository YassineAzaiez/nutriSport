package com.example.home.ui.productDetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.Result
import com.example.domain.cart.CartStateHolder
import com.example.domain.entities.CartItemEntity
import com.example.domain.usecase.AddToCartUseCase
import com.example.domain.usecase.GetProductByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductDetailsViewModel(
    private val productId: String,
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val addToCartUseCase: AddToCartUseCase,
    private val cartStateHolder: CartStateHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailsUiState(isLoading = true))
    val uiState: StateFlow<ProductDetailsUiState> = _uiState.asStateFlow()

    init {
        loadProduct()
    }

    fun loadProduct() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getProductByIdUseCase(productId)) {
                is Result.Success -> {
                    val product = result.data
                    val flavors = product.flavors
                    val defaultFlavor = if (flavors?.size == 1) flavors.first() else null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            product = product,
                            selectedFlavor = defaultFlavor
                        )
                    }
                }

                is Result.Error -> {
                    val msg = (result as? Result.Error.Unknown)?.message ?: "Failed to load product"
                    _uiState.update { it.copy(isLoading = false, error = msg) }
                }
            }
        }
    }

    fun incrementQuantity() {
        _uiState.update { it.copy(quantity = it.quantity + 1) }
    }

    fun decrementQuantity() {
        _uiState.update {
            if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else it
        }
    }

    fun selectFlavor(flavor: String) {
        _uiState.update { current ->
            val flavors = current.product?.flavors
            val totalFlavors = flavors?.size ?: 0
            val newFlavor = if (current.selectedFlavor.equals(flavor, ignoreCase = true)) {
                if (totalFlavors == 1) flavor else null
            } else {
                flavor
            }
            current.copy(selectedFlavor = newFlavor)
        }
    }

    fun addToCart() {
        val product = _uiState.value.product ?: return
        val flavors = product.flavors
        val selectedFlavor = _uiState.value.selectedFlavor ?: ""
        val quantity = _uiState.value.quantity

        if (!flavors.isNullOrEmpty() && selectedFlavor.isBlank()) {
            return
        }

        val cartItem = CartItemEntity(
            id = if (selectedFlavor.isBlank()) {
                product.id
            } else {
                "${product.id}_${
                    selectedFlavor.trim().replace("/", "_").lowercase()
                }"
            },
            productId = product.id,
            title = product.title,
            thumbnail = product.thumbnail ?: "",
            priceAtAdd = product.price,
            flavor = selectedFlavor,
            quantity = quantity
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = addToCartUseCase(cartItem)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, isAddedSuccessfully = true) }
                    cartStateHolder.updateBadge(true)
                }

                is Result.Error -> {
                    val msg = (result as? Result.Error.Unknown)?.message ?: "Failed to add to cart"
                    _uiState.update { it.copy(isLoading = false, error = msg) }
                }
            }
        }
    }

    fun resetAddedState() {
        _uiState.update { it.copy(isAddedSuccessfully = false) }
    }
}
