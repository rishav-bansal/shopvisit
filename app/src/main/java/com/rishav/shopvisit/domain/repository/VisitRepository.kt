package com.rishav.shopvisit.domain.repository

import com.rishav.shopvisit.domain.model.Visit
import kotlinx.coroutines.flow.Flow

interface VisitRepository {
    fun observeCreatedBetween(startMillis: Long, endMillis: Long): Flow<List<Visit>>
    fun observePendingCount(): Flow<Int>
    suspend fun pendingVisits(): List<Visit>
    suspend fun insert(visit: Visit)
    suspend fun markSynced(id: String)
    suspend fun recordFailure(id: String, error: String)
}
