package com.example.data.repository

import com.example.data.dataSource.SharedDataSource
import com.example.data.mappers.toDomainResult
import com.example.data.mappers.toEntity
import com.example.data.mappers.toModel
import com.example.domain.Result
import com.example.domain.entities.CartItemEntity
import com.example.domain.entities.Product
import com.example.domain.repository.SharedRepository
import dev.gitlive.firebase.auth.FirebaseAuth

internal class SharedRepositoryImpl(
    private val sharedDataSource: SharedDataSource,
    private val firebaseAuth: FirebaseAuth,
) : SharedRepository {

    override suspend fun getProductById(id: String): Result<Product> {
        return when (val result = sharedDataSource.getProductById(id).toDomainResult()) {
            is Result.Success -> Result.Success(result.data.toEntity())
            is Result.Error -> result
        }
    }

    override suspend fun getProducts(query: String?, category: String?): Result<List<Product>> {
        return when (val result = sharedDataSource.getProducts(query, category).toDomainResult()) {
            is Result.Success -> Result.Success(result.data.map { it.toEntity() })
            is Result.Error -> result
        }
    }

    override suspend fun addToCart(cartItem: CartItemEntity): Result<Unit> {
        return sharedDataSource.addToCart(firebaseAuth.currentUser?.uid ?: "", cartItem.toModel()).toDomainResult()
    }
}
