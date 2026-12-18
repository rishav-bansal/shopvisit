package com.rishav.shopvisit.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.rishav.shopvisit.R
import com.rishav.shopvisit.ui.home.HomeRoute
import com.rishav.shopvisit.ui.logvisit.LogVisitRoute
import kotlinx.coroutines.launch

/** App shell: owns navigation between destinations and app-wide UI such as snackbars. */
@Composable
fun VisitApp(modifier: Modifier = Modifier) {
    var destination by rememberSaveable { mutableStateOf(VisitDestination.Today) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val visitSavedMessage = stringResource(R.string.visit_saved)

    BackHandler(enabled = destination != VisitDestination.Today) {
        destination = VisitDestination.Today
    }

    AnimatedContent(
        targetState = destination,
        modifier = modifier,
        transitionSpec = {
            val forward = targetState == VisitDestination.LogVisit
            (slideInHorizontally { width -> if (forward) width else -width / 4 } + fadeIn())
                .togetherWith(slideOutHorizontally { width -> if (forward) -width / 4 else width } + fadeOut())
        },
        label = "destination"
    ) { target ->
        when (target) {
            VisitDestination.Today -> HomeRoute(
                onLogVisit = { destination = VisitDestination.LogVisit },
                snackbarHostState = snackbarHostState
            )
            VisitDestination.LogVisit -> LogVisitRoute(
                onBack = { destination = VisitDestination.Today },
                onVisitSaved = {
                    destination = VisitDestination.Today
                    scope.launch { snackbarHostState.showSnackbar(visitSavedMessage) }
                }
            )
        }
    }
}
