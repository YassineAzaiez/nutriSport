package com.example.auth.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import nutrisport.feature.auth.generated.resources.Res
import nutrisport.feature.auth.generated.resources.loading_text
import nutrisport.feature.auth.generated.resources.sign_in_with_google


import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import resource.Resource


@Composable
fun GoogleButton(
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    text: StringResource = Res.string.sign_in_with_google,
    loadingText: StringResource = Res.string.loading_text,
    icon: DrawableResource = Resource.Image.GoogleLogo,
    shape: Shape = RoundedCornerShape(size = 99.dp),
    borderColor: Color? = null,
    progressIndicatorColor: Color? = null,
    onClick: () -> Unit,
) {

    val btnText = if (loading) stringResource(loadingText) else stringResource(text)


    Surface(
        modifier = modifier
            .clip(shape)
            .border(
                shape = shape,
                width = 1.dp,
                color = borderColor ?: MaterialTheme.colorScheme.outline
            )
            .clickable(enabled = !loading, onClick = onClick),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .animateContentSize(animationSpec = tween(durationMillis = 200)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            AnimatedContent(
                targetState = loading,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ButtonIconLoadingTransition"
            ) { isLoading ->
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = progressIndicatorColor ?: MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)

                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = btnText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}