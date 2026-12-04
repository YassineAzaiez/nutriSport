package com.example.profile.domain.repository

import com.example.domain.Result
import com.example.domain.entities.CustomerEntity
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    val user: Flow<CustomerEntity?>
    suspend fun fetchProfile(): Result<Unit>
    suspend fun updateUser(customer: CustomerEntity): Result<Unit>
}
