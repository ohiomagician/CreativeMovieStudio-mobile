package app.rork.chhozzkwyuoxqsc9mjt5x.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.theme.Brand

/** Warm projector beam through dark haze. Mirrors Components/ProjectorBeam.swift. */
@Composable
fun ProjectorBeam(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val beam = Path().apply {
            moveTo(w * 0.12f, 0f)
            lineTo(w * 0.30f, 0f)
            lineTo(w * 1.05f, h)
            lineTo(w * 0.25f, h)
            close()
        }
        drawPath(
            beam,
            Brush.verticalGradient(
                listOf(Brand.Accent.copy(alpha = 0.55f), Brand.Accent.copy(alpha = 0.10f), Color.Transparent)
            ),
        )
        for (i in 0 until 14) {
            val f = i / 14f
            val alpha = 0.10f + 0.25f * ((f * 7f) % 1f)
            drawCircle(
                Brand.TextPrimary.copy(alpha = alpha),
                radius = (1 + i % 3) * density,
                center = Offset(w * (0.3f + 0.55f * ((f * 5.3f) % 1f)), h * (0.12f + 0.75f * f)),
            )
        }
    }
}
