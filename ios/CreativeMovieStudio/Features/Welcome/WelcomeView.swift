import SwiftUI

struct WelcomeView: View {
    var onGetStarted: () -> Void
    var onSignIn: () -> Void
    @State private var status: BackendStatus = .checking

    var body: some View {
        ZStack {
            Theme.canvas.ignoresSafeArea()
            VStack(spacing: 0) {
                ProjectorBeam()
                    .frame(maxHeight: .infinity)
                    .overlay(alignment: .bottomLeading) {
                        BrandMark().padding(.horizontal, Theme.screenPadding).padding(.bottom, 8)
                    }
                VStack(alignment: .leading, spacing: 10) {
                    Text("Creative Movie Studio")
                        .font(.system(size: 34, weight: .bold))
                        .tracking(-0.8)
                        .foregroundStyle(Theme.textPrimary)
                    Text("Your films, from idea to screen.")
                        .font(.system(size: 17))
                        .foregroundStyle(Theme.textSecondary)
                    PrimaryButton(title: "Get Started", action: onGetStarted).padding(.top, 20)
                    Button("I already have an account", action: onSignIn)
                        .font(.system(size: 17, weight: .medium))
                        .foregroundStyle(Theme.textPrimary)
                        .frame(maxWidth: .infinity, minHeight: 44)
                    BackendStatusLabel(status: status)
                        .frame(maxWidth: .infinity)
                }
                .padding(.horizontal, Theme.screenPadding)
                .padding(.bottom, 12)
                .frame(maxWidth: 560)
                .frame(maxWidth: .infinity)
            }
        }
        .task { status = await SupabaseService.shared.checkConnection() }
    }
}

struct BackendStatusLabel: View {
    let status: BackendStatus
    var body: some View {
        HStack(spacing: 6) {
            Circle().fill(status == .connected ? Theme.accent : Theme.textSecondary).frame(width: 6, height: 6)
            Text(text).font(.system(size: 13)).foregroundStyle(Theme.textSecondary)
        }
    }
    private var text: String {
        switch status {
        case .notConfigured: "Backend not connected"
        case .checking: "Checking backend…"
        case .connected: "Backend connected"
        case .unreachable: "Backend unreachable"
        }
    }
}
