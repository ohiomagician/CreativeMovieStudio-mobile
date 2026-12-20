package app.rork.chhozzkwyuoxqsc9mjt5x.core

import app.rork.chhozzkwyuoxqsc9mjt5x.Config

/**
 * Backend configuration from the project's public environment variables.
 * Same names on iOS: EXPO_PUBLIC_SUPABASE_URL, EXPO_PUBLIC_SUPABASE_ANON_KEY.
 */
object AppConfig {
    val supabaseUrl: String get() = (Config.allValues["EXPO_PUBLIC_SUPABASE_URL"] ?: "").trim().trimEnd('/')
    val supabaseAnonKey: String get() = (Config.allValues["EXPO_PUBLIC_SUPABASE_ANON_KEY"] ?: "").trim()
    val isSupabaseConfigured: Boolean
        get() = supabaseUrl.startsWith("https://") && supabaseAnonKey.isNotEmpty()
}
