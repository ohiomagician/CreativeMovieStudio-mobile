import SwiftUI

struct SignInView: View {
    @Environment(SessionManager.self) private var session
    @Binding var path: [AppRoute]
    @State private var email = ""
    @State private var password = ""
    @State private var busy = false
    @State private var error: String?

    private var valid: Bool { AuthRules.isValidEmail(email) && !password.isEmpty }

    var body: some View {
        AuthScaffold(title: "Welcome back", subtitle: "Sign in to continue your films.", footer: {
            if let error { MessageBanner(text: error) }
            PrimaryButton(title: "Sign In", isLoading: busy, isEnabled: valid, action: submit)
        }) {
            AuthField(label: "Email", text: $email, keyboard: .emailAddress, contentType: .emailAddress)
            AuthField(label: "Password", text: $password, isSecure: true, contentType: .password)
            HStack {
                Button("Forgot password?") { path.append(.forgot) }
                Spacer()
                Button("Create account") { path.append(.register) }
            }
            .font(.system(size: 15, weight: .medium))
            .foregroundStyle(Theme.accent)
        }
    }

    private func submit() {
        let e = email.trimmingCharacters(in: .whitespaces)
        busy = true; error = nil
        Task {
            do {
                try await session.signIn(email: e, password: password)
            } catch AuthFailure.emailNotConfirmed {
                path.append(.verify(email: e))
            } catch let f as AuthFailure {
                error = f.message
            } catch {
                self.error = AuthFailure.network.message
            }
            busy = false
        }
    }
}
