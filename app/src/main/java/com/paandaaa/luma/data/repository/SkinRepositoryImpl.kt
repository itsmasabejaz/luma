package com.paandaaa.luma.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.paandaaa.luma.data.local.ScanDao
import com.paandaaa.luma.data.mapper.toDomain
import com.paandaaa.luma.data.mapper.toEntity
import com.paandaaa.luma.domain.model.SkinAnalysisResult
import com.paandaaa.luma.domain.repository.SkinRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.GpuDelegate
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SkinRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: ScanDao // Injected Room DAO
) : SkinRepository {

    private var interpreter: Interpreter? = null
    private var gpuDelegate: GpuDelegate? = null

    init {
        setupMlModel()
    }

    private fun setupMlModel() {
        try {
            val modelFile = FileUtil.loadMappedFile(context, "model.tflite")
            val options = Interpreter.Options()

            val isEmulator = android.os.Build.FINGERPRINT.startsWith("generic") ||
                    android.os.Build.FINGERPRINT.startsWith("unknown") ||
                    android.os.Build.MODEL.contains("google_sdk") ||
                    android.os.Build.MODEL.contains("Emulator") ||
                    android.os.Build.MODEL.contains("Android SDK built for x86") ||
                    android.os.Build.MANUFACTURER.contains("Genymotion") ||
                    android.os.Build.PRODUCT.contains("sdk_gphone") ||
                    android.os.Build.PRODUCT.contains("google_sdk") ||
                    android.os.Build.PRODUCT.contains("sdk") ||
                    android.os.Build.PRODUCT.contains("sdk_x86") ||
                    android.os.Build.HARDWARE.contains("goldfish") ||
                    android.os.Build.HARDWARE.contains("ranchu")

            if (!isEmulator) {
                try {
                    gpuDelegate = GpuDelegate()
                    options.addDelegate(gpuDelegate)
                } catch (e: Exception) {
                    Log.w("SkinRepositoryImpl", "GPU Delegate failed, falling back to CPU", e)
                    gpuDelegate?.close()
                    gpuDelegate = null
                    options.numThreads = 4
                }
            } else {
                Log.i("SkinRepositoryImpl", "Running on Emulator: GPU Delegate bypassed by design")
                options.numThreads = 4
            }

            interpreter = Interpreter(modelFile, options)
        } catch (e: Exception) {
            Log.e("SkinRepositoryImpl", "Error initializing TFLite model", e)
        }
    }

    override suspend fun analyzeSkin(bitmap: Bitmap): SkinAnalysisResult = withContext(Dispatchers.Default) {
        if (interpreter == null) {
            setupMlModel() // Try to recover if it was garbage collected
        }

        requireNotNull(interpreter) { "TensorFlow Lite Interpreter is not initialized" }

        // 1. Preprocess the image (Ensure 224x224 matches your model's expected input)
        val imageProcessor = ImageProcessor.Builder()
            .add(ResizeOp(224, 224, ResizeOp.ResizeMethod.BILINEAR))
            .build()

        var tensorImage = TensorImage(org.tensorflow.lite.DataType.FLOAT32)
        tensorImage.load(bitmap)
        tensorImage = imageProcessor.process(tensorImage)

        // 2. Prepare output buffer for [1, 5] classification scores
        val outputScores = Array(1) { FloatArray(5) }

        // 3. Run Inference
        interpreter?.run(tensorImage.buffer, outputScores)

        // 4. Extract scores: [Blackheads, Cyst, Papules, Pustules, Whiteheads]
        val scores = outputScores[0]
        val blackheads = scores[0]
        val cyst = scores[1]
        val papules = scores[2]
        val pustules = scores[3]
        val whiteheads = scores[4]

        // acneSeverity is the max of the inflammatory acne classes
        val acneSeverity = maxOf(cyst, papules, pustules, whiteheads).coerceIn(0f, 1f)

        // Determine Skin Type: Blackheads/Pustules suggest oily/combination, else normal/dry
        val skinType = com.paandaaa.luma.domain.model.SkinType.entries.let { entries ->
            when {
                blackheads > 0.4f || pustules > 0.4f -> com.paandaaa.luma.domain.model.SkinType.OILY
                whiteheads > 0.3f || cyst > 0.3f -> com.paandaaa.luma.domain.model.SkinType.COMBINATION
                else -> com.paandaaa.luma.domain.model.SkinType.NORMAL
            }
        }

        val skinTypeIndex = when (skinType) {
            com.paandaaa.luma.domain.model.SkinType.DRY -> 0
            com.paandaaa.luma.domain.model.SkinType.OILY -> 1
            com.paandaaa.luma.domain.model.SkinType.COMBINATION -> 2
            com.paandaaa.luma.domain.model.SkinType.NORMAL -> 3
        }
        val rawSkinType = FloatArray(4).apply { this[skinTypeIndex] = 1f }

        // Determine Pigmentation level based on non-inflammatory spots (Blackheads)
        val rawPigmentation = blackheads.coerceIn(0f, 1f)

        // Determine Dark Circles based on inflammatory presence (or slight fallback)
        val rawDarkCircles = if (cyst > 0.5f || papules > 0.5f) 0.6f else 0.2f

        // 5. Build and return result using robust constructor helper
        return@withContext SkinAnalysisResult.fromTFLiteOutputs(
            rawAcne = acneSeverity,
            rawSkinType = rawSkinType,
            rawPigmentation = rawPigmentation,
            rawDarkCircles = rawDarkCircles,
            rawHydration = when (skinType) {
                com.paandaaa.luma.domain.model.SkinType.DRY -> 0.35f
                com.paandaaa.luma.domain.model.SkinType.NORMAL -> 0.80f
                com.paandaaa.luma.domain.model.SkinType.OILY -> 0.65f
                com.paandaaa.luma.domain.model.SkinType.COMBINATION -> 0.55f
            },
            rawWrinkles = if (acneSeverity > 0.5f) 0.15f else 0.25f
        )
    }

    // --- Database Operations (Delegated directly to Room) ---

    override suspend fun saveResult(result: SkinAnalysisResult): Long = withContext(Dispatchers.IO) {
        dao.insertResult(result.toEntity())
    }

    override fun getAllResults(): Flow<List<SkinAnalysisResult>> {
        return dao.getAllResults().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getLatestResult(): Flow<SkinAnalysisResult?> {
        return dao.getLatestResult().map { it?.toDomain() }
    }

    override fun getResultById(id: Long): Flow<SkinAnalysisResult?> {
        return dao.getResultById(id).map { it?.toDomain() }
    }

    // --- Memory Management ---

    fun release() {
        interpreter?.close()
        interpreter = null
        gpuDelegate?.close()
        gpuDelegate = null
    }
}