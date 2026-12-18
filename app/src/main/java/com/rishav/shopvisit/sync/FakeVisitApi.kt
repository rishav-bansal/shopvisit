package com.rishav.shopvisit.sync

import com.rishav.shopvisit.domain.model.Visit
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class FakeVisitApi(
    private val isOffline: () -> Boolean,
    private val responseDelayMs: Long = 350L,
    initialAcceptedIds: Set<String> = emptySet(),
    private val onAccepted: (Set<String>) -> Unit = {}
) : VisitApi {
    private val acceptedIds = initialAcceptedIds.toMutableSet()

    @Volatile
    private var loseNextResponse = false

    @Volatile
    var acceptedCount: Int = initialAcceptedIds.size
        private set

    fun simulateLostResponseAfterNextAccept() {
        loseNextResponse = true
    }

    override suspend fun submit(visit: Visit) {
        delay(responseDelayMs.milliseconds)
        synchronized(acceptedIds) {
            if (visit.id in acceptedIds) return
            if (isOffline()) throw IllegalStateException("Simulated offline")

            acceptedIds += visit.id
            acceptedCount = acceptedIds.size
            onAccepted(acceptedIds.toSet())
            if (loseNextResponse) {
                loseNextResponse = false
                throw IllegalStateException("Simulated lost server response")
            }
        }
    }
}
