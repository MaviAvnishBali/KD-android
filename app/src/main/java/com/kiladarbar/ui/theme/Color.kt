package com.kiladarbar.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/* ════════════════════════════════════════════════════════════════════════
 *  KILA DARBAR — BRAND COLOR CONSTANTS
 *  Raw palette values. Screens should prefer the SEMANTIC tokens exposed by
 *  KdTheme.colors (see below) so they adapt to Light / Dark automatically.
 * ════════════════════════════════════════════════════════════════════════ */

/* ── Royal Maroon ── */
val Maroon       = Color(0xFF8B1538) // Light-theme primary (royal maroon)
val MaroonDeep   = Color(0xFF6B0F1A) // Dark-theme primary / legacy brand maroon
val MaroonDark   = Color(0xFF3D0409)
val MaroonLight  = Color(0xFFB03A5B)
val MaroonTint   = Color(0xFFFCE4E6) // very soft maroon wash for light surfaces

/* ── Royal Gold ── */
val Gold         = Color(0xFFD4AF37)
val GoldLight    = Color(0xFFF5E07A)
val GoldDark     = Color(0xFF9A7D20)
val GoldDeep     = Color(0xFFB8962E)

/* ── Neutrals — light ── */
val Ivory        = Color(0xFFFFFDF8) // warm ivory background
val Cream        = Color(0xFFFAF5ED) // accent cream
val Champagne    = Color(0xFFFFFFFF) // surface / card white
val Beige        = Color(0xFFF3E7D3) // accent beige
val Sand         = Color(0xFFF7F1E8) // surface variant
val DividerLight = Color(0xFFE5E5E5)
val InkPrimary   = Color(0xFF1F1F1F) // text primary (light)
val InkSecondary = Color(0xFF666666) // text secondary (light)
val InkTertiary  = Color(0xFF9A9A9A) // text tertiary  (light)

/* ── Neutrals — dark ── */
val Obsidian     = Color(0xFF111111)
val Surface1     = Color(0xFF1A0A0B)
val Surface2     = Color(0xFF220C0F)
val Surface3     = Color(0xFF2C1015)
val IvoryDim     = Color(0xFFC8BFA8)
val Border       = Color(0xFF2A1215)
val GoldBorder   = Color(0x33D4AF37)

/* ── Status ── */
val Success      = Color(0xFF2E7D32)
val Warning      = Color(0xFFF57C00)
val ErrorRed     = Color(0xFFD32F2F)
val ErrorDark    = Color(0xFFCF6679) // softer error for dark surfaces

/* ── Legacy aliases (kept so existing screens keep compiling) ──
 * NOTE: these resolve to fixed values. Migrate references to KdTheme.colors.* */
val RoyalMaroon      = MaroonDeep
val RoyalMaroonDark  = MaroonDark
val RoyalMaroonLight = MaroonLight
val RoyalGold        = Gold
val RoyalGoldLight   = GoldLight
val RoyalGoldDark    = GoldDark
val RoyalCream       = Ivory
val RoyalDark        = Obsidian
val RoyalDarkSurface = Surface1
val RoyalDarkVariant = Surface2

/* ════════════════════════════════════════════════════════════════════════
 *  SEMANTIC TOKENS
 *  One stable name per UI role, resolved per theme. Read via KdTheme.colors.
 * ════════════════════════════════════════════════════════════════════════ */
@Immutable
data class KdColors(
    val isDark: Boolean,
    // Surfaces
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val surfaceElevated: Color, // floating cards
    val accentBeige: Color,
    val accentCream: Color,
    // Brand
    val primary: Color,         // royal maroon
    val primaryLight: Color,
    val onPrimary: Color,
    val gold: Color,            // royal gold accent
    val goldSoft: Color,
    val onGold: Color,
    // Text
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    // Lines
    val border: Color,
    val divider: Color,
    // Status
    val success: Color,
    val warning: Color,
    val error: Color,
    // Depth & motion helpers
    val scrim: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val cardShadow: Color,
)

val LightColors = KdColors(
    isDark          = false,
    background      = Ivory,
    surface         = Champagne,
    surfaceVariant  = Sand,
    surfaceElevated = Champagne,
    accentBeige     = Beige,
    accentCream     = Cream,
    primary         = Maroon,
    primaryLight    = MaroonLight,
    onPrimary       = Color.White,
    gold            = Gold,
    goldSoft        = GoldLight,
    onGold          = InkPrimary,
    textPrimary     = InkPrimary,
    textSecondary   = InkSecondary,
    textTertiary    = InkTertiary,
    border          = DividerLight,
    divider         = DividerLight,
    success         = Success,
    warning         = Warning,
    error           = ErrorRed,
    scrim           = Color(0x66000000),
    shimmerBase     = Sand,
    shimmerHighlight = Champagne,
    cardShadow      = Color(0x1A8B1538), // maroon-tinted soft shadow
)

val DarkColors = KdColors(
    isDark          = true,
    background      = Obsidian,
    surface         = Surface1,
    surfaceVariant  = Surface2,
    surfaceElevated = Surface3,
    accentBeige     = Surface2,
    accentCream     = Surface1,
    primary         = MaroonDeep,
    primaryLight    = MaroonLight,
    onPrimary       = Ivory,
    gold            = Gold,
    goldSoft        = GoldLight,
    onGold          = Obsidian,
    textPrimary     = Ivory,
    textSecondary   = IvoryDim,
    textTertiary    = Color(0xFF8A8270),
    border          = Border,
    divider         = Border,
    success         = Color(0xFF66BB6A),
    warning         = Color(0xFFFFB74D),
    error           = ErrorDark,
    scrim           = Color(0xCC000000),
    shimmerBase     = Color(0xFF1E1010),
    shimmerHighlight = Color(0xFF2A1818),
    cardShadow      = Color(0x66000000),
)
