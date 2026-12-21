package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.data.BdDistrict
import com.example.core.data.DisplayLanguage
import com.example.core.data.RamadanTimeFormatter
import com.example.core.solar.DailySolarTimes
import com.example.ui.style.AppStyles
import com.example.ui.style.AppStyles.tabular

@Composable
fun MinimalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .clip(AppStyles.RadiusLg)
            .clickable(onClick = onClick)
    } else {
        modifier
    }
    Surface(
        modifier = cardModifier,
        shape = AppStyles.RadiusLg,
        color = containerColor,
        border = BorderStroke(AppStyles.HairlineBorder, borderColor),
        tonalElevation = 0.dp
    ) {
        content()
    }
}

@Composable
fun DistrictSelectorChip(
    district: BdDistrict,
    language: DisplayLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = when (language) {
        DisplayLanguage.ENGLISH, DisplayLanguage.BILINGUAL -> district.nameEn
        DisplayLanguage.BENGALI -> district.nameBn
    }
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = AppStyles.MinTouchTarget)
            .testTag("district_selector_chip"),
        shape = AppStyles.RadiusPill,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(AppStyles.HairlineBorder, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = "Selected district",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = "Change district",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun PillBadge(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = AppStyles.RadiusPill,
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun HighlightTimeTile(
    label: String,
    subLabel: String?,
    timeText: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    countdownText: String? = null,
    isHighlighted: Boolean = false,
    activeBadgeText: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = AppStyles.RadiusMd,
        color = containerColor,
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else AppStyles.HairlineBorder,
            color = if (isHighlighted) accentColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isHighlighted) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isHighlighted && !activeBadgeText.isNullOrBlank()) {
                    PillBadge(
                        text = activeBadgeText,
                        containerColor = accentColor.copy(alpha = 0.14f),
                        contentColor = accentColor
                    )
                }
            }
            Text(
                text = timeText,
                style = MaterialTheme.typography.headlineMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            if (!countdownText.isNullOrBlank()) {
                Text(
                    text = countdownText,
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            if (!subLabel.isNullOrBlank()) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PrayerRow(
    nameEn: String,
    nameBn: String,
    timeText: String,
    language: DisplayLanguage,
    icon: ImageVector,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val label = when (language) {
        DisplayLanguage.ENGLISH -> nameEn
        DisplayLanguage.BENGALI -> nameBn
        DisplayLanguage.BILINGUAL -> nameEn
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(AppStyles.RadiusSm)
                    .background(
                        if (isHighlighted) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = nameEn,
                    tint = if (isHighlighted) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Medium
                )
                if (language == DisplayLanguage.BILINGUAL) {
                    Text(
                        text = nameBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Text(
            text = timeText,
            style = MaterialTheme.typography.titleSmall.tabular(),
            color = if (isHighlighted) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Returns a single concise label for UI chrome (headers, buttons, chips, tabs, metrics)
 * so BILINGUAL mode never concatenates long "EN · বাংলা" strings that break layouts.
 * Content items (PrayerRow, DuaCard, DistrictRow) show EN + BN stacked cleanly instead.
 */
fun bilingualLabel(language: DisplayLanguage, en: String, bn: String): String = when (language) {
    DisplayLanguage.ENGLISH, DisplayLanguage.BILINGUAL -> en
    DisplayLanguage.BENGALI -> bn
}

@Composable
fun ScreenHeaderBar(
    title: String,
    subtitle: String,
    district: BdDistrict,
    language: DisplayLanguage,
    onOpenDistrictPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        DistrictSelectorChip(
            district = district,
            language = language,
            onClick = onOpenDistrictPicker
        )
    }
}

@Composable
fun SehriIftarTilePair(
    times: DailySolarTimes,
    language: DisplayLanguage,
    useBnDigits: Boolean,
    sehriSubLabel: String,
    iftarSubLabel: String,
    highlightSehri: Boolean = false,
    highlightIftar: Boolean = false,
    modifier: Modifier = Modifier
) {
    val activeBadge = if (useBnDigits) "পরবর্তী" else "NEXT"
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val stackVertically = maxWidth < 300.dp
        if (stackVertically) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HighlightTimeTile(
                    label = bilingualLabel(language, "Sehri Ends", "সাহরী শেষ"),
                    subLabel = sehriSubLabel,
                    timeText = RamadanTimeFormatter.formatMinutes12h(times.sehriEndMin, useBnDigits),
                    icon = Icons.Outlined.NightsStay,
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.surface,
                    isHighlighted = highlightSehri,
                    activeBadgeText = if (highlightSehri) activeBadge else null,
                    modifier = Modifier.fillMaxWidth().testTag("sehri_time_card")
                )
                HighlightTimeTile(
                    label = bilingualLabel(language, "Iftar", "ইফতার"),
                    subLabel = iftarSubLabel,
                    timeText = RamadanTimeFormatter.formatMinutes12h(times.iftarMin, useBnDigits),
                    icon = Icons.Outlined.WbTwilight,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    containerColor = MaterialTheme.colorScheme.surface,
                    isHighlighted = highlightIftar,
                    activeBadgeText = if (highlightIftar) activeBadge else null,
                    modifier = Modifier.fillMaxWidth().testTag("iftar_time_card")
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HighlightTimeTile(
                    label = bilingualLabel(language, "Sehri Ends", "সাহরী শেষ"),
                    subLabel = sehriSubLabel,
                    timeText = RamadanTimeFormatter.formatMinutes12h(times.sehriEndMin, useBnDigits),
                    icon = Icons.Outlined.NightsStay,
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.surface,
                    isHighlighted = highlightSehri,
                    activeBadgeText = if (highlightSehri) activeBadge else null,
                    modifier = Modifier.weight(1f).testTag("sehri_time_card")
                )
                HighlightTimeTile(
                    label = bilingualLabel(language, "Iftar", "ইফতার"),
                    subLabel = iftarSubLabel,
                    timeText = RamadanTimeFormatter.formatMinutes12h(times.iftarMin, useBnDigits),
                    icon = Icons.Outlined.WbTwilight,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    containerColor = MaterialTheme.colorScheme.surface,
                    isHighlighted = highlightIftar,
                    activeBadgeText = if (highlightIftar) activeBadge else null,
                    modifier = Modifier.weight(1f).testTag("iftar_time_card")
                )
            }
        }
    }
}

@Composable
fun PrayerScheduleCard(
    times: DailySolarTimes,
    language: DisplayLanguage,
    useBnDigits: Boolean,
    fajrLabelEn: String,
    includeTahajjud: Boolean = false,
    modifier: Modifier = Modifier
) {
    MinimalCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            PrayerRow(
                nameEn = fajrLabelEn,
                nameBn = "ফজরের আজান",
                timeText = RamadanTimeFormatter.formatMinutes12h(times.fajrMin, useBnDigits),
                language = language,
                icon = Icons.Outlined.NightsStay
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            PrayerRow("Sunrise", "সূর্যোদয়", RamadanTimeFormatter.formatMinutes12h(times.sunriseMin, useBnDigits), language, Icons.Outlined.WbSunny)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            PrayerRow("Dhuhr", "যোহর", RamadanTimeFormatter.formatMinutes12h(times.dhuhrMin, useBnDigits), language, Icons.Outlined.LightMode)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            PrayerRow("Asr", "আসর", RamadanTimeFormatter.formatMinutes12h(times.asrMin, useBnDigits), language, Icons.Outlined.WbSunny)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            PrayerRow("Maghrib / Iftar", "মাগরিব / ইফতার", RamadanTimeFormatter.formatMinutes12h(times.maghribMin, useBnDigits), language, Icons.Outlined.WbTwilight, isHighlighted = true)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            PrayerRow("Isha", "এশা", RamadanTimeFormatter.formatMinutes12h(times.ishaMin, useBnDigits), language, Icons.Outlined.Bedtime)
            if (includeTahajjud) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PrayerRow("Tahajjud (Last 3rd)", "তাহাজ্জুদ", RamadanTimeFormatter.formatMinutes12h(times.tahajjudStartMin, useBnDigits), language, Icons.Outlined.NightsStay)
            }
        }
    }
}
