package com.rishav.shopvisit.sync

import com.rishav.shopvisit.domain.repository.VisitRepository
import kotlinx.coroutines.CancellationException

data class SyncResult(val attempted: Int, val failed: Int)

class SyncRunner(
    private val visits: VisitRepository,
    private val api: VisitApi
) {
    suspend fun syncPending(): SyncResult {
        val pending = visits.pendingVisits()
        var failures = 0

        pending.forEach { visit ->
            try {
                api.submit(visit)
                visits.markSynced(visit.id)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                failures++
                visits.recordFailure(visit.id, error.message ?: "Unknown sync error")
            }
        }
        return SyncResult(attempted = pending.size, failed = failures)
    }
}
