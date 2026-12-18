package com.rishav.shopvisit.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rishav.shopvisit.R
import com.rishav.shopvisit.di.AppViewModelFactory
import com.rishav.shopvisit.domain.model.Visit
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.domain.model.VisitSyncStatus
import com.rishav.shopvisit.ui.home.components.EmptyVisits
import com.rishav.shopvisit.ui.home.components.OfflineBanner
import com.rishav.shopvisit.ui.home.components.SyncSummaryCard
import com.rishav.shopvisit.ui.home.components.TodayHeader
import com.rishav.shopvisit.ui.home.components.VisitCard
import com.rishav.shopvisit.ui.theme.ShopVisitTheme

/** Stateful entry point: wires [HomeViewModel] to the stateless [HomeScreen]. */
@Composable
fun HomeRoute(
    onLogVisit: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelFactory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Pick up a date change when the user returns to the app on a new day.
    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(HomeIntent.RefreshLocalDay)
        onPauseOrDispose { }
    }

    HomeScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onLogVisit = onLogVisit,
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    onLogVisit: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onLogVisit,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.log_visit)) }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            TodayHeader(
                date = state.date,
                offline = state.offline,
                onOfflineChanged = { onIntent(HomeIntent.OfflineChanged(it)) }
            )
            Spacer(Modifier.height(16.dp))
            if (state.offline) {
                OfflineBanner()
                Spacer(Modifier.height(12.dp))
            }
            SyncSummaryCard(
                pendingCount = state.pendingCount,
                todayCount = state.visits.size,
                onSyncNow = { onIntent(HomeIntent.SyncNow) }
            )
            Spacer(Modifier.height(16.dp))

            if (state.visits.isEmpty()) {
                EmptyVisits(Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.visits, key = Visit::id) { visit ->
                        VisitCard(visit, Modifier.animateItem())
                    }
                }
            }
        }
    }
}

private val previewVisits = listOf(
    Visit(
        id = "sample",
        shopName = "Corner Market",
        outcome = VisitOutcome.ORDER_PLACED,
        note = "Placed a weekly order. Follow up about new products.",
        createdAt = System.currentTimeMillis(),
        syncStatus = VisitSyncStatus.SYNCED
    ),
    Visit(
        id = "sample-pending",
        shopName = "Green Grocer",
        outcome = VisitOutcome.NO_ORDER,
        note = "Owner was busy; revisit tomorrow.",
        createdAt = System.currentTimeMillis(),
        attemptCount = 1
    )
)

@Preview(name = "Home · light", showBackground = true)
@Composable
private fun HomeScreenLightPreview() {
    ShopVisitTheme {
        HomeScreen(
            state = HomeUiState(visits = previewVisits, pendingCount = 1, offline = true),
            onIntent = {},
            onLogVisit = {}
        )
    }
}

@Preview(name = "Home · dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun HomeScreenDarkPreview() {
    ShopVisitTheme(darkTheme = true) {
        HomeScreen(state = HomeUiState(visits = previewVisits), onIntent = {}, onLogVisit = {})
    }
}

@Preview(name = "Home · empty, large text", fontScale = 2f, showBackground = true)
@Composable
private fun HomeScreenLargeTextPreview() {
    ShopVisitTheme {
        HomeScreen(state = HomeUiState(), onIntent = {}, onLogVisit = {})
    }
}
