package com.paandaaa.luma.domain.usecase

import com.paandaaa.luma.domain.model.FaceLandmarks
import com.paandaaa.luma.domain.model.RectF
import javax.inject.Inject

class EvaluateFacePositionUseCase @Inject constructor() {

    fun isCentered(landmarks: FaceLandmarks, screenWidth: Int, screenHeight: Int): Boolean {
        val face = landmarks.boundingBox
        
        // Define a central "safe area" (e.g., center 60% of screen)
        val horizontalMargin = screenWidth * 0.2f
        val verticalMargin = screenHeight * 0.2f
        
        val safeArea = RectF(
            left = horizontalMargin,
            top = verticalMargin,
            right = screenWidth - horizontalMargin,
            bottom = screenHeight - verticalMargin
        )

        val faceCenterX = face.centerX * screenWidth
        val faceCenterY = face.centerY * screenHeight

        return faceCenterX in safeArea.left..safeArea.right &&
               faceCenterY in safeArea.top..safeArea.bottom
    }

    fun isFrontalView(landmarks: FaceLandmarks): Boolean {
        // Pitch and Yaw thresholds (in degrees) for a frontal view
        val pitchThreshold = 15f
        val yawThreshold = 15f

        return Math.abs(landmarks.pitch) < pitchThreshold &&
               Math.abs(landmarks.yaw) < yawThreshold
    }
}
