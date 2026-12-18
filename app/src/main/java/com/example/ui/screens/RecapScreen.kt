package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.ui.components.PeriodSelectorBar
import com.example.ui.theme.DonutChartPalette
import com.example.ui.theme.LocalKasFlowColors
import com.example.ui.theme.LocalKasFlowDimens
import com.example.util.formatCompactRupiah
import com.example.util.formatDayAndDateId
import com.example.util.formatRupiah
import com.example.util.monthNameId
import com.example.util.shortMonthNameId
import com.example.util.yearMonthKey
import com.example.viewmodel.CategorySlice
import com.example.viewmodel.DailySummary
import com.example.viewmodel.MonthlyAnnualRow
import java.util.Locale

private enum class RecapMode(val label: String) {
    DONUT("Grafik Donat"),
    DAILY("Rekap Harian"),
    ANNUAL_2027("Rekap 2027")
}

@Composable
fun RecapScreen(
    selectedYear: Int,
    selectedMonth: Int,
    recapYear: Int,
    transactions: List<TransactionItem>,
    categorySlices: List<CategorySlice>,
    dailySummaries: List<DailySummary>,
    annualRows: List<MonthlyAnnualRow>,
    onPeriodChange: (Int, Int) -> Unit,
    onRecapYearChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = LocalKasFlowDimens.current
    val kasColors = LocalKasFlowColors.current
    var mode by remember { mutableStateOf(RecapMode.DONUT) }

    val targetYm = yearMonthKey(selectedYear, selectedMonth)
    val monthTx = remember(transactions, targetYm) {
        transactions.filter { it.yearMonth == targetYm }
    }
    val monthIncome = remember(monthTx) {
        monthTx.filter { it.transactionType() == TransactionType.INCOME }.sumOf { it.amount }
    }
    val monthExpense = remember(monthTx) {
        monthTx.filter { it.transactionType() == TransactionType.EXPENSE }.sumOf { it.amount }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing)
    ) {
        item(key = "recap_header") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Rekap & Grafik Visual",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecapMode.entries.forEach { tab ->
                        FilterChip(
                            selected = mode == tab,
                            onClick = { mode = tab },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("recap_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }

        when (mode) {
            RecapMode.DONUT -> {
                item(key = "donut_period") {
                    PeriodSelectorBar(year = selectedYear, month = selectedMonth, onPeriodChange = onPeriodChange)
                }

                item(key = "donut_surplus_card") {
                    val surplus = monthIncome - monthExpense
                    val isSurplus = surplus >= 0L
                    val statusColor = if (isSurplus) kasColors.income else kasColors.expense

                    Surface(
                        shape = RoundedCornerShape(dimens.cornerRadius),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimens.cardPadding),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Arus Kas ${monthNameId(selectedMonth)} $selectedYear",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (isSurplus) "Surplus ${formatRupiah(surplus)}"
                                    else "Defisit ${formatRupiah(-surplus)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+${formatRupiah(monthIncome)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = kasColors.income,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "-${formatRupiah(monthExpense)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = kasColors.expense,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item(key = "donut_chart_card") {
                    DonutChartCard(
                        slices = categorySlices,
                        totalExpense = monthExpense
                    )
                }
            }

            RecapMode.DAILY -> {
                item(key = "daily_period") {
                    PeriodSelectorBar(year = selectedYear, month = selectedMonth, onPeriodChange = onPeriodChange)
                }

                item(key = "daily_list_section") {
                    DailyBreakdownSection(dailySummaries = dailySummaries)
                }
            }

            RecapMode.ANNUAL_2027 -> {
                item(key = "annual_year_bar") {
                    YearSelectorBar(year = recapYear, onYearChange = onRecapYearChange)
                }

                item(key = "annual_summary") {
                    AnnualSummaryCard(year = recapYear, rows = annualRows)
                }

                item(key = "annual_bar_chart") {
                    AnnualInflowBarChartCard(year = recapYear, rows = annualRows)
                }

                items(annualRows, key = { "annual_m_${it.month}" }) { row ->
                    MonthlyAnnualRecapCard(year = recapYear, row = row)
                }
            }
        }
    }
}

@Composable
private fun DonutChartCard(
    slices: List<CategorySlice>,
    totalExpense: Long
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current
    var selectedIdx by remember(slices) { mutableIntStateOf(0) }

    Surface(
        shape = RoundedCornerShape(dimens.cornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, kasColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(dimens.cardPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Persentase Pengeluaran per Kategori",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            if (slices.isEmpty()) {
                Text(
                    text = "Belum ada data pengeluaran di bulan ini untuk digambarkan ke grafik donat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                val activeSlice = slices.getOrNull(selectedIdx) ?: slices.first()
                Box(
                    modifier = Modifier.size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 34.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset(
                            (size.width - diameter) / 2f,
                            (size.height - diameter) / 2f
                        )
                        val arcSize = Size(diameter, diameter)
                        var startAngle = -90f
                        slices.forEachIndexed { index, slice ->
                            val sweep = (slice.percentage / 100f) * 360f
                            val color = DonutChartPalette[index % DonutChartPalette.size]
                            val gap = if (slices.size > 1) 2.5f else 0f
                            drawArc(
                                color = color,
                                startAngle = startAngle,
                                sweepAngle = (sweep - gap).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = if (index == selectedIdx) strokeWidth + 6.dp.toPx() else strokeWidth,
                                    cap = StrokeCap.Butt
                                )
                            )
                            startAngle += sweep
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = activeSlice.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f%%", activeSlice.percentage),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatCompactRupiah(totalExpense),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slices.forEachIndexed { idx, slice ->
                        val color = DonutChartPalette[idx % DonutChartPalette.size]
                        val isSelected = idx == selectedIdx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) color.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedIdx = idx }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "${slice.code} • ${slice.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatRupiah(slice.amount),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = String.format(Locale.US, "%.1f%%", slice.percentage),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = color,
                                    fontWeight = FontWeight.Bold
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
private fun DailyBreakdownSection(dailySummaries: List<DailySummary>) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current
    var showActiveOnly by remember { mutableStateOf(true) }

    val displayedDays = remember(dailySummaries, showActiveOnly) {
        if (showActiveOnly) dailySummaries.filter { it.income > 0L || it.expense > 0L }
        else dailySummaries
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
                Column {
                    Text(
                        text = "Rekap Harian",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (showActiveOnly) "Hanya hari dengan transaksi" else "Semua tanggal dalam bulan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = showActiveOnly,
                    onCheckedChange = { showActiveOnly = it }
                )
            }

            if (displayedDays.isEmpty()) {
                Text(
                    text = "Tidak ada transaksi harian pada periode ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                displayedDays.forEach { day ->
                    val netColor = if (day.net >= 0L) kasColors.income else kasColors.expense
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = formatDayAndDateId(day.dateMillis),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "+${formatRupiah(day.income)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = kasColors.income
                                    )
                                    Text(
                                        text = "-${formatRupiah(day.expense)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = kasColors.expense
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = netColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = if (day.net >= 0L) "Surplus ${formatCompactRupiah(day.net)}"
                                    else "Defisit ${formatCompactRupiah(-day.net)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = netColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
private fun YearSelectorBar(
    year: Int,
    onYearChange: (Int) -> Unit
) {
    val kasColors = LocalKasFlowColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, kasColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { onYearChange(year - 1) },
                modifier = Modifier.testTag("annual_year_prev")
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Tahun Sebelumnya")
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Rekap Bulanan Tahun $year",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "BCA, Cash & Mandiri (Rekening Tabungan)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(
                onClick = { onYearChange(year + 1) },
                modifier = Modifier.testTag("annual_year_next")
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Tahun Berikutnya")
            }
        }
    }
}

@Composable
private fun AnnualSummaryCard(
    year: Int,
    rows: List<MonthlyAnnualRow>
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current

    val totalBcaIn = remember(rows) { rows.sumOf { it.bcaIn } }
    val totalCashIn = remember(rows) { rows.sumOf { it.cashIn } }
    val totalMandiriIn = remember(rows) { rows.sumOf { it.mandiriSavingsIn } }
    val totalMandiriOut = remember(rows) { rows.sumOf { it.mandiriSavingsOut } }
    val endMandiriBalance = rows.lastOrNull()?.mandiriCumulativeBalance ?: 0L

    Surface(
        shape = RoundedCornerShape(dimens.cornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, kasColors.mandiri.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(kasColors.mandiri.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = kasColors.mandiri,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Ringkasan Masuk Tahun $year",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Mandiri bertindak sebagai Rekening Tabungan",
                        style = MaterialTheme.typography.bodySmall,
                        color = kasColors.mandiri
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnnualMiniMetric(
                    label = "Masuk BCA",
                    value = formatCompactRupiah(totalBcaIn),
                    color = kasColors.bca,
                    modifier = Modifier.weight(1f)
                )
                AnnualMiniMetric(
                    label = "Masuk Cash",
                    value = formatCompactRupiah(totalCashIn),
                    color = kasColors.cash,
                    modifier = Modifier.weight(1f)
                )
                AnnualMiniMetric(
                    label = "Tab. Mandiri",
                    value = formatCompactRupiah(totalMandiriIn),
                    color = kasColors.mandiri,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = kasColors.mandiri.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Akumulasi Tabungan Mandiri ($year)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatRupiah(endMandiriBalance),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = kasColors.mandiri
                        )
                    }
                    Text(
                        text = "Keluar/Admin: ${formatRupiah(totalMandiriOut)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnualMiniMetric(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnnualInflowBarChartCard(
    year: Int,
    rows: List<MonthlyAnnualRow>
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current
    val maxVal = remember(rows) { rows.maxOfOrNull { it.totalIn }?.coerceAtLeast(1L) ?: 1L }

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
            Text(
                text = "Grafik Pemasukan 12 Bulan ($year)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val barSlot = size.width / 12f
                val barWidth = (barSlot * 0.56f).coerceAtLeast(8.dp.toPx())
                rows.forEachIndexed { idx, row ->
                    val bcaH = (row.bcaIn.toFloat() / maxVal.toFloat()) * size.height
                    val cashH = (row.cashIn.toFloat() / maxVal.toFloat()) * size.height
                    val manH = (row.mandiriSavingsIn.toFloat() / maxVal.toFloat()) * size.height
                    val left = idx * barSlot + (barSlot - barWidth) / 2f

                    // Base placeholder track
                    drawRoundRect(
                        color = kasColors.cardBorder.copy(alpha = 0.35f),
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    var currentBottom = size.height
                    listOf(
                        bcaH to kasColors.bca,
                        cashH to kasColors.cash,
                        manH to kasColors.mandiri
                    ).forEach { (h, color) ->
                        if (h > 1f) {
                            val top = (currentBottom - h).coerceAtLeast(0f)
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, currentBottom - top),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                            currentBottom = top
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                (1..12).forEach { m ->
                    Text(
                        text = shortMonthNameId(m),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyAnnualRecapCard(
    year: Int,
    row: MonthlyAnnualRow
) {
    val kasColors = LocalKasFlowColors.current
    val dimens = LocalKasFlowDimens.current
    val hasActivity = row.totalIn > 0L || row.totalOut > 0L
    val netColor = if (row.netSurplus >= 0L) kasColors.income else kasColors.expense

    Surface(
        shape = RoundedCornerShape(dimens.cornerRadius - 4.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (hasActivity) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else kasColors.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("annual_month_card_${row.month}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${monthNameId(row.month)} $year",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = netColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "Total Masuk: ${formatRupiah(row.totalIn)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = netColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Masuk BCA", style = MaterialTheme.typography.labelSmall, color = kasColors.bca)
                    Text(formatRupiah(row.bcaIn), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Masuk Cash", style = MaterialTheme.typography.labelSmall, color = kasColors.cash)
                    Text(formatRupiah(row.cashIn), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Tab. Mandiri", style = MaterialTheme.typography.labelSmall, color = kasColors.mandiri)
                    Text(formatRupiah(row.mandiriSavingsIn), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Keluar total: ${formatRupiah(row.totalOut)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Saldo Tab. Mandiri: ${formatRupiah(row.mandiriCumulativeBalance)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = kasColors.mandiri
                )
            }
        }
    }
}
