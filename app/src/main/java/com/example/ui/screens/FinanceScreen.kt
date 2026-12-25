package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.TransactionType
import com.example.data.UiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRupiah
import com.example.ui.components.formatShortDateKey
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen

private enum class FinanceFilter(val label: String) {
    ALL("Semua"),
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran"),
    SEDEKAH("Sedekah"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    transactionsState: UiState<List<FinanceTransaction>>,
    todayKey: String,
    onAddTransaction: (String, Long, TransactionType, FinanceCategory, String, String) -> Unit,
    onUpdateTransaction: (String, String, Long, TransactionType, FinanceCategory, String, String) -> Unit,
    onDeleteTransaction: (String) -> Unit,
) {
    var filter by remember { mutableStateOf(FinanceFilter.ALL) }
    var showEditor by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<FinanceTransaction?>(null) }

    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val totalIncome = remember(transactions) {
        transactions.filter { it.txType == TransactionType.INCOME.name }.sumOf { it.amount }
    }
    val totalExpense = remember(transactions) {
        transactions.filter { it.txType == TransactionType.EXPENSE.name }.sumOf { it.amount }
    }
    val totalSedekah = remember(transactions) {
        transactions.filter { it.category == FinanceCategory.SEDEKAH.name }.sumOf { it.amount }
    }
    val balance = totalIncome - totalExpense

    val filtered = remember(transactions, filter) {
        when (filter) {
            FinanceFilter.ALL -> transactions
            FinanceFilter.INCOME -> transactions.filter { it.txType == TransactionType.INCOME.name }
            FinanceFilter.EXPENSE -> transactions.filter { it.txType == TransactionType.EXPENSE.name }
            FinanceFilter.SEDEKAH -> transactions.filter { it.category == FinanceCategory.SEDEKAH.name }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Hero Balance Card
                item {
                    EditorialCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.primary,
                        borderColor = MaterialTheme.colorScheme.primary,
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Saldo Bersih",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = formatRupiah(balance),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Pemasukan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                                    )
                                    Text(
                                        text = formatRupiah(totalIncome),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Pengeluaran",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                                    )
                                    Text(
                                        text = formatRupiah(totalExpense),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // Income vs Expense Visual Bar + Sedekah Highlight
                item {
                    EditorialCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Perbandingan Arus Kas",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolunteerActivism,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Sedekah: ${formatRupiah(totalSedekah)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            val maxVal = maxOf(totalIncome, totalExpense, 1L).toFloat()
                            val incomeFraction = (totalIncome / maxVal).coerceIn(0f, 1f)
                            val expenseFraction = (totalExpense / maxVal).coerceIn(0f, 1f)
                            val trackColor = MaterialTheme.colorScheme.surfaceVariant
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp),
                            ) {
                                val barHeight = 12.dp.toPx()
                                val radius = CornerRadius(barHeight / 2f, barHeight / 2f)
                                drawRoundRect(trackColor, size = Size(size.width, barHeight), cornerRadius = radius)
                                if (incomeFraction > 0f) {
                                    drawRoundRect(
                                        color = IncomeGreen,
                                        size = Size((size.width * incomeFraction).coerceAtLeast(barHeight), barHeight),
                                        cornerRadius = radius,
                                    )
                                }
                                val y2 = barHeight + 10.dp.toPx()
                                drawRoundRect(
                                    trackColor,
                                    topLeft = androidx.compose.ui.geometry.Offset(0f, y2),
                                    size = Size(size.width, barHeight),
                                    cornerRadius = radius,
                                )
                                if (expenseFraction > 0f) {
                                    drawRoundRect(
                                        color = ExpenseRed,
                                        topLeft = androidx.compose.ui.geometry.Offset(0f, y2),
                                        size = Size((size.width * expenseFraction).coerceAtLeast(barHeight), barHeight),
                                        cornerRadius = radius,
                                    )
                                }
                            }
                        }
                    }
                }

                // Filters
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FinanceFilter.entries.forEach { item ->
                            FilterChip(
                                selected = filter == item,
                                onClick = { filter = item },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("finance_filter_${item.name.lowercase()}"),
                            )
                        }
                    }
                }

                if (transactionsState is UiState.Error) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = "Gagal Memuat Keuangan",
                            message = transactionsState.message,
                        )
                    }
                } else if (filtered.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = "Belum Ada Transaksi",
                            message = "Catat pemasukan, pengeluaran, dan sedekah Anda agar keuangan lebih berkah & terkontrol.",
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { tx ->
                        TransactionCard(
                            tx = tx,
                            onEdit = {
                                editingTx = tx
                                showEditor = true
                            },
                            onDelete = { onDeleteTransaction(tx.id) },
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingTx = null
                showEditor = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_transaction_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Catat transaksi baru")
        }
    }

    if (showEditor) {
        val current = editingTx
        TransactionEditorSheet(
            initial = current,
            todayKey = todayKey,
            onDismiss = { showEditor = false },
            onSave = { title, amount, type, cat, dateKey, note ->
                if (current == null) {
                    onAddTransaction(title, amount, type, cat, dateKey, note)
                } else {
                    onUpdateTransaction(current.id, title, amount, type, cat, dateKey, note)
                }
                showEditor = false
            },
        )
    }
}

@Composable
private fun TransactionCard(
    tx: FinanceTransaction,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val isIncome = tx.txType == TransactionType.INCOME.name
    val cat = FinanceCategory.fromRaw(tx.category)
    val accentColor = if (isIncome) IncomeGreen else ExpenseRed
    val containerColor = if (isIncome) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
    }

    EditorialCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
            .testTag("transaction_item_card"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(containerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = if (isIncome) "Pemasukan" else "Pengeluaran",
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        text = cat.label,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatShortDateKey(tx.dateKey),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = (if (isIncome) "+" else "-") + formatRupiah(tx.amount),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus transaksi",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionEditorSheet(
    initial: FinanceTransaction?,
    todayKey: String,
    onDismiss: () -> Unit,
    onSave: (String, Long, TransactionType, FinanceCategory, String, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var txType by remember {
        mutableStateOf(TransactionType.fromRaw(initial?.txType ?: TransactionType.EXPENSE.name))
    }
    var category by remember {
        mutableStateOf(FinanceCategory.fromRaw(initial?.category ?: FinanceCategory.MAKAN.name))
    }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var amountText by remember { mutableStateOf(initial?.amount?.toString().orEmpty()) }
    var dateKey by remember { mutableStateOf(initial?.dateKey ?: todayKey) }
    var note by remember { mutableStateOf(initial?.note.orEmpty()) }

    val availableCategories = remember(txType) { FinanceCategory.forType(txType) }
    val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (initial == null) "Catat Transaksi" else "Edit Transaksi",
                style = MaterialTheme.typography.headlineSmall,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TransactionType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = txType == type,
                        onClick = {
                            txType = type
                            val cats = FinanceCategory.forType(type)
                            if (category !in cats) category = cats.first()
                        },
                        shape = SegmentedButtonDefaults.itemShape(index, TransactionType.entries.size),
                    ) {
                        Text(type.label)
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 100) title = it },
                label = { Text("Keterangan transaksi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("tx_title_input"),
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw -> amountText = raw.filter { it.isDigit() }.take(12) },
                label = { Text("Nominal (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("tx_amount_input"),
            )

            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                availableCategories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) },
                    )
                }
            }

            OutlinedTextField(
                value = dateKey,
                onValueChange = { if (it.length <= 10) dateKey = it },
                label = { Text("Tanggal (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 300) note = it },
                label = { Text("Catatan (opsional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { onSave(title, parsedAmount, txType, category, dateKey, note) },
                enabled = title.isNotBlank() && parsedAmount > 0L,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_tx_button"),
            ) {
                Text(if (initial == null) "Simpan Transaksi" else "Perbarui Transaksi")
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
