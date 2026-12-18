package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppearanceSettings
import com.example.model.DashboardSection
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.WalletAccount
import com.example.model.WalletLayoutStyle
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.PeriodSelectorBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.LocalKasFlowColors
import com.example.ui.theme.LocalKasFlowDimens
import com.example.util.formatRupiah
import com.example.util.monthNameId
import com.example.util.yearMonthKey
import com.example.viewmodel.BudgetStatus
import com.example.viewmodel.WalletSummary

@Composable
fun DashboardScreen(
    userDisplayName: String,
    year: Int,
    month: Int,
    transactions: List<TransactionItem>,
    walletSummaries: List<WalletSummary>,
    budgetStatuses: List<BudgetStatus>,
    settings: AppearanceSettings,
    isBusy: Boolean,
    onPeriodChange: (Int, Int) -> Unit,
    onOpenBudgetsTab: () -> Unit,
    onOpenQuickAdd: () -> Unit,
    onImportNov2026: () -> Unit,
    onDeleteTransaction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = LocalKasFlowDimens.current
    val kasColors = LocalKasFlowColors.current
    var pendingDeleteTx by remember { mutableStateOf<TransactionItem?>(null) }

    val targetYm = yearMonthKey(year, month)
    val monthTransactions = remember(transactions, targetYm) {
        transactions.filter { it.yearMonth == targetYm }
    }
    val totalCombinedBalance = remember(walletSummaries) {
        walletSummaries.sumOf { it.totalBalanceAllTime }
    }
    val activeLiquidity = remember(walletSummaries) {
        walletSummaries.filter { !it.account.isSavings }.sumOf { it.totalBalanceAllTime }
    }
    val monthIncome = remember(monthTransactions) {
        monthTransactions.filter { it.transactionType() == TransactionType.INCOME }.sumOf { it.amount }
    }
    val monthExpense = remember(monthTransactions) {
        monthTransactions.filter { it.transactionType() == TransactionType.EXPENSE }.sumOf { it.amount }
    }

    pendingDeleteTx?.let { tx ->
        ConfirmDeleteDialog(
            transaction = tx,
            onConfirm = {
                onDeleteTransaction(tx.id)
                pendingDeleteTx = null
            },
            onDismiss = { pendingDeleteTx = null }
        )
    }

    val visibleSections = remember(settings.sectionOrder, settings.hiddenSections) {
        settings.sectionOrder.filterNot { it in settings.hiddenSections }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing)
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Halo, ${userDisplayName.ifBlank { "Sahabat KasFlow" }}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ringkasan Keuangan Pribadi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (monthIncome >= monthExpense) "Surplus" else "Defisit",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (monthIncome >= monthExpense) kasColors.income else kasColors.expense,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                PeriodSelectorBar(
                    year = year,
                    month = month,
                    onPeriodChange = onPeriodChange
                )
            }
        }

        if (transactions.isEmpty()) {
            item(key = "empty_import_banner") {
                Surface(
                    shape = RoundedCornerShape(dimens.cornerRadius),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(dimens.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Belum ada transaksi tercatat",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Mulai catat transaksi lewat tombol (+) di bawah, atau muat langsung data cashflow November 2026 dari lampiran spreadsheet Anda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onImportNov2026,
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("import_nov2026_button")
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Muat Data Nov 2026")
                            }
                            OutlinedButton(
                                onClick = onOpenQuickAdd,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Catat Baru")
                            }
                        }
                    }
                }
            }
        }

        visibleSections.forEach { section ->
            when (section) {
                DashboardSection.HERO_BALANCE -> {
                    item(key = "hero_balance") {
                        HeroBalanceCard(
                            totalCombinedBalance = totalCombinedBalance,
                            activeLiquidity = activeLiquidity,
                            monthIncome = monthIncome,
                            monthExpense = monthExpense,
                            monthLabel = "${monthNameId(month)} $year"
                        )
                    }
                }

                DashboardSection.WALLET_CARDS -> {
                    item(key = "wallet_cards") {
                        WalletSection(
                            summaries = walletSummaries,
                            layoutStyle = settings.walletLayoutStyle
                        )
                    }
                }

                DashboardSection.BUDGET_PREVIEW -> {
                    item(key = "budget_preview") {
                        BudgetPreviewSection(
                            budgetStatuses = budgetStatuses,
                            onSeeAll = onOpenBudgetsTab
                        )
                    }
                }

                DashboardSection.RECENT_TRANSACTIONS -> {
                    item(key = "recent_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Transaksi ${monthNameId(month)} $year",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${monthTransactions.size} catatan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (monthTransactions.isEmpty()) {
                        item(key = "recent_empty") {
                            Surface(
                                shape = RoundedCornerShape(dimens.cornerRadius),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, kasColors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Belum ada transaksi di bulan ${monthNameId(month)} $year.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(dimens.cardPadding)
                                )
                            }
                        }
                    } else {
                        items(
                            items = monthTransactions.take(25),
                            key = { "tx_${it.id}" }
                        ) { item ->
                            TransactionRowCard(
                                item = item,
                                onDeleteRequest = { pendingDeleteTx = it }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBalanceCard(
    totalCombinedBalance: Long,
    activeLiquidity: Long,
    monthIncome: Long,
    monthExpense: Long,
    monthLabel: String
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current

    Surface(
        shape = RoundedCornerShape(dimens.cornerRadius + 2.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(dimens.cardPadding + 2.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Saldo Gabungan",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = formatRupiah(totalCombinedBalance),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Likuiditas Aktif (BCA + Cash): ${formatRupiah(activeLiquidity)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = kasColors.income.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = null,
                                tint = kasColors.income,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Pemasukan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatRupiah(monthIncome),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = kasColors.income,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = kasColors.expense.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                tint = kasColors.expense,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Pengeluaran",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatRupiah(monthExpense),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = kasColors.expense,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletSection(
    summaries: List<WalletSummary>,
    layoutStyle: WalletLayoutStyle
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Dompet & Rekening",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        when (layoutStyle) {
            WalletLayoutStyle.CAROUSEL -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(summaries, key = { it.account.name }) { summary ->
                        WalletCard(
                            summary = summary,
                            modifier = Modifier.width(228.dp)
                        )
                    }
                }
            }

            WalletLayoutStyle.STACKED -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    summaries.forEach { summary ->
                        WalletCard(summary = summary, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            WalletLayoutStyle.GRID_TWO -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val firstTwo = summaries.take(2)
                    val remaining = summaries.drop(2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        firstTwo.forEach { summary ->
                            WalletCard(summary = summary, modifier = Modifier.weight(1f))
                        }
                    }
                    remaining.forEach { summary ->
                        WalletCard(summary = summary, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletCard(
    summary: WalletSummary,
    modifier: Modifier = Modifier
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current
    val accent = when (summary.account) {
        WalletAccount.BCA -> kasColors.bca
        WalletAccount.MANDIRI -> kasColors.mandiri
        WalletAccount.CASH -> kasColors.cash
    }
    val icon = when (summary.account) {
        WalletAccount.BCA -> Icons.Rounded.AccountBalance
        WalletAccount.MANDIRI -> Icons.Rounded.Savings
        WalletAccount.CASH -> Icons.Rounded.Wallet
    }

    Surface(
        shape = RoundedCornerShape(dimens.cornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = summary.account.fullName,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = summary.account.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = summary.account.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (summary.account.isSavings) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = formatRupiah(summary.totalBalanceAllTime),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "+${formatRupiah(summary.monthIncome)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = kasColors.income,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "-${formatRupiah(summary.monthExpense)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = kasColors.expense,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BudgetPreviewSection(
    budgetStatuses: List<BudgetStatus>,
    onSeeAll: () -> Unit
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current
    val topItems = remember(budgetStatuses) {
        budgetStatuses.sortedByDescending { it.usedRatio }.take(3)
    }

    Surface(
        shape = RoundedCornerShape(dimens.cornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, kasColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pantauan Anggaran",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onSeeAll) {
                    Text("Lihat Semua")
                }
            }

            topItems.forEach { status ->
                val barColor = when {
                    status.usedRatio > 1.0f -> kasColors.expense
                    status.usedRatio >= 0.8f -> kasColors.warning
                    else -> kasColors.income
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = status.budget.categoryName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${(status.usedRatio * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { status.usedRatio.coerceIn(0f, 1f) },
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                    )
                }
            }
        }
    }
}
