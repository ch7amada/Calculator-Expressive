package org.fossify.math.activities

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import org.fossify.commons.extensions.copyToClipboard
import org.fossify.math.compose.UnitConverterScreen
import org.fossify.math.compose.UnitConverterState
import org.fossify.math.compose.theme.CalculatorExpressiveTheme
import org.fossify.math.extensions.config
import org.fossify.math.helpers.CONVERTER_STATE
import org.fossify.math.helpers.converters.Converter

class UnitConverterActivity : SimpleActivity() {
    companion object {
        const val EXTRA_CONVERTER_ID = "converter_id"
    }

    private var vibrateOnButtonPressState by mutableStateOf(true)
    private lateinit var converterState: UnitConverterState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()

        val converter = Converter.ALL.getOrNull(intent.getIntExtra(EXTRA_CONVERTER_ID, 0))
        if (converter == null) {
            finish()
            return
        }

        val storedUnits = config.getLastConverterUnits(converter)
        converterState = UnitConverterState(
            converter = converter,
            initialTopUnit = storedUnits?.topUnit ?: converter.defaultTopUnit,
            initialBottomUnit = storedUnits?.bottomUnit ?: converter.defaultBottomUnit,
            onPersistUnits = { top, bottom ->
                config.putLastConverterUnits(converter, top, bottom)
            },
        )

        if (savedInstanceState != null) {
            savedInstanceState.getBundle(CONVERTER_STATE)?.let { saved ->
                converterState.restoreState(saved)
            }
        }

        setContent {
            CalculatorExpressiveTheme(window = window) {
                UnitConverterScreen(
                    state = converterState,
                    vibrateOnPress = vibrateOnButtonPressState,
                    onNavigateBack = ::finish,
                    onCopyValue = { value ->
                        if (value.isNotEmpty()) {
                            copyToClipboard(value)
                        }
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (config.preventPhoneFromSleeping) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        vibrateOnButtonPressState = config.vibrateOnButtonPress
    }

    override fun onPause() {
        super.onPause()
        if (config.preventPhoneFromSleeping) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::converterState.isInitialized) {
            outState.putBundle(CONVERTER_STATE, converterState.saveState())
        }
    }
}
