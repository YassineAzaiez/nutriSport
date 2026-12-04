package com.example.home.domain.enums

import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.admin_panel_text
import nutrisport.core.systemdesign.generated.resources.blog_text
import nutrisport.core.systemdesign.generated.resources.contact_us_text
import nutrisport.core.systemdesign.generated.resources.location_text
import nutrisport.core.systemdesign.generated.resources.profile_text
import nutrisport.core.systemdesign.generated.resources.sign_out_text
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import resource.Resource

enum class DrawerItem(
    val title: StringResource,
    val icon: DrawableResource
) {
    Profile(
        title = Res.string.profile_text,
        icon = Resource.Icon.Person
    ),
    Blog(
        title = Res.string.blog_text,
        icon = Resource.Icon.Book
    ),
    Locations(
        title = Res.string.location_text,
        icon = Resource.Icon.MapPin
    ),
    Contact(
        title = Res.string.contact_us_text,
        icon = Resource.Icon.Edit
    ),
    SignOut(
        title =Res.string.sign_out_text,
        icon = Resource.Icon.SignOut
    ),
    Admin(
        title =Res.string.admin_panel_text,
        icon = Resource.Icon.Unlock
    )
}