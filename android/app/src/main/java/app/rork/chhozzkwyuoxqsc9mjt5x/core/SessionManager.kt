package app.rork.chhozzkwyuoxqsc9mjt5x.core

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.rork.chhozzkwyuoxqsc9mjt5x.data.AuthFailure
import app.rork.chhozzkwyuoxqsc9mjt5x.data.AuthService
import app.rork.chhozzkwyuoxqsc9mjt5x.data.AuthSession
import app.rork.chhozzkwyuoxqsc9mjt5x.data.CreditWallet
import app.rork.chhozzkwyuoxqsc9mjt5x.data.SecureSessionStore
import app.rork.chhozzkwyuoxqsc9mjt5x.data.SignUpResult
import app.rork.chhozzkwyuoxqsc9mjt5x.data.UserProfile
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Phase { Restoring, SignedOut, SignedIn }

data class SessionState(
    val phase: Phase = Phase.Restoring,
    val session: AuthSession? = null,
    val profile: UserProfile? = null,
    val wallet: CreditWallet? = null,
    val isLoadingProfile: Boolean = false,
    val profileError: String? = null,
)

/** Owns signed-in state, persistence and profile data. Mirrors ios/.../Core/SessionManager.swift. */
class SessionManager(app: Application) : AndroidViewModel(app) {
    private val store = SecureSessionStore(app)
    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    /** In memory only while an unverified account finishes verification. */
    private var pendingPassword: String? = null
    val hasPendingPassword: Boolean get() = pendingPassword != null

    init {
        viewModelScope.launch { restore() }
    }

    private suspend fun restore() {
        val saved = store.load()
        if (saved == null) { _state.update { it.copy(phase = Phase.SignedOut) }; return }
        _state.update { it.copy(session = saved) }
        if (saved.isExpiringSoon) {
            try {
                refreshSession()
            } catch (_: AuthFailure.Network) {
                // Offline: keep the stored session; profile load will show the error.
            } catch (_: Exception) {
                clearLocal(); return
            }
        }
        _state.update { it.copy(phase = Phase.SignedIn) }
        loadProfile()
    }

    suspend fun signIn(email: String, password: String) {
        try {
            adopt(AuthService.signIn(email, password))
        } catch (e: AuthFailure.EmailNotConfirmed) {
            pendingPassword = password
            throw e
        }
    }

    suspend fun signUp(fullName: String, email: String, password: String): SignUpResult {
        val result = AuthService.signUp(fullName, email, password)
        when (result) {
            SignUpResult.NeedsVerification -> pendingPassword = password
            is SignUpResult.SignedIn -> adopt(result.session)
        }
        return result
    }

    suspend fun confirmSignUp(email: String, code: String) = adopt(AuthService.verify("signup", email, code.trim()))

    /** For people who confirmed through the email link and return to the app. */
    suspend fun continueAfterEmailLink(email: String) {
        signIn(email, pendingPassword ?: throw AuthFailure.EmailNotConfirmed)
    }

    suspend fun resendVerification(email: String) = AuthService.resendSignup(email)

    suspend fun requestPasswordReset(email: String) = AuthService.requestPasswordReset(email)

    suspend fun completePasswordReset(email: String, code: String, newPassword: String) {
        val s = AuthService.verify("recovery", email, code.trim())
        AuthService.updatePassword(newPassword, s.accessToken)
        adopt(s)
    }

    suspend fun signOut() {
        _state.value.session?.let { AuthService.signOut(it.accessToken) }
        clearLocal()
    }

    fun reload() { viewModelScope.launch { loadProfile() } }

    suspend fun loadProfile() {
        if (_state.value.session == null) return
        _state.update { it.copy(isLoadingProfile = true, profileError = null) }
        try {
            ensureFresh()
            fetchAll()
        } catch (_: AuthFailure.SessionExpired) {
            try {
                refreshSession()
                fetchAll()
            } catch (e: AuthFailure.Network) {
                _state.update { it.copy(profileError = e.userMessage) }
            } catch (_: Exception) {
                clearLocal()
            }
        } catch (e: AuthFailure) {
            _state.update { it.copy(profileError = e.userMessage) }
        }
        _state.update { it.copy(isLoadingProfile = false) }
    }

    private suspend fun fetchAll() {
        val s = _state.value.session ?: return
        kotlinx.coroutines.coroutineScope {
            val p = async { AuthService.fetchProfile(s.userId, s.accessToken) }
            val w = async { AuthService.fetchWallet(s.userId, s.accessToken) }
            val profile = p.await()
            val wallet = w.await()
            _state.update { it.copy(profile = profile, wallet = wallet) }
        }
    }

    private suspend fun adopt(s: AuthSession) {
        pendingPassword = null
        store.save(s)
        _state.update { it.copy(session = s, phase = Phase.SignedIn) }
        // Run in the ViewModel scope: the calling screen leaves composition as soon as we are signed in.
        viewModelScope.launch { loadProfile() }
    }

    private suspend fun ensureFresh() {
        if (_state.value.session?.isExpiringSoon == true) refreshSession()
    }

    private suspend fun refreshSession() {
        val s = _state.value.session ?: throw AuthFailure.SessionExpired
        val fresh = AuthService.refresh(s.refreshToken)
        store.save(fresh)
        _state.update { it.copy(session = fresh) }
    }

    private fun clearLocal() {
        store.clear()
        pendingPassword = null
        _state.value = SessionState(phase = Phase.SignedOut)
    }
}
