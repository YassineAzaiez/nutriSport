package com.example.auth.data.dataSource

import com.example.data.mappers.toCustomerModel
import com.example.data.models.CustomerModel
import com.example.data.helpers.ApiResult
import com.example.data.helpers.COLLECTION_CUSTOMERS
import com.example.data.helpers.fireBaseService.FireBaseServiceApi
import com.example.data.helpers.fireBaseService.FirestoreApiException
import com.example.domain.entities.AuthUser
import dev.gitlive.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class AuthentificationDataSourceImp(
    val fireBaseService: FireBaseServiceApi,
    val fireBaseAuth: FirebaseAuth
) : AuthentificationDataSource {

    override val isUserLoggedIn: Flow<Boolean> =
        fireBaseAuth.authStateChanged.map { user -> user != null }

    override suspend fun loginCustomer(user: AuthUser): ApiResult<CustomerModel> {
        return try {
            val customer = user.toCustomerModel()
            fireBaseService.create(
                id = customer.id,
                data = customer,
                kFireStoreKey = COLLECTION_CUSTOMERS,
                strategy = CustomerModel.serializer()
            )
            ApiResult.Success(customer)
        } catch (fireBaseException: FirestoreApiException) {
            ApiResult.Error.FirestoreError(fireBaseException)
        }
    }

    override suspend fun signOut() {
        fireBaseAuth.signOut()
    }
}
