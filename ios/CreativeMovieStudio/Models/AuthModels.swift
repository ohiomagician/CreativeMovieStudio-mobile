import Foundation

/// Mirrors android/.../data/AuthModels.kt. Table shapes follow the existing Supabase schema:
/// public.profiles(id, display_name, avatar_url, created_at, updated_at) and
/// public.credit_wallets(user_id, available_credits, reserved_credits).
nonisolated struct AuthSession: Codable, Sendable, Equatable {
    var accessToken: String
    var refreshToken: String
    var expiresAt: Date
    var userID: String
    var email: String

    var isExpiringSoon: Bool { expiresAt.timeIntervalSinceNow < 60 }
}

nonisolated struct UserProfile: Codable, Sendable, Equatable {
    let id: String
    let displayName: String?
    let avatarUrl: String?
    let createdAt: String?

    enum CodingKeys: String, CodingKey {
        case id
        case displayName = "display_name"
        case avatarUrl = "avatar_url"
        case createdAt = "created_at"
    }
}

nonisolated struct CreditWallet: Codable, Sendable, Equatable {
    let availableCredits: Int64
    let reservedCredits: Int64

    enum CodingKeys: String, CodingKey {
        case availableCredits = "available_credits"
        case reservedCredits = "reserved_credits"
    }
}

nonisolated enum SignUpResult: Sendable {
    case needsVerification
    case signedIn(AuthSession)
}

nonisolated enum AuthFailure: Error, Sendable, Equatable {
    case invalidCredentials
    case emailNotConfirmed
    case emailTaken
    case weakPassword(String)
    case samePassword
    case rateLimited
    case invalidCode
    case sessionExpired
    case profileMissing
    case network
    case notConfigured
    case server(String)

    var message: String {
        switch self {
        case .invalidCredentials: "Incorrect email or password."
        case .emailNotConfirmed: "Please verify your email address first."
        case .emailTaken: "An account with this email already exists. Try signing in instead."
        case .weakPassword(let m): m.isEmpty ? "That password is too weak. Choose a stronger one." : m
        case .samePassword: "Choose a password different from your current one."
        case .rateLimited: "Too many attempts. Please wait a minute and try again."
        case .invalidCode: "That code is invalid or has expired."
        case .sessionExpired: "Your session has expired. Please sign in again."
        case .profileMissing: "We couldn't find your profile."
        case .network: "Can't reach the server. Check your connection and try again."
        case .notConfigured: "The backend isn't configured."
        case .server(let m): m
        }
    }
}

nonisolated enum AuthRules {
    static let minPasswordLength = 8

    static func isValidEmail(_ s: String) -> Bool {
        let t = s.trimmingCharacters(in: .whitespacesAndNewlines)
        guard let at = t.firstIndex(of: "@"), at != t.startIndex else { return false }
        let domain = t[t.index(after: at)...]
        return domain.contains(".") && !domain.hasSuffix(".") && !t.contains(" ")
    }
}
