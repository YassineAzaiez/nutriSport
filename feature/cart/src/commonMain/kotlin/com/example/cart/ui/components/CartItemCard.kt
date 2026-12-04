package com.example.cart.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.domain.entities.CartItemEntity
import components.NutriSportQuantityStepper
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.remove_from_cart_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import resource.Resource
import theme.NutriSportTheme

@Composable
fun CartItemCard(
    cartItem: CartItemEntity,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    CartItemCard(
        modifier = modifier,
        title = cartItem.title,
        thumbnail = cartItem.thumbnail,
        price = (cartItem.priceAtAdd * cartItem.quantity),
        quantity = cartItem.quantity,
        onIncrement = onIncrement,
        onDecrement = onDecrement,
        onDeleteClick = onDeleteClick,
        onClick = onClick,
    )
}

@Composable
fun CartItemCard(
    title: String,
    thumbnail: String,
    price: Double,
    quantity: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                shape = shape,
            )
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else {
                    Modifier
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .fillMaxHeight()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                )
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Transparent),
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalPlatformContext.current)
                    .data(thumbnail)
                    .crossfade(enable = true)
                    .build(),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Row: Title & Delete Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onDeleteClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(Resource.Icon.Delete),
                        contentDescription = stringResource(Res.string.remove_from_cart_description),
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Row: Price & Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$ $price",
                    style = MaterialTheme.typography.titleLarge,
                    color = NutriSportTheme.extraColors.brandOrange
                )

                NutriSportQuantityStepper(
                    quantity = quantity,
                    onIncrement = onIncrement,
                    onDecrement = onDecrement,
                    buttonSize = 24.dp
                )
            }
        }
    }
}


@Preview(name = "Light Mode")
@Composable
private fun CartItemCardLightPreview() {
    NutriSportTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            CartItemCard(
                cartItem = CartItemEntity(
                    id = "1",
                    productId = "prod1",
                    title = "NUTREND 100% WEY PROTEIN",
                    thumbnail = "",
                    priceAtAdd = 56.00,
                    flavor = "Vanilla",
                    quantity = 1
                ),
                onIncrement = {},
                onDecrement = {},
                onDeleteClick = {}
            )
        }
    }
}

@Preview(name = "Dark Mode")
@Composable
private fun CartItemCardDarkPreview() {
    NutriSportTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            CartItemCard(
                cartItem = CartItemEntity(
                    id = "1",
                    productId = "prod1",
                    title = "NUTREND 100% WEY PROTEIN",
                    thumbnail = "",
                    priceAtAdd = 56.00,
                    flavor = "Vanilla",
                    quantity = 1
                ),
                onIncrement = {},
                onDecrement = {},
                onDeleteClick = {}
            )
        }
    }
}
