package app.rork.chhozzkwyuoxqsc9mjt5x.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.theme.Brand

@Composable
fun PrimaryButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = RoundedCornerShape(Brand.CornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = Brand.Accent,
            contentColor = Brand.Canvas,
            disabledContainerColor = Brand.Accent.copy(alpha = 0.4f),
            disabledContentColor = Brand.Canvas,
        ),
    ) {
        if (isLoading) CircularProgressIndicator(Modifier.size(22.dp), color = Brand.Canvas, strokeWidth = 2.5.dp)
        else Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SecondaryButton(title: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp),
        shape = RoundedCornerShape(Brand.CornerRadius),
        border = BorderStroke(1.dp, Brand.TextSecondary.copy(alpha = 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand.TextPrimary, disabledContentColor = Brand.TextSecondary),
    ) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Medium)
    }
}
