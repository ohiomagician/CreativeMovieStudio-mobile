import SwiftUI

/// Amber clapperboard monogram. Mirrors BrandMark.kt.
struct BrandMark: View {
    var body: some View {
        Image(systemName: "movieclapper.fill")
            .font(.system(size: 30, weight: .semibold))
            .foregroundStyle(Theme.canvas)
            .frame(width: 64, height: 64)
            .background(Theme.accent, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
            .accessibilityHidden(true)
    }
}
