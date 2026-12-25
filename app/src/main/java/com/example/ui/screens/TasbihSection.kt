package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DzikirState
import com.example.data.QuizAndDzikirData
import com.example.data.UiState
import com.example.ui.components.EditorialCard
import com.example.ui.theme.AmiriArabic

@Composable
fun TasbihSection(
    todayKey: String,
    dzikirState: UiState<DzikirState?>,
    onSaveDzikir: (Long, Long, Long, String, String, Boolean) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val remote = (dzikirState as? UiState.Success)?.data
    val remoteExists = remote != null

    var activePresetId by remember(remote?.activePresetId) {
        mutableStateOf(remote?.activePresetId?.ifBlank { "subhanallah" } ?: "subhanallah")
    }
    var localCurrent by remember(remote?.currentCount) { mutableLongStateOf(remote?.currentCount ?: 0L) }
    var localToday by remember(remote?.todayCount, remote?.todayDateKey) {
        mutableLongStateOf(if (remote?.todayDateKey == todayKey) remote.todayCount else 0L)
    }
    var localTotal by remember(remote?.totalCount) { mutableLongStateOf(remote?.totalCount ?: 0L) }

    val preset = remember(activePresetId) {
        QuizAndDzikirData.dzikirPresets.firstOrNull { it.id == activePresetId }
            ?: QuizAndDzikirData.dzikirPresets.first()
    }
    val rawProgress = if (preset.targetCount > 0) {
        (localCurrent.toFloat() % preset.targetCount) / preset.targetCount
    } else 0f
    val arcProgress by animateFloatAsState(
        targetValue = if (localCurrent > 0L && localCurrent % preset.targetCount == 0L) 1f else rawProgress,
        animationSpec = spring(stiffness = 300f),
        label = "tasbih_arc",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuizAndDzikirData.dzikirPresets.forEach { item ->
                FilterChip(
                    selected = activePresetId == item.id,
                    onClick = {
                        activePresetId = item.id
                        localCurrent = 0L
                        onSaveDzikir(localTotal, localToday, 0L, item.id, todayKey, remoteExists)
                    },
                    label = { Text("${item.title} (${item.targetCount}x)") },
                )
            }
        }

        EditorialCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = preset.arabic,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = AmiriArabic,
                        fontSize = 34.sp,
                        lineHeight = 52.sp,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = preset.latin,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = preset.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Tactile Circular Counter
        val trackColor = MaterialTheme.colorScheme.surfaceVariant
        val activeColor = MaterialTheme.colorScheme.primary
        val goldColor = MaterialTheme.colorScheme.secondary

        Box(
            modifier = Modifier
                .size(230.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = androidx.compose.material3.ripple(bounded = true),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        localCurrent += 1L
                        localToday += 1L
                        localTotal += 1L
                        onSaveDzikir(localTotal, localToday, localCurrent, activePresetId, todayKey, remoteExists)
                    },
                )
                .testTag("tasbih_tap_circle"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke,
                )
                drawArc(
                    color = if (arcProgress >= 1f) goldColor else activeColor,
                    startAngle = -90f,
                    sweepAngle = 360f * arcProgress,
                    useCenter = false,
                    style = stroke,
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.size(172.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = localCurrent.toString(),
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 48.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Target ${preset.targetCount}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Ketuk untuk dzikir",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            EditorialCard(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Hari Ini", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        localToday.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            EditorialCard(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Total Dzikir", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        localTotal.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                localCurrent = 0L
                onSaveDzikir(localTotal, localToday, 0L, activePresetId, todayKey, remoteExists)
            },
            modifier = Modifier.testTag("tasbih_reset_button"),
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Ulangi Hitungan Sesi")
        }

        Spacer(Modifier.height(16.dp))
    }
}
