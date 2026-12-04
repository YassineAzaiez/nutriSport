package com.example.categories.utils

import androidx.compose.ui.graphics.Color
import com.example.domain.enums.ProductCategory
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.category_accessories
import nutrisport.core.systemdesign.generated.resources.category_bcaa
import nutrisport.core.systemdesign.generated.resources.category_creatine
import nutrisport.core.systemdesign.generated.resources.category_pre_workout
import nutrisport.core.systemdesign.generated.resources.category_protein
import nutrisport.core.systemdesign.generated.resources.category_snacks
import nutrisport.core.systemdesign.generated.resources.category_vitamins
import resource.UiText
import theme.CategoryBlue
import theme.CategoryGreen
import theme.CategoryPurple
import theme.CategoryRed
import theme.CategoryYellow

val ProductCategory.nameUiText: UiText
    get() = when (this) {
        ProductCategory.Protein -> UiText.Resource(Res.string.category_protein)
        ProductCategory.Creatine -> UiText.Resource(Res.string.category_creatine)
        ProductCategory.PreWorkout -> UiText.Resource(Res.string.category_pre_workout)
        ProductCategory.Bcaa -> UiText.Resource(Res.string.category_bcaa)
        ProductCategory.Vitamins -> UiText.Resource(Res.string.category_vitamins)
        ProductCategory.Snacks -> UiText.Resource(Res.string.category_snacks)
        ProductCategory.Accessories -> UiText.Resource(Res.string.category_accessories)
    }

val ProductCategory.color: Color
    get() = when (this) {
        ProductCategory.Protein -> CategoryYellow
        ProductCategory.Creatine -> CategoryBlue
        ProductCategory.PreWorkout -> CategoryGreen
        ProductCategory.Bcaa -> CategoryPurple
        ProductCategory.Vitamins -> CategoryYellow
        ProductCategory.Snacks -> CategoryPurple
        ProductCategory.Accessories -> CategoryRed
    }
