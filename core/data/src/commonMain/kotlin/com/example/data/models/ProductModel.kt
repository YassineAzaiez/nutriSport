package com.example.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ProductModel(
    val id: String,
    val createdAt: Long,
    val modifiedAt: Long? = null,
    val title: String,
    val description: String,
    val thumbnail: String?,
    val category: String,
    val flavors: List<String>? = null,
    val weight: Int? = null,
    val price: Double,
    val isPopular: Boolean = false,
    val isDiscounted: Boolean = false,
    val isNew: Boolean = false
)
