package io.github.landrindkjuice.lazy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import io.github.landrindkjuice.lazy.feature.home.SessionHomeScreen
import io.github.landrindkjuice.lazy.ui.design.LazyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window?.let { w ->
            val controller = WindowCompat.getInsetsController(w, w.decorView)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
        setContent {
            LazyTheme {
                SessionHomeScreen()
            }
        }
    }
}
