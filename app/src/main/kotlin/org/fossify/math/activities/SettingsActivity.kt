package org.fossify.math.activities

import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import org.fossify.commons.extensions.hasThankYouUnlock
import org.fossify.commons.extensions.launchPurchaseThankYouIntent
import org.fossify.commons.helpers.isTiramisuPlus
import org.fossify.math.compose.CalculatorSettingsState
import org.fossify.math.compose.SettingsScreen
import org.fossify.math.compose.theme.CalculatorExpressiveTheme
import org.fossify.math.extensions.config
import org.fossify.math.extensions.launchChangeAppLanguageIntent
import java.util.Locale
import kotlin.system.exitProcess
import org.fossify.commons.R as CommonsR

class SettingsActivity : SimpleActivity() {
    private var settings by mutableStateOf<CalculatorSettingsState?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()
        refreshSettings()
        setContent {
            CalculatorExpressiveTheme(window = window) {
                settings?.let { state ->
                    SettingsScreen(
                        state = state,
                        onBack = ::finish,
                        onSelectTheme = { config.themeMode = it },
                        onSelectPalette = { config.colorPalette = it },
                        onPurchaseThankYou = { launchPurchaseThankYouIntent() },
                        onChangeLanguage = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                launchChangeAppLanguageIntent()
                            }
                        },
                        onUseEnglish = {
                            config.useEnglish = it
                            exitProcess(0)
                        },
                        onVibrateOnButtonPress = {
                            config.vibrateOnButtonPress = it
                            refreshSettings()
                        },
                        onPreventPhoneFromSleeping = {
                            config.preventPhoneFromSleeping = it
                            refreshSettings()
                        },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshSettings()
    }

    private fun refreshSettings() {
        val locale = Locale.getDefault()
        val androidLanguageSettings = isTiramisuPlus()
        settings = CalculatorSettingsState(
            showPurchaseThankYou = resources.getBoolean(CommonsR.bool.is_google_play_build) && !hasThankYouUnlock(),
            language = locale.displayLanguage.takeIf { androidLanguageSettings },
            useEnglish = config.useEnglish.takeIf {
                !androidLanguageSettings && (config.wasUseEnglishToggled || locale.language != "en")
            },
            vibrateOnButtonPress = config.vibrateOnButtonPress,
            preventPhoneFromSleeping = config.preventPhoneFromSleeping,
        )
    }
}
