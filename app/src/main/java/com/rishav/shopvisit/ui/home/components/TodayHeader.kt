package com.rishav.shopvisit.ui.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.rishav.shopvisit.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun TodayHeader(
    date: LocalDate,
    offline: Boolean,
    onOfflineChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val datePattern = stringResource(R.string.today_date_pattern)
    val dateLine = remember(datePattern, date) {
        date.format(DateTimeFormatter.ofPattern(datePattern, Locale.getDefault()))
    }

    Row(verticalAlignment = Alignment.Top, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text(
                dateLine,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                stringResource(R.string.today_title),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
        DemoMenu(offline = offline, onOfflineChanged = onOfflineChanged)
    }
}

@Composable
private fun DemoMenu(offline: Boolean, onOfflineChanged: (Boolean) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(
                            R.string.demo_menu_label_state,
                            stringResource(if (offline) R.string.demo_state_on else R.string.demo_state_off)
                        )
                    )
                },
                trailingIcon = { Switch(checked = offline, onCheckedChange = null) },
                onClick = {
                    onOfflineChanged(!offline)
                    expanded = false
                }
            )
        }
    }
}
