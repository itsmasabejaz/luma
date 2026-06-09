package com.paandaaa.luma.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult
import com.paandaaa.luma.domain.model.FaceLandmarks
import com.paandaaa.luma.domain.model.RectF
import com.paandaaa.luma.domain.repository.FaceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FaceRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : FaceRepository {

    private var faceLandmarker: FaceLandmarker? = null

    init {
        setupFaceLandmarker()
    }

    private fun setupFaceLandmarker() {
        try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("face_landmarker.task")
                .build()

            val options = FaceLandmarker.FaceLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                // IMAGE mode allows synchronous processing, perfect for a suspend function
                .setRunningMode(RunningMode.IMAGE)
                .build()

            faceLandmarker = FaceLandmarker.createFromOptions(context, options)
        } catch (e: Exception) {
            Log.e("FaceRepositoryImpl", "Error initializing FaceLandmarker", e)
        }
    }

    private val isEmulator: Boolean
        get() = (android.os.Build.FINGERPRINT.startsWith("generic")
                || android.os.Build.FINGERPRINT.startsWith("unknown")
                || android.os.Build.MODEL.contains("google_sdk")
                || android.os.Build.MODEL.contains("Emulator")
                || android.os.Build.MODEL.contains("Android SDK built for x86")
                || android.os.Build.MANUFACTURER.contains("Genymotion")
                || (android.os.Build.BRAND.startsWith("generic") && android.os.Build.DEVICE.startsWith("generic"))
                || "google_sdk" == android.os.Build.PRODUCT)

    override suspend fun detectFace(imageProxy: ImageProxy): FaceLandmarks? = withContext(Dispatchers.Default) {
        // FIX: If the landmarker was released during a previous session, set it up again!
        if (faceLandmarker == null) {
            setupFaceLandmarker()
        }

        // If it STILL failed to initialize, fallback on emulator
        if (faceLandmarker == null) {
            if (isEmulator) {
                return@withContext FaceLandmarks(
                    boundingBox = RectF(0.3f, 0.2f, 0.7f, 0.8f),
                    pitch = 0f,
                    yaw = 0f,
                    roll = 0f
                )
            }
            return@withContext null
        }

        try {
            val bitmap = imageProxy.toBitmap()
            val matrix = Matrix().apply {
                postRotate(imageProxy.imageInfo.rotationDegrees.toFloat())
                // Mirror if using front camera
                postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f)
            }

            val rotatedBitmap = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
            )

            val mpImage = BitmapImageBuilder(rotatedBitmap).build()

            // Synchronously process the image on the Default dispatcher
            val result = faceLandmarker?.detect(mpImage)

            val detected = result?.let { mapToDomain(it) }
            if (detected == null && isEmulator) {
                return@withContext FaceLandmarks(
                    boundingBox = RectF(0.3f, 0.2f, 0.7f, 0.8f),
                    pitch = 0f,
                    yaw = 0f,
                    roll = 0f
                )
            }
            return@withContext detected

        } catch (e: Exception) {
            Log.e("FaceRepositoryImpl", "Error detecting face", e)
            if (isEmulator) {
                return@withContext FaceLandmarks(
                    boundingBox = RectF(0.3f, 0.2f, 0.7f, 0.8f),
                    pitch = 0f,
                    yaw = 0f,
                    roll = 0f
                )
            }
            return@withContext null
        }
    }

    override fun release() {
        faceLandmarker?.close()
        faceLandmarker = null
    }

    private fun mapToDomain(result: FaceLandmarkerResult): FaceLandmarks? {
        val faceLandmarks = result.faceLandmarks().firstOrNull() ?: return null

        var minX = 1f; var maxX = 0f; var minY = 1f; var maxY = 0f
        for (landmark in faceLandmarks) {
            minX = minOf(minX, landmark.x())
            maxX = maxOf(maxX, landmark.x())
            minY = minOf(minY, landmark.y())
            maxY = maxOf(maxY, landmark.y())
        }

        val nose = faceLandmarks[4]
        val leftEye = faceLandmarks[33]
        val rightEye = faceLandmarks[263]

        val yaw = (nose.x() - (leftEye.x() + rightEye.x()) / 2f) * 100f

        val forehead = faceLandmarks[10]
        val chin = faceLandmarks[152]
        val verticalMid = (forehead.y() + chin.y()) / 2f
        val pitch = (nose.y() - verticalMid) * 100f

        val roll = Math.toDegrees(kotlin.math.atan2((rightEye.y() - leftEye.y()).toDouble(), (rightEye.x() - leftEye.x()).toDouble())).toFloat()

        return FaceLandmarks(
            boundingBox = RectF(minX, minY, maxX, maxY),
            pitch = pitch,
            yaw = yaw,
            roll = roll
        )
    }
}