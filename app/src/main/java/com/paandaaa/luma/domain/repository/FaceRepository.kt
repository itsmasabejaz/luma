package com.paandaaa.luma.domain.repository

import androidx.camera.core.ImageProxy
import com.paandaaa.luma.domain.model.FaceLandmarks

interface FaceRepository {

    /**
     * Analyzes a single camera frame to detect face landmarks.
     * @param imageProxy The current frame from CameraX.
     * @return [FaceLandmarks] if exactly one face is detected, or null if no face/multiple faces are found.
     */
    suspend fun detectFace(imageProxy: ImageProxy): FaceLandmarks?

    /**
     * Cleans up MediaPipe resources when the camera is closed.
     */
    fun release()
}