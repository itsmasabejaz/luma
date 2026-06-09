import com.google.firebase.appdistribution.gradle.firebaseAppDistribution
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    // ADDED: Missing Firebase App Distribution plugin
    alias(libs.plugins.firebase.appdistribution)
}

val versionPropsFile = file("version.properties")
val versionProps = Properties()

if (versionPropsFile.exists()) {
    versionProps.load(versionPropsFile.inputStream())
} else {
    versionProps["VERSION_CODE"] = "1"
    versionProps["VERSION_NAME"] = "1.0.0"
}

val currentVersionCode = versionProps["VERSION_CODE"].toString().toInt()
val currentVersionName = versionProps["VERSION_NAME"].toString()

android {
    namespace = "com.paandaaa.luma"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.paandaaa.luma"
        minSdk = 29
        targetSdk = 36
        versionCode = currentVersionCode
        versionName = currentVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        getByName("release") {
            // SIGNING: Use the debug key for release builds so they can be installed during testing.
            // For production, you should create a proper release key.
            signingConfig = signingConfigs.getByName("debug")

            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // FIXED: Moved App Distribution config into the correct block inside the release build type
            firebaseAppDistribution {
                artifactType = "APK"
                releaseNotes = "Auto-build version $currentVersionName"
                groups = "Testers"
                
                // Set the path to your service account key JSON file here or in local.properties
                // Example: serviceCredentialsFile = "service-account.json"
                val serviceAccount = project.findProperty("firebaseServiceAccount")?.toString()
                if (serviceAccount != null && file(serviceAccount).exists()) {
                    serviceCredentialsFile = serviceAccount
                }
            }
        }
    }

    // FIXED: Removed the malformed extra compileOptions and bracket mess
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // FIXED: Migrated to compilerOptions DSL to avoid deprecation errors and unresolved references
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }

    buildFeatures {
        compose = true
        mlModelBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.tools.core)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.tensorflow.lite.metadata)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.mlkit.translate)
    implementation(libs.mlkit.language.id)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(libs.androidx.compose.material.icons.extended)

    // CameraX
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // MediaPipe
    implementation(libs.mediapipe.tasks.vision)

    // TFLite
    implementation(libs.tensorflow.lite)
    implementation(libs.tensorflow.lite.support)
    implementation(libs.tensorflow.lite.gpu)
    implementation(libs.tensorflow.lite.gpu.api)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Google fonts
    implementation(libs.compose.ui.text.google.fonts)

    // Coil
    implementation(libs.coil.compose)
}