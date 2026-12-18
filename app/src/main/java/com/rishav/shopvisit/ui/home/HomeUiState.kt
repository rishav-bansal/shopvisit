package com.rishav.shopvisit.ui.home

import androidx.compose.runtime.Immutable
import com.rishav.shopvisit.domain.model.Visit
import java.time.LocalDate

@Immutable
data class HomeUiState(
    val date: LocalDate = LocalDate.now(),
    val visits: List<Visit> = emptyList(),
    val pendingCount: Int = 0,
    val offline: Boolean = false
)
