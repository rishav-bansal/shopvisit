package com.rishav.shopvisit.ui.home.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rishav.shopvisit.R
import com.rishav.shopvisit.domain.model.Visit
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.domain.model.VisitSyncStatus
import com.rishav.shopvisit.ui.common.StatusPill
import com.rishav.shopvisit.ui.common.icon
import com.rishav.shopvisit.ui.common.labelRes
import com.rishav.shopvisit.ui.common.tone
import com.rishav.shopvisit.ui.theme.statusColors

@Composable
internal fun OutcomePill(outcome: VisitOutcome, modifier: Modifier = Modifier) {
    val label = stringResource(outcome.labelRes)
    val accessibleLabel = stringResource(R.string.outcome_chip_description, label)
    StatusPill(
        label = label,
        icon = outcome.icon,
        tone = outcome.tone,
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = accessibleLabel }
    )
}

@Composable
internal fun SyncStatusPill(visit: Visit, modifier: Modifier = Modifier) {
    val synced = visit.syncStatus == VisitSyncStatus.SYNCED
    val label = stringResource(
        when {
            synced -> R.string.sync_status_synced
            visit.attemptCount > 0 -> R.string.sync_status_retrying
            else -> R.string.sync_status_pending
        }
    )
    StatusPill(
        label = label,
        icon = if (synced) Icons.Filled.Check else Icons.Outlined.CloudQueue,
        tone = if (synced) MaterialTheme.statusColors.positive else MaterialTheme.statusColors.warning,
        modifier = modifier
    )
}
