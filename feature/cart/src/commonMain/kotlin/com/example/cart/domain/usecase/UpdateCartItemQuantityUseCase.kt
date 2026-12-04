package com.example.cart.domain.usecase

import com.example.cart.domain.repository.CartRepository
import com.example.domain.Result

class UpdateCartItemQuantityUseCase(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(cartItemId: String, newQuantity: Int): Result<Unit> {
        return cartRepository.updateQuantity(cartItemId, newQuantity)
    }
}
