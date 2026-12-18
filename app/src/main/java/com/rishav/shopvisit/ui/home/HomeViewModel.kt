package com.rishav.shopvisit.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rishav.shopvisit.domain.usecase.ObserveOfflineMode
import com.rishav.shopvisit.domain.usecase.ObservePendingCount
import com.rishav.shopvisit.domain.usecase.ObserveTodayVisits
import com.rishav.shopvisit.domain.usecase.SetOfflineMode
import com.rishav.shopvisit.domain.usecase.SyncVisitsNow
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    observeTodayVisits: ObserveTodayVisits,
    observePendingCount: ObservePendingCount,
    observeOfflineMode: ObserveOfflineMode,
    private val setOfflineMode: SetOfflineMode,
    private val syncVisitsNow: SyncVisitsNow
) : ViewModel() {
    private val localDay = MutableStateFlow(currentLocalDay())

    private val todayVisits = localDay.flatMapLatest { (date, zone) ->
        observeTodayVisits(date, zone).map { visits -> date to visits }
    }

    val state: StateFlow<HomeUiState> = combine(
        todayVisits,
        observePendingCount(),
        observeOfflineMode()
    ) { (date, visits), pendingCount, offline ->
        HomeUiState(date = date, visits = visits, pendingCount = pendingCount, offline = offline)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        // Roll over to the new day if the screen stays open past midnight.
        viewModelScope.launch {
            while (true) {
                delay(60_000)
                onIntent(HomeIntent.RefreshLocalDay)
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.SyncNow -> viewModelScope.launch { syncVisitsNow() }
            is HomeIntent.OfflineChanged -> viewModelScope.launch { setOfflineMode(intent.offline) }
            HomeIntent.RefreshLocalDay -> localDay.value = currentLocalDay()
        }
    }

    private fun currentLocalDay(): Pair<LocalDate, ZoneId> = LocalDate.now() to ZoneId.systemDefault()
}
