package com.paandaaa.luma.domain.repository

import android.graphics.Bitmap
import com.paandaaa.luma.domain.model.SkinAnalysisResult
import kotlinx.coroutines.flow.Flow

interface SkinRepository {
    suspend fun analyzeSkin(bitmap: Bitmap): SkinAnalysisResult
    suspend fun saveResult(result: SkinAnalysisResult): Long
    fun getAllResults(): Flow<List<SkinAnalysisResult>>
    fun getLatestResult(): Flow<SkinAnalysisResult?>
    fun getResultById(id: Long): Flow<SkinAnalysisResult?>
}