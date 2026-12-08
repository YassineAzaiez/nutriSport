package components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.domain.entities.Product
import theme.NutriSportTheme

@Composable
fun ProductCard(product: Product, onClick: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min).border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline,
            shape = RoundedCornerShape(size = 12.dp)
        ).clip(RoundedCornerShape(size = 12.dp)).background(MaterialTheme.colorScheme.surface)
            .clickable { onClick(product.id) },
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .fillMaxHeight()
                .background(Color.Transparent)
        ) {
            AsyncImage(
                modifier = Modifier.matchParentSize(),
                model = ImageRequest.Builder(LocalPlatformContext.current)
                    .data(product.thumbnail)
                    .size(240, 380)
                    .crossfade(true)
                    .build(),
                contentDescription = "Product thumbnail image",
                contentScale = ContentScale.Crop
            )
        }
        Column(
            modifier = Modifier.padding(all = 12.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = product.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                modifier = Modifier.fillMaxWidth().alpha(0.7f),
                text = product.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                minLines = 3,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            ProductPriceAndWeightRow(
                category = product.category,
                weight = product.weight,
                price = product.price
            )
        }
    }
}

@Preview(name = "Light Mode")
@Composable
private fun ProductCardLightPreview() {
    NutriSportTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            ProductCard(
                product = Product(
                    id = "1",
                    createdAt = 0L,
                    title = "Whey Protein Isolate",
                    description = "High quality 100% whey protein isolate for rapid muscle recovery and growth.",
                    thumbnail = "",
                    category = "Protein",
                    flavors = listOf("Chocolate", "Vanilla"),
                    weight = 1000,
                    price = 49.99,
                    isPopular = true,
                    isDiscounted = false,
                    isNew = true
                ),
                onClick = {}
            )
        }
    }
}

@Preview(name = "Dark Mode")
@Composable
private fun ProductCardDarkPreview() {
    NutriSportTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.padding(16.dp)
        ) {
            ProductCard(
                product = Product(
                    id = "1",
                    createdAt = 0L,
                    title = "Whey Protein Isolate",
                    description = "High quality 100% whey protein isolate for rapid muscle recovery and growth.",
                    thumbnail = "",
                    category = "Accessories",
                    flavors = listOf("Chocolate", "Vanilla"),
                    weight = 1000,
                    price = 49.99,
                    isPopular = true,
                    isDiscounted = false,
                    isNew = true
                ),
                onClick = {}
            )
        }
    }
}
