plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.clarify.enhancesdk"
    compileSdk = 36

    ksp {
        arg("room.generateKotlin", "true")
    }

    defaultConfig {
        applicationId = "com.clarify.enhancesdk"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Split APKs by CPU Architecture (ABI) to dramatically reduce installer size
    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = true // Still compiles a fallback "all-in-one" APK, but outputs lightweight target-specific APKs
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
    aaptOptions {
        noCompress += "tflite"
    }
}

// Globally exclude litert-support from ALL configurations.
// It pulls in litert-support-api which shares the same AAR namespace
// (org.tensorflow.lite.support), causing a manifest merger failure.
configurations.all {
    exclude(group = "com.google.ai.edge.litert", module = "litert-support")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.coil.compose)
    implementation(libs.mlkit.face.detection)
    implementation(libs.litert)
    implementation(libs.litert.select.tf.ops)
    implementation(libs.androidx.material.icons.extended)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.analytics)
    implementation("com.google.firebase:firebase-storage:20.3.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    
    // CameraX dependencies
    implementation("androidx.camera:camera-camera2:1.4.0")
    implementation("androidx.camera:camera-lifecycle:1.4.0")
    implementation("androidx.camera:camera-view:1.4.0")
    
    // Permissions handling
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")
    
    // Background execution
    implementation(libs.androidx.work.runtime.ktx)

    // AppCompat â€” required by UCropActivity (uses AppCompat theme)
    implementation("androidx.appcompat:appcompat:1.7.0")

    // ExifInterface â€” reads EXIF rotation from camera photos
    implementation("androidx.exifinterface:exifinterface:1.3.7")

    // ML Kit Face Detection â€” used for AI Baby face-crop blending
    implementation("com.google.mlkit:face-detection:16.1.7")

    // UCrop for interactive image cropping
    implementation("com.github.yalantis:ucrop:2.2.8")

    // Room Database
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    
    // Remote SDK dependency
    implementation("com.github.nsenterprise9865-stack:photoenhancer-sdk-distribution:1.0.7")
    
    // Test local SDK changes directly (Uncomment for future local testing)
    // implementation(project(":photoenhancer"))

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
