package com.example.cart.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cart.domain.usecase.CalculateTotalPriceUseCase
import com.example.cart.domain.usecase.GetCartItemsUseCase
import com.example.cart.domain.usecase.RemoveFromCartUseCase
import com.example.cart.domain.usecase.UpdateCartItemQuantityUseCase
import com.example.domain.cart.CartStateHolder
import com.example.domain.Result
import com.example.domain.retryWithExponentialBackoff
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.error_remove_item
import nutrisport.core.systemdesign.generated.resources.error_update_quantity
import resource.UiText
import kotlin.time.Duration.Companion.milliseconds

class CartViewModel(
    private val getCartItemsUseCase: GetCartItemsUseCase,
    private val removeFromCartUseCase: RemoveFromCartUseCase,
    private val updateCartItemQuantityUseCase: UpdateCartItemQuantityUseCase,
    private val calculateTotalPriceUseCase: CalculateTotalPriceUseCase,
    private val cartStateHolder: CartStateHolder,
) : ViewModel() {

    private companion object {
        const val QUANTITY_DEBOUNCE_MS = 300L
    }

    private val quantityJobs = mutableMapOf<String, Job>()

    private val _events = Channel<CartEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        _uiState
            .map { it.cartItems.isNotEmpty() }
            .distinctUntilChanged()
            .onEach(cartStateHolder::updateBadge)
            .launchIn(viewModelScope)

        loadCart()
    }

    fun loadCart() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val itemsResult = getCartItemsUseCase()

            _uiState.update { state ->
                when (itemsResult) {
                    is Result.Success -> {
                        state.copy(
                            cartItems = itemsResult.data,
                            isLoading = false,
                        )
                    }

                    is Result.Error -> {
                        val errorMessage = when (itemsResult) {
                            is Result.Error.Unknown -> itemsResult.message ?: "Failed to load cart"
                            is Result.Error.Network -> "Network error"
                            is Result.Error.Timeout -> "Timeout"
                            is Result.Error.NotFound -> "Not found"
                            is Result.Error.PermissionDenied -> "Permission denied"
                        }
                        state.copy(
                            isLoading = false,
                            error = UiText.DynamicString(errorMessage),
                        )
                    }
                }
            }
        }
    }

    fun onCheckoutClick(onNavigateToCheckout: (Double) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val priceResult = retryWithExponentialBackoff { calculateTotalPriceUseCase() }) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onNavigateToCheckout(priceResult.data)
                }

                is Result.Error -> {
                    val errorMessage = when (priceResult) {
                        is Result.Error.Unknown -> priceResult.message ?: "Failed to calculate total price"
                        is Result.Error.Network -> "Network error"
                        is Result.Error.Timeout -> "Request timed out"
                        is Result.Error.NotFound -> "Cart not found"
                        is Result.Error.PermissionDenied -> "Permission denied"
                    }
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(CartEvent.ShowError(UiText.DynamicString(errorMessage)))
                }
            }
        }
    }

    fun incrementQuantity(cartItemId: String) {
        val item = _uiState.value.cartItems.firstOrNull { it.id == cartItemId } ?: return
        changeQuantity(cartItemId, item.quantity + 1)
    }

    fun decrementQuantity(cartItemId: String) {
        val item = _uiState.value.cartItems.firstOrNull { it.id == cartItemId } ?: return
        changeQuantity(cartItemId, item.quantity - 1)
    }

    fun changeQuantity(cartItemId: String, newQuantity: Int) {
        updateLocalQuantity(cartItemId, newQuantity)

        quantityJobs[cartItemId]?.cancel()
        quantityJobs[cartItemId] = viewModelScope.launch {
            delay(QUANTITY_DEBOUNCE_MS.milliseconds)

            when (updateCartItemQuantityUseCase(cartItemId, newQuantity)) {
                is Result.Success -> return@launch
                else -> {
                    loadCart()
                    _events.send(CartEvent.ShowError(UiText.Resource(Res.string.error_update_quantity)))
                }
            }
        }
    }

    private fun updateLocalQuantity(cartItemId: String, quantity: Int) {
        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.map { item ->
                    if ((item.id == cartItemId) || (item.productId == cartItemId)) {
                        item.copy(quantity = quantity)
                    } else {
                        item
                    }
                },
            )
        }
    }

    fun removeItem(cartItemId: String) {
        quantityJobs[cartItemId]?.cancel()

        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.filterNot { it.id == cartItemId || it.productId == cartItemId }
            )
        }

        viewModelScope.launch {
            when (removeFromCartUseCase(cartItemId)) {
                is Result.Success -> Unit
                else -> {
                    loadCart()
                    _events.send(CartEvent.ShowError(UiText.Resource(Res.string.error_remove_item)))
                }
            }
        }
    }
}
