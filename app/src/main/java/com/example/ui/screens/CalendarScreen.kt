package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.config.AppVersionRegistry
import com.example.core.data.AshraPhase
import com.example.core.data.DisplayLanguage
import com.example.core.data.RamadanDay
import com.example.core.data.RamadanTimeFormatter
import com.example.ui.RamadanUiState
import com.example.ui.components.DistrictSelectorChip
import com.example.ui.components.MinimalCard
import com.example.ui.components.PillBadge
import com.example.ui.components.bilingualLabel
import com.example.ui.style.AppStyles
import com.example.ui.style.AppStyles.tabular

@Composable
fun CalendarScreen(
    uiState: RamadanUiState,
    onOpenDistrictPicker: () -> Unit,
    onAshraFilterChange: (AshraPhase?) -> Unit,
    onDayClick: (RamadanDay) -> Unit,
    onToggleFastCompleted: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.prefs.language
    val useBnDigits = lang == DisplayLanguage.BENGALI
    val days = uiState.filteredSchedule
    val activeDayNumber = uiState.hero?.activeDay?.ramadanNumber
    val isCurrentlyRamadan = uiState.hero?.isCurrentlyRamadan == true
    val listState = rememberLazyListState()

    LaunchedEffect(isCurrentlyRamadan, activeDayNumber, uiState.selectedAshraFilter) {
        if (isCurrentlyRamadan && activeDayNumber != null) {
            val dayIndex = days.indexOfFirst { it.ramadanNumber == activeDayNumber }
            if (dayIndex >= 0) {
                // +3 offsets: header, filter chips, table header
                listState.animateScrollToItem((dayIndex + 2).coerceAtLeast(0))
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = AppStyles.MaxContentWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = AppStyles.ScreenHorizontalPadding,
                end = AppStyles.ScreenHorizontalPadding,
                top = 12.dp,
                bottom = 24.dp
            )
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bilingualLabel(lang, "Calendar 2027", "রমজান ক্যালেন্ডার"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${uiState.selectedDistrict.nameEn} · ${uiState.prefs.calculationStandard.shortLabelEn} · ${uiState.selectedDistrict.offsetLabelEn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    DistrictSelectorChip(
                        district = uiState.selectedDistrict,
                        language = lang,
                        onClick = onOpenDistrictPicker
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Ashra Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    item {
                        val isAllSelected = uiState.selectedAshraFilter == null
                        FilterChip(
                            selected = isAllSelected,
                            onClick = { onAshraFilterChange(null) },
                            label = { Text("All · 30") },
                            modifier = Modifier
                                .heightIn(min = AppStyles.MinTouchTarget)
                                .testTag("filter_ashra_all"),
                            colors = AppStyles.filterChipColors(),
                            border = AppStyles.filterChipBorder(isAllSelected)
                        )
                    }
                    items(AshraPhase.entries) { phase ->
                        val isSelected = uiState.selectedAshraFilter == phase
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onAshraFilterChange(if (isSelected) null else phase)
                            },
                            label = {
                                Text(
                                    if (lang == DisplayLanguage.BENGALI) "${phase.labelBn} (${phase.rangeLabel})"
                                    else "${phase.rangeLabel} · ${phase.name.lowercase().replaceFirstChar { it.uppercase() }}"
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = AppStyles.MinTouchTarget)
                                .testTag("filter_ashra_${phase.index}"),
                            colors = AppStyles.filterChipColors(),
                            border = AppStyles.filterChipBorder(isSelected)
                        )
                    }
                }
            }

            // Clean Minimal Table Header
            item(key = "table_header") {
                Surface(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(AppStyles.HairlineBorder, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.35f)
                        )
                        Text(
                            text = if (lang == DisplayLanguage.BENGALI) "সাহরী" else "SEHRI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.9f)
                        )
                        Text(
                            text = if (lang == DisplayLanguage.BENGALI) "ইফতার" else "IFTAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.9f)
                        )
                        Spacer(modifier = Modifier.width(AppStyles.MinTouchTarget))
                    }
                }
            }

            // Recycled LazyColumn rows for low-end device smoothness
            items(
                items = days,
                key = { it.ramadanNumber },
                contentType = { "calendar_day" }
            ) { day ->
                val isLast = day.ramadanNumber == days.lastOrNull()?.ramadanNumber
                val isActive = uiState.hero?.isCurrentlyRamadan == true && day.ramadanNumber == activeDayNumber
                val isCompleted = uiState.prefs.completedFastDays.contains(day.ramadanNumber)
                Surface(
                    shape = if (isLast) {
                        androidx.compose.foundation.shape.RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                    } else {
                        androidx.compose.foundation.shape.RoundedCornerShape(0.dp)
                    },
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(AppStyles.HairlineBorder, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    CalendarDayRow(
                        day = day,
                        isActive = isActive,
                        isCompleted = isCompleted,
                        useBnDigits = useBnDigits,
                        language = lang,
                        onClick = { onDayClick(day) },
                        onToggleCompleted = { onToggleFastCompleted(day.ramadanNumber) }
                    )
                }
            }

            // IFB 1448 AH Milestones Card
            item {
                Spacer(modifier = Modifier.height(14.dp))
                MinimalCard(containerColor = MaterialTheme.colorScheme.surface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppStyles.CardPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PillBadge(
                            text = if (lang == DisplayLanguage.BENGALI) AppVersionRegistry.OFFICIAL_SOURCE_NAME_BN
                            else AppVersionRegistry.OFFICIAL_SOURCE_NAME.uppercase(),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (lang == DisplayLanguage.BENGALI) "শবে কদর (সম্ভাব্য)" else "Laylatul Qadr",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (lang == DisplayLanguage.BENGALI) AppVersionRegistry.PROJECTED_QADR_DATE_BN
                                else AppVersionRegistry.PROJECTED_QADR_DATE_EN,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (lang == DisplayLanguage.BENGALI) "ঈদুল ফিতর" else "Eid-ul-Fitr",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (lang == DisplayLanguage.BENGALI) AppVersionRegistry.PROJECTED_EID_DATE_BN
                                else AppVersionRegistry.PROJECTED_EID_DATE_EN,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Legend note
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Gold star marks odd nights of the last 10 days. Tap any day for full prayer timings & Tahajjud.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayRow(
    day: RamadanDay,
    isActive: Boolean,
    isCompleted: Boolean,
    useBnDigits: Boolean,
    language: DisplayLanguage,
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    val rowBg = if (isActive) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            .heightIn(min = 56.dp)
            .testTag("calendar_day_row_${day.ramadanNumber}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Day number + Date + Badges
        Row(
            modifier = Modifier.weight(1.35f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = AppStyles.RadiusSm,
                color = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    day.isOddLastTenNight -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                },
                border = if (day.isJummah && !isActive) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                } else null,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val numStr = if (useBnDigits) {
                        RamadanTimeFormatter.toBengaliDigits(day.ramadanNumber.toString())
                    } else {
                        day.ramadanNumber.toString()
                    }
                    Text(
                        text = numStr,
                        style = MaterialTheme.typography.titleSmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isActive -> MaterialTheme.colorScheme.onPrimary
                            day.isOddLastTenNight -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = day.dateShortEn,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                    )
                    if (day.isOddLastTenNight) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "Odd night of last ten",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (language == DisplayLanguage.BENGALI) day.weekdayShortBn else day.weekdayShortEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .clip(AppStyles.RadiusPill)
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = if (language == DisplayLanguage.BENGALI) "আজ" else "TODAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    if (day.isJummah) {
                        Box(
                            modifier = Modifier
                                .clip(AppStyles.RadiusPill)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "JUM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Sehri end time
        Text(
            text = RamadanTimeFormatter.formatTimeOnly(day.times.sehriEndMin, useBnDigits),
            style = MaterialTheme.typography.titleSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.9f)
        )

        // Iftar time
        Text(
            text = RamadanTimeFormatter.formatTimeOnly(day.times.iftarMin, useBnDigits),
            style = MaterialTheme.typography.titleSmall.tabular(),
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.9f)
        )

        // Minimum 48.dp touch target IconButton for fasting completion checkmark
        IconButton(
            onClick = onToggleCompleted,
            modifier = Modifier.testTag("day_check_${day.ramadanNumber}")
        ) {
            Icon(
                imageVector = if (isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (isCompleted) "Unmark day ${day.ramadanNumber}" else "Mark day ${day.ramadanNumber} fasted",
                tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
