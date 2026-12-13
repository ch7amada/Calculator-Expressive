package org.fossify.math.activities

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import org.fossify.math.compose.UnitConverterPickerScreen
import org.fossify.math.compose.theme.CalculatorExpressiveTheme
import org.fossify.math.extensions.config
import org.fossify.math.helpers.converters.Converter

class UnitConverterPickerActivity : SimpleActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()

        setContent {
            CalculatorExpressiveTheme(window = window) {
                UnitConverterPickerScreen(
                    converters = Converter.ALL,
                    onNavigateBack = ::finish,
                    onSelectConverter = { index ->
                        Intent(this, UnitConverterActivity::class.java).apply {
                            putExtra(UnitConverterActivity.EXTRA_CONVERTER_ID, index)
                            startActivity(this)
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
    }

    override fun onPause() {
        super.onPause()
        if (config.preventPhoneFromSleeping) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}
