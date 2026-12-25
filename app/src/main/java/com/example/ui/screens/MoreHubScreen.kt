package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgendaCategory
import com.example.data.AgendaEvent
import com.example.data.GratitudeMood
import com.example.data.GratitudeNote
import com.example.data.PrayerTimeCalculator
import com.example.data.QuizAndDzikirData
import com.example.data.QuizResult
import com.example.data.QuizTopic
import com.example.data.UiState
import com.example.ui.components.BarakahDrawableImage
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.components.formatShortDateKey
import java.util.Calendar

enum class MoreTab(val label: String) {
    AGENDA("Agenda"),
    KUIS("Kuis"),
    SYUKUR("Syukur"),
}

@Composable
fun MoreHubScreen(
    selectedTab: MoreTab,
    onSelectTab: (MoreTab) -> Unit,
    todayKey: String,
    agendaState: UiState<List<AgendaEvent>>,
    quizResultsState: UiState<List<QuizResult>>,
    gratitudeState: UiState<List<GratitudeNote>>,
    onAddAgenda: (String, String, String, String, AgendaCategory, String, Boolean) -> Unit,
    onToggleReminder: (AgendaEvent) -> Unit,
    onDeleteAgenda: (String) -> Unit,
    onSaveQuizResult: (String, String, Int, Int, Int) -> Unit,
    onAddGratitude: (String, GratitudeMood, String) -> Unit,
    onDeleteGratitude: (String) -> Unit,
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
            MoreTab.entries.forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index, MoreTab.entries.size),
                    modifier = Modifier.testTag("more_tab_${tab.name.lowercase()}"),
                ) {
                    Text(tab.label, maxLines = 1)
                }
            }
        }

        when (selectedTab) {
            MoreTab.AGENDA -> AgendaSection(
                todayKey = todayKey,
                agendaState = agendaState,
                onAddAgenda = onAddAgenda,
                onToggleReminder = onToggleReminder,
                onDeleteAgenda = onDeleteAgenda,
            )

            MoreTab.KUIS -> QuizSection(
                quizResultsState = quizResultsState,
                onSaveQuizResult = onSaveQuizResult,
            )

            MoreTab.SYUKUR -> GratitudeSection(
                todayKey = todayKey,
                gratitudeState = gratitudeState,
                onAddGratitude = onAddGratitude,
                onDeleteGratitude = onDeleteGratitude,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgendaSection(
    todayKey: String,
    agendaState: UiState<List<AgendaEvent>>,
    onAddAgenda: (String, String, String, String, AgendaCategory, String, Boolean) -> Unit,
    onToggleReminder: (AgendaEvent) -> Unit,
    onDeleteAgenda: (String) -> Unit,
) {
    var selectedDateKey by remember { mutableStateOf(todayKey) }
    var showAddSheet by remember { mutableStateOf(false) }

    val events = (agendaState as? UiState.Success)?.data.orEmpty()
    val weekDays = remember(todayKey) {
        val shortDays = arrayOf("", "Aha", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
        (0..6).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_MONTH, offset)
            val key = PrayerTimeCalculator.formatDateKey(cal)
            Triple(key, shortDays[cal.get(Calendar.DAY_OF_WEEK)], cal.get(Calendar.DAY_OF_MONTH).toString())
        }
    }
    val eventsForSelected = remember(events, selectedDateKey) {
        events.filter { it.dateKey == selectedDateKey }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    EditorialCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            weekDays.forEach { (key, dayLabel, dayNum) ->
                                val selected = key == selectedDateKey
                                val hasEvents = events.any { it.dateKey == key }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary
                                            else Color.Transparent
                                        )
                                        .clickable { selectedDateKey = key }
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = dayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = dayNum,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    hasEvents && selected -> MaterialTheme.colorScheme.secondaryContainer
                                                    hasEvents -> MaterialTheme.colorScheme.secondary
                                                    else -> Color.Transparent
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Agenda • ${formatShortDateKey(selectedDateKey)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                if (eventsForSelected.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.CalendarMonth,
                            title = "Belum Ada Agenda di Tanggal Ini",
                            message = "Tambahkan kajian, rapat, deadline, atau jadwal keluarga agar hari lebih terstruktur.",
                        )
                    }
                } else {
                    items(eventsForSelected, key = { it.id }) { event ->
                        EditorialCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = event.startTime,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = event.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    StatusPill(
                                        text = AgendaCategory.fromRaw(event.category).label,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    if (event.location.isNotBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.Place,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                event.location,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                                Column {
                                    IconButton(onClick = { onToggleReminder(event) }) {
                                        Icon(
                                            imageVector = if (event.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                            contentDescription = "Ubah pengingat",
                                            tint = if (event.reminderEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteAgenda(event.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Hapus agenda",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddSheet = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_agenda_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Tambah agenda")
        }
    }

    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var title by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("09:00") }
        var location by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(AgendaCategory.PRIBADI) }
        var reminder by remember { mutableStateOf(true) }

        ModalBottomSheet(onDismissRequest = { showAddSheet = false }, sheetState = sheetState) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Agenda Baru", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Judul agenda") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("agenda_title_input"),
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { if (it.length <= 5) time = it },
                    label = { Text("Jam mulai (HH:MM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { if (it.length <= 120) location = it },
                    label = { Text("Lokasi / Link (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Kategori", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AgendaCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Aktifkan pengingat", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
                Button(
                    onClick = {
                        onAddAgenda(title, selectedDateKey, time, location, category, note, reminder)
                        showAddSheet = false
                    },
                    enabled = title.isNotBlank() && time.length >= 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_agenda_button"),
                ) {
                    Text("Simpan Agenda")
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun QuizSection(
    quizResultsState: UiState<List<QuizResult>>,
    onSaveQuizResult: (String, String, Int, Int, Int) -> Unit,
) {
    val results = (quizResultsState as? UiState.Success)?.data.orEmpty()
    val totalXp = results.sumOf { it.xpEarned }
    var activeTopic by remember { mutableStateOf<QuizTopic?>(null) }

    val playing = activeTopic
    if (playing != null) {
        BackHandler { activeTopic = null }
        QuizPlayerView(
            topic = playing,
            onExit = { activeTopic = null },
            onFinished = { correct, total, xp ->
                onSaveQuizResult(playing.id, playing.title, correct, total, xp)
            },
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(RoundedCornerShape(22.dp)),
            ) {
                BarakahDrawableImage(
                    resId = R.drawable.img_quiz_banner_1798210289067,
                    contentDescription = "Ilustrasi lentera kuis islami",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE00A2D2C), Color(0x880A2D2C), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    StatusPill(
                        text = "$totalXp XP Terkumpul",
                        containerColor = Color(0xFFE8BC62),
                        contentColor = Color(0xFF281B02),
                    )
                    Column {
                        Text(
                            text = "Kuis Islami & Produktivitas",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFFAF7F0),
                        )
                        Text(
                            text = "${results.size} sesi selesai • Pilih topik untuk mengasah ilmu",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE5DFCE),
                        )
                    }
                }
            }
        }

        items(QuizAndDzikirData.quizTopics, key = { it.id }) { topic ->
            val best = results.filter { it.topicId == topic.id }.maxOfOrNull { it.correctCount }
            EditorialCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activeTopic = topic }
                    .testTag("quiz_topic_${topic.id}"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Quiz,
                            contentDescription = topic.title,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(topic.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            topic.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${topic.questions.size} soal • +${topic.questions.size * topic.xpPerCorrect} XP" +
                                if (best != null) " • Terbaik: $best/${topic.questions.size}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuizPlayerView(
    topic: QuizTopic,
    onExit: () -> Unit,
    onFinished: (Int, Int, Int) -> Unit,
) {
    var questionIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val total = topic.questions.size
    if (finished) {
        val xp = correctCount * topic.xpPerCorrect
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.EmojiEvents,
                    contentDescription = "Selesai",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(44.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text("MasyaAllah, Selesai!", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                "Skor Anda: $correctCount dari $total benar (+$xp XP)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(24.dp))
            Button(onClick = onExit, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Kembali ke Daftar Kuis")
            }
        }
        return
    }

    val question = topic.questions[questionIndex]
    val answered = selectedOption != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Keluar kuis")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(topic.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Soal ${questionIndex + 1} dari $total",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        LinearProgressIndicator(
            progress = { (questionIndex + 1f) / total },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
            strokeCap = StrokeCap.Round,
        )

        EditorialCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(20.dp),
            )
        }

        question.options.forEachIndexed { idx, opt ->
            val isCorrect = idx == question.correctIndex
            val isPicked = idx == selectedOption
            val container = when {
                !answered -> MaterialTheme.colorScheme.surface
                isCorrect -> MaterialTheme.colorScheme.primaryContainer
                isPicked -> MaterialTheme.colorScheme.tertiaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            EditorialCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !answered) {
                        selectedOption = idx
                        if (isCorrect) correctCount += 1
                    },
                containerColor = container,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    if (answered && isCorrect) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Benar",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        if (answered) {
            EditorialCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            ) {
                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp),
                )
            }
            Button(
                onClick = {
                    if (questionIndex + 1 < total) {
                        questionIndex += 1
                        selectedOption = null
                    } else {
                        finished = true
                        onFinished(correctCount, total, correctCount * topic.xpPerCorrect)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Text(if (questionIndex + 1 < total) "Soal Berikutnya" else "Lihat Skor & Simpan")
            }
        } else {
            OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) {
                Text("Batal")
            }
        }
    }
}

@Composable
private fun GratitudeSection(
    todayKey: String,
    gratitudeState: UiState<List<GratitudeNote>>,
    onAddGratitude: (String, GratitudeMood, String) -> Unit,
    onDeleteGratitude: (String) -> Unit,
) {
    val notes = (gratitudeState as? UiState.Success)?.data.orEmpty()
    var content by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf(GratitudeMood.BERSYUKUR) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Tulis Jurnal Syukur Hari Ini", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GratitudeMood.entries.forEach { mood ->
                            FilterChip(
                                selected = selectedMood == mood,
                                onClick = { selectedMood = mood },
                                label = { Text(mood.label) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = content,
                        onValueChange = { if (it.length <= 600) content = it },
                        placeholder = { Text("Alhamdulillah hari ini saya bersyukur karena...") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth().testTag("gratitude_input"),
                    )
                    Button(
                        onClick = {
                            onAddGratitude(content, selectedMood, todayKey)
                            content = ""
                        },
                        enabled = content.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_gratitude_button"),
                    ) {
                        Text("Simpan Refleksi")
                    }
                }
            }
        }

        if (notes.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.EditNote,
                    title = "Jurnal Syukur Masih Kosong",
                    message = "Menulis hal sederhana yang disyukuri menumbuhkan ketenangan dan energi positif.",
                )
            }
        } else {
            items(notes, key = { it.id }) { note ->
                EditorialCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(
                                    text = GratitudeMood.fromRaw(note.mood).label,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = formatShortDateKey(note.dateKey),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(note.content, style = MaterialTheme.typography.bodyLarge)
                        }
                        IconButton(onClick = { onDeleteGratitude(note.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus catatan",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
