package com.rishav.shopvisit.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rishav.shopvisit.R
import com.rishav.shopvisit.ui.theme.statusColors

@Composable
internal fun SyncSummaryCard(
    pendingCount: Int,
    todayCount: Int,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val waiting = pendingCount > 0
    val tone = if (waiting) MaterialTheme.statusColors.warning else MaterialTheme.statusColors.positive

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = tone.container, contentColor = tone.content)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (waiting) Icons.Outlined.CloudQueue else Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = if (waiting) {
                        pluralStringResource(R.plurals.visits_waiting_to_sync, pendingCount, pendingCount)
                    } else {
                        stringResource(R.string.all_visits_synced)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (waiting) {
                Text(stringResource(R.string.saved_safely_on_phone), style = MaterialTheme.typography.bodyMedium)
                Button(
                    onClick = onSyncNow,
                    modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.sync_now))
                }
            } else {
                Text(
                    pluralStringResource(R.plurals.today_visit_count, todayCount, todayCount),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
