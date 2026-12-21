package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FilterDrama
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.data.BdDistrict
import com.example.core.data.DisplayLanguage
import com.example.core.data.RamadanTimeFormatter
import com.example.core.weather.WeatherIconKind
import com.example.core.weather.WeatherSnapshot
import com.example.core.weather.WeatherUiState
import com.example.core.weather.WmoWeatherMapper
import com.example.ui.style.AppStyles
import com.example.ui.style.AppStyles.tabular

@Composable
fun WeatherSummaryCard(
    weatherState: WeatherUiState,
    district: BdDistrict,
    language: DisplayLanguage,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useBnDigits = language == DisplayLanguage.BENGALI
    val snapshot: WeatherSnapshot? = when (weatherState) {
        is WeatherUiState.Success -> weatherState.snapshot
        is WeatherUiState.Loading -> weatherState.cached
        is WeatherUiState.Offline -> weatherState.cached
        WeatherUiState.Idle -> null
    }
    val isLoading = weatherState is WeatherUiState.Loading
    val isStale = weatherState is WeatherUiState.Success && weatherState.isStale

    MinimalCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weather_summary_card")
    ) {
        if (snapshot == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isLoading) {
                            bilingualLabel(language, "Checking weather...", "আবহাওয়া দেখা হচ্ছে...")
                        } else {
                            bilingualLabel(language, "Weather offline", "অফলাইন · আবহাওয়া")
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isLoading) {
                            if (useBnDigits) district.nameBn else district.nameEn
                        } else {
                            bilingualLabel(
                                language,
                                "Connect to load live temperature",
                                "তাপমাত্রা দেখতে ইন্টারনেট চালু করুন"
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    modifier = Modifier.testTag("weather_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh weather",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            val condition = snapshot.condition
            val iconTint = weatherIconTint(condition.iconKind)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = iconTint.copy(alpha = 0.14f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = weatherIconVector(condition.iconKind),
                            contentDescription = condition.labelEn,
                            tint = iconTint,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${WmoWeatherMapper.formatTemp(snapshot.temperatureC, useBnDigits)}C",
                                style = MaterialTheme.typography.headlineSmall.tabular(),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = if (language == DisplayLanguage.BENGALI) condition.labelBn else condition.labelEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val districtText = if (useBnDigits) district.nameBn else district.nameEn
                        val statusSuffix = if (isStale) {
                            if (useBnDigits) " · সেভ করা তথ্য" else " · Cached"
                        } else ""
                        Text(
                            text = "$districtText$statusSuffix",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (snapshot.rainChancePercent >= 15) {
                        PillBadge(
                            text = if (useBnDigits) {
                                "বৃষ্টি ${RamadanTimeFormatter.toBengaliDigits(snapshot.rainChancePercent.toString())}%"
                            } else {
                                "Rain ${snapshot.rainChancePercent}%"
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isLoading,
                        modifier = Modifier.testTag("weather_refresh_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Refresh weather",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val humidityDigits = if (useBnDigits) {
                        RamadanTimeFormatter.toBengaliDigits(snapshot.humidityPercent.toString())
                    } else {
                        snapshot.humidityPercent.toString()
                    }
                    val minMaxValue = "${WmoWeatherMapper.formatTemp(snapshot.minTempC, useBnDigits)} / ${WmoWeatherMapper.formatTemp(snapshot.maxTempC, useBnDigits)}"
                    val feelsValue = "${WmoWeatherMapper.formatTemp(snapshot.feelsLikeC, useBnDigits)}C"
                    val humidityValue = "$humidityDigits%"

                    val compactGap = if (maxWidth < 300.dp) 6.dp else 10.dp
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(compactGap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WeatherMetricItem(
                            label = bilingualLabel(language, "Low / High", "সর্বনিম্ন / সর্বোচ্চ"),
                            value = minMaxValue,
                            modifier = Modifier.weight(1.2f)
                        )
                        WeatherMetricItem(
                            label = bilingualLabel(language, "Feels like", "অনুভূত"),
                            value = feelsValue,
                            modifier = Modifier.weight(0.95f)
                        )
                        WeatherMetricItem(
                            label = bilingualLabel(language, "Humidity", "আর্দ্রতা"),
                            value = humidityValue,
                            icon = Icons.Outlined.WaterDrop,
                            modifier = Modifier.weight(0.95f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricItem(
    label: String,
    value: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun weatherIconTint(kind: WeatherIconKind): Color = when (kind) {
    WeatherIconKind.CLEAR_DAY -> MaterialTheme.colorScheme.secondary
    WeatherIconKind.CLEAR_NIGHT,
    WeatherIconKind.PARTLY_CLOUDY,
    WeatherIconKind.RAIN,
    WeatherIconKind.STORM -> MaterialTheme.colorScheme.primary
    WeatherIconKind.CLOUDY,
    WeatherIconKind.FOG -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun weatherIconVector(kind: WeatherIconKind): ImageVector = when (kind) {
    WeatherIconKind.CLEAR_DAY -> Icons.Outlined.WbSunny
    WeatherIconKind.CLEAR_NIGHT -> Icons.Outlined.NightsStay
    WeatherIconKind.PARTLY_CLOUDY -> Icons.Outlined.WbCloudy
    WeatherIconKind.CLOUDY -> Icons.Outlined.Cloud
    WeatherIconKind.FOG -> Icons.Outlined.FilterDrama
    WeatherIconKind.RAIN -> Icons.Outlined.Grain
    WeatherIconKind.STORM -> Icons.Outlined.Thunderstorm
}
