package org.fossify.math.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.fossify.math.R
import org.fossify.math.compose.components.AutoResizeNumberText
import org.fossify.math.compose.components.ExpressiveKeyRole
import org.fossify.math.compose.components.ExpressiveKeypadButton
import org.fossify.math.compose.theme.LocalExpressiveMotion
import org.fossify.math.helpers.converters.Converter

private enum class UnitPickerTarget {
    Top,
    Bottom,
}

@Composable
fun UnitConverterScreen(
    state: UnitConverterState,
    vibrateOnPress: Boolean,
    onNavigateBack: () -> Unit,
    onCopyValue: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pickerTarget by remember { mutableStateOf<UnitPickerTarget?>(null) }
    var swapTurns by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = state.converter.nameResId),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.padding(start = 8.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = org.fossify.commons.R.string.back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp),
        ) {
            val isLandscape = maxWidth > maxHeight
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ConversionCardsColumn(
                        state = state,
                        swapTurns = swapTurns,
                        valueMaxSize = 38.sp,
                        onSwapClick = {
                            swapTurns += 1
                            state.onSwapUnits()
                        },
                        onSelectTop = { pickerTarget = UnitPickerTarget.Top },
                        onSelectBottom = { pickerTarget = UnitPickerTarget.Bottom },
                        onCopyTop = { onCopyValue(state.topValueText) },
                        onCopyBottom = { onCopyValue(state.bottomValueText) },
                        modifier = Modifier
                            .weight(0.5f)
                            .fillMaxHeight(),
                    )

                    ConverterKeypadGrid(
                        decimalSeparator = state.decimalSeparator,
                        showNegativeButton = state.shouldShowNegativeButton,
                        vibrateOnPress = vibrateOnPress,
                        keyFontSize = 24.sp,
                        onDigitClick = state::onDigit,
                        onDecimalClick = state::onDecimal,
                        onDeleteClick = state::onDeleteCharacter,
                        onClearAllClick = state::onClearAll,
                        onToggleNegativeClick = state::onToggleNegative,
                        modifier = Modifier
                            .weight(0.5f)
                            .fillMaxHeight(),
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ConversionCardsColumn(
                        state = state,
                        swapTurns = swapTurns,
                        valueMaxSize = 46.sp,
                        onSwapClick = {
                            swapTurns += 1
                            state.onSwapUnits()
                        },
                        onSelectTop = { pickerTarget = UnitPickerTarget.Top },
                        onSelectBottom = { pickerTarget = UnitPickerTarget.Bottom },
                        onCopyTop = { onCopyValue(state.topValueText) },
                        onCopyBottom = { onCopyValue(state.bottomValueText) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.44f),
                    )

                    ConverterKeypadGrid(
                        decimalSeparator = state.decimalSeparator,
                        showNegativeButton = state.shouldShowNegativeButton,
                        vibrateOnPress = vibrateOnPress,
                        keyFontSize = 30.sp,
                        onDigitClick = state::onDigit,
                        onDecimalClick = state::onDecimal,
                        onDeleteClick = state::onDeleteCharacter,
                        onClearAllClick = state::onClearAll,
                        onToggleNegativeClick = state::onToggleNegative,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.56f),
                    )
                }
            }
        }
    }

    val activeTarget = pickerTarget
    if (activeTarget != null) {
        UnitSelectionBottomSheet(
            units = state.converter.units,
            selectedUnit = if (activeTarget == UnitPickerTarget.Top) state.topUnit else state.bottomUnit,
            onDismiss = { pickerTarget = null },
            onUnitSelected = { chosen ->
                if (activeTarget == UnitPickerTarget.Top) {
                    state.onSelectTopUnit(chosen)
                } else {
                    state.onSelectBottomUnit(chosen)
                }
                pickerTarget = null
            },
        )
    }
}

@Composable
private fun ConversionCardsColumn(
    state: UnitConverterState,
    swapTurns: Int,
    valueMaxSize: TextUnit,
    onSwapClick: () -> Unit,
    onSelectTop: () -> Unit,
    onSelectBottom: () -> Unit,
    onCopyTop: () -> Unit,
    onCopyBottom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = LocalExpressiveMotion.current
    val swapRotation by animateFloatAsState(
        targetValue = swapTurns * 180f,
        animationSpec = motion.fastSpatial(),
        label = "swap_rotation",
    )

    Box(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            UnitDisplayCard(
                unit = state.topUnit,
                valueText = state.topValueText,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                chipContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                chipContentColor = MaterialTheme.colorScheme.onSurface,
                valueMaxSize = valueMaxSize,
                isOutputLiveRegion = false,
                onSelectUnit = onSelectTop,
                onLongPressCopy = onCopyTop,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )

            UnitDisplayCard(
                unit = state.bottomUnit,
                valueText = state.bottomValueText,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                chipContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                chipContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                valueMaxSize = valueMaxSize,
                isOutputLiveRegion = true,
                onSelectUnit = onSelectBottom,
                onLongPressCopy = onCopyBottom,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }

        FilledIconButton(
            onClick = onSwapClick,
            modifier = Modifier
                .align(Alignment.Center)
                .size(48.dp),
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapVert,
                contentDescription = stringResource(id = R.string.swap_units),
                modifier = Modifier
                    .size(24.dp)
                    .rotate(swapRotation),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UnitDisplayCard(
    unit: Converter.Unit,
    valueText: String,
    containerColor: Color,
    contentColor: Color,
    chipContainerColor: Color,
    chipContentColor: Color,
    valueMaxSize: TextUnit,
    isOutputLiveRegion: Boolean,
    onSelectUnit: () -> Unit,
    onLongPressCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(28.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .combinedClickable(
                role = Role.Button,
                onClick = onSelectUnit,
                onLongClick = onLongPressCopy,
            ),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = CircleShape,
                color = chipContainerColor,
                contentColor = chipContentColor,
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(id = unit.nameResId),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isOutputLiveRegion) {
                            Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        } else {
                            Modifier
                        },
                    ),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AutoResizeNumberText(
                    text = valueText,
                    style = MaterialTheme.typography.displayMedium,
                    color = contentColor,
                    maxFontSize = valueMaxSize,
                    minFontSize = 22.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = chipContainerColor,
                    contentColor = chipContentColor,
                ) {
                    Text(
                        text = stringResource(id = unit.symbolResId),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConverterKeypadGrid(
    decimalSeparator: String,
    showNegativeButton: Boolean,
    vibrateOnPress: Boolean,
    keyFontSize: TextUnit,
    onDigitClick: (Int) -> Unit,
    onDecimalClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onClearAllClick: () -> Unit,
    onToggleNegativeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = LocalExpressiveMotion.current
    val spacing = 10.dp

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            listOf(listOf(7, 8, 9), listOf(4, 5, 6), listOf(1, 2, 3)).forEach { rowDigits ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    rowDigits.forEach { digit ->
                        ExpressiveKeypadButton(
                            label = digit.toString(),
                            role = ExpressiveKeyRole.Digit,
                            onClick = { onDigitClick(digit) },
                            vibrateOnPress = vibrateOnPress,
                            fontSize = keyFontSize,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }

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
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = decimalSeparator,
                    role = ExpressiveKeyRole.Digit,
                    onClick = onDecimalClick,
                    vibrateOnPress = vibrateOnPress,
                    fontSize = keyFontSize,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                ExpressiveKeypadButton(
                    label = "C",
                    role = ExpressiveKeyRole.Clear,
                    contentDescriptionText = stringResource(id = R.string.clear_history),
                    onClick = onDeleteClick,
                    onLongClick = onClearAllClick,
                    vibrateOnPress = vibrateOnPress,
                    fontSize = keyFontSize,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }

            AnimatedVisibility(
                visible = showNegativeButton,
                enter = fadeIn(motion.fastEffects()) + expandVertically(motion.fastSpatial()),
                exit = fadeOut(motion.fastEffects()) + shrinkVertically(motion.fastSpatial()),
            ) {
                ExpressiveKeypadButton(
                    label = "+/−",
                    role = ExpressiveKeyRole.Operator,
                    onClick = onToggleNegativeClick,
                    vibrateOnPress = vibrateOnPress,
                    fontSize = 24.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                )
            }
        }
    }
}

@Composable
private fun UnitSelectionBottomSheet(
    units: List<Converter.Unit>,
    selectedUnit: Converter.Unit,
    onDismiss: () -> Unit,
    onUnitSelected: (Converter.Unit) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(max = 460.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items = units, key = { it.key }) { unit ->
                val isSelected = unit.key == selectedUnit.key
                Surface(
                    onClick = { onUnitSelected(unit) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = unit.nameResId),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(id = unit.symbolResId),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }

                        if (isSelected) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
