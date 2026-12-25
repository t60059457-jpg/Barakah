package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BarakahRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private val estimate = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Silakan masuk dengan Google terlebih dahulu.")
        check(uid == expectedUserId) { "Akun aktif berubah; operasi dibatalkan." }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.logFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- Real-time Streams ---
    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId).snapshots()
                .map { it.toObject(UserProfile::class.java, estimate) }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeTasks(userId: String): Flow<List<TodoTask>> = flow {
        val path = "users/$userId/tasks"
        emitAll(
            userDoc(userId).collection("tasks").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TodoTask::class.java, estimate)
                        .sortedWith(
                            compareBy<TodoTask> { it.completed }
                                .thenBy {
                                    when (TaskPriority.fromRaw(it.priority)) {
                                        TaskPriority.TINGGI -> 0
                                        TaskPriority.SEDANG -> 1
                                        TaskPriority.RENDAH -> 2
                                    }
                                }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeTransactions(userId: String): Flow<List<FinanceTransaction>> = flow {
        val path = "users/$userId/transactions"
        emitAll(
            userDoc(userId).collection("transactions").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FinanceTransaction::class.java, estimate)
                        .sortedWith(
                            compareByDescending<FinanceTransaction> { it.dateKey }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observePrayerLogs(userId: String): Flow<List<PrayerLog>> = flow {
        val path = "users/$userId/prayer_logs"
        emitAll(
            userDoc(userId).collection("prayer_logs").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PrayerLog::class.java, estimate)
                        .sortedByDescending { it.dateKey }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeQuranProgress(userId: String): Flow<QuranProgress?> = flow {
        val path = "users/$userId/quran_progress/state"
        emitAll(
            userDoc(userId).collection("quran_progress").document("state").snapshots()
                .map { it.toObject(QuranProgress::class.java, estimate) }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeDzikirState(userId: String): Flow<DzikirState?> = flow {
        val path = "users/$userId/dzikir_state/summary"
        emitAll(
            userDoc(userId).collection("dzikir_state").document("summary").snapshots()
                .map { it.toObject(DzikirState::class.java, estimate) }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeAgendaEvents(userId: String): Flow<List<AgendaEvent>> = flow {
        val path = "users/$userId/agenda_events"
        emitAll(
            userDoc(userId).collection("agenda_events").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AgendaEvent::class.java, estimate)
                        .sortedWith(compareBy<AgendaEvent> { it.dateKey }.thenBy { it.startTime })
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeQuizResults(userId: String): Flow<List<QuizResult>> = flow {
        val path = "users/$userId/quiz_results"
        emitAll(
            userDoc(userId).collection("quiz_results").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(QuizResult::class.java, estimate)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeGratitudeNotes(userId: String): Flow<List<GratitudeNote>> = flow {
        val path = "users/$userId/gratitude_notes"
        emitAll(
            userDoc(userId).collection("gratitude_notes").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GratitudeNote::class.java, estimate)
                        .sortedWith(
                            compareByDescending<GratitudeNote> { it.dateKey }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    // --- Profile Mutations ---
    suspend fun ensureProfile(userId: String, displayName: String, cityId: String = "jakarta"): Result<Unit> =
        mutate(OperationType.WRITE, "users/$userId") {
            val uid = requireUserId(userId)
            val ref = userDoc(uid)
            val snapshot = ref.get().await()
            if (!snapshot.exists()) {
                val cleanName = displayName.trim().take(80).ifBlank { "Sahabat Barakah" }
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "cityId" to cityId.take(40).ifBlank { "jakarta" },
                        "dailyTaskGoal" to 5L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }

    suspend fun updateProfileCity(userId: String, displayName: String, cityId: String): Result<Unit> =
        mutate(OperationType.UPDATE, "users/$userId") {
            val uid = requireUserId(userId)
            val ref = userDoc(uid)
            val snapshot = ref.get().await()
            if (snapshot.exists()) {
                ref.update(
                    mapOf(
                        "cityId" to cityId.trim().take(40).ifBlank { "jakarta" },
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName.trim().take(80).ifBlank { "Sahabat Barakah" },
                        "cityId" to cityId.trim().take(40).ifBlank { "jakarta" },
                        "dailyTaskGoal" to 5L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }

    // --- Tasks CRUD ---
    suspend fun addTask(
        userId: String,
        title: String,
        description: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueDateKey: String,
    ): Result<Unit> {
        val trimmedTitle = title.trim().take(120)
        if (trimmedTitle.isEmpty()) return Result.failure(IllegalArgumentException("Judul tugas wajib diisi."))
        val ref = userDoc(userId).collection("tasks").document()
        return mutate(OperationType.CREATE, ref.path) {
            val uid = requireUserId(userId)
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "title" to trimmedTitle,
                "category" to category.name,
                "priority" to priority.name,
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val desc = description.trim().take(400)
            if (desc.isNotEmpty()) payload["description"] = desc
            val due = dueDateKey.trim().take(20)
            if (due.isNotEmpty()) payload["dueDateKey"] = due
            ref.set(payload).await()
        }
    }

    suspend fun updateTask(
        userId: String,
        taskId: String,
        title: String,
        description: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueDateKey: String,
    ): Result<Unit> {
        val trimmedTitle = title.trim().take(120)
        if (trimmedTitle.isEmpty() || taskId.isBlank()) {
            return Result.failure(IllegalArgumentException("Judul tugas wajib diisi."))
        }
        val ref = userDoc(userId).collection("tasks").document(taskId)
        return mutate(OperationType.UPDATE, ref.path) {
            requireUserId(userId)
            val updates = mutableMapOf<String, Any>(
                "title" to trimmedTitle,
                "description" to description.trim().take(400),
                "category" to category.name,
                "priority" to priority.name,
                "dueDateKey" to dueDateKey.trim().take(20),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            ref.update(updates).await()
        }
    }

    suspend fun toggleTaskCompleted(userId: String, taskId: String, completed: Boolean): Result<Unit> {
        val ref = userDoc(userId).collection("tasks").document(taskId)
        return mutate(OperationType.UPDATE, ref.path) {
            requireUserId(userId)
            ref.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val ref = userDoc(userId).collection("tasks").document(taskId)
        return mutate(OperationType.DELETE, ref.path) {
            requireUserId(userId)
            ref.delete().await()
        }
    }

    // --- Finance CRUD ---
    suspend fun addTransaction(
        userId: String,
        title: String,
        amount: Long,
        txType: TransactionType,
        category: FinanceCategory,
        dateKey: String,
        note: String,
    ): Result<Unit> {
        val cleanTitle = title.trim().take(100)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Judul transaksi wajib diisi."))
        if (amount <= 0L || amount > 1_000_000_000_000L) {
            return Result.failure(IllegalArgumentException("Nominal harus lebih dari 0."))
        }
        val ref = userDoc(userId).collection("transactions").document()
        return mutate(OperationType.CREATE, ref.path) {
            val uid = requireUserId(userId)
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "title" to cleanTitle,
                "amount" to amount,
                "txType" to txType.name,
                "category" to category.name,
                "dateKey" to dateKey.trim().take(10),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val cleanNote = note.trim().take(300)
            if (cleanNote.isNotEmpty()) payload["note"] = cleanNote
            ref.set(payload).await()
        }
    }

    suspend fun updateTransaction(
        userId: String,
        txId: String,
        title: String,
        amount: Long,
        txType: TransactionType,
        category: FinanceCategory,
        dateKey: String,
        note: String,
    ): Result<Unit> {
        val cleanTitle = title.trim().take(100)
        if (cleanTitle.isEmpty() || txId.isBlank()) {
            return Result.failure(IllegalArgumentException("Judul transaksi wajib diisi."))
        }
        if (amount <= 0L || amount > 1_000_000_000_000L) {
            return Result.failure(IllegalArgumentException("Nominal harus lebih dari 0."))
        }
        val ref = userDoc(userId).collection("transactions").document(txId)
        return mutate(OperationType.UPDATE, ref.path) {
            requireUserId(userId)
            ref.update(
                mapOf(
                    "title" to cleanTitle,
                    "amount" to amount,
                    "txType" to txType.name,
                    "category" to category.name,
                    "dateKey" to dateKey.trim().take(10),
                    "note" to note.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun deleteTransaction(userId: String, txId: String): Result<Unit> {
        val ref = userDoc(userId).collection("transactions").document(txId)
        return mutate(OperationType.DELETE, ref.path) {
            requireUserId(userId)
            ref.delete().await()
        }
    }

    // --- Prayer Log ---
    suspend fun togglePrayer(
        userId: String,
        dateKey: String,
        prayerField: String,
        newValue: Boolean,
        existingLog: PrayerLog?,
    ): Result<Unit> {
        val allowedFields = setOf("subuh", "dzuhur", "ashar", "maghrib", "isya", "dhuha", "tahajud")
        if (prayerField !in allowedFields) return Result.failure(IllegalArgumentException("Sholat tidak valid."))
        val ref = userDoc(userId).collection("prayer_logs").document(dateKey)
        return mutate(OperationType.WRITE, ref.path) {
            val uid = requireUserId(userId)
            if (existingLog != null) {
                ref.update(
                    mapOf(
                        prayerField to newValue,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val base = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "subuh" to false,
                    "dzuhur" to false,
                    "ashar" to false,
                    "maghrib" to false,
                    "isya" to false,
                    "dhuha" to false,
                    "tahajud" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                base[prayerField] = newValue
                ref.set(base).await()
            }
        }
    }

    // --- Quran Progress ---
    suspend fun saveQuranLastRead(
        userId: String,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        existing: QuranProgress?,
    ): Result<Unit> {
        val ref = userDoc(userId).collection("quran_progress").document("state")
        return mutate(OperationType.WRITE, ref.path) {
            val uid = requireUserId(userId)
            if (existing != null) {
                ref.update(
                    mapOf(
                        "lastSurahNumber" to surahNumber.toLong(),
                        "lastSurahName" to surahName.take(60),
                        "lastAyahNumber" to ayahNumber.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "lastSurahNumber" to surahNumber.toLong(),
                        "lastSurahName" to surahName.take(60),
                        "lastAyahNumber" to ayahNumber.toLong(),
                        "bookmarkedKeys" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }
    }

    suspend fun toggleQuranBookmark(
        userId: String,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        existing: QuranProgress?,
    ): Result<Unit> {
        val key = "$surahNumber:$ayahNumber"
        val current = existing?.bookmarkedKeys ?: emptyList()
        val updated = if (key in current) {
            current.filterNot { it == key }
        } else {
            (listOf(key) + current).distinct().take(50)
        }
        val ref = userDoc(userId).collection("quran_progress").document("state")
        return mutate(OperationType.WRITE, ref.path) {
            val uid = requireUserId(userId)
            if (existing != null) {
                ref.update(
                    mapOf(
                        "bookmarkedKeys" to updated,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "lastSurahNumber" to surahNumber.toLong(),
                        "lastSurahName" to surahName.take(60),
                        "lastAyahNumber" to ayahNumber.toLong(),
                        "bookmarkedKeys" to updated,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }
    }

    // --- Dzikir / Tasbih State ---
    suspend fun saveDzikirState(
        userId: String,
        totalCount: Long,
        todayCount: Long,
        currentCount: Long,
        activePresetId: String,
        todayDateKey: String,
        exists: Boolean,
    ): Result<Unit> {
        val ref = userDoc(userId).collection("dzikir_state").document("summary")
        return mutate(OperationType.WRITE, ref.path) {
            val uid = requireUserId(userId)
            val safeTotal = totalCount.coerceIn(0L, 100_000_000L)
            val safeToday = todayCount.coerceIn(0L, 100_000L)
            val safeCurrent = currentCount.coerceIn(0L, 10_000L)
            if (exists) {
                ref.update(
                    mapOf(
                        "totalCount" to safeTotal,
                        "todayCount" to safeToday,
                        "currentCount" to safeCurrent,
                        "activePresetId" to activePresetId.take(40),
                        "todayDateKey" to todayDateKey.take(10),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "totalCount" to safeTotal,
                        "todayCount" to safeToday,
                        "currentCount" to safeCurrent,
                        "activePresetId" to activePresetId.take(40),
                        "todayDateKey" to todayDateKey.take(10),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }
    }

    // --- Agenda Events CRUD ---
    suspend fun addAgendaEvent(
        userId: String,
        title: String,
        dateKey: String,
        startTime: String,
        location: String,
        category: AgendaCategory,
        note: String,
        reminderEnabled: Boolean,
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Judul agenda wajib diisi."))
        val ref = userDoc(userId).collection("agenda_events").document()
        return mutate(OperationType.CREATE, ref.path) {
            val uid = requireUserId(userId)
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "title" to cleanTitle,
                "dateKey" to dateKey.trim().take(10),
                "startTime" to startTime.trim().ifBlank { "09:00" }.take(10),
                "category" to category.name,
                "reminderEnabled" to reminderEnabled,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val loc = location.trim().take(120)
            if (loc.isNotEmpty()) payload["location"] = loc
            val cleanNote = note.trim().take(400)
            if (cleanNote.isNotEmpty()) payload["note"] = cleanNote
            ref.set(payload).await()
        }
    }

    suspend fun toggleAgendaReminder(userId: String, eventId: String, enabled: Boolean): Result<Unit> {
        val ref = userDoc(userId).collection("agenda_events").document(eventId)
        return mutate(OperationType.UPDATE, ref.path) {
            requireUserId(userId)
            ref.update(
                mapOf(
                    "reminderEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun deleteAgendaEvent(userId: String, eventId: String): Result<Unit> {
        val ref = userDoc(userId).collection("agenda_events").document(eventId)
        return mutate(OperationType.DELETE, ref.path) {
            requireUserId(userId)
            ref.delete().await()
        }
    }

    // --- Quiz Results ---
    suspend fun saveQuizResult(
        userId: String,
        topicId: String,
        topicTitle: String,
        correctCount: Int,
        totalQuestions: Int,
        xpEarned: Int,
    ): Result<Unit> {
        val ref = userDoc(userId).collection("quiz_results").document()
        return mutate(OperationType.CREATE, ref.path) {
            val uid = requireUserId(userId)
            val safeTotal = totalQuestions.coerceIn(1, 50)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "topicId" to topicId.take(40),
                    "topicTitle" to topicTitle.take(80),
                    "correctCount" to safeCorrect.toLong(),
                    "totalQuestions" to safeTotal.toLong(),
                    "xpEarned" to xpEarned.coerceIn(0, 5000).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    // --- Gratitude Notes ---
    suspend fun addGratitudeNote(
        userId: String,
        content: String,
        mood: GratitudeMood,
        dateKey: String,
    ): Result<Unit> {
        val cleanContent = content.trim().take(600)
        if (cleanContent.isEmpty()) return Result.failure(IllegalArgumentException("Catatan syukur tidak boleh kosong."))
        val ref = userDoc(userId).collection("gratitude_notes").document()
        return mutate(OperationType.CREATE, ref.path) {
            val uid = requireUserId(userId)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "content" to cleanContent,
                    "mood" to mood.name,
                    "dateKey" to dateKey.trim().take(10),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun deleteGratitudeNote(userId: String, noteId: String): Result<Unit> {
        val ref = userDoc(userId).collection("gratitude_notes").document(noteId)
        return mutate(OperationType.DELETE, ref.path) {
            requireUserId(userId)
            ref.delete().await()
        }
    }

    private suspend fun mutate(
        operationType: OperationType,
        path: String,
        block: suspend () -> Unit,
    ): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, operationType, path)
        Result.failure(e)
    }
}
