package com.paandaaa.luma.domain.model

import androidx.annotation.DrawableRes

data class ProductCategoryItemModel (
    val title: String,
    @DrawableRes val imageRes: Int // Using a drawable resource ID is standard for local images
)