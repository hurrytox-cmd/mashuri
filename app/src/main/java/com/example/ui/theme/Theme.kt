package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppearanceSettings
import com.example.model.ThemeMode

@Immutable
data class KasFlowColors(
    val isDark: Boolean,
    val income: Color,
    val expense: Color,
    val warning: Color,
    val bca: Color,
    val mandiri: Color,
    val cash: Color,
    val cardBorder: Color,
    val cardElevated: Color
)

@Immutable
data class KasFlowDimens(
    val cardPadding: Dp,
    val cornerRadius: Dp,
    val sectionSpacing: Dp
)

val LocalKasFlowColors = staticCompositionLocalOf {
    KasFlowColors(
        isDark = true,
        income = NeonMint,
        expense = NeonCoral,
        warning = NeonAmber,
        bca = NeonCyan,
        mandiri = NeonAmber,
        cash = NeonMint,
        cardBorder = DarkOutline,
        cardElevated = DarkSurfaceElevated
    )
}

val LocalKasFlowDimens = staticCompositionLocalOf {
    KasFlowDimens(
        cardPadding = 16.dp,
        cornerRadius = 24.dp,
        sectionSpacing = 16.dp
    )
}

@Composable
fun KasFlowTheme(
    settings: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit
) {
    val isDark = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val primaryColor = Color(settings.accentPalette.primaryHex)
    val secondaryColor = Color(settings.accentPalette.secondaryHex)
    val tertiaryColor = Color(settings.accentPalette.tertiaryHex)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = Color(0xFF06120E),
            primaryContainer = primaryColor.copy(alpha = 0.16f),
            onPrimaryContainer = primaryColor,
            secondary = secondaryColor,
            onSecondary = Color(0xFF06111B),
            secondaryContainer = secondaryColor.copy(alpha = 0.16f),
            onSecondaryContainer = secondaryColor,
            tertiary = tertiaryColor,
            onTertiary = Color(0xFF100B1D),
            background = DarkBackground,
            onBackground = DarkOnSurface,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceContainer,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline,
            error = NeonCoral,
            onError = Color(0xFF2B060D)
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color(0xFF071310),
            primaryContainer = primaryColor.copy(alpha = 0.18f),
            onPrimaryContainer = Color(0xFF0B3B2A),
            secondary = secondaryColor,
            onSecondary = Color(0xFF07131C),
            secondaryContainer = secondaryColor.copy(alpha = 0.18f),
            onSecondaryContainer = Color(0xFF0B3452),
            tertiary = tertiaryColor,
            onTertiary = Color(0xFF160D2A),
            background = LightBackground,
            onBackground = LightOnSurface,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceContainer,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline,
            error = NeonCoralDeep,
            onError = Color.White
        )
    }

    val semanticColors = if (isDark) {
        KasFlowColors(
            isDark = true,
            income = NeonMint,
            expense = NeonCoral,
            warning = NeonAmber,
            bca = NeonCyan,
            mandiri = NeonAmber,
            cash = NeonMint,
            cardBorder = DarkOutline,
            cardElevated = DarkSurfaceElevated
        )
    } else {
        KasFlowColors(
            isDark = false,
            income = NeonMintDeep,
            expense = NeonCoralDeep,
            warning = NeonAmberDeep,
            bca = NeonCyanDeep,
            mandiri = NeonAmberDeep,
            cash = NeonMintDeep,
            cardBorder = LightOutline,
            cardElevated = LightSurfaceElevated
        )
    }

    val dimens = KasFlowDimens(
        cardPadding = settings.cardDensity.cardPaddingDp.dp,
        cornerRadius = settings.cardDensity.cornerRadiusDp.dp,
        sectionSpacing = settings.cardDensity.sectionSpacingDp.dp
    )

    val shapes = Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(dimens.cornerRadius),
        large = RoundedCornerShape(dimens.cornerRadius + 4.dp)
    )

    val typography = buildAppTypography(
        choice = settings.fontChoice,
        scale = settings.textSizePreset.scale
    )

    CompositionLocalProvider(
        LocalKasFlowColors provides semanticColors,
        LocalKasFlowDimens provides dimens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
