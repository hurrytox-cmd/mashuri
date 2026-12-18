package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BudgetCategory
import com.example.model.DefaultCategories
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.WalletAccount
import com.example.ui.theme.LocalKasFlowColors
import com.example.ui.theme.LocalKasFlowDimens
import com.example.util.categoryIcon
import com.example.util.formatDateShortId
import com.example.util.formatRupiah
import com.example.util.iconKeyForCategoryCode
import com.example.util.monthNameId
import java.util.Calendar

enum class AppTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Beranda", Icons.Rounded.Home),
    BUDGET("Anggaran", Icons.Rounded.PieChart),
    RECAP("Rekap", Icons.Rounded.Analytics),
    SETTINGS("Setelan", Icons.Rounded.Settings)
}

@Composable
fun KasFlowBottomBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val kasColors = LocalKasFlowColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, kasColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(12.dp, RoundedCornerShape(26.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    tab = AppTab.DASHBOARD,
                    selected = currentTab == AppTab.DASHBOARD,
                    onClick = { onSelectTab(AppTab.DASHBOARD) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = AppTab.BUDGET,
                    selected = currentTab == AppTab.BUDGET,
                    onClick = { onSelectTab(AppTab.BUDGET) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(64.dp))
                BottomNavItem(
                    tab = AppTab.RECAP,
                    selected = currentTab == AppTab.RECAP,
                    onClick = { onSelectTab(AppTab.RECAP) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = AppTab.SETTINGS,
                    selected = currentTab == AppTab.SETTINGS,
                    onClick = { onSelectTab(AppTab.SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 8.dp,
                pressedElevation = 12.dp
            ),
            modifier = Modifier
                .offset(y = (-18).dp)
                .size(58.dp)
                .border(3.dp, MaterialTheme.colorScheme.background, CircleShape)
                .testTag("fab_add_transaction")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Tambah Transaksi",
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: AppTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "navTint"
    )
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("nav_${tab.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PeriodSelectorBar(
    year: Int,
    month: Int,
    onPeriodChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val kasColors = LocalKasFlowColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, kasColors.cardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    if (month == 1) onPeriodChange(year - 1, 12)
                    else onPeriodChange(year, month - 1)
                },
                modifier = Modifier.testTag("period_prev_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Bulan Sebelumnya"
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${monthNameId(month)} $year",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = {
                    if (month == 12) onPeriodChange(year + 1, 1)
                    else onPeriodChange(year, month + 1)
                },
                modifier = Modifier.testTag("period_next_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Bulan Berikutnya"
                )
            }
        }
    }
}

@Composable
fun TransactionRowCard(
    item: TransactionItem,
    onDeleteRequest: (TransactionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current
    val isIncome = item.transactionType() == TransactionType.INCOME
    val amountColor = if (isIncome) kasColors.income else kasColors.expense
    val accColor = when (item.walletAccount()) {
        WalletAccount.BCA -> kasColors.bca
        WalletAccount.MANDIRI -> kasColors.mandiri
        WalletAccount.CASH -> kasColors.cash
    }

    Surface(
        shape = RoundedCornerShape(dimens.cornerRadius - 4.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, kasColors.cardBorder.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(amountColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(iconKeyForCategoryCode(item.categoryCode)),
                    contentDescription = item.categoryName,
                    tint = amountColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.note.ifBlank { item.categoryName },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = item.walletAccount().label,
                            style = MaterialTheme.typography.labelSmall,
                            color = accColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${item.categoryName} • ${formatDateShortId(item.dateMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isIncome) "+${formatRupiah(item.amount)}" else "-${formatRupiah(item.amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
            }

            IconButton(
                onClick = { onDeleteRequest(item) },
                modifier = Modifier.testTag("delete_tx_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus transaksi",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickTransactionSheet(
    budgets: List<BudgetCategory>,
    isBusy: Boolean,
    defaultYear: Int,
    defaultMonth: Int,
    onDismiss: () -> Unit,
    onSubmit: (
        type: TransactionType,
        account: WalletAccount,
        categoryCode: String,
        categoryName: String,
        amount: Long,
        note: String,
        dateMillis: Long,
        resetCallback: () -> Unit
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val kasColors = LocalKasFlowColors.current

    val initialDateMillis = remember(defaultYear, defaultMonth) {
        val now = Calendar.getInstance()
        val nowY = now.get(Calendar.YEAR)
        val nowM = now.get(Calendar.MONTH) + 1
        if (nowY == defaultYear && nowM == defaultMonth) {
            now.timeInMillis
        } else {
            Calendar.getInstance().apply {
                set(Calendar.YEAR, defaultYear)
                set(Calendar.MONTH, (defaultMonth - 1).coerceIn(0, 11))
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
            }.timeInMillis
        }
    }

    var txType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedAccount by remember { mutableStateOf(WalletAccount.BCA) }
    var selectedDateMillis by remember { mutableLongStateOf(initialDateMillis) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var selectedCategoryCode by remember { mutableStateOf("D") }
    var selectedCategoryName by remember { mutableStateOf("Jajan & Konsumsi") }
    var showDatePicker by remember { mutableStateOf(false) }

    val resetForm = {
        amountText = ""
        noteText = ""
        selectedDateMillis = initialDateMillis
        if (txType == TransactionType.EXPENSE) {
            val firstExp = budgets.firstOrNull()
            selectedCategoryCode = firstExp?.code ?: "D"
            selectedCategoryName = firstExp?.categoryName ?: "Jajan & Konsumsi"
        } else {
            selectedCategoryCode = "IN"
            selectedCategoryName = "Gaji / Pemasukan Utama"
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { selectedDateMillis = it }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Catat Transaksi Cepat",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Type Toggle (Pengeluaran / Pemasukan)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TransactionType.entries.forEach { type ->
                    val isSelected = txType == type
                    val bgColor = when {
                        isSelected && type == TransactionType.EXPENSE -> kasColors.expense.copy(alpha = 0.2f)
                        isSelected && type == TransactionType.INCOME -> kasColors.income.copy(alpha = 0.2f)
                        else -> Color.Transparent
                    }
                    val txtColor = when {
                        isSelected && type == TransactionType.EXPENSE -> kasColors.expense
                        isSelected && type == TransactionType.INCOME -> kasColors.income
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgColor)
                            .clickable {
                                txType = type
                                if (type == TransactionType.INCOME) {
                                    selectedCategoryCode = "IN"
                                    selectedCategoryName = "Gaji / Pemasukan Utama"
                                } else {
                                    val firstExp = budgets.firstOrNull()
                                    selectedCategoryCode = firstExp?.code ?: "D"
                                    selectedCategoryName = firstExp?.categoryName ?: "Jajan & Konsumsi"
                                }
                            }
                            .testTag("tx_type_${type.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = txtColor
                        )
                    }
                }
            }

            // Nominal Rupiah Input
            val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
            OutlinedTextField(
                value = amountText,
                onValueChange = { raw -> amountText = raw.filter { it.isDigit() }.take(12) },
                label = { Text("Nominal (Rupiah)") },
                placeholder = { Text("Contoh: 50000") },
                prefix = { Text("Rp ", fontWeight = FontWeight.Bold) },
                supportingText = {
                    if (parsedAmount > 0L) {
                        Text(
                            text = formatRupiah(parsedAmount),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_amount_input")
            )

            // Quick Nominal Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(10_000L to "+10rb", 25_000L to "+25rb", 50_000L to "+50rb", 100_000L to "+100rb").forEach { (inc, label) ->
                    FilterChip(
                        selected = false,
                        onClick = { amountText = (parsedAmount + inc).toString() },
                        label = { Text(label) }
                    )
                }
                if (parsedAmount > 0L) {
                    FilterChip(
                        selected = false,
                        onClick = { amountText = "" },
                        label = { Text("Reset") }
                    )
                }
            }

            // Akun / Dompet Selector
            Text(
                text = "Akun / Dompet",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WalletAccount.entries.forEach { acc ->
                    val selected = selectedAccount == acc
                    val accColor = when (acc) {
                        WalletAccount.BCA -> kasColors.bca
                        WalletAccount.MANDIRI -> kasColors.mandiri
                        WalletAccount.CASH -> kasColors.cash
                    }
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedAccount = acc
                            if (acc == WalletAccount.MANDIRI && txType == TransactionType.INCOME) {
                                selectedCategoryCode = "C"
                                selectedCategoryName = "Tabungan"
                            }
                        },
                        label = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(acc.label, fontWeight = FontWeight.Bold)
                                if (acc.isSavings) {
                                    Text("Tabungan", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accColor.copy(alpha = 0.2f),
                            selectedLabelColor = accColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tx_account_${acc.name.lowercase()}")
                    )
                }
            }

            // Tanggal Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Tanggal",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = formatDateShortId(selectedDateMillis),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("tx_pick_date_button")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ubah Tanggal")
                }
            }

            // Kategori Selector
            Text(
                text = "Kategori",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            val categoryOptions: List<Pair<String, String>> = if (txType == TransactionType.EXPENSE) {
                if (budgets.isNotEmpty()) budgets.map { it.code to it.categoryName }
                else DefaultCategories.expenseCategories.map { it.code to it.name }
            } else {
                DefaultCategories.incomeCategories
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categoryOptions.forEach { (code, name) ->
                    val isSel = selectedCategoryCode == code && selectedCategoryName == name
                    FilterChip(
                        selected = isSel,
                        onClick = {
                            selectedCategoryCode = code
                            selectedCategoryName = name
                        },
                        label = { Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("tx_cat_$code")
                    )
                }
            }

            // Catatan Input
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it.take(200) },
                label = { Text("Catatan") },
                placeholder = { Text("Contoh: Belanja bulanan / Gaji Januari") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_note_input")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSubmit(
                        txType,
                        selectedAccount,
                        selectedCategoryCode,
                        selectedCategoryName,
                        parsedAmount,
                        noteText,
                        selectedDateMillis,
                        resetForm
                    )
                },
                enabled = !isBusy && parsedAmount > 0L,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("tx_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Simpan & Reset Form",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    transaction: TransactionItem,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hapus Transaksi?") },
        text = {
            Text(
                "Hapus \"${transaction.note.ifBlank { transaction.categoryName }}\" sebesar ${formatRupiah(transaction.amount)}?"
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Hapus")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
