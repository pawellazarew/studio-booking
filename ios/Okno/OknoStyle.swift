import SwiftUI
import UIKit

enum OknoStyle {
    static let background = color(0xF3F4FF, 0x191829)
    static let surface = color(0xFFFFFF, 0x252337)
    static let ink = color(0x26243B, 0xF2EFFC)
    static let secondary = color(0x595670, 0xC4BDDB)
    static let accent = color(0x4F41BA, 0xBFB1FF)
    static let onAccent = color(0xFFFFFF, 0x221952)
    static let muted = color(0xE8E4FA, 0x373052)
    static let line = color(0xD5D0EA, 0x524968)

    private static func color(_ light: UInt32, _ dark: UInt32) -> Color {
        Color(uiColor: UIColor { traits in
            let hex = traits.userInterfaceStyle == .dark ? dark : light
            return UIColor(
                red: Double((hex >> 16) & 255) / 255,
                green: Double((hex >> 8) & 255) / 255,
                blue: Double(hex & 255) / 255,
                alpha: 1
            )
        })
    }
}

struct PrimaryAction: View {
    let title: String
    var enabled = true
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .font(.headline)
                .foregroundStyle(enabled ? OknoStyle.onAccent : OknoStyle.secondary)
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity, minHeight: 52)
                .padding(.horizontal, 12)
                .background(enabled ? OknoStyle.accent : OknoStyle.muted, in: .rect(cornerRadius: 16))
        }
        .buttonStyle(.plain)
        .disabled(!enabled)
    }
}
