package com.rishav.shopvisit.domain.usecase

import com.rishav.shopvisit.domain.model.Visit

sealed interface SaveVisitResult {
    data class Saved(val visit: Visit) : SaveVisitResult
    data object MissingShopName : SaveVisitResult
    data class Failed(val cause: Throwable) : SaveVisitResult
}
