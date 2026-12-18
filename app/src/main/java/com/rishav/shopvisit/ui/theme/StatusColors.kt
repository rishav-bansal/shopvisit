package com.rishav.shopvisit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** A foreground/background pair used for status pills, banners and highlights. */
@Immutable
data class StatusTone(val content: Color, val container: Color)

/** Brand status colors that Material's [androidx.compose.material3.ColorScheme] doesn't cover. */
@Immutable
data class StatusColors(
    val positive: StatusTone,
    val warning: StatusTone,
    val neutral: StatusTone
)

internal val LightStatusColors = StatusColors(
    positive = StatusTone(SyncedText, SyncedSurface),
    warning = StatusTone(PendingText, PendingSurface),
    neutral = StatusTone(ClosedText, ClosedSurface)
)

internal val DarkStatusColors = StatusColors(
    positive = StatusTone(DarkSyncedText, DarkSyncedSurface),
    warning = StatusTone(DarkPendingText, DarkPendingSurface),
    neutral = StatusTone(DarkClosedText, DarkClosedSurface)
)

internal val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

/** Status colors that follow the active [ShopVisitTheme], not the system setting. */
val MaterialTheme.statusColors: StatusColors
    @Composable
    @ReadOnlyComposable
    get() = LocalStatusColors.current
