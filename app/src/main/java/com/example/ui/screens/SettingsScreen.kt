package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import com.example.core.config.AppVersionRegistry
import com.example.core.data.DisplayLanguage
import com.example.core.preferences.AppThemeMode
import com.example.core.reminder.ReminderKind
import com.example.core.reminder.ReminderScheduler
import com.example.core.solar.AsrMethod
import com.example.core.solar.CalculationStandard
import com.example.ui.RamadanUiState
import com.example.ui.components.MinimalCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.bilingualLabel
import com.example.ui.style.AppStyles
import com.example.ui.style.AppStyles.tabular

@Composable
fun SettingsScreen(
    uiState: RamadanUiState,
    onOpenDistrictPicker: () -> Unit,
    onLanguageChange: (DisplayLanguage) -> Unit,
    onAsrMethodChange: (AsrMethod) -> Unit,
    onCalculationStandardChange: (CalculationStandard) -> Unit,
    onMoonSightingOffsetChange: (Int) -> Unit,
    onManualOffsetChange: (Int) -> Unit,
    onSehriReminderToggle: (Boolean, Int?) -> Unit,
    onIftarReminderToggle: (Boolean, Int?) -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs = uiState.prefs
    val lang = prefs.language
    var pendingReminderKind by remember { mutableStateOf<String?>(null) }
    var notificationsAllowed by remember {
        mutableStateOf(ReminderScheduler.canPostNotifications(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsAllowed = ReminderScheduler.canPostNotifications(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun fireTestNotification() {
        val kind = if (prefs.sehriReminderEnabled && !prefs.iftarReminderEnabled) {
            ReminderKind.SEHRI
        } else {
            ReminderKind.IFTAR
        }
        val posted = ReminderScheduler.sendTestAlert(context, kind, prefs)
        val message = if (posted) {
            bilingualLabel(
                lang,
                "Test alert sent — check status bar or lock screen.",
                "টেস্ট অ্যালার্ট পাঠানো হয়েছে — স্ট্যাটাস বার বা লক স্ক্রিন দেখুন।"
            )
        } else {
            bilingualLabel(
                lang,
                "Enable notifications in System settings to see alerts.",
                "অ্যালার্ট দেখতে সিস্টেম সেটিংস থেকে নোটিফিকেশন চালু করুন।"
            )
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsAllowed = ReminderScheduler.canPostNotifications(context)
        if (granted) {
            when (pendingReminderKind) {
                "sehri" -> onSehriReminderToggle(true, null)
                "iftar" -> onIftarReminderToggle(true, null)
                "test" -> fireTestNotification()
            }
        } else if (pendingReminderKind != null) {
            Toast.makeText(
                context,
                bilingualLabel(
                    lang,
                    "Notification permission is required for alerts.",
                    "অ্যালার্টের জন্য নোটিফিকেশন অনুমতি প্রয়োজন।"
                ),
                Toast.LENGTH_SHORT
            ).show()
        }
        pendingReminderKind = null
    }

    fun requestReminder(kind: String, enable: Boolean) {
        if (!enable) {
            if (kind == "sehri") onSehriReminderToggle(false, null) else onIftarReminderToggle(false, null)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderScheduler.canPostNotifications(context)
        ) {
            pendingReminderKind = kind
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            if (kind == "sehri") onSehriReminderToggle(true, null) else onIftarReminderToggle(true, null)
        }
    }

    fun requestTestAlert() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderScheduler.canPostNotifications(context)
        ) {
            pendingReminderKind = "test"
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            fireTestNotification()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = AppStyles.MaxContentWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = AppStyles.ScreenHorizontalPadding,
                end = AppStyles.ScreenHorizontalPadding,
                top = 12.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(AppStyles.SpaceLg)
        ) {
            item {
                Column {
                    Text(
                        text = bilingualLabel(lang, "Settings", "সেটিংস"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Personalize location, calculation & reminders",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Location & Timezone Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = bilingualLabel(lang, "Region & Timezone", "জেলা ও সময় অঞ্চল"))
                    MinimalCard(
                        onClick = onOpenDistrictPicker,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_district_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppStyles.CardPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "${uiState.selectedDistrict.nameEn} (${uiState.selectedDistrict.nameBn})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${uiState.selectedDistrict.division.nameEn} · BST UTC+6 · ${uiState.selectedDistrict.offsetLabelEn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = "Change district",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Notifications / Reminders
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = bilingualLabel(lang, "Reminders", "রিমাইন্ডার"))
                    MinimalCard {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            ReminderToggleRow(
                                title = "Sehri Reminder",
                                subtitle = "${prefs.sehriLeadMinutes} minutes before Sehri ends",
                                checked = prefs.sehriReminderEnabled,
                                iconTint = MaterialTheme.colorScheme.primary,
                                leadMinuteOptions = listOf(10, 20, 30),
                                selectedLeadMinutes = prefs.sehriLeadMinutes,
                                switchTestTag = "switch_sehri_reminder",
                                onToggle = { requestReminder("sehri", it) },
                                onLeadMinutesSelect = { onSehriReminderToggle(true, it) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            ReminderToggleRow(
                                title = "Iftar Reminder",
                                subtitle = "${prefs.iftarLeadMinutes} minutes before Iftar",
                                checked = prefs.iftarReminderEnabled,
                                iconTint = MaterialTheme.colorScheme.secondary,
                                leadMinuteOptions = listOf(5, 10, 15),
                                selectedLeadMinutes = prefs.iftarLeadMinutes,
                                switchTestTag = "switch_iftar_reminder",
                                onToggle = { requestReminder("iftar", it) },
                                onLeadMinutesSelect = { onIftarReminderToggle(true, it) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            ReminderAlertFooter(
                                language = lang,
                                notificationsAllowed = notificationsAllowed,
                                onSendTestAlert = { requestTestAlert() },
                                onOpenSystemSettings = {
                                    ReminderScheduler.openSystemNotificationSettings(context)
                                }
                            )
                        }
                    }
                }
            }

            // Calculation Adjustments
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = bilingualLabel(lang, "Calculation", "হিসাব সমন্বয়"))
                    MinimalCard {
                        Column(
                            modifier = Modifier.padding(AppStyles.CardPadding),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Calculation Standard (Islamic Foundation BD vs Exact 0m)
                            SegmentedSettingGroup(
                                title = "Timing Standard",
                                options = CalculationStandard.entries.map { it to it.shortLabelEn },
                                selected = prefs.calculationStandard,
                                onSelect = onCalculationStandardChange,
                                helperText = "IFB 1448 AH keeps Fajr Azan +3m after Sehri end and Iftar +2m after sunset.",
                                optionTestTag = { "standard_${it.name.lowercase()}" }
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            // Moon sighting shift
                            SegmentedSettingGroup(
                                title = "Moon Sighting Date Shift",
                                options = listOf(-1 to "Feb 8", 0 to "Feb 9 (IFB)", 1 to "Feb 10"),
                                selected = prefs.moonSightingOffsetDays,
                                onSelect = onMoonSightingOffsetChange
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            // Asr method
                            SegmentedSettingGroup(
                                title = "Asr Juristic Method",
                                options = AsrMethod.entries.map {
                                    it to if (it == AsrMethod.HANAFI) "Hanafi (BD)" else "Shafi"
                                },
                                selected = prefs.asrMethod,
                                onSelect = onAsrMethodChange
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            // Manual minute offset stepper
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Manual Time Adjustment",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Shift Sehri/Iftar for local masjid",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onManualOffsetChange((prefs.manualMinuteOffset - 1).coerceAtLeast(-10)) },
                                        modifier = Modifier.testTag("offset_minus_button")
                                    ) {
                                        Icon(Icons.Outlined.Remove, contentDescription = "Decrease minute offset")
                                    }
                                    Text(
                                        text = "${if (prefs.manualMinuteOffset > 0) "+" else ""}${prefs.manualMinuteOffset}m",
                                        style = MaterialTheme.typography.titleSmall.tabular(),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(
                                        onClick = { onManualOffsetChange((prefs.manualMinuteOffset + 1).coerceAtMost(10)) },
                                        modifier = Modifier.testTag("offset_plus_button")
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = "Increase minute offset")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Appearance & Language
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = bilingualLabel(lang, "Appearance & Language", "থিম ও ভাষা"))
                    MinimalCard {
                        Column(
                            modifier = Modifier.padding(AppStyles.CardPadding),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SegmentedSettingGroup(
                                title = "Display Language",
                                options = DisplayLanguage.entries.map { it to it.labelEn },
                                selected = prefs.language,
                                onSelect = onLanguageChange
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            SegmentedSettingGroup(
                                title = "Theme Mode",
                                options = AppThemeMode.entries.map { it to it.labelEn },
                                selected = prefs.themeMode,
                                onSelect = onThemeModeChange
                            )
                        }
                    }
                }
            }

            // Official Islamic Foundation Source Card
            item {
                MinimalCard(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(AppVersionRegistry.OFFICIAL_SOURCE_URL)
                        )
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("official_ifb_source_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppStyles.CardPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = AppVersionRegistry.OFFICIAL_SOURCE_NAME,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Verify official 64-district PDF calendar · islamicfoundation.gov.bd",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = "Open Islamic Foundation Bangladesh website",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // About & Version Info Card (synced with AppVersionRegistry & BuildConfig)
            item {
                MinimalCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppStyles.CardPadding),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppVersionRegistry.APP_NAME,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            PillBadge(text = "v${AppVersionRegistry.VERSION_NAME}")
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Offline Ramadan 2027 (1448 AH) calendar for all 64 districts of Bangladesh · Reference: ${AppVersionRegistry.COMMITTEE_CHAIR}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bilingualLabel(lang, "Developer", "ডেভেলপার"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = AppVersionRegistry.DEVELOPER_NAME,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
