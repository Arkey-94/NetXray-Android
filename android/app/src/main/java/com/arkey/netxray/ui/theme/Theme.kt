package com.arkey.netxray.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.arkey.netxray.model.AccentMode
import com.arkey.netxray.model.ThemeMode

@Composable
fun NetXrayTheme(
    themeMode: ThemeMode,
    accentMode: AccentMode,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val context = LocalContext.current
    val baseScheme: ColorScheme = if (accentMode == AccentMode.SYSTEM_DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        val seed = when (accentMode) {
            AccentMode.EMERALD -> Color(0xFF10B981)
            AccentMode.PURPLE -> Color(0xFF8B5CF6)
            AccentMode.AMBER -> Color(0xFFF59E0B)
            else -> Color(0xFF3B82F6)
        }
        if (darkTheme) {
            darkColorScheme(primary = seed, secondary = seed.copy(alpha = 0.8f))
        } else {
            lightColorScheme(primary = seed, secondary = seed.copy(alpha = 0.8f))
        }
    }

    MaterialTheme(
        colorScheme = baseScheme,
        content = content
    )
}
