package com.example.data

import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class IndonesianCity(
    val id: String,
    val name: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Double,
    val timezoneLabel: String,
)

data class PrayerTimeEntry(
    val key: String,
    val label: String,
    val timeFormatted: String,
    val minutesFromMidnight: Int,
    val isFardhu: Boolean,
)

data class NextPrayerInfo(
    val label: String,
    val timeFormatted: String,
    val countdownText: String,
)

data class DailyPrayerSchedule(
    val city: IndonesianCity,
    val entries: List<PrayerTimeEntry>,
    val nextPrayer: NextPrayerInfo,
    val hijriDateLabel: String,
    val gregorianDateLabel: String,
)

object PrayerTimeCalculator {
    val cities: List<IndonesianCity> = listOf(
        IndonesianCity("jakarta", "Jakarta", "DKI Jakarta", -6.2088, 106.8456, 7.0, "WIB"),
        IndonesianCity("bandung", "Bandung", "Jawa Barat", -6.9175, 107.6191, 7.0, "WIB"),
        IndonesianCity("surabaya", "Surabaya", "Jawa Timur", -7.2575, 112.7521, 7.0, "WIB"),
        IndonesianCity("yogyakarta", "Yogyakarta", "DI Yogyakarta", -7.7956, 110.3695, 7.0, "WIB"),
        IndonesianCity("semarang", "Semarang", "Jawa Tengah", -6.9667, 110.4167, 7.0, "WIB"),
        IndonesianCity("medan", "Medan", "Sumatera Utara", 3.5952, 98.6722, 7.0, "WIB"),
        IndonesianCity("palembang", "Palembang", "Sumatera Selatan", -2.9761, 104.7754, 7.0, "WIB"),
        IndonesianCity("padang", "Padang", "Sumatera Barat", -0.9471, 100.4172, 7.0, "WIB"),
        IndonesianCity("makassar", "Makassar", "Sulawesi Selatan", -5.1477, 119.4327, 8.0, "WITA"),
        IndonesianCity("denpasar", "Denpasar", "Bali", -8.6705, 115.2126, 8.0, "WITA"),
        IndonesianCity("balikpapan", "Balikpapan", "Kalimantan Timur", -1.2379, 116.8529, 8.0, "WITA"),
        IndonesianCity("jayapura", "Jayapura", "Papua", -2.5337, 140.7181, 9.0, "WIT"),
    )

    fun cityById(id: String): IndonesianCity =
        cities.firstOrNull { it.id == id } ?: cities.first()

    /**
     * Astronomical solar calculation aligned with Kemenag RI standard:
     * Fajr angle 20°, Isha angle 18°, Ashar Shafi'i (shadow factor 1), +2 min ikhtiyati.
     */
    fun calculateSchedule(
        city: IndonesianCity,
        calendar: Calendar = Calendar.getInstance(),
    ): DailyPrayerSchedule {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (declinationDeg, eqtHours) = sunPosition(jd)

        val dhuhr = fixHour(12.0 + city.utcOffsetHours - city.longitude / 15.0 - eqtHours)
        val fajr = dhuhr - hourAngle(city.latitude, declinationDeg, 20.0)
        val sunrise = dhuhr - hourAngle(city.latitude, declinationDeg, 0.833)
        val ashar = dhuhr + asharHourAngle(city.latitude, declinationDeg, 1.0)
        val maghrib = dhuhr + hourAngle(city.latitude, declinationDeg, 0.833)
        val isha = dhuhr + hourAngle(city.latitude, declinationDeg, 18.0)

        // +2 minutes safety margin (ikhtiyati) standard in Indonesia
        val ikhtiyat = 2.0 / 60.0
        val entries = listOf(
            buildEntry("subuh", "Subuh", fajr + ikhtiyat, true),
            buildEntry("syuruq", "Syuruq", sunrise, false),
            buildEntry("dzuhur", "Dzuhur", dhuhr + ikhtiyat, true),
            buildEntry("ashar", "Ashar", ashar + ikhtiyat, true),
            buildEntry("maghrib", "Maghrib", maghrib + ikhtiyat, true),
            buildEntry("isya", "Isya", isha + ikhtiyat, true),
        )

        val nowMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        val upcoming = entries.firstOrNull { it.isFardhu && it.minutesFromMidnight > nowMinutes }
        val nextPrayer = if (upcoming != null) {
            val diff = upcoming.minutesFromMidnight - nowMinutes
            NextPrayerInfo(upcoming.label, upcoming.timeFormatted, formatCountdown(diff))
        } else {
            val subuh = entries.first()
            val diff = (24 * 60 - nowMinutes) + subuh.minutesFromMidnight
            NextPrayerInfo(subuh.label, subuh.timeFormatted, formatCountdown(diff))
        }

        return DailyPrayerSchedule(
            city = city,
            entries = entries,
            nextPrayer = nextPrayer,
            hijriDateLabel = formatHijriDate(year, month, day),
            gregorianDateLabel = formatIndonesianDate(calendar),
        )
    }

    private fun buildEntry(key: String, label: String, hourDecimal: Double, isFardhu: Boolean): PrayerTimeEntry {
        val totalMinutes = ((fixHour(hourDecimal) * 60.0) + 0.5).toInt() % (24 * 60)
        val hh = totalMinutes / 60
        val mm = totalMinutes % 60
        return PrayerTimeEntry(
            key = key,
            label = label,
            timeFormatted = String.format(Locale.US, "%02d:%02d", hh, mm),
            minutesFromMidnight = totalMinutes,
            isFardhu = isFardhu,
        )
    }

    private fun formatCountdown(diffMinutes: Int): String {
        val h = diffMinutes / 60
        val m = diffMinutes % 60
        return when {
            h > 0 && m > 0 -> "$h jam $m menit lagi"
            h > 0 -> "$h jam lagi"
            m > 0 -> "$m menit lagi"
            else -> "Sekarang"
        }
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        return decl to eqt
    }

    private fun hourAngle(latitudeDeg: Double, declinationDeg: Double, depressionDeg: Double): Double {
        val lat = degToRad(latitudeDeg)
        val dec = degToRad(declinationDeg)
        val cosH = (-sin(degToRad(depressionDeg)) - sin(lat) * sin(dec)) / (cos(lat) * cos(dec))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return radToDeg(acos(clamped)) / 15.0
    }

    private fun asharHourAngle(latitudeDeg: Double, declinationDeg: Double, shadowFactor: Double): Double {
        val angle = radToDeg(atan(1.0 / (shadowFactor + tan(degToRad(kotlin.math.abs(latitudeDeg - declinationDeg))))))
        val lat = degToRad(latitudeDeg)
        val dec = degToRad(declinationDeg)
        val cosH = (sin(degToRad(angle)) - sin(lat) * sin(dec)) / (cos(lat) * cos(dec))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return radToDeg(acos(clamped)) / 15.0
    }

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun fixAngle(a: Double): Double = (a - 360.0 * floor(a / 360.0))
    private fun fixHour(h: Double): Double = (h - 24.0 * floor(h / 24.0))

    fun formatDateKey(calendar: Calendar = Calendar.getInstance()): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun formatIndonesianDate(calendar: Calendar): String {
        val days = arrayOf("", "Ahad", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
        val months = arrayOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val dayName = days[calendar.get(Calendar.DAY_OF_WEEK)]
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = months[calendar.get(Calendar.MONTH)]
        val year = calendar.get(Calendar.YEAR)
        return "$dayName, $day $month $year"
    }

    private fun formatHijriDate(year: Int, month: Int, day: Int): String {
        // Tabular Islamic calendar approximation (Kuwaiti algorithm)
        val jd = julianDate(year, month, day).toInt() + 1
        val l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        val l2 = l - 10631 * n + 354
        val j = ((10985 - l2) / 5316) * ((50 * l2) / 17719) + (l2 / 5670) * ((43 * l2) / 15238)
        val l3 = l2 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hMonth = (24 * l3) / 709
        val hDay = l3 - (709 * hMonth) / 24
        val hYear = 30 * n + j - 30
        val months = arrayOf(
            "", "Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir",
            "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
            "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
        )
        val monthLabel = months.getOrElse(hMonth) { "Muharram" }
        return "$hDay $monthLabel $hYear H"
    }
}
