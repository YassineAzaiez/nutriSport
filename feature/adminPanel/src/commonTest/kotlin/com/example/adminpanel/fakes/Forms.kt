package com.example.adminpanel.fakes

import com.example.adminpanel.ui.manageProduct.uiState.ProductForm
import com.example.domain.enums.ProductCategory

val validForm = ProductForm(
    title = "Whey Protein",
    description = "A protein powder for recovery",
    category = ProductCategory.Protein,
    weight = "900",
    flavors = listOf("Chocolate"),
    price = "29.99"
)
