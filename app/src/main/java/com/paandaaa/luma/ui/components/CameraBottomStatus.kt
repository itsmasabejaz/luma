package com.paandaaa.luma.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CameraBottomStatus(
    isLightingGood: Boolean,
    isFrontalView: Boolean,
    isCentered: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 56.dp)
    ) {
        StatusIndicatorItem(
            title = "Lighting",
            isGood = isLightingGood
        )

        StatusIndicatorItem(
            title = "Look Straight",
            isGood = isFrontalView
        )

        StatusIndicatorItem(
            title = "Face Position",
            isGood = isCentered
        )
    }
}

@Composable
private fun StatusIndicatorItem(
    title: String,
    isGood: Boolean
) {
    // Premium UI Touch: Smoothly animate the colors when the state changes
    val activeColor = Color(0xFF4ADE80) // A nice, modern bright green
    val inactiveColor = Color.White

    val currentColor by animateColorAsState(
        targetValue = if (isGood) activeColor else inactiveColor,
        animationSpec = tween(durationMillis = 300),
        label = "colorAnimation"
    )

    val currentBgColor by animateColorAsState(
        targetValue = if (isGood) activeColor.copy(alpha = 0.2f) else inactiveColor.copy(alpha = 0.2f),
        animationSpec = tween(durationMillis = 300),
        label = "bgColorAnimation"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = currentColor,
                    shape = CircleShape
                )
                .background(
                    color = currentBgColor,
                    shape = CircleShape
                )
                .size(56.dp),
        ) {
            Icon(
                imageVector = if (isGood) Icons.Default.Check else Icons.Default.Close,
                contentDescription = title,
                tint = currentColor,
                modifier = Modifier.size(28.dp)
            )
        }

        Text(
            text = title,
            style = TextStyle(
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        )

        Text(
            text = if (isGood) "Perfect" else "Not Good",
            style = TextStyle(
                color = currentColor, // Text color also matches the icon!
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}