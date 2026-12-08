package com.example.cart.domain.usecase

import com.example.cart.domain.repository.CartRepository
import com.example.domain.Result
import com.example.domain.entities.ShippingAddress

class PlaceOrderUseCase(private val cartRepository: CartRepository) {
    suspend operator fun invoke(
        paymentMethod: String,
        totalPrice: Double,
        shippingAddress: ShippingAddress
    ): Result<Unit> = cartRepository.placeOrder(paymentMethod, totalPrice, shippingAddress)
}
