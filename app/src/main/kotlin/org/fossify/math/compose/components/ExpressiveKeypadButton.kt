package org.fossify.math.compose.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.fossify.math.compose.theme.LocalExpressiveMotion

enum class ExpressiveKeyRole {
    Digit,
    SecondaryFunction,
    Operator,
    Clear,
    Equals,
}

private const val REST_CORNER_PERCENT = 50
private const val EQUALS_REST_CORNER_PERCENT = 38
private const val PRESSED_CORNER_PERCENT = 22

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveKeypadButton(
    label: String,
    role: ExpressiveKeyRole,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescriptionText: String? = null,
    onLongClick: (() -> Unit)? = null,
    vibrateOnPress: Boolean = true,
    isActive: Boolean = false,
    fontSize: TextUnit = 30.sp,
    icon: ImageVector? = null,
) {
    val motion = LocalExpressiveMotion.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val restCorner = if (role == ExpressiveKeyRole.Equals) {
        EQUALS_REST_CORNER_PERCENT
    } else {
        REST_CORNER_PERCENT
    }
    val targetCornerPercent = if (isPressed) PRESSED_CORNER_PERCENT else restCorner
    val animatedCornerPercent by animateIntAsState(
        targetValue = targetCornerPercent,
        animationSpec = motion.fastSpatial(),
        label = "keypad_corner_morph",
    )

    val (targetContainer, targetContent) = resolveKeyColors(role = role, isActive = isActive)
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = motion.fastEffects(),
        label = "keypad_container_color",
    )
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = motion.fastEffects(),
        label = "keypad_content_color",
    )

    val shape = RoundedCornerShape(percent = animatedCornerPercent)
    val fontWeight = when (role) {
        ExpressiveKeyRole.Equals, ExpressiveKeyRole.Operator -> FontWeight.SemiBold
        ExpressiveKeyRole.Clear -> FontWeight.SemiBold
        else -> FontWeight.Medium
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .semantics {
                if (contentDescriptionText != null) {
                    contentDescription = contentDescriptionText
                }
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = true),
                role = Role.Button,
                onClick = {
                    if (vibrateOnPress) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick()
                },
                onLongClick = onLongClick?.let { longAction ->
                    {
                        if (vibrateOnPress) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        longAction()
                    }
                },
            ),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = if (role == ExpressiveKeyRole.Equals) 2.dp else 0.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                )
            } else {
                Text(
                    text = label,
                    color = contentColor,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                )
            }
        }
    }
}

@Composable
private fun resolveKeyColors(
    role: ExpressiveKeyRole,
    isActive: Boolean,
): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (role) {
        ExpressiveKeyRole.Digit -> scheme.surfaceContainerHigh to scheme.onSurface
        ExpressiveKeyRole.SecondaryFunction -> scheme.surfaceContainerHighest to scheme.onSurfaceVariant
        ExpressiveKeyRole.Operator -> if (isActive) {
            scheme.primaryContainer to scheme.onPrimaryContainer
        } else {
            scheme.secondaryContainer to scheme.onSecondaryContainer
        }
        ExpressiveKeyRole.Clear -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        ExpressiveKeyRole.Equals -> scheme.primary to scheme.onPrimary
    }
}
