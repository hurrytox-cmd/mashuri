package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Calendar
import java.util.TimeZone

enum class TransactionType(val label: String) {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran");

    companion object {
        fun fromRaw(raw: String): TransactionType =
            entries.firstOrNull { it.name == raw } ?: EXPENSE
    }
}

enum class WalletAccount(
    val label: String,
    val fullName: String,
    val subtitle: String,
    val isSavings: Boolean
) {
    BCA("BCA", "BCA Mobile", "Rekening Operasional", false),
    MANDIRI("Mandiri", "Mandiri Tabungan", "Rekening Tabungan", true),
    CASH("Cash", "Cash / Tunai", "Dompet Harian", false);

    companion object {
        fun fromRaw(raw: String): WalletAccount =
            entries.firstOrNull { it.name == raw } ?: BCA
    }
}

@Keep
@IgnoreExtraProperties
data class TransactionItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = TransactionType.EXPENSE.name,
    val account: String = WalletAccount.BCA.name,
    val categoryCode: String = "D",
    val categoryName: String = "Jajan & Konsumsi",
    val amount: Long = 0L,
    val note: String = "",
    val dateMillis: Long = 0L,
    val yearMonth: String = "2026-11",
    val year: Int = 2026,
    val month: Int = 11,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun transactionType(): TransactionType = TransactionType.fromRaw(type)
    fun walletAccount(): WalletAccount = WalletAccount.fromRaw(account)
}

@Keep
@IgnoreExtraProperties
data class BudgetCategory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val code: String = "A",
    val categoryName: String = "",
    val monthlyLimit: Long = 0L,
    val iconKey: String = "receipt",
    val sortOrder: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class BudgetCategorySeed(
    val docId: String,
    val code: String,
    val name: String,
    val defaultLimit: Long,
    val iconKey: String,
    val sortOrder: Int
)

object DefaultCategories {
    val expenseCategories: List<BudgetCategorySeed> = listOf(
        BudgetCategorySeed("cat_A", "A", "Tagihan Rutin & Kontrakan", 1_355_000L, "receipt", 0),
        BudgetCategorySeed("cat_B", "B", "Rumah Tangga", 1_900_000L, "home", 1),
        BudgetCategorySeed("cat_C", "C", "Tabungan", 1_000_000L, "savings", 2),
        BudgetCategorySeed("cat_D", "D", "Jajan & Konsumsi", 200_000L, "restaurant", 3),
        BudgetCategorySeed("cat_E", "E", "Hobi & Lifestyle", 100_000L, "palette", 4),
        BudgetCategorySeed("cat_F", "F", "Transportasi", 200_000L, "directions_car", 5),
        BudgetCategorySeed("cat_G", "G", "Kesehatan", 1_000_000L, "medical_services", 6),
        BudgetCategorySeed("cat_H", "H", "Jajan Wajib SS", 105_000L, "local_cafe", 7),
        BudgetCategorySeed("cat_I", "I", "Belanja Wajib SS", 105_000L, "shopping_bag", 8),
        BudgetCategorySeed("cat_J", "J", "Pekerjaan", 100_000L, "work", 9),
        BudgetCategorySeed("cat_K", "K", "Hutang", 100_000L, "credit_card", 10)
    )

    val incomeCategories: List<Pair<String, String>> = listOf(
        "IN" to "Gaji / Pemasukan Utama",
        "TRF" to "Transfer Masuk",
        "C" to "Setoran Tabungan",
        "OP" to "Operasional / Reimburse",
        "OTH" to "Pemasukan Lainnya"
    )
}

data class Nov2026SeedRow(
    val day: Int,
    val type: TransactionType,
    val account: WalletAccount,
    val categoryCode: String,
    val categoryName: String,
    val amount: Long,
    val note: String
)

object Nov2026SpreadsheetSeed {
    fun dateMillisForNov2026(day: Int): Long {
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.NOVEMBER)
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, 30))
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    val rows: List<Nov2026SeedRow> = listOf(
        Nov2026SeedRow(1, TransactionType.INCOME, WalletAccount.BCA, "IN", "Gaji / Pemasukan Utama", 580_000L, "Sisa saldo BCA"),
        Nov2026SeedRow(1, TransactionType.EXPENSE, WalletAccount.BCA, "TRF", "Tarik Tunai", 100_000L, "Tarik tunai"),
        Nov2026SeedRow(1, TransactionType.INCOME, WalletAccount.CASH, "IN", "In Tunai", 100_000L, "In tunai dari tarik tunai"),
        Nov2026SeedRow(14, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 12_000L, "Tenor teh"),
        Nov2026SeedRow(14, TransactionType.INCOME, WalletAccount.BCA, "TRF", "Transfer Masuk", 60_000L, "Trf Bby"),
        Nov2026SeedRow(14, TransactionType.INCOME, WalletAccount.CASH, "OTH", "Pemasukan Lainnya", 2_000L, "Nemu"),
        Nov2026SeedRow(14, TransactionType.INCOME, WalletAccount.MANDIRI, "C", "Tabungan", 100_000L, "Sisa Mandiri"),
        Nov2026SeedRow(14, TransactionType.EXPENSE, WalletAccount.CASH, "E", "Hobi & Lifestyle", 62_000L, "Cat akrilik dll"),
        Nov2026SeedRow(14, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 8_000L, "Cilok"),
        Nov2026SeedRow(14, TransactionType.EXPENSE, WalletAccount.BCA, "H", "Jajan Wajib SS", 25_000L, "Jajan ss"),
        Nov2026SeedRow(14, TransactionType.EXPENSE, WalletAccount.BCA, "G", "Kesehatan", 38_000L, "Obat beby"),
        Nov2026SeedRow(14, TransactionType.EXPENSE, WalletAccount.BCA, "D", "Jajan & Konsumsi", 26_500L, "Le Minerale galon"),
        Nov2026SeedRow(15, TransactionType.INCOME, WalletAccount.CASH, "TRF", "Transfer Masuk", 10_000L, "Dikasih beby"),
        Nov2026SeedRow(15, TransactionType.EXPENSE, WalletAccount.BCA, "I", "Belanja Wajib SS", 56_000L, "Belanja ss"),
        Nov2026SeedRow(16, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 13_500L, "Tenor + korek"),
        Nov2026SeedRow(17, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 11_000L, "Tenor"),
        Nov2026SeedRow(17, TransactionType.EXPENSE, WalletAccount.BCA, "F", "Transportasi", 50_000L, "Bensin pick up"),
        Nov2026SeedRow(17, TransactionType.INCOME, WalletAccount.CASH, "OP", "Operasional / Reimburse", 50_000L, "Ganti bensin pick up"),
        Nov2026SeedRow(17, TransactionType.INCOME, WalletAccount.BCA, "TRF", "Transfer Masuk", 20_000L, "Trf in Beby"),
        Nov2026SeedRow(17, TransactionType.EXPENSE, WalletAccount.CASH, "B", "Rumah Tangga", 22_000L, "Sayuran"),
        Nov2026SeedRow(17, TransactionType.EXPENSE, WalletAccount.CASH, "B", "Rumah Tangga", 5_000L, "Kopi"),
        Nov2026SeedRow(17, TransactionType.EXPENSE, WalletAccount.CASH, "B", "Rumah Tangga", 22_000L, "Es degan"),
        Nov2026SeedRow(17, TransactionType.INCOME, WalletAccount.CASH, "IN", "Gaji / Pemasukan Utama", 17_000L, "In cash"),
        Nov2026SeedRow(18, TransactionType.EXPENSE, WalletAccount.CASH, "J", "Pekerjaan", 9_000L, "Parkir mobil"),
        Nov2026SeedRow(18, TransactionType.EXPENSE, WalletAccount.BCA, "H", "Jajan Wajib SS", 18_500L, "Jajan ss"),
        Nov2026SeedRow(18, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 11_000L, "Tenor teh"),
        Nov2026SeedRow(19, TransactionType.EXPENSE, WalletAccount.BCA, "D", "Jajan & Konsumsi", 16_000L, "Mixue bby"),
        Nov2026SeedRow(20, TransactionType.INCOME, WalletAccount.CASH, "OP", "Operasional / Reimburse", 31_500L, "Diganti mixue"),
        Nov2026SeedRow(20, TransactionType.EXPENSE, WalletAccount.MANDIRI, "C", "Tabungan", 6_000L, "Admin bank Mandiri"),
        Nov2026SeedRow(20, TransactionType.EXPENSE, WalletAccount.BCA, "I", "Belanja Wajib SS", 20_700L, "Telur"),
        Nov2026SeedRow(21, TransactionType.EXPENSE, WalletAccount.BCA, "TRF", "Tarik Tunai", 100_000L, "Tarik tunai"),
        Nov2026SeedRow(21, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 23_000L, "Tenor dan bensin"),
        Nov2026SeedRow(21, TransactionType.INCOME, WalletAccount.CASH, "IN", "In Tunai", 100_000L, "In tunai"),
        Nov2026SeedRow(21, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 85_000L, "Jajan Ngayogjazz"),
        Nov2026SeedRow(23, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 19_500L, "Tenor dan jajan"),
        Nov2026SeedRow(23, TransactionType.INCOME, WalletAccount.CASH, "TRF", "Transfer Masuk", 10_000L, "Dikasih Beby"),
        Nov2026SeedRow(24, TransactionType.EXPENSE, WalletAccount.BCA, "D", "Jajan & Konsumsi", 46_500L, "Tenor 3 dll"),
        Nov2026SeedRow(24, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 13_500L, "Mie dan teh"),
        Nov2026SeedRow(25, TransactionType.INCOME, WalletAccount.BCA, "IN", "Gaji / Pemasukan Utama", 255_000L, "Pemasukan BCA"),
        Nov2026SeedRow(25, TransactionType.INCOME, WalletAccount.BCA, "OP", "Operasional / Reimburse", 1_700_000L, "Operasional event"),
        Nov2026SeedRow(25, TransactionType.EXPENSE, WalletAccount.BCA, "J", "Pekerjaan", 675_000L, "Uang makan Riki"),
        Nov2026SeedRow(25, TransactionType.EXPENSE, WalletAccount.BCA, "F", "Transportasi", 50_000L, "Bensin pick up"),
        Nov2026SeedRow(25, TransactionType.EXPENSE, WalletAccount.BCA, "E", "Hobi & Lifestyle", 380_000L, "Servis ampli"),
        Nov2026SeedRow(25, TransactionType.EXPENSE, WalletAccount.BCA, "H", "Jajan Wajib SS", 17_000L, "Jajan ss (trf mandiri)"),
        Nov2026SeedRow(25, TransactionType.EXPENSE, WalletAccount.BCA, "J", "Pekerjaan", 200_000L, "Tarik uang makanku"),
        Nov2026SeedRow(26, TransactionType.EXPENSE, WalletAccount.BCA, "J", "Pekerjaan", 200_000L, "Tarik op event"),
        Nov2026SeedRow(26, TransactionType.EXPENSE, WalletAccount.BCA, "F", "Transportasi", 100_000L, "Tarik sisa bensin pick up"),
        Nov2026SeedRow(27, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 24_000L, "Tenor 2"),
        Nov2026SeedRow(27, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 20_000L, "Makan"),
        Nov2026SeedRow(27, TransactionType.INCOME, WalletAccount.CASH, "OP", "Operasional / Reimburse", 200_000L, "Uang makan Uri"),
        Nov2026SeedRow(27, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 20_000L, "Makan"),
        Nov2026SeedRow(28, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 38_000L, "Konsumsi harian"),
        Nov2026SeedRow(29, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 25_000L, "Makan roko"),
        Nov2026SeedRow(29, TransactionType.EXPENSE, WalletAccount.CASH, "D", "Jajan & Konsumsi", 13_000L, "Makan"),
        Nov2026SeedRow(30, TransactionType.EXPENSE, WalletAccount.BCA, "E", "Hobi & Lifestyle", 51_000L, "Paket data")
    )
}
