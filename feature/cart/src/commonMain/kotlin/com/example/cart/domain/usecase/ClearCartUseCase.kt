package com.example.cart.domain.usecase

import com.example.cart.domain.repository.CartRepository
import com.example.domain.Result

class ClearCartUseCase(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(): Result<Unit> {
        return cartRepository.clearCart()
    }
}
