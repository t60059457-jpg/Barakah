package com.example.data

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Exception) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

enum class TaskCategory(val label: String) {
    IBADAH("Ibadah"),
    KERJA("Kerja"),
    BELAJAR("Belajar"),
    PRIBADI("Pribadi"),
    KELUARGA("Keluarga");

    companion object {
        fun fromRaw(raw: String): TaskCategory =
            entries.firstOrNull { it.name == raw } ?: PRIBADI
    }
}

enum class TaskPriority(val label: String) {
    TINGGI("Tinggi"),
    SEDANG("Sedang"),
    RENDAH("Rendah");

    companion object {
        fun fromRaw(raw: String): TaskPriority =
            entries.firstOrNull { it.name == raw } ?: SEDANG
    }
}

enum class TransactionType(val label: String) {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran");

    companion object {
        fun fromRaw(raw: String): TransactionType =
            entries.firstOrNull { it.name == raw } ?: EXPENSE
    }
}

enum class FinanceCategory(val label: String, val isIncomeDefault: Boolean) {
    GAJI("Gaji", true),
    BISNIS("Bisnis", true),
    BONUS("Bonus", true),
    SEDEKAH("Sedekah", false),
    MAKAN("Makan", false),
    TRANSPORT("Transport", false),
    TAGIHAN("Tagihan", false),
    BELANJA("Belanja", false),
    KESEHATAN("Kesehatan", false),
    LAINNYA("Lainnya", false);

    companion object {
        fun fromRaw(raw: String): FinanceCategory =
            entries.firstOrNull { it.name == raw } ?: LAINNYA

        fun forType(type: TransactionType): List<FinanceCategory> =
            if (type == TransactionType.INCOME) listOf(GAJI, BISNIS, BONUS, LAINNYA)
            else listOf(MAKAN, SEDEKAH, TRANSPORT, TAGIHAN, BELANJA, KESEHATAN, LAINNYA)
    }
}

enum class AgendaCategory(val label: String) {
    KAJIAN("Kajian"),
    RAPAT("Rapat"),
    KELUARGA("Keluarga"),
    DEADLINE("Deadline"),
    OLAHRAGA("Olahraga"),
    PRIBADI("Pribadi");

    companion object {
        fun fromRaw(raw: String): AgendaCategory =
            entries.firstOrNull { it.name == raw } ?: PRIBADI
    }
}

enum class GratitudeMood(val label: String) {
    BERSYUKUR("Bersyukur"),
    TENANG("Tenang"),
    SEMANGAT("Semangat"),
    LELAH("Lelah"),
    REFLEKTIF("Reflektif");

    companion object {
        fun fromRaw(raw: String): GratitudeMood =
            entries.firstOrNull { it.name == raw } ?: BERSYUKUR
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val cityId: String = "jakarta",
    val dailyTaskGoal: Long = 5L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TodoTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = TaskCategory.PRIBADI.name,
    val priority: String = TaskPriority.SEDANG.name,
    val dueDateKey: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FinanceTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val amount: Long = 0L,
    val txType: String = TransactionType.EXPENSE.name,
    val category: String = FinanceCategory.MAKAN.name,
    val dateKey: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PrayerLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val subuh: Boolean = false,
    val dzuhur: Boolean = false,
    val ashar: Boolean = false,
    val maghrib: Boolean = false,
    val isya: Boolean = false,
    val dhuha: Boolean = false,
    val tahajud: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val fardhuCount: Int
        get() = listOf(subuh, dzuhur, ashar, maghrib, isya).count { it }

    val totalCount: Int
        get() = listOf(subuh, dzuhur, ashar, maghrib, isya, dhuha, tahajud).count { it }
}

@Keep
@IgnoreExtraProperties
data class QuranProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lastSurahNumber: Long = 1L,
    val lastSurahName: String = "Al-Fatihah",
    val lastAyahNumber: Long = 1L,
    val bookmarkedKeys: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DzikirState(
    @DocumentId val id: String = "",
    val userId: String = "",
    val totalCount: Long = 0L,
    val todayCount: Long = 0L,
    val currentCount: Long = 0L,
    val activePresetId: String = "subhanallah",
    val todayDateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AgendaEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val dateKey: String = "",
    val startTime: String = "09:00",
    val location: String = "",
    val category: String = AgendaCategory.PRIBADI.name,
    val note: String = "",
    val reminderEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuizResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topicId: String = "",
    val topicTitle: String = "",
    val correctCount: Long = 0L,
    val totalQuestions: Long = 1L,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GratitudeNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val content: String = "",
    val mood: String = GratitudeMood.BERSYUKUR.name,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
