package com.example.domain.entities

import kotlinx.serialization.Serializable


@Serializable
data class PhoneNumberEntity(
    val dialCode: Int = 0,
    val number: String = ""
)

