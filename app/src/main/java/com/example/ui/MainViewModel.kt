package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.AshraPhase
import com.example.core.data.BdDistrict
import com.example.core.data.DisplayLanguage
import com.example.core.data.DistrictRegistry
import com.example.core.data.RamadanCalendarRegistry
import com.example.core.data.RamadanDay
import com.example.core.location.DistrictLocationHelper
import com.example.core.preferences.AppThemeMode
import com.example.core.preferences.UserPreferences
import com.example.core.preferences.UserPreferencesStore
import com.example.core.reminder.ReminderScheduler
import com.example.core.solar.AsrMethod
import com.example.core.solar.CalculationStandard
import com.example.core.solar.CountdownEngine
import com.example.core.solar.HeroSnapshot
import com.example.core.weather.OpenMeteoWeatherClient
import com.example.core.weather.WeatherSnapshot
import com.example.core.weather.WeatherUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class ScheduleKey(
    val districtId: String,
    val moonSightingOffsetDays: Int,
    val asrMethod: AsrMethod,
    val standard: CalculationStandard,
    val manualOffsetMinutes: Int
)

private data class CachedSchedule(
    val district: BdDistrict,
    val schedule: List<RamadanDay>
)

data class RamadanUiState(
    val prefs: UserPreferences = UserPreferences(),
    val selectedDistrict: BdDistrict = DistrictRegistry.defaultDistrict,
    val schedule: List<RamadanDay> = emptyList(),
    val filteredSchedule: List<RamadanDay> = emptyList(),
    val hero: HeroSnapshot? = null,
    val selectedAshraFilter: AshraPhase? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val prefsLoaded: Boolean = false,
    val weatherState: WeatherUiState = WeatherUiState.Idle,
    val isLocatingDistrict: Boolean = false
) {
    val completedCount: Int
        get() = prefs.completedFastDays.size
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsStore = UserPreferencesStore(application)
    private val ashraFilterFlow = MutableStateFlow<AshraPhase?>(null)
    private val tickerFlow = MutableStateFlow(System.currentTimeMillis())
    private val weatherStateFlow = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    private val locatingFlow = MutableStateFlow(false)

    /**
     * Recomputes the 30-day schedule ONLY when calculation inputs actually change —
     * never on the 1-second countdown ticker.
     */
    private val cachedScheduleFlow = prefsStore.preferences
        .map { prefs ->
            ScheduleKey(
                districtId = prefs.selectedDistrictId,
                moonSightingOffsetDays = prefs.moonSightingOffsetDays,
                asrMethod = prefs.asrMethod,
                standard = prefs.calculationStandard,
                manualOffsetMinutes = prefs.manualMinuteOffset
            )
        }
        .distinctUntilChanged()
        .map { key ->
            val district = DistrictRegistry.findById(key.districtId)
            val schedule = RamadanCalendarRegistry.buildSchedule(
                district = district,
                moonSightingOffsetDays = key.moonSightingOffsetDays,
                asrMethod = key.asrMethod,
                standard = key.standard,
                manualOffsetMinutes = key.manualOffsetMinutes
            )
            CachedSchedule(district = district, schedule = schedule)
        }

    val uiState: StateFlow<RamadanUiState> = combine(
        prefsStore.preferences,
        cachedScheduleFlow,
        ashraFilterFlow,
        tickerFlow,
        combine(weatherStateFlow, locatingFlow) { w, loc -> w to loc }
    ) { prefs, cached, ashraFilter, nowMs, weatherAndLoc ->
        val filtered = if (ashraFilter == null) cached.schedule
        else cached.schedule.filter { it.ashra == ashraFilter }

        val hero = CountdownEngine.compute(
            nowMs = nowMs,
            district = cached.district,
            schedule = cached.schedule,
            asrMethod = prefs.asrMethod,
            standard = prefs.calculationStandard,
            manualOffsetMinutes = prefs.manualMinuteOffset
        )

        RamadanUiState(
            prefs = prefs,
            selectedDistrict = cached.district,
            schedule = cached.schedule,
            filteredSchedule = filtered,
            hero = hero,
            selectedAshraFilter = ashraFilter,
            nowMillis = nowMs,
            prefsLoaded = true,
            weatherState = weatherAndLoc.first,
            isLocatingDistrict = weatherAndLoc.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = run {
            val initialPrefs = UserPreferences()
            val district = DistrictRegistry.defaultDistrict
            val schedule = RamadanCalendarRegistry.buildSchedule(district)
            val nowMs = System.currentTimeMillis()
            RamadanUiState(
                prefs = initialPrefs,
                selectedDistrict = district,
                schedule = schedule,
                filteredSchedule = schedule,
                hero = CountdownEngine.compute(nowMs, district, schedule),
                nowMillis = nowMs
            )
        }
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                tickerFlow.value = System.currentTimeMillis()
            }
        }
        viewModelScope.launch {
            prefsStore.preferences
                .map { it.selectedDistrictId }
                .distinctUntilChanged()
                .collect { districtId ->
                    loadWeatherForDistrict(DistrictRegistry.findById(districtId), force = false)
                }
        }
    }

    fun selectDistrict(districtId: String) {
        viewModelScope.launch {
            prefsStore.setDistrict(districtId)
            val updated = uiState.value.prefs.copy(selectedDistrictId = districtId)
            ReminderScheduler.syncReminders(getApplication(), updated)
        }
    }

    fun refreshWeather() {
        val district = uiState.value.selectedDistrict
        viewModelScope.launch {
            loadWeatherForDistrict(district, force = true)
        }
    }

    fun detectDistrictFromLocation(onResult: (Result<BdDistrict>) -> Unit) {
        if (locatingFlow.value) return
        locatingFlow.value = true
        viewModelScope.launch {
            try {
                val result = DistrictLocationHelper.detectNearestDistrict(getApplication())
                result.onSuccess { district ->
                    selectDistrict(district.id)
                }
                onResult(result)
            } finally {
                locatingFlow.value = false
            }
        }
    }

    private suspend fun loadWeatherForDistrict(district: BdDistrict, force: Boolean) {
        val currentPrefs = prefsStore.preferences.first()
        val cached = WeatherSnapshot.deserialize(currentPrefs.cachedWeatherRaw)
            ?.takeIf { it.districtId == district.id }
        val now = System.currentTimeMillis()
        val cacheFresh = cached != null && (now - cached.fetchedAtEpochMs) < OpenMeteoWeatherClient.CACHE_MAX_AGE_MS

        if (!force && cacheFresh) {
            weatherStateFlow.value = WeatherUiState.Success(cached, isStale = false)
            return
        }

        if (!OpenMeteoWeatherClient.isNetworkAvailable(getApplication())) {
            weatherStateFlow.value = if (cached != null) {
                WeatherUiState.Success(cached, isStale = true)
            } else {
                WeatherUiState.Offline(null)
            }
            return
        }

        weatherStateFlow.value = WeatherUiState.Loading(cached)
        OpenMeteoWeatherClient.fetchForDistrict(district)
            .onSuccess { fresh ->
                prefsStore.setCachedWeather(fresh.serialize())
                weatherStateFlow.value = WeatherUiState.Success(fresh, isStale = false)
            }
            .onFailure {
                weatherStateFlow.value = if (cached != null) {
                    WeatherUiState.Success(cached, isStale = true)
                } else {
                    WeatherUiState.Offline(null)
                }
            }
    }

    fun setAshraFilter(phase: AshraPhase?) {
        ashraFilterFlow.value = phase
    }

    fun setLanguage(language: DisplayLanguage) {
        viewModelScope.launch {
            prefsStore.setLanguage(language)
            val updated = uiState.value.prefs.copy(language = language)
            ReminderScheduler.syncReminders(getApplication(), updated)
        }
    }

    fun setAsrMethod(method: AsrMethod) {
        viewModelScope.launch {
            prefsStore.setAsrMethod(method)
            val updated = uiState.value.prefs.copy(asrMethod = method)
            ReminderScheduler.syncReminders(getApplication(), updated)
        }
    }

    fun setCalculationStandard(standard: CalculationStandard) {
        viewModelScope.launch {
            prefsStore.setCalculationStandard(standard)
            val updated = uiState.value.prefs.copy(calculationStandard = standard)
            ReminderScheduler.syncReminders(getApplication(), updated)
        }
    }

    fun setMoonSightingOffset(offsetDays: Int) {
        viewModelScope.launch { prefsStore.setMoonSightingOffset(offsetDays) }
    }

    fun setManualMinuteOffset(offsetMinutes: Int) {
        viewModelScope.launch {
            prefsStore.setManualMinuteOffset(offsetMinutes)
            val updated = uiState.value.prefs.copy(manualMinuteOffset = offsetMinutes)
            ReminderScheduler.syncReminders(getApplication(), updated)
        }
    }

    fun setSehriReminder(enabled: Boolean, leadMinutes: Int? = null) {
        viewModelScope.launch {
            prefsStore.setSehriReminder(enabled, leadMinutes)
            val updated = uiState.value.prefs.copy(
                sehriReminderEnabled = enabled,
                sehriLeadMinutes = leadMinutes ?: uiState.value.prefs.sehriLeadMinutes
            )
            ReminderScheduler.syncReminders(getApplication(), updated)
        }
    }

    fun setIftarReminder(enabled: Boolean, leadMinutes: Int? = null) {
        viewModelScope.launch {
            prefsStore.setIftarReminder(enabled, leadMinutes)
            val updated = uiState.value.prefs.copy(
                iftarReminderEnabled = enabled,
                iftarLeadMinutes = leadMinutes ?: uiState.value.prefs.iftarLeadMinutes
            )
            ReminderScheduler.syncReminders(getApplication(), updated)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsStore.setThemeMode(mode) }
    }

    fun toggleFastCompleted(ramadanDay: Int) {
        viewModelScope.launch { prefsStore.toggleFastCompleted(ramadanDay) }
    }

    fun incrementTasbih(phraseId: String) {
        val current = uiState.value.prefs
        val nextCount = if (current.tasbihPhraseId == phraseId) current.tasbihCount + 1 else 1
        viewModelScope.launch { prefsStore.setTasbihState(phraseId, nextCount) }
    }

    fun selectTasbihPhrase(phraseId: String) {
        viewModelScope.launch { prefsStore.setTasbihState(phraseId, 0) }
    }

    fun resetTasbih() {
        viewModelScope.launch { prefsStore.setTasbihState(uiState.value.prefs.tasbihPhraseId, 0) }
    }

    fun markNotificationPermissionRequested() {
        viewModelScope.launch { prefsStore.markNotificationPermissionRequested() }
    }
}
