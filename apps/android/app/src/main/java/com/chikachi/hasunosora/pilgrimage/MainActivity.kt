package com.chikachi.hasunosora.pilgrimage

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import com.chikachi.hasunosora.pilgrimage.data.PilgrimageRepository
import com.chikachi.hasunosora.pilgrimage.ui.PilgrimageScreen
import kotlinx.coroutines.launch
import org.maplibre.android.MapLibre

class MainActivity : ComponentActivity() {
    private lateinit var repository: PilgrimageRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        repository = PilgrimageRepository(applicationContext)
        handleDeepLink(intent)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFFE11D48),
                    secondary = Color(0xFF0284C7),
                    surface = Color(0xFFFFFFFF),
                    background = Color(0xFFF7F5F0)
                )
            ) {
                PilgrimageScreen(repository = repository)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme == "hasunosora" && uri.host == "auth-callback") {
            lifecycleScope.launch {
                val res = repository.handleAuthCallback(uri)
                if (res.isSuccess) {
                    Toast.makeText(this@MainActivity, "登录成功，已与云端同步！", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "登录失败：${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
