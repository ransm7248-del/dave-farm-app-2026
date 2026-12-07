package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Calendar

enum class AppLanguage {
    EN,
    BN
}

enum class FarmCategory {
    DAIRY,
    AQUACULTURE,
    POULTRY
}

enum class BatchHealthStatus {
    HEALTHY,
    ATTENTION,
    COMPLETED
}

enum class LedgerEntryType {
    INCOME,
    EXPENSE
}

enum class LedgerCategory {
    DAIRY,
    AQUACULTURE,
    POULTRY,
    FEED,
    VET,
    LABOR,
    OTHER
}

inline fun <reified T : Enum<T>> safeEnumValueOf(raw: String?, default: T): T {
    if (raw.isNullOrBlank()) return default
    return enumValues<T>().firstOrNull { it.name == raw } ?: default
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val farmName: String = "DAVE Integrated Farm",
    val ownerName: String = "DAVE Farmer",
    val location: String = "Malaysia",
    val language: String = AppLanguage.EN.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedLanguage(): AppLanguage = safeEnumValueOf(language, AppLanguage.EN)
}

@Keep
@IgnoreExtraProperties
data class FarmBatch(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = FarmCategory.DAIRY.name,
    val quantity: Long = 1L,
    val unit: String = "Heads",
    val healthStatus: String = BatchHealthStatus.HEALTHY.name,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedCategory(): FarmCategory = safeEnumValueOf(category, FarmCategory.DAIRY)
    fun resolvedHealthStatus(): BatchHealthStatus = safeEnumValueOf(healthStatus, BatchHealthStatus.HEALTHY)
}

@Keep
@IgnoreExtraProperties
data class YieldLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val batchId: String = "GENERAL",
    val batchName: String = "",
    val category: String = FarmCategory.DAIRY.name,
    val amount: Double = 0.0,
    val unit: String = "Liters",
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedCategory(): FarmCategory = safeEnumValueOf(category, FarmCategory.DAIRY)
}

@Keep
@IgnoreExtraProperties
data class LedgerEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val entryType: String = LedgerEntryType.INCOME.name,
    val category: String = LedgerCategory.DAIRY.name,
    val amountMYR: Double = 0.0,
    val partyName: String? = null,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedEntryType(): LedgerEntryType = safeEnumValueOf(entryType, LedgerEntryType.INCOME)
    fun resolvedCategory(): LedgerCategory = safeEnumValueOf(category, LedgerCategory.OTHER)
}

data class FarmMetricsSummary(
    val totalIncomeMYR: Double = 0.0,
    val totalExpenseMYR: Double = 0.0,
    val netBalanceMYR: Double = 0.0,
    val activeBatchCount: Int = 0,
    val attentionBatchCount: Int = 0,
    val totalStockCount: Long = 0L,
    val dairyYieldTotal: Double = 0.0,
    val aquaYieldTotal: Double = 0.0,
    val poultryYieldTotal: Double = 0.0,
    val todayYieldCount: Int = 0
)

fun computeFarmMetrics(
    batches: List<FarmBatch>,
    yields: List<YieldLog>,
    ledger: List<LedgerEntry>,
    nowMillis: Long = System.currentTimeMillis()
): FarmMetricsSummary {
    var income = 0.0
    var expense = 0.0
    for (entry in ledger) {
        when (entry.resolvedEntryType()) {
            LedgerEntryType.INCOME -> income += entry.amountMYR
            LedgerEntryType.EXPENSE -> expense += entry.amountMYR
        }
    }

    var activeBatches = 0
    var attentionBatches = 0
    var totalStock = 0L
    for (batch in batches) {
        val status = batch.resolvedHealthStatus()
        if (status != BatchHealthStatus.COMPLETED) {
            activeBatches++
            totalStock += batch.quantity.coerceAtLeast(0L)
        }
        if (status == BatchHealthStatus.ATTENTION) {
            attentionBatches++
        }
    }

    val startOfDayMillis = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    var dairyTotal = 0.0
    var aquaTotal = 0.0
    var poultryTotal = 0.0
    var todayCount = 0
    for (log in yields) {
        when (log.resolvedCategory()) {
            FarmCategory.DAIRY -> dairyTotal += log.amount
            FarmCategory.AQUACULTURE -> aquaTotal += log.amount
            FarmCategory.POULTRY -> poultryTotal += log.amount
        }
        val tsMillis = log.createdAt?.toDate()?.time ?: nowMillis
        if (tsMillis >= startOfDayMillis) {
            todayCount++
        }
    }

    return FarmMetricsSummary(
        totalIncomeMYR = income,
        totalExpenseMYR = expense,
        netBalanceMYR = income - expense,
        activeBatchCount = activeBatches,
        attentionBatchCount = attentionBatches,
        totalStockCount = totalStock,
        dairyYieldTotal = dairyTotal,
        aquaYieldTotal = aquaTotal,
        poultryYieldTotal = poultryTotal,
        todayYieldCount = todayCount
    )
}
