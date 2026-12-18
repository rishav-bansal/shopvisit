package com.rishav.shopvisit.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE createdAt >= :start AND createdAt < :end ORDER BY createdAt DESC")
    fun observeVisitsForDay(start: Long, end: Long): Flow<List<VisitEntity>>

    @Query("SELECT COUNT(*) FROM visits WHERE syncStatus = 'PENDING'")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM visits WHERE syncStatus = 'PENDING' ORDER BY createdAt ASC")
    suspend fun getPendingVisits(): List<VisitEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(visit: VisitEntity)

    @Query("UPDATE visits SET syncStatus = 'SYNCED', lastError = NULL WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("UPDATE visits SET attemptCount = attemptCount + 1, lastError = :error WHERE id = :id")
    suspend fun recordFailure(id: String, error: String)
}
