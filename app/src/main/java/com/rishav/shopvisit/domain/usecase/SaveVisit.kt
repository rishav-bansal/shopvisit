package com.rishav.shopvisit.domain.usecase

import com.rishav.shopvisit.domain.model.Visit
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.domain.repository.VisitRepository
import com.rishav.shopvisit.domain.sync.SyncWorkScheduler
import java.time.Clock
import java.util.UUID
import kotlinx.coroutines.CancellationException

/**
 * Validates and stores a visit locally, then queues it for background sync.
 */
class SaveVisit(
    private val repository: VisitRepository,
    private val syncScheduler: SyncWorkScheduler,
    private val clock: Clock = Clock.systemUTC(),
    private val newId: () -> String = { UUID.randomUUID().toString() }
) {
    suspend operator fun invoke(shopName: String, outcome: VisitOutcome, note: String): SaveVisitResult {
        val trimmedName = shopName.trim()
        if (trimmedName.isEmpty()) return SaveVisitResult.MissingShopName

        val visit = Visit(
            id = newId(),
            shopName = trimmedName,
            outcome = outcome,
            note = note.trim(),
            createdAt = clock.millis()
        )

        try {
            repository.insert(visit)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            return SaveVisitResult.Failed(error)
        }

        // The visit is already safe on disk; a scheduling hiccup must not fail the save.
        runCatching { syncScheduler.schedule() }
        return SaveVisitResult.Saved(visit)
    }
}
