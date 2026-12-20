import SwiftUI

struct RegisterView: View {
    @Environment(SessionManager.self) private var session
    @Binding var path: [AppRoute]
    @State private var name = ""
    @State private var email = ""
    @State private var password = ""
    @State private var confirm = ""
    @State private var busy = false
    @State private var error: String?
    @State private var emailTaken = false

    private var problem: String? {
        if !email.isEmpty && !AuthRules.isValidEmail(email) { return "Enter a valid email address." }
        if !password.isEmpty && password.count < AuthRules.minPasswordLength { return "Password must be at least \(AuthRules.minPasswordLength) characters." }
        if !confirm.isEmpty && confirm != password { return "Passwords don't match." }
        return nil
    }
    private var valid: Bool {
        AuthRules.isValidEmail(email) && password.count >= AuthRules.minPasswordLength && confirm == password
    }

    var body: some View {
        AuthScaffold(title: "Create your account", subtitle: "Start making films with Creative Movie Studio.", footer: {
            if let msg = error ?? problem { MessageBanner(text: msg) }
            PrimaryButton(title: "Create Account", isLoading: busy, isEnabled: valid, action: submit)
            if emailTaken {
                SecondaryButton(title: "Sign in instead") { path = [.signIn] }
            }
        }) {
            AuthField(label: "Full name", text: $name, contentType: .name, capitalize: true)
            AuthField(label: "Email", text: $email, keyboard: .emailAddress, contentType: .emailAddress)
            AuthField(label: "Password", text: $password, isSecure: true, contentType: .newPassword)
            AuthField(label: "Confirm password", text: $confirm, isSecure: true, contentType: .newPassword)
        }
    }

    private func submit() {
        let e = email.trimmingCharacters(in: .whitespaces)
        busy = true; error = nil; emailTaken = false
        Task {
            do {
                let result = try await session.signUp(fullName: name, email: e, password: password)
                if case .needsVerification = result { path.append(.verify(email: e)) }
            } catch AuthFailure.emailTaken {
                error = AuthFailure.emailTaken.message
                emailTaken = true
            } catch let f as AuthFailure {
                error = f.message
            } catch {
                self.error = AuthFailure.network.message
            }
            busy = false
        }
    }
}
