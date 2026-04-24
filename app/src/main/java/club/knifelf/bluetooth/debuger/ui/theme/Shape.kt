package club.knifelf.bluetooth.debuger.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

// Design System Shapes for BLE Debugger
// Reusable shape definitions for consistent component styling

object BleShapes {
    // Button shapes
    object Button {
        val Default = RoundedCornerShape(BleDimensions.CornerRadius.Small)
        val Small = RoundedCornerShape(BleDimensions.CornerRadius.Small)
        val Large = RoundedCornerShape(BleDimensions.CornerRadius.Medium)
        val Pill = RoundedCornerShape(BleDimensions.CornerRadius.Round)
    }
    
    // Card and container shapes
    object Card {
        val Default = RoundedCornerShape(BleDimensions.CornerRadius.Medium)
        val Compact = RoundedCornerShape(BleDimensions.CornerRadius.Small)
        val Elevated = RoundedCornerShape(BleDimensions.CornerRadius.Large)
    }
    
    // Input field shapes
    object Input {
        val Default = RoundedCornerShape(BleDimensions.CornerRadius.Small)
        val Rounded = RoundedCornerShape(BleDimensions.CornerRadius.Medium)
    }
    
    // Dialog and modal shapes
    object Dialog {
        val Default = RoundedCornerShape(BleDimensions.CornerRadius.Large)
        val Small = RoundedCornerShape(BleDimensions.CornerRadius.Medium)
    }
    
    // List item shapes
    object ListItem {
        val Default = RoundedCornerShape(BleDimensions.CornerRadius.Medium)
        val Compact = RoundedCornerShape(BleDimensions.CornerRadius.Small)
    }
    
    // Convenience accessors for card shapes
    val CardDefault = Card.Default
}

// Material3 Shapes configuration for theme integration
val BleAppShapes = Shapes(
    extraSmall = RoundedCornerShape(BleDimensions.CornerRadius.Small),
    small = RoundedCornerShape(BleDimensions.CornerRadius.Medium),
    medium = RoundedCornerShape(BleDimensions.CornerRadius.Large),
    large = RoundedCornerShape(BleDimensions.CornerRadius.ExtraLarge),
    extraLarge = RoundedCornerShape(BleDimensions.CornerRadius.ExtraLarge)
)
