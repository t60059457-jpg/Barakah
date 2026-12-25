package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgendaEvent
import com.example.data.DzikirState
import com.example.data.FinanceTransaction
import com.example.data.GratitudeNote
import com.example.data.PrayerLog
import com.example.data.PrayerTimeCalculator
import com.example.data.QuizResult
import com.example.data.QuranProgress
import com.example.data.TodoTask
import com.example.data.TransactionType
import com.example.data.UiState
import com.example.ui.components.BarakahDrawableImage
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRupiah

@Composable
fun HomeScreen(
    userName: String,
    cityId: String,
    todayKey: String,
    tasksState: UiState<List<TodoTask>>,
    transactionsState: UiState<List<FinanceTransaction>>,
    prayerLogsState: UiState<List<PrayerLog>>,
    quranProgressState: UiState<QuranProgress?>,
    dzikirState: UiState<DzikirState?>,
    agendaState: UiState<List<AgendaEvent>>,
    quizResultsState: UiState<List<QuizResult>>,
    gratitudeState: UiState<List<GratitudeNote>>,
    onTogglePrayer: (String, String, Boolean, PrayerLog?) -> Unit,
    onNavigateTasks: () -> Unit,
    onNavigateFinance: () -> Unit,
    onNavigateIbadah: (IbadahTab) -> Unit,
    onNavigateMore: (MoreTab) -> Unit,
) {
    val city = remember(cityId) { PrayerTimeCalculator.cityById(cityId) }
    val schedule = remember(city) { PrayerTimeCalculator.calculateSchedule(city) }

    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val completedTasks = tasks.count { it.completed }
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val totalIncome = transactions.filter { it.txType == TransactionType.INCOME.name }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.txType == TransactionType.EXPENSE.name }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    val prayerLogs = (prayerLogsState as? UiState.Success)?.data.orEmpty()
    val todayPrayerLog = prayerLogs.firstOrNull { it.dateKey == todayKey }
    val quranProgress = (quranProgressState as? UiState.Success)?.data
    val dzikir = (dzikirState as? UiState.Success)?.data
    val agendaEvents = (agendaState as? UiState.Success)?.data.orEmpty()
    val todayAgendaCount = agendaEvents.count { it.dateKey == todayKey }
    val quizResults = (quizResultsState as? UiState.Success)?.data.orEmpty()
    val totalXp = quizResults.sumOf { it.xpEarned }
    val gratitudeNotes = (gratitudeState as? UiState.Success)?.data.orEmpty()

    val firstName = userName.substringBefore(" ").ifBlank { "Sahabat" }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Editorial Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onNavigateIbadah(IbadahTab.SHOLAT) }
                        .testTag("home_hero_prayer_card"),
                ) {
                    BarakahDrawableImage(
                        resId = R.drawable.img_hero_barakah_1798210269928,
                        contentDescription = "Latar arsitektur islami di waktu fajar",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE607382B),
                                        Color(0xB80B503E),
                                        Color(0x450B503E),
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "Assalamu'alaikum, $firstName",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color(0xFFFAF7F0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${schedule.hijriDateLabel} • ${schedule.gregorianDateLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE7DFCF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    text = "Sholat Berikutnya • ${city.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFE8BC62),
                                )
                                Text(
                                    text = "${schedule.nextPrayer.label} ${schedule.nextPrayer.timeFormatted}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFAF7F0),
                                )
                            }
                            StatusPill(
                                text = schedule.nextPrayer.countdownText,
                                containerColor = Color(0xFFE8BC62),
                                contentColor = Color(0xFF281B02),
                            )
                        }
                    }
                }
            }

            // Quick Prayer Checklist Strip
            item {
                EditorialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Sholat 5 Waktu Hari Ini",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${todayPrayerLog?.fardhuCount ?: 0}/5 selesai",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (todayPrayerLog?.fardhuCount ?: 0) / 5f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer,
                            strokeCap = StrokeCap.Round,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val fardhu = listOf(
                                Triple("subuh", "Subuh", todayPrayerLog?.subuh == true),
                                Triple("dzuhur", "Dzuhur", todayPrayerLog?.dzuhur == true),
                                Triple("ashar", "Ashar", todayPrayerLog?.ashar == true),
                                Triple("maghrib", "Maghrib", todayPrayerLog?.maghrib == true),
                                Triple("isya", "Isya", todayPrayerLog?.isya == true),
                            )
                            fardhu.forEach { (field, label, checked) ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onTogglePrayer(todayKey, field, !checked, todayPrayerLog)
                                        }
                                        .padding(vertical = 8.dp)
                                        .testTag("home_prayer_$field"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Icon(
                                        imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "$label ${if (checked) "selesai" else "belum"}",
                                        tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(24.dp),
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bento Metrics Header
            item {
                SectionHeader(
                    title = "Ringkasan Produktivitas",
                    subtitle = "Ketuk kartu untuk membuka modul secara cepat",
                )
            }

            // Row 1: To-Do & Keuangan
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BentoMetricCard(
                        icon = Icons.Rounded.CheckCircle,
                        title = "To-Do List",
                        metric = if (tasks.isEmpty()) "0 tugas" else "$completedTasks/${tasks.size}",
                        caption = if (tasks.isEmpty()) "Mulai tambah target" else "tugas selesai",
                        accentContainer = MaterialTheme.colorScheme.primaryContainer,
                        accentTint = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateTasks,
                        modifier = Modifier.weight(1f).testTag("bento_tasks"),
                    )
                    BentoMetricCard(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = "Keuangan",
                        metric = formatRupiah(balance),
                        caption = "Saldo tercatat",
                        accentContainer = MaterialTheme.colorScheme.secondaryContainer,
                        accentTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onNavigateFinance,
                        modifier = Modifier.weight(1f).testTag("bento_finance"),
                    )
                }
            }

            // Row 2: Al-Quran & Agenda
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BentoMetricCard(
                        icon = Icons.Rounded.MenuBook,
                        title = "Al-Quran",
                        metric = quranProgress?.lastSurahName ?: "Al-Fatihah",
                        caption = "Ayat ${quranProgress?.lastAyahNumber ?: 1}",
                        accentContainer = MaterialTheme.colorScheme.primaryContainer,
                        accentTint = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateIbadah(IbadahTab.QURAN) },
                        modifier = Modifier.weight(1f).testTag("bento_quran"),
                    )
                    BentoMetricCard(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "Agenda",
                        metric = "$todayAgendaCount jadwal",
                        caption = "Hari ini (${agendaEvents.size} total)",
                        accentContainer = MaterialTheme.colorScheme.tertiaryContainer,
                        accentTint = MaterialTheme.colorScheme.tertiary,
                        onClick = { onNavigateMore(MoreTab.AGENDA) },
                        modifier = Modifier.weight(1f).testTag("bento_agenda"),
                    )
                }
            }

            // Row 3: Kuis & Tasbih
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BentoMetricCard(
                        icon = Icons.Rounded.Quiz,
                        title = "Kuis Islami",
                        metric = "$totalXp XP",
                        caption = "${quizResults.size} sesi selesai",
                        accentContainer = MaterialTheme.colorScheme.secondaryContainer,
                        accentTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = { onNavigateMore(MoreTab.KUIS) },
                        modifier = Modifier.weight(1f).testTag("bento_quiz"),
                    )
                    BentoMetricCard(
                        icon = Icons.Rounded.TouchApp,
                        title = "Tasbih Digital",
                        metric = "${dzikir?.todayCount ?: 0} dzikir",
                        caption = "Total ${dzikir?.totalCount ?: 0}",
                        accentContainer = MaterialTheme.colorScheme.primaryContainer,
                        accentTint = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateIbadah(IbadahTab.TASBIH) },
                        modifier = Modifier.weight(1f).testTag("bento_tasbih"),
                    )
                }
            }

            // Gratitude / Reflection Banner Card
            item {
                EditorialCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateMore(MoreTab.SYUKUR) }
                        .testTag("home_gratitude_card"),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Jurnal Syukur & Refleksi",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (gratitudeNotes.isEmpty()) {
                                    "Tuliskan 1 nikmat yang Anda syukuri hari ini."
                                } else {
                                    "${gratitudeNotes.size} catatan syukur tersimpan • \"${gratitudeNotes.first().content}\""
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Buka jurnal syukur",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun BentoMetricCard(
    icon: ImageVector,
    title: String,
    metric: String,
    caption: String,
    accentContainer: Color,
    accentTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditorialCard(
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = metric,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
