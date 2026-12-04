package com.example.data.models

import kotlinx.serialization.Serializable

@Serializable
data class CartItemModel(
    val id: String = "",
    val productId: String,
    val title: String,
    val thumbnail: String,
    val priceAtAdd: Double,
    val flavor: String = "",
    val quantity: Int = 1,
)
