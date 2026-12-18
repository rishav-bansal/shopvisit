package com.rishav.shopvisit.domain.model

/**
 * Result of a shop visit. Display text lives in the UI layer and the
 * persisted representation lives in the data layer.
 */
enum class VisitOutcome {
    ORDER_PLACED,
    NO_ORDER,
    SHOP_CLOSED
}
