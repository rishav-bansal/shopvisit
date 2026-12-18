package com.rishav.shopvisit.ui.common

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.vector.ImageVector
import com.rishav.shopvisit.R
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.ui.theme.StatusTone
import com.rishav.shopvisit.ui.theme.statusColors

/** Presentation mapping for [VisitOutcome], shared by every screen that shows an outcome. */

@get:StringRes
val VisitOutcome.labelRes: Int
    get() = when (this) {
        VisitOutcome.ORDER_PLACED -> R.string.outcome_order_placed
        VisitOutcome.NO_ORDER -> R.string.outcome_no_order
        VisitOutcome.SHOP_CLOSED -> R.string.outcome_shop_closed
    }

@get:StringRes
val VisitOutcome.hintRes: Int
    get() = when (this) {
        VisitOutcome.ORDER_PLACED -> R.string.outcome_order_placed_hint
        VisitOutcome.NO_ORDER -> R.string.outcome_no_order_hint
        VisitOutcome.SHOP_CLOSED -> R.string.outcome_shop_closed_hint
    }

val VisitOutcome.icon: ImageVector
    get() = when (this) {
        VisitOutcome.ORDER_PLACED -> Icons.Outlined.ShoppingCart
        VisitOutcome.NO_ORDER -> Icons.Outlined.Block
        VisitOutcome.SHOP_CLOSED -> Icons.Outlined.Storefront
    }

val VisitOutcome.tone: StatusTone
    @Composable
    @ReadOnlyComposable
    get() = when (this) {
        VisitOutcome.ORDER_PLACED -> MaterialTheme.statusColors.positive
        VisitOutcome.NO_ORDER -> MaterialTheme.statusColors.warning
        VisitOutcome.SHOP_CLOSED -> MaterialTheme.statusColors.neutral
    }
