package com.example.home.ui.home

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.entities.Product
import com.example.home.ui.components.MainProductCard
import com.example.home.ui.home.homeState.HomeUiState
import components.ErrorCard
import components.ProductCard
import kotlin.math.abs
import nutrisport.feature.home.generated.resources.Res as HomeRes
import nutrisport.feature.home.generated.resources.discounted_products
import nutrisport.feature.home.generated.resources.no_new_products
import nutrisport.feature.home.generated.resources.no_products_available
import nutrisport.feature.home.generated.resources.nothing_here
import nutrisport.feature.home.generated.resources.retry
import org.jetbrains.compose.resources.stringResource
import theme.FontSize

@Composable
fun HomeScreen(modifier: Modifier = Modifier, homeViewModel: HomeViewModel, navigateToDetails: (String) -> Unit) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()

    val newProducts = state.newProducts
    val discounted = state.discountedProducts

    val isLoadingAll = newProducts.isLoading && discounted.isLoading
    val isFinished = !newProducts.isLoading && !discounted.isLoading
    val bothEmpty = newProducts.data.isEmpty() && discounted.data.isEmpty()

    when {
        isLoadingAll && bothEmpty -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }

        isFinished && bothEmpty -> {
            val error = newProducts.error ?: discounted.error

            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ErrorCard(
                        message = error?.asStringComposable() ?: stringResource(HomeRes.string.no_products_available)
                    )
                    if (error != null) {
                        TextButton(onClick = homeViewModel::loadHomeData) {
                            Text(
                                text = stringResource(HomeRes.string.retry),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        else -> HomeScreen(
            modifier = modifier,
            state = state,
            navigateToDetails = navigateToDetails,
            retryFeatured = homeViewModel::retryFeatured,
            retryDiscounted = homeViewModel::retryDiscounted
        )
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier = Modifier,
    state: HomeUiState,
    navigateToDetails: (String) -> Unit,
    retryFeatured: () -> Unit,
    retryDiscounted: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val section = state.newProducts
        when {
            section.isLoading && section.data.isEmpty() -> item(key = "featured_loading") {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            section.error != null && section.data.isEmpty() -> item(key = "featured_error") {
                SectionError(
                    message = section.error.asStringComposable(),
                    onRetry = retryFeatured
                )
            }

            section.data.isEmpty() -> item(key = "featured_empty") {
                ErrorCard(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    message = stringResource(HomeRes.string.no_new_products)
                )
            }

            else -> item(key = "featured_row") {
                FeaturedRow(
                    products = section.data,
                    onClick = navigateToDetails
                )
            }
        }
        val discounted = state.discountedProducts
        // Discounted Products title
        item(key = "title") {
            Text(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).alpha(0.5f),
                text = stringResource(HomeRes.string.discounted_products),
                fontSize = FontSize.EXTRA_REGULAR,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = if (discounted.data.isEmpty()) TextAlign.Start else TextAlign.Center
            )
        }

        when {
            discounted.isLoading && discounted.data.isEmpty() -> item(key = "discounted_loading") {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            discounted.error != null && discounted.data.isEmpty() -> item(key = "discounted_error") {
                SectionError(
                    message = discounted.error.asStringComposable(),
                    onRetry = retryDiscounted
                )
            }

            discounted.data.isEmpty() -> item(key = "discounted_empty") {
                ErrorCard(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    message = stringResource(HomeRes.string.nothing_here)
                )
            }

            else -> items(items = discounted.data, key = { "discounted_${it.id}" }) { product ->
                ProductCard(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    product = product,
                    onClick = { navigateToDetails(it) }
                )
            }
        }
    }
}

@Composable
private fun FeaturedRow(products: List<Product>, onClick: (String) -> Unit) {
    val middleIndex = products.size / 2

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = middleIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    LaunchedEffect(products.size) {
        listState.scrollToItem(middleIndex)
    }

    val centeredIndex by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull {
                abs(it.offset + it.size / 2 - viewportCenter)
            }?.index
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val itemWidth = maxWidth * 0.6f
        val sidePadding = (maxWidth - itemWidth) / 2

        LazyRow(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(horizontal = sidePadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            itemsIndexed(items = products, key = { _, p -> p.id }) { index, product ->
                MainProductCard(
                    modifier = Modifier
                        .width(itemWidth)
                        .height(250.dp)
                        .graphicsLayer {
                            val info = listState.layoutInfo
                            val item = info.visibleItemsInfo.firstOrNull { it.index == index }
                            val fraction = if (item == null) {
                                1f
                            } else {
                                val viewportCenter =
                                    (info.viewportStartOffset + info.viewportEndOffset) / 2f
                                val itemCenter = item.offset + item.size / 2f
                                (abs(itemCenter - viewportCenter) / item.size).coerceIn(0f, 1f)
                            }
                            val scale = lerp(1f, 0.8f, fraction)
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(1f, 0.6f, fraction)
                        },
                    product = product,
                    isLarge = index == centeredIndex,
                    onClick = onClick
                )
            }
        }
    }
}

@Composable
private fun SectionError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ErrorCard(message = message)
        TextButton(onClick = onRetry) {
            Text(
                text = stringResource(HomeRes.string.retry),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
