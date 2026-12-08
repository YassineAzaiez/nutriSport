package com.example.home.ui.productDetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.domain.entities.Product
import components.ErrorCard
import components.NutriSportButton
import components.NutriSportFlavorChip
import components.NutriSportLoading
import components.NutriSportQuantityTopAppBar
import components.ProductPriceAndWeightRow
import nutrisport.feature.home.generated.resources.Res as HomeRes
import nutrisport.feature.home.generated.resources.add_to_cart
import nutrisport.feature.home.generated.resources.added_to_cart
import nutrisport.feature.home.generated.resources.adding_to_cart
import nutrisport.feature.home.generated.resources.details_title
import nutrisport.feature.home.generated.resources.retry
import org.jetbrains.compose.resources.stringResource
import resource.Resource

@Composable
fun ProductDetailsScreen(viewModel: ProductDetailsViewModel, onGoBack: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val product = state.product

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            NutriSportQuantityTopAppBar(
                title = stringResource(HomeRes.string.details_title),
                quantity = state.quantity,
                onQuantityIncrement = viewModel::incrementQuantity,
                onQuantityDecrement = viewModel::decrementQuantity,
                onGoBack = onGoBack
            )
        },
        bottomBar = {
            if (product != null) {
                AddToCartBar(
                    flavors = product.flavors.orEmpty(),
                    selectedFlavor = state.selectedFlavor,
                    isAdding = state.isLoading,
                    isAddedSuccessfully = state.isAddedSuccessfully,
                    onFlavorSelect = viewModel::selectFlavor,
                    onAddToCart = viewModel::addToCart
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when {
                state.isLoading && product == null -> {
                    NutriSportLoading()
                }

                product == null -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ErrorCard(message = state.error ?: "Product not found")
                    TextButton(onClick = viewModel::loadProduct) {
                        Text(
                            text = stringResource(HomeRes.string.retry),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                else -> ProductContent(
                    product = product

                )
            }
        }
    }
}

@Composable
private fun ProductContent(product: Product, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                modifier = Modifier.fillMaxSize(),
                model = ImageRequest.Builder(LocalPlatformContext.current)
                    .data(product.thumbnail)
                    .size(600, 600)
                    .crossfade(true)
                    .build(),
                contentDescription = product.title,
                contentScale = ContentScale.Crop
            )
        }

        ProductPriceAndWeightRow(
            category = product.category,
            weight = product.weight,
            price = product.price
        )

        Text(
            text = product.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = product.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.alpha(0.8f)
        )
    }
}

@Composable
private fun AddToCartBar(
    flavors: List<String>,
    selectedFlavor: String?,
    isAdding: Boolean,
    isAddedSuccessfully: Boolean,
    onFlavorSelect: (String) -> Unit,
    onAddToCart: () -> Unit
) {
    val hasFlavors = flavors.isNotEmpty()
    val isFlavorSelected = !selectedFlavor.isNullOrBlank()
    val canAdd = !hasFlavors || isFlavorSelected

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (hasFlavors) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        flavors.forEach { flavor ->
                            val isSelected = selectedFlavor.equals(flavor, ignoreCase = true)
                            NutriSportFlavorChip(
                                flavor = flavor,
                                isSelected = isSelected,
                                onClick = { onFlavorSelect(flavor) }
                            )
                        }
                    }
                }
            }

            val buttonText = when {
                isAdding -> stringResource(HomeRes.string.adding_to_cart)
                isAddedSuccessfully -> stringResource(HomeRes.string.added_to_cart)
                else -> stringResource(HomeRes.string.add_to_cart)
            }

            NutriSportButton(
                modifier = Modifier.fillMaxWidth(),
                text = buttonText,
                icon = Resource.Icon.ShoppingCart,
                enabled = canAdd && !isAdding,
                onClick = onAddToCart
            )
        }
    }
}
