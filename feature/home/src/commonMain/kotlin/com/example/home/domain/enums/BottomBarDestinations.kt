package com.example.home.domain.enums

import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.cart_title
import nutrisport.core.systemdesign.generated.resources.categories_title
import nutrisport.core.systemdesign.generated.resources.home_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import resource.Resource

enum class BottomBarDestination(
    val icon: DrawableResource,
    val title: StringResource,

    ) {
    Home(
        icon = Resource.Icon.Home,
        title = Res.string.home_title,
    ),
    Cart(
        icon = Resource.Icon.ShoppingCart,
        title = Res.string.cart_title,
    ),
    Categories(
        icon = Resource.Icon.Categories,
        title = Res.string.categories_title,
    )
}