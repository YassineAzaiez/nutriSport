package com.example.adminpanel.fakes

import com.example.domain.entities.Product

fun product(id: String = "p1", title: String = "Whey Protein") = Product(
    id = id,
    createdAt = 1_000L,
    title = title,
    description = "A protein powder for recovery",
    thumbnail = "https://storage/$id.jpg",
    category = "Protein",
    flavors = listOf("Chocolate"),
    weight = 900,
    price = 29.99
)
