package com.rishav.shopvisit.ui.logvisit.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.ui.common.hintRes
import com.rishav.shopvisit.ui.common.icon
import com.rishav.shopvisit.ui.common.labelRes
import com.rishav.shopvisit.ui.common.tone
import com.rishav.shopvisit.ui.theme.ShopVisitTheme

/** Single-choice list of outcomes, announced to accessibility services as a radio group. */
@Composable
internal fun OutcomeSelector(
    selected: VisitOutcome,
    onSelected: (VisitOutcome) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        VisitOutcome.entries.forEach { outcome ->
            OutcomeOption(
                outcome = outcome,
                selected = outcome == selected,
                enabled = enabled,
                onClick = { onSelected(outcome) }
            )
        }
    }
}

@Composable
private fun OutcomeOption(
    outcome: VisitOutcome,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val tone = outcome.tone
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (selected) tone.container else colors.surface,
        tween(200),
        label = "option container"
    )
    val border by animateColorAsState(
        if (selected) tone.content else colors.outlineVariant,
        tween(200),
        label = "option border"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            ),
        shape = MaterialTheme.shapes.medium,
        color = container,
        border = BorderStroke(if (selected) 2.dp else 1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(shape = CircleShape, color = if (selected) colors.surface else tone.container) {
                Icon(
                    outcome.icon,
                    contentDescription = null,
                    tint = tone.content,
                    modifier = Modifier.padding(10.dp).size(22.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(outcome.labelRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) tone.content else colors.onSurface
                )
                Text(
                    stringResource(outcome.hintRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) tone.content else colors.onSurfaceVariant
                )
            }
            SelectedMark(visible = selected, tint = tone.content)
        }
    }
}

@Composable
private fun SelectedMark(visible: Boolean, tint: Color) {
    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visible = visible,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = tint)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OutcomeSelectorPreview() {
    ShopVisitTheme {
        OutcomeSelector(
            selected = VisitOutcome.NO_ORDER,
            onSelected = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
