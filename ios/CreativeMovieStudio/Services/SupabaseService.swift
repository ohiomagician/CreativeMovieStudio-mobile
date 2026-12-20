import Foundation

nonisolated enum BackendStatus: Sendable, Equatable {
    case notConfigured
    case checking
    case connected
    case unreachable
}

/// Minimal client for the existing shared Supabase project. Only a connection check for now.
/// Mirrors android/.../data/SupabaseService.kt.
nonisolated struct SupabaseService: Sendable {
    let baseURL: String
    let anonKey: String

    static let shared = SupabaseService(baseURL: AppConfig.supabaseURL, anonKey: AppConfig.supabaseAnonKey)

    /// One harmless public read: GET /auth/v1/settings.
    func checkConnection() async -> BackendStatus {
        guard AppConfig.isSupabaseConfigured,
              let url = URL(string: baseURL + "/auth/v1/settings") else { return .notConfigured }
        var request = URLRequest(url: url, timeoutInterval: 10)
        request.setValue(anonKey, forHTTPHeaderField: "apikey")
        do {
            let (_, response) = try await URLSession.shared.data(for: request)
            let code = (response as? HTTPURLResponse)?.statusCode ?? 0
            return (200..<300).contains(code) ? .connected : .unreachable
        } catch {
            return .unreachable
        }
    }
}
