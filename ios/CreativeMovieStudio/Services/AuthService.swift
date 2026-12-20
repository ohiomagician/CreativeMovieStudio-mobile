import Foundation

/// Supabase Auth (GoTrue) + PostgREST over HTTPS, using only the public publishable key.
/// All data access goes through the signed-in user's token, so the existing RLS policies apply.
/// Mirrors android/.../data/AuthService.kt.
nonisolated struct AuthService: Sendable {
    let baseURL: String
    let apiKey: String

    static let shared = AuthService(baseURL: AppConfig.supabaseURL, apiKey: AppConfig.supabaseAnonKey)

    // MARK: Auth

    func signUp(fullName: String, email: String, password: String) async throws -> SignUpResult {
        var body: [String: Any] = ["email": email, "password": password]
        let name = fullName.trimmingCharacters(in: .whitespacesAndNewlines)
        if !name.isEmpty { body["data"] = ["full_name": name] }
        let (status, data) = try await send("POST", "/auth/v1/signup", body: body)
        guard (200..<300).contains(status) else { throw failure(status, data) }
        if let session = parseSession(data) { return .signedIn(session) }
        // Supabase hides existing accounts: a repeat sign-up returns a user with no identities.
        if let obj = json(data), let identities = obj["identities"] as? [Any], identities.isEmpty {
            throw AuthFailure.emailTaken
        }
        return .needsVerification
    }

    func signIn(email: String, password: String) async throws -> AuthSession {
        let (status, data) = try await send("POST", "/auth/v1/token?grant_type=password",
                                            body: ["email": email, "password": password])
        guard (200..<300).contains(status), let s = parseSession(data) else { throw failure(status, data) }
        return s
    }

    func refresh(_ refreshToken: String) async throws -> AuthSession {
        let (status, data) = try await send("POST", "/auth/v1/token?grant_type=refresh_token",
                                            body: ["refresh_token": refreshToken])
        guard (200..<300).contains(status), let s = parseSession(data) else {
            if (400..<500).contains(status) && status != 429 { throw AuthFailure.sessionExpired }
            throw failure(status, data)
        }
        return s
    }

    /// `type` is "signup" for email verification or "recovery" for password reset.
    func verify(type: String, email: String, code: String) async throws -> AuthSession {
        let (status, data) = try await send("POST", "/auth/v1/verify",
                                            body: ["type": type, "email": email, "token": code])
        guard (200..<300).contains(status), let s = parseSession(data) else {
            if status == 429 { throw AuthFailure.rateLimited }
            if (400..<500).contains(status) { throw AuthFailure.invalidCode }
            throw failure(status, data)
        }
        return s
    }

    func resendSignup(email: String) async throws {
        let (status, data) = try await send("POST", "/auth/v1/resend", body: ["type": "signup", "email": email])
        guard (200..<300).contains(status) else { throw failure(status, data) }
    }

    func requestPasswordReset(email: String) async throws {
        let (status, data) = try await send("POST", "/auth/v1/recover", body: ["email": email])
        guard (200..<300).contains(status) else { throw failure(status, data) }
    }

    func updatePassword(_ password: String, accessToken: String) async throws {
        let (status, data) = try await send("PUT", "/auth/v1/user", body: ["password": password], bearer: accessToken)
        guard (200..<300).contains(status) else { throw failure(status, data) }
    }

    func signOut(accessToken: String) async {
        _ = try? await send("POST", "/auth/v1/logout?scope=local", body: nil, bearer: accessToken)
    }

    // MARK: Data (PostgREST, subject to RLS)

    func fetchProfile(userID: String, accessToken: String) async throws -> UserProfile {
        let (status, data) = try await send("GET", "/rest/v1/profiles?select=id,display_name,avatar_url,created_at&id=eq.\(userID)",
                                            body: nil, bearer: accessToken)
        guard (200..<300).contains(status) else { throw restFailure(status, data) }
        let rows = (try? JSONDecoder().decode([UserProfile].self, from: data)) ?? []
        guard let row = rows.first else { throw AuthFailure.profileMissing }
        return row
    }

    func fetchWallet(userID: String, accessToken: String) async throws -> CreditWallet? {
        let (status, data) = try await send("GET", "/rest/v1/credit_wallets?select=available_credits,reserved_credits&user_id=eq.\(userID)",
                                            body: nil, bearer: accessToken)
        guard (200..<300).contains(status) else { throw restFailure(status, data) }
        return (try? JSONDecoder().decode([CreditWallet].self, from: data))?.first
    }

    // MARK: Plumbing

    private func send(_ method: String, _ path: String, body: [String: Any]?, bearer: String? = nil) async throws -> (Int, Data) {
        guard !apiKey.isEmpty, let url = URL(string: baseURL + path) else { throw AuthFailure.notConfigured }
        var request = URLRequest(url: url, timeoutInterval: 20)
        request.httpMethod = method
        request.setValue(apiKey, forHTTPHeaderField: "apikey")
        request.setValue("Bearer " + (bearer ?? apiKey), forHTTPHeaderField: "Authorization")
        if let body {
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
            request.httpBody = try JSONSerialization.data(withJSONObject: body)
        }
        do {
            let (data, response) = try await URLSession.shared.data(for: request)
            return ((response as? HTTPURLResponse)?.statusCode ?? 0, data)
        } catch is CancellationError {
            throw CancellationError()
        } catch {
            throw AuthFailure.network
        }
    }

    private func json(_ data: Data) -> [String: Any]? {
        (try? JSONSerialization.jsonObject(with: data)) as? [String: Any]
    }

    private func parseSession(_ data: Data) -> AuthSession? {
        guard let o = json(data),
              let at = o["access_token"] as? String,
              let rt = o["refresh_token"] as? String,
              let user = o["user"] as? [String: Any],
              let id = user["id"] as? String else { return nil }
        let expires: Date
        if let e = o["expires_at"] as? Double { expires = Date(timeIntervalSince1970: e) }
        else if let i = o["expires_in"] as? Double { expires = Date().addingTimeInterval(i) }
        else { expires = Date().addingTimeInterval(3600) }
        return AuthSession(accessToken: at, refreshToken: rt, expiresAt: expires, userID: id,
                           email: (user["email"] as? String) ?? "")
    }

    private func restFailure(_ status: Int, _ data: Data) -> AuthFailure {
        if status == 401 { return .sessionExpired }
        return failure(status, data)
    }

    private func failure(_ status: Int, _ data: Data) -> AuthFailure {
        let o = json(data)
        let code = (o?["error_code"] as? String) ?? ""
        let msg = (o?["msg"] as? String) ?? (o?["message"] as? String) ?? (o?["error_description"] as? String) ?? ""
        if status == 429 { return .rateLimited }
        switch code {
        case "invalid_credentials": return .invalidCredentials
        case "email_not_confirmed": return .emailNotConfirmed
        case "user_already_exists", "email_exists": return .emailTaken
        case "weak_password": return .weakPassword(msg)
        case "same_password": return .samePassword
        case "over_email_send_rate_limit", "over_request_rate_limit": return .rateLimited
        case "otp_expired", "otp_disabled": return .invalidCode
        case "refresh_token_not_found", "refresh_token_already_used", "session_not_found", "bad_jwt": return .sessionExpired
        default: return .server(msg.isEmpty ? "Something went wrong (\(status)). Please try again." : msg)
        }
    }
}
