package com.example.kothafinder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

val BrandPrimary = Color(0xFF0A66E6)
val BrandOnPrimary = Color(0xFFFFFFFF)
val BrandPrimaryContainer = Color(0xFFE6F0FF)
val BrandOnPrimaryContainer = Color(0xFF003380)
val BrandSecondary = Color(0xFF5856D6)
val BrandOnSecondary = Color(0xFFFFFFFF)
val BrandSecondaryContainer = Color(0xFFEDEDFC)
val BrandOnSecondaryContainer = Color(0xFF28266E)
val BrandAccent = Color(0xFF00875A)
val BrandOnAccent = Color(0xFFFFFFFF)

val AppBackground = Color(0xFFF2F2F7)
val SurfaceCard = Color(0xFFFFFFFF)
val SurfaceVariant = Color(0xFFE5E5EC)
val SurfaceInput = Color(0xFFEBEBF0)
val BorderSubtle = Color(0xFFDCDCE2)
val OutlineSubtle = Color(0xFF8E8E93)

val TextPrimary = Color(0xFF111114)
val TextSecondary = Color(0xFF5C5C66)

val StatusSuccess = Color(0xFF16794B)
val StatusSuccessBg = Color(0xFFE6F7EE)
val StatusWarning = Color(0xFFB25E09)
val StatusWarningBg = Color(0xFFFFF4E5)
val StatusDanger = Color(0xFFD92D20)
val StatusDangerBg = Color(0xFFFEECEB)
val StatusInfo = Color(0xFF0A66E6)
val StatusInfoBg = Color(0xFFEBF3FF)

val VerifiedBadgeBg = Color(0xFFE6F0FF)
val VerifiedBadgeFg = Color(0xFF0A66E6)

val BrandPrimaryDark = Color(0xFF409CFF)
val BrandOnPrimaryDark = Color(0xFF00244D)
val BrandPrimaryContainerDark = Color(0xFF0E2A4D)
val BrandOnPrimaryContainerDark = Color(0xFFD6E9FF)
val BrandSecondaryDark = Color(0xFF7D7AFF)
val BrandSecondaryContainerDark = Color(0xFF23224A)
val BrandOnSecondaryContainerDark = Color(0xFFE4E3FF)
val AppBackgroundDark = Color(0xFF09090B)
val SurfaceCardDark = Color(0xFF1C1C1E)
val SurfaceVariantDark = Color(0xFF2C2C2E)
val SurfaceInputDark = Color(0xFF28282D)
val BorderSubtleDark = Color(0xFF2E2E33)
val TextPrimaryDark = Color(0xFFF5F5F7)
val TextSecondaryDark = Color(0xFFA1A1AA)
val OutlineSubtleDark = Color(0xFF636366)

val StatusSuccessDark = Color(0xFF34D399)
val StatusSuccessBgDark = Color(0xFF0F2E20)
val StatusWarningDark = Color(0xFFFBBF24)
val StatusWarningBgDark = Color(0xFF33240B)
val StatusDangerDark = Color(0xFFFF6961)
val StatusDangerBgDark = Color(0xFF351412)
val StatusInfoDark = Color(0xFF5CA3FF)
val StatusInfoBgDark = Color(0xFF10243E)

val VerifiedBadgeBgDark = Color(0xFF0E2A4D)
val VerifiedBadgeFgDark = Color(0xFF60AFFF)

@Immutable
data class KothaSemanticPalette(
    val success: Color,
    val successBg: Color,
    val warning: Color,
    val warningBg: Color,
    val danger: Color,
    val dangerBg: Color,
    val info: Color,
    val infoBg: Color,
    val verifiedBg: Color,
    val verifiedFg: Color,
    val inputSurface: Color,
    val chromeGlass: Color,
    val chromeDock: Color,
    val dockBorder: Color,
    val specularEdge: Color
)

@Composable
fun kothaSemanticColors(darkTheme: Boolean = isSystemInDarkTheme()): KothaSemanticPalette {
    return if (darkTheme) {
        KothaSemanticPalette(
            success = StatusSuccessDark,
            successBg = StatusSuccessBgDark,
            warning = StatusWarningDark,
            warningBg = StatusWarningBgDark,
            danger = StatusDangerDark,
            dangerBg = StatusDangerBgDark,
            info = StatusInfoDark,
            infoBg = StatusInfoBgDark,
            verifiedBg = VerifiedBadgeBgDark,
            verifiedFg = VerifiedBadgeFgDark,
            inputSurface = SurfaceInputDark,
            chromeGlass = AppBackgroundDark.copy(alpha = 0.97f),
            chromeDock = SurfaceCardDark.copy(alpha = 0.94f),
            dockBorder = Color.White.copy(alpha = 0.14f),
            specularEdge = Color.White.copy(alpha = 0.14f)
        )
    } else {
        KothaSemanticPalette(
            success = StatusSuccess,
            successBg = StatusSuccessBg,
            warning = StatusWarning,
            warningBg = StatusWarningBg,
            danger = StatusDanger,
            dangerBg = StatusDangerBg,
            info = StatusInfo,
            infoBg = StatusInfoBg,
            verifiedBg = VerifiedBadgeBg,
            verifiedFg = VerifiedBadgeFg,
            inputSurface = SurfaceInput,
            chromeGlass = AppBackground.copy(alpha = 0.97f),
            chromeDock = Color.White.copy(alpha = 0.94f),
            dockBorder = Color.Black.copy(alpha = 0.07f),
            specularEdge = Color.White.copy(alpha = 0.85f)
        )
    }
}
