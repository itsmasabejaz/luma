package com.paandaaa.luma.data.mapper


import com.paandaaa.luma.data.local.ScanResultEntity
import com.paandaaa.luma.domain.model.PigmentationLevel
import com.paandaaa.luma.domain.model.SkinAnalysisResult
import com.paandaaa.luma.domain.model.SkinType
import kotlin.math.roundToInt

// Domain -> Database Entity
fun SkinAnalysisResult.toEntity(): ScanResultEntity {
    return ScanResultEntity(
        id = this.id,
        date = this.timestamp,
        acneScore = (this.acneSeverity * 100).roundToInt(),
        skinType = this.skinType.name,
        pigmentation = this.pigmentation.name,
        darkCircles = this.darkCircles > 0.5f,
        hydrationLevel = (this.hydrationLevel * 100).roundToInt(),
        textureScore = (this.wrinkles * 100).roundToInt(),
        rednessLevel = 0, 
        oilinessLevel = 0,
        overallScore = this.overallScore
    )
}

// Database Entity -> Domain
fun ScanResultEntity.toDomain(): SkinAnalysisResult {
    return SkinAnalysisResult(
        id = this.id,
        timestamp = this.date,
        acneSeverity = this.acneScore / 100f,
        hydrationLevel = this.hydrationLevel / 100f,
        wrinkles = this.textureScore / 100f,
        darkCircles = if (this.darkCircles) 1.0f else 0.0f,
        skinType = try { SkinType.valueOf(this.skinType) } catch (e: Exception) { SkinType.NORMAL },
        pigmentation = try { PigmentationLevel.valueOf(this.pigmentation) } catch (e: Exception) { PigmentationLevel.LOW },
        overallScore = this.overallScore
    )
}
