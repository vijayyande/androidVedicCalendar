package app.vedic.panchang.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object VC {
    val Saffron = Color(0xFFFF9933)
    val Vermilion = Color(0xFFE4572E)
    val Maroon = Color(0xFF7A1F2B)
    val MaroonDeep = Color(0xFF55121D)
    val Gold = Color(0xFFE8B04B)
    val GoldDeep = Color(0xFFC58F00)
    val Cream = Color(0xFFFFF8EC)
    val Parchment = Color(0xFFFFEFD2)
    val Ink = Color(0xFF3B2A20)
    val InkSoft = Color(0xFF7A6A5E)
    val SundayRed = Color(0xFFC62828)
    val Good = Color(0xFF2E7D32)
    val Bad = Color(0xFFC62828)
    val Warn = Color(0xFFEF6C00)
    val Line = Color(0xFFF0E1C8)
}

private val scheme = lightColorScheme(
    primary = VC.Maroon,
    onPrimary = Color.White,
    secondary = VC.Saffron,
    background = VC.Cream,
    surface = Color.White,
    onSurface = VC.Ink,
)

@Composable
fun VedicTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
