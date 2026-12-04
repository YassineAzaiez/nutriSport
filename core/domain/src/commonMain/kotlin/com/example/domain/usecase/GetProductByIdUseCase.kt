package com.example.domain.usecase

import com.example.domain.Result
import com.example.domain.entities.Product
import com.example.domain.repository.SharedRepository

class GetProductByIdUseCase(
    private val sharedRepository: SharedRepository,
) {
    suspend operator fun invoke(productId: String): Result<Product> {
        return sharedRepository.getProductById(productId)
    }
}
