package com.example.adminpanel.domain.repository

import com.example.adminpanel.domain.ProductRequest
import com.example.domain.Result
import com.example.domain.entities.Product
import dev.gitlive.firebase.storage.File

interface AdminPanelRepository {
    suspend fun addProduct(product: ProductRequest): Result<Unit>
    suspend fun updateProduct(id: String, product: ProductRequest): Result<Unit>
    suspend fun deleteProduct(id: String): Result<Unit>
    suspend fun uploadImageToStorage(file: File, fileName: String): Result<String>
    suspend fun deleteImageFromStorage(imageUrl: String): Result<Unit>
    suspend fun getProducts(query: String? = null): Result<List<Product>>
    suspend fun getProductById(id: String): Result<Product>
}
