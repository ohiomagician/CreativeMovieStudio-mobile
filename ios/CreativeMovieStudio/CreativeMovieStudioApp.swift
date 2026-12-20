import SwiftUI

@main
struct CreativeMovieStudioApp: App {
    @State private var session = SessionManager()
    @State private var path: [AppRoute] = []

    var body: some Scene {
        WindowGroup {
            Group {
                switch session.phase {
                case .restoring:
                    ZStack { Theme.canvas.ignoresSafeArea(); ProgressView().tint(Theme.accent) }
                case .signedOut:
                    NavigationStack(path: $path) {
                        WelcomeView(
                            onGetStarted: { path.append(.register) },
                            onSignIn: { path.append(.signIn) }
                        )
                        .navigationDestination(for: AppRoute.self) { route in
                            switch route {
                            case .signIn: SignInView(path: $path)
                            case .register: RegisterView(path: $path)
                            case .verify(let email): VerifyEmailView(path: $path, email: email)
                            case .forgot: ForgotPasswordView(path: $path)
                            case .reset(let email): ResetPasswordView(email: email)
                            }
                        }
                    }
                case .signedIn:
                    ProfileView()
                }
            }
            .environment(session)
            .tint(Theme.accent)
            .preferredColorScheme(.dark)
            .task { await session.restore() }
            .onChange(of: session.phase) { _, new in if new != .signedOut { path = [] } }
        }
    }
}
