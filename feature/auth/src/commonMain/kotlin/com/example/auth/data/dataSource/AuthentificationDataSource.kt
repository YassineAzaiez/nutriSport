package com.example.auth.data.dataSource

import com.example.data.models.CustomerModel
import com.example.data.helpers.ApiResult
import com.example.domain.entities.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthentificationDataSource {
    suspend fun loginCustomer(
        user: AuthUser,
    ): ApiResult<CustomerModel>

    suspend fun signOut()

    val isUserLoggedIn: Flow<Boolean>
}
