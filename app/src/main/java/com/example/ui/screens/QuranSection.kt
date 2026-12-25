package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.QuranData
import com.example.data.QuranProgress
import com.example.data.QuranSurah
import com.example.data.UiState
import com.example.ui.components.BarakahDrawableImage
import com.example.ui.components.EditorialCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmiriArabic

@Composable
fun QuranSection(
    quranProgressState: UiState<QuranProgress?>,
    onMarkLastRead: (Int, String, Int, QuranProgress?) -> Unit,
    onToggleBookmark: (Int, String, Int, QuranProgress?) -> Unit,
) {
    val progress = (quranProgressState as? UiState.Success)?.data
    var activeSurah by remember { mutableStateOf<QuranSurah?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var arabicFontSize by remember { mutableFloatStateOf(28f) }

    val openSurah = activeSurah
    if (openSurah != null) {
        BackHandler { activeSurah = null }
        SurahReaderView(
            surah = openSurah,
            progress = progress,
            arabicFontSize = arabicFontSize,
            onDecreaseFont = { arabicFontSize = (arabicFontSize - 2f).coerceAtLeast(20f) },
            onIncreaseFont = { arabicFontSize = (arabicFontSize + 2f).coerceAtMost(42f) },
            onBack = { activeSurah = null },
            onMarkLastRead = { ayahNum ->
                onMarkLastRead(openSurah.number, openSurah.nameLatin, ayahNum, progress)
            },
            onToggleBookmark = { ayahNum ->
                onToggleBookmark(openSurah.number, openSurah.nameLatin, ayahNum, progress)
            },
        )
        return
    }

    val filteredSurahs = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) QuranData.surahs
        else QuranData.surahs.filter {
            it.nameLatin.lowercase().contains(q) ||
                it.meaning.lowercase().contains(q) ||
                it.number.toString() == q
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable {
                        val surah = QuranData.surahByNumber(progress?.lastSurahNumber?.toInt() ?: 1)
                        activeSurah = surah
                    },
            ) {
                BarakahDrawableImage(
                    resId = R.drawable.img_quran_header_1798210290815,
                    contentDescription = "Header Al-Quran beraksen emas dan zamrud",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xD9062E23), Color(0x880B503E), Color(0x330B503E))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    StatusPill(
                        text = "Terakhir Dibaca",
                        containerColor = Color(0xFFE8BC62),
                        contentColor = Color(0xFF281B02),
                    )
                    Column {
                        Text(
                            text = progress?.lastSurahName ?: "Al-Fatihah",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFFAF7F0),
                        )
                        Text(
                            text = "Ayat ${progress?.lastAyahNumber ?: 1} • ${progress?.bookmarkedKeys?.size ?: 0} bookmark tersimpan",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE7DFCF),
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Cari surah") },
                placeholder = { Text("Cari surah atau arti (mis. Al-Ikhlas)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("quran_search_input"),
            )
        }

        items(filteredSurahs, key = { it.number }) { surah ->
            EditorialCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activeSurah = surah }
                    .testTag("surah_item_${surah.number}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = surah.number.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = surah.nameLatin,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${surah.meaning} • ${surah.revelationType} • ${surah.totalAyahCount} ayat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = surah.nameArabic,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = AmiriArabic,
                            fontSize = 22.sp,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SurahReaderView(
    surah: QuranSurah,
    progress: QuranProgress?,
    arabicFontSize: Float,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onBack: () -> Unit,
    onMarkLastRead: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("quran_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali ke daftar surah")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(surah.nameLatin, style = MaterialTheme.typography.titleMedium)
                    Text(
                        surah.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    IconButton(onClick = onDecreaseFont) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "Perkecil huruf Arab")
                    }
                    IconButton(onClick = onIncreaseFont) {
                        Icon(Icons.Rounded.TextIncrease, contentDescription = "Perbesar huruf Arab")
                    }
                }
            }
        }

        item {
            EditorialCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = surah.nameArabic,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriArabic,
                            fontSize = 32.sp,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = surah.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                    )
                    if (surah.number != 1 && surah.number != 2) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AmiriArabic,
                                fontSize = 24.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        items(surah.ayahs, key = { "${surah.number}:${it.number}" }) { ayah ->
            val key = "${surah.number}:${ayah.number}"
            val isBookmarked = progress?.bookmarkedKeys?.contains(key) == true
            val isLastRead = progress?.lastSurahNumber?.toInt() == surah.number &&
                progress.lastAyahNumber.toInt() == ayah.number

            EditorialCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = if (isLastRead) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                } else MaterialTheme.colorScheme.surface,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatusPill(
                            text = if (isLastRead) "Ayat ${ayah.number} • Terakhir Dibaca" else "Ayat ${ayah.number}",
                            containerColor = if (isLastRead) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (isLastRead) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Row {
                            IconButton(onClick = { onToggleBookmark(ayah.number) }) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (isBookmarked) "Hapus bookmark" else "Simpan bookmark",
                                    tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                onClick = { onMarkLastRead(ayah.number) },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = "Tandai terakhir baca",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "Tandai",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = ayah.arabic,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = AmiriArabic,
                            fontSize = arabicFontSize.sp,
                            lineHeight = (arabicFontSize * 1.95f).sp,
                            textDirection = TextDirection.Rtl,
                        ),
                        textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = ayah.latin,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = ayah.translation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
