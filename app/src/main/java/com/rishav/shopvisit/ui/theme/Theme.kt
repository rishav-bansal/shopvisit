package com.rishav.shopvisit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BrandGreen,
    onPrimary = CardWhite,
    primaryContainer = SyncedSurface,
    onPrimaryContainer = BrandGreen,
    secondary = SecondaryText,
    onSecondary = CardWhite,
    background = AppBackground,
    onBackground = MainText,
    surface = CardWhite,
    onSurface = MainText,
    surfaceVariant = Color(0xFFEAE8E2),
    onSurfaceVariant = SecondaryText,
    error = Color(0xFFBA1A1A),
    onError = CardWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkBrandGreen,
    onPrimary = DarkBackground,
    primaryContainer = DarkSyncedSurface,
    onPrimaryContainer = DarkSyncedText,
    secondary = DarkSecondaryText,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkMainText,
    surface = DarkSurface,
    onSurface = DarkMainText,
    surfaceVariant = Color(0xFF303A34),
    onSurfaceVariant = DarkSecondaryText,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val ShopVisitShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun ShopVisitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalStatusColors provides if (darkTheme) DarkStatusColors else LightStatusColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = ShopVisitShapes,
            content = content
        )
    }
}
