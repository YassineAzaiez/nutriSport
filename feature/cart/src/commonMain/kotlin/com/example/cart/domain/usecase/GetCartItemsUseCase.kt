package com.example.cart.domain.usecase

import com.example.cart.domain.repository.CartRepository
import com.example.domain.Result
import com.example.domain.entities.CartItemEntity

class GetCartItemsUseCase(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(): Result<List<CartItemEntity>> {
        return cartRepository.getCartItems()
    }
}
