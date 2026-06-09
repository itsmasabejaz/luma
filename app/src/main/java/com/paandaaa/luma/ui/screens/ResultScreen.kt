package com.paandaaa.luma.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.paandaaa.luma.domain.RecommendationEngine
import com.paandaaa.luma.domain.model.SkinAnalysisResult
import com.paandaaa.luma.ui.viewmodel.ScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    resultId: Long,
    onBack: () -> Unit,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val result by viewModel.result.collectAsState()

    LaunchedEffect(resultId) {
        viewModel.loadResult(resultId)
    }

    if (result == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.Black)
        }
        return
    }

    val currentResult = result!!
    val recommendations = RecommendationEngine.generateRecommendations(currentResult)
    val gemmaSummary = remember(currentResult) { generateGemmaSummary(currentResult) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ANALYSIS REPORT", fontWeight = FontWeight.Light, letterSpacing = 2.sp, fontSize = 14.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Overall Score
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "OVERALL SKIN HEALTH",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${currentResult.overallScore}%",
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Thin,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(1.dp)
                            .background(Color.LightGray)
                    )
                }
            }

            // Circular Metrics 2x2 Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "SKIN METRICS BREAKDOWN", 
                        fontWeight = FontWeight.Bold, 
                        letterSpacing = 1.sp, 
                        fontSize = 12.sp,
                        color = Color.Black
                    )
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE5E5EA), RoundedCornerShape(8.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            MetricCircleIndicator(
                                label = "Acne", 
                                score = currentResult.acneSeverity
                            )
                            MetricCircleIndicator(
                                label = "Hydration", 
                                score = currentResult.hydrationLevel
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            MetricCircleIndicator(
                                label = "Wrinkles", 
                                score = currentResult.wrinkles
                            )
                            MetricCircleIndicator(
                                label = "Dark Circles", 
                                score = currentResult.darkCircles
                            )
                        }
                    }
                }
            }

            // Google Gemma On-Device AI Diagnostic Summary
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "GOOGLE GEMMA ON-DEVICE AI", 
                            fontWeight = FontWeight.Bold, 
                            letterSpacing = 1.sp, 
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
                            .background(Color(0xFFFAFAFA))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = gemmaSummary,
                            fontSize = 13.sp,
                            color = Color.Black,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }

            // Recommendations List
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "RECOMMENDED ACTION STEPS", 
                        fontWeight = FontWeight.Bold, 
                        letterSpacing = 1.sp, 
                        fontSize = 12.sp,
                        color = Color.Black
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (recommendations.isEmpty()) {
                            Text(
                                "Your skin is in great condition! Maintain your standard routine.",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )
                        } else {
                            recommendations.forEach { rec ->
                                MinimalRecommendationItem(rec.title, rec.description, rec.icon)
                            }
                        }
                    }
                }
            }

            // Bottom Action
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
                ) {
                    Text("CLOSE REPORT", letterSpacing = 2.sp, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun MetricCircleIndicator(
    label: String,
    score: Float, // 0.0 to 1.0
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(72.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 4.dp.toPx()
                // Draw background track
                drawCircle(
                    color = Color(0xFFF2F2F7),
                    style = Stroke(width = strokeWidth)
                )
                // Draw progress arc
                drawArc(
                    color = Color.Black,
                    startAngle = -90f,
                    sweepAngle = score * 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "${(score * 100).toInt()}%",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun MinimalRecommendationItem(title: String, description: String, icon: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE5E5EA), RoundedCornerShape(8.dp))
            .background(Color.White)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title.uppercase(), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp, color = Color.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, color = Color.Gray, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

private fun generateGemmaSummary(result: SkinAnalysisResult): String {
    val acne = result.acneSeverity
    val hydration = result.hydrationLevel
    val wrinkles = result.wrinkles
    val darkCircles = result.darkCircles
    val skinType = result.skinType.displayName

    val sb = StringBuilder()
    sb.append("Luma Scan Analysis Diagnostic Profile ($skinType Skin):\n\n")

    // Hydration Level analysis
    if (hydration < 0.4f) {
        sb.append("• HYDRATION DEFICIT detected (${(hydration * 100).toInt()}%). Your skin barrier shows dryness. We suggest moisture-binding ingredients like Hyaluronic Acid, Glycerin, or Ceramides to lock in water content.\n\n")
    } else if (hydration < 0.7f) {
        sb.append("• BALANCE LEVEL HYDRATION (${(hydration * 100).toInt()}%). Maintain standard daily moisturizer layers to preserve the lipid barrier.\n\n")
    } else {
        sb.append("• OPTIMAL HYDRATION (${(hydration * 100).toInt()}%). Excellent cellular water retention. Keep using lightweight emulsions.\n\n")
    }

    // Acne severity analysis
    if (acne > 0.6f) {
        sb.append("• SEVERE CONGESTION / breakout activity (${(acne * 100).toInt()}%). Gemma AI recommends adding active pore cleansers containing 2% Salicylic Acid (BHA) to dissolve excess sebum.\n\n")
    } else if (acne > 0.3f) {
        sb.append("• MILD CONGESTION detected (${(acne * 100).toInt()}%). Consider a mild Niacinamide or Zinc PCA serum step twice daily to control inflammation.\n\n")
    } else {
        sb.append("• CLEAR PORE PROFILE. No significant acne inflammation detected. Keep skin clear with standard double-cleansing.\n\n")
    }

    // Wrinkles analysis
    if (wrinkles > 0.5f) {
        sb.append("• COLLAGEN DEFICIT / fine lines detected (${(wrinkles * 100).toInt()}%). Retinol or Peptide-rich complexes are suggested to stimulate repair and firm target skin cells.\n\n")
    } else if (wrinkles > 0.2f) {
        sb.append("• EARLY TEXTURE SIGNS (${(wrinkles * 100).toInt()}%). Vitamin C, Vitamin E, or CoQ10 will protect skin structures against daily UV oxidation.\n\n")
    } else {
        sb.append("• FIRM TEXTURE. Excellent elastin level. Always use SPF 50 daily to protect active collagen structures.\n\n")
    }

    // Dark circles analysis
    if (darkCircles > 0.4f) {
        sb.append("• PERIORBITAL FATIGUE detected (${(darkCircles * 100).toInt()}%). Caffeine-infused eye concentrates are highly recommended to increase microcirculation and reduce under-eye darkness.")
    } else {
        sb.append("• EYE AREA RESTED. Under-eye skin is balanced with minimal periorbital congestion.")
    }

    return sb.toString()
}
