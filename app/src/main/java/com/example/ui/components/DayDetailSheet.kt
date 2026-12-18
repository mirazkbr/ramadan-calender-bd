package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.data.BdDistrict
import com.example.core.data.DisplayLanguage
import com.example.core.data.RamadanDay
import com.example.core.data.RamadanTimeFormatter
import com.example.ui.style.AppStyles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailSheet(
    day: RamadanDay,
    district: BdDistrict,
    language: DisplayLanguage,
    isCompleted: Boolean,
    onToggleCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = AppStyles.RadiusHero,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outline)
        }
    ) {
        DayDetailContent(
            day = day,
            district = district,
            language = language,
            isCompleted = isCompleted,
            onToggleCompleted = onToggleCompleted,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppStyles.ScreenHorizontalPadding)
                .padding(bottom = 28.dp)
        )
    }
}

/**
 * Reusable day detail content shared by the mobile ModalBottomSheet and the
 * tablet expanded two-pane Calendar view.
 */
@Composable
fun DayDetailContent(
    day: RamadanDay,
    district: BdDistrict,
    language: DisplayLanguage,
    isCompleted: Boolean,
    onToggleCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val useBnDigits = language == DisplayLanguage.BENGALI

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PillBadge(
                    text = if (useBnDigits) "${RamadanTimeFormatter.toBengaliDigits(day.ramadanNumber.toString())} রমজান"
                    else "DAY ${day.ramadanNumber}"
                )
                if (day.isOddLastTenNight) {
                    PillBadge(
                        text = "QADR NIGHT",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                if (day.isJummah) {
                    PillBadge(
                        text = "JUMMAH",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${day.weekdayFullEn}, ${day.dateShortEn} 2027",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${district.nameEn} (${district.nameBn}) · Fast ${day.fastingDurationLabel} · ${day.ashra.labelEn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SehriIftarTilePair(
            times = day.times,
            language = language,
            useBnDigits = useBnDigits,
            sehriSubLabel = "Before Fajr",
            iftarSubLabel = "At Maghrib"
        )

        PrayerScheduleCard(
            times = day.times,
            language = language,
            useBnDigits = useBnDigits,
            fajrLabelEn = if (day.times.fajrMin > day.times.sehriEndMin) {
                "Fajr Azan (+${day.times.fajrMin - day.times.sehriEndMin}m)"
            } else {
                "Fajr"
            },
            includeTahajjud = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onToggleCompleted,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = AppStyles.MinTouchTarget)
                    .testTag("toggle_fast_complete_button"),
                shape = AppStyles.RadiusPill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.primary,
                    contentColor = if (isCompleted) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isCompleted) "Fast Completed" else "Mark Fasted", maxLines = 1)
            }

            OutlinedButton(
                onClick = {
                    val shareText = buildString {
                        append("Ramadan 2027 · Day ${day.ramadanNumber} (${day.weekdayFullEn}, ${day.dateShortEn} 2027)\n")
                        append("District: ${district.nameEn} (${district.nameBn}), BST\n")
                        append("Sehri Ends: ${RamadanTimeFormatter.formatMinutes12h(day.times.sehriEndMin)}\n")
                        append("Iftar Time: ${RamadanTimeFormatter.formatMinutes12h(day.times.iftarMin)}\n")
                        append("Fajr ${RamadanTimeFormatter.formatMinutes12h(day.times.fajrMin)} · ")
                        append("Dhuhr ${RamadanTimeFormatter.formatMinutes12h(day.times.dhuhrMin)} · ")
                        append("Asr ${RamadanTimeFormatter.formatMinutes12h(day.times.asrMin)} · ")
                        append("Isha ${RamadanTimeFormatter.formatMinutes12h(day.times.ishaMin)}")
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Ramadan timetable"))
                },
                modifier = Modifier
                    .heightIn(min = AppStyles.MinTouchTarget)
                    .testTag("share_day_button"),
                shape = AppStyles.RadiusPill
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share day times",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
