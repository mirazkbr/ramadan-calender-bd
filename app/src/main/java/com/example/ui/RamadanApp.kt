package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.core.data.DisplayLanguage
import com.example.core.data.RamadanDay
import com.example.core.reminder.ReminderScheduler
import com.example.ui.components.DayDetailContent
import com.example.ui.components.DayDetailSheet
import com.example.ui.components.DistrictPickerSheet
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DuaScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.style.AppStyles
import com.example.ui.theme.Ramadan2027Theme

enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", R.string.nav_today, "আজ", Icons.Filled.WbTwilight, Icons.Outlined.WbTwilight),
    CALENDAR("calendar", R.string.nav_calendar, "ক্যালেন্ডার", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    DUAS("duas", R.string.nav_duas, "দোয়া", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    SETTINGS("settings", R.string.nav_settings, "সেটিংস", Icons.Filled.Settings, Icons.Outlined.Settings);

    @Composable
    fun localizedLabel(language: DisplayLanguage): String =
        if (language == DisplayLanguage.BENGALI) labelBn else stringResource(labelRes)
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
            val useSplitCalendarPane = maxWidth >= 840.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                bottomBar = {
                    if (!useRail) {
                        CompactBottomBar(
                            currentTab = currentTab,
                            language = uiState.prefs.language,
                            onSelectTab = { currentTab = it }
                        )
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
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = dest == currentTab
                                val navLabel = dest.localizedLabel(uiState.prefs.language)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = navLabel
                                        )
                                    },
                                    label = { Text(navLabel, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("rail_${dest.route}")
                                )
                            }
                        }
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                                    onToggleFastCompleted = viewModel::toggleFastCompleted,
                                    onRefreshWeather = viewModel::refreshWeather
                                )

                                AppDestination.CALENDAR -> if (useSplitCalendarPane) {
                                    val paneDay = selectedDayForDetail
                                        ?: uiState.hero?.activeDay
                                        ?: uiState.schedule.firstOrNull()
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        CalendarScreen(
                                            uiState = uiState,
                                            onOpenDistrictPicker = { showDistrictSheet = true },
                                            onAshraFilterChange = viewModel::setAshraFilter,
                                            onDayClick = { selectedDayForDetail = it },
                                            onToggleFastCompleted = viewModel::toggleFastCompleted,
                                            modifier = Modifier.weight(1.1f)
                                        )
                                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        if (paneDay != null) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(0.9f)
                                                    .fillMaxHeight()
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(
                                                        horizontal = AppStyles.ScreenHorizontalPadding,
                                                        vertical = 20.dp
                                                    )
                                            ) {
                                                DayDetailContent(
                                                    day = paneDay,
                                                    district = uiState.selectedDistrict,
                                                    language = uiState.prefs.language,
                                                    isCompleted = uiState.prefs.completedFastDays.contains(paneDay.ramadanNumber),
                                                    onToggleCompleted = { viewModel.toggleFastCompleted(paneDay.ramadanNumber) },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    CalendarScreen(
                                        uiState = uiState,
                                        onOpenDistrictPicker = { showDistrictSheet = true },
                                        onAshraFilterChange = viewModel::setAshraFilter,
                                        onDayClick = { selectedDayForDetail = it },
                                        onToggleFastCompleted = viewModel::toggleFastCompleted
                                    )
                                }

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
                    isLocating = uiState.isLocatingDistrict,
                    onAutoDetectLocation = viewModel::detectDistrictFromLocation,
                    onSelectDistrict = { district ->
                        viewModel.selectDistrict(district.id)
                    },
                    onDismiss = {
                        showDistrictSheet = false
                    }
                )
            }

            if (!useSplitCalendarPane) {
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
}

@Composable
private fun CompactBottomBar(
    currentTab: AppDestination,
    language: DisplayLanguage,
    onSelectTab: (AppDestination) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(62.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppDestination.entries.forEach { dest ->
                    val selected = dest == currentTab
                    val navLabel = dest.localizedLabel(language)
                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = false, radius = 36.dp)
                            ) { onSelectTab(dest) }
                            .testTag("nav_${dest.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(28.dp)
                                .clip(com.example.ui.style.AppStyles.RadiusPill)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else androidx.compose.ui.graphics.Color.Transparent
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = navLabel,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = navLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
