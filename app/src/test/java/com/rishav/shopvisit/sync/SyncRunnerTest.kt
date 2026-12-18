package com.rishav.shopvisit.sync

import com.rishav.shopvisit.domain.model.Visit
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.domain.model.VisitSyncStatus
import com.rishav.shopvisit.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SyncRunnerTest {
    @Test
    fun successfulSyncMarksVisitSynced() = runBlocking {
        val visit = visit("one")
        val store = MemoryVisitRepository(visit)
        val runner = SyncRunner(store, FakeVisitApi(isOffline = { false }, responseDelayMs = 0))

        val result = runner.syncPending()

        assertEquals(1, result.attempted)
        assertEquals(0, result.failed)
        assertEquals(VisitSyncStatus.SYNCED, store.get(visit.id).syncStatus)
        assertNull(store.get(visit.id).lastError)
    }

    @Test
    fun failureKeepsVisitPendingAndRecordsAttempt() = runBlocking {
        val visit = visit("one")
        val store = MemoryVisitRepository(visit)
        val runner = SyncRunner(store, FakeVisitApi(isOffline = { true }, responseDelayMs = 0))

        val result = runner.syncPending()

        assertEquals(1, result.failed)
        assertEquals(VisitSyncStatus.PENDING, store.get(visit.id).syncStatus)
        assertEquals(1, store.get(visit.id).attemptCount)
        assertEquals("Simulated offline", store.get(visit.id).lastError)
    }

    @Test
    fun laterRetryCanSucceed() = runBlocking {
        val visit = visit("one")
        val store = MemoryVisitRepository(visit)
        var offline = true
        val runner = SyncRunner(store, FakeVisitApi(isOffline = { offline }, responseDelayMs = 0))

        runner.syncPending()
        offline = false
        runner.syncPending()

        assertEquals(VisitSyncStatus.SYNCED, store.get(visit.id).syncStatus)
        assertEquals(1, store.get(visit.id).attemptCount)
    }

    @Test
    fun oneFailureDoesNotBlockOtherVisits() = runBlocking {
        val failed = visit("bad")
        val successful = visit("good")
        val store = MemoryVisitRepository(failed, successful)
        val api = object : VisitApi {
            override suspend fun submit(visit: Visit) {
                if (visit.id == failed.id) error("Rejected")
            }
        }

        val result = SyncRunner(store, api).syncPending()

        assertEquals(1, result.failed)
        assertEquals(VisitSyncStatus.PENDING, store.get(failed.id).syncStatus)
        assertEquals(VisitSyncStatus.SYNCED, store.get(successful.id).syncStatus)
    }

    @Test
    fun retryAfterLostResponseDoesNotCreateDuplicate() = runBlocking {
        val visit = visit("one")
        val store = MemoryVisitRepository(visit)
        var persistedServerIds = emptySet<String>()
        val api = FakeVisitApi(
            isOffline = { false },
            responseDelayMs = 0,
            onAccepted = { persistedServerIds = it }
        )
        api.simulateLostResponseAfterNextAccept()

        assertEquals(1, SyncRunner(store, api).syncPending().failed)
        assertEquals(VisitSyncStatus.PENDING, store.get(visit.id).syncStatus)

        // A new API instance models app restart while retaining the fake server ledger.
        val restartedApi = FakeVisitApi(
            isOffline = { false },
            responseDelayMs = 0,
            initialAcceptedIds = persistedServerIds,
            onAccepted = { persistedServerIds = it }
        )
        assertEquals(0, SyncRunner(store, restartedApi).syncPending().failed)
        assertEquals(VisitSyncStatus.SYNCED, store.get(visit.id).syncStatus)
        assertEquals(1, restartedApi.acceptedCount)
    }

    private fun visit(id: String) = Visit(
        id = id,
        shopName = "Shop $id",
        outcome = VisitOutcome.ORDER_PLACED,
        note = "",
        createdAt = 1L
    )

    private class MemoryVisitRepository(vararg visits: Visit) : VisitRepository {
        private val rows = visits.associateByTo(mutableMapOf()) { it.id }

        override fun observeCreatedBetween(startMillis: Long, endMillis: Long): Flow<List<Visit>> =
            emptyFlow()

        override fun observePendingCount(): Flow<Int> = emptyFlow()

        override suspend fun pendingVisits(): List<Visit> =
            rows.values.filter { it.syncStatus == VisitSyncStatus.PENDING }

        override suspend fun insert(visit: Visit) {
            rows[visit.id] = visit
        }

        override suspend fun markSynced(id: String) {
            rows[id] = rows.getValue(id).copy(syncStatus = VisitSyncStatus.SYNCED, lastError = null)
        }

        override suspend fun recordFailure(id: String, error: String) {
            val old = rows.getValue(id)
            rows[id] = old.copy(attemptCount = old.attemptCount + 1, lastError = error)
        }

        fun get(id: String): Visit = rows.getValue(id)
    }
}
