package com.example.domain.usecase

import com.example.domain.Result
import com.example.domain.entities.Product
import com.example.domain.repository.SharedRepository

class GetProductsUseCase(
    private val sharedRepository: SharedRepository,
) {
    suspend operator fun invoke(query: String? = null, category: String? = null): Result<List<Product>> {
        return sharedRepository.getProducts(query = query, category = category)
    }
}
