package com.clarify.enhancesdk

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nsenterprise.photoenhancer.sdk.PhotoEnhancerSDK
import com.nsenterprise.photoenhancer.sdk.ui.EnhanceResultScreen
import com.nsenterprise.photoenhancer.sdk.ui.PhotoEnhancerScreen
import com.nsenterprise.photoenhancer.sdk.ui.theme.PhotoEnhancerTheme
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var composeView: ComposeView
    private lateinit var menuLayout: View

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val intent = android.content.Intent(this, DemoEnhancerActivity::class.java)
            intent.putExtra("IMAGE_URI", uri.toString())
            startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        
        lifecycleScope.launch {
            val isLicensed = PhotoEnhancerSDK.checkLicenseOnStartup(this@MainActivity)
            if (!isLicensed) {
                PhotoEnhancerSDK.initialize(this@MainActivity, "clarify_live_ABCD1234")
            }
            PhotoEnhancerSDK.init(this@MainActivity)
        }

        setContentView(R.layout.activity_main)

        menuLayout = findViewById(R.id.menu_layout)
        composeView = findViewById(R.id.compose_view)

        findViewById<Button>(R.id.btn_standard_ui).setOnClickListener {
            launchSdkFlow()
        }

        findViewById<Button>(R.id.btn_custom_ui).setOnClickListener {
            pickMedia.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    private fun launchSdkFlow() {
        menuLayout.visibility = View.GONE
        composeView.visibility = View.VISIBLE

        composeView.setContent {
            PhotoEnhancerTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "photo_enhancer",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("photo_enhancer") {
                        PhotoEnhancerScreen(
                            onBack = {
                                composeView.visibility = View.GONE
                                menuLayout.visibility = View.VISIBLE
                            },
                            onNavigateToResult = { origPath, enhPath ->
                                val encodedOrig = URLEncoder.encode(origPath, "UTF-8")
                                val encodedEnh  = URLEncoder.encode(enhPath,  "UTF-8")
                                navController.navigate("enhance_result/$encodedOrig/$encodedEnh")
                            }
                        )
                    }

                    composable(
                        route = "enhance_result/{originalPath}/{enhancedPath}",
                        arguments = listOf(
                            androidx.navigation.navArgument("originalPath") { type = androidx.navigation.NavType.StringType },
                            androidx.navigation.navArgument("enhancedPath") { type = androidx.navigation.NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val originalPath = URLDecoder.decode(
                            backStackEntry.arguments?.getString("originalPath") ?: "", "UTF-8"
                        )
                        val enhancedPath = URLDecoder.decode(
                            backStackEntry.arguments?.getString("enhancedPath") ?: "", "UTF-8"
                        )
                        EnhanceResultScreen(
                            originalPath = originalPath,
                            enhancedPath = enhancedPath,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}