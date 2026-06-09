package com.paandaaa.luma.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import com.paandaaa.luma.domain.model.SkinAnalysisResult
import com.paandaaa.luma.domain.model.ProductModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkinAnalysisBottomSheet(
    showSheet: Boolean,
    result: SkinAnalysisResult?,
    recommendedProducts: List<ProductModel>,
    onDismiss: () -> Unit,
    onContinueClick: () -> Unit
) {
    // Controls the slide-in/slide-out animation and state
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false
    )

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            // Bottom Sheet Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Analysis Complete",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (result != null) {
                    ResultRow(label = "Skin Type", value = result.skinType.displayName)
                    ResultRow(label = "Acne Severity", value = when {
                        result.acneSeverity < 0.1f -> "Clear"
                        result.acneSeverity < 0.4f -> "Mild"
                        result.acneSeverity < 0.7f -> "Moderate"
                        else -> "Severe"
                    })
                    ResultRow(label = "Hydration", value = "${(result.hydrationLevel * 100).toInt()}%")
                    ResultRow(label = "Wrinkles", value = if (result.wrinkles < 0.2f) "Smooth" else "Visible")
                    ResultRow(label = "Dark Circles", value = if (result.darkCircles < 0.3f) "None" else "Noticeable")
                    ResultRow(label = "Overall Score", value = "${result.overallScore}/100")
                }

                if (recommendedProducts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Recommended for You",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(recommendedProducts) { product ->
                            ProductItem(
                                product = product,
                                onFavoriteToggle = {},
                                modifier = Modifier.width(160.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Action Button
                Button(
                    onClick = onContinueClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E88E5)
                    )
                ) {
                    Text("View Full Report", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
            }
        }
    }
}

// Helper composable for clean rows
@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 16.sp, color = Color.DarkGray)
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    }
}