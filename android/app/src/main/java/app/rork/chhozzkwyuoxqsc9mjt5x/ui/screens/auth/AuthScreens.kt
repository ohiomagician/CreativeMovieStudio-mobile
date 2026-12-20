package app.rork.chhozzkwyuoxqsc9mjt5x.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import app.rork.chhozzkwyuoxqsc9mjt5x.core.SessionManager
import app.rork.chhozzkwyuoxqsc9mjt5x.data.AuthFailure
import app.rork.chhozzkwyuoxqsc9mjt5x.data.AuthRules
import app.rork.chhozzkwyuoxqsc9mjt5x.data.SignUpResult
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.AuthField
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.AuthScaffold
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.MessageBanner
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.PrimaryButton
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.components.SecondaryButton
import app.rork.chhozzkwyuoxqsc9mjt5x.ui.theme.Brand
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun Throwable.message(): String = (this as? AuthFailure)?.userMessage ?: AuthFailure.Network.userMessage

@Composable
private fun LinkText(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text(text, color = Brand.Accent, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
}

@Composable
fun SignInScreen(session: SessionManager, onBack: () -> Unit, onForgot: () -> Unit, onRegister: () -> Unit, onVerify: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val valid = AuthRules.isValidEmail(email) && password.isNotEmpty()

    AuthScaffold("Welcome back", "Sign in to continue your films.", onBack) {
        AuthField("Email", email, { email = it }, keyboardType = KeyboardType.Email)
        AuthField("Password", password, { password = it }, isSecure = true)
        error?.let { MessageBanner(it) }
        PrimaryButton("Sign In", {
            val e = email.trim()
            busy = true; error = null
            scope.launch {
                try {
                    session.signIn(e, password)
                } catch (ex: CancellationException) {
                    throw ex
                } catch (_: AuthFailure.EmailNotConfirmed) {
                    onVerify(e)
                } catch (ex: Exception) {
                    error = ex.message()
                }
                busy = false
            }
        }, isLoading = busy, enabled = valid)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            LinkText("Forgot password?", onForgot)
            LinkText("Create account", onRegister)
        }
    }
}

@Composable
fun RegisterScreen(session: SessionManager, onBack: () -> Unit, onSignInInstead: () -> Unit, onVerify: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var emailTaken by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val problem = when {
        email.isNotEmpty() && !AuthRules.isValidEmail(email) -> "Enter a valid email address."
        password.isNotEmpty() && password.length < AuthRules.MIN_PASSWORD_LENGTH -> "Password must be at least ${AuthRules.MIN_PASSWORD_LENGTH} characters."
        confirm.isNotEmpty() && confirm != password -> "Passwords don't match."
        else -> null
    }
    val valid = AuthRules.isValidEmail(email) && password.length >= AuthRules.MIN_PASSWORD_LENGTH && confirm == password

    AuthScaffold("Create your account", "Start making films with Creative Movie Studio.", onBack) {
        AuthField("Full name", name, { name = it }, capitalize = true)
        AuthField("Email", email, { email = it }, keyboardType = KeyboardType.Email)
        AuthField("Password", password, { password = it }, isSecure = true)
        AuthField("Confirm password", confirm, { confirm = it }, isSecure = true)
        (error ?: problem)?.let { MessageBanner(it) }
        PrimaryButton("Create Account", {
            val e = email.trim()
            busy = true; error = null; emailTaken = false
            scope.launch {
                try {
                    if (session.signUp(name, e, password) is SignUpResult.NeedsVerification) onVerify(e)
                } catch (ex: CancellationException) {
                    throw ex
                } catch (_: AuthFailure.EmailTaken) {
                    error = AuthFailure.EmailTaken.userMessage
                    emailTaken = true
                } catch (ex: Exception) {
                    error = ex.message()
                }
                busy = false
            }
        }, isLoading = busy, enabled = valid)
        if (emailTaken) SecondaryButton("Sign in instead", onSignInInstead)
    }
}

@Composable
fun VerifyEmailScreen(session: SessionManager, email: String, onBack: () -> Unit, onGoToSignIn: () -> Unit) {
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var resending by remember { mutableStateOf(false) }
    var cooldown by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(cooldown) {
        if (cooldown > 0) { delay(1000); cooldown -= 1 }
    }

    AuthScaffold(
        "Verify your email",
        "We sent a confirmation email to $email. Open the link in it, then come back and tap \"I've confirmed my email\". If the email shows a code, enter it below instead.",
        onBack,
    ) {
        PrimaryButton("I've confirmed my email", {
            busy = true; error = null; info = null
            scope.launch {
                try {
                    if (session.hasPendingPassword) session.continueAfterEmailLink(email) else onGoToSignIn()
                } catch (ex: CancellationException) {
                    throw ex
                } catch (_: AuthFailure.EmailNotConfirmed) {
                    error = "We can't see a confirmation yet. Open the link in the email we sent, then try again."
                } catch (ex: Exception) {
                    error = ex.message()
                }
                busy = false
            }
        }, isLoading = busy)
        AuthField("Verification code (optional)", code, { code = it.filter(Char::isDigit).take(8) }, keyboardType = KeyboardType.NumberPassword)
        SecondaryButton("Verify with code", {
            busy = true; error = null; info = null
            scope.launch {
                try { session.confirmSignUp(email, code) }
                catch (ex: CancellationException) { throw ex }
                catch (ex: Exception) { error = ex.message() }
                busy = false
            }
        }, enabled = code.length >= 6 && !busy)
        error?.let { MessageBanner(it) }
        info?.let { MessageBanner(it, isError = false) }
        TextButton(
            enabled = cooldown == 0 && !resending,
            onClick = {
                resending = true; error = null; info = null
                scope.launch {
                    try {
                        session.resendVerification(email)
                        info = "Email sent. Check your inbox."
                        cooldown = 60
                    } catch (ex: CancellationException) {
                        throw ex
                    } catch (ex: Exception) {
                        error = ex.message()
                        if (ex is AuthFailure.RateLimited) cooldown = 60
                    }
                    resending = false
                }
            },
        ) {
            Text(
                if (cooldown > 0) "Resend email in ${cooldown}s" else "Resend email",
                color = if (cooldown > 0) Brand.TextSecondary else Brand.Accent,
                fontSize = 15.sp, fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(session: SessionManager, onBack: () -> Unit, onSent: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AuthScaffold("Reset your password", "Enter your account email and we'll send you a reset email.", onBack) {
        AuthField("Email", email, { email = it }, keyboardType = KeyboardType.Email)
        error?.let { MessageBanner(it) }
        PrimaryButton("Send Reset Email", {
            val e = email.trim()
            busy = true; error = null
            scope.launch {
                try { session.requestPasswordReset(e); onSent(e) }
                catch (ex: CancellationException) { throw ex }
                catch (ex: Exception) { error = ex.message() }
                busy = false
            }
        }, isLoading = busy, enabled = AuthRules.isValidEmail(email))
    }
}

@Composable
fun ResetPasswordScreen(session: SessionManager, email: String, onBack: () -> Unit) {
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val valid = code.length >= 6 && password.length >= AuthRules.MIN_PASSWORD_LENGTH && password == confirm

    AuthScaffold(
        "Choose a new password",
        "If $email has an account, we've sent it a reset email. Enter the code from that email and your new password.",
        onBack,
    ) {
        AuthField("Code from email", code, { code = it.filter(Char::isDigit).take(8) }, keyboardType = KeyboardType.NumberPassword)
        AuthField("New password", password, { password = it }, isSecure = true)
        AuthField("Confirm new password", confirm, { confirm = it }, isSecure = true)
        if (password.isNotEmpty() && password.length < AuthRules.MIN_PASSWORD_LENGTH) {
            MessageBanner("Password must be at least ${AuthRules.MIN_PASSWORD_LENGTH} characters.")
        } else if (confirm.isNotEmpty() && confirm != password) {
            MessageBanner("Passwords don't match.")
        }
        error?.let { MessageBanner(it) }
        PrimaryButton("Update Password", {
            busy = true; error = null
            scope.launch {
                try { session.completePasswordReset(email, code, password) }
                catch (ex: CancellationException) { throw ex }
                catch (ex: Exception) { error = ex.message() }
                busy = false
            }
        }, isLoading = busy, enabled = valid)
    }
}
