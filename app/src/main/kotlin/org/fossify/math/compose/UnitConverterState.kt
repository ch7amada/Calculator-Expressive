package org.fossify.math.compose

import android.os.Bundle
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.fossify.math.helpers.BOTTOM_UNIT
import org.fossify.math.helpers.CONVERTER_VALUE
import org.fossify.math.helpers.NumberFormatHelper
import org.fossify.math.helpers.TOP_UNIT
import org.fossify.math.helpers.converters.Converter
import org.fossify.math.helpers.converters.TemperatureConverter
import java.math.BigDecimal

private val MIN_CELSIUS = BigDecimal("-273.15")
private val MIN_FAHRENHEIT = BigDecimal("-459.67")

@Stable
class UnitConverterState(
    val converter: Converter,
    initialTopUnit: Converter.Unit = converter.defaultTopUnit,
    initialBottomUnit: Converter.Unit = converter.defaultBottomUnit,
    private val onPersistUnits: (Converter.Unit, Converter.Unit) -> Unit = { _, _ -> },
) {
    private val formatter = NumberFormatHelper()

    var topUnit by mutableStateOf(initialTopUnit)
        private set

    var bottomUnit by mutableStateOf(initialBottomUnit)
        private set

    var topValueText by mutableStateOf("0")
        private set

    var bottomValueText by mutableStateOf("0")
        private set

    val decimalSeparator: String
        get() = formatter.decimalSeparator

    private val groupingSeparator: String
        get() = formatter.groupingSeparator

    val shouldShowNegativeButton: Boolean
        get() = converter.key == TemperatureConverter.key && when (topUnit.key) {
            TemperatureConverter.Unit.Kelvin.key,
            TemperatureConverter.Unit.Rankine.key -> false
            else -> true
        }

    init {
        recalculateBottomValue()
    }

    fun onDigit(digit: Int) {
        if (digit == 0) {
            if (topValueText != "0" || topValueText.contains(decimalSeparator)) {
                appendDigit(0)
            }
        } else {
            appendDigit(digit)
        }
        recalculateBottomValue()
    }

    fun onDecimal() {
        if (!topValueText.contains(decimalSeparator)) {
            topValueText = when (topValueText) {
                "0" -> "0$decimalSeparator"
                "" -> "0$decimalSeparator"
                else -> "$topValueText$decimalSeparator"
            }
        }
        recalculateBottomValue()
    }

    fun onToggleNegative() {
        topValueText = when {
            topValueText == "0" -> "-"
            topValueText.startsWith("-") -> topValueText.substring(1)
            else -> "-$topValueText"
        }
        recalculateBottomValue()
    }

    fun onDeleteCharacter() {
        try {
            if (topValueText.length == 1 || (topValueText.startsWith("-") && topValueText.length == 2)) {
                topValueText = "0"
            } else {
                var newValue = topValueText.dropLast(1).trimEnd(groupingSeparator.single())
                if (newValue == "-" || newValue.isEmpty()) {
                    newValue = "0"
                }
                @Suppress("SwallowedException")
                val parsed = try {
                    formatter.removeGroupingSeparator(newValue).toBigDecimal()
                } catch (_: NumberFormatException) {
                    BigDecimal.ZERO
                }
                topValueText = formatter.bigDecimalToString(parsed)
            }
            recalculateBottomValue()
        } catch (_: Exception) {
            topValueText = "0"
            bottomValueText = "0"
        }
    }

    fun onClearAll() {
        topValueText = "0"
        recalculateBottomValue()
    }

    fun onSwapUnits() {
        val oldTop = topUnit
        topUnit = bottomUnit
        bottomUnit = oldTop
        recalculateBottomValue()
        onPersistUnits(topUnit, bottomUnit)
    }

    fun onSelectTopUnit(unit: Converter.Unit) {
        if (unit == bottomUnit) {
            onSwapUnits()
        } else if (unit != topUnit) {
            topUnit = unit
            recalculateBottomValue()
            onPersistUnits(topUnit, bottomUnit)
        }
    }

    fun onSelectBottomUnit(unit: Converter.Unit) {
        if (unit == topUnit) {
            onSwapUnits()
        } else if (unit != bottomUnit) {
            bottomUnit = unit
            recalculateBottomValue()
            onPersistUnits(topUnit, bottomUnit)
        }
    }

    fun saveState(): Bundle = Bundle().apply {
        putInt(TOP_UNIT, converter.units.indexOf(topUnit))
        putInt(BOTTOM_UNIT, converter.units.indexOf(bottomUnit))
        putString(CONVERTER_VALUE, topValueText)
    }

    fun restoreState(state: Bundle) {
        topValueText = state.getString(CONVERTER_VALUE).orEmpty().ifEmpty { "0" }
        val topIdx = state.getInt(TOP_UNIT, 0).coerceIn(0, converter.units.lastIndex)
        val bottomIdx = state.getInt(BOTTOM_UNIT, 1).coerceIn(0, converter.units.lastIndex)
        topUnit = converter.units[topIdx]
        bottomUnit = converter.units[bottomIdx]
        recalculateBottomValue()
    }

    private fun appendDigit(digit: Int) {
        val updated = if (topValueText == "0") digit.toString() else "$topValueText$digit"
        topValueText = formatter.formatForDisplay(updated)
    }

    private fun recalculateBottomValue() {
        val clampedText = clampTemperatureLimits(topValueText)
        if (clampedText != topValueText) {
            topValueText = clampedText
        }

        @Suppress("SwallowedException")
        val topValue = try {
            formatter.removeGroupingSeparator(clampedText).toBigDecimal()
        } catch (_: NumberFormatException) {
            BigDecimal.ZERO
        }

        if (converter.key == TemperatureConverter.key && isAbsoluteScale(topUnit) && topValue < BigDecimal.ZERO) {
            topValueText = "0"
            val zeroConverted = converter.convert(topUnit.withValue(BigDecimal.ZERO), bottomUnit).value
            bottomValueText = formatter.bigDecimalToString(zeroConverted)
            return
        }

        val converted = converter.convert(topUnit.withValue(topValue), bottomUnit).value
        bottomValueText = formatter.bigDecimalToString(converted)
    }

    private fun isAbsoluteScale(unit: Converter.Unit): Boolean {
        return unit.key == TemperatureConverter.Unit.Kelvin.key ||
            unit.key == TemperatureConverter.Unit.Rankine.key
    }

    private fun clampTemperatureLimits(value: String): String {
        if (converter.key != TemperatureConverter.key) return value

        @Suppress("SwallowedException")
        val numericValue = try {
            formatter.removeGroupingSeparator(value).toBigDecimal()
        } catch (_: NumberFormatException) {
            return value
        }

        return when (topUnit.key) {
            TemperatureConverter.Unit.Celsius.key -> {
                if (numericValue < MIN_CELSIUS) formatter.bigDecimalToString(MIN_CELSIUS) else value
            }

            TemperatureConverter.Unit.Fahrenheit.key -> {
                if (numericValue < MIN_FAHRENHEIT) formatter.bigDecimalToString(MIN_FAHRENHEIT) else value
            }

            TemperatureConverter.Unit.Kelvin.key,
            TemperatureConverter.Unit.Rankine.key -> {
                if (numericValue < BigDecimal.ZERO) "0" else value
            }

            else -> value
        }
    }
}
