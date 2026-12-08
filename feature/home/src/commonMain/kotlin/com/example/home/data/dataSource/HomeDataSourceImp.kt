package com.example.home.data.dataSource

import com.example.data.helpers.ApiResult
import com.example.data.helpers.COLLECTION_PRODUCTS
import com.example.data.helpers.fireBaseService.FireBaseServiceApi
import com.example.data.helpers.fireBaseService.FirestoreApiException
import com.example.data.models.ProductModel
import com.example.home.domain.enums.ProductFilterType
import dev.gitlive.firebase.firestore.Direction

internal class HomeDataSourceImp(
    private val fireBaseService: FireBaseServiceApi,
) : HomeDataSource {
    override suspend fun getProducts(filterType: ProductFilterType): ApiResult<List<ProductModel>> {
        return try {
            val list = fireBaseService.getAllInCollection(
                COLLECTION_PRODUCTS,
                strategy = ProductModel.serializer(),
            ) { collection ->
                val query = when (filterType) {
                    ProductFilterType.NEW -> collection.where { "isNew" equalTo true }
                    ProductFilterType.DISCOUNTED -> collection.where { "isDiscounted" equalTo true }
                }
                query.orderBy("createdAt", Direction.DESCENDING)
            }
            ApiResult.Success(list)
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }
}
