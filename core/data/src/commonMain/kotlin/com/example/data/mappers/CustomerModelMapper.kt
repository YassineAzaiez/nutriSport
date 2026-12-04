package com.example.data.mappers

import com.example.data.models.CustomerModel
import com.example.domain.entities.CustomerEntity
import com.example.domain.entities.PhoneNumberEntity
import com.mmk.kmpauth.core.auth.KMPAuthUser

fun CustomerModel.toEntity(): CustomerEntity {
    return CustomerEntity(
        id = id,
        fullName = fullName,
        email = email,
        city = city ?: "",
        postalCode = postalCode ?: 0,
        address = address ?: "",
        phoneNumber = phoneNumber?.toEntity() ?: PhoneNumberEntity(),
        isAdmin = isAdmin
    )
}

fun CustomerEntity.toModel(): CustomerModel {
    return CustomerModel(
        id = id,
        fullName = fullName,
        email = email,
        city = city.ifEmpty { null },
        postalCode = if (postalCode == 0) null else postalCode,
        address = address.ifEmpty { null },
        phoneNumber = phoneNumber.toModel(),
        isAdmin = isAdmin
    )
}

fun KMPAuthUser.toCustomerModel(): CustomerModel {
    return CustomerModel(
        id = uid,
        fullName = displayName ?: "",
        email = email ?: "",
        city = null,
        postalCode = null,
        address = null,
        phoneNumber =null,
        isAdmin = false
    )
}
