package app.rork.chhozzkwyuoxqsc9mjt5x.data

import app.rork.chhozzkwyuoxqsc9mjt5x.core.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

enum class BackendStatus { NotConfigured, Checking, Connected, Unreachable }

/**
 * Minimal client for the existing shared Supabase project. Only a connection check for now.
 * Mirrors ios/CreativeMovieStudio/Services/SupabaseService.swift.
 */
object SupabaseService {
    /** One harmless public read: GET /auth/v1/settings. */
    suspend fun checkConnection(): BackendStatus = withContext(Dispatchers.IO) {
        if (!AppConfig.isSupabaseConfigured) return@withContext BackendStatus.NotConfigured
        try {
            val conn = URL(AppConfig.supabaseUrl + "/auth/v1/settings").openConnection() as HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            conn.setRequestProperty("apikey", AppConfig.supabaseAnonKey)
            val code = conn.responseCode
            conn.disconnect()
            if (code in 200..299) BackendStatus.Connected else BackendStatus.Unreachable
        } catch (e: Exception) {
            BackendStatus.Unreachable
        }
    }
}
