package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.data.DisplayLanguage
import com.example.core.data.DuaItem
import com.example.core.data.DuaRegistry
import com.example.core.data.RamadanTimeFormatter
import com.example.ui.RamadanUiState
import com.example.ui.components.MinimalCard
import com.example.ui.components.PillBadge
import com.example.ui.components.bilingualLabel
import com.example.ui.style.AppStyles
import com.example.ui.style.AppStyles.tabular
import kotlinx.coroutines.launch

private enum class DuaScreenMode { TASBIH, DUAS }

@Composable
fun DuaScreen(
    uiState: RamadanUiState,
    onIncrementTasbih: (String) -> Unit,
    onSelectTasbihPhrase: (String) -> Unit,
    onResetTasbih: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val lang = uiState.prefs.language
    val useBnDigits = lang == DisplayLanguage.BENGALI
    val tabs = DuaScreenMode.entries
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })

    val activePhrase = remember(uiState.prefs.tasbihPhraseId) {
        DuaRegistry.tasbihPhrases.firstOrNull { it.id == uiState.prefs.tasbihPhraseId }
            ?: DuaRegistry.tasbihPhrases.first()
    }
    val count = uiState.prefs.tasbihCount
    val target = activePhrase.defaultTarget.coerceAtLeast(1)
    val cycleProgress by animateFloatAsState(
        targetValue = if (count > 0 && count % target == 0) 1f
        else (count % target).toFloat() / target.toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
        label = "tasbih_ring_progress"
    )
    val roundsCompleted = count / target
    val pulseScale by animateFloatAsState(
        targetValue = if (count > 0 && count % target == 0) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "tasbih_pulse"
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = AppStyles.MaxContentWidth)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = AppStyles.ScreenHorizontalPadding, end = AppStyles.ScreenHorizontalPadding, top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = bilingualLabel(lang, "Du'as & Dhikr", "দোয়া ও জিকির"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = bilingualLabel(
                            lang,
                            "Swipe left or right between Tasbih & Du'as",
                            "ডানে-বামে সোয়াইপ করে তসবিহ ও দোয়া বদলান"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, tab ->
                        val label = when (tab) {
                            DuaScreenMode.TASBIH -> bilingualLabel(lang, "Tasbih", "তসবিহ")
                            DuaScreenMode.DUAS -> bilingualLabel(lang, "Du'as", "দোয়া")
                        }
                        SegmentedButton(
                            selected = pagerState.currentPage == idx,
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(idx)
                                }
                            },
                            shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                            colors = AppStyles.segmentedButtonColors(),
                            modifier = Modifier
                                .heightIn(min = AppStyles.MinTouchTarget)
                                .testTag("dua_tab_${tab.name.lowercase()}")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            // Smooth swipeable HorizontalPager synced with the segmented toggle above
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                beyondViewportPageCount = 1
            ) { page ->
                when (tabs[page]) {
                    DuaScreenMode.TASBIH -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val isCompactHeight = maxHeight < 440.dp
                            val ringSize = if (isCompactHeight) 118.dp else 144.dp
                            val buttonSize = if (isCompactHeight) 100.dp else 124.dp
                            val minViewportHeight = maxHeight
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .heightIn(min = minViewportHeight)
                                    .padding(
                                        start = AppStyles.ScreenHorizontalPadding,
                                        end = AppStyles.ScreenHorizontalPadding,
                                        bottom = 24.dp
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Top display zone
                                Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(vertical = 2.dp)
                                ) {
                                    items(DuaRegistry.tasbihPhrases, key = { it.id }) { phrase ->
                                        val isSelected = phrase.id == activePhrase.id
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { onSelectTasbihPhrase(phrase.id) },
                                            label = {
                                                Text(
                                                    if (lang == DisplayLanguage.BENGALI) phrase.labelBn
                                                    else phrase.labelEn
                                                )
                                            },
                                            modifier = Modifier.heightIn(min = AppStyles.MinTouchTarget),
                                            colors = AppStyles.filterChipColors(),
                                            border = AppStyles.filterChipBorder(isSelected)
                                        )
                                    }
                                }

                                MinimalCard(containerColor = MaterialTheme.colorScheme.surface) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            PillBadge(
                                                text = if (useBnDigits) {
                                                    "চক্র ${RamadanTimeFormatter.toBengaliDigits(roundsCompleted.toString())}"
                                                } else {
                                                    "Round $roundsCompleted"
                                                }
                                            )
                                            IconButton(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onResetTasbih()
                                                },
                                                modifier = Modifier.testTag("tasbih_reset_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Refresh,
                                                    contentDescription = "Reset Tasbih counter",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = activePhrase.arabic,
                                            style = AppStyles.arabicDuaStyle(28f),
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = if (lang == DisplayLanguage.BENGALI) activePhrase.labelBn
                                            else activePhrase.labelEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            // Lower-center compact circular button with progress ring (prevents accidental edge touches)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(top = 16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(ringSize)
                                        .scale(pulseScale),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        progress = { cycleProgress },
                                        modifier = Modifier.fillMaxSize(),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        strokeWidth = 5.dp,
                                        strokeCap = StrokeCap.Round
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .size(buttonSize)
                                            .clip(CircleShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onIncrementTasbih(activePhrase.id)
                                            }
                                            .testTag("tasbih_tap_button"),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            val countText = if (useBnDigits) {
                                                RamadanTimeFormatter.toBengaliDigits(count.toString())
                                            } else {
                                                count.toString()
                                            }
                                            val targetText = if (useBnDigits) {
                                                "/ ${RamadanTimeFormatter.toBengaliDigits(target.toString())}"
                                            } else {
                                                "of $target"
                                            }
                                            Text(
                                                text = countText,
                                                style = MaterialTheme.typography.displaySmall.tabular(),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            Text(
                                                text = targetText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = bilingualLabel(
                                        lang,
                                        "Tap the circle to count",
                                        "গণনা করতে বৃত্তে ট্যাপ করুন"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        }
                    }

                    DuaScreenMode.DUAS -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = AppStyles.ScreenHorizontalPadding,
                                end = AppStyles.ScreenHorizontalPadding,
                                top = 2.dp,
                                bottom = 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(AppStyles.SpaceLg)
                        ) {
                            items(DuaRegistry.allDuas, key = { it.id }) { dua ->
                                DuaCard(
                                    dua = dua,
                                    language = lang,
                                    onCopy = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText(
                                            dua.titleEn,
                                            "${dua.arabic}\n${dua.transliteration}\n${dua.translationEn}\n${dua.translationBn}"
                                        )
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(
                                            context,
                                            if (lang == DisplayLanguage.BENGALI) "দোয়া কপি হয়েছে" else "Du'a copied",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onShare = {
                                        val text = "${dua.titleEn} (${dua.titleBn})\n\n${dua.arabic}\n\n${dua.transliteration}\n\n${dua.translationEn}\n${dua.translationBn}\n— ${dua.reference}"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, text)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share Du'a"))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuaCard(
    dua: DuaItem,
    language: DisplayLanguage,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    MinimalCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppStyles.CardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == DisplayLanguage.BENGALI) dua.titleBn else dua.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (language == DisplayLanguage.BILINGUAL) {
                        Text(
                            text = dua.titleBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy ${dua.titleEn}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share ${dua.titleEn}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppStyles.RadiusSm)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = dua.arabic,
                    style = AppStyles.arabicDuaStyle(23f),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(
                text = dua.transliteration,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.primary
            )

            if (language != DisplayLanguage.BENGALI) {
                Text(
                    text = dua.translationEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (language != DisplayLanguage.ENGLISH) {
                Text(
                    text = dua.translationBn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = dua.reference,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
