package com.example.core.solar

import com.example.core.config.AppVersionRegistry
import com.example.core.data.BdDistrict
import com.example.core.data.RamadanCalendarRegistry
import com.example.core.data.RamadanDay
import com.example.core.data.RamadanTimeFormatter
import java.util.Calendar

enum class HeroCountdownMode {
    PRE_RAMADAN,
    UNTIL_SEHRI_END,
    UNTIL_IFTAR,
    POST_RAMADAN
}

data class HeroSnapshot(
    val mode: HeroCountdownMode,
    val badgeEn: String,
    val badgeBn: String,
    val titleEn: String,
    val titleBn: String,
    val countdownSeconds: Long,
    val daysRemaining: Long,
    val progressFraction: Float,
    val activeDay: RamadanDay,
    val displayTimes: DailySolarTimes,
    val isCurrentlyRamadan: Boolean,
    val sehriCountdownSeconds: Long,
    val iftarCountdownSeconds: Long,
    val sehriCountdownLabel: String,
    val iftarCountdownLabel: String,
    val isSehriNext: Boolean
)

/**
 * Computes Bangladesh Standard Time (BST UTC+6) countdown with a single active target:
 * - Pre-Ramadan (before eve of Day 1 sunset): Shows days remaining + live clock to 1st Sehri
 * - Eve of Day 1 (after sunset) / Night window (Maghrib/Iftar -> Sehri end): Counts down to Sehri end
 * - Fasting window (Sehri end / Fajr -> Maghrib/Iftar): Counts down to Iftar
 * - Post-Ramadan (after Day 30 Iftar): Shows Eid Mubarak state
 */
object CountdownEngine {

    fun compute(
        nowMs: Long,
        district: BdDistrict,
        schedule: List<RamadanDay>,
        asrMethod: AsrMethod = AsrMethod.HANAFI,
        standard: CalculationStandard = CalculationStandard.ISLAMIC_FOUNDATION_BD,
        manualOffsetMinutes: Int = 0
    ): HeroSnapshot {
        val tz = AppVersionRegistry.bangladeshTimeZone
        val nowCal = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        val y = nowCal.get(Calendar.YEAR)
        val m = nowCal.get(Calendar.MONTH)
        val d = nowCal.get(Calendar.DAY_OF_MONTH)
        val nowSecondsOfDay = nowCal.get(Calendar.HOUR_OF_DAY) * 3600L +
            nowCal.get(Calendar.MINUTE) * 60L +
            nowCal.get(Calendar.SECOND)

        val todayRamadan = schedule.firstOrNull { it.matchesDate(y, m, d) }
        val firstDay = schedule.first()
        val lastDay = schedule.last()

        val tomorrowCal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val yesterdayCal = (nowCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }

        val todayTimes = todayRamadan?.times ?: RamadanCalendarRegistry.calculateDayTimes(
            year = y,
            monthZeroBased = m,
            dayOfMonth = d,
            district = district,
            asrMethod = asrMethod,
            standard = standard,
            manualOffsetMinutes = manualOffsetMinutes
        )
        val tomorrowRamadan = schedule.firstOrNull {
            it.matchesDate(
                tomorrowCal.get(Calendar.YEAR),
                tomorrowCal.get(Calendar.MONTH),
                tomorrowCal.get(Calendar.DAY_OF_MONTH)
            )
        }
        val tomorrowTimes = tomorrowRamadan?.times ?: RamadanCalendarRegistry.calculateDayTimes(
            year = tomorrowCal.get(Calendar.YEAR),
            monthZeroBased = tomorrowCal.get(Calendar.MONTH),
            dayOfMonth = tomorrowCal.get(Calendar.DAY_OF_MONTH),
            district = district,
            asrMethod = asrMethod,
            standard = standard,
            manualOffsetMinutes = manualOffsetMinutes
        )
        val yesterdayTimes = RamadanCalendarRegistry.calculateDayTimes(
            year = yesterdayCal.get(Calendar.YEAR),
            monthZeroBased = yesterdayCal.get(Calendar.MONTH),
            dayOfMonth = yesterdayCal.get(Calendar.DAY_OF_MONTH),
            district = district,
            asrMethod = asrMethod,
            standard = standard,
            manualOffsetMinutes = manualOffsetMinutes
        )

        // Separate live countdowns for the VERY NEXT Sehri End and Iftar from right now (BST)
        val todaySehriSec = todayTimes.sehriEndMin * 60L
        val todayIftarSec = todayTimes.iftarMin * 60L

        val nextSehriCountdown = if (nowSecondsOfDay < todaySehriSec) {
            todaySehriSec - nowSecondsOfDay
        } else {
            (tomorrowTimes.sehriEndMin * 60L + 86_400L) - nowSecondsOfDay
        }.coerceAtLeast(0L)

        val nextIftarCountdown = if (nowSecondsOfDay < todayIftarSec) {
            todayIftarSec - nowSecondsOfDay
        } else {
            (tomorrowTimes.iftarMin * 60L + 86_400L) - nowSecondsOfDay
        }.coerceAtLeast(0L)

        val isSehriNext = nextSehriCountdown <= nextIftarCountdown

        val firstSehriMs = Calendar.getInstance(tz).apply {
            clear()
            set(
                firstDay.year,
                firstDay.monthZeroBased,
                firstDay.dayOfMonth,
                firstDay.times.sehriEndMin / 60,
                firstDay.times.sehriEndMin % 60,
                0
            )
        }.timeInMillis

        val eveOfFirstDayCal = Calendar.getInstance(tz).apply {
            clear()
            set(firstDay.year, firstDay.monthZeroBased, firstDay.dayOfMonth, 0, 0, 0)
            add(Calendar.DAY_OF_MONTH, -1)
        }
        val isEveOfFirstRamadan = y == eveOfFirstDayCal.get(Calendar.YEAR) &&
            m == eveOfFirstDayCal.get(Calendar.MONTH) &&
            d == eveOfFirstDayCal.get(Calendar.DAY_OF_MONTH)

        val lastIftarMs = Calendar.getInstance(tz).apply {
            clear()
            set(
                lastDay.year,
                lastDay.monthZeroBased,
                lastDay.dayOfMonth,
                lastDay.times.iftarMin / 60,
                lastDay.times.iftarMin % 60,
                0
            )
        }.timeInMillis

        val sehriLabel = RamadanTimeFormatter.formatCountdown(nextSehriCountdown)
        val iftarLabel = RamadanTimeFormatter.formatCountdown(nextIftarCountdown)

        return when {
            // Taraweeh night (eve of 1 Ramadan after sunset) -> live countdown to 1st Sehri
            isEveOfFirstRamadan && nowSecondsOfDay >= todayIftarSec -> {
                val totalNightSec = ((firstDay.times.sehriEndMin * 60L + 86_400L) - todayIftarSec).coerceAtLeast(1L)
                val elapsed = (nowSecondsOfDay - todayIftarSec).coerceAtLeast(0L)
                HeroSnapshot(
                    mode = HeroCountdownMode.UNTIL_SEHRI_END,
                    badgeEn = "1st Ramadan Night",
                    badgeBn = "১ম রমজানের রাত",
                    titleEn = "1st Sehri ends in",
                    titleBn = "১ম সাহরী শেষ হতে বাকি",
                    countdownSeconds = nextSehriCountdown,
                    daysRemaining = 0L,
                    progressFraction = (elapsed.toFloat() / totalNightSec).coerceIn(0f, 1f),
                    activeDay = firstDay,
                    displayTimes = firstDay.times,
                    isCurrentlyRamadan = true,
                    sehriCountdownSeconds = nextSehriCountdown,
                    iftarCountdownSeconds = nextIftarCountdown,
                    sehriCountdownLabel = sehriLabel,
                    iftarCountdownLabel = iftarLabel,
                    isSehriNext = true
                )
            }

            // Before Ramadan starts
            nowMs < firstSehriMs && todayRamadan == null -> {
                val diffSec = ((firstSehriMs - nowMs) / 1000L).coerceAtLeast(0L)
                val daysLeft = diffSec / 86_400L
                HeroSnapshot(
                    mode = HeroCountdownMode.PRE_RAMADAN,
                    badgeEn = "Ramadan 1448 AH",
                    badgeBn = "রমজান ১৪৪৮ হিজরি",
                    titleEn = "Starts ${firstDay.weekdayFullEn}, ${firstDay.dateShortEn} 2027",
                    titleBn = "শুরু ${firstDay.dateShortEn} ২০২৭ (চাঁদ দেখার সাপেক্ষে)",
                    countdownSeconds = diffSec % 86_400L,
                    daysRemaining = daysLeft,
                    progressFraction = 0f,
                    activeDay = firstDay,
                    displayTimes = todayTimes,
                    isCurrentlyRamadan = false,
                    sehriCountdownSeconds = nextSehriCountdown,
                    iftarCountdownSeconds = nextIftarCountdown,
                    sehriCountdownLabel = sehriLabel,
                    iftarCountdownLabel = iftarLabel,
                    isSehriNext = isSehriNext
                )
            }

            // Active Ramadan Day 1..30
            todayRamadan != null -> when {
                // Early morning before Sehri ends
                nowSecondsOfDay < todaySehriSec -> {
                    val prevIftarSec = yesterdayTimes.iftarMin * 60L
                    val totalNightSec = ((todaySehriSec + 86_400L) - prevIftarSec).coerceAtLeast(1L)
                    val elapsed = (nowSecondsOfDay + 86_400L - prevIftarSec).coerceAtLeast(0L)
                    HeroSnapshot(
                        mode = HeroCountdownMode.UNTIL_SEHRI_END,
                        badgeEn = "Ramadan Day ${todayRamadan.ramadanNumber}",
                        badgeBn = "${RamadanTimeFormatter.toBengaliDigits(todayRamadan.ramadanNumber.toString())} রমজান",
                        titleEn = "Sehri ends in",
                        titleBn = "সাহরী শেষ হতে বাকি",
                        countdownSeconds = nextSehriCountdown,
                        daysRemaining = 0L,
                        progressFraction = (elapsed.toFloat() / totalNightSec).coerceIn(0f, 1f),
                        activeDay = todayRamadan,
                        displayTimes = todayRamadan.times,
                        isCurrentlyRamadan = true,
                        sehriCountdownSeconds = nextSehriCountdown,
                        iftarCountdownSeconds = nextIftarCountdown,
                        sehriCountdownLabel = sehriLabel,
                        iftarCountdownLabel = iftarLabel,
                        isSehriNext = true
                    )
                }

                // Fasting hours (after Sehri end until Iftar)
                nowSecondsOfDay < todayIftarSec -> {
                    val totalFastSec = (todayIftarSec - todaySehriSec).coerceAtLeast(1L)
                    val elapsed = (nowSecondsOfDay - todaySehriSec).coerceAtLeast(0L)
                    HeroSnapshot(
                        mode = HeroCountdownMode.UNTIL_IFTAR,
                        badgeEn = "Ramadan Day ${todayRamadan.ramadanNumber}",
                        badgeBn = "${RamadanTimeFormatter.toBengaliDigits(todayRamadan.ramadanNumber.toString())} রমজান",
                        titleEn = "Iftar in",
                        titleBn = "ইফতার হতে বাকি",
                        countdownSeconds = nextIftarCountdown,
                        daysRemaining = 0L,
                        progressFraction = (elapsed.toFloat() / totalFastSec).coerceIn(0f, 1f),
                        activeDay = todayRamadan,
                        displayTimes = todayRamadan.times,
                        isCurrentlyRamadan = true,
                        sehriCountdownSeconds = nextSehriCountdown,
                        iftarCountdownSeconds = nextIftarCountdown,
                        sehriCountdownLabel = sehriLabel,
                        iftarCountdownLabel = iftarLabel,
                        isSehriNext = false
                    )
                }

                // Nighttime after Iftar on Day 1..29 -> next day's Sehri
                todayRamadan.ramadanNumber < schedule.size -> {
                    val nextDay = schedule[todayRamadan.ramadanNumber]
                    val totalNightSec = ((nextDay.times.sehriEndMin * 60L + 86_400L) - todayIftarSec).coerceAtLeast(1L)
                    val elapsed = (nowSecondsOfDay - todayIftarSec).coerceAtLeast(0L)
                    HeroSnapshot(
                        mode = HeroCountdownMode.UNTIL_SEHRI_END,
                        badgeEn = "Night of Day ${nextDay.ramadanNumber}",
                        badgeBn = "আগামীকাল ${RamadanTimeFormatter.toBengaliDigits(nextDay.ramadanNumber.toString())} রমজান",
                        titleEn = "Next Sehri ends in",
                        titleBn = "পরবর্তী সাহরী শেষ হতে বাকি",
                        countdownSeconds = nextSehriCountdown,
                        daysRemaining = 0L,
                        progressFraction = (elapsed.toFloat() / totalNightSec).coerceIn(0f, 1f),
                        activeDay = nextDay,
                        displayTimes = nextDay.times,
                        isCurrentlyRamadan = true,
                        sehriCountdownSeconds = nextSehriCountdown,
                        iftarCountdownSeconds = nextIftarCountdown,
                        sehriCountdownLabel = sehriLabel,
                        iftarCountdownLabel = iftarLabel,
                        isSehriNext = true
                    )
                }

                // After Iftar on Day 30 -> Eid Mubarak!
                else -> HeroSnapshot(
                    mode = HeroCountdownMode.POST_RAMADAN,
                    badgeEn = "Eid Mubarak",
                    badgeBn = "ঈদ মোবারক",
                    titleEn = "Ramadan 1448 AH complete",
                    titleBn = "রমজান ১৪৪৮ সমাপ্ত",
                    countdownSeconds = 0L,
                    daysRemaining = 0L,
                    progressFraction = 1f,
                    activeDay = lastDay,
                    displayTimes = todayTimes,
                    isCurrentlyRamadan = false,
                    sehriCountdownSeconds = nextSehriCountdown,
                    iftarCountdownSeconds = nextIftarCountdown,
                    sehriCountdownLabel = sehriLabel,
                    iftarCountdownLabel = iftarLabel,
                    isSehriNext = isSehriNext
                )
            }

            // Post-Ramadan
            else -> HeroSnapshot(
                mode = HeroCountdownMode.POST_RAMADAN,
                badgeEn = "Eid Mubarak",
                badgeBn = "ঈদ মোবারক",
                titleEn = if (nowMs >= lastIftarMs) "Ramadan 1448 AH complete" else "Today's prayer times",
                titleBn = if (nowMs >= lastIftarMs) "রমজান ১৪৪৮ সমাপ্ত" else "আজকের নামাজের সময়",
                countdownSeconds = 0L,
                daysRemaining = 0L,
                progressFraction = 1f,
                activeDay = lastDay,
                displayTimes = todayTimes,
                isCurrentlyRamadan = false,
                sehriCountdownSeconds = nextSehriCountdown,
                iftarCountdownSeconds = nextIftarCountdown,
                sehriCountdownLabel = sehriLabel,
                iftarCountdownLabel = iftarLabel,
                isSehriNext = isSehriNext
            )
        }
    }
}
