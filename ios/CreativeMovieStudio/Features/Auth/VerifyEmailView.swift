import SwiftUI

struct VerifyEmailView: View {
    @Environment(SessionManager.self) private var session
    @Binding var path: [AppRoute]
    let email: String
    @State private var code = ""
    @State private var busy = false
    @State private var resending = false
    @State private var cooldown = 0
    @State private var error: String?
    @State private var info: String?

    var body: some View {
        AuthScaffold(title: "Verify your email",
                     subtitle: "We sent a confirmation email to \(email). Open the link in it, then come back and tap \"I've confirmed my email\". If the email shows a code, enter it below instead.", footer: {
            if let error { MessageBanner(text: error) }
            if let info { MessageBanner(text: info, tone: .info) }
            PrimaryButton(title: "I've confirmed my email", isLoading: busy, action: continueAfterLink)
        }) {
            AuthField(label: "Verification code (optional)", text: $code, keyboard: .numberPad, contentType: .oneTimeCode)
            SecondaryButton(title: "Verify with code", isEnabled: code.count >= 6 && !busy, action: verifyCode)
            Button(cooldown > 0 ? "Resend email in \(cooldown)s" : "Resend email", action: resend)
                .disabled(cooldown > 0 || resending)
                .font(.system(size: 15, weight: .medium))
                .foregroundStyle(cooldown > 0 ? Theme.textSecondary : Theme.accent)
        }
        .task(id: cooldown) {
            guard cooldown > 0 else { return }
            try? await Task.sleep(for: .seconds(1))
            cooldown -= 1
        }
    }

    private func continueAfterLink() {
        busy = true; error = nil; info = nil
        Task {
            do {
                if session.hasPendingPassword {
                    try await session.continueAfterEmailLink(email: email)
                } else {
                    path = [.signIn]
                }
            } catch AuthFailure.emailNotConfirmed {
                error = "We can't see a confirmation yet. Open the link in the email we sent, then try again."
            } catch let f as AuthFailure {
                error = f.message
            } catch {
                self.error = AuthFailure.network.message
            }
            busy = false
        }
    }

    private func verifyCode() {
        busy = true; error = nil; info = nil
        Task {
            do { try await session.confirmSignUp(email: email, code: code) }
            catch let f as AuthFailure { error = f.message }
            catch { self.error = AuthFailure.network.message }
            busy = false
        }
    }

    private func resend() {
        resending = true; error = nil; info = nil
        Task {
            do {
                try await session.resendVerification(email: email)
                info = "Email sent. Check your inbox."
                cooldown = 60
            } catch let f as AuthFailure {
                error = f.message
                if f == .rateLimited { cooldown = 60 }
            } catch { self.error = AuthFailure.network.message }
            resending = false
        }
    }
}
