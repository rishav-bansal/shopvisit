package com.rishav.shopvisit.domain.usecase

import com.rishav.shopvisit.domain.sync.SyncWorkScheduler

class SyncVisitsNow(private val syncScheduler: SyncWorkScheduler) {
    suspend operator fun invoke() = syncScheduler.syncNow()
}
