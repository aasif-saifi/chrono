package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CityCatalogEntry
import com.example.model.ClockSettings
import com.example.model.WorldCity
import com.example.ui.components.HybridAnalogDigitalClock
import com.example.ui.components.WorldCityCard
import com.example.ui.theme.ChronoTextStyles
import com.example.utils.HapticHelper
import com.example.utils.TimeFormatter
import com.example.utils.WorldCityCatalog
import java.util.TimeZone

@Composable
fun ClockScreen(
    nowMillis: Long,
    worldCities: List<WorldCity>,
    settings: ClockSettings,
    onToggle24Hour: () -> Unit,
    onAddCity: (CityCatalogEntry) -> Unit,
    onRemoveCity: (Long) -> Unit,
    onMoveCityUp: (Int) -> Unit,
    onMoveCityDown: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddCitySheet by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            )
    ) {
        val isWideLayout = maxWidth >= 680.dp

        if (isWideLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    ClockHeroSection(
                        nowMillis = nowMillis,
                        settings = settings,
                        onToggle24Hour = onToggle24Hour
                    )
                }

                WorldClockColumn(
                    nowMillis = nowMillis,
                    worldCities = worldCities,
                    is24HourFormat = settings.is24HourFormat,
                    onAddCityClick = { showAddCitySheet = true },
                    onRemoveCity = onRemoveCity,
                    onMoveCityUp = onMoveCityUp,
                    onMoveCityDown = onMoveCityDown,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item(key = "clock_hero") {
                    ClockHeroSection(
                        nowMillis = nowMillis,
                        settings = settings,
                        onToggle24Hour = onToggle24Hour,
                        modifier = Modifier.widthIn(max = 520.dp)
                    )
                }

                item(key = "world_clock_header") {
                    WorldClockHeader(
                        onAddCityClick = { showAddCitySheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .padding(top = 8.dp)
                    )
                }

                if (worldCities.isEmpty()) {
                    item(key = "world_clock_empty") {
                        WorldClockEmptyState(
                            onAddCityClick = { showAddCitySheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 560.dp)
                        )
                    }
                } else {
                    itemsIndexed(
                        items = worldCities,
                        key = { _, city -> city.id }
                    ) { index, city ->
                        WorldCityCard(
                            city = city,
                            nowMillis = nowMillis,
                            is24HourFormat = settings.is24HourFormat,
                            canMoveUp = index > 0,
                            canMoveDown = index < worldCities.lastIndex,
                            onMoveUp = { onMoveCityUp(index) },
                            onMoveDown = { onMoveCityDown(index) },
                            onDelete = { onRemoveCity(city.id) },
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .animateItem()
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showAddCitySheet) {
        AddCityBottomSheet(
            nowMillis = nowMillis,
            is24HourFormat = settings.is24HourFormat,
            existingCities = worldCities,
            onSelectCity = { entry ->
                onAddCity(entry)
                showAddCitySheet = false
            },
            onDismiss = { showAddCitySheet = false }
        )
    }
}

@Composable
private fun ClockHeroSection(
    nowMillis: Long,
    settings: ClockSettings,
    onToggle24Hour: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val dateDayText = TimeFormatter.formatDateAndDay(nowMillis)
    val localZone = remember { TimeZone.getDefault() }
    val zoneDisplayName = remember(localZone) {
        localZone.getDisplayName(localZone.inDaylightTime(java.util.Date(nowMillis)), TimeZone.SHORT)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HybridAnalogDigitalClock(
            nowMillis = nowMillis,
            is24HourFormat = settings.is24HourFormat,
            showSeconds = settings.showSeconds,
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = dateDayText,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${stringResource(R.string.local_time_label)} ($zoneDisplayName)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FilterChip(
                selected = settings.is24HourFormat,
                onClick = {
                    HapticHelper.performClickHaptic(haptic)
                    onToggle24Hour()
                },
                label = {
                    Text(
                        text = if (settings.is24HourFormat) {
                            stringResource(R.string.format_24h)
                        } else {
                            stringResource(R.string.format_12h)
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                modifier = Modifier.testTag("clock_format_chip")
            )
        }
    }
}

@Composable
private fun WorldClockColumn(
    nowMillis: Long,
    worldCities: List<WorldCity>,
    is24HourFormat: Boolean,
    onAddCityClick: () -> Unit,
    onRemoveCity: (Long) -> Unit,
    onMoveCityUp: (Int) -> Unit,
    onMoveCityDown: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        WorldClockHeader(onAddCityClick = onAddCityClick)
        Spacer(modifier = Modifier.height(10.dp))
        if (worldCities.isEmpty()) {
            WorldClockEmptyState(onAddCityClick = onAddCityClick)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                itemsIndexed(
                    items = worldCities,
                    key = { _, city -> city.id }
                ) { index, city ->
                    WorldCityCard(
                        city = city,
                        nowMillis = nowMillis,
                        is24HourFormat = is24HourFormat,
                        canMoveUp = index > 0,
                        canMoveDown = index < worldCities.lastIndex,
                        onMoveUp = { onMoveCityUp(index) },
                        onMoveDown = { onMoveCityDown(index) },
                        onDelete = { onRemoveCity(city.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun WorldClockHeader(
    onAddCityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.world_clock_section),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        FilledTonalButton(
            onClick = {
                HapticHelper.performClickHaptic(haptic)
                onAddCityClick()
            },
            modifier = Modifier.testTag("add_city_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.add_city))
        }
    }
}

@Composable
private fun WorldClockEmptyState(
    onAddCityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.no_cities_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.no_cities_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            FilledTonalButton(
                onClick = onAddCityClick,
                modifier = Modifier.testTag("empty_add_city_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.add_city))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCityBottomSheet(
    nowMillis: Long,
    is24HourFormat: Boolean,
    existingCities: List<WorldCity>,
    onSelectCity: (CityCatalogEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val filteredCities = remember(query) { WorldCityCatalog.search(query) }
    val existingKeys = remember(existingCities) {
        existingCities.map { it.cityName to it.timeZoneId }.toSet()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = stringResource(R.string.add_city),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.search_cities_hint)) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(
                    items = filteredCities,
                    key = { "${it.cityName}_${it.timeZoneId}" }
                ) { entry ->
                    val alreadyAdded = (entry.cityName to entry.timeZoneId) in existingKeys
                    val tz = remember(entry.timeZoneId) { TimeZone.getTimeZone(entry.timeZoneId) }
                    val timeStr = TimeFormatter.formatTime(
                        timeMillis = nowMillis,
                        timeZone = tz,
                        is24Hour = is24HourFormat,
                        includeSeconds = false
                    )
                    val amPm = if (!is24HourFormat) TimeFormatter.formatAmPm(nowMillis, tz) else null

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !alreadyAdded) { onSelectCity(entry) }
                            .testTag("city_catalog_item_${entry.cityName}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.cityName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (alreadyAdded) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    text = entry.countryName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (alreadyAdded) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Already added",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = timeStr,
                                        style = ChronoTextStyles.TabularDigitSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (amPm != null) {
                                        Text(
                                            text = amPm,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(start = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
