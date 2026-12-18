package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FinanceRepository
import com.example.model.BudgetCategory
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.WalletAccount
import com.example.util.dateMillisToParts
import com.example.util.yearMonthKey
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

sealed interface FinanceUiState {
    data object Loading : FinanceUiState
    data class Ready(
        val transactions: List<TransactionItem>,
        val budgets: List<BudgetCategory>
    ) : FinanceUiState
    data class Error(val message: String) : FinanceUiState
}

data class WalletSummary(
    val account: WalletAccount,
    val totalBalanceAllTime: Long,
    val monthIncome: Long,
    val monthExpense: Long
)

data class BudgetStatus(
    val budget: BudgetCategory,
    val spent: Long,
    val remaining: Long,
    val usedRatio: Float
)

data class CategorySlice(
    val code: String,
    val name: String,
    val amount: Long,
    val percentage: Float
)

data class DailySummary(
    val dayOfMonth: Int,
    val dateMillis: Long,
    val income: Long,
    val expense: Long
) {
    val net: Long get() = income - expense
}

data class MonthlyAnnualRow(
    val month: Int,
    val bcaIn: Long,
    val bcaOut: Long,
    val cashIn: Long,
    val cashOut: Long,
    val mandiriSavingsIn: Long,
    val mandiriSavingsOut: Long,
    val mandiriCumulativeBalance: Long
) {
    val totalIn: Long get() = bcaIn + cashIn + mandiriSavingsIn
    val totalOut: Long get() = bcaOut + cashOut + mandiriSavingsOut
    val netSurplus: Long get() = totalIn - totalOut
}

class FinanceViewModel(
    private val repository: FinanceRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedYear = MutableStateFlow(2026)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(11)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _recapYear = MutableStateFlow(2027)
    val recapYear: StateFlow<Int> = _recapYear.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    private var didAutoSelectPeriod = false

    val uiState: StateFlow<FinanceUiState> = combine(
        repository.observeTransactions(currentUserId),
        repository.observeBudgets(currentUserId)
    ) { transactions, budgets ->
        if (!didAutoSelectPeriod && transactions.isNotEmpty()) {
            didAutoSelectPeriod = true
            val latest = transactions.first()
            _selectedYear.value = latest.year
            _selectedMonth.value = latest.month
        }
        FinanceUiState.Ready(transactions, budgets) as FinanceUiState
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing finance streams", rootError)
        emit(FinanceUiState.Error(rootError.message ?: "Gagal memuat data keuangan."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FinanceUiState.Loading
    )

    init {
        viewModelScope.launch {
            repository.seedDefaultBudgetsIfEmpty(currentUserId)
        }
    }

    fun selectPeriod(year: Int, month: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month
    }

    fun selectRecapYear(year: Int) {
        _recapYear.value = year
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun saveTransaction(
        type: TransactionType,
        account: WalletAccount,
        categoryCode: String,
        categoryName: String,
        amount: Long,
        note: String,
        dateMillis: Long,
        onSavedResetForm: () -> Unit
    ) {
        if (amount <= 0L) {
            _feedbackMessage.value = "Nominal harus lebih besar dari Rp0."
            return
        }
        val (year, month, ym) = dateMillisToParts(dateMillis)
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.addTransaction(
                userId = currentUserId,
                type = type,
                account = account,
                categoryCode = categoryCode,
                categoryName = categoryName,
                amount = amount,
                note = note,
                dateMillis = dateMillis,
                year = year,
                month = month,
                yearMonth = ym
            )
            _isActionBusy.value = false
            result.onSuccess {
                _selectedYear.value = year
                _selectedMonth.value = month
                if (year == 2027) _recapYear.value = 2027
                _feedbackMessage.value = "${type.label} sebesar Rp$amount disimpan & form direset."
                onSavedResetForm()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan transaksi."
            }
        }
    }

    fun deleteTransaction(transactionId: String) {
        viewModelScope.launch {
            val result = repository.deleteTransaction(currentUserId, transactionId)
            result.onSuccess {
                _feedbackMessage.value = "Transaksi dihapus."
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus transaksi."
            }
        }
    }

    fun saveBudgetCategory(
        budgetId: String?,
        code: String,
        categoryName: String,
        monthlyLimit: Long,
        iconKey: String,
        sortOrder: Int,
        onDone: () -> Unit
    ) {
        if (categoryName.isBlank()) {
            _feedbackMessage.value = "Nama kategori tidak boleh kosong."
            return
        }
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.upsertBudget(
                userId = currentUserId,
                budgetId = budgetId,
                code = code,
                categoryName = categoryName,
                monthlyLimit = monthlyLimit,
                iconKey = iconKey,
                sortOrder = sortOrder
            )
            _isActionBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Anggaran \"$categoryName\" diperbarui."
                onDone()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal memperbarui anggaran."
            }
        }
    }

    fun importNov2026Seed() {
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.seedDefaultBudgetsIfEmpty(currentUserId)
            val result = repository.importNov2026SpreadsheetData(currentUserId)
            _isActionBusy.value = false
            result.onSuccess { count ->
                _selectedYear.value = 2026
                _selectedMonth.value = 11
                _feedbackMessage.value = "$count transaksi November 2026 dari lampiran berhasil dimuat."
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal mengimpor data lampiran."
            }
        }
    }

    fun computeWalletSummaries(
        transactions: List<TransactionItem>,
        year: Int,
        month: Int
    ): List<WalletSummary> {
        val targetYm = yearMonthKey(year, month)
        return WalletAccount.entries.map { acc ->
            val allAccTx = transactions.filter { it.walletAccount() == acc }
            val totalAllTime = allAccTx.sumOf { tx ->
                if (tx.transactionType() == TransactionType.INCOME) tx.amount else -tx.amount
            }
            val monthTx = allAccTx.filter { it.yearMonth == targetYm }
            val mIn = monthTx.filter { it.transactionType() == TransactionType.INCOME }.sumOf { it.amount }
            val mOut = monthTx.filter { it.transactionType() == TransactionType.EXPENSE }.sumOf { it.amount }
            WalletSummary(
                account = acc,
                totalBalanceAllTime = totalAllTime,
                monthIncome = mIn,
                monthExpense = mOut
            )
        }
    }

    fun computeBudgetStatuses(
        transactions: List<TransactionItem>,
        budgets: List<BudgetCategory>,
        year: Int,
        month: Int
    ): List<BudgetStatus> {
        val targetYm = yearMonthKey(year, month)
        val monthExpenses = transactions.filter {
            it.yearMonth == targetYm && it.transactionType() == TransactionType.EXPENSE
        }
        return budgets.map { budget ->
            val spent = monthExpenses
                .filter {
                    it.categoryCode.equals(budget.code, ignoreCase = true) ||
                        it.categoryName.equals(budget.categoryName, ignoreCase = true)
                }
                .sumOf { it.amount }
            val remaining = budget.monthlyLimit - spent
            val ratio = if (budget.monthlyLimit > 0L) {
                (spent.toFloat() / budget.monthlyLimit.toFloat())
            } else if (spent > 0L) 1.5f else 0f
            BudgetStatus(
                budget = budget,
                spent = spent,
                remaining = remaining,
                usedRatio = ratio
            )
        }
    }

    fun computeCategorySlices(
        transactions: List<TransactionItem>,
        year: Int,
        month: Int
    ): List<CategorySlice> {
        val targetYm = yearMonthKey(year, month)
        val monthExpenses = transactions.filter {
            it.yearMonth == targetYm && it.transactionType() == TransactionType.EXPENSE
        }
        val total = monthExpenses.sumOf { it.amount }.coerceAtLeast(1L)
        return monthExpenses
            .groupBy { it.categoryCode to it.categoryName }
            .map { (key, list) ->
                val sum = list.sumOf { it.amount }
                CategorySlice(
                    code = key.first,
                    name = key.second,
                    amount = sum,
                    percentage = (sum.toFloat() / total.toFloat()) * 100f
                )
            }
            .sortedByDescending { it.amount }
    }

    fun computeDailySummaries(
        transactions: List<TransactionItem>,
        year: Int,
        month: Int
    ): List<DailySummary> {
        val targetYm = yearMonthKey(year, month)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val monthTx = transactions.filter { it.yearMonth == targetYm }
        val byDay = monthTx.groupBy { tx ->
            Calendar.getInstance().apply { timeInMillis = tx.dateMillis }.get(Calendar.DAY_OF_MONTH)
        }

        return (1..maxDay).map { day ->
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dayTx = byDay[day].orEmpty()
            val inc = dayTx.filter { it.transactionType() == TransactionType.INCOME }.sumOf { it.amount }
            val exp = dayTx.filter { it.transactionType() == TransactionType.EXPENSE }.sumOf { it.amount }
            DailySummary(
                dayOfMonth = day,
                dateMillis = cal.timeInMillis,
                income = inc,
                expense = exp
            )
        }
    }

    fun computeAnnualRecap(
        transactions: List<TransactionItem>,
        targetYear: Int
    ): List<MonthlyAnnualRow> {
        val priorMandiriNet = transactions
            .filter { it.year < targetYear && it.walletAccount() == WalletAccount.MANDIRI }
            .sumOf { if (it.transactionType() == TransactionType.INCOME) it.amount else -it.amount }

        var runningMandiri = priorMandiriNet
        return (1..12).map { m ->
            val ym = yearMonthKey(targetYear, m)
            val mTx = transactions.filter { it.yearMonth == ym }

            val bcaIn = mTx.filter { it.walletAccount() == WalletAccount.BCA && it.transactionType() == TransactionType.INCOME }.sumOf { it.amount }
            val bcaOut = mTx.filter { it.walletAccount() == WalletAccount.BCA && it.transactionType() == TransactionType.EXPENSE }.sumOf { it.amount }

            val cashIn = mTx.filter { it.walletAccount() == WalletAccount.CASH && it.transactionType() == TransactionType.INCOME }.sumOf { it.amount }
            val cashOut = mTx.filter { it.walletAccount() == WalletAccount.CASH && it.transactionType() == TransactionType.EXPENSE }.sumOf { it.amount }

            val mandiriIn = mTx.filter { it.walletAccount() == WalletAccount.MANDIRI && it.transactionType() == TransactionType.INCOME }.sumOf { it.amount }
            val mandiriOut = mTx.filter { it.walletAccount() == WalletAccount.MANDIRI && it.transactionType() == TransactionType.EXPENSE }.sumOf { it.amount }

            runningMandiri += (mandiriIn - mandiriOut)

            MonthlyAnnualRow(
                month = m,
                bcaIn = bcaIn,
                bcaOut = bcaOut,
                cashIn = cashIn,
                cashOut = cashOut,
                mandiriSavingsIn = mandiriIn,
                mandiriSavingsOut = mandiriOut,
                mandiriCumulativeBalance = runningMandiri
            )
        }
    }

    private companion object {
        const val TAG = "FinanceVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
