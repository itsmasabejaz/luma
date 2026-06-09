package com.paandaaa.luma.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class SkinAnalysisResult(
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),

    // Severity Scores (0.0 to 1.0)
    val acneSeverity: Float,
    val hydrationLevel: Float,
    val wrinkles: Float,
    val darkCircles: Float,

    // Legacy fields for backward compatibility or extra info
    val skinType: SkinType = SkinType.NORMAL,
    val pigmentation: PigmentationLevel = PigmentationLevel.LOW,
    val overallScore: Int = 0
) {
    companion object {
        /**
         * Helper to convert raw TFLite float outputs into your structured domain model.
         */
        fun fromTFLiteOutputs(
            rawAcne: Float,           // 0.0 to 1.0
            rawSkinType: FloatArray,  // [DRY, OILY, COMBINATION, NORMAL]
            rawPigmentation: Float,   // 0.0 to 1.0
            rawDarkCircles: Float,    // 0.0 to 1.0
            rawHydration: Float = 0.5f,
            rawWrinkles: Float = 0.2f
        ): SkinAnalysisResult {

            // 1. Map Skin Type
            val maxIndex = rawSkinType.indices.maxByOrNull { rawSkinType[it] } ?: 3
            val mappedSkinType = SkinType.entries.getOrElse(maxIndex) { SkinType.NORMAL }

            // 2. Map Pigmentation
            val mappedPigmentation = when {
                rawPigmentation < 0.33f -> PigmentationLevel.LOW
                rawPigmentation < 0.66f -> PigmentationLevel.MEDIUM
                else -> PigmentationLevel.HIGH
            }

            // 3. Calculate overall score (Legacy logic adapted)
            var score = 100
            score -= (rawAcne * 40).toInt()
            score -= (rawWrinkles * 20).toInt()
            score -= (if (rawDarkCircles > 0.5f) 10 else 0)
            if (rawHydration < 0.5f) score -= 10

            return SkinAnalysisResult(
                acneSeverity = rawAcne.coerceIn(0f, 1f),
                hydrationLevel = rawHydration.coerceIn(0f, 1f),
                wrinkles = rawWrinkles.coerceIn(0f, 1f),
                darkCircles = rawDarkCircles.coerceIn(0f, 1f),
                skinType = mappedSkinType,
                pigmentation = mappedPigmentation,
                overallScore = score.coerceIn(0, 100)
            )
        }
    }
}

@Serializable
enum class SkinType(val displayName: String) {
    DRY("Dry"),
    OILY("Oily"),
    COMBINATION("Combination"),
    NORMAL("Normal")
}

@Serializable
enum class PigmentationLevel(val displayName: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}
