package org.fossify.math.helpers

enum class CalculatorThemeMode {
    System, Dark, Light;

    fun isDark(systemDark: Boolean): Boolean = when (this) {
        System -> systemDark
        Dark -> true
        Light -> false
    }
}

enum class CalculatorPalette {
    System, Indigo, Teal, Violet, Plum,
}

data class CalculatorAppearance(
    val mode: CalculatorThemeMode = CalculatorThemeMode.System,
    val palette: CalculatorPalette = CalculatorPalette.System,
)
