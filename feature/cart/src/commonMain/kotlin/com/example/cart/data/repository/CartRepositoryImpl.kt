package com.example.cart.data.repository

import com.example.cart.data.dataSource.CartDataSource
import com.example.data.mappers.toEntity
import com.example.data.mappers.toModel
import com.example.cart.domain.repository.CartRepository
import com.example.data.mappers.toDomainResult
import com.example.domain.entities.ShippingAddress
import com.example.domain.Result
import com.example.domain.entities.CartItemEntity
import dev.gitlive.firebase.auth.FirebaseAuth

internal class CartRepositoryImpl(
    private val cartDataSource: CartDataSource,
    private val firebaseAuth: FirebaseAuth,
) : CartRepository {


    override suspend fun getCartItems(): Result<List<CartItemEntity>> {

        return when (val result =
            cartDataSource.getCartItems(firebaseAuth.currentUser?.uid ?: "").toDomainResult()) {
            is Result.Success -> Result.Success(result.data.map { it.toEntity() })
            is Result.Error -> result
        }
    }

    override suspend fun addToCart(cartItem: CartItemEntity): Result<Unit> {

        return cartDataSource.addToCart(firebaseAuth.currentUser?.uid ?: "", cartItem.toModel())
            .toDomainResult()
    }

    override suspend fun removeFromCart(cartItemId: String): Result<Unit> {

        return cartDataSource.removeFromCart(firebaseAuth.currentUser?.uid ?: "", cartItemId)
            .toDomainResult()
    }

    override suspend fun updateQuantity(cartItemId: String, newQuantity: Int): Result<Unit> {

        return cartDataSource.updateQuantity(
            firebaseAuth.currentUser?.uid ?: "",
            cartItemId,
            newQuantity
        ).toDomainResult()
    }

    override suspend fun clearCart(): Result<Unit> {

        return cartDataSource.clearCart(firebaseAuth.currentUser?.uid ?: "").toDomainResult()
    }

    override suspend fun calculateTotalPrice(): Result<Double> {

        return cartDataSource.calculateTotalPrice(firebaseAuth.currentUser?.uid ?: "")
            .toDomainResult()
    }

    override suspend fun placeOrder(
        paymentMethod: String,
        totalPrice: Double,
        shippingAddress: ShippingAddress,
    ): Result<Unit> {
        return cartDataSource.placeOrder(
            uid = firebaseAuth.currentUser?.uid ?: "",
            paymentMethod = paymentMethod,
            totalPrice = totalPrice,
            shippingAddress = shippingAddress.toModel(),
        ).toDomainResult()
    }
}
