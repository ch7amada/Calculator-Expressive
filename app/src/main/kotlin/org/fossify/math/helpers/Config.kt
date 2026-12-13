package org.fossify.math.helpers

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow
import org.fossify.commons.helpers.BaseConfig
import org.fossify.math.helpers.converters.Converter
import org.fossify.math.models.ConverterUnitsState

class Config(context: Context) : BaseConfig(context) {
    companion object {
        private const val APPEARANCE_PREFS = "calculator_appearance"
        private const val THEME_MODE = "theme_mode"
        private const val COLOR_PALETTE = "color_palette"

        fun newInstance(context: Context) = Config(context)
    }

    private val appearancePrefs by lazy {
        context.getSharedPreferences(APPEARANCE_PREFS, Context.MODE_PRIVATE)
    }

    var themeMode: CalculatorThemeMode
        get() = appearancePrefs.getString(THEME_MODE, null).let { stored ->
            CalculatorThemeMode.entries.firstOrNull { it.name == stored } ?: CalculatorThemeMode.System
        }
        set(mode) = appearancePrefs.edit { putString(THEME_MODE, mode.name) }

    var colorPalette: CalculatorPalette
        get() = appearancePrefs.getString(COLOR_PALETTE, null).let { stored ->
            CalculatorPalette.entries.firstOrNull { it.name == stored } ?: CalculatorPalette.System
        }
        set(palette) = appearancePrefs.edit { putString(COLOR_PALETTE, palette.name) }

    val appearance: CalculatorAppearance
        get() = CalculatorAppearance(themeMode, colorPalette)

    fun observeAppearance(onChange: (CalculatorAppearance) -> Unit): () -> Unit {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            onChange(appearance)
        }
        appearancePrefs.registerOnSharedPreferenceChangeListener(listener)
        onChange(appearance)
        return { appearancePrefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    fun getLastConverterUnits(converter: Converter): ConverterUnitsState? {
        val storedState = prefs.getString("$CONVERTER_UNITS_PREFIX.${converter.key}", null)
        return if (!storedState.isNullOrEmpty()) {
            val parts = storedState.split(",").map { part ->
                converter.units.first { it.key == part }
            }
            if (parts.size == 2) {
                ConverterUnitsState(parts[0], parts[1])
            } else {
                null
            }
        } else {
            null
        }
    }

    fun putLastConverterUnits(
        converter: Converter,
        topUnit: Converter.Unit,
        bottomUnit: Converter.Unit
    ) {
        prefs.edit {
            putString(
                "$CONVERTER_UNITS_PREFIX.${converter.key}",
                "${topUnit.key},${bottomUnit.key}"
            )
        }
    }

    val preventPhoneFromSleepingFlow: Flow<Boolean> = ::preventPhoneFromSleeping.asFlowNonNull()
    val vibrateOnButtonPressFlow: Flow<Boolean> = ::vibrateOnButtonPress.asFlowNonNull()
}
