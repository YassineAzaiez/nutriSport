package com.example.data.models

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.Serializable

@Serializable
data class CustomerModel(
    val id: String,
    val fullName: String,
    val email: String,
    val city: String?,
    val postalCode: Int? = null ,
    val address: String? = null,
    val phoneNumber: PhoneNumberModel? = null,
    val isAdmin: Boolean = false
)
