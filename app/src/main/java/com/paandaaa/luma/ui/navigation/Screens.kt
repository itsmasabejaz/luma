package com.paandaaa.luma.ui.navigation

import kotlinx.serialization.Serializable



import com.paandaaa.luma.domain.model.SkinAnalysisResult

sealed class Screens {
    @Serializable data object Login : Screens()
    @Serializable data object Register : Screens()
    @Serializable data object Camera : Screens()
    @Serializable data object Home : Screens()
    @Serializable data object Cart : Screens()
    @Serializable data class Result(val resultId: Long) : Screens()
    @Serializable data class ProductDetails(val productId: Int) : Screens()
}