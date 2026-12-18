package com.rishav.shopvisit.domain.usecase

import com.rishav.shopvisit.domain.model.Visit
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.domain.repository.VisitRepository
import com.rishav.shopvisit.domain.sync.SyncWorkScheduler
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveVisitTest {
    private val repository = RecordingRepository()
    private val scheduler = RecordingScheduler()
    private val saveVisit = SaveVisit(
        repository = repository,
        syncScheduler = scheduler,
        clock = Clock.fixed(Instant.ofEpochMilli(42L), ZoneOffset.UTC),
        newId = { "id-1" }
    )

    @Test
    fun savesTrimmedVisitAndSchedulesSync() = runBlocking {
        val result = saveVisit("  Corner Market  ", VisitOutcome.NO_ORDER, "  call back  ")

        val saved = (result as SaveVisitResult.Saved).visit
        assertEquals("Corner Market", saved.shopName)
        assertEquals("call back", saved.note)
        assertEquals(42L, saved.createdAt)
        assertEquals(listOf(saved), repository.inserted)
        assertEquals(1, scheduler.scheduled)
    }

    @Test
    fun blankShopNameIsRejectedWithoutTouchingStorage() = runBlocking {
        val result = saveVisit("   ", VisitOutcome.ORDER_PLACED, "")

        assertEquals(SaveVisitResult.MissingShopName, result)
        assertTrue(repository.inserted.isEmpty())
        assertEquals(0, scheduler.scheduled)
    }

    @Test
    fun storageFailureIsReportedAndSyncNotScheduled() = runBlocking {
        repository.failWith = IllegalStateException("disk full")

        val result = saveVisit("Corner Market", VisitOutcome.ORDER_PLACED, "")

        assertTrue(result is SaveVisitResult.Failed)
        assertEquals(0, scheduler.scheduled)
    }

    private class RecordingRepository : VisitRepository {
        val inserted = mutableListOf<Visit>()
        var failWith: Exception? = null

        override fun observeCreatedBetween(startMillis: Long, endMillis: Long): Flow<List<Visit>> = emptyFlow()
        override fun observePendingCount(): Flow<Int> = emptyFlow()
        override suspend fun pendingVisits(): List<Visit> = emptyList()
        override suspend fun insert(visit: Visit) {
            failWith?.let { throw it }
            inserted += visit
        }
        override suspend fun markSynced(id: String) = Unit
        override suspend fun recordFailure(id: String, error: String) = Unit
    }

    private class RecordingScheduler : SyncWorkScheduler {
        var scheduled = 0
        override fun schedule() {
            scheduled++
        }
        override suspend fun syncNow() = Unit
    }
}
