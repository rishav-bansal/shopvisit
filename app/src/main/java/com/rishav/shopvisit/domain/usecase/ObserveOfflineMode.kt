package com.rishav.shopvisit.domain.usecase

import com.rishav.shopvisit.domain.repository.OfflineMode
import kotlinx.coroutines.flow.StateFlow

class ObserveOfflineMode(private val offlineMode: OfflineMode) {
    operator fun invoke(): StateFlow<Boolean> = offlineMode.isOffline
}
