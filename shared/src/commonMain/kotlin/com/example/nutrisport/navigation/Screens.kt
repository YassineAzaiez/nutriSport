package com.example.nutrisport.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screens : NavKey {
    @Serializable
    data object Auth : Screens

    @Serializable
    data object Home : Screens

    @Serializable
    data object Cart : Screens

    @Serializable
    data object Categories : Screens

    @Serializable
    data object Profile : Screens

    @Serializable
    data object AdminPanel : Screens

    @Serializable
    data class ManageProduct(val productId: String? = null) : Screens

    @Serializable
    data class ProductDetails(val productId: String) : Screens

    @Serializable
    data class CategoryProducts(val categoryName: String) : Screens

    @Serializable
    data class Checkout(val totalPrice: Double = 0.0) : Screens
}
