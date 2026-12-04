package com.example.adminpanel.domain

import kotlinx.serialization.Serializable

@Serializable
data class ProductRequest(
    val createdAt: Long,
    val modifiedAt: Long? = null,
    val title: String,
    val description: String,
    val thumbnail: String?,
    val category: String,
    val flavors: List<String>? = null,
    val weight: Int?,
    val price: Double,
    val isPopular: Boolean,
    val isDiscounted: Boolean,
    val isNew: Boolean,
)
