package com.example

import com.example.core.data.DisplayLanguage
import com.example.core.location.DistrictLocationHelper
import com.example.core.weather.OpenMeteoWeatherClient
import com.example.core.weather.WeatherIconKind
import com.example.core.weather.WeatherSnapshot
import com.example.core.weather.WmoWeatherMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WeatherAndLocationUnitTest {

    @Test
    fun findNearestDistrict_matchesMajorBangladeshCities() {
        assertEquals("noakhali", DistrictLocationHelper.findNearestDistrict(22.87, 91.10).id)
        assertEquals("dhaka", DistrictLocationHelper.findNearestDistrict(23.78, 90.40).id)
        assertEquals("sylhet", DistrictLocationHelper.findNearestDistrict(24.90, 91.87).id)
        assertEquals("panchagarh", DistrictLocationHelper.findNearestDistrict(26.33, 88.56).id)
        assertEquals("coxsbazar", DistrictLocationHelper.findNearestDistrict(21.43, 92.01).id)
    }

    @Test
    fun weatherSnapshot_serializeAndDeserialize_roundTripsCleanly() {
        val original = WeatherSnapshot(
            districtId = "noakhali",
            temperatureC = 17.6,
            feelsLikeC = 16.9,
            minTempC = 12.1,
            maxTempC = 25.4,
            humidityPercent = 78,
            rainChancePercent = 20,
            weatherCode = 45,
            isDay = false,
            fetchedAtEpochMs = 1_770_000_000_000L
        )
        val restored = WeatherSnapshot.deserialize(original.serialize())
        assertNotNull(restored)
        assertEquals(original, restored)
        assertNull(WeatherSnapshot.deserialize("corrupt|data"))
        assertNull(WeatherSnapshot.deserialize(null))
    }

    @Test
    fun openMeteoParser_extractsCurrentAndDailyFields() {
        val sampleJson = """
            {
              "current": {
                "temperature_2m": 16.8,
                "apparent_temperature": 15.9,
                "relative_humidity_2m": 82,
                "weather_code": 45,
                "is_day": 0
              },
              "daily": {
                "temperature_2m_min": [11.4],
                "temperature_2m_max": [24.7],
                "precipitation_probability_max": [10]
              }
            }
        """.trimIndent()

        val parsed = OpenMeteoWeatherClient.parseResponse(
            districtId = "noakhali",
            json = sampleJson,
            fetchedAtEpochMs = 123456L
        )
        assertEquals("noakhali", parsed.districtId)
        assertEquals(16.8, parsed.temperatureC, 0.01)
        assertEquals(15.9, parsed.feelsLikeC, 0.01)
        assertEquals(11.4, parsed.minTempC, 0.01)
        assertEquals(24.7, parsed.maxTempC, 0.01)
        assertEquals(82, parsed.humidityPercent)
        assertEquals(10, parsed.rainChancePercent)
        assertEquals(45, parsed.weatherCode)
        assertFalse(parsed.isDay)
        assertEquals(WeatherIconKind.FOG, parsed.condition.iconKind)
    }

    @Test
    fun wmoMapper_mapsWinterFogClearAndRain() {
        val fog = WmoWeatherMapper.fromCode(45, isDay = false)
        assertEquals("Foggy", fog.label(DisplayLanguage.ENGLISH))
        assertEquals("কুয়াশাচ্ছন্ন", fog.label(DisplayLanguage.BENGALI))
        assertEquals(WeatherIconKind.FOG, fog.iconKind)

        val clearNight = WmoWeatherMapper.fromCode(0, isDay = false)
        assertEquals(WeatherIconKind.CLEAR_NIGHT, clearNight.iconKind)

        val clearDay = WmoWeatherMapper.fromCode(0, isDay = true)
        assertEquals(WeatherIconKind.CLEAR_DAY, clearDay.iconKind)

        val rain = WmoWeatherMapper.fromCode(61, isDay = true)
        assertEquals(WeatherIconKind.RAIN, rain.iconKind)

        assertTrue(WmoWeatherMapper.formatTemp(17.6, useBnDigits = false) == "18°")
        assertTrue(WmoWeatherMapper.formatTemp(17.6, useBnDigits = true) == "১৮°")
    }

    @Test
    fun forecastUrl_containsExpectedParameters() {
        val url = OpenMeteoWeatherClient.buildForecastUrl(22.8696, 91.0994)
        assertTrue(url.startsWith("https://api.open-meteo.com/v1/forecast"))
        assertTrue(url.contains("latitude=22.8696"))
        assertTrue(url.contains("longitude=91.0994"))
        assertTrue(url.contains("Asia%2FDhaka"))
    }
}
