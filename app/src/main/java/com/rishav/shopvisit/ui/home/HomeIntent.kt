package com.rishav.shopvisit.ui.home

sealed interface HomeIntent {
    data object SyncNow : HomeIntent
    data class OfflineChanged(val offline: Boolean) : HomeIntent
    data object RefreshLocalDay : HomeIntent
}
