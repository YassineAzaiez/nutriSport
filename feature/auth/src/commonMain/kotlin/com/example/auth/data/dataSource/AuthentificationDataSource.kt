package com.example.auth.data.dataSource

import com.example.data.models.CustomerModel
import com.example.data.helpers.ApiResult
import com.mmk.kmpauth.core.auth.KMPAuthUser
import kotlinx.coroutines.flow.Flow

interface AuthentificationDataSource {
    suspend fun loginCustomer(
        user: KMPAuthUser,
    ): ApiResult<CustomerModel>

    suspend fun signOut()

    val isUserLoggedIn: Flow<Boolean>
}
