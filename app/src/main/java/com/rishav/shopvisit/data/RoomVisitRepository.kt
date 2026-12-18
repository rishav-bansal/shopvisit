package com.rishav.shopvisit.data

import com.rishav.shopvisit.domain.model.Visit
import com.rishav.shopvisit.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomVisitRepository(private val dao: VisitDao) : VisitRepository {
    override fun observeCreatedBetween(startMillis: Long, endMillis: Long): Flow<List<Visit>> =
        dao.observeVisitsForDay(startMillis, endMillis).map { rows -> rows.map(VisitEntity::toDomain) }

    override fun observePendingCount(): Flow<Int> = dao.observePendingCount()

    override suspend fun pendingVisits(): List<Visit> =
        dao.getPendingVisits().map(VisitEntity::toDomain)

    override suspend fun insert(visit: Visit) {
        dao.insert(visit.toEntity())
    }

    override suspend fun markSynced(id: String) {
        dao.markSynced(id)
    }

    override suspend fun recordFailure(id: String, error: String) {
        dao.recordFailure(id, error)
    }
}
