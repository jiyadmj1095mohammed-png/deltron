package com.deltron.app.ui.theme

import androidx.compose.ui.graphics.Color

// ─── Life Reset–inspired DELTRON Color System ───────────────────────────────
// Backgrounds
val BgDeep        = Color(0xFF0E0E10)   // near-black canvas
val BgSurface     = Color(0xFF1D1D20)   // primary dark charcoal surface
val BgCard        = Color(0xFF121212)   // card fill
val BgCardElevated= Color(0xFF28282C)   // elevated card / modal
val BgCardBorder  = Color(0xFF2B2B2B)   // subtle border

// Primary accent — Life Reset signature electric lime
val LimeGreen     = Color(0xFFC0FF73)   // #C0FF73 – main CTA, active states
val LimeGreenDim  = Color(0x33C0FF73)   // translucent lime for glows
val LimeDark      = Color(0xFF7ED6DF)   // secondary teal accent

// Secondary accents
val Purple        = Color(0xFF9C37EB)   // Life Reset purple
val PurpleDim     = Color(0x339C37EB)
val Amber         = Color(0xFFE38F10)   // warm amber / warning
val AmberDim      = Color(0x33E38F10)

// State colours
val Success       = LimeGreen
val SuccessDim    = LimeGreenDim
val Danger        = Color(0xFFFF453A)   // iOS-style red for relapses / danger
val DangerDim     = Color(0x33FF453A)
val Warning       = Amber

// Typography
val TextPrimary   = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF797B85)
val TextDim       = Color(0xFF3D3D42)
