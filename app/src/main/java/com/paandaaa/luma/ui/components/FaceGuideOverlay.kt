package com.paandaaa.luma.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun FaceGuideOverlay(progress: Float) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300),
        label = "Progress"
    )

    val strokeColor by animateColorAsState(
        targetValue = if (progress >= 1f) Color(0xFF4CAF50) else Color.White.copy(alpha = 0.5f),
        label = "StrokeColor"
    )

    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        val width = size.width
        val height = size.height
        val ovalWidth = width * 0.7f
        val ovalHeight = height * 0.5f

        // Center horizontally
        val offsetX = (width - ovalWidth) / 2f

        // Shift vertically: 0.5f would be absolute center.
        // 0.35f shifts it up. Decrease this value (e.g., 0.25f) to move it even higher.
        val offsetY = (height - ovalHeight) * 0.35f

        val ovalOffset = Offset(offsetX, offsetY)
        val ovalSize = Size(ovalWidth, ovalHeight)

        // Draw dimmed background with a hole
        drawArc(
            color = Color.White.copy(alpha = 0.2f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = ovalOffset,
            size = ovalSize,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw animated progress
        drawArc(
            color = strokeColor,
            startAngle = -90f,
            sweepAngle = 360f * animatedProgress,
            useCenter = false,
            topLeft = ovalOffset,
            size = ovalSize,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}