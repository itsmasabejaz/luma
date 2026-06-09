package com.paandaaa.luma.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.paandaaa.luma.domain.model.SkinAnalysisResult
import com.paandaaa.luma.ui.components.CameraBottomStatus
import com.paandaaa.luma.ui.components.CameraLivePreview
import kotlinx.coroutines.delay
import androidx.camera.core.CameraSelector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.paandaaa.luma.ui.components.CountDownTimer
import com.paandaaa.luma.ui.components.FaceGuideOverlay
import com.paandaaa.luma.ui.viewmodel.FaceCaptureViewModel




@Composable
fun CameraScreen(
    onBackClick: () -> Unit,
    onViewFullReport: (Long) -> Unit,
    viewModel: FaceCaptureViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val context = LocalContext.current

    // 1. New states for the countdown
    var isCountingDown by remember { mutableStateOf(false) }
    var countdownValue by remember { mutableStateOf(3) }

    // Get recommended products from ViewModel
    val recommendedProducts by viewModel.recommendedProducts.collectAsState()

    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }.toInt()
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }.toInt()

    // Track if permission is granted
    var hasCameraPermission by remember {
        mutableStateOf(context.checkCameraPermission())
    }

    // Gating state to ensure the window architecture settles before binding CameraX
    var isLayoutReady by remember { mutableStateOf(false) }

    // Permission launcher activity contract
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasCameraPermission = isGranted
        }
    )

    // Start countdown when face is perfectly aligned
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess && !isCountingDown && uiState.analysisResult == null && uiState.savedResultId == null) {
            isCountingDown = true
            countdownValue = 3
        } else if (!uiState.isSuccess && isCountingDown && uiState.analysisResult == null) {
            // Optional: Cancel timer if they move their face away!
            isCountingDown = false
        }
    }

    // The actual ticker that runs when isCountingDown is true
    LaunchedEffect(isCountingDown) {
        if (isCountingDown) {
            while (countdownValue > 0) {
                delay(1000L) // Wait 1 second

                // If they moved their face and we canceled it, break out
                if (!isCountingDown) return@LaunchedEffect

                countdownValue -= 1
            }

            // TIMER HIT 0! SNAP THE PHOTO!
            isCountingDown = false

            // 1. Tell ViewModel to save the exact frame that is on screen right now
            viewModel.captureWinningFrameAndAnalyze()
        }
    }

    // Auto-redirect to report when analysis is complete
    LaunchedEffect(uiState.savedResultId) {
        uiState.savedResultId?.let { id ->
            onViewFullReport(id)
        }
    }

    // Maintain the lens state here
    var lensFacing by remember { mutableStateOf(CameraSelector.DEFAULT_FRONT_CAMERA) }


    // Handles the staggered startup sequence safely
    LaunchedEffect(Unit) {
        // Yield to the main thread for 150ms to pass the OS startup/layout check
        delay(150)
        isLayoutReady = true

        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Reset the state when the camera screen is first opened
    LaunchedEffect(Unit) {
        viewModel.resetState()

        delay(150)
        isLayoutReady = true

        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Root UI Layout Container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = Color.Black
            )
    ) {

        // Boot CameraX ONLY when layout passes stability check AND permissions exist
        if (hasCameraPermission && isLayoutReady) {
            CameraLivePreview(
                cameraSelector = lensFacing,
                onFrame = { imageProxy ->
                    viewModel.onFrameAvailable(imageProxy, screenWidthPx, screenHeightPx)
                }
            )
        } else {
            // Safe background layer prevents initial launch color flashes
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        // Overlay your other custom UI components here safely
        if (isCountingDown) {
            CountDownTimer(currentCount = countdownValue)
        } else if (!uiState.isSuccess) {
            FaceGuideOverlay(progress = uiState.overallProgress)
        }

        // User feedback text positioned relative to the center (above the oval)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .absolutePadding(bottom = 90.dp)
        ) {
            Text(
                text = uiState.userFeedbackMessage,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-250).dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Top Row Buttons
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 8.dp,
                )
                .absolutePadding(top = 32.dp)
        ) {
            // Top button
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.width(60.dp)
                ) {
                    Row (
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBackIosNew,
                            contentDescription = "Back Arrow",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text (
                            text = "Back",
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        )
                    }
                }
                IconButton(
                    onClick = {
                        // Toggle between back and front camera selectors
                        lensFacing = if (lensFacing == CameraSelector.DEFAULT_BACK_CAMERA) {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        } else {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Default.FlipCameraAndroid,
                        contentDescription = "Flip Camera",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Bottom Status
            CameraBottomStatus(
                isLightingGood = uiState.isLightingGood,
                isFrontalView = uiState.isFrontalView,
                isCentered = uiState.isCentered
            )
        }
    }
}

// Helper extension function to check permission state
private fun Context.checkCameraPermission(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
}

