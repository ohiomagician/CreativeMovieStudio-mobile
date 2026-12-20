package app.rork.chhozzkwyuoxqsc9mjt5x.data

import app.rork.chhozzkwyuoxqsc9mjt5x.core.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Supabase Auth (GoTrue) + PostgREST over HTTPS with only the public publishable key.
 * Data calls use the signed-in user's token, so existing RLS policies apply.
 * Mirrors ios/.../Services/AuthService.swift.
 */
object AuthService {
    private class Reply(val status: Int, val body: String)

    suspend fun signUp(fullName: String, email: String, password: String): SignUpResult {
        val body = JSONObject().put("email", email).put("password", password)
        if (fullName.isNotBlank()) body.put("data", JSONObject().put("full_name", fullName.trim()))
        val r = send("POST", "/auth/v1/signup", body)
        if (r.status !in 200..299) throw failure(r)
        parseSession(r.body)?.let { return SignUpResult.SignedIn(it) }
        val identities = runCatching { JSONObject(r.body).optJSONArray("identities") }.getOrNull()
        if (identities != null && identities.length() == 0) throw AuthFailure.EmailTaken
        return SignUpResult.NeedsVerification
    }

    suspend fun signIn(email: String, password: String): AuthSession {
        val r = send("POST", "/auth/v1/token?grant_type=password", JSONObject().put("email", email).put("password", password))
        return (if (r.status in 200..299) parseSession(r.body) else null) ?: throw failure(r)
    }

    suspend fun refresh(refreshToken: String): AuthSession {
        val r = send("POST", "/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", refreshToken))
        parseSession(r.body)?.takeIf { r.status in 200..299 }?.let { return it }
        if (r.status in 400..499 && r.status != 429) throw AuthFailure.SessionExpired
        throw failure(r)
    }

    /** type: "signup" (email verification) or "recovery" (password reset). */
    suspend fun verify(type: String, email: String, code: String): AuthSession {
        val r = send("POST", "/auth/v1/verify", JSONObject().put("type", type).put("email", email).put("token", code))
        parseSession(r.body)?.takeIf { r.status in 200..299 }?.let { return it }
        if (r.status == 429) throw AuthFailure.RateLimited
        if (r.status in 400..499) throw AuthFailure.InvalidCode
        throw failure(r)
    }

    suspend fun resendSignup(email: String) {
        val r = send("POST", "/auth/v1/resend", JSONObject().put("type", "signup").put("email", email))
        if (r.status !in 200..299) throw failure(r)
    }

    suspend fun requestPasswordReset(email: String) {
        val r = send("POST", "/auth/v1/recover", JSONObject().put("email", email))
        if (r.status !in 200..299) throw failure(r)
    }

    suspend fun updatePassword(password: String, accessToken: String) {
        val r = send("PUT", "/auth/v1/user", JSONObject().put("password", password), accessToken)
        if (r.status !in 200..299) throw failure(r)
    }

    suspend fun signOut(accessToken: String) {
        try { send("POST", "/auth/v1/logout?scope=local", null, accessToken) } catch (_: Exception) {}
    }

    suspend fun fetchProfile(userId: String, accessToken: String): UserProfile {
        val r = send("GET", "/rest/v1/profiles?select=id,display_name,avatar_url,created_at&id=eq.$userId", null, accessToken)
        if (r.status !in 200..299) throw restFailure(r)
        val arr = runCatching { JSONArray(r.body) }.getOrNull()
        if (arr == null || arr.length() == 0) throw AuthFailure.ProfileMissing
        val o = arr.getJSONObject(0)
        return UserProfile(
            o.getString("id"),
            o.optString("display_name").takeIf { !o.isNull("display_name") && it.isNotEmpty() },
            o.optString("avatar_url").takeIf { !o.isNull("avatar_url") && it.isNotEmpty() },
            o.optString("created_at").takeIf { !o.isNull("created_at") && it.isNotEmpty() },
        )
    }

    suspend fun fetchWallet(userId: String, accessToken: String): CreditWallet? {
        val r = send("GET", "/rest/v1/credit_wallets?select=available_credits,reserved_credits&user_id=eq.$userId", null, accessToken)
        if (r.status !in 200..299) throw restFailure(r)
        val arr = runCatching { JSONArray(r.body) }.getOrNull() ?: return null
        if (arr.length() == 0) return null
        val o = arr.getJSONObject(0)
        return CreditWallet(o.optLong("available_credits"), o.optLong("reserved_credits"))
    }

    // Plumbing

    private suspend fun send(method: String, path: String, body: JSONObject?, bearer: String? = null): Reply =
        withContext(Dispatchers.IO) {
            if (!AppConfig.isSupabaseConfigured) throw AuthFailure.NotConfigured
            val key = AppConfig.supabaseAnonKey
            val conn = URL(AppConfig.supabaseUrl + path).openConnection() as HttpURLConnection
            try {
                conn.requestMethod = method
                conn.connectTimeout = 20_000
                conn.readTimeout = 20_000
                conn.setRequestProperty("apikey", key)
                conn.setRequestProperty("Authorization", "Bearer " + (bearer ?: key))
                if (body != null) {
                    conn.setRequestProperty("Content-Type", "application/json")
                    conn.doOutput = true
                    conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
                val status = conn.responseCode
                val stream = if (status >= 400) conn.errorStream else conn.inputStream
                Reply(status, stream?.bufferedReader()?.use { it.readText() } ?: "")
            } catch (e: IOException) {
                throw AuthFailure.Network
            } finally {
                conn.disconnect()
            }
        }

    private fun parseSession(body: String): AuthSession? = try {
        val o = JSONObject(body)
        val user = o.getJSONObject("user")
        val expiresMs = when {
            o.has("expires_at") -> o.getLong("expires_at") * 1000
            o.has("expires_in") -> System.currentTimeMillis() + o.getLong("expires_in") * 1000
            else -> System.currentTimeMillis() + 3_600_000
        }
        AuthSession(o.getString("access_token"), o.getString("refresh_token"), expiresMs, user.getString("id"), user.optString("email"))
    } catch (_: Exception) {
        null
    }

    private fun restFailure(r: Reply): AuthFailure = if (r.status == 401) AuthFailure.SessionExpired else failure(r)

    private fun failure(r: Reply): AuthFailure {
        val o = runCatching { JSONObject(r.body) }.getOrNull()
        val code = o?.optString("error_code").orEmpty()
        val msg = o?.optString("msg").orEmpty().ifEmpty { o?.optString("message").orEmpty() }
            .ifEmpty { o?.optString("error_description").orEmpty() }
        if (r.status == 429) return AuthFailure.RateLimited
        return when (code) {
            "invalid_credentials" -> AuthFailure.InvalidCredentials
            "email_not_confirmed" -> AuthFailure.EmailNotConfirmed
            "user_already_exists", "email_exists" -> AuthFailure.EmailTaken
            "weak_password" -> AuthFailure.WeakPassword(msg)
            "same_password" -> AuthFailure.SamePassword
            "over_email_send_rate_limit", "over_request_rate_limit" -> AuthFailure.RateLimited
            "otp_expired", "otp_disabled" -> AuthFailure.InvalidCode
            "refresh_token_not_found", "refresh_token_already_used", "session_not_found", "bad_jwt" -> AuthFailure.SessionExpired
            else -> AuthFailure.Server(msg.ifEmpty { "Something went wrong (${r.status}). Please try again." })
        }
    }
}
