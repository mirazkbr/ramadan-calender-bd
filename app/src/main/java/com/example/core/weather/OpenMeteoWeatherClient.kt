package com.example.core.weather

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.core.data.BdDistrict
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * 100% free, zero-API-key HTTPS weather client backed by Open-Meteo (open-source).
 * Uses pure Android HttpURLConnection + org.json to keep the APK lightweight.
 */
object OpenMeteoWeatherClient {

    private const val CONNECT_TIMEOUT_MS = 7_000
    private const val READ_TIMEOUT_MS = 7_000
    const val CACHE_MAX_AGE_MS = 30L * 60L * 1_000L // 30 minutes

    fun buildForecastUrl(latitude: Double, longitude: Double): String {
        val lat = String.format(Locale.US, "%.4f", latitude)
        val lon = String.format(Locale.US, "%.4f", longitude)
        return "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,is_day" +
            "&daily=temperature_2m_min,temperature_2m_max,precipitation_probability_max" +
            "&timezone=Asia%2FDhaka&forecast_days=1"
    }

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fetchForDistrict(district: BdDistrict): Result<WeatherSnapshot> =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(buildForecastUrl(district.latitude, district.longitude))
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("Accept", "application/json")
                }
                val code = connection.responseCode
                if (code !in 200..299) {
                    return@withContext Result.failure(IllegalStateException("HTTP $code"))
                }
                val body = BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
                    reader.readText()
                }
                val snapshot = parseResponse(
                    districtId = district.id,
                    json = body,
                    fetchedAtEpochMs = System.currentTimeMillis()
                )
                Result.success(snapshot)
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                connection?.disconnect()
            }
        }

    fun parseResponse(
        districtId: String,
        json: String,
        fetchedAtEpochMs: Long
    ): WeatherSnapshot {
        val root = JSONObject(json)
        val current = root.getJSONObject("current")
        val daily = root.getJSONObject("daily")

        val tempC = current.getDouble("temperature_2m")
        val feelsLikeC = current.optDouble("apparent_temperature", tempC)
        val humidity = current.optInt("relative_humidity_2m", 0).coerceIn(0, 100)
        val weatherCode = current.optInt("weather_code", 0)
        val isDay = current.optInt("is_day", 1) == 1

        val minArr = daily.optJSONArray("temperature_2m_min")
        val maxArr = daily.optJSONArray("temperature_2m_max")
        val rainArr = daily.optJSONArray("precipitation_probability_max")

        val minTempC = if (minArr != null && minArr.length() > 0 && !minArr.isNull(0)) {
            minArr.getDouble(0)
        } else {
            tempC
        }
        val maxTempC = if (maxArr != null && maxArr.length() > 0 && !maxArr.isNull(0)) {
            maxArr.getDouble(0)
        } else {
            tempC
        }
        val rainChance = if (rainArr != null && rainArr.length() > 0 && !rainArr.isNull(0)) {
            rainArr.getInt(0).coerceIn(0, 100)
        } else {
            0
        }

        return WeatherSnapshot(
            districtId = districtId,
            temperatureC = tempC,
            feelsLikeC = feelsLikeC,
            minTempC = minTempC,
            maxTempC = maxTempC,
            humidityPercent = humidity,
            rainChancePercent = rainChance,
            weatherCode = weatherCode,
            isDay = isDay,
            fetchedAtEpochMs = fetchedAtEpochMs
        )
    }
}
