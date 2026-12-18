package com.rishav.shopvisit.domain.usecase

import com.rishav.shopvisit.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow

class ObservePendingCount(private val repository: VisitRepository) {
    operator fun invoke(): Flow<Int> = repository.observePendingCount()
}
