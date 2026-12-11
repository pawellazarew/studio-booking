import SwiftUI

struct ServicesScreen: View {
    let lastBooking: Booking?
    let select: (Service) -> Void
    let openBooking: (Booking) -> Void

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                hero
                if let lastBooking {
                    Button { openBooking(lastBooking) } label: {
                        Label("Открыть мою запись", systemImage: "calendar.badge.checkmark")
                            .font(.headline)
                            .foregroundStyle(OknoStyle.accent)
                            .frame(maxWidth: .infinity, minHeight: 48, alignment: .leading)
                            .padding(.horizontal, 16)
                            .background(OknoStyle.muted, in: .rect(cornerRadius: 16))
                    }
                    .buttonStyle(.plain)
                }
                VStack(alignment: .leading, spacing: 12) {
                    Text("Выберите услугу")
                        .font(.title2.bold())
                        .accessibilityAddTraits(.isHeader)
                    ForEach(Service.allCases) { service in
                        ServiceRow(service: service) { select(service) }
                    }
                }
                Label("Демозапись · данные хранятся на устройстве", systemImage: "info.circle")
                    .font(.footnote)
                    .foregroundStyle(OknoStyle.secondary)
            }
            .padding(.horizontal, 22)
            .padding(.vertical, 16)
        }
        .foregroundStyle(OknoStyle.ink)
        .background(OknoStyle.background.ignoresSafeArea())
    }

    private var hero: some View {
        VStack(alignment: .leading, spacing: 14) {
            Image(systemName: "calendar")
                .font(.title2.weight(.semibold))
                .foregroundStyle(OknoStyle.accent)
                .frame(width: 50, height: 50)
                .background(OknoStyle.surface, in: .rect(cornerRadius: 14))
                .accessibilityHidden(true)
            Text("Окно")
                .font(.largeTitle.bold())
                .accessibilityAddTraits(.isHeader)
            Text("Запись в студию маникюра")
                .font(.body)
                .foregroundStyle(OknoStyle.secondary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(22)
        .background(alignment: .trailing) {
            GeometryReader { geometry in
                VStack(spacing: 7) {
                    ForEach(0..<4) { row in
                        HStack(spacing: 7) {
                            ForEach(0..<4) { col in
                                RoundedRectangle(cornerRadius: 5)
                                    .fill(OknoStyle.accent.opacity(row == 1 && col == 2 ? 0.26 : 0.08))
                                    .frame(width: 18, height: 18)
                            }
                        }
                    }
                }
                .rotationEffect(.degrees(-11))
                .position(x: geometry.size.width - 68, y: 62)
            }
            .clipped()
            .accessibilityHidden(true)
        }
        .background(OknoStyle.muted, in: .rect(cornerRadius: 24))
    }
}

private struct ServiceRow: View {
    let service: Service
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(alignment: .center, spacing: 12) {
                Image(systemName: service.symbol)
                    .font(.title3)
                    .foregroundStyle(OknoStyle.accent)
                    .frame(width: 46, height: 46)
                    .background(OknoStyle.muted, in: .rect(cornerRadius: 12))
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 4) {
                    Text(service.name)
                        .font(.headline)
                        .foregroundStyle(OknoStyle.ink)
                    Text(service.detail)
                        .font(.subheadline)
                        .foregroundStyle(OknoStyle.secondary)
                    Text("\(service.minutes) мин · \(service.formattedPrice)")
                        .font(.subheadline.weight(.semibold))
                        .foregroundStyle(OknoStyle.accent)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                Image(systemName: "chevron.right")
                    .font(.footnote.weight(.semibold))
                    .foregroundStyle(OknoStyle.accent)
                    .accessibilityHidden(true)
            }
            .padding(14)
            .background(OknoStyle.surface, in: .rect(cornerRadius: 18))
            .overlay {
                RoundedRectangle(cornerRadius: 18)
                    .strokeBorder(OknoStyle.line)
            }
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .combine)
    }
}
