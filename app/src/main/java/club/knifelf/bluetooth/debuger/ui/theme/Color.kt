package club.knifelf.bluetooth.debuger.ui.theme

import androidx.compose.ui.graphics.Color

// Design System Colors for BLE Debugger
// Based on dark theme UI specification

object BleColors {
    // Primary Colors
    val Primary = Color(0xFF00D9FF)          // Cyan primary
    val PrimaryDark = Color(0xFF0099FF)      // Dark blue primary
    val Secondary = Color(0xFF00D9FF)        // Cyan for secondary
    val Tertiary = Color(0xFF2ED573)         // Green for tertiary
    
    // Status Colors
    val Success = Color(0xFF2ED573)          // Green for success states
    val Error = Color(0xFFFF4757)            // Red for error states
    val Warning = Color(0xFFFFA502)          // Orange for warnings
    
    // Background Colors
    val BgPrimary = Color(0xFF0A0E27)        // Dark navy background
    val BgSecondary = Color(0xFF141829)      // Secondary dark background
    val BgTertiary = Color(0xFF1A1F3A)       // Tertiary dark background
    
    // Text Colors
    val TextPrimary = Color(0xFFFFFFFF)      // White text
    val TextSecondary = Color(0xFFA0AEC0)    // Light gray text
    val TextTertiary = Color(0xFF718096)     // Medium gray text
    
    // Border Colors
    val Border = Color(0xFF2D3748)           // Dark border color
    
    // Additional utility colors
    val Transparent = Color(0x00000000)
    val Surface = BgSecondary
    val OnPrimary = TextPrimary
    val OnSecondary = TextSecondary
}

// Backward compatibility with existing color definitions
val Purple80 = BleColors.Primary
val PurpleGrey80 = BleColors.Secondary
val Pink80 = BleColors.Tertiary

val Purple40 = BleColors.Primary
val PurpleGrey40 = BleColors.Secondary
val Pink40 = BleColors.Tertiary