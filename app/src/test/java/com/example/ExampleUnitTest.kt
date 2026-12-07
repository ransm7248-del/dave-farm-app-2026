package com.example

import com.example.data.model.BatchHealthStatus
import com.example.data.model.FarmBatch
import com.example.data.model.FarmCategory
import com.example.data.model.LedgerCategory
import com.example.data.model.LedgerEntry
import com.example.data.model.LedgerEntryType
import com.example.data.model.YieldLog
import com.example.data.model.computeFarmMetrics
import com.example.data.model.safeEnumValueOf
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testComputeFarmMetricsAndSafeEnumFallback() {
        val nowMillis = 1_764_576_000_000L
        val todayTs = Timestamp(nowMillis / 1000L, 0)

        val batches = listOf(
            FarmBatch(
                id = "b1",
                name = "Dairy Shed A",
                category = FarmCategory.DAIRY.name,
                quantity = 20L,
                unit = "Cows",
                healthStatus = BatchHealthStatus.HEALTHY.name
            ),
            FarmBatch(
                id = "b2",
                name = "Layer Coop B",
                category = FarmCategory.POULTRY.name,
                quantity = 300L,
                unit = "Hens",
                healthStatus = BatchHealthStatus.ATTENTION.name
            ),
            FarmBatch(
                id = "b3",
                name = "Old Pond",
                category = FarmCategory.AQUACULTURE.name,
                quantity = 500L,
                unit = "Fish",
                healthStatus = BatchHealthStatus.COMPLETED.name
            )
        )

        val yields = listOf(
            YieldLog(
                id = "y1",
                batchId = "b1",
                batchName = "Dairy Shed A",
                category = FarmCategory.DAIRY.name,
                amount = 120.5,
                unit = "Liters",
                createdAt = todayTs
            ),
            YieldLog(
                id = "y2",
                batchId = "b2",
                batchName = "Layer Coop B",
                category = FarmCategory.POULTRY.name,
                amount = 250.0,
                unit = "Eggs",
                createdAt = todayTs
            )
        )

        val ledger = listOf(
            LedgerEntry(
                id = "l1",
                title = "Milk Sale",
                entryType = LedgerEntryType.INCOME.name,
                category = LedgerCategory.DAIRY.name,
                amountMYR = 640.0
            ),
            LedgerEntry(
                id = "l2",
                title = "Feed Purchase",
                entryType = LedgerEntryType.EXPENSE.name,
                category = LedgerCategory.FEED.name,
                amountMYR = 215.5
            )
        )

        val summary = computeFarmMetrics(batches, yields, ledger, nowMillis)
        assertEquals(640.0, summary.totalIncomeMYR, 0.01)
        assertEquals(215.5, summary.totalExpenseMYR, 0.01)
        assertEquals(424.5, summary.netBalanceMYR, 0.01)
        assertEquals(2, summary.activeBatchCount)
        assertEquals(1, summary.attentionBatchCount)
        assertEquals(320L, summary.totalStockCount)
        assertEquals(120.5, summary.dairyYieldTotal, 0.01)
        assertEquals(250.0, summary.poultryYieldTotal, 0.01)
        assertEquals(2, summary.todayYieldCount)

        // Unknown future enum string must safely fall back without crashing
        assertEquals(
            FarmCategory.DAIRY,
            safeEnumValueOf("UNKNOWN_FUTURE_CATEGORY", FarmCategory.DAIRY)
        )
    }
}
