package com.rishav.shopvisit.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rishav.shopvisit.domain.usecase.ObserveOfflineMode
import com.rishav.shopvisit.domain.usecase.ObservePendingCount
import com.rishav.shopvisit.domain.usecase.ObserveTodayVisits
import com.rishav.shopvisit.domain.usecase.SaveVisit
import com.rishav.shopvisit.domain.usecase.SetOfflineMode
import com.rishav.shopvisit.domain.usecase.SyncVisitsNow
import com.rishav.shopvisit.ui.home.HomeViewModel
import com.rishav.shopvisit.ui.logvisit.LogVisitViewModel

val AppViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val graph = appGraph()
        HomeViewModel(
            observeTodayVisits = ObserveTodayVisits(graph.visitRepository),
            observePendingCount = ObservePendingCount(graph.visitRepository),
            observeOfflineMode = ObserveOfflineMode(graph.offlineMode),
            setOfflineMode = SetOfflineMode(graph.offlineMode, graph.syncScheduler),
            syncVisitsNow = SyncVisitsNow(graph.syncScheduler)
        )
    }
    initializer {
        val graph = appGraph()
        LogVisitViewModel(
            saveVisit = SaveVisit(graph.visitRepository, graph.syncScheduler),
            savedState = createSavedStateHandle()
        )
    }
}

private fun CreationExtras.appGraph(): AppGraph =
    AppGraph.get(checkNotNull(this[APPLICATION_KEY]) { "Application missing from CreationExtras" })
