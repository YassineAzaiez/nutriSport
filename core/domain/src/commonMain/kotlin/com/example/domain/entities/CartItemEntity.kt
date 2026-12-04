package com.example.domain.entities

import kotlinx.serialization.Serializable

@Serializable
data class CartItemEntity(
    val id: String = "",
    val productId: String,
    val title: String,
    val thumbnail: String,
    val priceAtAdd: Double,
    val flavor: String = "",
    val quantity: Int = 1,
)
