package com.example.cart.data.dataSource

import com.example.data.helpers.ApiResult
import com.example.data.models.CartItemModel
import com.example.data.models.ShippingAddressModel

interface CartDataSource {
    suspend fun getCartItems(uid: String): ApiResult<List<CartItemModel>>
    suspend fun addToCart(uid: String, cartItem: CartItemModel): ApiResult<Unit>
    suspend fun removeFromCart(uid: String, cartItemId: String): ApiResult<Unit>
    suspend fun updateQuantity(uid: String, cartItemId: String, newQuantity: Int): ApiResult<Unit>
    suspend fun clearCart(uid: String): ApiResult<Unit>
    suspend fun calculateTotalPrice(uid: String): ApiResult<Double>
    suspend fun placeOrder(
        uid: String,
        paymentMethod: String,
        totalPrice: Double,
        shippingAddress: ShippingAddressModel,
    ): ApiResult<Unit>
}
