package com.example.home.domain.repository

import com.example.domain.Result
import com.example.domain.entities.Product

interface HomeRepository {
    suspend fun getNewProducts(): Result<List<Product>>
    suspend fun getDiscountedProducts(): Result<List<Product>>
}
