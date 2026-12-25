package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgendaCategory
import com.example.data.AgendaEvent
import com.example.data.BarakahRepository
import com.example.data.DzikirState
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.GratitudeMood
import com.example.data.GratitudeNote
import com.example.data.PrayerLog
import com.example.data.PrayerTimeCalculator
import com.example.data.QuizResult
import com.example.data.QuranProgress
import com.example.data.TaskCategory
import com.example.data.TaskPriority
import com.example.data.TodoTask
import com.example.data.TransactionType
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BarakahViewModel(
    private val repository: BarakahRepository,
    val currentUserId: String,
    val initialDisplayName: String,
) : ViewModel() {

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfile(currentUserId, initialDisplayName)
        }
    }

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiStateFlow("Gagal memuat profil.")

    val tasksState: StateFlow<UiState<List<TodoTask>>> =
        repository.observeTasks(currentUserId).toUiStateFlow("Gagal memuat daftar tugas.")

    val transactionsState: StateFlow<UiState<List<FinanceTransaction>>> =
        repository.observeTransactions(currentUserId).toUiStateFlow("Gagal memuat data keuangan.")

    val prayerLogsState: StateFlow<UiState<List<PrayerLog>>> =
        repository.observePrayerLogs(currentUserId).toUiStateFlow("Gagal memuat catatan sholat.")

    val quranProgressState: StateFlow<UiState<QuranProgress?>> =
        repository.observeQuranProgress(currentUserId).toUiStateFlow("Gagal memuat progres Al-Quran.")

    val dzikirState: StateFlow<UiState<DzikirState?>> =
        repository.observeDzikirState(currentUserId).toUiStateFlow("Gagal memuat data tasbih.")

    val agendaState: StateFlow<UiState<List<AgendaEvent>>> =
        repository.observeAgendaEvents(currentUserId).toUiStateFlow("Gagal memuat agenda.")

    val quizResultsState: StateFlow<UiState<List<QuizResult>>> =
        repository.observeQuizResults(currentUserId).toUiStateFlow("Gagal memuat riwayat kuis.")

    val gratitudeState: StateFlow<UiState<List<GratitudeNote>>> =
        repository.observeGratitudeNotes(currentUserId).toUiStateFlow("Gagal memuat jurnal syukur.")

    private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackError, rootError)
                emit(UiState.Error(rootError.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    private fun runMutation(
        successMessage: String? = null,
        errorPrefix: String = "Terjadi kesalahan",
        action: suspend () -> Result<Unit>,
    ) {
        viewModelScope.launch {
            val result = action()
            result.onSuccess {
                if (successMessage != null) _messages.tryEmit(successMessage)
            }.onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: errorPrefix)
            }
        }
    }

    // --- Profile ---
    fun selectCity(cityId: String) {
        val city = PrayerTimeCalculator.cityById(cityId)
        runMutation(successMessage = "Kota jadwal sholat diubah ke ${city.name}") {
            repository.updateProfileCity(currentUserId, initialDisplayName, city.id)
        }
    }

    // --- Tasks ---
    fun addTask(
        title: String,
        description: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueDateKey: String,
    ) {
        runMutation(successMessage = "Tugas ditambahkan") {
            repository.addTask(currentUserId, title, description, category, priority, dueDateKey)
        }
    }

    fun updateTask(
        taskId: String,
        title: String,
        description: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueDateKey: String,
    ) {
        runMutation(successMessage = "Tugas diperbarui") {
            repository.updateTask(currentUserId, taskId, title, description, category, priority, dueDateKey)
        }
    }

    fun toggleTask(task: TodoTask) {
        runMutation {
            repository.toggleTaskCompleted(currentUserId, task.id, !task.completed)
        }
    }

    fun deleteTask(taskId: String) {
        runMutation(successMessage = "Tugas dihapus") {
            repository.deleteTask(currentUserId, taskId)
        }
    }

    // --- Finance ---
    fun addTransaction(
        title: String,
        amount: Long,
        txType: TransactionType,
        category: FinanceCategory,
        dateKey: String,
        note: String,
    ) {
        runMutation(successMessage = "Transaksi tersimpan") {
            repository.addTransaction(currentUserId, title, amount, txType, category, dateKey, note)
        }
    }

    fun updateTransaction(
        txId: String,
        title: String,
        amount: Long,
        txType: TransactionType,
        category: FinanceCategory,
        dateKey: String,
        note: String,
    ) {
        runMutation(successMessage = "Transaksi diperbarui") {
            repository.updateTransaction(currentUserId, txId, title, amount, txType, category, dateKey, note)
        }
    }

    fun deleteTransaction(txId: String) {
        runMutation(successMessage = "Transaksi dihapus") {
            repository.deleteTransaction(currentUserId, txId)
        }
    }

    // --- Prayer ---
    fun togglePrayer(dateKey: String, field: String, newValue: Boolean, existingLog: PrayerLog?) {
        runMutation {
            repository.togglePrayer(currentUserId, dateKey, field, newValue, existingLog)
        }
    }

    // --- Quran ---
    fun markLastRead(surahNumber: Int, surahName: String, ayahNumber: Int, existing: QuranProgress?) {
        runMutation(successMessage = "Terakhir baca disimpan: $surahName ayat $ayahNumber") {
            repository.saveQuranLastRead(currentUserId, surahNumber, surahName, ayahNumber, existing)
        }
    }

    fun toggleBookmark(surahNumber: Int, surahName: String, ayahNumber: Int, existing: QuranProgress?) {
        val key = "$surahNumber:$ayahNumber"
        val isRemoving = existing?.bookmarkedKeys?.contains(key) == true
        runMutation(successMessage = if (isRemoving) "Bookmark dihapus" else "Ayat ditambahkan ke bookmark") {
            repository.toggleQuranBookmark(currentUserId, surahNumber, surahName, ayahNumber, existing)
        }
    }

    // --- Dzikir / Tasbih ---
    fun saveDzikir(
        totalCount: Long,
        todayCount: Long,
        currentCount: Long,
        activePresetId: String,
        todayDateKey: String,
        exists: Boolean,
    ) {
        viewModelScope.launch {
            repository.saveDzikirState(
                userId = currentUserId,
                totalCount = totalCount,
                todayCount = todayCount,
                currentCount = currentCount,
                activePresetId = activePresetId,
                todayDateKey = todayDateKey,
                exists = exists,
            )
        }
    }

    // --- Agenda ---
    fun addAgendaEvent(
        title: String,
        dateKey: String,
        startTime: String,
        location: String,
        category: AgendaCategory,
        note: String,
        reminderEnabled: Boolean,
    ) {
        runMutation(successMessage = "Agenda ditambahkan") {
            repository.addAgendaEvent(
                currentUserId, title, dateKey, startTime, location, category, note, reminderEnabled
            )
        }
    }

    fun toggleAgendaReminder(event: AgendaEvent) {
        runMutation {
            repository.toggleAgendaReminder(currentUserId, event.id, !event.reminderEnabled)
        }
    }

    fun deleteAgendaEvent(eventId: String) {
        runMutation(successMessage = "Agenda dihapus") {
            repository.deleteAgendaEvent(currentUserId, eventId)
        }
    }

    // --- Quiz ---
    fun saveQuizAttempt(
        topicId: String,
        topicTitle: String,
        correctCount: Int,
        totalQuestions: Int,
        xpEarned: Int,
    ) {
        runMutation(successMessage = "Skor tersimpan! +$xpEarned XP") {
            repository.saveQuizResult(currentUserId, topicId, topicTitle, correctCount, totalQuestions, xpEarned)
        }
    }

    // --- Gratitude ---
    fun addGratitudeNote(content: String, mood: GratitudeMood, dateKey: String) {
        runMutation(successMessage = "Jurnal syukur tersimpan") {
            repository.addGratitudeNote(currentUserId, content, mood, dateKey)
        }
    }

    fun deleteGratitudeNote(noteId: String) {
        runMutation(successMessage = "Catatan dihapus") {
            repository.deleteGratitudeNote(currentUserId, noteId)
        }
    }

    private companion object {
        const val TAG = "BarakahVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
