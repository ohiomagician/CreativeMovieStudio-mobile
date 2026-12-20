package app.rork.chhozzkwyuoxqsc9mjt5x.data

/** Mirrors ios/.../Models/AuthModels.swift. Shapes follow public.profiles and public.credit_wallets. */
data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtMs: Long,
    val userId: String,
    val email: String,
) {
    val isExpiringSoon: Boolean get() = expiresAtMs - System.currentTimeMillis() < 60_000
}

data class UserProfile(val id: String, val displayName: String?, val avatarUrl: String?, val createdAt: String?)

data class CreditWallet(val availableCredits: Long, val reservedCredits: Long)

sealed interface SignUpResult {
    data object NeedsVerification : SignUpResult
    data class SignedIn(val session: AuthSession) : SignUpResult
}

sealed class AuthFailure(val userMessage: String) : Exception(userMessage) {
    data object InvalidCredentials : AuthFailure("Incorrect email or password.")
    data object EmailNotConfirmed : AuthFailure("Please verify your email address first.")
    data object EmailTaken : AuthFailure("An account with this email already exists. Try signing in instead.")
    class WeakPassword(m: String) : AuthFailure(m.ifEmpty { "That password is too weak. Choose a stronger one." })
    data object SamePassword : AuthFailure("Choose a password different from your current one.")
    data object RateLimited : AuthFailure("Too many attempts. Please wait a minute and try again.")
    data object InvalidCode : AuthFailure("That code is invalid or has expired.")
    data object SessionExpired : AuthFailure("Your session has expired. Please sign in again.")
    data object ProfileMissing : AuthFailure("We couldn't find your profile.")
    data object Network : AuthFailure("Can't reach the server. Check your connection and try again.")
    data object NotConfigured : AuthFailure("The backend isn't configured.")
    class Server(m: String) : AuthFailure(m)
}

object AuthRules {
    const val MIN_PASSWORD_LENGTH = 8

    fun isValidEmail(s: String): Boolean {
        val t = s.trim()
        val at = t.indexOf('@')
        if (at <= 0 || t.contains(' ')) return false
        val domain = t.substring(at + 1)
        return domain.contains('.') && !domain.endsWith('.')
    }
}
