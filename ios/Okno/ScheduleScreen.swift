import SwiftUI

struct ScheduleScreen: View {
    @Environment(\.dynamicTypeSize) private var textSize

    let service: Service
    let days: [Date]
    let day: Date
    let selectDay: (Date) -> Void
    @Binding var time: String?
    let confirm: () -> Void

    private var times: [String] { service.times(for: day) }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                VStack(alignment: .leading, spacing: 7) {
                    Text(service.name)
                        .font(.subheadline.weight(.semibold))
                        .foregroundStyle(OknoStyle.accent)
                    Text("Дата и время")
                        .font(.largeTitle.bold())
                        .accessibilityAddTraits(.isHeader)
                    Text(Schedule.format(day, as: "MMMM yyyy").capitalized)
                        .font(.subheadline)
                        .foregroundStyle(OknoStyle.secondary)
                }

                dates

                VStack(alignment: .leading, spacing: 12) {
                    Text("Свободное время")
                        .font(.title2.bold())
                        .accessibilityAddTraits(.isHeader)
                    if times.isEmpty {
                        unavailable
                    } else {
                        slotGrid
                    }
                }

                if textSize.isAccessibilitySize {
                    summary
                    PrimaryAction(title: "Подтвердить", enabled: time != nil, action: confirm)
                }
            }
            .padding(.horizontal, 22)
            .padding(.vertical, 16)
        }
        .safeAreaInset(edge: .bottom, spacing: 0) {
            if !textSize.isAccessibilitySize {
                VStack(alignment: .leading, spacing: 12) {
                    summary
                    PrimaryAction(title: "Подтвердить", enabled: time != nil, action: confirm)
                }
                .padding(.horizontal, 22)
                .padding(.vertical, 12)
                .background(OknoStyle.background)
            }
        }
        .foregroundStyle(OknoStyle.ink)
        .background(OknoStyle.background.ignoresSafeArea())
        .navigationBarTitleDisplayMode(.inline)
    }

    private var dates: some View {
        ScrollViewReader { reader in
            ScrollView(.horizontal) {
                HStack(spacing: 7) {
                    ForEach(days, id: \.self) { date in
                        let selected = day == date
                        Button { selectDay(date) } label: {
                            VStack(spacing: 4) {
                                Text(Schedule.format(date, as: "EEE").capitalized)
                                    .font(.caption.weight(.medium))
                                Text(Schedule.format(date, as: "d"))
                                    .font(.title3.weight(.semibold).monospacedDigit())
                            }
                            .foregroundStyle(selected ? OknoStyle.onAccent : OknoStyle.ink)
                            .padding(.horizontal, 5)
                            .frame(minWidth: 44, minHeight: 66)
                            .background(selected ? OknoStyle.accent : OknoStyle.surface, in: .rect(cornerRadius: 14))
                            .overlay {
                                RoundedRectangle(cornerRadius: 14)
                                    .strokeBorder(selected ? .clear : OknoStyle.line)
                            }
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(Schedule.format(date, as: "EEEE d MMMM"))
                        .accessibilityAddTraits(selected ? .isSelected : [])
                        .id(date)
                    }
                }
            }
            .scrollIndicators(.hidden)
            .onChange(of: day) { _, selected in reader.scrollTo(selected, anchor: .center) }
        }
    }

    private var slotGrid: some View {
        LazyVGrid(
            columns: Array(repeating: GridItem(.flexible(), spacing: 9), count: textSize.isAccessibilitySize ? 2 : 3),
            spacing: 9
        ) {
            ForEach(times, id: \.self) { slot in
                let selected = time == slot
                Button { time = slot } label: {
                    HStack(spacing: 4) {
                        Text(slot).monospacedDigit()
                        if selected {
                            Image(systemName: "checkmark")
                                .font(.caption.weight(.bold))
                                .accessibilityHidden(true)
                        }
                    }
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(selected ? OknoStyle.accent : OknoStyle.ink)
                    .padding(.horizontal, 4)
                    .frame(maxWidth: .infinity, minHeight: 49)
                    .background(selected ? OknoStyle.muted : OknoStyle.surface, in: .rect(cornerRadius: 12))
                    .overlay {
                        RoundedRectangle(cornerRadius: 12)
                            .strokeBorder(selected ? OknoStyle.accent : OknoStyle.line, lineWidth: selected ? 2 : 1)
                    }
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(selected ? .isSelected : [])
            }
        }
    }

    private var unavailable: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("В этот день нет свободного времени")
                .font(.headline)
            if let next = Schedule.nearestAvailable(after: day, for: service) {
                Button("Ближайшая дата · \(Schedule.format(next, as: "d MMMM"))") { selectDay(next) }
                    .font(.subheadline.weight(.semibold))
                    .frame(minHeight: 44)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(OknoStyle.surface, in: .rect(cornerRadius: 16))
    }

    private var summary: some View {
        VStack(alignment: .leading, spacing: 3) {
            Text("\(service.name) · \(service.formattedPrice)")
                .font(.subheadline.weight(.semibold))
            if let time {
                Text("\(Schedule.format(day, as: "d MMMM")) в \(time) · \(service.minutes) мин")
                    .font(.footnote)
                    .foregroundStyle(OknoStyle.secondary)
            }
        }
        .accessibilityElement(children: .combine)
    }
}
