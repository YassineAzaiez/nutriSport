package com.example.auth.data.repository

import com.example.auth.data.dataSource.AuthentificationDataSource
import com.example.auth.domain.repository.AuthentificationRepository
import com.example.data.mappers.toEntity
import com.example.data.mappers.toDomainResult
import com.example.data.appPreferences.NutriSportAppPreference
import com.example.domain.Result
import com.example.domain.entities.AuthUser
import kotlinx.coroutines.flow.Flow

internal class AuthentificationRepositoryImp(
    private val authentificationDataSource: AuthentificationDataSource,
    private val appPreference: NutriSportAppPreference
) : AuthentificationRepository {

    override val isUserLoggedIn: Flow<Boolean> = authentificationDataSource.isUserLoggedIn

    override suspend fun loginCustomer(
        user: AuthUser,
    ): Result<Unit> {
        return when (val result = authentificationDataSource.loginCustomer(user).toDomainResult()) {
            is Result.Success -> {
                val customerEntity = result.data.toEntity()
                appPreference.saveUser(customerEntity)
                Result.Success(Unit)
            }
            is Result.Error -> result
        }
    }

    override suspend fun signOut() {
        authentificationDataSource.signOut()
        appPreference.clearUser()
    }
}
