package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.data.DisplayLanguage
import com.example.ui.components.bilingualLabel
import com.example.ui.style.AppStyles

@Composable
internal fun ReminderToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    iconTint: Color,
    leadMinuteOptions: List<Int>,
    selectedLeadMinutes: Int,
    switchTestTag: String,
    onToggle: (Boolean) -> Unit,
    onLeadMinutesSelect: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .clickable { onToggle(!checked) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = iconTint.copy(alpha = if (checked) 0.16f else 0.10f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onToggle,
                thumbContent = if (checked) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    }
                } else {
                    null
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedBorderColor = MaterialTheme.colorScheme.primary,
                    checkedIconColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = if (AppStyles.isDarkSurface()) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.testTag(switchTestTag)
            )
        }
        AnimatedVisibility(visible = checked) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                leadMinuteOptions.forEachIndexed { idx, mins ->
                    SegmentedButton(
                        selected = selectedLeadMinutes == mins,
                        onClick = { onLeadMinutesSelect(mins) },
                        shape = SegmentedButtonDefaults.itemShape(idx, leadMinuteOptions.size),
                        colors = AppStyles.segmentedButtonColors(),
                        modifier = Modifier.heightIn(min = AppStyles.MinTouchTarget)
                    ) {
                        Text("${mins}m before", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
internal fun <T> SegmentedSettingGroup(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    helperText: String? = null,
    optionTestTag: ((T) -> String)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { idx, (value, label) ->
                val baseModifier = Modifier.heightIn(min = AppStyles.MinTouchTarget)
                SegmentedButton(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
                    colors = AppStyles.segmentedButtonColors(),
                    modifier = if (optionTestTag != null) {
                        baseModifier.testTag(optionTestTag(value))
                    } else {
                        baseModifier
                    }
                ) {
                    Text(label, maxLines = 1)
                }
            }
        }
        if (helperText != null) {
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun ReminderAlertFooter(
    language: DisplayLanguage,
    notificationsAllowed: Boolean,
    onSendTestAlert: () -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (notificationsAllowed) {
                bilingualLabel(
                    language,
                    "Alerts appear in status bar & lock screen with sound.",
                    "অ্যালার্ট স্ট্যাটাস বার ও লক স্ক্রিনে সাউন্ডসহ দেখাবে।"
                )
            } else {
                bilingualLabel(
                    language,
                    "Allow notifications to see alerts in status bar & lock screen.",
                    "স্ট্যাটাস বার ও লক স্ক্রিনে অ্যালার্ট দেখতে নোটিফিকেশন চালু করুন।"
                )
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (notificationsAllowed) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.error
            }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onSendTestAlert,
                border = BorderStroke(AppStyles.HairlineBorder, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = AppStyles.MinTouchTarget)
                    .testTag("button_test_notification")
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                SpacerWidth(6)
                Text(
                    text = bilingualLabel(language, "Test Alert", "টেস্ট অ্যালার্ট"),
                    maxLines = 1
                )
            }
            TextButton(
                onClick = onOpenSystemSettings,
                modifier = Modifier
                    .heightIn(min = AppStyles.MinTouchTarget)
                    .testTag("button_notification_settings")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                SpacerWidth(6)
                Text(
                    text = bilingualLabel(language, "System", "সিস্টেম"),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SpacerWidth(dp: Int) {
    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(dp.dp))
}
