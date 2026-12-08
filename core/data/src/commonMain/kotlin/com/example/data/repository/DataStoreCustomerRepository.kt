package com.example.data.repository

import com.example.data.appPreferences.NutriSportAppPreference
import com.example.domain.entities.CustomerEntity
import com.example.domain.repository.CustomerRepository
import kotlinx.coroutines.flow.Flow

internal class DataStoreCustomerRepository(
    appPreference: NutriSportAppPreference,
) : CustomerRepository {

    override val user: Flow<CustomerEntity?> = appPreference.getSavedUser
}
