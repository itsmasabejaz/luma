package com.paandaaa.luma.domain.model

data class FaceLandmarks(
    val boundingBox: RectF,
    val pitch: Float,
    val yaw: Float,
    val roll: Float
)

data class RectF(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
}
