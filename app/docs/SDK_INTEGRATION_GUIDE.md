# 📸 Photo Enhancer SDK Integration Guide

This guide will walk you through how to integrate the **Photo Enhancer SDK** directly into your Android application, initialize the AI models, and customize the User Interface to match your app's branding.

## 1. Add Dependencies

First, ensure your project is configured to fetch packages from JitPack.

### `settings.gradle.kts`
```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") } // Add JitPack
    }
}
```

### `app/build.gradle.kts`
Add the SDK dependency to your app-level build file:
```kotlin
dependencies {
    implementation("com.github.nsenterprise9865-stack:photoenhancer-sdk-distribution:1.0.3")
}
```

---

## 2. Initialize the SDK

The SDK must validate your license and prefetch AI models before the UI is shown. The best place to do this is in your `MainActivity`'s `onCreate()` block, inside a coroutine.

### `MainActivity.kt`
```kotlin
import androidx.lifecycle.lifecycleScope
import com.nsenterprise.photoenhancer.sdk.PhotoEnhancerSDK
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        lifecycleScope.launch {
            // 1. Validate your commercial license key
            val isLicensed = PhotoEnhancerSDK.checkLicenseOnStartup(this@MainActivity)
            if (!isLicensed) {
                PhotoEnhancerSDK.initialize(this@MainActivity, "YOUR_LICENSE_KEY")
            }
            
            // 2. Schedule background prefetching of AI models
            PhotoEnhancerSDK.init(this@MainActivity)
        }

        // Set your UI...
    }
}
```

---

## 3. Implement the UI (Jetpack Compose)

The SDK is built using Jetpack Compose. If your app is already using Compose, you can drop the `PhotoEnhancerScreen` anywhere inside your app's Navigation Graph.

```kotlin
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nsenterprise.photoenhancer.sdk.ui.PhotoEnhancerScreen
import com.nsenterprise.photoenhancer.sdk.ui.EnhanceResultScreen
import java.net.URLEncoder
import java.net.URLDecoder

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "photo_enhancer") {
        composable("photo_enhancer") {
            PhotoEnhancerScreen(
                onBack = { navController.popBackStack() },
                onNavigateToResult = { originalPath, enhancedPath ->
                    // SDK passes back the saved file paths. Pass them to the result screen!
                    val encodedOrig = URLEncoder.encode(originalPath, "UTF-8")
                    val encodedEnh  = URLEncoder.encode(enhancedPath, "UTF-8")
                    navController.navigate("enhance_result/$encodedOrig/$encodedEnh")
                }
            )
        }

        composable("enhance_result/{orig}/{enh}") { backStackEntry ->
            // Decode paths and show the Before/After comparison slider
            val orig = URLDecoder.decode(backStackEntry.arguments?.getString("orig") ?: "", "UTF-8")
            val enh = URLDecoder.decode(backStackEntry.arguments?.getString("enh") ?: "", "UTF-8")
            
            EnhanceResultScreen(
                originalPath = orig,
                enhancedPath = enh,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
```

---

## 4. Implement the UI (Traditional XML)

If your app uses traditional XML layouts and Activities/Fragments, you can easily host the SDK using a `ComposeView`.

### `activity_enhancer.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <androidx.compose.ui.platform.ComposeView
        android:id="@+id/compose_view"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

</FrameLayout>
```

### `EnhancerActivity.kt`
```kotlin
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.graphics.Color
import com.nsenterprise.photoenhancer.sdk.ui.theme.PhotoEnhancerTheme
import com.nsenterprise.photoenhancer.sdk.ui.SDKThemeConfig
import com.nsenterprise.photoenhancer.sdk.ui.SDKStringConfig

class EnhancerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enhancer)

        val composeView = findViewById<ComposeView>(R.id.compose_view)
        composeView.setContent {
            
            // 1. Define your Premium UI / Branding Configuration here
            val premiumSetupStrings = SDKStringConfig(
                setupOverlayTitle = "Unlocking Premium AI",
                setupOverlaySubtitle = "Please wait while we set up your Pro AI Engine...",
                setupOverlayStatusMessages = listOf(
                    "Connecting to secure license server...",
                    "Downloading High-Res Face Models...",
                    "Optimizing neural pathways..."
                )
            )

            val premiumTheme = SDKThemeConfig(
                strings = premiumSetupStrings,
                primaryAccent = Color(0xFFFFD700) // Gold accent
            )

            // 2. Apply SDK theme and insert the Navigation Graph
            PhotoEnhancerTheme(config = premiumTheme) {
                AppNavigation() // The Composable defined in the previous section
            }
        }
    }
}
```

---

## 5. Customize the UI (Branding & Text)

The SDK provides a highly flexible configuration class called `SDKThemeConfig`. You can override colors, typography, strings, and even the text on the loading screens!

To apply your custom theme, wrap your screens in the `PhotoEnhancerTheme` and pass your configuration.

### Example Customization:

```kotlin
import com.nsenterprise.photoenhancer.sdk.ui.PhotoEnhancerTheme
import com.nsenterprise.photoenhancer.sdk.ui.SDKThemeConfig
import com.nsenterprise.photoenhancer.sdk.ui.SDKStringConfig
import com.nsenterprise.photoenhancer.sdk.ui.SDKTypographyConfig
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

// Define your custom strings & tone of voice
val customStrings = SDKStringConfig(
    title = "My App AI Upscaler",
    subtitle = "Make your photos crystal clear",
    buttonEnhance = "Magic Enhance ✨",
    processingOverlayTitle = "AI is thinking...",
    processingOverlaySubtitle = "Applying beauty filters...",
    processingSteps = listOf(
        "1️⃣" to "Analyzing pixels...",
        "2️⃣" to "Running Neural Engine...",
        "3️⃣" to "Finishing up..."
    )
)

// Define your custom colors
val customTheme = SDKThemeConfig(
    background = Color(0xFF121212),
    primaryAccent = Color(0xFFFF4081), // Pink accent
    secondaryAccent = Color(0xFF7C4DFF), // Purple accent
    textPrimary = Color.White,
    strings = customStrings,
    typography = SDKTypographyConfig(
        fontFamily = FontFamily.Monospace // Or your app's custom font
    )
)

// Apply the theme
PhotoEnhancerTheme(config = customTheme) {
    AppNavigation()
}
```

### Customizing the Setup / Premium Wall UI

When the user opens the SDK for the first time, it downloads the necessary AI models and shows a "Setup" overlay. You can fully customize this to look like a premium feature wall for your application:

```kotlin
val premiumSetupStrings = SDKStringConfig(
    setupOverlayTitle = "Unlocking Premium AI",
    setupOverlaySubtitle = "Please wait while we set up your Pro AI Engine...",
    setupOverlayStatusMessages = listOf(
        "Connecting to secure license server...",
        "Downloading High-Res Face Models...",
        "Optimizing neural pathways...",
        "Preparing your premium experience..."
    )
)

val premiumTheme = SDKThemeConfig(
    strings = premiumSetupStrings,
    primaryAccent = Color(0xFFFFD700) // Gold accent for premium feel
)

PhotoEnhancerTheme(config = premiumTheme) {
    AppNavigation()
}
```

### Full List of Customizable Properties:
*   **Colors**: `background`, `cardBackground`, `primaryAccent`, `secondaryAccent`, `successColor`, `warningColor`, `textPrimary`, `textSecondary`.
*   **Typography**: `fontFamily` for all SDK text.
*   **Strings**: Over 15 customizable text strings including titles, buttons, error messages, and loading/setup overlay text arrays.

That's it! You have successfully integrated and branded the Photo Enhancer AI natively into your Android App.
