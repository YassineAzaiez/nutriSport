package com.example.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ShippingAddressModel(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val city: String? = null,
    val postalCode: Int? = null,
    val address: String? = null,
    val phoneNumber: String = "",
)

@Serializable
data class OrderModel(
    val id: String = "",
    val userId: String = "",
    val items: List<CartItemModel> = emptyList(),
    val totalPrice: Double = 0.0,
    val paymentMethod: String = "",
    val shippingAddress: ShippingAddressModel = ShippingAddressModel(),
    val status: String = "Pending",
    val createdAt: Long = 0L,
)
