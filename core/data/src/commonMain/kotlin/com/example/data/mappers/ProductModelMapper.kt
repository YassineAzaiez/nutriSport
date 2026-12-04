package com.example.data.mappers

import com.example.data.models.ProductModel
import com.example.domain.entities.Product

fun ProductModel.toEntity(): Product {
    return Product(
        id = id,
        createdAt = createdAt,
        modifiedAt = modifiedAt,
        title = title,
        description = description,
        thumbnail = thumbnail,
        category = category,
        flavors = flavors,
        weight = weight,
        price = price,
        isPopular = isPopular,
        isDiscounted = isDiscounted,
        isNew = isNew,
    )
}

fun Product.toModel(): ProductModel {
    return ProductModel(
        id = id,
        createdAt = createdAt,
        modifiedAt = modifiedAt,
        title = title,
        description = description,
        thumbnail = thumbnail,
        category = category,
        flavors = flavors,
        weight = weight,
        price = price,
        isPopular = isPopular,
        isDiscounted = isDiscounted,
        isNew = isNew,
    )
}
