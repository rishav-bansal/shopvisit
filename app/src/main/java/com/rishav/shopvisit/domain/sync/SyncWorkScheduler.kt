package com.rishav.shopvisit.domain.sync

interface SyncWorkScheduler {
    fun schedule()
    suspend fun syncNow()
}
