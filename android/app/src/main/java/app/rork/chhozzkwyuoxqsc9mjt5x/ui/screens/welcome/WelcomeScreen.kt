package app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.chhozzkwyuoxqsc9mjt5x.data.BackendStatus
import app.rork.chhozzkwyuoxqsc9mjt5x.data.SupabaseService
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.BrandMark
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.PrimaryButton
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.ProjectorBeam
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.theme.Brand

@Composable
fun WelcomeScreen(onGetStarted: () -> Unit, onSignIn: () -> Unit) {
    var status by remember { mutableStateOf(BackendStatus.Checking) }
    LaunchedEffect(Unit) { status = SupabaseService.checkConnection() }

    Column(Modifier.fillMaxSize().background(Brand.Canvas).navigationBarsPadding()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            ProjectorBeam()
            BrandMark(Modifier.align(Alignment.BottomStart).padding(horizontal = Brand.ScreenPadding, vertical = 8.dp))
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = Brand.ScreenPadding).padding(bottom = 12.dp)) {
            Text("Creative Movie Studio", color = Brand.TextPrimary, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
            Spacer(Modifier.height(10.dp))
            Text("Your films, from idea to screen.", color = Brand.TextSecondary, fontSize = 17.sp)
            Spacer(Modifier.height(20.dp))
            PrimaryButton("Get Started", onGetStarted)
            TextButton(onClick = onSignIn, modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                Text("I already have an account", color = Brand.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Medium)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(if (status == BackendStatus.Connected) Brand.Accent else Brand.TextSecondary))
                Text("  " + statusText(status), color = Brand.TextSecondary, fontSize = 13.sp)
            }
        }
        }
    }
}

private fun statusText(s: BackendStatus) = when (s) {
    BackendStatus.NotConfigured -> "Backend not connected"
    BackendStatus.Checking -> "Checking backend…"
    BackendStatus.Connected -> "Backend connected"
    BackendStatus.Unreachable -> "Backend unreachable"
}
