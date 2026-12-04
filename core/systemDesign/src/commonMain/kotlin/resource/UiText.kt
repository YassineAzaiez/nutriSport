package resource


import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

sealed class UiText {
    data class DynamicString(val value: String) : UiText()
    data class Resource(val resId: StringResource) : UiText()


    suspend fun asString(): String = when (this) {
        is DynamicString -> value
        is Resource -> getString(resId)
    }

    @Composable
    fun asStringComposable(): String = when (this) {
        is DynamicString -> value
        is Resource -> stringResource(resId)
    }
}