package io.github.pawellazarew.okno

import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Russian = Locale.forLanguageTag("ru-RU")

enum class Service(val title: String, val detail: String, val minutes: Int, val price: Int) {
    Manicure("Маникюр", "Форма, уход и покрытие", 60, 1800),
    Pedicure("Педикюр", "Уход за стопами и ногтями", 75, 2400),
    Design("Нейл-арт", "Рисунок и акценты на ногтях", 45, 1500);

    val formattedPrice: String
        get() = NumberFormat.getIntegerInstance(Russian).format(price) + " ₽"

    fun times(day: LocalDate): List<String> = when (day.dayOfWeek) {
        DayOfWeek.SUNDAY -> emptyList()
        DayOfWeek.TUESDAY, DayOfWeek.THURSDAY -> listOf("11:30", "13:00", "16:00", "17:30")
        else -> listOf("10:00", "11:30", "13:00", "14:30", "16:00", "17:30")
    }
}

data class Booking(val service: Service, val day: LocalDate, val time: String) {
    fun encode(): String = "${service.name}|${day}|${time}"

    companion object {
        fun decode(encoded: String?): Booking? {
            val parts = encoded?.split('|') ?: return null
            return runCatching {
                val (serviceName, date, time) = parts
                val service = Service.valueOf(serviceName)
                val day = LocalDate.parse(date)
                Booking(service, day, time).takeIf { time in service.times(day) }
            }.getOrNull()
        }
    }
}

fun upcomingDays(today: LocalDate = LocalDate.now()): List<LocalDate> =
    (1L..7L).map(today::plusDays)

fun LocalDate.formatted(pattern: String): String =
    format(DateTimeFormatter.ofPattern(pattern, Russian))

fun String.capitalizeRussian(): String = replaceFirstChar { it.titlecase(Russian) }
