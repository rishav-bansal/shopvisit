package com.rishav.shopvisit.data

import com.rishav.shopvisit.domain.model.Visit
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.domain.model.VisitSyncStatus

internal fun VisitEntity.toDomain() = Visit(
    id = id,
    shopName = shopName,
    outcome = outcome.toVisitOutcome(),
    note = note,
    createdAt = createdAt,
    syncStatus = VisitSyncStatus.valueOf(syncStatus),
    attemptCount = attemptCount,
    lastError = lastError
)

internal fun Visit.toEntity() = VisitEntity(
    id = id,
    shopName = shopName,
    outcome = outcome.toStorageValue(),
    note = note,
    createdAt = createdAt,
    syncStatus = syncStatus.name,
    attemptCount = attemptCount,
    lastError = lastError
)

/**
 * Persisted column values. These are already stored on devices, so they must
 * never change, even if the user-facing labels do.
 */
private object OutcomeColumn {
    const val ORDER_PLACED = "Order placed"
    const val NO_ORDER = "No order"
    const val SHOP_CLOSED = "Shop closed"
}

private fun VisitOutcome.toStorageValue(): String = when (this) {
    VisitOutcome.ORDER_PLACED -> OutcomeColumn.ORDER_PLACED
    VisitOutcome.NO_ORDER -> OutcomeColumn.NO_ORDER
    VisitOutcome.SHOP_CLOSED -> OutcomeColumn.SHOP_CLOSED
}

private fun String.toVisitOutcome(): VisitOutcome = when (this) {
    OutcomeColumn.ORDER_PLACED -> VisitOutcome.ORDER_PLACED
    OutcomeColumn.NO_ORDER -> VisitOutcome.NO_ORDER
    OutcomeColumn.SHOP_CLOSED -> VisitOutcome.SHOP_CLOSED
    else -> throw IllegalArgumentException("Unknown visit outcome: $this")
}
