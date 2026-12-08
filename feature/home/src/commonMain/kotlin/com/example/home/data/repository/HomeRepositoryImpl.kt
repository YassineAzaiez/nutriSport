package com.example.home.data.repository

import com.example.data.mappers.toEntity
import com.example.data.mappers.toDomainResult
import com.example.domain.Result
import com.example.domain.entities.Product
import com.example.home.data.dataSource.HomeDataSource
import com.example.home.domain.enums.ProductFilterType
import com.example.home.domain.repository.HomeRepository

internal class HomeRepositoryImpl(
    private val homeDataSource: HomeDataSource,
) : HomeRepository {

    private suspend fun fetchProductsByFilter(filterType: ProductFilterType): Result<List<Product>> {
        return when (val result = homeDataSource.getProducts(filterType).toDomainResult()) {
            is Result.Success -> Result.Success(result.data.map { it.toEntity() })
            is Result.Error -> result
        }
    }

    override suspend fun getNewProducts(): Result<List<Product>> {
        return fetchProductsByFilter(ProductFilterType.NEW)
    }

    override suspend fun getDiscountedProducts(): Result<List<Product>> {
        return fetchProductsByFilter(ProductFilterType.DISCOUNTED)
    }
}
