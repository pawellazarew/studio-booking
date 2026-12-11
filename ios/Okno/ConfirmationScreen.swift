import SwiftUI

struct ConfirmationScreen: View {
    let booking: Booking
    let done: () -> Void

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Image(systemName: "checkmark")
                    .font(.title.weight(.semibold))
                    .foregroundStyle(OknoStyle.accent)
                    .frame(width: 66, height: 66)
                    .background(OknoStyle.muted, in: .rect(cornerRadius: 20))
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 7) {
                    Text("Запись сохранена")
                        .font(.largeTitle.bold())
                        .accessibilityAddTraits(.isHeader)
                    Text("Демозапись доступна только на этом устройстве.")
                        .font(.subheadline)
                        .foregroundStyle(OknoStyle.secondary)
                }
                VStack(alignment: .leading, spacing: 12) {
                    Text(booking.service.name)
                        .font(.title2.bold())
                    Divider().overlay(OknoStyle.line)
                    Label("\(Schedule.format(booking.day, as: "d MMMM")) в \(booking.time)", systemImage: "calendar")
                    Label("\(booking.service.minutes) мин · \(booking.service.formattedPrice)", systemImage: "clock")
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(20)
                .background(OknoStyle.surface, in: .rect(cornerRadius: 20))
                PrimaryAction(title: "К списку услуг", action: done)
            }
            .padding(.horizontal, 22)
            .padding(.vertical, 16)
        }
        .foregroundStyle(OknoStyle.ink)
        .background(OknoStyle.background.ignoresSafeArea())
        .navigationBarTitleDisplayMode(.inline)
    }
}
