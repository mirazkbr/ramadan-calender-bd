package com.example.core.data

import com.example.core.config.AppVersionRegistry
import com.example.core.solar.AsrMethod
import com.example.core.solar.CalculationStandard
import com.example.core.solar.DailySolarTimes
import com.example.core.solar.SolarCalculator
import java.util.Calendar
import java.util.Locale

enum class AshraPhase(val index: Int, val labelEn: String, val labelBn: String, val rangeLabel: String) {
    RAHMAT(1, "Rahmat · Mercy", "রহমত", "1–10"),
    MAGHFIRAT(2, "Maghfirat · Forgiveness", "মাগফিরাত", "11–20"),
    NAJAT(3, "Najat · Salvation", "নাজাত", "21–30")
}

data class RamadanDay(
    val ramadanNumber: Int,
    val year: Int,
    val monthZeroBased: Int,
    val dayOfMonth: Int,
    val dayOfWeek: Int,
    val ashra: AshraPhase,
    val times: DailySolarTimes,
    val isOddLastTenNight: Boolean,
    val isJummah: Boolean
) {
    val dateShortEn: String
        get() {
            val monthName = when (monthZeroBased) {
                Calendar.FEBRUARY -> "Feb"
                Calendar.MARCH -> "Mar"
                else -> "Apr"
            }
            return "$dayOfMonth $monthName"
        }

    val weekdayShortEn: String
        get() = when (dayOfWeek) {
            Calendar.SUNDAY -> "Sun"
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            else -> "Sat"
        }

    val weekdayFullEn: String
        get() = when (dayOfWeek) {
            Calendar.SUNDAY -> "Sunday"
            Calendar.MONDAY -> "Monday"
            Calendar.TUESDAY -> "Tuesday"
            Calendar.WEDNESDAY -> "Wednesday"
            Calendar.THURSDAY -> "Thursday"
            Calendar.FRIDAY -> "Friday"
            else -> "Saturday"
        }

    val weekdayShortBn: String
        get() = when (dayOfWeek) {
            Calendar.SUNDAY -> "রবি"
            Calendar.MONDAY -> "সোম"
            Calendar.TUESDAY -> "মঙ্গল"
            Calendar.WEDNESDAY -> "বুধ"
            Calendar.THURSDAY -> "বৃহঃ"
            Calendar.FRIDAY -> "শুক্র"
            else -> "শনি"
        }

    val fastingDurationLabel: String
        get() {
            val totalMin = (times.iftarMin - times.sehriEndMin).coerceAtLeast(0)
            val hrs = totalMin / 60
            val mins = totalMin % 60
            return "${hrs}h ${mins}m"
        }

    fun matchesDate(targetYear: Int, targetMonthZeroBased: Int, targetDay: Int): Boolean =
        year == targetYear && monthZeroBased == targetMonthZeroBased && dayOfMonth == targetDay
}

enum class DisplayLanguage(val labelEn: String, val labelBn: String) {
    ENGLISH("English", "English"),
    BENGALI("বাংলা", "বাংলা"),
    BILINGUAL("EN · বাংলা", "EN · বাংলা")
}

object RamadanTimeFormatter {
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun formatMinutes12h(minutesFromMidnight: Int, bengaliDigits: Boolean = false): String {
        val safe = ((minutesFromMidnight % 1440) + 1440) % 1440
        val hour24 = safe / 60
        val minute = safe % 60
        val period = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val formatted = String.format(Locale.US, "%d:%02d %s", hour12, minute, period)
        return if (bengaliDigits) toBengaliDigits(formatted) else formatted
    }

    fun formatTimeOnly(minutesFromMidnight: Int, bengaliDigits: Boolean = false): String {
        val safe = ((minutesFromMidnight % 1440) + 1440) % 1440
        val hour24 = safe / 60
        val minute = safe % 60
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val formatted = String.format(Locale.US, "%d:%02d", hour12, minute)
        return if (bengaliDigits) toBengaliDigits(formatted) else formatted
    }

    fun toBengaliDigits(input: String): String = buildString {
        input.forEach { ch ->
            if (ch in '0'..'9') append(bnDigits[ch - '0']) else append(ch)
        }
    }

    fun formatCountdown(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val minutes = (safe % 3600L) / 60L
        val seconds = safe % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
}

/**
 * Generates the complete 30-day Ramadan 2027 (1448 AH) schedule aligned with
 * Islamic Foundation Bangladesh standards and verified Dhaka anchor timings.
 */
object RamadanCalendarRegistry {

    fun buildSchedule(
        district: BdDistrict,
        moonSightingOffsetDays: Int = 0,
        asrMethod: AsrMethod = AsrMethod.HANAFI,
        standard: CalculationStandard = CalculationStandard.ISLAMIC_FOUNDATION_BD,
        manualOffsetMinutes: Int = 0
    ): List<RamadanDay> {
        val tz = AppVersionRegistry.bangladeshTimeZone
        val startCal = Calendar.getInstance(tz).apply {
            clear()
            set(
                AppVersionRegistry.BASE_START_YEAR,
                AppVersionRegistry.BASE_START_MONTH_ZERO_BASED,
                AppVersionRegistry.BASE_START_DAY
            )
            add(Calendar.DAY_OF_MONTH, moonSightingOffsetDays.coerceIn(-1, 1))
        }

        return (1..AppVersionRegistry.RAMADAN_DAYS_COUNT).map { ramadanNum ->
            val cal = (startCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, ramadanNum - 1)
            }
            val year = cal.get(Calendar.YEAR)
            val monthZero = cal.get(Calendar.MONTH)
            val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

            val ashra = when (ramadanNum) {
                in 1..10 -> AshraPhase.RAHMAT
                in 11..20 -> AshraPhase.MAGHFIRAT
                else -> AshraPhase.NAJAT
            }

            val rawTimes = SolarCalculator.calculate(
                year = year,
                monthOneBased = monthZero + 1,
                dayOfMonth = dayOfMonth,
                latitude = district.latitude,
                longitude = district.longitude,
                asrMethod = asrMethod,
                standard = standard,
                manualOffsetMinutes = manualOffsetMinutes
            )

            val times = if (standard == CalculationStandard.ISLAMIC_FOUNDATION_BD) {
                IslamicFoundationRegistry.applyVerifiedDhakaAnchorIfExact(
                    districtId = district.id,
                    year = year,
                    monthOneBased = monthZero + 1,
                    dayOfMonth = dayOfMonth,
                    manualOffsetMinutes = manualOffsetMinutes,
                    baseTimes = rawTimes
                )
            } else rawTimes

            RamadanDay(
                ramadanNumber = ramadanNum,
                year = year,
                monthZeroBased = monthZero,
                dayOfMonth = dayOfMonth,
                dayOfWeek = dayOfWeek,
                ashra = ashra,
                times = times,
                isOddLastTenNight = ramadanNum in listOf(21, 23, 25, 27, 29),
                isJummah = dayOfWeek == Calendar.FRIDAY
            )
        }
    }

    fun calculateDayTimes(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        district: BdDistrict,
        asrMethod: AsrMethod = AsrMethod.HANAFI,
        standard: CalculationStandard = CalculationStandard.ISLAMIC_FOUNDATION_BD,
        manualOffsetMinutes: Int = 0
    ): DailySolarTimes {
        val raw = SolarCalculator.calculate(
            year = year,
            monthOneBased = monthZeroBased + 1,
            dayOfMonth = dayOfMonth,
            latitude = district.latitude,
            longitude = district.longitude,
            asrMethod = asrMethod,
            standard = standard,
            manualOffsetMinutes = manualOffsetMinutes
        )
        return if (standard == CalculationStandard.ISLAMIC_FOUNDATION_BD) {
            IslamicFoundationRegistry.applyVerifiedDhakaAnchorIfExact(
                districtId = district.id,
                year = year,
                monthOneBased = monthZeroBased + 1,
                dayOfMonth = dayOfMonth,
                manualOffsetMinutes = manualOffsetMinutes,
                baseTimes = raw
            )
        } else raw
    }
}
