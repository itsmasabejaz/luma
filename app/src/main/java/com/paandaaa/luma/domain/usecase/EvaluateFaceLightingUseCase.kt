package com.paandaaa.luma.domain.usecase

import android.graphics.Bitmap
import android.graphics.Color
import javax.inject.Inject

class EvaluateFaceLightingUseCase @Inject constructor() {

    private val isEmulator: Boolean
        get() = (android.os.Build.FINGERPRINT.startsWith("generic")
                || android.os.Build.FINGERPRINT.startsWith("unknown")
                || android.os.Build.MODEL.contains("google_sdk")
                || android.os.Build.MODEL.contains("Emulator")
                || android.os.Build.MODEL.contains("Android SDK built for x86")
                || android.os.Build.MANUFACTURER.contains("Genymotion")
                || (android.os.Build.BRAND.startsWith("generic") && android.os.Build.DEVICE.startsWith("generic"))
                || "google_sdk" == android.os.Build.PRODUCT)
    
    operator fun invoke(bitmap: Bitmap): Boolean {
        if (isEmulator) return true

        // Simple average luminance calculation
        var totalLuminance = 0f
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        for (pixel in pixels) {
            val r = Color.red(pixel)
            val g = Color.green(pixel)
            val b = Color.blue(pixel)
            // Digital ITU BT.601 luminance formula
            totalLuminance += (0.299f * r + 0.587f * g + 0.114f * b)
        }

        val avgLuminance = totalLuminance / (width * height)
        
        // Thresholds for "good" lighting (typical range 0-255)
        return avgLuminance in 50f..230f
    }
}
