package com.neverlose.android.components.splash.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.neverlose.android.BuildConfig
import com.neverlose.android.R
import com.neverlose.android.database.DataStore
import com.neverlose.android.ui.MainActivity
import com.neverlose.android.ui.ThemedActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Never Lose launch screen: the Never Lose mark on white, app name, and version.
 * Always light regardless of the in-app theme, matching the icon artwork.
 */
class SplashActivity : ThemedActivity() {

    private lateinit var versionText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!DataStore.showSplashScreen) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.WHITE
        @Suppress("DEPRECATION")
        window.navigationBarColor = Color.WHITE

        setContentView(R.layout.qx_activity_splash)

        versionText = findViewById(R.id.splash_version)
        versionText.text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

        startSplash()
    }

    private fun startSplash() {
        lifecycleScope.launch {
            delay(550)
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
        }
    }

    override fun onBackPressed() {
    }
}
