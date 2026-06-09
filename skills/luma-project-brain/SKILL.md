---
name: luma-project-brain
description: >-
  Provides comprehensive knowledge, architecture guidelines, design patterns,
  and package structures for the Luma AI Skin Scan & Health Recommendation Android App.
---

# Luma Project Brain

## Overview
**LUMA** is an Android-based, AI-powered skin analysis application built using **Jetpack Compose** and **Kotlin**. It scans a user's face in real-time, processes facial features using **MediaPipe Face Landmarker**, executes skin analysis via **TensorFlow Lite (TFLite)**, logs the history in a local **Room database**, and delivers personalized product and routine recommendations using a custom domain recommendation engine.

The codebase strictly adheres to **Clean Architecture** and **MVVM** using **Hilt for Dependency Injection**.

---

## Dependencies
- **Android CLI**: For building, installing, and running emulator diagnostics.
- **Firebase Firestore**: For any future remote configuration or syncing.
- **Modern Web Guidance**: For reference in styling and design elements if adapted.

---

## Codebase Architecture & Directory Structure

```
com.paandaaa.luma/
│
├── LumaApp.kt                 # Application Class (Hilt-annotated @HiltAndroidApp)
│
├── data/                      # Data Layer
│   ├── local/                 # Room Database & Local Caching
│   │   ├── AppDatabase.kt     # Database setup with ScanResultEntity & ProductEntity
│   │   ├── Converters.kt      # TypeConverters (SkinType, PigmentationLevel, String list)
│   │   ├── ProductDao.kt      # Product storage and favorite toggle queries
│   │   ├── ProductEntity.kt   # Room representation of skincare products
│   │   ├── ScanDao.kt         # Database access for scan entries
│   │   ├── ScanResultEntity.kt# Persisted scan scores and metrics
│   │   └── SkinAnalysisDao.kt # Operations on analysis history
│   │
│   ├── mapper/                # Object mapping between Entities, Models, and UI States
│   └── repository/            # Concrete implementations of Domain Repository interfaces
│       ├── FaceRepositoryImpl.kt
│       ├── ProductRepositoryImpl.kt
│       └── SkinRepositoryImpl.kt
│
├── di/                        # Dependency Injection Layer
│   └── AppModule.kt           # Central Hilt Module binding providers
│
├── domain/                    # Domain Layer (Pure Kotlin, Business Logic)
│   ├── RecommendationEngine.kt# Routine/Category/Concern recommendations logic
│   │
│   ├── model/                 # Pure Kotlin Domain Models
│   │   ├── FaceLandmarks.kt
│   │   ├── FaceValidationState.kt
│   │   ├── ProductCategoryItemModel.kt
│   │   ├── ProductModel.kt
│   │   ├── SkinAnalysisResult.kt  # Contains severity scores and fromTFLiteOutputs() mapping
│   │   └── SkinReport.kt
│   │
│   ├── repository/            # Repository Interfaces (Domain Abstraction)
│   │   ├── FaceRepository.kt
│   │   ├── ProductRepository.kt
│   │   └── SkinRepository.kt
│   │
│   └── usecase/               # Use Case / Interactor Layer
│       ├── EvaluateFaceLightingUseCase.kt
│       ├── EvaluateFacePositionUseCase.kt
│       ├── GetFavoriteProductsUseCase.kt
│       ├── GetProductRecommendationsUseCase.kt
│       ├── GetProductsUseCase.kt
│       └── ToggleFavoriteUseCase.kt
│
├── ml/                        # Machine Learning Layer
│   └── SkinAnalyzer.kt        # Preprocesses bitmap and runs TFLite skin_analyzer.tflite model
│
└── ui/                        # UI / Presentation Layer
    ├── MainActivity.kt        # Core Activity with Hilt Entry Point & Navigation Host
    ├── components/            # Reusable Jetpack Compose components
    ├── navigation/            # Compose Navigation Graphs and Routes
    ├── screens/               # Screen composables
    │   ├── CameraScreen.kt              # CameraX preview, scanner line animation
    │   ├── HomeScreen.kt                # Quick summary, history overview, trigger scan
    │   ├── ProcessingScreen.kt          # Analyzing progress indicator
    │   ├── ResultScreen.kt              # Score breakdown & metrics visualizer
    │   ├── SkinAnalysisReportScreen.kt  # Fully-featured detailed skin profile
    │   ├── ProductsScreen.kt            # Categorized list of skincare suggestions
    │   └── ProductDetailsScreen.kt      # Detailed descriptions & favorite triggers
    │
    ├── state/                 # UI View States and Side Effects
    ├── theme/                 # Monochromatic Design tokens (Theme, Color, Type, Shape)
    └── viewmodel/             # Jetpack ViewModels hosting flow states
        ├── CameraScanViewModel.kt
        ├── FaceCaptureViewModel.kt
        ├── ProductViewModel.kt
        ├── ProductDetailsViewModel.kt
        ├── ScanViewModel.kt
        └── SkinAnalysisViewModel.kt
```

---

## Core Component Specifications

### 1. The Machine Learning Pipeline (`SkinAnalyzer.kt`)
The analysis operates on a 4-head Multi-Output TFLite model (`skin_analyzer.tflite`):
- **Input**: `Bitmap` preprocessed into a `224x224` Float32 `TensorImage` (using `ImageProcessor` and `NormalizeOp(0f, 255f)`).
- **Outputs**:
  - Head 0 (Acne): FloatArray(4) class predictions.
  - Head 1 (SkinType): Dry, Oily, Combination, Normal [0-3].
  - Head 2 (Pigmentation): Low, Medium, High [0-2].
  - Head 3 (DarkCircles): Yes, No [0-1].
- **Output Post-processing**:
  - Acne Severity calculated as class score (`maxIndex / 3.0f`).
  - SkinType is selected using the max class index.
  - PigmentationLevel is mapped via ordinal indexing.
  - Dark circles mapped into binary Float score (0.0f or 1.0f).
  - Overall health score starts at 100, subtracting points dynamically based on severity indicators.

### 2. The Recommendation Engine (`RecommendationEngine.kt`)
Combines `SkinAnalysisResult` attributes into personalized care suggestions:
- **Product Categories**: Dry skin triggers Cleanser, Moisturizer, Serum. Oily triggers Cleanser, Gel Moisturizer, Toner (Oil control). High Acne/Pigmentation levels trigger Brightening and Treatment serums.
- **Routines**:
  - *Morning Routine*: Gentle Cleanser, Hydrating/Vitamin C Serum, Lightweight Moisturizer, SPF 50+.
  - *Night Routine*: Double Cleanse, Salicylic Acid/Retinol, Recovery Cream, Eye Cream.

### 3. Local Caching & Persisted History (`data/local`)
Uses Room to persist diagnostic records:
- `ScanResultEntity` caches timestamps, acne, dark circles, wrinkles, hydration levels, skin type, pigmentation, and overall score.
- `ProductEntity` holds names, categories, description, brand, image URL, and a favorite flag.
- Custom `Converters.kt` convert complex Enums (`SkinType`, `PigmentationLevel`) and collections (`List<String>`) into database-compatible strings.

---

## Design System & Minimalism Rules

LUMA implements a **Minimalist Luxury Monochromatic Design System**:
- **Contrast**: High reliance on raw black (`#000000`), absolute white (`#FFFFFF`), and refined greys (`#F5F5F7`, `#E5E5EA`, `#1C1C1E`).
- **Typography**: Clean sans-serif line heights, tracking, and letter spacing. Titles utilize bold, tracking-heavy header text, while content uses low-density, highly readable text blocks.
- **Animations**:
  - *Laser Scan*: Standard camera viewfinder has a linear vertical or horizontal sweep gradient simulating a real-time scanner.
  - *Progress Indicator*: Circular or linear sweeps with soft easing effects to feel organic and fluid.

---

## Developer Command Reference

### Build and Test Commands
Use standard `gradlew` wrapper commands at the project root directory:

```bash
# Sync Gradle and build Debug APK
./gradlew assembleDebug

# Run unit tests across all modules
./gradlew test

# Run Android linting checks
./gradlew lint

# Clean build artifacts
./gradlew clean
```

---

## Common Pitfalls & Mistakes

1. **Type Converter Omissions**: Adding a new Enum or custom collection to `ScanResultEntity` or `ProductEntity` without registering corresponding mapper methods in `Converters.kt` or failing to list it under `@TypeConverters` inside `AppDatabase.kt`.
2. **Missing Dependency Injection Bindings**: When creating a new Repository or UseCase class, remember to provide or bind it inside `AppModule.kt` and annotate constructor references with `@Inject constructor()`. ViewModels must always be annotated with `@HiltViewModel`.
3. **Threading Pitfalls**: Database calls and TFLite model execution must never run on the Main UI thread. Always utilize Kotlin coroutines on `Dispatchers.IO` for these operations (e.g., `withContext(Dispatchers.IO)` inside repository implementation layers).
4. **Lifecycle-Aware Collection**: Inside Compose Screens, always collect Kotlin flows (`StateFlow`, `SharedFlow`) from viewmodels using lifecycle-aware state collectors such as `collectAsStateWithLifecycle()` to prevent memory leaks and unnecessary UI updates.
