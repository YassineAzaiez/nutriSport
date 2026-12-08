package com.example.adminpanel.ui.manageProduct.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import org.jetbrains.compose.resources.painterResource
import resource.Resource

@Composable
fun ImagePicker(
    onPick: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    image: String? = null,
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    val shape = RoundedCornerShape(6.dp)
    val hasError = errorMessage != null
    val canPick = image == null && !isLoading && !hasError

    Box(
        modifier = modifier
            .aspectRatio(1.4f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.background, shape)
            .border(
                width = 1.dp,
                color = if (hasError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.outline
                },
                shape = shape
            )
            .clickable(enabled = canPick, onClick = onPick),
        contentAlignment = Alignment.Center
    ) {
        when {
            hasError -> {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    TextButton(onClick = onRetry) {
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            image != null -> {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = ImageRequest.Builder(LocalPlatformContext.current)
                        .data(image)
                        .crossfade(enable = true)
                        .build(),
                    contentDescription = "Product thumbnail image",
                    contentScale = ContentScale.Crop
                )
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 12.dp)
                            .clip(shape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable(onClick = onDelete)
                            .padding(all = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            modifier = Modifier.size(14.dp),
                            painter = painterResource(Resource.Icon.Delete),
                            contentDescription = "Delete image",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            isLoading -> {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }

            else -> {
                Icon(
                    painter = painterResource(Resource.Icon.Plus),
                    contentDescription = "Add product image",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
