package com.rishav.shopvisit.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface OfflineMode {
    val isOffline: StateFlow<Boolean>
    fun setOffline(value: Boolean)
}
