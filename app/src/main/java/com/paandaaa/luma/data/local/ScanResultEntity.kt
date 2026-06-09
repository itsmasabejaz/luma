package com.paandaaa.luma.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_results")
data class ScanResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val acneScore: Int,
    val skinType: String,
    val pigmentation: String,
    val darkCircles: Boolean,
    val hydrationLevel: Int,
    val textureScore: Int,
    val rednessLevel: Int,
    val oilinessLevel: Int,
    val overallScore: Int
)
