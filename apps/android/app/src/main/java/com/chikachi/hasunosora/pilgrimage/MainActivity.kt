package com.chikachi.hasunosora.pilgrimage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.chikachi.hasunosora.pilgrimage.data.PilgrimageRepository
import com.chikachi.hasunosora.pilgrimage.ui.PilgrimageScreen
import org.maplibre.android.MapLibre

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        enableEdgeToEdge()

        val repository = PilgrimageRepository(applicationContext)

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
}
