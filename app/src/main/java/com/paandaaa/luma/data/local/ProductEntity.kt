package com.paandaaa.luma.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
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
    val skinBenefits: String = "", // Room stores as comma-separated string for simplicity
    val productType: String = "",

    @PrimaryKey(autoGenerate = true) val id: Int = 0
)