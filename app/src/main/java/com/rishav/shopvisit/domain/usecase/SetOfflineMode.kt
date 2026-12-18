package com.rishav.shopvisit.domain.usecase

import com.rishav.shopvisit.domain.repository.OfflineMode
import com.rishav.shopvisit.domain.sync.SyncWorkScheduler

/**
 * Toggles simulated offline mode. Coming back online immediately flushes pending visits.
 */
class SetOfflineMode(
    private val offlineMode: OfflineMode,
    private val syncScheduler: SyncWorkScheduler
) {
    suspend operator fun invoke(offline: Boolean) {
        offlineMode.setOffline(offline)
        if (!offline) syncScheduler.syncNow()
    }
}
