package io.launchworks.hermesphone.ui.theme

import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════════════════════════════
// C A S S E T T E   F U T U R I S M   P A L E T T E
// ═══════════════════════════════════════════════════════════════════
// Extracted from terminal-v0.html + cassette-futurism-ui skill

object CassetteColors {
    // Paper / bone tones
    val Bone          = Color(0xFFE8DFC8)  // coffee-stained background
    val Paper         = Color(0xFFF1E8D0)  // panel cream
    val PaperDim      = Color(0xFFDCD2B4)  // panel secondary, darker

    // Ink / graphite tones
    val Graphite      = Color(0xFF2B2A28)  // primary text, brutal borders
    val Slate         = Color(0xFF6B6A66)  // secondary text, labels
    val Line          = Color(0xFFC8BFA6)  // hairlines, scrollbar track
    val LineDim       = Color(0xFFB8AF93)  // scrollbar thumb, inset

    // Signal / accent tones
    val Signal        = Color(0xFFE8572C)  // TE orange — active, selected
    val SignalDim     = Color(0xFFB8431F)  // pressed state, dark orange
    val Amber         = Color(0xFFD89B2A)  // warning, thinking, pending
    val Teal          = Color(0xFF5B8A8A)  // nominal, online, ok

    // CRT phosphor (used only in CRT sub-panels — bottom drawer, DECK terminal view)
    val Phosphor      = Color(0xFF5FA860)  // green-on-black text
    val CrtBg         = Color(0xFF0E1A12)  // CRT background
    val CrtHighlight  = Color(0xFF7FB88A)  // dim green for CRT borders/labels
}

// ═══════════════════════════════════════════════════════════════════
// LEGACY Material3 colorScheme values (used by HermesTheme)
// ═══════════════════════════════════════════════════════════════════

val HermesBackground        = CassetteColors.Bone
val HermesSurface           = CassetteColors.Paper
val HermesOnBackground      = CassetteColors.Graphite
val HermesOnSurface         = CassetteColors.Graphite
val HermesPrimary           = CassetteColors.Graphite
val HermesSecondary         = CassetteColors.Teal
val HermesTertiary          = CassetteColors.Amber
val HermesError             = CassetteColors.Signal
val HermesOutline           = CassetteColors.Graphite
val HermesStatusBar         = CassetteColors.Paper

val HermesOnPrimary         = CassetteColors.Bone
val HermesOnPrimaryContainer = CassetteColors.Bone
val HermesPrimaryContainer  = CassetteColors.Graphite
val HermesOnSecondary       = CassetteColors.Bone
val HermesSecondaryContainer= CassetteColors.Teal
val HermesOnSecondaryContainer = CassetteColors.Graphite
val HermesOnTertiary        = CassetteColors.Bone
val HermesTertiaryContainer = CassetteColors.Amber
val HermesOnTertiaryContainer = CassetteColors.Graphite
val HermesOnError           = CassetteColors.Bone
val HermesErrorContainer    = CassetteColors.SignalDim
val HermesOnErrorContainer  = CassetteColors.Paper
val HermesSurfaceVariant    = CassetteColors.PaperDim
val HermesOnSurfaceVariant  = CassetteColors.Slate
val HermesInverseSurface    = CassetteColors.Graphite
val HermesInverseOnSurface  = CassetteColors.Paper
val HermesInversePrimary    = CassetteColors.Paper
val HermesSurfaceTint       = CassetteColors.Graphite
val HermesScrim = Color(0xFF000000)
