package com.rishav.shopvisit.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object VisitStatus {
    const val PENDING = "PENDING"
    const val SYNCED = "SYNCED"
}

@Entity(tableName = "visits")
data class VisitEntity(
    @PrimaryKey val id: String,
    val shopName: String,
    val outcome: String,
    val note: String,
    val createdAt: Long,
    val syncStatus: String = VisitStatus.PENDING,
    val attemptCount: Int = 0,
    val lastError: String? = null
)
