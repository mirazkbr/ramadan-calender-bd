package com.example.ui.components

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.data.BdDistrict
import com.example.core.data.BdDivision
import com.example.core.data.DisplayLanguage
import com.example.core.data.DistrictRegistry
import com.example.core.data.RamadanTimeFormatter
import com.example.core.location.DistrictLocationHelper
import com.example.ui.style.AppStyles
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistrictPickerSheet(
    selectedDistrict: BdDistrict,
    language: DisplayLanguage,
    isLocating: Boolean,
    onAutoDetectLocation: ((Result<BdDistrict>) -> Unit) -> Unit,
    onSelectDistrict: (BdDistrict) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current
    val useBn = language == DisplayLanguage.BENGALI

    val triggerAutoLocate: () -> Unit = {
        focusManager.clearFocus()
        onAutoDetectLocation { result ->
            result
                .onSuccess { detected ->
                    val msg = if (useBn) {
                        "লোকেশন পাওয়া গেছে: ${detected.nameBn}"
                    } else {
                        "Detected: ${detected.nameEn} (${detected.nameBn})"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    onDismiss()
                }
                .onFailure {
                    val msg = if (useBn) {
                        "লোকেশন পাওয়া যায়নি। GPS চালু করুন অথবা তালিকা থেকে খুঁজুন।"
                    } else {
                        "Could not detect location. Turn on location or search manually."
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            triggerAutoLocate()
        } else {
            val msg = if (useBn) {
                "লোকেশন পারমিশন দেওয়া হয়নি — ম্যানুয়ালি জেলা নির্বাচন করুন।"
            } else {
                "Location permission denied — please select a district manually."
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    // Instant input state + 180ms debounced filter query (instant reset when cleared)
    var localQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    var localDivision by remember { mutableStateOf<BdDivision?>(null) }

    LaunchedEffect(localQuery) {
        if (localQuery.isBlank()) {
            debouncedQuery = ""
        } else {
            delay(180L)
            debouncedQuery = localQuery
        }
    }

    val results = remember(debouncedQuery, localDivision) {
        DistrictRegistry.search(debouncedQuery, localDivision)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = AppStyles.RadiusHero,
        dragHandle = {
            androidx.compose.material3.BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.outline
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .imePadding()
                .padding(horizontal = AppStyles.ScreenHorizontalPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bilingualLabel(language, "Select District", "জেলা নির্বাচন করুন"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val countLabel = if (useBn) {
                        "মোট ${RamadanTimeFormatter.toBengaliDigits(results.size.toString())}টি জেলা · বাংলাদেশ"
                    } else {
                        "${results.size} of ${DistrictRegistry.all.size} districts · Bangladesh"
                    }
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_district_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close district picker"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    if (DistrictLocationHelper.hasLocationPermission(context)) {
                        triggerAutoLocate()
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                enabled = !isLocating,
                shape = AppStyles.RadiusMd,
                border = BorderStroke(AppStyles.HairlineBorder, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = AppStyles.MinTouchTarget)
                    .testTag("auto_detect_location_button")
            ) {
                if (isLocating) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLocating) {
                        bilingualLabel(language, "Detecting your district...", "আপনার জেলা খোঁজা হচ্ছে...")
                    } else {
                        bilingualLabel(language, "Use my location (GPS)", "জিপিএস দিয়ে আমার এলাকা নিন")
                    },
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = localQuery,
                onValueChange = { localQuery = it },
                placeholder = {
                    Text(
                        if (useBn) "জেলা খুঁজুন (যেমন: নোয়াখালী, ঢাকা)"
                        else "Search district (EN / বাংলা)"
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (localQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { localQuery = "" },
                            modifier = Modifier.testTag("clear_district_search")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        debouncedQuery = localQuery
                        focusManager.clearFocus()
                    }
                ),
                shape = AppStyles.RadiusMd,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("district_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                item(key = "all_divisions") {
                    val isAllSelected = localDivision == null && localQuery.isBlank()
                    FilterChip(
                        selected = isAllSelected,
                        onClick = {
                            localDivision = null
                            localQuery = ""
                        },
                        label = { Text(if (useBn) "সব (৬৪)" else "All (64)") },
                        modifier = Modifier.heightIn(min = AppStyles.MinTouchTarget),
                        colors = AppStyles.filterChipColors(),
                        border = AppStyles.filterChipBorder(isAllSelected)
                    )
                }
                items(BdDivision.entries, key = { it.name }) { division ->
                    val isSelected = localDivision == division && localQuery.isBlank()
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            localQuery = ""
                            localDivision = if (localDivision == division) null else division
                        },
                        label = {
                            Text(if (useBn) division.nameBn else division.nameEn)
                        },
                        modifier = Modifier.heightIn(min = AppStyles.MinTouchTarget),
                        colors = AppStyles.filterChipColors(),
                        border = AppStyles.filterChipBorder(isSelected)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedContent(
                targetState = results.isEmpty(),
                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "district_results_transition"
            ) { isEmpty ->
                if (isEmpty) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = if (useBn) "কোনো জেলা পাওয়া যায়নি" else "No matching district found",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (useBn) "অন্য বানান বা ইংরেজিতে চেষ্টা করুন"
                            else "Try another spelling (e.g. Chittagong, Comilla, নোয়াখালী)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(
                            items = results,
                            key = { it.id },
                            contentType = { "district_row" }
                        ) { district ->
                            val isSelected = district.id == selectedDistrict.id
                            DistrictRow(
                                district = district,
                                isSelected = isSelected,
                                language = language,
                                onClick = {
                                    focusManager.clearFocus()
                                    onSelectDistrict(district)
                                    onDismiss()
                                }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DistrictRow(
    district: BdDistrict,
    isSelected: Boolean,
    language: DisplayLanguage,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag("district_row_${district.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (language == DisplayLanguage.BENGALI) district.nameBn else district.nameEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = buildString {
                    if (language == DisplayLanguage.BILINGUAL) append("${district.nameBn} · ")
                    append(if (language == DisplayLanguage.BENGALI) district.division.nameBn else district.division.nameEn)
                    append(" · ")
                    append(if (language == DisplayLanguage.BENGALI) district.offsetLabelBn else district.offsetLabelEn)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (isSelected) {
            Surface(
                shape = AppStyles.RadiusPill,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(AppStyles.HairlineBorder, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(16.dp)
                )
            }
        }
    }
}
