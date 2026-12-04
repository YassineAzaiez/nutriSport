package com.example.auth.domain.repository

import com.example.domain.Result
import com.mmk.kmpauth.core.auth.KMPAuthUser
import kotlinx.coroutines.flow.Flow

interface AuthentificationRepository {

    val isUserLoggedIn: Flow<Boolean>
    suspend fun loginCustomer(
        user: KMPAuthUser,
    ): Result<Unit>


    suspend fun signOut() : Unit


}
