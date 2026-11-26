package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldPrimary,
    onSecondary = InkPrimary,
    secondaryContainer = GoldLight,
    onSecondaryContainer = GoldDark,
    tertiary = EmeraldMedium,
    onTertiary = Color.White,
    background = ParchmentBg,
    onBackground = InkPrimary,
    surface = ParchmentSurface,
    onSurface = InkPrimary,
    surfaceVariant = ParchmentVariant,
    onSurfaceVariant = InkSecondary,
    outline = ParchmentOutline,
    error = TerracottaError,
    onError = Color.White,
    errorContainer = TerracottaLight,
    onErrorContainer = TerracottaError
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkEmeraldBg,
    primaryContainer = DarkEmeraldVariant,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkGoldAccent,
    onSecondary = DarkEmeraldBg,
    secondaryContainer = Color(0xFF3E3012),
    onSecondaryContainer = GoldLight,
    tertiary = EmeraldMedium,
    onTertiary = Color.White,
    background = DarkEmeraldBg,
    onBackground = DarkTextPrimary,
    surface = DarkEmeraldSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkEmeraldVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF2D473E),
    error = Color(0xFFFF8A75),
    onError = Color(0xFF4A0D03),
    errorContainer = Color(0xFF5D1D11),
    onErrorContainer = Color(0xFFFFDAD2)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MurajaahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
