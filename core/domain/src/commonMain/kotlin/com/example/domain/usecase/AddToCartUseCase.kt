package com.example.domain.usecase

import com.example.domain.Result
import com.example.domain.entities.CartItemEntity
import com.example.domain.repository.SharedRepository

class AddToCartUseCase(
    private val sharedRepository: SharedRepository,
) {
    suspend operator fun invoke(cartItem: CartItemEntity): Result<Unit> {
        return sharedRepository.addToCart(cartItem)
    }
}
