package com.example.profile.data.dataSource

import com.example.data.models.CustomerModel
import com.example.data.helpers.ApiResult
import com.example.data.helpers.COLLECTION_CUSTOMERS
import com.example.data.helpers.fireBaseService.FireBaseServiceApi
import com.example.data.helpers.fireBaseService.FirestoreApiException

internal class ProfileDataSourceImp(
    private val fireBaseService: FireBaseServiceApi,
) : ProfileDataSource {

    override suspend fun getProfile(id: String): ApiResult<CustomerModel> {
        return try {
            val data = fireBaseService.get(id = id, kFireStoreKey = COLLECTION_CUSTOMERS, strategy = CustomerModel.serializer())
            if (data != null) {
                ApiResult.Success(data)
            } else {
                ApiResult.Error.Unknown
            }
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }

    override suspend fun updateProfile(customer: CustomerModel): ApiResult<Unit> {
        return try {
            @Suppress("UNCHECKED_CAST")


            fireBaseService.update(
                id = customer.id,
                kFireStoreKey = COLLECTION_CUSTOMERS,
                data = customer,
                strategy = CustomerModel.serializer(),
            )
            ApiResult.Success(Unit)
        } catch (exception: FirestoreApiException) {
            ApiResult.Error.FirestoreError(exception)
        } catch (_: Exception) {
            ApiResult.Error.Unknown
        }
    }
}
