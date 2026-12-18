package com.rishav.shopvisit.domain.usecase

import com.rishav.shopvisit.domain.model.Visit
import com.rishav.shopvisit.domain.repository.VisitRepository
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow

class ObserveTodayVisits(private val repository: VisitRepository) {
    operator fun invoke(date: LocalDate, zone: ZoneId): Flow<List<Visit>> {
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return repository.observeCreatedBetween(start, end)
    }
}
