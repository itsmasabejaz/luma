package com.paandaaa.luma.domain.model

data class ProductModel(
    val id: Int,
    val name: String,
    val category: String,
    val imageResId: Int,
    val isFavorite: Boolean,
    val description: String = "",
    val price: Double = 0.0,
    val rating: Float = 0f,
    val reviewsCount: Int = 0,
    val usageInstructions: String = "",
    
    // NEW: AI & Type specific details
    val aiRecommendationReason: String = "",
    val skinBenefits: List<String> = emptyList(),
    val productType: String = "" // e.g., "Water-based", "Oil-based", "Gel"
)