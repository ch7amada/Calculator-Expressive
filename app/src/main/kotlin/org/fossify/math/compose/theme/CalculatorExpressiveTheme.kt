package org.fossify.math.compose.theme

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.fossify.commons.compose.theme.AppTheme
import org.fossify.commons.compose.theme.LocalTheme
import org.fossify.commons.compose.theme.model.Theme

private const val FAST_SPATIAL_DAMPING = 0.6f
private const val FAST_SPATIAL_STIFFNESS = 800f
private const val DEFAULT_SPATIAL_DAMPING = 0.8f
private const val DEFAULT_SPATIAL_STIFFNESS = 380f
private const val SLOW_SPATIAL_DAMPING = 0.8f
private const val SLOW_SPATIAL_STIFFNESS = 200f
private const val FAST_EFFECTS_STIFFNESS = 3800f
private const val DEFAULT_EFFECTS_STIFFNESS = 1600f
private const val LIGHT_LUMINANCE_THRESHOLD = 0.5f

@Immutable
data class ExpressiveMotionSpec(
    val reducedMotion: Boolean,
) {
    fun <T> fastSpatial(): FiniteAnimationSpec<T> = if (reducedMotion) {
        snap()
    } else {
        spring(dampingRatio = FAST_SPATIAL_DAMPING, stiffness = FAST_SPATIAL_STIFFNESS)
    }

    fun <T> defaultSpatial(): FiniteAnimationSpec<T> = if (reducedMotion) {
        snap()
    } else {
        spring(dampingRatio = DEFAULT_SPATIAL_DAMPING, stiffness = DEFAULT_SPATIAL_STIFFNESS)
    }

    fun <T> slowSpatial(): FiniteAnimationSpec<T> = if (reducedMotion) {
        snap()
    } else {
        spring(dampingRatio = SLOW_SPATIAL_DAMPING, stiffness = SLOW_SPATIAL_STIFFNESS)
    }

    fun <T> fastEffects(): FiniteAnimationSpec<T> = if (reducedMotion) {
        snap()
    } else {
        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = FAST_EFFECTS_STIFFNESS)
    }

    fun <T> defaultEffects(): FiniteAnimationSpec<T> = if (reducedMotion) {
        snap()
    } else {
        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = DEFAULT_EFFECTS_STIFFNESS)
    }
}

val LocalExpressiveMotion = staticCompositionLocalOf {
    ExpressiveMotionSpec(reducedMotion = false)
}

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

private val ExpressiveTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 64.sp,
        lineHeight = 72.sp,
        letterSpacing = (-1.5).sp,
        fontFeatureSettings = "tnum",
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 48.sp,
        lineHeight = 56.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum",
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        fontFeatureSettings = "tnum",
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontFeatureSettings = "tnum",
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
)

// Curated brand-preserving Emerald-Sage M3 Expressive fallback palettes
private val FallbackLightColorScheme = lightColorScheme(
    primary = Color(0xFF1B6D3D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA5F5BC),
    onPrimaryContainer = Color(0xFF00210E),
    secondary = Color(0xFF4D6354),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD0E8D5),
    onSecondaryContainer = Color(0xFF0B1F14),
    tertiary = Color(0xFF3A6470),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBEEAF7),
    onTertiaryContainer = Color(0xFF001F27),
    background = Color(0xFFF6FBF4),
    onBackground = Color(0xFF171D18),
    surface = Color(0xFFF6FBF4),
    onSurface = Color(0xFF171D18),
    surfaceVariant = Color(0xFFDCE5DB),
    onSurfaceVariant = Color(0xFF404942),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5EE),
    surfaceContainer = Color(0xFFEAEFE8),
    surfaceContainerHigh = Color(0xFFE4EAE3),
    surfaceContainerHighest = Color(0xFFDFE4DD),
    outline = Color(0xFF707971),
    outlineVariant = Color(0xFFC0C9C0),
)

private val FallbackDarkColorScheme = darkColorScheme(
    primary = Color(0xFF89D9A1),
    onPrimary = Color(0xFF00391B),
    primaryContainer = Color(0xFF00522A),
    onPrimaryContainer = Color(0xFFA5F5BC),
    secondary = Color(0xFFB4CCBA),
    onSecondary = Color(0xFF203528),
    secondaryContainer = Color(0xFF364B3D),
    onSecondaryContainer = Color(0xFFD0E8D5),
    tertiary = Color(0xFFA2CEDB),
    onTertiary = Color(0xFF013641),
    tertiaryContainer = Color(0xFF204C58),
    onTertiaryContainer = Color(0xFFBEEAF7),
    background = Color(0xFF0F1511),
    onBackground = Color(0xFFDFE4DD),
    surface = Color(0xFF0F1511),
    onSurface = Color(0xFFDFE4DD),
    surfaceVariant = Color(0xFF404942),
    onSurfaceVariant = Color(0xFFC0C9C0),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF171D18),
    surfaceContainer = Color(0xFF1B211C),
    surfaceContainerHigh = Color(0xFF262C27),
    surfaceContainerHighest = Color(0xFF303731),
    outline = Color(0xFF8A938B),
    outlineVariant = Color(0xFF404942),
)

@Composable
fun CalculatorExpressiveTheme(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val isDarkSystem = isSystemInDarkTheme()
    val reducedMotion = remember(context) { isReducedMotionEnabled(context) }

    AppTheme {
        val fossifyTheme = LocalTheme.current
        val colorScheme = remember(fossifyTheme, isDarkSystem, context) {
            resolveExpressiveColorScheme(
                fossifyTheme = fossifyTheme,
                isDarkSystem = isDarkSystem,
                context = context,
            )
        }

        CompositionLocalProvider(
            LocalExpressiveMotion provides ExpressiveMotionSpec(reducedMotion = reducedMotion),
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                shapes = ExpressiveShapes,
                typography = ExpressiveTypography,
            ) {
                Surface(
                    modifier = modifier,
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    content()
                }
            }
        }
    }
}

private fun resolveExpressiveColorScheme(
    fossifyTheme: Theme,
    isDarkSystem: Boolean,
    context: Context,
): ColorScheme {
    if (fossifyTheme is Theme.SystemDefaultMaterialYou) {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (isDarkSystem) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (isDarkSystem) FallbackDarkColorScheme else FallbackLightColorScheme
        }
    }

    val background = fossifyTheme.backgroundColor
    val isLightSurface = background.luminance() >= LIGHT_LUMINANCE_THRESHOLD
    val primary = if (fossifyTheme is Theme.BlackAndWhite) {
        Color(fossifyTheme.accentColor)
    } else {
        fossifyTheme.primaryColor
    }
    val onSurface = fossifyTheme.textColor

    return buildHarmonizedColorScheme(
        primary = primary,
        background = background,
        onSurface = onSurface,
        isLight = isLightSurface,
    )
}

@Suppress("MagicNumber")
private fun buildHarmonizedColorScheme(
    primary: Color,
    background: Color,
    onSurface: Color,
    isLight: Boolean,
): ColorScheme {
    val onPrimary = if (primary.luminance() > 0.45f) Color(0xFF101411) else Color(0xFFFFFFFF)
    val base = if (isLight) FallbackLightColorScheme else FallbackDarkColorScheme
    val tonalAnchor = if (isLight) primary else lerp(primary, Color.White, 0.2f)
    val liftTarget = if (isLight) Color(0xFF000000) else Color(0xFFFFFFFF)

    val surfaceLowest = if (isLight) Color.White else lerp(background, Color.Black, 0.25f)
    val surfaceLow = lerp(lerp(background, liftTarget, if (isLight) 0.035f else 0.055f), tonalAnchor, 0.04f)
    val surfaceMid = lerp(lerp(background, liftTarget, if (isLight) 0.06f else 0.09f), tonalAnchor, 0.06f)
    val surfaceHigh = lerp(lerp(background, liftTarget, if (isLight) 0.09f else 0.135f), tonalAnchor, 0.08f)
    val surfaceHighest = lerp(lerp(background, liftTarget, if (isLight) 0.13f else 0.19f), tonalAnchor, 0.10f)

    val primaryContainer = if (isLight) {
        lerp(primary, Color.White, 0.78f)
    } else {
        lerp(primary, Color.Black, 0.58f)
    }
    val onPrimaryContainer = if (isLight) {
        lerp(primary, Color.Black, 0.65f)
    } else {
        lerp(primary, Color.White, 0.78f)
    }

    val secondaryContainer = if (isLight) {
        lerp(surfaceHigh, primary, 0.16f)
    } else {
        lerp(surfaceHighest, primary, 0.24f)
    }
    val onSecondaryContainer = if (isLight) {
        lerp(onSurface, primary, 0.25f)
    } else {
        lerp(Color.White, primary, 0.22f)
    }

    val tertiaryAccent = if (isLight) Color(0xFF2B6777) else Color(0xFF8CD0E3)
    val tertiaryContainer = if (isLight) {
        lerp(tertiaryAccent, Color.White, 0.78f)
    } else {
        lerp(tertiaryAccent, Color.Black, 0.62f)
    }
    val onTertiaryContainer = if (isLight) {
        lerp(tertiaryAccent, Color.Black, 0.62f)
    } else {
        lerp(tertiaryAccent, Color.White, 0.76f)
    }

    val onSurfaceVariant = lerp(onSurface, background, 0.34f)
    val outline = lerp(onSurface, background, 0.54f)
    val outlineVariant = lerp(onSurface, background, 0.78f)

    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = lerp(primary, onSurfaceVariant, 0.35f),
        onSecondary = onPrimary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiaryAccent,
        onTertiary = if (isLight) Color.White else Color(0xFF002E38),
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onSurface,
        surface = background,
        onSurface = onSurface,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = surfaceLowest,
        surfaceContainerLow = surfaceLow,
        surfaceContainer = surfaceMid,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest,
        outline = outline,
        outlineVariant = outlineVariant,
    )
}

private fun isReducedMotionEnabled(context: Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        scale == 0f
    } catch (_: Exception) {
        false
    }
}
