package com.example.cart.domain.repository

import com.example.data.models.ShippingAddressModel
import com.example.domain.entities.CartItemEntity
import com.example.domain.Result

interface CartRepository {
    suspend fun getCartItems(): Result<List<CartItemEntity>>
    suspend fun addToCart(cartItem: CartItemEntity): Result<Unit>
    suspend fun removeFromCart(cartItemId: String): Result<Unit>
    suspend fun updateQuantity(cartItemId: String, newQuantity: Int): Result<Unit>
    suspend fun clearCart(): Result<Unit>
    suspend fun calculateTotalPrice(): Result<Double>
    suspend fun placeOrder(
        paymentMethod: String,
        totalPrice: Double,
        shippingAddress: ShippingAddressModel,
    ): Result<Unit>
}
