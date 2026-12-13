@file:Suppress("MatchingDeclarationName")

package org.fossify.math.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.fossify.math.R
import org.fossify.math.compose.components.CalculatorSwitch
import org.fossify.math.compose.components.CalculatorTopBar
import org.fossify.math.compose.components.SettingsChoice
import org.fossify.math.compose.components.SettingsChoiceDialog
import org.fossify.math.compose.theme.LocalCalculatorAppearance
import org.fossify.math.compose.theme.calculatorColorScheme
import org.fossify.math.compose.theme.connectedRowShape
import org.fossify.math.helpers.CalculatorAppearance
import org.fossify.math.helpers.CalculatorPalette
import org.fossify.math.helpers.CalculatorThemeMode
import org.fossify.commons.R as CommonsR

internal data class CalculatorSettingsState(
    val showPurchaseThankYou: Boolean,
    val language: String?,
    val useEnglish: Boolean?,
    val vibrateOnButtonPress: Boolean,
    val preventPhoneFromSleeping: Boolean,
)

private enum class ChoiceMenu { Theme, Palette }

private val CalculatorThemeMode.label: Int
    get() = when (this) {
        CalculatorThemeMode.System -> R.string.appearance_follow_system
        CalculatorThemeMode.Dark -> CommonsR.string.dark_theme
        CalculatorThemeMode.Light -> CommonsR.string.light_theme
    }

private val CalculatorPalette.label: Int
    get() = when (this) {
        CalculatorPalette.System -> R.string.appearance_follow_system
        CalculatorPalette.Indigo -> R.string.appearance_palette_indigo
        CalculatorPalette.Teal -> R.string.appearance_palette_teal
        CalculatorPalette.Violet -> R.string.appearance_palette_violet
        CalculatorPalette.Plum -> R.string.appearance_palette_plum
    }

private val ThemeChoices = CalculatorThemeMode.entries.map { SettingsChoice(it.ordinal, it.label) }
private val PaletteChoices = CalculatorPalette.entries.map { SettingsChoice(it.ordinal, it.label) }

@Composable
internal fun SettingsScreen(
    state: CalculatorSettingsState,
    onBack: () -> Unit,
    onSelectTheme: (CalculatorThemeMode) -> Unit,
    onSelectPalette: (CalculatorPalette) -> Unit,
    onPurchaseThankYou: () -> Unit,
    onChangeLanguage: () -> Unit,
    onUseEnglish: (Boolean) -> Unit,
    onVibrateOnButtonPress: (Boolean) -> Unit,
    onPreventPhoneFromSleeping: (Boolean) -> Unit,
) {
    var choiceMenu by rememberSaveable { mutableStateOf<ChoiceMenu?>(null) }
    val scrollState = rememberScrollState()
    val appearance = LocalCalculatorAppearance.current
    val colors = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colors.surface,
        contentWindowInsets = WindowInsets.navigationBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
        topBar = { CalculatorTopBar(CommonsR.string.settings, onBack) },
    ) { contentPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val gutter = if (maxWidth < 360.dp) 16.dp else 24.dp
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = gutter, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                AppearancePanel(
                    appearance = appearance,
                    onChooseTheme = { choiceMenu = ChoiceMenu.Theme },
                    onChoosePalette = { choiceMenu = ChoiceMenu.Palette },
                )

                val generalRows = buildList<@Composable () -> Unit> {
                    if (state.showPurchaseThankYou) {
                        add {
                            SettingsAction(
                                label = CommonsR.string.purchase_simple_thank_you,
                                summary = stringResource(CommonsR.string.enables_more_customization),
                                onClick = onPurchaseThankYou,
                            )
                        }
                    }
                    state.language?.let { lang ->
                        add { SettingsAction(CommonsR.string.language, lang, onClick = onChangeLanguage) }
                    }
                    state.useEnglish?.let { useEng ->
                        add { SettingsToggle(CommonsR.string.use_english_language, useEng, onUseEnglish) }
                    }
                    add {
                        SettingsToggle(
                            label = R.string.vibrate_on_button_press,
                            checked = state.vibrateOnButtonPress,
                            onCheckedChange = onVibrateOnButtonPress,
                        )
                    }
                    add {
                        SettingsToggle(
                            label = CommonsR.string.prevent_phone_from_sleeping,
                            checked = state.preventPhoneFromSleeping,
                            onCheckedChange = onPreventPhoneFromSleeping,
                        )
                    }
                }

                SettingsConnectedSection(
                    title = CommonsR.string.general_settings,
                    headingColor = colors.onSurfaceVariant,
                    containerColor = colors.surfaceContainerLow,
                    contentColor = colors.onSurface,
                    rows = generalRows,
                )
            }
        }
    }

    when (choiceMenu) {
        ChoiceMenu.Theme -> SettingsChoiceDialog(
            title = stringResource(R.string.appearance_theme),
            options = ThemeChoices,
            selectedValue = appearance.mode.ordinal,
            onDismiss = { choiceMenu = null },
            onSelect = { onSelectTheme(CalculatorThemeMode.entries[it]) },
        )

        ChoiceMenu.Palette -> SettingsChoiceDialog(
            title = stringResource(R.string.appearance_color_palette),
            options = PaletteChoices,
            selectedValue = appearance.palette.ordinal,
            onDismiss = { choiceMenu = null },
            onSelect = { onSelectPalette(CalculatorPalette.entries[it]) },
            trailingContent = { PaletteSwatches(CalculatorPalette.entries[it]) },
        )

        null -> Unit
    }
}

@Composable
private fun SettingsConnectedSection(
    @StringRes title: Int,
    headingColor: Color,
    containerColor: Color,
    contentColor: Color,
    rows: List<@Composable () -> Unit>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsHeading(title, headingColor)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            rows.forEachIndexed { index, row ->
                SettingsConnectedRow(
                    color = containerColor,
                    contentColor = contentColor,
                    first = index == 0,
                    last = index == rows.lastIndex,
                    content = row,
                )
            }
        }
    }
}

@Composable
private fun SettingsHeading(@StringRes title: Int, color: Color) {
    Text(
        text = stringResource(title),
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleMediumEmphasized,
        color = color,
    )
}

@Composable
private fun AppearancePanel(
    appearance: CalculatorAppearance,
    onChooseTheme: () -> Unit,
    onChoosePalette: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 44.dp, topEnd = 44.dp, bottomStart = 28.dp, bottomEnd = 28.dp),
        color = colors.primary,
        contentColor = colors.onPrimary,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(CommonsR.string.color_customization),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                )
                Surface(
                    shape = MaterialShapes.Cookie6Sided.toShape(),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Icon(painterResource(CommonsR.drawable.ic_edit_vector), contentDescription = null)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsConnectedRow(colors.surfaceContainerLow, colors.onSurface, first = true) {
                    SettingsAction(
                        label = R.string.appearance_theme,
                        summary = stringResource(appearance.mode.label),
                        onClick = onChooseTheme,
                    )
                }
                SettingsConnectedRow(colors.surfaceContainerLow, colors.onSurface, last = true) {
                    SettingsAction(
                        label = R.string.appearance_color_palette,
                        summary = stringResource(appearance.palette.label),
                        trailingContent = { PaletteSwatches(appearance.palette) },
                        onClick = onChoosePalette,
                    )
                }
            }
        }
    }
}

@Composable
private fun PaletteSwatches(palette: CalculatorPalette) {
    val mode = LocalCalculatorAppearance.current.mode
    val scheme = LocalContext.current.calculatorColorScheme(palette, mode.isDark(isSystemInDarkTheme()))
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            Modifier
                .size(14.dp)
                .background(scheme.primary, CircleShape),
        )
        Box(
            Modifier
                .size(14.dp)
                .background(scheme.secondary, CircleShape),
        )
        Box(
            Modifier
                .size(14.dp)
                .background(scheme.tertiary, CircleShape),
        )
    }
}

@Composable
private fun SettingsConnectedRow(
    color: Color,
    contentColor: Color,
    first: Boolean = false,
    last: Boolean = false,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = connectedRowShape(first = first, last = last),
        color = color,
        contentColor = contentColor,
        content = content,
    )
}

private val SettingsRowModifier = Modifier
    .fillMaxWidth()
    .heightIn(min = 56.dp)

@Composable
private fun SettingsAction(
    @StringRes label: Int,
    summary: String? = null,
    summaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = SettingsRowModifier
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
            summary?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = summaryColor,
                )
            }
        }
        trailingContent?.invoke()
        Icon(
            painter = painterResource(CommonsR.drawable.ic_chevron_right_vector),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = LocalContentColor.current.copy(alpha = 0.54f),
        )
    }
}

@Composable
private fun SettingsToggle(
    @StringRes label: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = SettingsRowModifier
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(label), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        CalculatorSwitch(checked = checked, onCheckedChange = null)
    }
}
