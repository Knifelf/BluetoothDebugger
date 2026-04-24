package club.knifelf.bluetooth.debuger.ui.util

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import club.knifelf.bluetooth.debuger.ui.theme.BluetoothDebugerTheme

// Multi-device preview annotation for different screen sizes
@Preview(
    name = "Phone - Light",
    device = "spec:shape=Normal,width=360,height=800,unit=dp,dpi=420",
    showBackground = true
)
@Preview(
    name = "Phone - Dark",
    device = "spec:shape=Normal,width=360,height=800,unit=dp,dpi=420",
    showBackground = true,
    uiMode = 0x20
)
@Preview(
    name = "Tablet - Light",
    device = "spec:shape=Normal,width=600,height=800,unit=dp,dpi=420",
    showBackground = true
)
@Preview(
    name = "Tablet - Dark",
    device = "spec:shape=Normal,width=600,height=800,unit=dp,dpi=420",
    showBackground = true,
    uiMode = 0x20
)
@Preview(
    name = "Landscape",
    device = "spec:shape=Normal,width=800,height=480,unit=dp,dpi=420",
    showBackground = true,
    uiMode = 0x20
)
annotation class MultiDevicePreview

// Preview wrapper for composables that should be displayed with theme
@Composable
fun PreviewContainer(
    darkTheme: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    BluetoothDebugerTheme(darkTheme = darkTheme) {
        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            content()
        }
    }
}

// Preview for theme colors and typography
@Composable
fun ColorPalettePreview() {
    BluetoothDebugerTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Text(
                text = "Color Palette - Dark Theme",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            ColorSwatch(
                label = "Primary",
                color = MaterialTheme.colorScheme.primary
            )
            ColorSwatch(
                label = "Secondary",
                color = MaterialTheme.colorScheme.secondary
            )
            ColorSwatch(
                label = "Tertiary",
                color = MaterialTheme.colorScheme.tertiary
            )
            ColorSwatch(
                label = "Error",
                color = MaterialTheme.colorScheme.error
            )
            ColorSwatch(
                label = "Surface",
                color = MaterialTheme.colorScheme.surface
            )
        }
    }
}

@Composable
private fun ColorSwatch(label: String, color: Color) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .background(color, RoundedCornerShape(4.dp))
                .padding(16.dp)
        )
    }
}

// Preview for typography
@Composable
fun TypographyPreview() {
    BluetoothDebugerTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Text(
                text = "Display Large",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Title Large",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "Body Large",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "Body Medium",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "Body Small",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

// Fake data generators for previews
object FakeData {
    fun sampleDeviceInfo() = "Device: BLE Debugger v1.0\nAPI Level: 34\nManufacturer: Google"
    fun sampleDeviceList() = listOf(
        "Pixel 8",
        "Samsung Galaxy S24",
        "OnePlus 12",
        "Motorola Edge 50"
    )
    fun sampleCharacteristicData() = """
        00: 48 65 6C 6C 6F 20 42 4C 45
        09: 20 44 65 62 75 67 67 65 72
    """.trimIndent()
}

// Parameter providers for preview variations
class ThemeParameterProvider : PreviewParameterProvider<Boolean> {
    override val values: Sequence<Boolean> = sequenceOf(true, false)
}

// Provides sample string data for text previews
class SampleTextProvider : PreviewParameterProvider<String> {
    override val values: Sequence<String> = sequenceOf(
        "Short text",
        "This is a longer text that demonstrates how typography works in different scenarios",
        "Multi-line\ntext\nhere"
    )
}
