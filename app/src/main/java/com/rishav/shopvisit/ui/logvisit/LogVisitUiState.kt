package com.rishav.shopvisit.ui.logvisit

import androidx.compose.runtime.Immutable
import com.rishav.shopvisit.domain.model.VisitOutcome

@Immutable
data class LogVisitUiState(
    val shopName: String = "",
    val outcome: VisitOutcome = VisitOutcome.ORDER_PLACED,
    val note: String = "",
    val isSaving: Boolean = false,
    val error: LogVisitError? = null
) {
    val canSave: Boolean get() = shopName.isNotBlank() && !isSaving

    companion object {
        const val NOTE_MAX_LENGTH = 500
    }
}
