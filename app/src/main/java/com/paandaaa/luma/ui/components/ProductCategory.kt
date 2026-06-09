package com.paandaaa.luma.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paandaaa.luma.R
import com.paandaaa.luma.domain.model.ProductCategoryItemModel

@Composable
fun ProductCategory(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val sampleCategories = listOf(
        ProductCategoryItemModel(title = "All", imageRes = R.drawable.ic_moisturizer),
        ProductCategoryItemModel(title = "Gemma AI", imageRes = R.drawable.ic_serum),
        ProductCategoryItemModel(title = "Cleanser", imageRes = R.drawable.ic_cleanser),
        ProductCategoryItemModel(title = "Serum", imageRes = R.drawable.ic_serum),
        ProductCategoryItemModel(title = "Toner", imageRes = R.drawable.ic_toner),
        ProductCategoryItemModel(title = "Essence", imageRes = R.drawable.ic_essence),
        ProductCategoryItemModel(title = "Moisturizer", imageRes = R.drawable.ic_moisturizer),
        ProductCategoryItemModel(title = "Sunscreen", imageRes = R.drawable.ic_sunscreen),
        ProductCategoryItemModel(title = "Exfoliator", imageRes = R.drawable.ic_exfoliator),
        ProductCategoryItemModel(title = "Mask", imageRes = R.drawable.ic_mask),
        ProductCategoryItemModel(title = "Eye Care", imageRes = R.drawable.ic_eye_care),
        ProductCategoryItemModel(title = "Lip Care", imageRes = R.drawable.ic_lip_care),
    )

    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Categories",
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        ProductCategoryLazyRow(
            categories = sampleCategories,
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelected
        )
    }
}

@Composable
fun ProductCategoryLazyRow(
    categories: List<ProductCategoryItemModel>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(horizontal = 0.dp)
    ) {
        items(categories) { category ->
            ProductCategoryItemView(
                item = category,
                isSelected = selectedCategory.equals(category.title, ignoreCase = true),
                onClick = { onCategorySelected(category.title) }
            )
        }
    }
}