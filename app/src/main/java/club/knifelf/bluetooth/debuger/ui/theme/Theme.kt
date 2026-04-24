package club.knifelf.bluetooth.debuger.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Material 3 Color Schemes using BLE design system colors
private val DarkColorScheme = darkColorScheme(
    primary = BleColors.Primary,
    onPrimary = BleColors.TextPrimary,
    primaryContainer = BleColors.PrimaryDark,
    onPrimaryContainer = BleColors.TextPrimary,
    
    secondary = BleColors.Secondary,
    onSecondary = BleColors.TextPrimary,
    secondaryContainer = BleColors.PrimaryDark,
    onSecondaryContainer = BleColors.TextPrimary,
    
    tertiary = BleColors.Tertiary,
    onTertiary = BleColors.TextPrimary,
    tertiaryContainer = BleColors.Tertiary,
    onTertiaryContainer = BleColors.TextPrimary,
    
    error = BleColors.Error,
    onError = BleColors.TextPrimary,
    errorContainer = BleColors.Error,
    onErrorContainer = BleColors.TextPrimary,
    
    background = BleColors.BgPrimary,
    onBackground = BleColors.TextPrimary,
    
    surface = BleColors.BgSecondary,
    onSurface = BleColors.TextPrimary,
    surfaceVariant = BleColors.BgTertiary,
    onSurfaceVariant = BleColors.TextSecondary,
    
    outline = BleColors.Border
)

private val LightColorScheme = lightColorScheme(
    primary = BleColors.Primary,
    onPrimary = BleColors.TextPrimary,
    primaryContainer = BleColors.Primary,
    onPrimaryContainer = BleColors.TextPrimary,
    
    secondary = BleColors.Secondary,
    onSecondary = BleColors.TextPrimary,
    secondaryContainer = BleColors.Secondary,
    onSecondaryContainer = BleColors.TextPrimary,
    
    tertiary = BleColors.Tertiary,
    onTertiary = BleColors.TextPrimary,
    tertiaryContainer = BleColors.Tertiary,
    onTertiaryContainer = BleColors.TextPrimary,
    
    error = BleColors.Error,
    onError = BleColors.TextPrimary,
    errorContainer = BleColors.Error,
    onErrorContainer = BleColors.TextPrimary,
    
    background = BleColors.BgPrimary,
    onBackground = BleColors.TextPrimary,
    
    surface = BleColors.BgSecondary,
    onSurface = BleColors.TextPrimary,
    surfaceVariant = BleColors.BgTertiary,
    onSurfaceVariant = BleColors.TextSecondary,
    
    outline = BleColors.Border
)

// Material 3 Shapes with rounded corners - now using BleAppShapes from Shape.kt

@Composable
fun BluetoothDebugerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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
        shapes = BleAppShapes,
        content = content
    )
}