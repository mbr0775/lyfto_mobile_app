// File: app/src/main/java/com/example/lyfto/MainActivity.kt

package com.example.lyfto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.lyfto.navigation.LyftoNavGraph
import com.example.lyfto.ui.theme.LyftoTheme
import com.example.lyfto.ui.theme.ThemeManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LyftoTheme(darkTheme = ThemeManager.isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LyftoNavGraph()
                }
            }
        }
    }
}