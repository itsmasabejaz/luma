package com.paandaaa.luma.ui.viewmodel

import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paandaaa.luma.domain.RecommendationEngine
import com.paandaaa.luma.domain.model.FaceValidationState
import com.paandaaa.luma.domain.model.ProductModel
import com.paandaaa.luma.domain.repository.FaceRepository
import com.paandaaa.luma.domain.repository.ProductRepository
import com.paandaaa.luma.domain.repository.SkinRepository
import com.paandaaa.luma.domain.usecase.EvaluateFaceLightingUseCase
import com.paandaaa.luma.domain.usecase.EvaluateFacePositionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FaceCaptureViewModel @Inject constructor(
    private val faceRepository: FaceRepository,
    private val skinRepository: SkinRepository,
    private val productRepository: ProductRepository,
    private val evaluateFaceLightingUseCase: EvaluateFaceLightingUseCase,
    private val evaluateFacePositionUseCase: EvaluateFacePositionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FaceValidationState())
    val uiState: StateFlow<FaceValidationState> = _uiState.asStateFlow()

    private val _recommendedProducts = MutableStateFlow<List<ProductModel>>(emptyList())
    val recommendedProducts: StateFlow<List<ProductModel>> = _recommendedProducts.asStateFlow()

    private var successStartTime: Long = 0L

    // Prevents queueing up hundreds of frames if device is slow
    private var isProcessingFrame = false

    private var lastValidBitmap: Bitmap? = null

    fun onFrameAvailable(imageProxy: ImageProxy, screenWidth: Int, screenHeight: Int) {
        // 1. Drop frames if we are already busy or if we have successfully finished
        if (isProcessingFrame || _uiState.value.isSuccess) {
            imageProxy.close()
            return
        }

        isProcessingFrame = true

        viewModelScope.launch {
            try {
                // Keep the bitmap so we can check lighting and save it upon success
                val bitmap = imageProxy.toBitmap()
                lastValidBitmap = bitmap

                // 2. Await the suspend function directly (no more .collect)
                val landmarks = faceRepository.detectFace(imageProxy)

                if (landmarks == null) {
                    resetProgress(isFaceDetected = false)
                } else {
                    val isLightingGood = evaluateFaceLightingUseCase(bitmap)
                    val isCentered = evaluateFacePositionUseCase.isCentered(landmarks, screenWidth, screenHeight)
                    val isFrontalView = evaluateFacePositionUseCase.isFrontalView(landmarks)

                    val allConditionsMet = isLightingGood && isCentered && isFrontalView

                    if (allConditionsMet) {
                        if (successStartTime == 0L) {
                            successStartTime = System.currentTimeMillis()
                        }

                        val elapsed = System.currentTimeMillis() - successStartTime
                        val progress = (elapsed / 2000f).coerceIn(0f, 1f) // 2-second scan
                        val isFinished = progress >= 1f

                        _uiState.update {
                            it.copy(
                                isFaceDetected = true,
                                isLightingGood = true,
                                isCentered = true,
                                isFrontalView = true,
                                overallProgress = progress,
                                isSuccess = isFinished,
                                capturedImage = bitmap // Always keep the latest valid bitmap while successful
                            )
                        }
                    } else {
                        // Face detected, but conditions aren't met
                        resetProgress(
                            isFaceDetected = true,
                            isLightingGood = isLightingGood,
                            isCentered = isCentered,
                            isFrontalView = isFrontalView
                        )
                    }
                }
            } finally {
                // 4. CRITICAL: Always close the imageProxy to keep the camera running smoothly
                imageProxy.close()
                isProcessingFrame = false
            }
        }
    }

    fun captureWinningFrameAndAnalyze() {
        val bitmapToAnalyze = _uiState.value.capturedImage ?: lastValidBitmap ?: return

        _uiState.update { it.copy(isAnalyzing = true) }

        viewModelScope.launch {
            try {
                val result = skinRepository.analyzeSkin(bitmapToAnalyze)
                val savedId = skinRepository.saveResult(result)
                _uiState.update { 
                    it.copy(
                        isAnalyzing = false, 
                        analysisResult = result,
                        savedResultId = savedId
                    ) 
                }

                // Fetch recommendations
                val recommendedCategories = RecommendationEngine.getRecommendedCategories(result)
                
                productRepository.getAllProducts().take(1).collect { allProducts ->
                    val filtered = allProducts.filter { product ->
                        recommendedCategories.any { category -> 
                            product.category.contains(category, ignoreCase = true) 
                        }
                    }.take(5)
                    _recommendedProducts.value = filtered
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isAnalyzing = false) }
            }
        }
    }

    private fun resetProgress(
        isFaceDetected: Boolean = false,
        isLightingGood: Boolean = false,
        isCentered: Boolean = false,
        isFrontalView: Boolean = false
    ) {
        successStartTime = 0L
        _uiState.update {
            it.copy(
                isFaceDetected = isFaceDetected,
                isLightingGood = isLightingGood,
                isCentered = isCentered,
                isFrontalView = isFrontalView,
                overallProgress = 0f
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        faceRepository.release()
    }

    fun resetState() {
        _uiState.value = FaceValidationState()
        successStartTime = 0L
        isProcessingFrame = false
        lastValidBitmap = null
    }
}
