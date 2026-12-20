import Foundation

/// Backend configuration read from the project's public environment variables.
/// Same names on Android: EXPO_PUBLIC_SUPABASE_URL, EXPO_PUBLIC_SUPABASE_ANON_KEY.
enum AppConfig {
    nonisolated static var supabaseURL: String {
        (Config.allValues["EXPO_PUBLIC_SUPABASE_URL"] ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
    }
    nonisolated static var supabaseAnonKey: String {
        (Config.allValues["EXPO_PUBLIC_SUPABASE_ANON_KEY"] ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
    }
    nonisolated static var isSupabaseConfigured: Bool {
        URL(string: supabaseURL)?.host != nil && !supabaseAnonKey.isEmpty
    }
}
