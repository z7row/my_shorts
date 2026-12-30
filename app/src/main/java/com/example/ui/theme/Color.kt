package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// TikTok (iOS) — Jetpack Compose Color Tokens
object TikTokColors {
    // Canvas & Surfaces
    val Canvas = Color(0xFF010101)     // true black — a hair warmer than #000000
    val Surface = Color(0xFF161823)    // DMs, sheets, cards
    val InputField = Color(0xFF2F2F2F) // comment compose, search

    // Brand
    val Rose = Color(0xFFFE2C55)       // the verb — Like, active CTA, scrubber fill
    val Cyan = Color(0xFF25F4EE)       // the accent — Create button, chromatic aberration

    // Text
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFE5E5E5)
    val TextTertiary = Color(0xFFFFFFFF).copy(alpha = 0.6f)
    val TextDisabled = Color(0xFFFFFFFF).copy(alpha = 0.3f)

    // Overlays
    val FollowerGray = Color(0xFFFFFFFF).copy(alpha = 0.15f)
    val DividerSubtle = Color(0xFFFFFFFF).copy(alpha = 0.08f)
    val ScrimLight = Color(0xFF000000).copy(alpha = 0.25f)
    val ScrimMedium = Color(0xFF000000).copy(alpha = 0.4f)
    val ScrimHeavy = Color(0xFF000000).copy(alpha = 0.6f)
    val ScrubberTrack = Color(0xFFFFFFFF).copy(alpha = 0.3f)
}
