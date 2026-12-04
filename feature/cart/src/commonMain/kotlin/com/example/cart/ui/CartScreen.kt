package com.example.cart.ui

import ContentWithMessageBar
import MessageBarPosition
import rememberMessageBarState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cart.ui.components.CartItemCard
import components.NutriSportButton
import components.NutriSportEmptyState
import components.NutriSportErrorState
import components.NutriSportLoading
import kotlinx.coroutines.flow.collectLatest
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.checkout_button
import nutrisport.core.systemdesign.generated.resources.empty_cart_subtitle
import nutrisport.core.systemdesign.generated.resources.empty_cart_title
import nutrisport.core.systemdesign.generated.resources.retry
import org.jetbrains.compose.resources.stringResource
import resource.Resource
import theme.NutriSportTheme

@Composable
fun CartScreen(
    modifier: Modifier = Modifier,
    cartViewModel: CartViewModel,
    onCheckoutClick: (Double) -> Unit = {},
) {
    val state by cartViewModel.uiState.collectAsStateWithLifecycle()
    val messageBarState = rememberMessageBarState()

    DisposableEffect(Unit) {
        cartViewModel.loadCart()
        onDispose {}
    }

    LaunchedEffect(Unit) {
        cartViewModel.events.collectLatest { event ->
            when (event) {
                is CartEvent.ShowError -> {
                    messageBarState.addError(event.message.asString())
                }
            }
        }
    }

    ContentWithMessageBar(
        messageBarState = messageBarState,
        position = MessageBarPosition.TOP,
        modifier = modifier,
        successContainerColor = NutriSportTheme.extraColors.brandYellow,
        successContentColor = MaterialTheme.colorScheme.secondary,
        errorContainerColor = MaterialTheme.colorScheme.error,
        errorContentColor = MaterialTheme.colorScheme.onSecondary,
    ) {
        when {
            state.isLoading && state.cartItems.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    NutriSportLoading()
                }
            }

            (state.error != null) && state.cartItems.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    NutriSportErrorState(
                        message = state.error?.asStringComposable() ?: "Failed to load cart",
                        onRetry = cartViewModel::loadCart,
                        retryText = stringResource(Res.string.retry),
                    )
                }
            }

            state.cartItems.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    NutriSportEmptyState(
                        title = stringResource(Res.string.empty_cart_title),
                        subtitle = stringResource(Res.string.empty_cart_subtitle),
                        icon = Resource.Image.ShoppingCart,
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.cartItems,
                            key = { it.id.ifBlank { it.productId } },
                        ) { item ->
                            val itemId = item.id.ifBlank { item.productId }
                            CartItemCard(
                                cartItem = item,
                                onIncrement = { cartViewModel.incrementQuantity(itemId) },
                                onDecrement = { cartViewModel.decrementQuantity(itemId) },
                                onDeleteClick = { cartViewModel.removeItem(itemId) },
                            )
                        }
                    }

                    NutriSportButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        text = stringResource(Res.string.checkout_button),
                        icon = Resource.Icon.RightArrow,
                        onClick = { cartViewModel.onCheckoutClick(onCheckoutClick) },
                    )
                }
            }
        }
    }
}
