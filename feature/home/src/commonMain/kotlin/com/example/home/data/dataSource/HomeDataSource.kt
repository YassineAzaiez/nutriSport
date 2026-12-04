package com.example.home.data.dataSource

import com.example.data.helpers.ApiResult
import com.example.data.models.ProductModel
import com.example.home.domain.enums.ProductFilterType

interface HomeDataSource {
    suspend fun getProducts(filterType: ProductFilterType): ApiResult<List<ProductModel>>
}
