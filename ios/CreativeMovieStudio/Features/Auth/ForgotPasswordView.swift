import SwiftUI

struct ForgotPasswordView: View {
    @Environment(SessionManager.self) private var session
    @Binding var path: [AppRoute]
    @State private var email = ""
    @State private var busy = false
    @State private var error: String?

    var body: some View {
        AuthScaffold(title: "Reset your password", subtitle: "Enter your account email and we'll send you a reset email.", footer: {
            if let error { MessageBanner(text: error) }
            PrimaryButton(title: "Send Reset Email", isLoading: busy, isEnabled: AuthRules.isValidEmail(email), action: submit)
        }) {
            AuthField(label: "Email", text: $email, keyboard: .emailAddress, contentType: .emailAddress)
        }
    }

    private func submit() {
        let e = email.trimmingCharacters(in: .whitespaces)
        busy = true; error = nil
        Task {
            do {
                try await session.requestPasswordReset(email: e)
                path.append(.reset(email: e))
            } catch let f as AuthFailure { error = f.message }
            catch { self.error = AuthFailure.network.message }
            busy = false
        }
    }
}

struct ResetPasswordView: View {
    @Environment(SessionManager.self) private var session
    let email: String
    @State private var code = ""
    @State private var password = ""
    @State private var confirm = ""
    @State private var busy = false
    @State private var error: String?

    private var valid: Bool {
        code.count >= 6 && password.count >= AuthRules.minPasswordLength && password == confirm
    }

    var body: some View {
        AuthScaffold(title: "Choose a new password",
                     subtitle: "If \(email) has an account, we've sent it a reset email. Enter the code from that email and your new password.", footer: {
            if !password.isEmpty && password.count < AuthRules.minPasswordLength {
                MessageBanner(text: "Password must be at least \(AuthRules.minPasswordLength) characters.")
            } else if !confirm.isEmpty && confirm != password {
                MessageBanner(text: "Passwords don't match.")
            }
            if let error { MessageBanner(text: error) }
            PrimaryButton(title: "Update Password", isLoading: busy, isEnabled: valid, action: submit)
        }) {
            AuthField(label: "Code from email", text: $code, keyboard: .numberPad, contentType: .oneTimeCode)
            AuthField(label: "New password", text: $password, isSecure: true, contentType: .newPassword)
            AuthField(label: "Confirm new password", text: $confirm, isSecure: true, contentType: .newPassword)
        }
    }

    private func submit() {
        busy = true; error = nil
        Task {
            do { try await session.completePasswordReset(email: email, code: code, newPassword: password) }
            catch let f as AuthFailure { error = f.message }
            catch { self.error = AuthFailure.network.message }
            busy = false
        }
    }
}
