package com.example.data.mappers

import com.example.data.models.CustomerModel
import com.example.domain.entities.AuthUser
import com.example.domain.entities.CustomerEntity
import com.example.domain.entities.PhoneNumberEntity

fun CustomerModel.toEntity(): CustomerEntity = CustomerEntity(
    id = id,
    fullName = fullName,
    email = email,
    city = city ?: "",
    postalCode = postalCode ?: 0,
    address = address ?: "",
    phoneNumber = phoneNumber?.toEntity() ?: PhoneNumberEntity(),
    isAdmin = isAdmin
)

fun CustomerEntity.toModel(): CustomerModel = CustomerModel(
    id = id,
    fullName = fullName,
    email = email,
    city = city.ifEmpty { null },
    postalCode = if (postalCode == 0) null else postalCode,
    address = address.ifEmpty { null },
    phoneNumber = phoneNumber.toModel(),
    isAdmin = isAdmin
)

fun AuthUser.toCustomerModel(): CustomerModel = CustomerModel(
    id = uid,
    fullName = displayName ?: "",
    email = email ?: "",
    city = null,
    postalCode = null,
    address = null,
    phoneNumber = null,
    isAdmin = false
)
