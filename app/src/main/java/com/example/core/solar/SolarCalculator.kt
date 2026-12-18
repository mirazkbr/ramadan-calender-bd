package com.example.core.solar

import com.example.core.config.AppVersionRegistry
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class AsrMethod(val labelEn: String, val labelBn: String, val shadowFactor: Double) {
    HANAFI("Hanafi (IFB Standard)", "হানাফী (ইসলামিক ফাউন্ডেশন)", 2.0),
    SHAFI("Shafi / Maliki / Hanbali", "শাফেয়ী / অন্যান্য", 1.0)
}

/**
 * Calculation standard matching Islamic Foundation Bangladesh 1448 AH (2027):
 * - ISLAMIC_FOUNDATION_BD: 18° Fajr/Isha, Fajr Azan = Sehri end + 3 min, Iftar = Sunset + 2 min precaution
 * - ASTRONOMICAL_EXACT: Raw 18° Fajr/Isha & exact Sunset (0 min buffer)
 */
enum class CalculationStandard(
    val labelEn: String,
    val shortLabelEn: String,
    val labelBn: String,
    val fajrAzanBufferMin: Int,
    val iftarPrecautionMin: Int
) {
    ISLAMIC_FOUNDATION_BD(
        labelEn = "Islamic Foundation BD (1448 AH)",
        shortLabelEn = "IFB 1448 AH",
        labelBn = "ইসলামিক ফাউন্ডেশন (১৪৪৮)",
        fajrAzanBufferMin = 3,
        iftarPrecautionMin = 2
    ),
    ASTRONOMICAL_EXACT(
        labelEn = "Exact Astronomical (0m buffer)",
        shortLabelEn = "Exact 0m",
        labelBn = "প্রকৃত জ্যোতির্বৈজ্ঞানিক",
        fajrAzanBufferMin = 0,
        iftarPrecautionMin = 0
    )
}

/**
 * Daily prayer and fasting timestamps represented as minutes from midnight (local BST UTC+6).
 * Note: sehriEndMin marks Subh-e-Sadiq / Sehri end; fajrMin marks Fajr Azan/prayer start.
 */
data class DailySolarTimes(
    val sehriEndMin: Int,
    val fajrMin: Int,
    val sunriseMin: Int,
    val dhuhrMin: Int,
    val asrMin: Int,
    val sunsetMin: Int,
    val iftarMin: Int,
    val maghribMin: Int,
    val ishaMin: Int,
    val tahajjudStartMin: Int
)

/**
 * Offline astronomical calculator calibrated to Islamic Foundation Bangladesh /
 * Karachi 18° twilight standards with official IFB precaution buffers.
 */
object SolarCalculator {

    private const val FAJR_ANGLE_DEG = 18.0
    private const val ISHA_ANGLE_DEG = 18.0
    private const val SUNRISE_SUNSET_ZENITH_DEG = 90.833

    fun calculate(
        year: Int,
        monthOneBased: Int,
        dayOfMonth: Int,
        latitude: Double,
        longitude: Double,
        asrMethod: AsrMethod = AsrMethod.HANAFI,
        standard: CalculationStandard = CalculationStandard.ISLAMIC_FOUNDATION_BD,
        manualOffsetMinutes: Int = 0,
        timezoneOffsetHours: Double = AppVersionRegistry.BANGLADESH_UTC_OFFSET_HOURS
    ): DailySolarTimes {
        val jd = julianDay(year, monthOneBased, dayOfMonth)
        val (declinationDeg, equationOfTimeMin) = sunPosition(jd)

        // Solar noon in local clock minutes from midnight
        val solarNoonMin = 720.0 - 4.0 * longitude - equationOfTimeMin + timezoneOffsetHours * 60.0

        val sunriseHalfDay = hourAngleMinutes(latitude, declinationDeg, SUNRISE_SUNSET_ZENITH_DEG)
        val fajrHalfDay = hourAngleMinutes(latitude, declinationDeg, 90.0 + FAJR_ANGLE_DEG)
        val ishaHalfDay = hourAngleMinutes(latitude, declinationDeg, 90.0 + ISHA_ANGLE_DEG)
        val asrHalfDay = asrHourAngleMinutes(latitude, declinationDeg, asrMethod.shadowFactor)

        val rawFajr = (solarNoonMin - fajrHalfDay).roundMinutes()
        val rawSunrise = (solarNoonMin - sunriseHalfDay).roundMinutes()
        // Slight 1-minute precaution past true solar noon for Dhuhr
        val rawDhuhr = (solarNoonMin + 1.0).roundMinutes()
        val rawAsr = (solarNoonMin + asrHalfDay).roundMinutes()
        val rawSunset = (solarNoonMin + sunriseHalfDay).roundMinutes()
        val rawIsha = (solarNoonMin + ishaHalfDay).roundMinutes()

        val sehriEnd = (rawFajr + manualOffsetMinutes).coerceIn(0, 1439)
        val fajrAzan = (sehriEnd + standard.fajrAzanBufferMin).coerceIn(0, 1439)
        val sunrise = (rawSunrise + manualOffsetMinutes).coerceIn(0, 1439)
        val dhuhr = (rawDhuhr + manualOffsetMinutes).coerceIn(0, 1439)
        val asr = (rawAsr + manualOffsetMinutes).coerceIn(0, 1439)
        val sunset = (rawSunset + manualOffsetMinutes).coerceIn(0, 1439)
        val iftar = (sunset + standard.iftarPrecautionMin).coerceIn(0, 1439)
        val maghrib = iftar
        val isha = (rawIsha + manualOffsetMinutes).coerceIn(0, 1439)

        // Last third of night (between Maghrib and next morning's Subh-e-Sadiq)
        val nightDuration = (sehriEnd + 1440) - maghrib
        val tahajjudStart = ((maghrib + (nightDuration * 2) / 3) % 1440)

        return DailySolarTimes(
            sehriEndMin = sehriEnd,
            fajrMin = fajrAzan,
            sunriseMin = sunrise,
            dhuhrMin = dhuhr,
            asrMin = asr,
            sunsetMin = sunset,
            iftarMin = iftar,
            maghribMin = maghrib,
            ishaMin = isha,
            tahajjudStartMin = tahajjudStart
        )
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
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
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d

        val raRad = atan(cosDeg(e) * sinDeg(l) / cosDeg(l))
        var raDeg = Math.toDegrees(raRad)
        when {
            cosDeg(l) < 0.0 -> raDeg += 180.0
            sinDeg(l) < 0.0 -> raDeg += 360.0
        }
        val raHours = fixHour(raDeg / 15.0)
        val eqtHours = q / 15.0 - raHours
        val eqtNorm = when {
            eqtHours > 12.0 -> eqtHours - 24.0
            eqtHours < -12.0 -> eqtHours + 24.0
            else -> eqtHours
        }
        val declDeg = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        return declDeg to (eqtNorm * 60.0)
    }

    private fun hourAngleMinutes(latDeg: Double, declDeg: Double, zenithDeg: Double): Double {
        val cosHa = (cosDeg(zenithDeg) - sinDeg(latDeg) * sinDeg(declDeg)) /
            (cosDeg(latDeg) * cosDeg(declDeg))
        val clamped = cosHa.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped)) * 4.0
    }

    private fun asrHourAngleMinutes(latDeg: Double, declDeg: Double, shadowFactor: Double): Double {
        val angleRad = atan(1.0 / (shadowFactor + tan(Math.toRadians(abs(latDeg - declDeg)))))
        val zenithDeg = 90.0 - Math.toDegrees(angleRad)
        return hourAngleMinutes(latDeg, declDeg, zenithDeg)
    }

    private fun sinDeg(deg: Double) = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double) = cos(Math.toRadians(deg))
    private fun fixAngle(deg: Double): Double {
        val res = deg % 360.0
        return if (res < 0.0) res + 360.0 else res
    }
    private fun fixHour(hr: Double): Double {
        val res = hr % 24.0
        return if (res < 0.0) res + 24.0 else res
    }
    private fun Double.roundMinutes(): Int = floor(this + 0.5).toInt()
}
