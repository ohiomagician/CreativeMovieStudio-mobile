package app.rork.chhozzkwyuoxqsc9mjt5x.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.rork.chhozzkwyuoxqsc9mjt5x.core.Phase
import app.rork.chhozzkwyuoxqsc9mjt5x.core.SessionManager
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.auth.ForgotPasswordScreen
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.auth.RegisterScreen
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.auth.ResetPasswordScreen
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.auth.SignInScreen
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.auth.VerifyEmailScreen
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.profile.ProfileScreen
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.welcome.WelcomeScreen
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.theme.Brand
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

/** Routes. Mirrors AppRoute in ios/CreativeMovieStudio/AppRoute.swift. */
object Routes {
    const val Welcome = "welcome"
    const val SignIn = "signIn"
    const val Register = "register"
    const val Verify = "verify/{email}"
    const val Forgot = "forgot"
    const val Reset = "reset/{email}"
    fun verify(email: String) = "verify/" + Uri.encode(email)
    fun reset(email: String) = "reset/" + Uri.encode(email)
}

@Composable
fun AppNavigation(session: SessionManager) {
    val state = session.state.collectAsStateWithLifecycle().value
    val scope = rememberCoroutineScope()

    when (state.phase) {
        Phase.Restoring -> Box(Modifier.fillMaxSize().background(Brand.Canvas), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Brand.Accent)
        }
        Phase.SignedIn -> ProfileScreen(state, onRefresh = session::reload, onSignOut = { scope.launch { session.signOut() } })
        Phase.SignedOut -> {
            val nav = rememberNavController()
            NavHost(navController = nav, startDestination = Routes.Welcome) {
                composable(Routes.Welcome) {
                    WelcomeScreen(onGetStarted = { nav.navigate(Routes.Register) }, onSignIn = { nav.navigate(Routes.SignIn) })
                }
                composable(Routes.SignIn) {
                    SignInScreen(
                        session, onBack = { nav.popBackStack() },
                        onForgot = { nav.navigate(Routes.Forgot) },
                        onRegister = { nav.navigate(Routes.Register) },
                        onVerify = { nav.navigate(Routes.verify(it)) },
                    )
                }
                composable(Routes.Register) {
                    RegisterScreen(
                        session, onBack = { nav.popBackStack() },
                        onSignInInstead = { nav.navigate(Routes.SignIn) { popUpTo(Routes.Welcome) } },
                        onVerify = { nav.navigate(Routes.verify(it)) },
                    )
                }
                composable(Routes.Verify, arguments = listOf(navArgument("email") { type = NavType.StringType })) { entry ->
                    VerifyEmailScreen(
                        session, entry.arguments?.getString("email").orEmpty(),
                        onBack = { nav.popBackStack() },
                        onGoToSignIn = { nav.navigate(Routes.SignIn) { popUpTo(Routes.Welcome) } },
                    )
                }
                composable(Routes.Forgot) {
                    ForgotPasswordScreen(session, onBack = { nav.popBackStack() }, onSent = { nav.navigate(Routes.reset(it)) })
                }
                composable(Routes.Reset, arguments = listOf(navArgument("email") { type = NavType.StringType })) { entry ->
                    ResetPasswordScreen(session, entry.arguments?.getString("email").orEmpty(), onBack = { nav.popBackStack() })
                }
            }
        }
    }
}
