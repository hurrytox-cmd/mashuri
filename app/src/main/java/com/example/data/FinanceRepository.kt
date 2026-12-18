package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BudgetCategory
import com.example.model.DefaultCategories
import com.example.model.Nov2026SpreadsheetSeed
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.WalletAccount
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class FinanceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
    }

    fun observeTransactions(userId: String): Flow<List<TransactionItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi pengguna berubah." }
        val path = "users/$uid/transactions"
        emitAll(
            db.collection("users").document(uid).collection("transactions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TransactionItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.dateMillis }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBudgets(userId: String): Flow<List<BudgetCategory>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi pengguna berubah." }
        val path = "users/$uid/budgets"
        emitAll(
            db.collection("users").document(uid).collection("budgets")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BudgetCategory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addTransaction(
        userId: String,
        type: TransactionType,
        account: WalletAccount,
        categoryCode: String,
        categoryName: String,
        amount: Long,
        note: String,
        dateMillis: Long,
        year: Int,
        month: Int,
        yearMonth: String
    ): Result<Unit> {
        var docPath = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak cocok." }
            require(amount in 1L..1_000_000_000_000L) { "Nominal harus lebih dari Rp0." }
            require(categoryCode.isNotBlank() && categoryCode.length <= 16) { "Kode kategori tidak valid." }
            require(categoryName.isNotBlank() && categoryName.length <= 60) { "Nama kategori tidak valid." }
            require(dateMillis > 0L) { "Tanggal tidak valid." }
            require(year in 2000..2100 && month in 1..12) { "Periode bulan/tahun tidak valid." }

            val cleanNote = note.trim().take(200)
            val docRef = db.collection("users").document(uid).collection("transactions").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "type" to type.name,
                "account" to account.name,
                "categoryCode" to categoryCode.trim().take(16),
                "categoryName" to categoryName.trim().take(60),
                "amount" to amount,
                "note" to cleanNote,
                "dateMillis" to dateMillis,
                "yearMonth" to yearMonth,
                "year" to year,
                "month" to month,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit> {
        var docPath = "users/$userId/transactions/$transactionId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak cocok." }
            require(transactionId.isNotBlank()) { "ID transaksi kosong." }
            val docRef = db.collection("users").document(uid).collection("transactions").document(transactionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertBudget(
        userId: String,
        budgetId: String?,
        code: String,
        categoryName: String,
        monthlyLimit: Long,
        iconKey: String,
        sortOrder: Int
    ): Result<Unit> {
        val safeCode = code.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_\\-]"), "").ifBlank { "X" }.take(16)
        val docId = budgetId?.takeIf { it.isNotBlank() } ?: "cat_${safeCode}_${System.currentTimeMillis()}"
        var docPath = "users/$userId/budgets/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak cocok." }
            require(categoryName.isNotBlank() && categoryName.length <= 60) { "Nama kategori wajib diisi." }
            require(monthlyLimit in 0L..1_000_000_000_000L) { "Batas anggaran tidak valid." }

            val docRef = db.collection("users").document(uid).collection("budgets").document(docId)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "code" to safeCode,
                        "categoryName" to categoryName.trim().take(60),
                        "monthlyLimit" to monthlyLimit,
                        "iconKey" to iconKey.trim().take(32).ifBlank { "receipt" },
                        "sortOrder" to sortOrder.coerceIn(0, 100),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "code" to safeCode,
                        "categoryName" to categoryName.trim().take(60),
                        "monthlyLimit" to monthlyLimit,
                        "iconKey" to iconKey.trim().take(32).ifBlank { "receipt" },
                        "sortOrder" to sortOrder.coerceIn(0, 100),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultBudgetsIfEmpty(userId: String): Result<Unit> {
        val collectionPath = "users/$userId/budgets"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak cocok." }
            val budgetsRef = db.collection("users").document(uid).collection("budgets")
            val existing = budgetsRef.limit(1).get().await()
            if (!existing.isEmpty) return Result.success(Unit)

            val batch = db.batch()
            DefaultCategories.expenseCategories.forEach { seed ->
                val docRef = budgetsRef.document(seed.docId)
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "code" to seed.code,
                        "categoryName" to seed.name,
                        "monthlyLimit" to seed.defaultLimit,
                        "iconKey" to seed.iconKey,
                        "sortOrder" to seed.sortOrder,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, collectionPath)
            Result.failure(e)
        }
    }

    suspend fun importNov2026SpreadsheetData(userId: String): Result<Int> {
        val collectionPath = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak cocok." }
            val txRef = db.collection("users").document(uid).collection("transactions")
            val rows = Nov2026SpreadsheetSeed.rows
            val batch = db.batch()
            rows.forEachIndexed { index, row ->
                val docId = String.format(Locale.US, "nov2026_seed_%03d", index + 1)
                val dateMillis = Nov2026SpreadsheetSeed.dateMillisForNov2026(row.day) + (index * 1000L)
                batch.set(
                    txRef.document(docId),
                    mapOf(
                        "userId" to uid,
                        "type" to row.type.name,
                        "account" to row.account.name,
                        "categoryCode" to row.categoryCode,
                        "categoryName" to row.categoryName,
                        "amount" to row.amount,
                        "note" to row.note,
                        "dateMillis" to dateMillis,
                        "yearMonth" to "2026-11",
                        "year" to 2026,
                        "month" to 11,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(rows.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, collectionPath)
            Result.failure(e)
        }
    }
}
