package com.paandaaa.luma.domain.model

import android.graphics.Bitmap

data class FaceValidationState(
    // Individual condition flags
    val isFaceDetected: Boolean = false,
    val isLightingGood: Boolean = false,
    val isCentered: Boolean = false,
    val isFrontalView: Boolean = false,

    // Overall progress and result
    val overallProgress: Float = 0f,
    val isSuccess: Boolean = false,

    // Holds the final image when scan hits 100%
    val capturedImage: Bitmap? = null,

    // ML Analysis states
    val isAnalyzing: Boolean = false,
    val analysisResult: SkinAnalysisResult? = null,
    val savedResultId: Long? = null
) {
    /**
     * Generates a helpful message for the user based on the current state.
     * Checks in order of priority.
     */
    val userFeedbackMessage: String
        get() = when {
            analysisResult != null -> "Analysis complete!"
            isAnalyzing -> "Analyzing skin..."
            isSuccess -> "Perfect! Hold still..." // Changed this since you added a 3-second countdown
            overallProgress > 0f -> "Hold still... ${(overallProgress * 100).toInt()}%"
            !isFaceDetected -> "Position your face in the frame"
            !isLightingGood -> "Move to a better lit area"
            !isCentered -> "Center your face in the oval"
            !isFrontalView -> "Look straight at the camera"
            else -> "Ready"
        }
}