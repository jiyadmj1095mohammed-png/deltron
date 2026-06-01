package com.deltron.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Life Reset–inspired dark color scheme:
//   primary   = Electric Lime  #C0FF73  (CTAs, active states, highlights)
//   secondary = Purple         #9C37EB  (secondary actions, tags)
//   tertiary  = Amber          #E38F10  (streaks, warnings)
//   background = #0E0E10       (deep near-black)
//   surface    = #1D1D20       (charcoal card surfaces)
private val DeltronColorScheme = darkColorScheme(
    primary          = LimeGreen,
    onPrimary        = Color(0xFF0E0E10),    // dark text on lime button
    primaryContainer = LimeGreenDim,
    secondary        = Purple,
    onSecondary      = TextPrimary,
    secondaryContainer = PurpleDim,
    tertiary         = Amber,
    onTertiary       = TextPrimary,
    background       = BgDeep,
    onBackground     = TextPrimary,
    surface          = BgSurface,
    onSurface        = TextPrimary,
    surfaceVariant   = BgCard,
    onSurfaceVariant = TextSecondary,
    outline          = BgCardBorder,
    error            = Danger,
    onError          = TextPrimary
)

// Manual import for Color (not auto-imported because of name clash with material Color)
private val Color = androidx.compose.ui.graphics.Color

@Composable
fun DeltronTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor       = BgDeep.toArgb()
            window.navigationBarColor   = BgSurface.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = DeltronColorScheme,
        typography  = Typography,
        content     = content
    )
}
