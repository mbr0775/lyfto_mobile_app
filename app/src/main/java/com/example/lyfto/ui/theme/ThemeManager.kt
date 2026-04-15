// File: app/src/main/java/com/example/lyfto/ui/theme/ThemeManager.kt

package com.example.lyfto.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ThemeManager {
    // ← Default is now LIGHT MODE (false)
    var isDarkMode by mutableStateOf(false)
}