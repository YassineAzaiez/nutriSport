package com.example.cart.domain.usecase

import com.example.cart.domain.repository.CartRepository
import com.example.data.models.ShippingAddressModel
import com.example.domain.Result

class PlaceOrderUseCase(
    private val cartRepository: CartRepository,
) {
    suspend operator fun invoke(
        paymentMethod: String,
        totalPrice: Double,
        shippingAddress: ShippingAddressModel,
    ): Result<Unit> {
        return cartRepository.placeOrder(paymentMethod, totalPrice, shippingAddress)
    }
}
