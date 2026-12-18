package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.config.AppVersionRegistry
import com.example.core.data.DisplayLanguage
import com.example.core.data.DuaRegistry
import com.example.core.data.RamadanTimeFormatter
import com.example.core.solar.HeroCountdownMode
import com.example.ui.RamadanUiState
import com.example.ui.components.DistrictSelectorChip
import com.example.ui.components.HighlightTimeTile
import com.example.ui.components.MinimalCard
import com.example.ui.components.PillBadge
import com.example.ui.components.PrayerRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.bilingualLabel
import com.example.ui.style.AppStyles
import com.example.ui.style.AppStyles.tabular
import com.example.ui.theme.HeroDarkBottom
import com.example.ui.theme.HeroDarkTop
import com.example.ui.theme.HeroGold
import com.example.ui.theme.HeroGoldSoft
import com.example.ui.theme.HeroOnDark
import com.example.ui.theme.HeroOnDarkMuted

@Composable
fun TodayScreen(
    uiState: RamadanUiState,
    onOpenDistrictPicker: () -> Unit,
    onOpenCalendarTab: () -> Unit,
    onOpenDuasTab: () -> Unit,
    onToggleFastCompleted: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hero = uiState.hero ?: return
    val lang = uiState.prefs.language
    val useBnDigits = lang == DisplayLanguage.BENGALI
    val district = uiState.selectedDistrict
    val activeDay = hero.activeDay
    val ashraDua = DuaRegistry.duaForAshra(activeDay.ashra)
    val isActiveDayFasted = uiState.prefs.completedFastDays.contains(activeDay.ramadanNumber)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = AppStyles.MaxContentWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = AppStyles.ScreenHorizontalPadding,
                end = AppStyles.ScreenHorizontalPadding,
                top = 12.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(AppStyles.SpaceLg)
        ) {
            // Top bar: Minimal brand mark + District Chip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == DisplayLanguage.BENGALI) AppVersionRegistry.APP_NAME_BN
                            else AppVersionRegistry.APP_NAME,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "1448 AH · BST (UTC+6)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    DistrictSelectorChip(
                        district = district,
                        language = lang,
                        onClick = onOpenDistrictPicker
                    )
                }
            }

            // Serene Hero Countdown Card with subtle generated crescent/arch banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppStyles.RadiusHero)
                        .background(Brush.verticalGradient(listOf(HeroDarkTop, HeroDarkBottom)))
                        .testTag("hero_countdown_card")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ramadan_hero_1797613072659),
                        contentDescription = stringResource(R.string.hero_banner_desc),
                        contentScale = ContentScale.Crop,
                        alpha = 0.72f,
                        modifier = Modifier.matchParentSize()
                    )
                    // Subtle readability scrim on the left side behind text
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to HeroDarkTop.copy(alpha = 0.88f),
                                    0.58f to HeroDarkTop.copy(alpha = 0.48f),
                                    1f to Color.Transparent
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PillBadge(
                                text = if (lang == DisplayLanguage.BENGALI) hero.badgeBn else hero.badgeEn,
                                containerColor = HeroGoldSoft,
                                contentColor = HeroGold
                            )
                            PillBadge(
                                text = uiState.prefs.calculationStandard.shortLabelEn.uppercase(),
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = HeroGold
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (lang == DisplayLanguage.BENGALI) hero.titleBn else hero.titleEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = HeroOnDarkMuted
                            )
                            when (hero.mode) {
                                HeroCountdownMode.PRE_RAMADAN -> {
                                    val daysText = if (useBnDigits) {
                                        "${RamadanTimeFormatter.toBengaliDigits(hero.daysRemaining.toString())} দিন"
                                    } else {
                                        "${hero.daysRemaining} Days"
                                    }
                                    val preClock = RamadanTimeFormatter.formatCountdown(hero.countdownSeconds)
                                    Text(
                                        text = daysText,
                                        style = MaterialTheme.typography.displayLarge.tabular(),
                                        color = HeroOnDark
                                    )
                                    Text(
                                        text = if (useBnDigits) {
                                            "১ম সাহরী পর্যন্ত আরও ${RamadanTimeFormatter.toBengaliDigits(preClock)}"
                                        } else {
                                            "Live clock · $preClock to 1st Sehri"
                                        },
                                        style = MaterialTheme.typography.labelLarge.tabular(),
                                        color = HeroGold
                                    )
                                }

                                HeroCountdownMode.UNTIL_SEHRI_END,
                                HeroCountdownMode.UNTIL_IFTAR -> {
                                    val activeClock = RamadanTimeFormatter.formatCountdown(hero.countdownSeconds)
                                    Text(
                                        text = if (useBnDigits) {
                                            RamadanTimeFormatter.toBengaliDigits(activeClock)
                                        } else {
                                            activeClock
                                        },
                                        style = MaterialTheme.typography.displayLarge.tabular(),
                                        color = HeroOnDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { hero.progressFraction },
                                        modifier = Modifier
                                            .fillMaxWidth(0.75f)
                                            .height(5.dp)
                                            .clip(AppStyles.RadiusPill),
                                        color = HeroGold,
                                        trackColor = Color.White.copy(alpha = 0.2f),
                                        strokeCap = StrokeCap.Round
                                    )
                                }

                                HeroCountdownMode.POST_RAMADAN -> {
                                    Text(
                                        text = if (useBnDigits) "তাকাব্বালাল্লাহ" else "Taqabbal Allah",
                                        style = MaterialTheme.typography.displayMedium,
                                        color = HeroOnDark
                                    )
                                    Text(
                                        text = if (useBnDigits) {
                                            "${district.nameBn}-এর দৈনিক নামাজের সময়"
                                        } else {
                                            "Showing daily prayer times for ${district.nameEn}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HeroOnDarkMuted
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = HeroGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${district.nameEn} · ${district.offsetLabelEn} · Fast ${activeDay.fastingDurationLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = HeroOnDarkMuted
                            )
                        }
                    }
                }
            }

            // Sehri & Iftar summary tiles (single active countdown lives in the Hero card above)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HighlightTimeTile(
                        label = bilingualLabel(lang, "Sehri Ends", "সাহরী শেষ"),
                        subLabel = if (hero.isCurrentlyRamadan) "Day ${activeDay.ramadanNumber} · ${activeDay.dateShortEn}" else "Today · ${district.nameEn}",
                        timeText = RamadanTimeFormatter.formatMinutes12h(hero.displayTimes.sehriEndMin, useBnDigits),
                        countdownText = null,
                        isHighlighted = hero.mode == HeroCountdownMode.UNTIL_SEHRI_END ||
                            (hero.mode == HeroCountdownMode.PRE_RAMADAN && hero.isSehriNext),
                        activeBadgeText = if (useBnDigits) "পরবর্তী" else "NEXT",
                        icon = Icons.Outlined.NightsStay,
                        accentColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sehri_time_card")
                    )
                    HighlightTimeTile(
                        label = bilingualLabel(lang, "Iftar", "ইফতার"),
                        subLabel = "Maghrib · ${district.nameEn}",
                        timeText = RamadanTimeFormatter.formatMinutes12h(hero.displayTimes.iftarMin, useBnDigits),
                        countdownText = null,
                        isHighlighted = hero.mode == HeroCountdownMode.UNTIL_IFTAR ||
                            (hero.mode == HeroCountdownMode.PRE_RAMADAN && !hero.isSehriNext),
                        activeBadgeText = if (useBnDigits) "পরবর্তী" else "NEXT",
                        icon = Icons.Outlined.WbTwilight,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("iftar_time_card")
                    )
                }
            }

            // Subtle Fasting Progress Strip
            item {
                MinimalCard(
                    onClick = { onToggleFastCompleted(activeDay.ramadanNumber) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fasting_progress_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isActiveDayFasted) Icons.Outlined.CheckCircle
                                else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = "Toggle fast completed",
                                tint = if (isActiveDayFasted) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = if (hero.isCurrentlyRamadan) {
                                        if (isActiveDayFasted) "Day ${activeDay.ramadanNumber} fast completed"
                                        else "Tap to mark Day ${activeDay.ramadanNumber} fasted"
                                    } else {
                                        "Ramadan Fast Tracker"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${uiState.completedCount} of 30 fasts tracked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = AppStyles.RadiusPill,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${uiState.completedCount}/30",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Full Prayer Schedule Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = bilingualLabel(lang, "Prayer Times", "নামাজের সময়সূচি"),
                        subtitle = "${district.nameEn} · ${uiState.prefs.asrMethod.labelEn}",
                        trailing = {
                            TextButton(
                                onClick = onOpenCalendarTab,
                                modifier = Modifier
                                    .heightIn(min = AppStyles.MinTouchTarget)
                                    .testTag("see_full_calendar_button")
                            ) {
                                Text("30 Days")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = "View 30-day calendar",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    )
                    MinimalCard {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            PrayerRow(
                                nameEn = if (uiState.prefs.calculationStandard.fajrAzanBufferMin > 0) "Fajr Azan (+${uiState.prefs.calculationStandard.fajrAzanBufferMin}m)" else "Fajr",
                                nameBn = "ফজরের আজান",
                                timeText = RamadanTimeFormatter.formatMinutes12h(hero.displayTimes.fajrMin, useBnDigits),
                                language = lang,
                                icon = Icons.Outlined.NightsStay
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            PrayerRow("Sunrise", "সূর্যোদয়", RamadanTimeFormatter.formatMinutes12h(hero.displayTimes.sunriseMin, useBnDigits), lang, Icons.Outlined.WbSunny)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            PrayerRow("Dhuhr", "যোহর", RamadanTimeFormatter.formatMinutes12h(hero.displayTimes.dhuhrMin, useBnDigits), lang, Icons.Outlined.LightMode)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            PrayerRow("Asr", "আসর", RamadanTimeFormatter.formatMinutes12h(hero.displayTimes.asrMin, useBnDigits), lang, Icons.Outlined.WbSunny)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            PrayerRow("Maghrib / Iftar", "মাগরিব / ইফতার", RamadanTimeFormatter.formatMinutes12h(hero.displayTimes.maghribMin, useBnDigits), lang, Icons.Outlined.WbTwilight, isHighlighted = true)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            PrayerRow("Isha", "এশা", RamadanTimeFormatter.formatMinutes12h(hero.displayTimes.ishaMin, useBnDigits), lang, Icons.Outlined.Bedtime)
                        }
                    }
                }
            }

            // Ashra Du'a Reflection Card
            item {
                MinimalCard(
                    onClick = onOpenDuasTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(AppStyles.CardPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PillBadge(
                                text = ashraDua.titleEn.uppercase(),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "View all",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = ashraDua.arabic,
                            style = AppStyles.arabicDuaStyle(22f),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = if (lang == DisplayLanguage.BENGALI) ashraDua.translationBn else ashraDua.translationEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Footnote attribution to Islamic Foundation Bangladesh
            item {
                Text(
                    text = "Source: ${AppVersionRegistry.OFFICIAL_SOURCE_NAME} (${AppVersionRegistry.HIJRI_YEAR} AH / ${AppVersionRegistry.BUILD_YEAR}). Verified Dhaka anchors & 18° twilight standard with official Fajr (+3m) & Iftar (+2m) precautions across 64 districts. Subject to moon sighting.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                )
            }
        }
    }
}
