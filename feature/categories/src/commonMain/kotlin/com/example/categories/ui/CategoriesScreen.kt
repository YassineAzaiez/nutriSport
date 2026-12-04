package com.example.categories.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.categories.ui.components.CategoryCard
import com.example.categories.utils.color
import com.example.categories.utils.nameUiText
import com.example.domain.enums.ProductCategory

@Composable
fun CategoriesScreen(
    modifier: Modifier = Modifier,
    onCategoryClick: (String) -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProductCategory.entries.forEach { category ->
            CategoryCard(
                name = category.nameUiText.asStringComposable(),
                dotColor = category.color,
                onClick = { onCategoryClick(category.name) },
            )
        }
    }
}
