package com.rishav.shopvisit.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.rishav.shopvisit.ui.theme.StatusTone

/** Rounded icon + label pill. Colors animate when [tone] changes. */
@Composable
fun StatusPill(
    label: String,
    icon: ImageVector,
    tone: StatusTone,
    modifier: Modifier = Modifier
) {
    val container by animateColorAsState(tone.container, tween(220), label = "pill container")
    val content by animateColorAsState(tone.content, tween(220), label = "pill content")

    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = container) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = content, style = MaterialTheme.typography.labelLarge)
        }
    }
}
