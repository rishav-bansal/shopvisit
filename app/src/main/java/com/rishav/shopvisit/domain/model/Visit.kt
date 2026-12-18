package com.rishav.shopvisit.domain.model

data class Visit(
    val id: String,
    val shopName: String,
    val outcome: VisitOutcome,
    val note: String,
    val createdAt: Long,
    val syncStatus: VisitSyncStatus = VisitSyncStatus.PENDING,
    val attemptCount: Int = 0,
    val lastError: String? = null
)
