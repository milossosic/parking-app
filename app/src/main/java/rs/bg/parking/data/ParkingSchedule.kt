package rs.bg.parking.data

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Belgrade Parking Servis paid hours (Europe/Belgrade).
 *
 * Source: parking-servis.co.rs — zonski sistem:
 * - Ljubičasta / crvena / bela: Mon–Sat 07–22, Sun 07–14
 * - Žuta / zelena: Mon–Fri 07–21, Sat 07–14 (Sun free)
 * - Plava: Mon–Fri 08–21, Sat 08–14 (Sun free)
 */
object ParkingSchedule {
    private val belgrade = ZoneId.of("Europe/Belgrade")
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

    data class Status(
        val isCharged: Boolean,
        val summary: String,
        val scheduleHint: String,
    )

    fun status(zone: ParkingZone, now: LocalDateTime = LocalDateTime.now(belgrade)): Status {
        val window = paidWindow(zone, now.dayOfWeek)
        val scheduleHint = scheduleDescription(zone)
        if (window == null) {
            return Status(
                isCharged = false,
                summary = "Sada se ne naplaćuje (${dayLabel(now.dayOfWeek)}).",
                scheduleHint = scheduleHint,
            )
        }
        val t = now.toLocalTime()
        val charged = !t.isBefore(window.start) && t.isBefore(window.end)
        return if (charged) {
            Status(
                isCharged = true,
                summary = "Naplaćuje se do ${window.end.format(timeFmt)}.",
                scheduleHint = scheduleHint,
            )
        } else {
            Status(
                isCharged = false,
                summary = "Sada se ne naplaćuje (van ${window.start.format(timeFmt)}–${window.end.format(timeFmt)}).",
                scheduleHint = scheduleHint,
            )
        }
    }

    private data class Window(val start: LocalTime, val end: LocalTime)

    private fun paidWindow(zone: ParkingZone, day: DayOfWeek): Window? = when (zone) {
        ParkingZone.PURPLE, ParkingZone.RED, ParkingZone.WHITE -> when (day) {
            DayOfWeek.SUNDAY -> Window(LocalTime.of(7, 0), LocalTime.of(14, 0))
            else -> Window(LocalTime.of(7, 0), LocalTime.of(22, 0)) // Mon–Sat
        }
        ParkingZone.YELLOW, ParkingZone.GREEN -> when (day) {
            DayOfWeek.SATURDAY -> Window(LocalTime.of(7, 0), LocalTime.of(14, 0))
            DayOfWeek.SUNDAY -> null
            else -> Window(LocalTime.of(7, 0), LocalTime.of(21, 0)) // Mon–Fri
        }
        ParkingZone.BLUE_HOUR, ParkingZone.BLUE_DAY -> when (day) {
            DayOfWeek.SATURDAY -> Window(LocalTime.of(8, 0), LocalTime.of(14, 0))
            DayOfWeek.SUNDAY -> null
            else -> Window(LocalTime.of(8, 0), LocalTime.of(21, 0)) // Mon–Fri
        }
    }

    fun scheduleHint(zone: ParkingZone): String = scheduleDescription(zone)

    private fun scheduleDescription(zone: ParkingZone): String = when (zone) {
        ParkingZone.PURPLE, ParkingZone.RED, ParkingZone.WHITE ->
            "Ponedeljak–subota 07–22, nedelja 07–14"
        ParkingZone.YELLOW, ParkingZone.GREEN ->
            "Ponedeljak–petak 07–21, subota 07–14, nedelja besplatno"
        ParkingZone.BLUE_HOUR, ParkingZone.BLUE_DAY ->
            "Ponedeljak–petak 08–21, subota 08–14, nedelja besplatno"
    }

    private fun dayLabel(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "ponedeljak"
        DayOfWeek.TUESDAY -> "utorak"
        DayOfWeek.WEDNESDAY -> "sreda"
        DayOfWeek.THURSDAY -> "četvrtak"
        DayOfWeek.FRIDAY -> "petak"
        DayOfWeek.SATURDAY -> "subota"
        DayOfWeek.SUNDAY -> "nedelja"
    }
}
