package com.clarify.enhancesdk

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.nsenterprise.photoenhancer.sdk.utils.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DemoResultActivity : AppCompatActivity() {

    private lateinit var ivOriginal: ImageView
    private lateinit var ivEnhanced: ImageView
    private lateinit var btnBack: Button
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_demo_result)

        ivOriginal = findViewById(R.id.iv_original)
        ivEnhanced = findViewById(R.id.iv_enhanced)
        btnBack = findViewById(R.id.btn_back)
        btnSave = findViewById(R.id.btn_save)

        val origPath = intent.getStringExtra("ORIGINAL_PATH")
        val enhPath = intent.getStringExtra("ENHANCED_PATH")

        if (origPath != null) {
            lifecycleScope.launch {
                val origBmp = withContext(Dispatchers.IO) { loadScaledBitmap(origPath) }
                ivOriginal.setImageBitmap(origBmp)
            }
        }

        if (enhPath != null) {
            lifecycleScope.launch {
                val enhBmp = withContext(Dispatchers.IO) { loadScaledBitmap(enhPath) }
                ivEnhanced.setImageBitmap(enhBmp)
            }
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnSave.setOnClickListener {
            if (enhPath != null) {
                btnSave.isEnabled = false
                lifecycleScope.launch {
                    val saved = withContext(Dispatchers.IO) {
                        val fullResBmp = BitmapFactory.decodeFile(enhPath)
                        if (fullResBmp != null) {
                            ImageUtils.saveBitmapToGallery(
                                context = this@DemoResultActivity,
                                bitmap = fullResBmp,
                                usePng = false
                            )
                        } else false
                    }
                    btnSave.isEnabled = true
                    val msg = if (saved) "Saved to 'Moodify' album ✓" else "Failed to save"
                    Toast.makeText(this@DemoResultActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadScaledBitmap(path: String, reqMaxDim: Int = 2048): android.graphics.Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, options)

        var inSampleSize = 1
        val maxDim = maxOf(options.outWidth, options.outHeight)
        
        while (maxDim / (inSampleSize * 2) >= reqMaxDim) {
            inSampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        return BitmapFactory.decodeFile(path, decodeOptions)
    }
}
