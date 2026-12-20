import SwiftUI

struct ProfileView: View {
    @Environment(SessionManager.self) private var session
    @State private var signingOut = false

    private var displayName: String {
        if let n = session.profile?.displayName, !n.isEmpty { return n }
        return session.session?.email.split(separator: "@").first.map(String.init) ?? "Creator"
    }

    var body: some View {
        ZStack {
            Theme.canvas.ignoresSafeArea()
            ScrollView {
                VStack(spacing: 20) {
                    header
                    if let err = session.profileError {
                        MessageBanner(text: err)
                        SecondaryButton(title: "Try again") { Task { await session.loadProfile() } }
                    }
                    card(title: "Account") {
                        row("Email", session.session?.email ?? "—")
                        row("Email status", "Verified")
                        row("Member since", memberSince)
                    }
                    card(title: "Credits") {
                        row("Available", session.wallet.map { "\($0.availableCredits)" } ?? "—")
                        row("Reserved", session.wallet.map { "\($0.reservedCredits)" } ?? "—")
                    }
                    SecondaryButton(title: "Sign Out", isEnabled: !signingOut) {
                        signingOut = true
                        Task { await session.signOut() }
                    }
                }
                .padding(Theme.screenPadding)
                .frame(maxWidth: 560)
                .frame(maxWidth: .infinity)
            }
            .refreshable { await session.loadProfile() }
            if session.isLoadingProfile && session.profile == nil { ProgressView().tint(Theme.accent) }
        }
    }

    private var header: some View {
        VStack(spacing: 12) {
            Text(String(displayName.prefix(1)).uppercased())
                .font(.system(size: 34, weight: .bold)).foregroundStyle(Theme.canvas)
                .frame(width: 84, height: 84).background(Theme.accent, in: Circle())
            Text(displayName).font(.system(size: 26, weight: .bold)).foregroundStyle(Theme.textPrimary)
            Text("Creative Movie Studio").font(.system(size: 15)).foregroundStyle(Theme.textSecondary)
        }
        .padding(.top, 24)
    }

    private func card<C: View>(title: String, @ViewBuilder content: () -> C) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(title.uppercased()).font(.system(size: 12, weight: .semibold)).tracking(0.8)
                .foregroundStyle(Theme.textSecondary).padding(.bottom, 8)
            VStack(spacing: 0) { content() }
                .background(Theme.surface, in: RoundedRectangle(cornerRadius: Theme.cornerRadius, style: .continuous))
        }
    }

    private func row(_ label: String, _ value: String) -> some View {
        ViewThatFits(in: .horizontal) {
            HStack {
                Text(label).foregroundStyle(Theme.textSecondary)
                Spacer(minLength: 12)
                Text(value).foregroundStyle(Theme.textPrimary).lineLimit(1)
            }
            VStack(alignment: .leading, spacing: 4) {
                Text(label).font(.system(size: 13)).foregroundStyle(Theme.textSecondary)
                Text(value).foregroundStyle(Theme.textPrimary)
                    .lineLimit(2).truncationMode(.middle).minimumScaleFactor(0.8)
                    .textSelection(.enabled)
            }
            .padding(.vertical, 8)
        }
        .font(.system(size: 17))
        .padding(.horizontal, 16).frame(minHeight: 50)
        .accessibilityElement(children: .combine)
    }

    private var memberSince: String {
        guard let raw = session.profile?.createdAt, raw.count >= 10 else { return "—" }
        let f = DateFormatter(); f.dateFormat = "yyyy-MM-dd"; f.locale = Locale(identifier: "en_US_POSIX")
        guard let d = f.date(from: String(raw.prefix(10))) else { return "—" }
        return d.formatted(.dateTime.month(.wide).year())
    }
}
