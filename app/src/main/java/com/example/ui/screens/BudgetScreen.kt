package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BudgetCategory
import com.example.ui.components.PeriodSelectorBar
import com.example.ui.theme.LocalKasFlowColors
import com.example.ui.theme.LocalKasFlowDimens
import com.example.util.categoryIcon
import com.example.util.formatRupiah
import com.example.viewmodel.BudgetStatus

@Composable
fun BudgetScreen(
    year: Int,
    month: Int,
    budgetStatuses: List<BudgetStatus>,
    isBusy: Boolean,
    onPeriodChange: (Int, Int) -> Unit,
    onSaveBudget: (
        budgetId: String?,
        code: String,
        name: String,
        limit: Long,
        iconKey: String,
        sortOrder: Int,
        onDone: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current

    var editingBudget by remember { mutableStateOf<BudgetCategory?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val totalLimit = remember(budgetStatuses) { budgetStatuses.sumOf { it.budget.monthlyLimit } }
    val totalSpent = remember(budgetStatuses) { budgetStatuses.sumOf { it.spent } }
    val totalRemaining = totalLimit - totalSpent
    val overallRatio = if (totalLimit > 0L) totalSpent.toFloat() / totalLimit.toFloat() else 0f
    val overallColor = when {
        overallRatio > 1.0f -> kasColors.expense
        overallRatio >= 0.8f -> kasColors.warning
        else -> kasColors.income
    }

    editingBudget?.let { target ->
        BudgetEditDialog(
            initial = target,
            nextSortOrder = target.sortOrder,
            isBusy = isBusy,
            onDismiss = { editingBudget = null },
            onSave = { code, name, limit ->
                onSaveBudget(target.id, code, name, limit, target.iconKey, target.sortOrder) {
                    editingBudget = null
                }
            }
        )
    }

    if (showCreateDialog) {
        BudgetEditDialog(
            initial = null,
            nextSortOrder = budgetStatuses.size,
            isBusy = isBusy,
            onDismiss = { showCreateDialog = false },
            onSave = { code, name, limit ->
                onSaveBudget(null, code, name, limit, "receipt", budgetStatuses.size) {
                    showCreateDialog = false
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing)
    ) {
        item(key = "budget_header") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Manajemen Anggaran",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hijau aman, merah jika melewati batas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("add_budget_category_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Kategori")
                    }
                }

                PeriodSelectorBar(year = year, month = month, onPeriodChange = onPeriodChange)

                Surface(
                    shape = RoundedCornerShape(dimens.cornerRadius),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, overallColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(dimens.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total Pemakaian Anggaran",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(overallRatio * 100).toInt()}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = overallColor
                            )
                        }
                        LinearProgressIndicator(
                            progress = { overallRatio.coerceIn(0f, 1f) },
                            color = overallColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Terpakai: ${formatRupiah(totalSpent)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (totalRemaining >= 0) "Sisa: ${formatRupiah(totalRemaining)}" else "Lebih: ${formatRupiah(-totalRemaining)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = overallColor
                            )
                        }
                    }
                }
            }
        }

        items(budgetStatuses, key = { it.budget.id }) { status ->
            BudgetCategoryCard(
                status = status,
                onEditClick = { editingBudget = status.budget }
            )
        }
    }
}

@Composable
private fun BudgetCategoryCard(
    status: BudgetStatus,
    onEditClick: () -> Unit
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current

    val isOver = status.usedRatio > 1.0f || status.remaining < 0L
    val isWarning = !isOver && status.usedRatio >= 0.8f
    val statusColor = when {
        isOver -> kasColors.expense
        isWarning -> kasColors.warning
        else -> kasColors.income
    }
    val statusBadge = when {
        isOver -> "Melebihi Batas"
        isWarning -> "Hampir Habis"
        else -> "Aman"
    }
    val animatedProgress by animateFloatAsState(
        targetValue = status.usedRatio.coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "budgetProgress"
    )

    Surface(
        shape = RoundedCornerShape(dimens.cornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isOver) statusColor.copy(alpha = 0.55f) else kasColors.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.cornerRadius))
            .clickable(onClick = onEditClick)
            .testTag("budget_card_${status.budget.code}")
    ) {
        Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(status.budget.iconKey),
                        contentDescription = status.budget.categoryName,
                        tint = statusColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${status.budget.code} • ${status.budget.categoryName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Batas: ${formatRupiah(status.budget.monthlyLimit)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = statusBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Ubah batas anggaran",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Terpakai ${formatRupiah(status.spent)} (${(status.usedRatio * 100).toInt()}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (status.remaining >= 0L) "Sisa ${formatRupiah(status.remaining)}"
                    else "Defisit ${formatRupiah(-status.remaining)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
        }
    }
}

@Composable
private fun BudgetEditDialog(
    initial: BudgetCategory?,
    nextSortOrder: Int,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (code: String, name: String, limit: Long) -> Unit
) {
    var code by remember { mutableStateOf(initial?.code ?: ('A' + (nextSortOrder % 26)).toString()) }
    var name by remember { mutableStateOf(initial?.categoryName ?: "") }
    var limitText by remember { mutableStateOf(initial?.monthlyLimit?.toString() ?: "200000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "Tambah Kategori Anggaran" else "Ubah Batas Anggaran")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase().take(6) },
                    label = { Text("Kode (Contoh: A, B, L)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Nama Kategori") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { raw -> limitText = raw.filter { it.isDigit() }.take(12) },
                    label = { Text("Batas Anggaran Bulanan (Rp)") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedLimit = limitText.toLongOrNull() ?: 0L
                    onSave(code.ifBlank { "X" }, name.trim(), parsedLimit)
                },
                enabled = !isBusy && name.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
