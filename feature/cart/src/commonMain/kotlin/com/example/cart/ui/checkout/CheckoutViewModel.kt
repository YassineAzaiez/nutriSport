package com.example.cart.ui.checkout

import Countries
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cart.domain.usecase.PlaceOrderUseCase
import com.example.cart.ui.CartStateHolder
import com.example.data.models.ShippingAddressModel
import com.example.domain.Result
import com.example.profile.domain.repository.ProfileRepository
import components.nutriSportForm.NutriSportFromState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import resource.UiText

sealed interface CheckoutUiEvent {
    data class ShowSuccess(val message: UiText) : CheckoutUiEvent
    data class ShowError(val message: UiText) : CheckoutUiEvent
    data object OrderPlaced : CheckoutUiEvent
}

class CheckoutViewModel(
    private val totalPrice: Double,
    private val placeOrderUseCase: PlaceOrderUseCase,
    private val profileRepository: ProfileRepository,
    private val cartStateHolder: CartStateHolder,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState(totalPrice = totalPrice))
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<CheckoutUiEvent>()
    val uiEvent: SharedFlow<CheckoutUiEvent> = _uiEvent.asSharedFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            profileRepository.user
                .onEach { user ->
                    if (user != null) {
                        val isInitialLoad = _uiState.value.user == null
                        val names = user.fullName.split(" ", limit = 2)
                        val firstName = names.getOrNull(0) ?: ""
                        val lastName = names.getOrNull(1) ?: ""

                        val matchingCountry = Countries.entries.find {
                            it.dialCode == user.phoneNumber.dialCode
                        } ?: Countries.Serbia

                        _uiState.update { state ->
                            if (isInitialLoad) {
                                state.copy(
                                    user = user,
                                    formState = NutriSportFromState(
                                        firstName = firstName,
                                        lastName = lastName,
                                        email = user.email,
                                        city = user.city,
                                        postalCode = if (user.postalCode == 0) null else user.postalCode,
                                        address = user.address,
                                        phoneNumber = user.phoneNumber.number,
                                    ),
                                    selectedCountry = matchingCountry,
                                    isLoading = false,
                                )
                            } else {
                                state.copy(user = user, isLoading = false)
                            }
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    fun onFormChange(formState: NutriSportFromState) {
        _uiState.update { it.copy(formState = formState) }
    }

    fun onCountrySelect(country: Countries) {
        _uiState.update { it.copy(selectedCountry = country, isCountryPickerOpen = false) }
    }

    fun onCountryPickerToggle(isOpen: Boolean) {
        _uiState.update { it.copy(isCountryPickerOpen = isOpen) }
    }

    fun onPayWithPayPal() {
        placeOrder("PayPal")
    }

    fun onPayOnDelivery() {
        placeOrder("Pay on Delivery")
    }

    private fun placeOrder(paymentMethod: String) {
        val currentState = _uiState.value
        val validatedForm = currentState.formState.validate()

        if (!validatedForm.isValid) {
            _uiState.update { it.copy(formState = validatedForm) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val shippingAddress = ShippingAddressModel(
                firstName = currentState.formState.firstName,
                lastName = currentState.formState.lastName,
                email = currentState.formState.email,
                city = currentState.formState.city,
                postalCode = currentState.formState.postalCode,
                address = currentState.formState.address,
                phoneNumber = currentState.formState.phoneNumber ?: "",
            )

            val result = placeOrderUseCase(
                paymentMethod = paymentMethod,
                totalPrice = totalPrice,
                shippingAddress = shippingAddress,
            )

            if (result is Result.Success) {
                cartStateHolder.updateBadge(hasItems = false)
                _uiEvent.emit(CheckoutUiEvent.ShowSuccess(UiText.DynamicString("Order placed via $paymentMethod!")))
                _uiEvent.emit(CheckoutUiEvent.OrderPlaced)
            } else {
                _uiEvent.emit(CheckoutUiEvent.ShowError(UiText.DynamicString("Failed to place order")))
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
