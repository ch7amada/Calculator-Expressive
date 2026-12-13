package org.fossify.math.compose

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.fossify.math.R
import org.fossify.math.compose.components.AutoResizeNumberText
import org.fossify.math.compose.components.ExpressiveKeyRole
import org.fossify.math.compose.components.ExpressiveKeypadButton
import org.fossify.math.compose.theme.LocalExpressiveMotion
import org.fossify.math.helpers.DIVIDE
import org.fossify.math.helpers.MINUS
import org.fossify.math.helpers.MULTIPLY
import org.fossify.math.helpers.PERCENT
import org.fossify.math.helpers.PLUS
import org.fossify.math.helpers.POWER
import org.fossify.math.helpers.ROOT

@Composable
fun CalculatorScreen(
    formula: String,
    result: String,
    decimalSeparator: String,
    vibrateOnPress: Boolean,
    showMoreApps: Boolean,
    onDigitClick: (Int) -> Unit,
    onDecimalClick: () -> Unit,
    onOperationClick: (String) -> Unit,
    onNegateClick: () -> Unit,
    onClearClick: () -> Unit,
    onResetClick: () -> Unit,
    onEqualsClick: () -> Unit,
    onCopyFormula: () -> Unit,
    onCopyResult: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenUnitConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenMoreApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeOperator = remember(result) {
        when (result.lastOrNull()) {
            '+' -> PLUS
            '-' -> MINUS
            '×' -> MULTIPLY
            '÷' -> DIVIDE
            '^' -> POWER
            '%' -> PERCENT
            '√' -> ROOT
            else -> null
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        val isCompactHeightLandscape = maxWidth > maxHeight && maxHeight < 560.dp
        val isTwoPaneLandscape = maxWidth >= 680.dp && maxWidth > maxHeight

        when {
            isTwoPaneLandscape -> {
                TwoPaneCalculatorLayout(
                    formula = formula,
                    result = result,
                    decimalSeparator = decimalSeparator,
                    activeOperator = activeOperator,
                    vibrateOnPress = vibrateOnPress,
                    showMoreApps = showMoreApps,
                    onDigitClick = onDigitClick,
                    onDecimalClick = onDecimalClick,
                    onOperationClick = onOperationClick,
                    onNegateClick = onNegateClick,
                    onClearClick = onClearClick,
                    onResetClick = onResetClick,
                    onEqualsClick = onEqualsClick,
                    onCopyFormula = onCopyFormula,
                    onCopyResult = onCopyResult,
                    onOpenHistory = onOpenHistory,
                    onOpenUnitConverter = onOpenUnitConverter,
                    onOpenSettings = onOpenSettings,
                    onOpenAbout = onOpenAbout,
                    onOpenMoreApps = onOpenMoreApps,
                )
            }

            isCompactHeightLandscape -> {
                CompactLandscapeCalculatorLayout(
                    formula = formula,
                    result = result,
                    decimalSeparator = decimalSeparator,
                    activeOperator = activeOperator,
                    vibrateOnPress = vibrateOnPress,
                    showMoreApps = showMoreApps,
                    onDigitClick = onDigitClick,
                    onDecimalClick = onDecimalClick,
                    onOperationClick = onOperationClick,
                    onNegateClick = onNegateClick,
                    onClearClick = onClearClick,
                    onResetClick = onResetClick,
                    onEqualsClick = onEqualsClick,
                    onCopyFormula = onCopyFormula,
                    onCopyResult = onCopyResult,
                    onOpenHistory = onOpenHistory,
                    onOpenUnitConverter = onOpenUnitConverter,
                    onOpenSettings = onOpenSettings,
                    onOpenAbout = onOpenAbout,
                    onOpenMoreApps = onOpenMoreApps,
                )
            }

            else -> {
                PortraitCalculatorLayout(
                    formula = formula,
                    result = result,
                    decimalSeparator = decimalSeparator,
                    activeOperator = activeOperator,
                    vibrateOnPress = vibrateOnPress,
                    showMoreApps = showMoreApps,
                    onDigitClick = onDigitClick,
                    onDecimalClick = onDecimalClick,
                    onOperationClick = onOperationClick,
                    onNegateClick = onNegateClick,
                    onClearClick = onClearClick,
                    onResetClick = onResetClick,
                    onEqualsClick = onEqualsClick,
                    onCopyFormula = onCopyFormula,
                    onCopyResult = onCopyResult,
                    onOpenHistory = onOpenHistory,
                    onOpenUnitConverter = onOpenUnitConverter,
                    onOpenSettings = onOpenSettings,
                    onOpenAbout = onOpenAbout,
                    onOpenMoreApps = onOpenMoreApps,
                )
            }
        }
    }
}

@Composable
private fun PortraitCalculatorLayout(
    formula: String,
    result: String,
    decimalSeparator: String,
    activeOperator: String?,
    vibrateOnPress: Boolean,
    showMoreApps: Boolean,
    onDigitClick: (Int) -> Unit,
    onDecimalClick: () -> Unit,
    onOperationClick: (String) -> Unit,
    onNegateClick: () -> Unit,
    onClearClick: () -> Unit,
    onResetClick: () -> Unit,
    onEqualsClick: () -> Unit,
    onCopyFormula: () -> Unit,
    onCopyResult: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenUnitConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenMoreApps: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CalculatorDisplayStage(
            formula = formula,
            result = result,
            showMoreApps = showMoreApps,
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            resultMaxSize = 68.sp,
            resultMinSize = 30.sp,
            formulaMaxSize = 26.sp,
            onCopyFormula = onCopyFormula,
            onCopyResult = onCopyResult,
            onOpenHistory = onOpenHistory,
            onOpenUnitConverter = onOpenUnitConverter,
            onOpenSettings = onOpenSettings,
            onOpenAbout = onOpenAbout,
            onOpenMoreApps = onOpenMoreApps,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.36f),
        )

        Spacer(modifier = Modifier.height(14.dp))

        PortraitKeypadGrid(
            decimalSeparator = decimalSeparator,
            activeOperator = activeOperator,
            vibrateOnPress = vibrateOnPress,
            onDigitClick = onDigitClick,
            onDecimalClick = onDecimalClick,
            onOperationClick = onOperationClick,
            onNegateClick = onNegateClick,
            onClearClick = onClearClick,
            onResetClick = onResetClick,
            onEqualsClick = onEqualsClick,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.64f)
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp),
        )
    }
}

@Composable
private fun CompactLandscapeCalculatorLayout(
    formula: String,
    result: String,
    decimalSeparator: String,
    activeOperator: String?,
    vibrateOnPress: Boolean,
    showMoreApps: Boolean,
    onDigitClick: (Int) -> Unit,
    onDecimalClick: () -> Unit,
    onOperationClick: (String) -> Unit,
    onNegateClick: () -> Unit,
    onClearClick: () -> Unit,
    onResetClick: () -> Unit,
    onEqualsClick: () -> Unit,
    onCopyFormula: () -> Unit,
    onCopyResult: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenUnitConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenMoreApps: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CalculatorDisplayStage(
            formula = formula,
            result = result,
            showMoreApps = showMoreApps,
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            resultMaxSize = 44.sp,
            resultMinSize = 24.sp,
            formulaMaxSize = 20.sp,
            onCopyFormula = onCopyFormula,
            onCopyResult = onCopyResult,
            onOpenHistory = onOpenHistory,
            onOpenUnitConverter = onOpenUnitConverter,
            onOpenSettings = onOpenSettings,
            onOpenAbout = onOpenAbout,
            onOpenMoreApps = onOpenMoreApps,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.38f),
        )

        Spacer(modifier = Modifier.height(8.dp))

        LandscapeKeypadGrid(
            decimalSeparator = decimalSeparator,
            activeOperator = activeOperator,
            vibrateOnPress = vibrateOnPress,
            keyFontSize = 24.sp,
            onDigitClick = onDigitClick,
            onDecimalClick = onDecimalClick,
            onOperationClick = onOperationClick,
            onNegateClick = onNegateClick,
            onClearClick = onClearClick,
            onResetClick = onResetClick,
            onEqualsClick = onEqualsClick,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.62f)
                .padding(horizontal = 16.dp)
                .padding(bottom = 10.dp),
        )
    }
}

@Composable
private fun TwoPaneCalculatorLayout(
    formula: String,
    result: String,
    decimalSeparator: String,
    activeOperator: String?,
    vibrateOnPress: Boolean,
    showMoreApps: Boolean,
    onDigitClick: (Int) -> Unit,
    onDecimalClick: () -> Unit,
    onOperationClick: (String) -> Unit,
    onNegateClick: () -> Unit,
    onClearClick: () -> Unit,
    onResetClick: () -> Unit,
    onEqualsClick: () -> Unit,
    onCopyFormula: () -> Unit,
    onCopyResult: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenUnitConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenMoreApps: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CalculatorDisplayStage(
            formula = formula,
            result = result,
            showMoreApps = showMoreApps,
            shape = RoundedCornerShape(32.dp),
            resultMaxSize = 60.sp,
            resultMinSize = 28.sp,
            formulaMaxSize = 24.sp,
            applyStatusBarInset = false,
            onCopyFormula = onCopyFormula,
            onCopyResult = onCopyResult,
            onOpenHistory = onOpenHistory,
            onOpenUnitConverter = onOpenUnitConverter,
            onOpenSettings = onOpenSettings,
            onOpenAbout = onOpenAbout,
            onOpenMoreApps = onOpenMoreApps,
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight(),
        )

        LandscapeKeypadGrid(
            decimalSeparator = decimalSeparator,
            activeOperator = activeOperator,
            vibrateOnPress = vibrateOnPress,
            keyFontSize = 28.sp,
            onDigitClick = onDigitClick,
            onDecimalClick = onDecimalClick,
            onOperationClick = onOperationClick,
            onNegateClick = onNegateClick,
            onClearClick = onClearClick,
            onResetClick = onResetClick,
            onEqualsClick = onEqualsClick,
            modifier = Modifier
                .weight(0.56f)
                .fillMaxHeight(),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalculatorDisplayStage(
    formula: String,
    result: String,
    showMoreApps: Boolean,
    shape: RoundedCornerShape,
    resultMaxSize: TextUnit,
    resultMinSize: TextUnit,
    formulaMaxSize: TextUnit,
    onCopyFormula: () -> Unit,
    onCopyResult: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenUnitConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenMoreApps: () -> Unit,
    modifier: Modifier = Modifier,
    applyStatusBarInset: Boolean = true,
) {
    val motion = LocalExpressiveMotion.current

    Surface(
        modifier = modifier,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (applyStatusBarInset) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            CalculatorTopActions(
                showMoreApps = showMoreApps,
                onOpenHistory = onOpenHistory,
                onOpenUnitConverter = onOpenUnitConverter,
                onOpenSettings = onOpenSettings,
                onOpenAbout = onOpenAbout,
                onOpenMoreApps = onOpenMoreApps,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AnimatedContent(
                    targetState = formula,
                    transitionSpec = {
                        (fadeIn(motion.fastEffects()) + slideInVertically(motion.fastSpatial()) { it / 3 })
                            .togetherWith(
                                fadeOut(motion.fastEffects()) + slideOutVertically(motion.fastSpatial()) { -it / 3 },
                            )
                    },
                    label = "formula_transition",
                ) { targetFormula ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = {},
                                onLongClick = {
                                    if (targetFormula.isNotEmpty()) onCopyFormula()
                                },
                            )
                            .padding(vertical = 2.dp),
                    ) {
                        AutoResizeNumberText(
                            text = targetFormula,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxFontSize = formulaMaxSize,
                            minFontSize = 16.sp,
                            textAlign = TextAlign.End,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .semantics { liveRegion = LiveRegionMode.Polite }
                        .combinedClickable(
                            onClick = {},
                            onLongClick = onCopyResult,
                        )
                        .padding(vertical = 2.dp),
                ) {
                    AutoResizeNumberText(
                        text = result.ifEmpty { "0" },
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxFontSize = resultMaxSize,
                        minFontSize = resultMinSize,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorTopActions(
    showMoreApps: Boolean,
    onOpenHistory: () -> Unit,
    onOpenUnitConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenMoreApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var overflowExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalIconButton(
                onClick = onOpenHistory,
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = stringResource(id = R.string.history),
                )
            }

            FilledTonalIconButton(
                onClick = onOpenUnitConverter,
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_square_foot_vector),
                    contentDescription = stringResource(id = R.string.unit_converter),
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Box {
            FilledTonalIconButton(
                onClick = { overflowExpanded = true },
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(id = org.fossify.commons.R.string.more_options),
                )
            }

            DropdownMenu(
                expanded = overflowExpanded,
                onDismissRequest = { overflowExpanded = false },
                shape = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(id = org.fossify.commons.R.string.settings)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        overflowExpanded = false
                        onOpenSettings()
                    },
                )
                DropdownMenuItem(
                    text = { Text(text = stringResource(id = org.fossify.commons.R.string.about)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        overflowExpanded = false
                        onOpenAbout()
                    },
                )
                if (showMoreApps) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(id = org.fossify.commons.R.string.more_fossify_apps)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                            )
                        },
                        onClick = {
                            overflowExpanded = false
                            onOpenMoreApps()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PortraitKeypadGrid(
    decimalSeparator: String,
    activeOperator: String?,
    vibrateOnPress: Boolean,
    onDigitClick: (Int) -> Unit,
    onDecimalClick: () -> Unit,
    onOperationClick: (String) -> Unit,
    onNegateClick: () -> Unit,
    onClearClick: () -> Unit,
    onResetClick: () -> Unit,
    onEqualsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = 10.dp
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            // Row 1: %, ^, √, ÷
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                ExpressiveKeypadButton(
                    label = "%",
                    role = ExpressiveKeyRole.SecondaryFunction,
                    onClick = { onOperationClick(PERCENT) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == PERCENT,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "^",
                    role = ExpressiveKeyRole.SecondaryFunction,
                    onClick = { onOperationClick(POWER) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == POWER,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "√",
                    role = ExpressiveKeyRole.SecondaryFunction,
                    onClick = { onOperationClick(ROOT) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == ROOT,
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "÷",
                    role = ExpressiveKeyRole.Operator,
                    onClick = { onOperationClick(DIVIDE) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == DIVIDE,
                    fontSize = 34.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 2: 7, 8, 9, ×
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                for (digit in 7..9) {
                    ExpressiveKeypadButton(
                        label = digit.toString(),
                        role = ExpressiveKeyRole.Digit,
                        onClick = { onDigitClick(digit) },
                        vibrateOnPress = vibrateOnPress,
                        fontSize = 32.sp,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                ExpressiveKeypadButton(
                    label = "×",
                    role = ExpressiveKeyRole.Operator,
                    onClick = { onOperationClick(MULTIPLY) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == MULTIPLY,
                    fontSize = 34.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 3: 4, 5, 6, − (long-press toggles sign)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                for (digit in 4..6) {
                    ExpressiveKeypadButton(
                        label = digit.toString(),
                        role = ExpressiveKeyRole.Digit,
                        onClick = { onDigitClick(digit) },
                        vibrateOnPress = vibrateOnPress,
                        fontSize = 32.sp,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                ExpressiveKeypadButton(
                    label = "−",
                    role = ExpressiveKeyRole.Operator,
                    onClick = { onOperationClick(MINUS) },
                    onLongClick = onNegateClick,
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == MINUS,
                    fontSize = 34.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 4: 1, 2, 3, +
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                for (digit in 1..3) {
                    ExpressiveKeypadButton(
                        label = digit.toString(),
                        role = ExpressiveKeyRole.Digit,
                        onClick = { onDigitClick(digit) },
                        vibrateOnPress = vibrateOnPress,
                        fontSize = 32.sp,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                ExpressiveKeypadButton(
                    label = "+",
                    role = ExpressiveKeyRole.Operator,
                    onClick = { onOperationClick(PLUS) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == PLUS,
                    fontSize = 34.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 5: 0, decimal, C (long-press reset), =
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                ExpressiveKeypadButton(
                    label = "0",
                    role = ExpressiveKeyRole.Digit,
                    onClick = { onDigitClick(0) },
                    vibrateOnPress = vibrateOnPress,
                    fontSize = 32.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = decimalSeparator,
                    role = ExpressiveKeyRole.Digit,
                    onClick = onDecimalClick,
                    vibrateOnPress = vibrateOnPress,
                    fontSize = 32.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "C",
                    role = ExpressiveKeyRole.Clear,
                    contentDescriptionText = stringResource(id = R.string.clear_history),
                    onClick = onClearClick,
                    onLongClick = onResetClick,
                    vibrateOnPress = vibrateOnPress,
                    fontSize = 30.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "=",
                    role = ExpressiveKeyRole.Equals,
                    onClick = onEqualsClick,
                    vibrateOnPress = vibrateOnPress,
                    fontSize = 36.sp,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun LandscapeKeypadGrid(
    decimalSeparator: String,
    activeOperator: String?,
    vibrateOnPress: Boolean,
    keyFontSize: TextUnit,
    onDigitClick: (Int) -> Unit,
    onDecimalClick: () -> Unit,
    onOperationClick: (String) -> Unit,
    onNegateClick: () -> Unit,
    onClearClick: () -> Unit,
    onResetClick: () -> Unit,
    onEqualsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = 8.dp
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            // Row 1: 7, 8, 9, ÷, C
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                for (digit in 7..9) {
                    ExpressiveKeypadButton(
                        label = digit.toString(),
                        role = ExpressiveKeyRole.Digit,
                        onClick = { onDigitClick(digit) },
                        vibrateOnPress = vibrateOnPress,
                        fontSize = keyFontSize,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                ExpressiveKeypadButton(
                    label = "÷",
                    role = ExpressiveKeyRole.Operator,
                    onClick = { onOperationClick(DIVIDE) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == DIVIDE,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "C",
                    role = ExpressiveKeyRole.Clear,
                    contentDescriptionText = stringResource(id = R.string.clear_history),
                    onClick = onClearClick,
                    onLongClick = onResetClick,
                    vibrateOnPress = vibrateOnPress,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 2: 4, 5, 6, ×, √
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                for (digit in 4..6) {
                    ExpressiveKeypadButton(
                        label = digit.toString(),
                        role = ExpressiveKeyRole.Digit,
                        onClick = { onDigitClick(digit) },
                        vibrateOnPress = vibrateOnPress,
                        fontSize = keyFontSize,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                ExpressiveKeypadButton(
                    label = "×",
                    role = ExpressiveKeyRole.Operator,
                    onClick = { onOperationClick(MULTIPLY) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == MULTIPLY,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "√",
                    role = ExpressiveKeyRole.SecondaryFunction,
                    onClick = { onOperationClick(ROOT) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == ROOT,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 3: 1, 2, 3, −, ^
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                for (digit in 1..3) {
                    ExpressiveKeypadButton(
                        label = digit.toString(),
                        role = ExpressiveKeyRole.Digit,
                        onClick = { onDigitClick(digit) },
                        vibrateOnPress = vibrateOnPress,
                        fontSize = keyFontSize,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                ExpressiveKeypadButton(
                    label = "−",
                    role = ExpressiveKeyRole.Operator,
                    onClick = { onOperationClick(MINUS) },
                    onLongClick = onNegateClick,
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == MINUS,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "^",
                    role = ExpressiveKeyRole.SecondaryFunction,
                    onClick = { onOperationClick(POWER) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == POWER,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }

            // Row 4: 0, decimal, =, +, %
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                ExpressiveKeypadButton(
                    label = "0",
                    role = ExpressiveKeyRole.Digit,
                    onClick = { onDigitClick(0) },
                    vibrateOnPress = vibrateOnPress,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = decimalSeparator,
                    role = ExpressiveKeyRole.Digit,
                    onClick = onDecimalClick,
                    vibrateOnPress = vibrateOnPress,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "=",
                    role = ExpressiveKeyRole.Equals,
                    onClick = onEqualsClick,
                    vibrateOnPress = vibrateOnPress,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "+",
                    role = ExpressiveKeyRole.Operator,
                    onClick = { onOperationClick(PLUS) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == PLUS,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "%",
                    role = ExpressiveKeyRole.SecondaryFunction,
                    onClick = { onOperationClick(PERCENT) },
                    vibrateOnPress = vibrateOnPress,
                    isActive = activeOperator == PERCENT,
                    fontSize = keyFontSize,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
}
