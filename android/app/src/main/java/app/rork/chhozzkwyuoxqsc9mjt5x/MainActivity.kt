package app.rork.chhozzkwyuoxqsc9mjt5x

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import app.rork.chhozzkwyuoxqsc9mjt5x.core.SessionManager
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.navigation.AppNavigation
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    private val session: SessionManager by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                AppNavigation(session)
            }
        }
    }
}
