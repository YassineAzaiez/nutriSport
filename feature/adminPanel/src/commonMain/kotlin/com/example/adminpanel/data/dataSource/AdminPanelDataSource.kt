package com.example.adminpanel.data.dataSource

import com.example.adminpanel.domain.ProductRequest
import com.example.adminpanel.domain.model.ImageFile
import com.example.data.helpers.ApiResult
import com.example.data.models.ProductModel

interface AdminPanelDataSource {
    suspend fun addProduct(product: ProductRequest): ApiResult<Unit>
    suspend fun updateProduct(id: String, product: ProductRequest): ApiResult<Unit>
    suspend fun deleteProduct(id: String): ApiResult<Unit>
    suspend fun uploadImageToStorage(file: ImageFile, fileName: String): ApiResult<String>
    suspend fun deleteImageFromStorage(imageUrl: String): ApiResult<Unit>
    suspend fun getProducts(query: String? = null): ApiResult<List<ProductModel>>
    suspend fun getProductById(id: String): ApiResult<ProductModel>
}
