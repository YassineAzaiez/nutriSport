package com.example.data.dataSource

import com.example.data.helpers.ApiResult
import com.example.data.models.CartItemModel
import com.example.data.models.ProductModel

interface SharedDataSource {
    suspend fun getProductById(id: String): ApiResult<ProductModel>
    suspend fun getProducts(query: String? = null, category: String? = null): ApiResult<List<ProductModel>>
    suspend fun addToCart(uid: String, cartItem: CartItemModel): ApiResult<Unit>
}
