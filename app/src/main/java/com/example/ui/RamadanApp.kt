package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.core.data.RamadanDay
import com.example.core.reminder.ReminderScheduler
import com.example.ui.components.DayDetailSheet
import com.example.ui.components.DistrictPickerSheet
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DuaScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.Ramadan2027Theme

enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", R.string.nav_today, Icons.Filled.WbTwilight, Icons.Outlined.WbTwilight),
    CALENDAR("calendar", R.string.nav_calendar, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    DUAS("duas", R.string.nav_duas, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    SETTINGS("settings", R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun RamadanApp(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppDestination.TODAY) }
    var showDistrictSheet by remember { mutableStateOf(false) }
    var selectedDayForDetail by remember { mutableStateOf<RamadanDay?>(null) }

    val firstLaunchNotifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.ensureChannels(context)
        }
    }

    LaunchedEffect(uiState.prefsLoaded) {
        if (uiState.prefsLoaded &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !uiState.prefs.hasRequestedNotificationPermission
        ) {
            viewModel.markNotificationPermissionRequested()
            if (!ReminderScheduler.canPostNotifications(context)) {
                firstLaunchNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    Ramadan2027Theme(themeMode = uiState.prefs.themeMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = dest == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = dest == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("rail_${dest.route}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Crossfade(
                            targetState = currentTab,
                            animationSpec = tween(durationMillis = 180),
                            label = "tab_crossfade"
                        ) { tab ->
                            when (tab) {
                                AppDestination.TODAY -> TodayScreen(
                                    uiState = uiState,
                                    onOpenDistrictPicker = { showDistrictSheet = true },
                                    onOpenCalendarTab = { currentTab = AppDestination.CALENDAR },
                                    onOpenDuasTab = { currentTab = AppDestination.DUAS },
                                    onToggleFastCompleted = viewModel::toggleFastCompleted
                                )

                                AppDestination.CALENDAR -> CalendarScreen(
                                    uiState = uiState,
                                    onOpenDistrictPicker = { showDistrictSheet = true },
                                    onAshraFilterChange = viewModel::setAshraFilter,
                                    onDayClick = { selectedDayForDetail = it },
                                    onToggleFastCompleted = viewModel::toggleFastCompleted
                                )

                                AppDestination.DUAS -> DuaScreen(
                                    uiState = uiState,
                                    onIncrementTasbih = viewModel::incrementTasbih,
                                    onSelectTasbihPhrase = viewModel::selectTasbihPhrase,
                                    onResetTasbih = viewModel::resetTasbih
                                )

                                AppDestination.SETTINGS -> SettingsScreen(
                                    uiState = uiState,
                                    onOpenDistrictPicker = { showDistrictSheet = true },
                                    onLanguageChange = viewModel::setLanguage,
                                    onAsrMethodChange = viewModel::setAsrMethod,
                                    onCalculationStandardChange = viewModel::setCalculationStandard,
                                    onMoonSightingOffsetChange = viewModel::setMoonSightingOffset,
                                    onManualOffsetChange = viewModel::setManualMinuteOffset,
                                    onSehriReminderToggle = { enabled, leadMin -> viewModel.setSehriReminder(enabled, leadMin) },
                                    onIftarReminderToggle = { enabled, leadMin -> viewModel.setIftarReminder(enabled, leadMin) },
                                    onThemeModeChange = viewModel::setThemeMode
                                )
                            }
                        }
                    }
                }
            }

            if (showDistrictSheet) {
                DistrictPickerSheet(
                    selectedDistrict = uiState.selectedDistrict,
                    language = uiState.prefs.language,
                    onSelectDistrict = { district ->
                        viewModel.selectDistrict(district.id)
                    },
                    onDismiss = {
                        showDistrictSheet = false
                    }
                )
            }

            selectedDayForDetail?.let { detailDay ->
                DayDetailSheet(
                    day = detailDay,
                    district = uiState.selectedDistrict,
                    language = uiState.prefs.language,
                    isCompleted = uiState.prefs.completedFastDays.contains(detailDay.ramadanNumber),
                    onToggleCompleted = { viewModel.toggleFastCompleted(detailDay.ramadanNumber) },
                    onDismiss = { selectedDayForDetail = null }
                )
            }
        }
    }
}
