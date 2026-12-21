package com.example.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.config.AppVersionRegistry
import com.example.core.data.DisplayLanguage
import com.example.core.solar.AsrMethod
import com.example.core.solar.CalculationStandard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppThemeMode(val labelEn: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserPreferences(
    val selectedDistrictId: String = AppVersionRegistry.DEFAULT_DISTRICT_ID,
    val language: DisplayLanguage = DisplayLanguage.BILINGUAL,
    val asrMethod: AsrMethod = AsrMethod.HANAFI,
    val calculationStandard: CalculationStandard = CalculationStandard.ISLAMIC_FOUNDATION_BD,
    val moonSightingOffsetDays: Int = 0,
    val manualMinuteOffset: Int = 0,
    val sehriReminderEnabled: Boolean = false,
    val sehriLeadMinutes: Int = 20,
    val iftarReminderEnabled: Boolean = false,
    val iftarLeadMinutes: Int = 10,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val completedFastDays: Set<Int> = emptySet(),
    val tasbihCount: Int = 0,
    val tasbihPhraseId: String = "subhanallah",
    val hasRequestedNotificationPermission: Boolean = false,
    val cachedWeatherRaw: String? = null
)

private val Context.ramadanDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ramadan_2027_prefs"
)

/**
 * Local DataStore preferences repository for user settings, reminders, and fasting progress.
 */
class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val DISTRICT_ID = stringPreferencesKey("district_id")
        val LANGUAGE = stringPreferencesKey("language")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val CALC_STANDARD = stringPreferencesKey("calculation_standard")
        val MOON_OFFSET = intPreferencesKey("moon_offset_days")
        val MANUAL_MIN_OFFSET = intPreferencesKey("manual_minute_offset")
        val SEHRI_REMINDER = booleanPreferencesKey("sehri_reminder_enabled")
        val SEHRI_LEAD_MIN = intPreferencesKey("sehri_lead_minutes")
        val IFTAR_REMINDER = booleanPreferencesKey("iftar_reminder_enabled")
        val IFTAR_LEAD_MIN = intPreferencesKey("iftar_lead_minutes")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COMPLETED_FASTS = stringSetPreferencesKey("completed_fast_days")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_PHRASE = stringPreferencesKey("tasbih_phrase_id")
        val HAS_REQUESTED_NOTIF_PERM = booleanPreferencesKey("has_requested_notif_permission")
        val CACHED_WEATHER = stringPreferencesKey("cached_weather_snapshot")
    }

    val preferences: Flow<UserPreferences> = context.ramadanDataStore.data.map { prefs ->
        UserPreferences(
            selectedDistrictId = prefs[Keys.DISTRICT_ID] ?: AppVersionRegistry.DEFAULT_DISTRICT_ID,
            language = prefs[Keys.LANGUAGE]?.let { name ->
                DisplayLanguage.entries.firstOrNull { it.name == name }
            } ?: DisplayLanguage.BILINGUAL,
            asrMethod = prefs[Keys.ASR_METHOD]?.let { name ->
                AsrMethod.entries.firstOrNull { it.name == name }
            } ?: AsrMethod.HANAFI,
            calculationStandard = prefs[Keys.CALC_STANDARD]?.let { name ->
                CalculationStandard.entries.firstOrNull { it.name == name }
            } ?: CalculationStandard.ISLAMIC_FOUNDATION_BD,
            moonSightingOffsetDays = (prefs[Keys.MOON_OFFSET] ?: 0).coerceIn(-1, 1),
            manualMinuteOffset = (prefs[Keys.MANUAL_MIN_OFFSET] ?: 0).coerceIn(-10, 10),
            sehriReminderEnabled = prefs[Keys.SEHRI_REMINDER] ?: false,
            sehriLeadMinutes = prefs[Keys.SEHRI_LEAD_MIN] ?: 20,
            iftarReminderEnabled = prefs[Keys.IFTAR_REMINDER] ?: false,
            iftarLeadMinutes = prefs[Keys.IFTAR_LEAD_MIN] ?: 10,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                AppThemeMode.entries.firstOrNull { it.name == name }
            } ?: AppThemeMode.SYSTEM,
            completedFastDays = prefs[Keys.COMPLETED_FASTS]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet(),
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihPhraseId = prefs[Keys.TASBIH_PHRASE] ?: "subhanallah",
            hasRequestedNotificationPermission = prefs[Keys.HAS_REQUESTED_NOTIF_PERM] ?: false,
            cachedWeatherRaw = prefs[Keys.CACHED_WEATHER]
        )
    }

    suspend fun setDistrict(districtId: String) {
        context.ramadanDataStore.edit { it[Keys.DISTRICT_ID] = districtId }
    }

    suspend fun setLanguage(language: DisplayLanguage) {
        context.ramadanDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setAsrMethod(method: AsrMethod) {
        context.ramadanDataStore.edit { it[Keys.ASR_METHOD] = method.name }
    }

    suspend fun setCalculationStandard(standard: CalculationStandard) {
        context.ramadanDataStore.edit { it[Keys.CALC_STANDARD] = standard.name }
    }

    suspend fun setMoonSightingOffset(offsetDays: Int) {
        context.ramadanDataStore.edit { it[Keys.MOON_OFFSET] = offsetDays.coerceIn(-1, 1) }
    }

    suspend fun setManualMinuteOffset(offsetMinutes: Int) {
        context.ramadanDataStore.edit { it[Keys.MANUAL_MIN_OFFSET] = offsetMinutes.coerceIn(-10, 10) }
    }

    suspend fun setSehriReminder(enabled: Boolean, leadMinutes: Int? = null) {
        context.ramadanDataStore.edit {
            it[Keys.SEHRI_REMINDER] = enabled
            if (leadMinutes != null) it[Keys.SEHRI_LEAD_MIN] = leadMinutes
        }
    }

    suspend fun setIftarReminder(enabled: Boolean, leadMinutes: Int? = null) {
        context.ramadanDataStore.edit {
            it[Keys.IFTAR_REMINDER] = enabled
            if (leadMinutes != null) it[Keys.IFTAR_LEAD_MIN] = leadMinutes
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.ramadanDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun toggleFastCompleted(ramadanDay: Int) {
        context.ramadanDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_FASTS]?.toMutableSet() ?: mutableSetOf()
            val key = ramadanDay.toString()
            if (current.contains(key)) current.remove(key) else current.add(key)
            prefs[Keys.COMPLETED_FASTS] = current
        }
    }

    suspend fun setTasbihState(phraseId: String, count: Int) {
        context.ramadanDataStore.edit {
            it[Keys.TASBIH_PHRASE] = phraseId
            it[Keys.TASBIH_COUNT] = count
        }
    }

    suspend fun markNotificationPermissionRequested() {
        context.ramadanDataStore.edit {
            it[Keys.HAS_REQUESTED_NOTIF_PERM] = true
        }
    }

    suspend fun setCachedWeather(raw: String) {
        context.ramadanDataStore.edit {
            it[Keys.CACHED_WEATHER] = raw
        }
    }
}
