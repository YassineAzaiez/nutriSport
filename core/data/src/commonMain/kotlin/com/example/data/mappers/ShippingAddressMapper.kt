package com.example.data.mappers

import com.example.data.models.ShippingAddressModel
import com.example.domain.entities.ShippingAddress

fun ShippingAddress.toModel(): ShippingAddressModel {
    return ShippingAddressModel(
        firstName = firstName,
        lastName = lastName,
        email = email,
        city = city,
        postalCode = postalCode,
        address = address,
        phoneNumber = phoneNumber,
    )
}
