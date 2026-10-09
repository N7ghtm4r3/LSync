package com.tecknobit.lsync.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import com.tecknobit.equinoxcompose.session.EquinoxLocalUser.ApplicationTheme
import com.tecknobit.equinoxcompose.session.EquinoxLocalUser.ApplicationTheme.Auto
import com.tecknobit.equinoxcompose.session.EquinoxLocalUser.ApplicationTheme.Dark
import com.tecknobit.equinoxcompose.session.EquinoxLocalUser.ApplicationTheme.Light
import com.tecknobit.equinoxcore.helpers.THEME_KEY
import com.tecknobit.lsync.localUser
import zed.rainxch.rikkaui.foundation.RikkaAccentPreset
import zed.rainxch.rikkaui.foundation.RikkaPalette
import zed.rainxch.rikkaui.foundation.RikkaStylePreset
import zed.rainxch.rikkaui.foundation.RikkaTheme

@Composable
fun LSyncTheme(
    accent: RikkaAccentPreset = RikkaAccentPreset.Blue,
    content: @Composable () -> Unit
) {
    RikkaTheme(
        palette = RikkaPalette.Neutral,
        accent = accent,
        preset = RikkaStylePreset.Aurora,
        isDark = isDarkTheme()
    ) {
        content()
    }
}

@Composable
fun LSyncThemeBridge(
    accent: RikkaAccentPreset = RikkaAccentPreset.Blue,
    content: @Composable () -> Unit
) {
    LSyncTheme(accent = accent) {
        val colors = RikkaTheme.colors
        val shapes = RikkaTheme.shapes
        val typography = RikkaTheme.typography
        val motion = RikkaTheme.motion
        // Fixed roles retain the same colors in light and dark themes.
        val fixedColors = accent.applyTo(RikkaPalette.Neutral.resolve(false), false)
        val motionScheme = remember(motion) {
            object : MotionScheme {
                override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = spring(
                    dampingRatio = motion.spatialDampingDefault,
                    stiffness = motion.spatialStiffnessDefault
                )

                override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = spring(
                    dampingRatio = motion.spatialDampingSnap,
                    stiffness = motion.spatialStiffnessSnap
                )

                override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = spring(
                    dampingRatio = motion.spatialDampingBouncy,
                    stiffness = motion.spatialStiffnessBouncy
                )

                override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> =
                    tween(durationMillis = motion.durationDefault)

                override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> =
                    tween(durationMillis = motion.durationFast)

                override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> =
                    tween(durationMillis = motion.durationSlow)
            }
        }
        MaterialTheme(
            colorScheme = ColorScheme(
                primary = colors.primary,
                onPrimary = colors.onPrimary,
                primaryContainer = colors.primaryTinted,
                onPrimaryContainer = colors.onPrimaryTinted,
                inversePrimary = colors.primaryTinted,
                secondary = colors.secondary,
                onSecondary = colors.onSecondary,
                secondaryContainer = colors.secondary,
                onSecondaryContainer = colors.onSecondary,
                tertiary = colors.primary,
                onTertiary = colors.onPrimary,
                tertiaryContainer = colors.primaryTinted,
                onTertiaryContainer = colors.onPrimaryTinted,
                background = colors.background,
                onBackground = colors.onBackground,
                surface = colors.surface,
                onSurface = colors.onSurface,
                surfaceVariant = colors.muted,
                onSurfaceVariant = colors.onMuted,
                surfaceTint = colors.primary,
                inverseSurface = colors.inverseSurface,
                inverseOnSurface = colors.onInverseSurface,
                error = colors.destructive,
                onError = colors.onDestructive,
                errorContainer = colors.destructiveTinted,
                onErrorContainer = colors.onDestructiveTinted,
                outline = colors.border,
                outlineVariant = colors.borderSubtle,
                scrim = colors.scrim,
                surfaceBright = colors.surface,
                surfaceDim = colors.background,
                surfaceContainer = colors.surface,
                surfaceContainerHigh = colors.muted,
                surfaceContainerHighest = colors.secondary,
                surfaceContainerLow = colors.surface,
                surfaceContainerLowest = colors.background,
                primaryFixed = fixedColors.primaryTinted,
                primaryFixedDim = fixedColors.primaryTinted,
                onPrimaryFixed = fixedColors.onPrimaryTinted,
                onPrimaryFixedVariant = fixedColors.onPrimaryTinted,
                secondaryFixed = fixedColors.secondary,
                secondaryFixedDim = fixedColors.secondary,
                onSecondaryFixed = fixedColors.onSecondary,
                onSecondaryFixedVariant = fixedColors.onSecondary,
                tertiaryFixed = fixedColors.primaryTinted,
                tertiaryFixedDim = fixedColors.primaryTinted,
                onTertiaryFixed = fixedColors.onPrimaryTinted,
                onTertiaryFixedVariant = fixedColors.onPrimaryTinted,
            ),
            motionScheme = motionScheme,
            shapes = Shapes(
                extraSmall = shapes.sm as? CornerBasedShape ?: RoundedCornerShape(0.dp),
                small = shapes.sm as? CornerBasedShape ?: RoundedCornerShape(0.dp),
                medium = shapes.md as? CornerBasedShape ?: RoundedCornerShape(0.dp),
                large = shapes.lg as? CornerBasedShape ?: RoundedCornerShape(0.dp),
                extraLarge = shapes.xl as? CornerBasedShape ?: RoundedCornerShape(0.dp)
            ),
            typography = Typography(
                displayLarge = typography.h1,
                displayMedium = typography.h2,
                displaySmall = typography.h3,
                headlineLarge = typography.h2,
                headlineMedium = typography.h3,
                headlineSmall = typography.h4,
                titleLarge = typography.h4,
                titleMedium = typography.large,
                titleSmall = typography.small,
                bodyLarge = typography.p,
                bodyMedium = typography.muted,
                bodySmall = typography.muted,
                labelLarge = typography.small,
                labelMedium = typography.small,
                labelSmall = typography.small
            ),
            content = content
        )
    }
}

@Composable
fun isDarkTheme(): Boolean {
    val theme by localUser.observe<ApplicationTheme>(THEME_KEY)

    return when (theme) {
        Dark -> true
        Light -> false
        Auto -> isSystemInDarkTheme()
    }
}