package com.example.adminpanel.data.dataSource

import com.example.adminpanel.domain.ProductRequest
import com.example.data.models.ProductModel
import com.example.data.helpers.ApiResult
import dev.gitlive.firebase.storage.File

interface AdminPanelDataSource {
    suspend fun addProduct(product: ProductRequest): ApiResult<Unit>
    suspend fun updateProduct(id: String, product: ProductRequest): ApiResult<Unit>
    suspend fun deleteProduct(id: String): ApiResult<Unit>
    suspend fun uploadImageToStorage(file: File, fileName: String): ApiResult<String>
    suspend fun deleteImageFromStorage(imageUrl: String): ApiResult<Unit>
    suspend fun getProducts(query: String? = null): ApiResult<List<ProductModel>>
    suspend fun getProductById(id: String): ApiResult<ProductModel>
}
