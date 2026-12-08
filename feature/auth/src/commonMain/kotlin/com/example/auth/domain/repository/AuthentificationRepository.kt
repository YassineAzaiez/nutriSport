package com.example.auth.domain.repository

import com.example.domain.Result
import com.example.domain.entities.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthentificationRepository {

    val isUserLoggedIn: Flow<Boolean>
    suspend fun loginCustomer(
        user: AuthUser,
    ): Result<Unit>


    suspend fun signOut() : Unit


}
