package com.rishav.shopvisit.ui.logvisit

import com.rishav.shopvisit.domain.model.VisitOutcome

sealed interface LogVisitIntent {
    data class ShopNameChanged(val value: String) : LogVisitIntent
    data class OutcomeChanged(val value: VisitOutcome) : LogVisitIntent
    data class NoteChanged(val value: String) : LogVisitIntent
    data object Save : LogVisitIntent
}
