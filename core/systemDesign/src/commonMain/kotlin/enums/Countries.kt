package enums

import org.jetbrains.compose.resources.DrawableResource
import resource.Resource

enum class Countries(
    val dialCode: Int,
    val code: String,
    val flag: DrawableResource
) {
    Serbia(
        dialCode = 381,
        code = "RS",
        flag = Resource.Flag.Serbia
    ),
    India(
        dialCode = 91,
        code = "IN",
        flag = Resource.Flag.India
    ),
    Usa(
        dialCode = 1,
        code = "US",
        flag = Resource.Flag.Usa
    )
}