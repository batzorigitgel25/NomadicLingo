package com.example.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(
    val code: String,
    val labelMn: String,
    val labelEn: String
) {
    LIGHT("light", "Цайвар", "Light"),
    DARK("dark", "Харанхуй", "Dark"),
    SYSTEM("device", "Төхөөрөмж", "Device");

    companion object {
        fun fromCode(code: String?): AppThemeMode = when (code) {
            LIGHT.code -> LIGHT
            DARK.code -> DARK
            else -> SYSTEM
        }
    }
}

object AppThemePrefs {
    private const val PREFS_NAME = "nomadic_lingo_prefs"
    private const val KEY_THEME_MODE = "app_theme_mode"

    private val _current = MutableStateFlow(AppThemeMode.SYSTEM)
    val current: StateFlow<AppThemeMode> = _current.asStateFlow()

    fun init(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _current.value = AppThemeMode.fromCode(prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.code))
    }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        _current.value = mode
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit {
                putString(KEY_THEME_MODE, mode.code)
            }
    }
}

private val LightColorScheme = lightColorScheme(
    primary = TerracottaRed,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = TerracottaOnContainer,
    secondary = AmberGold,
    onSecondary = Color(0xFF2A1800),
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberOnContainer,
    tertiary = JadeGreen,
    onTertiary = Color.White,
    tertiaryContainer = JadeContainer,
    onTertiaryContainer = JadeOnContainer,
    background = WarmParchment,
    onBackground = SteppeInk,
    surface = WarmParchment,
    onSurface = SteppeInk,
    surfaceVariant = WarmSandstone,
    onSurfaceVariant = UmberInk,
    surfaceContainerLow = WarmSandstoneLow,
    surfaceContainer = WarmSandstone,
    surfaceContainerHigh = WarmSandstoneHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = CinnabarError
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTerracotta,
    onPrimary = DarkTerracottaOn,
    primaryContainer = DarkTerracottaContainer,
    onPrimaryContainer = TerracottaContainer,
    secondary = DarkAmber,
    onSecondary = DarkAmberOn,
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = AmberContainer,
    tertiary = DarkJade,
    onTertiary = DarkJadeOn,
    tertiaryContainer = DarkJadeContainer,
    onTertiaryContainer = JadeContainer,
    background = DarkTimber,
    onBackground = DarkParchmentText,
    surface = DarkTimber,
    onSurface = DarkParchmentText,
    surfaceVariant = DarkTimberSurface,
    onSurfaceVariant = DarkUmberText,
    surfaceContainerLow = DarkTimberLow,
    surfaceContainer = DarkTimberSurface,
    surfaceContainerHigh = DarkTimberHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFFFB4AB)
)

val NomadicShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NomadicLingoTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    darkTheme: Boolean = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    },
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = NomadicShapes,
        content = content
    )
}
