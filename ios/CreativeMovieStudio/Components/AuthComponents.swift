import SwiftUI

/// Auth screen frame. `footer` (messages and the main action) is pinned above the keyboard so it is never covered.
struct AuthScaffold<Content: View, Footer: View>: View {
    let title: String
    let subtitle: String
    @ViewBuilder var footer: Footer
    @ViewBuilder var content: Content

    init(title: String, subtitle: String,
         @ViewBuilder footer: () -> Footer,
         @ViewBuilder content: () -> Content) {
        self.title = title
        self.subtitle = subtitle
        self.footer = footer()
        self.content = content()
    }

    var body: some View {
        ZStack {
            Theme.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    Text(title)
                        .font(.system(size: 30, weight: .bold)).tracking(-0.6)
                        .foregroundStyle(Theme.textPrimary)
                    Text(subtitle)
                        .font(.system(size: 17)).foregroundStyle(Theme.textSecondary)
                        .padding(.bottom, 8)
                    content
                }
                .padding(Theme.screenPadding)
                .frame(maxWidth: 560)
                .frame(maxWidth: .infinity)
            }
            .scrollDismissesKeyboard(.interactively)
        }
        .safeAreaInset(edge: .bottom, spacing: 0) {
            if Footer.self != EmptyView.self {
                VStack(spacing: 12) { footer }
                    .padding(.horizontal, Theme.screenPadding)
                    .padding(.top, 12).padding(.bottom, 12)
                    .frame(maxWidth: 560)
                    .frame(maxWidth: .infinity)
                    .background(Theme.canvas.opacity(0.96))
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbarColorScheme(.dark, for: .navigationBar)
    }
}

extension AuthScaffold where Footer == EmptyView {
    init(title: String, subtitle: String, @ViewBuilder content: () -> Content) {
        self.init(title: title, subtitle: subtitle, footer: { EmptyView() }, content: content)
    }
}

struct AuthField: View {
    let label: String
    @Binding var text: String
    var isSecure = false
    var keyboard: UIKeyboardType = .default
    var contentType: UITextContentType? = nil
    var capitalize = false
    @State private var reveal = false

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label).font(.system(size: 13, weight: .medium)).foregroundStyle(Theme.textSecondary)
            HStack {
                Group {
                    if isSecure && !reveal { SecureField("", text: $text) } else { TextField("", text: $text) }
                }
                .textContentType(contentType)
                .keyboardType(keyboard)
                .textInputAutocapitalization(capitalize ? .words : .never)
                .autocorrectionDisabled()
                .foregroundStyle(Theme.textPrimary)
                .tint(Theme.accent)
                if isSecure {
                    Button { reveal.toggle() } label: {
                        Image(systemName: reveal ? "eye.slash" : "eye").foregroundStyle(Theme.textSecondary)
                    }
                    .accessibilityLabel(reveal ? "Hide password" : "Show password")
                }
            }
            .font(.system(size: 17))
            .padding(.horizontal, 14)
            .frame(minHeight: 52)
            .background(Theme.surface, in: RoundedRectangle(cornerRadius: Theme.cornerRadius, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: Theme.cornerRadius, style: .continuous)
                .stroke(Theme.textSecondary.opacity(0.25), lineWidth: 1))
        }
    }
}

struct MessageBanner: View {
    enum Tone { case error, info }
    let text: String
    var tone: Tone = .error

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            Image(systemName: tone == .error ? "exclamationmark.circle.fill" : "checkmark.circle.fill")
            Text(text).font(.system(size: 15))
        }
        .foregroundStyle(tone == .error ? Color(red: 1, green: 0.55, blue: 0.5) : Theme.accent)
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Theme.surface, in: RoundedRectangle(cornerRadius: Theme.cornerRadius, style: .continuous))
        .accessibilityElement(children: .combine)
    }
}
