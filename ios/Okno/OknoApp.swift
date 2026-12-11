import SwiftUI

@main
struct OknoApp: App {
    var body: some Scene {
        WindowGroup {
            BookingFlow()
        }
    }
}

private enum Route: Hashable {
    case schedule
    case confirmation(Booking)
}

struct BookingFlow: View {
    @AppStorage("lastBooking") private var lastBookingData = Data()
    @State private var path: [Route] = []
    @State private var service = Service.manicure
    @State private var day: Date?
    @State private var time: String?

    private var lastBooking: Booking? {
        try? JSONDecoder().decode(Booking.self, from: lastBookingData)
    }

    var body: some View {
        NavigationStack(path: $path) {
            ServicesScreen(lastBooking: lastBooking, select: choose, openBooking: { path.append(.confirmation($0)) })
                .navigationBarTitleDisplayMode(.inline)
                .navigationDestination(for: Route.self) { route in
                    switch route {
                    case .schedule:
                        ScheduleScreen(
                            service: service,
                            days: availableDays,
                            day: day ?? availableDays[0],
                            selectDay: { selectDay($0) },
                            time: $time,
                            confirm: confirm
                        )
                    case .confirmation(let booking):
                        ConfirmationScreen(booking: booking) { path.removeAll() }
                    }
                }
        }
        .tint(OknoStyle.accent)
    }

    private var availableDays: [Date] {
        let days = Schedule.upcoming()
        guard let day, let last = days.last, day > last else { return days }
        return days + [day]
    }

    private func choose(_ chosen: Service) {
        let upcoming = Schedule.upcoming()
        if chosen != service || day.map({ $0 < upcoming[0] }) != false {
            service = chosen
            day = upcoming.first { !chosen.times(for: $0).isEmpty }
            time = nil
        }
        path.append(.schedule)
    }

    private func selectDay(_ newDay: Date) {
        guard day != newDay else { return }
        day = newDay
        time = nil
    }

    private func confirm() {
        guard let day, let slot = time, service.times(for: day).contains(slot) else { return }
        let booking = Booking(service: service, day: day, time: slot)
        guard let data = try? JSONEncoder().encode(booking) else { return }
        lastBookingData = data
        time = nil
        path = [.confirmation(booking)]
    }
}
