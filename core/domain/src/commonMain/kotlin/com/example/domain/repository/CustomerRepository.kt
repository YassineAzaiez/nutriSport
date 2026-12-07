package com.example.domain.repository

import com.example.domain.entities.CustomerEntity
import kotlinx.coroutines.flow.Flow

/** Read access to the signed-in customer, for features that do not edit the profile. */
interface CustomerRepository {
    val user: Flow<CustomerEntity?>
}
