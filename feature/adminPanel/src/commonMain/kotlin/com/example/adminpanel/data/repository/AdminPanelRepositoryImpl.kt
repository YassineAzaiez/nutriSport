package com.example.adminpanel.data.repository

import com.example.adminpanel.data.dataSource.AdminPanelDataSource
import com.example.adminpanel.domain.ProductRequest
import com.example.adminpanel.domain.model.ImageFile
import com.example.adminpanel.domain.repository.AdminPanelRepository
import com.example.data.helpers.ApiResult
import com.example.data.mappers.toDomainError
import com.example.data.mappers.toDomainResult
import com.example.data.mappers.toEntity
import com.example.domain.Result
import com.example.domain.entities.Product

internal class AdminPanelRepositoryImpl(private val dataSource: AdminPanelDataSource) : AdminPanelRepository {
    override suspend fun addProduct(product: ProductRequest): Result<Unit> =
        dataSource.addProduct(product).toDomainResult()

    override suspend fun updateProduct(id: String, product: ProductRequest): Result<Unit> =
        dataSource.updateProduct(id, product).toDomainResult()

    override suspend fun deleteProduct(id: String): Result<Unit> = dataSource.deleteProduct(id).toDomainResult()

    override suspend fun uploadImageToStorage(file: ImageFile, fileName: String): Result<String> =
        when (val result = dataSource.uploadImageToStorage(file, fileName)) {
            is ApiResult.Success -> Result.Success(result.data)
            is ApiResult.Error.Timeout -> Result.Error.Timeout
            is ApiResult.Error.Unknown -> Result.Error.Unknown()
            is ApiResult.Error.FirestoreError -> result.exception.toDomainError()
        }

    override suspend fun deleteImageFromStorage(imageUrl: String): Result<Unit> =
        when (val result = dataSource.deleteImageFromStorage(imageUrl)) {
            is ApiResult.Success -> Result.Success(Unit)
            is ApiResult.Error.Timeout -> Result.Error.Timeout
            is ApiResult.Error.Unknown -> Result.Error.Unknown()
            is ApiResult.Error.FirestoreError -> result.exception.toDomainError()
        }

    override suspend fun getProducts(query: String?): Result<List<Product>> =
        when (val result = dataSource.getProducts(query).toDomainResult()) {
            is Result.Success -> Result.Success(result.data.map { it.toEntity() })
            is Result.Error -> result
        }

    override suspend fun getProductById(id: String): Result<Product> =
        when (val result = dataSource.getProductById(id).toDomainResult()) {
            is Result.Success -> Result.Success(result.data.toEntity())
            is Result.Error -> result
        }
}
