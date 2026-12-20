import SwiftUI

/// Brand tokens. Mirrors android/.../ui/theme/Theme.kt (same hex values).
enum Theme {
    static let canvas = Color(red: 0x0E / 255, green: 0x0D / 255, blue: 0x0C / 255)     // #0E0D0C
    static let surface = Color(red: 0x1A / 255, green: 0x18 / 255, blue: 0x16 / 255)    // #1A1816
    static let textPrimary = Color(red: 0xF3 / 255, green: 0xEE / 255, blue: 0xE6 / 255) // #F3EEE6
    static let textSecondary = Color(red: 0x9A / 255, green: 0x91 / 255, blue: 0x87 / 255) // #9A9187
    static let accent = Color(red: 0xE8 / 255, green: 0xA3 / 255, blue: 0x3D / 255)     // #E8A33D

    static let cornerRadius: CGFloat = 14
    static let screenPadding: CGFloat = 24
}
