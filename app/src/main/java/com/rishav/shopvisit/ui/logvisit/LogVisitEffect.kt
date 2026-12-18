package com.rishav.shopvisit.ui.logvisit

/** One-off events that the UI consumes exactly once. */
sealed interface LogVisitEffect {
    data object VisitSaved : LogVisitEffect
}
