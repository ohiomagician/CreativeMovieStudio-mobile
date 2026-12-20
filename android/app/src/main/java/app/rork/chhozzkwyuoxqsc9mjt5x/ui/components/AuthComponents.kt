package app.rork.chhozzkwyuoxqsc9mjt5x.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.theme.Brand

@Composable
fun AuthScaffold(title: String, subtitle: String, onBack: (() -> Unit)?, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Brand.Canvas).statusBarsPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
    Column(Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
        if (onBack != null) {
            IconButton(onClick = onBack, Modifier.padding(start = 8.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Brand.Accent)
            }
        }
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(Brand.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(title, color = Brand.TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp)
            Text(subtitle, color = Brand.TextSecondary, fontSize = 17.sp)
            content()
        }
    }
    }
}

@Composable
fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isSecure: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalize: Boolean = false,
) {
    var reveal by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(Brand.CornerRadius),
        visualTransformation = if (isSecure && !reveal) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isSecure) KeyboardType.Password else keyboardType,
            capitalization = if (capitalize) KeyboardCapitalization.Words else KeyboardCapitalization.None,
            autoCorrectEnabled = false,
        ),
        trailingIcon = if (isSecure) {
            {
                IconButton(onClick = { reveal = !reveal }) {
                    Icon(
                        if (reveal) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (reveal) "Hide password" else "Show password",
                        tint = Brand.TextSecondary,
                    )
                }
            }
        } else null,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Brand.TextPrimary,
            unfocusedTextColor = Brand.TextPrimary,
            focusedContainerColor = Brand.Surface,
            unfocusedContainerColor = Brand.Surface,
            focusedBorderColor = Brand.Accent,
            unfocusedBorderColor = Brand.TextSecondary.copy(alpha = 0.25f),
            focusedLabelColor = Brand.Accent,
            unfocusedLabelColor = Brand.TextSecondary,
            cursorColor = Brand.Accent,
        ),
    )
}

@Composable
fun MessageBanner(text: String, isError: Boolean = true) {
    val tint = if (isError) Color(0xFFFF8C80) else Brand.Accent
    Row(
        Modifier.fillMaxWidth().background(Brand.Surface, RoundedCornerShape(Brand.CornerRadius)).padding(12.dp)
            .semantics { contentDescription = text },
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(if (isError) Icons.Filled.Error else Icons.Filled.CheckCircle, contentDescription = null, tint = tint)
        Text(text, color = tint, fontSize = 15.sp)
    }
}
