package com.example.core.weather

import com.example.core.data.DisplayLanguage
import com.example.core.data.RamadanTimeFormatter

/**
 * Compact, winter-Ramadan-focused weather snapshot fetched from Open-Meteo (free, no API key).
 */
data class WeatherSnapshot(
    val districtId: String,
    val temperatureC: Double,
    val feelsLikeC: Double,
    val minTempC: Double,
    val maxTempC: Double,
    val humidityPercent: Int,
    val rainChancePercent: Int,
    val weatherCode: Int,
    val isDay: Boolean,
    val fetchedAtEpochMs: Long
) {
    val condition: WeatherCondition
        get() = WmoWeatherMapper.fromCode(weatherCode, isDay)

    fun serialize(): String = listOf(
        districtId,
        temperatureC,
        feelsLikeC,
        minTempC,
        maxTempC,
        humidityPercent,
        rainChancePercent,
        weatherCode,
        if (isDay) "1" else "0",
        fetchedAtEpochMs
    ).joinToString("|")

    companion object {
        fun deserialize(raw: String?): WeatherSnapshot? {
            if (raw.isNullOrBlank()) return null
            val parts = raw.split("|")
            if (parts.size != 10) return null
            return try {
                WeatherSnapshot(
                    districtId = parts[0],
                    temperatureC = parts[1].toDouble(),
                    feelsLikeC = parts[2].toDouble(),
                    minTempC = parts[3].toDouble(),
                    maxTempC = parts[4].toDouble(),
                    humidityPercent = parts[5].toInt(),
                    rainChancePercent = parts[6].toInt(),
                    weatherCode = parts[7].toInt(),
                    isDay = parts[8] == "1",
                    fetchedAtEpochMs = parts[9].toLong()
                )
            } catch (_: NumberFormatException) {
                null
            }
        }
    }
}

sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data class Loading(val cached: WeatherSnapshot? = null) : WeatherUiState
    data class Success(val snapshot: WeatherSnapshot, val isStale: Boolean = false) : WeatherUiState
    data class Offline(val cached: WeatherSnapshot? = null) : WeatherUiState
}

enum class WeatherIconKind {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    STORM
}

data class WeatherCondition(
    val labelEn: String,
    val labelBn: String,
    val iconKind: WeatherIconKind
) {
    fun label(language: DisplayLanguage): String = when (language) {
        DisplayLanguage.ENGLISH, DisplayLanguage.BILINGUAL -> labelEn
        DisplayLanguage.BENGALI -> labelBn
    }
}

object WmoWeatherMapper {
    fun fromCode(code: Int, isDay: Boolean): WeatherCondition = when (code) {
        0 -> WeatherCondition(
            labelEn = "Clear",
            labelBn = "পরিষ্কার",
            iconKind = if (isDay) WeatherIconKind.CLEAR_DAY else WeatherIconKind.CLEAR_NIGHT
        )
        1, 2 -> WeatherCondition(
            labelEn = "Partly Cloudy",
            labelBn = "আংশিক মেঘলা",
            iconKind = WeatherIconKind.PARTLY_CLOUDY
        )
        3 -> WeatherCondition(
            labelEn = "Cloudy",
            labelBn = "মেঘলা",
            iconKind = WeatherIconKind.CLOUDY
        )
        45, 48 -> WeatherCondition(
            labelEn = "Foggy",
            labelBn = "কুয়াশাচ্ছন্ন",
            iconKind = WeatherIconKind.FOG
        )
        51, 53, 55, 56, 57 -> WeatherCondition(
            labelEn = "Drizzle",
            labelBn = "গুঁড়ি গুঁড়ি বৃষ্টি",
            iconKind = WeatherIconKind.RAIN
        )
        61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCondition(
            labelEn = "Rain",
            labelBn = "বৃষ্টি",
            iconKind = WeatherIconKind.RAIN
        )
        95, 96, 99 -> WeatherCondition(
            labelEn = "Thunderstorm",
            labelBn = "বজ্রবৃষ্টি",
            iconKind = WeatherIconKind.STORM
        )
        else -> WeatherCondition(
            labelEn = "Mild",
            labelBn = "স্বাভাবিক",
            iconKind = if (isDay) WeatherIconKind.PARTLY_CLOUDY else WeatherIconKind.CLEAR_NIGHT
        )
    }

    fun formatTemp(valueC: Double, useBnDigits: Boolean): String {
        val rounded = kotlin.math.round(valueC).toInt().toString()
        val digits = if (useBnDigits) RamadanTimeFormatter.toBengaliDigits(rounded) else rounded
        return "$digits°"
    }
}
