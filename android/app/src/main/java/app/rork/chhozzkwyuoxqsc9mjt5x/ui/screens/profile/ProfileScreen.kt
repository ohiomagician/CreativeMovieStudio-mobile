package app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rork.chhozzkwyuoxqsc9mjt5x.core.SessionState
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.MessageBanner
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.SecondaryButton
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.theme.Brand
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(state: SessionState, onRefresh: () -> Unit, onSignOut: () -> Unit) {
    var signingOut by remember { mutableStateOf(false) }
    val email = state.session?.email.orEmpty()
    val displayName = state.profile?.displayName?.takeIf { it.isNotEmpty() } ?: email.substringBefore('@').ifEmpty { "Creator" }

    PullToRefreshBox(isRefreshing = state.isLoadingProfile && state.profile != null, onRefresh = onRefresh, modifier = Modifier.fillMaxSize().background(Brand.Canvas)) {
        Column(
            Modifier.fillMaxWidth().widthIn(max = 560.dp).fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(Brand.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(84.dp).background(Brand.Accent, CircleShape), contentAlignment = Alignment.Center) {
                    Text(displayName.take(1).uppercase(), color = Brand.Canvas, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }
                Text(displayName, color = Brand.TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Creative Movie Studio", color = Brand.TextSecondary, fontSize = 15.sp)
            }
            state.profileError?.let {
                MessageBanner(it)
                SecondaryButton("Try again", onRefresh)
            }
            Card("Account") {
                Row2("Email", email.ifEmpty { "—" })
                Row2("Email status", "Verified")
                Row2("Member since", memberSince(state.profile?.createdAt))
            }
            Card("Credits") {
                Row2("Available", state.wallet?.availableCredits?.toString() ?: "—")
                Row2("Reserved", state.wallet?.reservedCredits?.toString() ?: "—")
            }
            SecondaryButton("Sign Out", { signingOut = true; onSignOut() }, enabled = !signingOut)
        }
        if (state.isLoadingProfile && state.profile == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Brand.Accent) }
        }
    }
}

@Composable
private fun Card(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(title.uppercase(), color = Brand.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, modifier = Modifier.padding(bottom = 8.dp))
        Column(Modifier.fillMaxWidth().background(Brand.Surface, RoundedCornerShape(Brand.CornerRadius))) { content() }
    }
}

@Composable
private fun Row2(label: String, value: String) {
    if (value.length > 22) {
        // Long values (e.g. email addresses): label above, the full value below, wrapping as needed.
        Column(Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = Brand.TextSecondary, fontSize = 13.sp)
            Text(value, color = Brand.TextPrimary, fontSize = 17.sp)
        }
    } else {
        Row(Modifier.fillMaxWidth().heightIn(min = 50.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Brand.TextSecondary, fontSize = 17.sp)
            Text(value, color = Brand.TextPrimary, fontSize = 17.sp, textAlign = TextAlign.End, modifier = Modifier.padding(start = 16.dp))
        }
    }
}

private fun memberSince(raw: String?): String {
    if (raw == null || raw.length < 10) return "—"
    return try {
        val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(raw.substring(0, 10)) ?: return "—"
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(d)
    } catch (_: Exception) {
        "—"
    }
}
