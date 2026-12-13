package org.fossify.math.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import org.fossify.commons.extensions.appLaunched
import org.fossify.commons.extensions.copyToClipboard
import org.fossify.commons.extensions.hideKeyboard
import org.fossify.commons.extensions.launchMoreAppsFromUsIntent
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.APP_ICON_IDS
import org.fossify.commons.helpers.LICENSE_AUTOFITTEXTVIEW
import org.fossify.commons.helpers.LICENSE_EVALEX
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.models.FAQItem
import org.fossify.math.BuildConfig
import org.fossify.math.R
import org.fossify.math.compose.CalculatorScreen
import org.fossify.math.compose.HistoryBottomSheet
import org.fossify.math.compose.theme.CalculatorExpressiveTheme
import org.fossify.math.databases.CalculatorDatabase
import org.fossify.math.extensions.calculatorDB
import org.fossify.math.extensions.config
import org.fossify.math.helpers.CALCULATOR_STATE
import org.fossify.math.helpers.Calculator
import org.fossify.math.helpers.CalculatorImpl
import org.fossify.math.helpers.HistoryHelper
import org.fossify.math.helpers.getDecimalSeparator
import org.fossify.math.models.History

class MainActivity : SimpleActivity(), Calculator {
    private var formulaState by mutableStateOf("")
    private var resultState by mutableStateOf("0")
    private var decimalSeparatorState by mutableStateOf(getDecimalSeparator())
    private var vibrateOnButtonPressState by mutableStateOf(true)
    private var showHistorySheet by mutableStateOf(false)
    private var historyItemsState by mutableStateOf<List<History>>(emptyList())

    private var saveCalculatorState: String = ""
    private lateinit var calc: CalculatorImpl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()
        appLaunched(BuildConfig.APPLICATION_ID)

        if (savedInstanceState != null) {
            saveCalculatorState = savedInstanceState.getString(CALCULATOR_STATE).orEmpty()
        }

        calc = CalculatorImpl(
            calculator = this,
            context = applicationContext,
            calculatorState = saveCalculatorState,
        )

        val showMoreApps = resources.getBoolean(org.fossify.commons.R.bool.is_google_play_build)

        setContent {
            CalculatorExpressiveTheme {
                CalculatorScreen(
                    formula = formulaState,
                    result = resultState,
                    decimalSeparator = decimalSeparatorState,
                    vibrateOnPress = vibrateOnButtonPressState,
                    showMoreApps = showMoreApps,
                    onDigitClick = { digit -> calc.numpadClicked(digitToViewId(digit)) },
                    onDecimalClick = { calc.numpadClicked(R.id.btn_decimal) },
                    onOperationClick = { op -> calc.handleOperation(op) },
                    onNegateClick = { calc.turnToNegative() },
                    onClearClick = { calc.handleClear() },
                    onResetClick = { calc.handleReset() },
                    onEqualsClick = { calc.handleEquals() },
                    onCopyFormula = { copyValueToClipboard(formulaState) },
                    onCopyResult = { copyValueToClipboard(resultState) },
                    onOpenHistory = ::openHistorySheet,
                    onOpenUnitConverter = ::launchUnitConverter,
                    onOpenSettings = ::launchSettings,
                    onOpenAbout = ::launchAbout,
                    onOpenMoreApps = ::launchMoreAppsFromUsIntent,
                )

                if (showHistorySheet) {
                    HistoryBottomSheet(
                        items = historyItemsState,
                        onDismiss = { showHistorySheet = false },
                        onSelectResult = { selected ->
                            calc.addNumberToFormula(selected)
                            showHistorySheet = false
                        },
                        onCopyResult = { value -> copyValueToClipboard(value) },
                        onClearHistory = ::clearHistory,
                    )
                }
            }
        }

        checkAppOnSDCard()
    }

    override fun onResume() {
        super.onResume()
        if (config.preventPhoneFromSleeping) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        decimalSeparatorState = getDecimalSeparator()
        vibrateOnButtonPressState = config.vibrateOnButtonPress
    }

    override fun onPause() {
        super.onPause()
        if (config.preventPhoneFromSleeping) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!isChangingConfigurations) {
            CalculatorDatabase.destroyInstance()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CALCULATOR_STATE, calc.getCalculatorStateJson().toString())
    }

    override fun showNewResult(value: String, context: Context) {
        resultState = value
    }

    override fun showNewFormula(value: String, context: Context) {
        formulaState = value
    }

    private fun openHistorySheet() {
        HistoryHelper(this).getHistory { items ->
            historyItemsState = items
            showHistorySheet = true
        }
    }

    private fun clearHistory() {
        ensureBackgroundThread {
            applicationContext.calculatorDB.deleteHistory()
            runOnUiThread {
                historyItemsState = emptyList()
                toast(R.string.history_cleared)
            }
        }
    }

    private fun copyValueToClipboard(value: String) {
        if (value.isNotEmpty()) {
            copyToClipboard(value)
        }
    }

    private fun launchUnitConverter() {
        hideKeyboard()
        startActivity(Intent(applicationContext, UnitConverterPickerActivity::class.java))
    }

    private fun launchSettings() {
        hideKeyboard()
        startActivity(
            Intent(applicationContext, SettingsActivity::class.java).apply {
                putIntegerArrayListExtra(APP_ICON_IDS, getAppIconIDs())
            },
        )
    }

    private fun launchAbout() {
        val licenses = LICENSE_AUTOFITTEXTVIEW or LICENSE_EVALEX

        val faqItems = arrayListOf(
            FAQItem(R.string.faq_1_title, R.string.faq_1_text),
            FAQItem(
                title = org.fossify.commons.R.string.faq_1_title_commons,
                text = org.fossify.commons.R.string.faq_1_text_commons,
            ),
            FAQItem(
                title = org.fossify.commons.R.string.faq_4_title_commons,
                text = org.fossify.commons.R.string.faq_4_text_commons,
            ),
        )

        if (resources.getBoolean(org.fossify.commons.R.bool.is_google_play_build)) {
            faqItems.add(
                FAQItem(
                    title = org.fossify.commons.R.string.faq_2_title_commons,
                    text = org.fossify.commons.R.string.faq_2_text_commons,
                ),
            )
            faqItems.add(
                FAQItem(
                    title = org.fossify.commons.R.string.faq_6_title_commons,
                    text = org.fossify.commons.R.string.faq_6_text_commons,
                ),
            )
        }

        startAboutActivity(
            appNameId = R.string.app_name,
            licenseMask = licenses,
            versionName = BuildConfig.VERSION_NAME,
            faqItems = faqItems,
            showFAQBeforeMail = true,
        )
    }

    @Suppress("MagicNumber")
    private fun digitToViewId(digit: Int): Int = when (digit) {
        0 -> R.id.btn_0
        1 -> R.id.btn_1
        2 -> R.id.btn_2
        3 -> R.id.btn_3
        4 -> R.id.btn_4
        5 -> R.id.btn_5
        6 -> R.id.btn_6
        7 -> R.id.btn_7
        8 -> R.id.btn_8
        else -> R.id.btn_9
    }
}
