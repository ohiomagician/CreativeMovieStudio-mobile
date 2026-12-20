import SwiftUI

/// Warm projector beam through dark haze. Mirrors ProjectorBeam.kt.
struct ProjectorBeam: View {
    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height
            ZStack {
                Path { p in
                    p.move(to: CGPoint(x: w * 0.12, y: 0))
                    p.addLine(to: CGPoint(x: w * 0.30, y: 0))
                    p.addLine(to: CGPoint(x: w * 1.05, y: h))
                    p.addLine(to: CGPoint(x: w * 0.25, y: h))
                    p.closeSubpath()
                }
                .fill(LinearGradient(colors: [Theme.accent.opacity(0.55), Theme.accent.opacity(0.10), .clear],
                                     startPoint: .top, endPoint: .bottom))
                .blur(radius: 18)

                ForEach(0..<14, id: \.self) { i in
                    let f = Double(i) / 14
                    Circle()
                        .fill(Theme.textPrimary.opacity(0.10 + 0.25 * ((f * 7).truncatingRemainder(dividingBy: 1))))
                        .frame(width: 2 + CGFloat(i % 3), height: 2 + CGFloat(i % 3))
                        .position(x: w * (0.3 + 0.55 * ((f * 5.3).truncatingRemainder(dividingBy: 1))),
                                  y: h * (0.12 + 0.75 * f))
                }
            }
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }
}
