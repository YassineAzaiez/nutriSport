package com.example.domain.entities

import kotlinx.serialization.Serializable

@Serializable
data class CustomerEntity(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val city: String = "",
    val postalCode: Int = 0,
    val address: String = "",
    val phoneNumber: PhoneNumberEntity = PhoneNumberEntity(),
    val isAdmin: Boolean = false
)
