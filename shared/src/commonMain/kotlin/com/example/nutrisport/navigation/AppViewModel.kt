package com.example.nutrisport.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.domain.repository.AuthentificationRepository
import com.example.cart.domain.usecase.GetCartItemsUseCase
import com.example.domain.cart.CartStateHolder
import com.example.domain.Result
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    private val authentificationRepository: AuthentificationRepository,
    private val getCartItemsUseCase: GetCartItemsUseCase,
    private val cartStateHolder: CartStateHolder,
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean?> = authentificationRepository.isUserLoggedIn
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null,
        )

    val hasItems: StateFlow<Boolean> = cartStateHolder.hasItems

    init {
        refreshCartBadge()
    }

    fun refreshCartBadge() {
        viewModelScope.launch {
            when (val result = getCartItemsUseCase()) {
                is Result.Success -> {
                    cartStateHolder.updateBadge(hasItems = result.data.isNotEmpty())
                }
                is Result.Error -> {
                    cartStateHolder.updateBadge(hasItems = false)
                }
            }
        }
    }

    fun logOut() {
        viewModelScope.launch {
            authentificationRepository.signOut()
            cartStateHolder.updateBadge(hasItems = false)
        }
    }
}
