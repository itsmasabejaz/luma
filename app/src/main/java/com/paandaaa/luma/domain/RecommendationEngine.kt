package com.paandaaa.luma.domain

import com.paandaaa.luma.domain.model.PigmentationLevel
import com.paandaaa.luma.domain.model.SkinAnalysisResult
import com.paandaaa.luma.domain.model.SkinType

object RecommendationEngine {

    fun getRecommendedCategories(result: SkinAnalysisResult): List<String> {
        val categories = mutableListOf<String>()

        // Core categories based on skin type
        when (result.skinType) {
            SkinType.DRY -> {
                categories.add("Cleanser")
                categories.add("Moisturizer")
                categories.add("Serum") // Hydrating serums
            }
            SkinType.OILY -> {
                categories.add("Cleanser")
                categories.add("Moisturizer") // Gel based
                categories.add("Toner") // Oil control
            }
            SkinType.COMBINATION -> {
                categories.add("Cleanser")
                categories.add("Moisturizer")
                categories.add("Toner")
            }
            SkinType.NORMAL -> {
                categories.add("Cleanser")
                categories.add("Moisturizer")
            }
        }

        // Add Sunscreen to all
        categories.add("Sunscreen")

        // Specific concerns
        if (result.acneSeverity > 0.2f) {
            categories.add("Serum") // Acne treatment
            categories.add("Exfoliator")
        }

        if (result.pigmentation != PigmentationLevel.LOW) {
            categories.add("Serum") // Brightening
            categories.add("Toner")
        }

        if (result.darkCircles > 0.5f) {
            categories.add("Eye Care")
        }

        return categories.distinct()
    }

    fun generateRecommendations(result: SkinAnalysisResult): List<Recommendation> {
        val recommendations = mutableListOf<Recommendation>()

        // Acne Logic
        if (result.acneSeverity > 0.4f) {
            recommendations.add(
                Recommendation(
                    title = "Target Acne",
                    description = "Use a cleanser with 2% Salicylic Acid to clear pores and reduce breakouts.",
                    icon = "🧴"
                )
            )
        }

        // Skin Type Logic
        when (result.skinType) {
            SkinType.DRY -> recommendations.add(
                Recommendation(
                    title = "Deep Hydration",
                    description = "Your skin is dry. Use a rich moisturizer with Hyaluronic Acid or Ceramides.",
                    icon = "💧"
                )
            )
            SkinType.OILY -> recommendations.add(
                Recommendation(
                    title = "Oil Control",
                    description = "Opt for oil-free, non-comedogenic gel moisturizers and Niacinamide serum.",
                    icon = "✨"
                )
            )
            SkinType.COMBINATION -> recommendations.add(
                Recommendation(
                    title = "Balanced Care",
                    description = "Use lightweight hydration on cheeks and focus oil control on the T-zone.",
                    icon = "⚖️"
                )
            )
            SkinType.NORMAL -> { /* No specific rec */ }
        }

        // Pigmentation Logic
        if (result.pigmentation == PigmentationLevel.HIGH || result.pigmentation == PigmentationLevel.MEDIUM) {
            recommendations.add(
                Recommendation(
                    title = "Brightening",
                    description = "Incorporate Vitamin C serum in the morning and always wear SPF 50.",
                    icon = "☀️"
                )
            )
        }

        // Dark Circles Logic
        if (result.darkCircles > 0.5f) {
            recommendations.add(
                Recommendation(
                    title = "Eye Care",
                    description = "Use a caffeine-infused eye cream to reduce puffiness and dark circles.",
                    icon = "👁️"
                )
            )
        }

        return recommendations
    }

    fun getMorningRoutine(result: SkinAnalysisResult): List<String> {
        return listOf(
            "Gentle Cleanser",
            if (result.pigmentation != PigmentationLevel.LOW) "Vitamin C Serum" else "Hydrating Serum",
            "Lightweight Moisturizer",
            "SPF 50+ Sunscreen"
        )
    }

    fun getNightRoutine(result: SkinAnalysisResult): List<String> {
        return listOf(
            "Double Cleanse",
            if (result.acneSeverity > 0.4f) "Salicylic Acid Treatment" else "Retinol (if tolerated)",
            "Night Recovery Cream",
            "Eye Cream"
        )
    }
}

data class Recommendation(
    val title: String,
    val description: String,
    val icon: String
)
