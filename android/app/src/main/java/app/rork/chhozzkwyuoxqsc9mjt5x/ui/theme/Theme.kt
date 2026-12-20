package app.rork.chhozzkwyuoxqsc9mjt5x.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Brand tokens. Mirrors ios/CreativeMovieStudio/Core/Theme.swift (same hex values). */
object Brand {
    val Canvas = Color(0xFF0E0D0C)
    val Surface = Color(0xFF1A1816)
    val TextPrimary = Color(0xFFF3EEE6)
    val TextSecondary = Color(0xFF9A9187)
    val Accent = Color(0xFFE8A33D)
    val CornerRadius = 14.dp
    val ScreenPadding = 24.dp
}

private val BrandColorScheme = darkColorScheme(
    primary = Brand.Accent,
    onPrimary = Brand.Canvas,
    background = Brand.Canvas,
    onBackground = Brand.TextPrimary,
    surface = Brand.Surface,
    onSurface = Brand.TextPrimary,
    onSurfaceVariant = Brand.TextSecondary,
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BrandColorScheme, content = content)
}
