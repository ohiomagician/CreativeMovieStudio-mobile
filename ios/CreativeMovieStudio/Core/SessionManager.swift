import Foundation
import Observation

/// Owns the signed-in state, persistence and profile data. Mirrors android/.../core/SessionManager.kt.
@Observable
final class SessionManager {
    enum Phase { case restoring, signedOut, signedIn }

    private(set) var phase: Phase = .restoring
    private(set) var session: AuthSession?
    private(set) var profile: UserProfile?
    private(set) var wallet: CreditWallet?
    private(set) var isLoadingProfile = false
    private(set) var profileError: String?

    @ObservationIgnored private let service = AuthService.shared
    @ObservationIgnored private let store = KeychainStore()
    /// Kept in memory only while an unverified account finishes verification.
    @ObservationIgnored private var pendingPassword: String?

    var hasPendingPassword: Bool { pendingPassword != nil }

    // MARK: Lifecycle

    func restore() async {
        guard phase == .restoring else { return }
        guard let saved = store.load() else { phase = .signedOut; return }
        session = saved
        if saved.isExpiringSoon {
            do {
                try await refreshSession()
            } catch AuthFailure.network {
                // Offline: keep the stored session and try again when data loads.
            } catch {
                clearLocal()
                return
            }
        }
        phase = .signedIn
        await loadProfile()
    }

    func signIn(email: String, password: String) async throws {
        do {
            let s = try await service.signIn(email: email, password: password)
            await adopt(s)
        } catch AuthFailure.emailNotConfirmed {
            pendingPassword = password
            throw AuthFailure.emailNotConfirmed
        }
    }

    func signUp(fullName: String, email: String, password: String) async throws -> SignUpResult {
        let result = try await service.signUp(fullName: fullName, email: email, password: password)
        switch result {
        case .needsVerification: pendingPassword = password
        case .signedIn(let s): await adopt(s)
        }
        return result
    }

    func confirmSignUp(email: String, code: String) async throws {
        let s = try await service.verify(type: "signup", email: email, code: code.trimmingCharacters(in: .whitespaces))
        await adopt(s)
    }

    /// For people who confirmed through the email link and come back to the app.
    func continueAfterEmailLink(email: String) async throws {
        guard let pw = pendingPassword else { throw AuthFailure.emailNotConfirmed }
        try await signIn(email: email, password: pw)
    }

    func resendVerification(email: String) async throws {
        try await service.resendSignup(email: email)
    }

    func requestPasswordReset(email: String) async throws {
        try await service.requestPasswordReset(email: email)
    }

    func completePasswordReset(email: String, code: String, newPassword: String) async throws {
        let s = try await service.verify(type: "recovery", email: email, code: code.trimmingCharacters(in: .whitespaces))
        try await service.updatePassword(newPassword, accessToken: s.accessToken)
        await adopt(s)
    }

    func signOut() async {
        if let s = session { await service.signOut(accessToken: s.accessToken) }
        clearLocal()
    }

    // MARK: Profile

    func loadProfile() async {
        guard session != nil else { return }
        isLoadingProfile = true
        profileError = nil
        defer { isLoadingProfile = false }
        do {
            try await ensureFreshSession()
            try await fetchAll()
        } catch AuthFailure.sessionExpired {
            do {
                try await refreshSession()
                try await fetchAll()
            } catch AuthFailure.network {
                profileError = AuthFailure.network.message
            } catch {
                clearLocal()
            }
        } catch let f as AuthFailure {
            profileError = f.message
        } catch {
            profileError = AuthFailure.network.message
        }
    }

    // MARK: Internals

    private func fetchAll() async throws {
        guard let s = session else { return }
        async let p = service.fetchProfile(userID: s.userID, accessToken: s.accessToken)
        async let w = service.fetchWallet(userID: s.userID, accessToken: s.accessToken)
        let (profile, wallet) = try await (p, w)
        self.profile = profile
        self.wallet = wallet
    }

    private func adopt(_ s: AuthSession) async {
        pendingPassword = nil
        store.save(s)
        session = s
        phase = .signedIn
        await loadProfile()
    }

    private func ensureFreshSession() async throws {
        if let s = session, s.isExpiringSoon { try await refreshSession() }
    }

    private func refreshSession() async throws {
        guard let s = session else { throw AuthFailure.sessionExpired }
        let fresh = try await service.refresh(s.refreshToken)
        store.save(fresh)
        session = fresh
    }

    private func clearLocal() {
        store.clear()
        session = nil
        profile = nil
        wallet = nil
        profileError = nil
        pendingPassword = nil
        phase = .signedOut
    }
}
