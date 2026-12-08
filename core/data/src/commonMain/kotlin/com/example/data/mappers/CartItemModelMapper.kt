package com.example.data.mappers

import com.example.data.models.CartItemModel
import com.example.domain.entities.CartItemEntity

fun CartItemModel.toEntity(): CartItemEntity = CartItemEntity(
    id = id,
    productId = productId,
    title = title,
    thumbnail = thumbnail,
    priceAtAdd = priceAtAdd,
    flavor = flavor,
    quantity = quantity
)

fun CartItemEntity.toModel(): CartItemModel = CartItemModel(
    id = id,
    productId = productId,
    title = title,
    thumbnail = thumbnail,
    priceAtAdd = priceAtAdd,
    flavor = flavor,
    quantity = quantity
)
