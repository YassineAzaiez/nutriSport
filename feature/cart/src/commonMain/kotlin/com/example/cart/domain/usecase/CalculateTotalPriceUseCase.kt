package com.example.cart.domain.usecase

import com.example.cart.domain.repository.CartRepository
import com.example.domain.Result

class CalculateTotalPriceUseCase(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(): Result<Double> {
        return cartRepository.calculateTotalPrice()
    }
}
