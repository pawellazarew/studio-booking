import Foundation

enum Service: String, CaseIterable, Identifiable, Codable {
    case manicure, pedicure, design

    var id: String { rawValue }

    var name: String {
        switch self {
        case .manicure: "Маникюр"
        case .pedicure: "Педикюр"
        case .design: "Нейл-арт"
        }
    }

    var detail: String {
        switch self {
        case .manicure: "Форма, уход и покрытие"
        case .pedicure: "Уход за стопами и ногтями"
        case .design: "Рисунок и акценты на ногтях"
        }
    }

    var symbol: String {
        switch self {
        case .manicure: "hand.raised"
        case .pedicure: "sparkle"
        case .design: "paintbrush.pointed"
        }
    }

    var minutes: Int {
        switch self {
        case .manicure: 60
        case .pedicure: 75
        case .design: 45
        }
    }

    var price: Int {
        switch self {
        case .manicure: 1800
        case .pedicure: 2400
        case .design: 1500
        }
    }

    var formattedPrice: String {
        price.formatted(.number.locale(Locale(identifier: "ru_RU"))) + " ₽"
    }

    func times(for day: Date) -> [String] {
        switch Calendar.current.component(.weekday, from: day) {
        case 1: []
        case 3, 5: ["11:30", "13:00", "16:00", "17:30"]
        default: ["10:00", "11:30", "13:00", "14:30", "16:00", "17:30"]
        }
    }
}

struct Booking: Codable, Hashable {
    let service: Service
    let day: Date
    let time: String
}

enum Schedule {
    static func upcoming(from date: Date = .now) -> [Date] {
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: date)
        return (1...7).compactMap { calendar.date(byAdding: .day, value: $0, to: today) }
    }

    static func format(_ day: Date, as template: String) -> String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "ru_RU")
        formatter.setLocalizedDateFormatFromTemplate(template)
        return formatter.string(from: day)
    }

    static func nearestAvailable(after day: Date, for service: Service) -> Date? {
        Calendar.current.date(byAdding: .day, value: 1, to: day).flatMap { next in
            service.times(for: next).isEmpty ? nil : next
        }
    }
}
