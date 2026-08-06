package com.clarify.enhancesdk

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.nsenterprise.photoenhancer.sdk.PhotoEnhancerSDK
import com.nsenterprise.photoenhancer.sdk.utils.FaceEnhancementHelper
import com.nsenterprise.photoenhancer.sdk.utils.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class DemoEnhancerActivity : AppCompatActivity() {

    private lateinit var ivSelectedImage: ImageView
    private lateinit var btnEnhance: Button
    private lateinit var loadingLayout: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var rgEnhanceMode: RadioGroup

    private var selectedUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_demo_enhancer)

        ivSelectedImage = findViewById(R.id.iv_selected_image)
        btnEnhance = findViewById(R.id.btn_enhance)
        loadingLayout = findViewById(R.id.loading_layout)
        progressBar = findViewById(R.id.progress_bar)
        tvProgress = findViewById(R.id.tv_progress)
        rgEnhanceMode = findViewById(R.id.rg_enhance_mode)

        // Retrieve the selected URI passed from MainActivity
        val uriString = intent.getStringExtra("IMAGE_URI")
        if (uriString != null) {
            selectedUri = Uri.parse(uriString)
            lifecycleScope.launch {
                val previewBmp = withContext(Dispatchers.IO) {
                    loadScaledPreview(selectedUri!!)
                }
                if (previewBmp != null) {
                    ivSelectedImage.setImageBitmap(previewBmp)
                } else {
                    Toast.makeText(this@DemoEnhancerActivity, "Failed to load preview", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        } else {
            Toast.makeText(this, "No image provided", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        btnEnhance.setOnClickListener {
            enhanceImage()
        }
    }

    private fun enhanceImage() {
        val uri = selectedUri ?: return

        // Show loading state
        btnEnhance.isEnabled = false
        loadingLayout.visibility = View.VISIBLE
        progressBar.progress = 0
        tvProgress.text = "Preparing Headless AI..."

        lifecycleScope.launch {
            // 1. Decode original image
            val originalBitmap = withContext(Dispatchers.IO) {
                ImageUtils.decodeOrientedBitmap(this@DemoEnhancerActivity, uri)
            }
            
            if (originalBitmap == null) {
                showError("Failed to load image")
                return@launch
            }

            val selectedMode = when (rgEnhanceMode.checkedRadioButtonId) {
                R.id.rb_upscale -> FaceEnhancementHelper.EnhanceMode.UPSCALE
                R.id.rb_face -> FaceEnhancementHelper.EnhanceMode.RESTORE_FACE
                else -> FaceEnhancementHelper.EnhanceMode.AUTO_ENHANCE
            }

            // 2. Call the SDK's headless API
            val enhancedBitmap = PhotoEnhancerSDK.processImageHeadless(
                context = this@DemoEnhancerActivity,
                bitmap = originalBitmap,
                mode = selectedMode
            ) { progress ->
                // Update UI with download/processing progress
                val percent = (progress * 100).toInt()
                runOnUiThread {
                    progressBar.progress = percent
                    tvProgress.text = if (percent < 100) "Downloading AI Models: $percent%" else "Enhancing..."
                }
            }

            if (enhancedBitmap == null) {
                showError("Headless enhancement failed")
                return@launch
            }

            // 3. Save bitmaps to cache to pass to result screen
            val (origPath, enhPath) = withContext(Dispatchers.IO) {
                val o = File(cacheDir, "demo_orig_${System.currentTimeMillis()}.jpg")
                FileOutputStream(o).use { originalBitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                val e = File(cacheDir, "demo_enh_${System.currentTimeMillis()}.jpg")
                FileOutputStream(e).use { enhancedBitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
                Pair(o.absolutePath, e.absolutePath)
            }

            // 4. Launch Custom Result Activity
            val intent = Intent(this@DemoEnhancerActivity, DemoResultActivity::class.java).apply {
                putExtra("ORIGINAL_PATH", origPath)
                putExtra("ENHANCED_PATH", enhPath)
            }
            startActivity(intent)
            finish()
        }
    }

    private fun showError(msg: String) {
        runOnUiThread {
            btnEnhance.isEnabled = true
            loadingLayout.visibility = View.GONE
            Toast.makeText(this@DemoEnhancerActivity, msg, Toast.LENGTH_LONG).show()
        }
    }

    private fun loadScaledPreview(uri: Uri, reqMaxDim: Int = 2048): Bitmap? {
        return try {
            contentResolver.openInputStream(uri)?.use { stream ->
                val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                android.graphics.BitmapFactory.decodeStream(stream, null, options)
                var inSampleSize = 1
                val maxDim = maxOf(options.outWidth, options.outHeight)
                while (maxDim / (inSampleSize * 2) >= reqMaxDim) {
                    inSampleSize *= 2
                }
                val decodeOptions = android.graphics.BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
                contentResolver.openInputStream(uri)?.use { stream2 ->
                    android.graphics.BitmapFactory.decodeStream(stream2, null, decodeOptions)
                }
            }
        } catch (e: Exception) { null }
    }
}
