package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DzikirState
import com.example.data.PrayerLog
import com.example.data.PrayerTimeCalculator
import com.example.data.QuranProgress
import com.example.data.UiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.StatusPill

enum class IbadahTab(val label: String) {
    SHOLAT("Sholat"),
    QURAN("Al-Quran"),
    TASBIH("Tasbih"),
}

@Composable
fun IbadahScreen(
    selectedTab: IbadahTab,
    onSelectTab: (IbadahTab) -> Unit,
    cityId: String,
    todayKey: String,
    prayerLogsState: UiState<List<PrayerLog>>,
    quranProgressState: UiState<QuranProgress?>,
    dzikirState: UiState<DzikirState?>,
    onSelectCity: (String) -> Unit,
    onTogglePrayer: (String, String, Boolean, PrayerLog?) -> Unit,
    onMarkLastRead: (Int, String, Int, QuranProgress?) -> Unit,
    onToggleBookmark: (Int, String, Int, QuranProgress?) -> Unit,
    onSaveDzikir: (Long, Long, Long, String, String, Boolean) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            IbadahTab.entries.forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index, IbadahTab.entries.size),
                    modifier = Modifier.testTag("ibadah_tab_${tab.name.lowercase()}"),
                ) {
                    Text(tab.label, maxLines = 1)
                }
            }
        }

        when (selectedTab) {
            IbadahTab.SHOLAT -> SholatSection(
                cityId = cityId,
                todayKey = todayKey,
                prayerLogsState = prayerLogsState,
                onSelectCity = onSelectCity,
                onTogglePrayer = onTogglePrayer,
            )

            IbadahTab.QURAN -> QuranSection(
                quranProgressState = quranProgressState,
                onMarkLastRead = onMarkLastRead,
                onToggleBookmark = onToggleBookmark,
            )

            IbadahTab.TASBIH -> TasbihSection(
                todayKey = todayKey,
                dzikirState = dzikirState,
                onSaveDzikir = onSaveDzikir,
            )
        }
    }
}

@Composable
private fun SholatSection(
    cityId: String,
    todayKey: String,
    prayerLogsState: UiState<List<PrayerLog>>,
    onSelectCity: (String) -> Unit,
    onTogglePrayer: (String, String, Boolean, PrayerLog?) -> Unit,
) {
    var showCityDialog by remember { mutableStateOf(false) }

    val city = remember(cityId) { PrayerTimeCalculator.cityById(cityId) }
    val schedule = remember(city) { PrayerTimeCalculator.calculateSchedule(city) }
    val logs = (prayerLogsState as? UiState.Success)?.data.orEmpty()
    val todayLog = logs.firstOrNull { it.dateKey == todayKey }
    val fullDaysCount = logs.count { it.fardhuCount == 5 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Next Prayer Hero
        item {
            EditorialCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primary,
                borderColor = MaterialTheme.colorScheme.primary,
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = schedule.hijriDateLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            )
                            Text(
                                text = schedule.gregorianDateLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                            )
                        }
                        Surface(
                            onClick = { showCityDialog = true },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                            modifier = Modifier.testTag("select_city_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = "Pilih kota",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${city.name} (${city.timezoneLabel})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Menuju Sholat ${schedule.nextPrayer.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = schedule.nextPrayer.timeFormatted,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        StatusPill(
                            text = schedule.nextPrayer.countdownText,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { (todayLog?.fardhuCount ?: 0) / 5f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                        strokeCap = StrokeCap.Round,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Wajib hari ini: ${todayLog?.fardhuCount ?: 0}/5 • Total hari penuh tercatat: $fullDaysCount hari",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    )
                }
            }
        }

        // Schedule & Checkable List
        items(schedule.entries, key = { it.key }) { entry ->
            val checked = when (entry.key) {
                "subuh" -> todayLog?.subuh == true
                "dzuhur" -> todayLog?.dzuhur == true
                "ashar" -> todayLog?.ashar == true
                "maghrib" -> todayLog?.maghrib == true
                "isya" -> todayLog?.isya == true
                else -> false
            }
            val isNext = entry.isFardhu && entry.label == schedule.nextPrayer.label

            EditorialCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (entry.isFardhu) {
                            Modifier.clickable {
                                onTogglePrayer(todayKey, entry.key, !checked, todayLog)
                            }
                        } else Modifier
                    ),
                containerColor = if (isNext) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                } else MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (entry.isFardhu) {
                        Icon(
                            imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (checked) "${entry.label} selesai" else "${entry.label} belum selesai",
                            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(26.dp),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (entry.isFardhu) "Sholat Wajib" else "Waktu Terbit Matahari",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = entry.timeFormatted,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        // Sunnah Prayers
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Amalan Sholat Sunnah",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SunnahToggleCard(
                    title = "Sholat Dhuha",
                    subtitle = "Pagi penuh berkah",
                    checked = todayLog?.dhuha == true,
                    onClick = { onTogglePrayer(todayKey, "dhuha", !(todayLog?.dhuha == true), todayLog) },
                    modifier = Modifier.weight(1f).testTag("toggle_dhuha"),
                )
                SunnahToggleCard(
                    title = "Tahajud",
                    subtitle = "Sepertiga malam",
                    checked = todayLog?.tahajud == true,
                    onClick = { onTogglePrayer(todayKey, "tahajud", !(todayLog?.tahajud == true), todayLog) },
                    modifier = Modifier.weight(1f).testTag("toggle_tahajud"),
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("Pilih Kota Jadwal Sholat") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(PrayerTimeCalculator.cities, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(item.id)
                                    showCityDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = item.id == cityId,
                                onClick = {
                                    onSelectCity(item.id)
                                    showCityDialog = false
                                },
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${item.province} • ${item.timezoneLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("Tutup") }
            },
        )
    }
}

@Composable
private fun SunnahToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditorialCard(
        modifier = modifier.clickable(onClick = onClick),
        containerColor = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        else MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = title,
                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
