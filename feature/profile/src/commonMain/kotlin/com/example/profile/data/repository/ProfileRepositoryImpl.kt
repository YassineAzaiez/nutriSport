package com.example.profile.data.repository

import com.example.data.appPreferences.NutriSportAppPreference
import com.example.data.mappers.toDomainResult
import com.example.data.mappers.toEntity
import com.example.data.mappers.toModel
import com.example.domain.Result
import com.example.domain.entities.CustomerEntity
import com.example.profile.data.dataSource.ProfileDataSource
import com.example.profile.domain.repository.ProfileRepository
import dev.gitlive.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow

internal class ProfileRepositoryImpl(
    private val profileDataSource: ProfileDataSource,
    private val appPreference: NutriSportAppPreference,
    private val fireBaseAuth: FirebaseAuth
) : ProfileRepository {

    override val user: Flow<CustomerEntity?> = appPreference.getSavedUser

    override suspend fun fetchProfile(): Result<Unit> {
        val currentUserId = fireBaseAuth.currentUser?.uid ?: return Result.Error.Unknown("User not logged in")
        return when (val result = profileDataSource.getProfile(currentUserId).toDomainResult()) {
            is Result.Success -> {
                val customerEntity = result.data.toEntity()
                appPreference.saveUser(customerEntity)
                Result.Success(Unit)
            }

            is Result.Error -> result
        }
    }

    override suspend fun updateUser(customer: CustomerEntity): Result<Unit> {
        val customerModel = customer.toModel()
        return when (val result = profileDataSource.updateProfile(customerModel).toDomainResult()) {
            is Result.Success -> {
                appPreference.saveUser(customer)
                Result.Success(Unit)
            }

            is Result.Error -> result
        }
    }
}
