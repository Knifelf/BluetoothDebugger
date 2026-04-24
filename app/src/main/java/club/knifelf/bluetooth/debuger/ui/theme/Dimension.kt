package club.knifelf.bluetooth.debuger.ui.theme

import androidx.compose.ui.unit.dp

// Design System Dimensions for BLE Debugger
// Organized by category for consistency and maintainability

object BleDimensions {
    // Spacing Scale
    // Used for padding, margins, and gaps between elements
    object Spacing {
        val XS = 4.dp       // Extra small spacing
        val SM = 8.dp       // Small spacing
        val MD = 12.dp      // Medium spacing (default)
        val LG = 16.dp      // Large spacing
        val XL = 20.dp      // Extra large spacing
        val XXL = 24.dp     // 2X large spacing
        val XXXL = 32.dp    // 3X large spacing
    }
    
    // Corner Radius Scale
    // Used for creating rounded corners on components
    object CornerRadius {
        val Small = 4.dp        // Small corners (buttons, inputs)
        val Medium = 8.dp       // Medium corners (cards, containers)
        val Large = 12.dp       // Large corners (modals, panels)
        val ExtraLarge = 16.dp  // Extra large corners (featured elements)
        val Round = 32.dp       // Fully rounded (circles, pills)
    }
    
    // Component Heights
    // Standard heights for interactive components
    object Height {
        val Button = 44.dp          // Standard button height
        val ButtonSmall = 36.dp      // Compact button height
        val ToolBar = 56.dp          // Toolbar/AppBar height
        val BottomNav = 56.dp        // Bottom navigation height
    }
    
    // Component Widths
    // Standard widths for specific components
    object Width {
        val StandardButton = 44.dp   // Square icon button
        val IconSmall = 24.dp        // Small icons
        val IconMedium = 32.dp       // Medium icons
        val IconLarge = 48.dp        // Large icons
    }
    
    // List Item Heights
    // Heights for different list item types
    object ListItem {
        val DeviceItem = 88.dp          // BLE device list item
        val ServiceCard = 72.dp         // Service card height
        val CharacteristicItem = 56.dp  // Characteristic item
        val PropertyItem = 44.dp        // Property item
    }
    
    // Elevation/Z-depth values
    // Used with Material elevation for depth perception
    object Elevation {
        val Level0 = 0.dp   // No elevation
        val Level1 = 1.dp   // Subtle elevation
        val Level2 = 2.dp   // Small elevation
        val Level3 = 4.dp   // Medium elevation
        val Level4 = 8.dp   // High elevation
    }
    
    // Border Width
    object Border {
        val Thin = 0.5.dp
        val Normal = 1.dp
        val Medium = 2.dp
    }
}

// Convenient top-level access to commonly used dimensions
val spacingXs = BleDimensions.Spacing.XS
val spacingSm = BleDimensions.Spacing.SM
val spacingMd = BleDimensions.Spacing.MD
val spacingLg = BleDimensions.Spacing.LG
val spacingXl = BleDimensions.Spacing.XL
val spacingXxl = BleDimensions.Spacing.XXL
val spacingXxxl = BleDimensions.Spacing.XXXL

val cornerSmall = BleDimensions.CornerRadius.Small
val cornerMedium = BleDimensions.CornerRadius.Medium
val cornerLarge = BleDimensions.CornerRadius.Large
val cornerExtraLarge = BleDimensions.CornerRadius.ExtraLarge

val buttonHeight = BleDimensions.Height.Button
val buttonHeightSmall = BleDimensions.Height.ButtonSmall

val heightDeviceItem = BleDimensions.ListItem.DeviceItem
val heightServiceCard = BleDimensions.ListItem.ServiceCard
val heightCharacteristicItem = BleDimensions.ListItem.CharacteristicItem
val heightPropertyItem = BleDimensions.ListItem.PropertyItem

// Additional convenient aliases for spacing
val DimensionValues = object {
    val spacingXs = BleDimensions.Spacing.XS
    val spacingSm = BleDimensions.Spacing.SM
    val spacingMd = BleDimensions.Spacing.MD
    val spacingLg = BleDimensions.Spacing.LG
    val spacingXl = BleDimensions.Spacing.XL
    val spacingXxl = BleDimensions.Spacing.XXL
    val spacingXxxl = BleDimensions.Spacing.XXXL
    val cornerSmall = BleDimensions.CornerRadius.Small
    val cornerMd = BleDimensions.CornerRadius.Medium
    val cornerLarge = BleDimensions.CornerRadius.Large
    val cornerExtraLarge = BleDimensions.CornerRadius.ExtraLarge
    val heightDeviceItem = BleDimensions.ListItem.DeviceItem
}
