package com.example.domain.repository

import com.example.domain.Result
import com.example.domain.entities.CartItemEntity
import com.example.domain.entities.Product

interface SharedRepository {
    suspend fun getProductById(id: String): Result<Product>
    suspend fun getProducts(query: String? = null, category: String? = null): Result<List<Product>>
    suspend fun addToCart(cartItem: CartItemEntity): Result<Unit>
}
