package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.StartupTabPreference
import com.example.domain.SummaryCardSpec
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.GraphScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SolverScreen
import com.example.ui.screens.SummaryCardExporter
import com.example.ui.screens.ToolsScreen
import com.example.ui.viewmodel.CalculatorViewModel
import com.example.ui.viewmodel.ConverterViewModel
import com.example.ui.viewmodel.HistoryViewModel
import com.example.ui.viewmodel.SolverViewModel
import com.example.ui.viewmodel.ToolsViewModel
import kotlinx.coroutines.launch

enum class CalcDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    CALCULATOR(
        route = "calculator",
        labelRes = R.string.nav_calculator,
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_tab_calculator"
    ),
    CONVERTER(
        route = "converter",
        labelRes = R.string.nav_converter,
        selectedIcon = Icons.Filled.SwapHoriz,
        unselectedIcon = Icons.Outlined.SwapHoriz,
        testTag = "nav_tab_converter"
    ),
    TOOLS(
        route = "tools",
        labelRes = R.string.nav_tools,
        selectedIcon = Icons.Filled.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        testTag = "nav_tab_tools"
    ),
    SOLVER(
        route = "solver",
        labelRes = R.string.nav_solver,
        selectedIcon = Icons.Filled.Functions,
        unselectedIcon = Icons.Outlined.Functions,
        testTag = "nav_tab_solver"
    ),
    HISTORY(
        route = "history",
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_tab_history"
    )
}

@Composable
fun CalcForgeApp(
    calculatorViewModel: CalculatorViewModel,
    converterViewModel: ConverterViewModel,
    toolsViewModel: ToolsViewModel,
    solverViewModel: SolverViewModel,
    historyViewModel: HistoryViewModel
) {
    val calcState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    val converterState by converterViewModel.uiState.collectAsStateWithLifecycle()
    val toolsState by toolsViewModel.uiState.collectAsStateWithLifecycle()
    val solverState by solverViewModel.uiState.collectAsStateWithLifecycle()
    val historyState by historyViewModel.uiState.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(CalcDestination.CALCULATOR) }
    var appliedStartupTab by rememberSaveable { mutableStateOf(false) }
    var showGraph by rememberSaveable { mutableStateOf(false) }
    var graphSeedExpression by rememberSaveable { mutableStateOf<String?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    val visibleDestinations = remember(calcState.visibleBottomTabs) {
        StartupTabPreference.entries
            .filter { it in calcState.visibleBottomTabs }
            .map { it.toCalcDestination() }
            .ifEmpty { listOf(CalcDestination.CALCULATOR) }
    }
    val homeDestination = remember(calcState.startupTab, visibleDestinations) {
        val preferred = calcState.startupTab.toCalcDestination()
        if (preferred in visibleDestinations) preferred else visibleDestinations.first()
    }

    LaunchedEffect(calcState.prefsLoaded) {
        if (calcState.prefsLoaded && !appliedStartupTab) {
            currentDestination = homeDestination
            appliedStartupTab = true
        }
    }

    LaunchedEffect(visibleDestinations, calcState.prefsLoaded, showSettings) {
        if (calcState.prefsLoaded && !showSettings && currentDestination !in visibleDestinations) {
            currentDestination = homeDestination
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val sentMsg = stringResource(R.string.sent_to_calculator)
    val sentConverterMsg = stringResource(R.string.sent_to_converter)
    val noValidValueMsg = stringResource(R.string.no_valid_number_to_send)
    val memSavedMsg = stringResource(R.string.memory_saved)
    val memClearedMsg = stringResource(R.string.memory_cleared)
    val rateSavedMsg = stringResource(R.string.converter_rate_saved)
    val ratesResetMsg = stringResource(R.string.converter_rates_reset)
    val formulaSavedMsg = stringResource(R.string.formula_saved)
    val customUnitSavedMsg = stringResource(R.string.converter_unit_saved)
    val customUnitDeletedMsg = stringResource(R.string.converter_unit_deleted)
    val shareCsvTitle = stringResource(R.string.history_share_csv)
    val shareCardTitle = stringResource(R.string.share_summary_card)
    val shareCardErrorMsg = stringResource(R.string.share_summary_error)
    val varStoredMsg = stringResource(R.string.vars_stored_toast)
    val tapeAddedMsg = stringResource(R.string.calc_tape_added)

    LaunchedEffect(calcState.angleMode) {
        solverViewModel.syncGeometryAngleMode(calcState.angleMode)
    }

    fun showFeedback(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun shareSummaryCard(spec: SummaryCardSpec) {
        val ok = SummaryCardExporter.exportAndShareCard(
            context = context,
            spec = spec,
            isDarkMode = calcState.isDarkMode,
            chooserTitle = shareCardTitle
        )
        if (!ok) {
            showFeedback(shareCardErrorMsg)
        }
    }

    fun copyToClipboard(text: String, label: String = "CalcForge Result") {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        val preview = if (text.length > 28) "${text.take(28)}…" else text
        showFeedback(context.getString(R.string.copied_value_to_clipboard, preview))
    }

    // Handle system Back button cleanly for overlay screens and secondary tabs
    BackHandler(enabled = showGraph) {
        showGraph = false
    }
    BackHandler(enabled = !showGraph && showSettings) {
        showSettings = false
    }
    BackHandler(enabled = !showGraph && !showSettings && currentDestination != homeDestination) {
        currentDestination = homeDestination
    }

    val isOverlayOpen = showGraph || showSettings

    CompositionLocalProvider(LocalHapticsEnabled provides calcState.hapticsEnabled) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !isOverlayOpen) {
                        Column {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.background,
                                tonalElevation = 0.dp
                            ) {
                                visibleDestinations.forEach { dest ->
                                    val selected = dest == currentDestination
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentDestination = dest },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail && !isOverlayOpen) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.background,
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                        ) {
                            visibleDestinations.forEach { dest ->
                                val selected = dest == currentDestination
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentDestination = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                        VerticalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            showGraph -> GraphScreen(
                                initialExpression = graphSeedExpression ?: calcState.expression,
                                angleMode = calcState.angleMode,
                                lastAnswer = calcState.lastAnswer,
                                onToggleAngleMode = calculatorViewModel::toggleAngleMode,
                                onCopyText = { copyToClipboard(it, "CalcForge Plot Point") },
                                onShowMessage = { showFeedback(it) },
                                onBack = {
                                    showGraph = false
                                    graphSeedExpression = null
                                }
                            )

                            showSettings -> SettingsScreen(
                                calcState = calcState,
                                onToggleDarkMode = calculatorViewModel::toggleDarkMode,
                                onToggleAngleMode = calculatorViewModel::toggleAngleMode,
                                onToggleScientificDefault = calculatorViewModel::toggleScientificExpanded,
                                onToggleHaptics = calculatorViewModel::toggleHaptics,
                                onToggleNaturalDisplay = calculatorViewModel::toggleNaturalDisplay,
                                onSelectStartupTab = calculatorViewModel::setStartupTab,
                                onToggleVisibleBottomTab = calculatorViewModel::toggleVisibleBottomTab,
                                onResetVisibleBottomTabs = calculatorViewModel::resetVisibleBottomTabs,
                                onBack = { showSettings = false }
                            )

                            else -> when (currentDestination) {
                                CalcDestination.CALCULATOR -> CalculatorScreen(
                                    state = calcState,
                                    onSelectionChanged = calculatorViewModel::onSelectionChanged,
                                    onDigit = calculatorViewModel::onDigit,
                                    onDecimal = calculatorViewModel::onDecimalPoint,
                                    onOperator = calculatorViewModel::onOperator,
                                    onFunction = calculatorViewModel::onFunction,
                                    onConstant = calculatorViewModel::onConstant,
                                    onComma = calculatorViewModel::onComma,
                                    onPostfix = calculatorViewModel::onPostfix,
                                    onParenthesis = calculatorViewModel::onParenthesis,
                                    onReciprocal = calculatorViewModel::onReciprocal,
                                    onToggleSign = calculatorViewModel::onToggleSign,
                                    onBackspace = calculatorViewModel::onBackspace,
                                    onClearAll = calculatorViewModel::onClearAll,
                                    onEquals = calculatorViewModel::onEquals,
                                    onToggleAngleMode = calculatorViewModel::toggleAngleMode,
                                    onSelectOutputFormat = calculatorViewModel::selectOutputFormat,
                                    onToggleScientific = calculatorViewModel::toggleScientificExpanded,
                                    onToggleInverse = calculatorViewModel::toggleInverseMode,
                                    onToggleDarkMode = calculatorViewModel::toggleDarkMode,
                                    onMemoryClear = {
                                        calculatorViewModel.onMemoryClear()
                                        showFeedback(memClearedMsg)
                                    },
                                    onMemoryRecall = calculatorViewModel::onMemoryRecall,
                                    onMemoryAdd = {
                                        if (calculatorViewModel.onMemoryAdd()) showFeedback(memSavedMsg)
                                    },
                                    onMemorySubtract = {
                                        if (calculatorViewModel.onMemorySubtract()) showFeedback(memSavedMsg)
                                    },
                                    onMemoryStore = {
                                        if (calculatorViewModel.onMemoryStore()) showFeedback(memSavedMsg)
                                    },
                                    onCopyResult = {
                                        calculatorViewModel.currentCopyableResult()?.let {
                                            copyToClipboard(it, "CalcForge Result")
                                        }
                                    },
                                    onSendToConverter = {
                                        val value = calculatorViewModel.currentSendableNumericValue()
                                        if (value != null) {
                                            converterViewModel.setInputFromCalculator(value)
                                            currentDestination = CalcDestination.CONVERTER
                                            showFeedback(sentConverterMsg)
                                        } else {
                                            showFeedback(noValidValueMsg)
                                        }
                                    },
                                    onOpenGraph = {
                                        graphSeedExpression = null
                                        showGraph = true
                                    },
                                    onInsertFormula = calculatorViewModel::insertFormulaSnippet,
                                    onSaveFormula = { name, expr ->
                                        calculatorViewModel.saveCustomFormula(name, expr)
                                        showFeedback(formulaSavedMsg)
                                    },
                                    onDeleteFormula = calculatorViewModel::deleteCustomFormula,
                                    onInsertHistoryValue = { value ->
                                        calculatorViewModel.insertValueFromExternal(value)
                                    },
                                    onLoadHistoryExpression = { expr ->
                                        calculatorViewModel.loadExpressionFromExternal(expr)
                                    },
                                    onCopyHistoryText = { text ->
                                        copyToClipboard(text, "CalcForge History Result")
                                    },
                                    onAddTapeLine = { label, op, value ->
                                        calculatorViewModel.addTapeEntry(label, op, value)
                                        showFeedback(tapeAddedMsg)
                                    },
                                    onCycleTapeOperator = calculatorViewModel::cycleTapeEntryOperator,
                                    onUpdateTapeLine = calculatorViewModel::updateTapeEntry,
                                    onDeleteTapeLine = calculatorViewModel::deleteTapeEntry,
                                    onClearTape = calculatorViewModel::clearTape,
                                    onCopyTape = {
                                        val tapeText = calculatorViewModel.formatTapeExport()
                                        if (tapeText.isNotBlank()) {
                                            copyToClipboard(tapeText, "CalcForge Running Tape")
                                        }
                                    },
                                    onInsertVariable = calculatorViewModel::insertVariable,
                                    onStoreCurrentToVariable = { letter ->
                                        val ok = calculatorViewModel.storeCurrentToVariable(letter)
                                        if (ok) showFeedback(context.getString(R.string.vars_stored_letter, letter))
                                        else showFeedback(noValidValueMsg)
                                        ok
                                    },
                                    onSetVariableExpr = { letter, expr ->
                                        val ok = calculatorViewModel.setVariableFromExpression(letter, expr)
                                        if (ok) showFeedback(varStoredMsg)
                                        ok
                                    },
                                    onClearVariable = calculatorViewModel::clearVariable,
                                    onClearAllVariables = calculatorViewModel::clearAllVariables,
                                    currentSendableNumericValue = calculatorViewModel::currentSendableNumericValue,
                                    onOpenSettings = { showSettings = true }
                                )

                                CalcDestination.CONVERTER -> ConverterScreen(
                                    state = converterState,
                                    isDarkMode = calcState.isDarkMode,
                                    onToggleDarkMode = calculatorViewModel::toggleDarkMode,
                                    onSelectCategory = converterViewModel::selectCategory,
                                    onOpenUnitPicker = converterViewModel::openUnitPicker,
                                    onDismissUnitPicker = converterViewModel::dismissUnitPicker,
                                    onSelectUnit = converterViewModel::selectUnit,
                                    onSwapUnits = converterViewModel::swapUnits,
                                    onToggleAllConversions = converterViewModel::toggleAllConversions,
                                    onSelectionChanged = converterViewModel::onSelectionChanged,
                                    onDigit = converterViewModel::onDigit,
                                    onDecimal = converterViewModel::onDecimalPoint,
                                    onToggleSign = converterViewModel::onToggleSign,
                                    onBackspace = converterViewModel::onBackspace,
                                    onClear = converterViewModel::onClear,
                                    onCopyConverted = { copyToClipboard(it, "CalcForge Conversion") },
                                    onSendToCalculator = { value ->
                                        calculatorViewModel.insertValueFromExternal(value)
                                        currentDestination = CalcDestination.CALCULATOR
                                        showFeedback(sentMsg)
                                    },
                                    onOpenRateEditor = converterViewModel::openRateEditor,
                                    onDismissRateEditor = converterViewModel::dismissRateEditor,
                                    onSaveCurrencyRate = { id, rate ->
                                        converterViewModel.saveCurrencyRate(id, rate)
                                        showFeedback(rateSavedMsg)
                                    },
                                    onResetCurrencyRates = {
                                        converterViewModel.resetCurrencyRates()
                                        showFeedback(ratesResetMsg)
                                    },
                                    onOpenCustomUnitDialog = converterViewModel::openCustomUnitDialog,
                                    onDismissCustomUnitDialog = converterViewModel::dismissCustomUnitDialog,
                                    onSaveCustomUnit = { name, symbol, mult, ref ->
                                        if (converterViewModel.saveCustomUnit(name, symbol, mult, ref)) {
                                            showFeedback(customUnitSavedMsg)
                                        }
                                    },
                                    onDeleteCustomUnit = { id ->
                                        converterViewModel.deleteCustomUnit(id)
                                        showFeedback(customUnitDeletedMsg)
                                    },
                                    onOpenSettings = { showSettings = true }
                                )

                                CalcDestination.TOOLS -> ToolsScreen(
                                    state = toolsState,
                                    onSelectTab = toolsViewModel::selectTab,
                                    onSelectDateMode = toolsViewModel::selectDateMode,
                                    onOpenDatePicker = toolsViewModel::openDatePicker,
                                    onDismissDatePicker = toolsViewModel::dismissDatePicker,
                                    onDatePicked = toolsViewModel::onDatePicked,
                                    onSwapDates = toolsViewModel::swapDates,
                                    onToggleIncludeEndDate = toolsViewModel::toggleIncludeEndDate,
                                    onApplyQuickDateRange = toolsViewModel::applyQuickDateRange,
                                    onOffsetAmountChanged = toolsViewModel::onOffsetAmountChanged,
                                    onSelectOffsetUnit = toolsViewModel::selectOffsetUnit,
                                    onSetSubtractOffset = toolsViewModel::setSubtractOffset,
                                    onToggleUnitSystem = toolsViewModel::toggleUnitSystem,
                                    onSelectSex = toolsViewModel::selectSex,
                                    onSelectActivityLevel = toolsViewModel::selectActivityLevel,
                                    onSelectFitnessGoal = toolsViewModel::selectFitnessGoal,
                                    onAgeChanged = toolsViewModel::onAgeChanged,
                                    onHeightPrimaryChanged = toolsViewModel::onHeightPrimaryChanged,
                                    onHeightInchesChanged = toolsViewModel::onHeightInchesChanged,
                                    onWeightChanged = toolsViewModel::onWeightChanged,
                                    onWaistChanged = toolsViewModel::onWaistChanged,
                                    onNeckChanged = toolsViewModel::onNeckChanged,
                                    onHipChanged = toolsViewModel::onHipChanged,
                                    onCopyValue = { copyToClipboard(it, "CalcForge Tool Result") },
                                    onSendDaysToCalculator = { days ->
                                        calculatorViewModel.insertValueFromExternal(days)
                                        currentDestination = CalcDestination.CALCULATOR
                                        showFeedback(sentMsg)
                                    },
                                    onSelectFinanceMode = toolsViewModel::selectFinanceMode,
                                    onLoanPrincipalChanged = toolsViewModel::onLoanPrincipalChanged,
                                    onLoanRateChanged = toolsViewModel::onLoanRateChanged,
                                    onLoanTenureChanged = toolsViewModel::onLoanTenureChanged,
                                    onToggleLoanTenureUnit = toolsViewModel::toggleLoanTenureUnit,
                                    onLoanBPrincipalChanged = toolsViewModel::onLoanBPrincipalChanged,
                                    onLoanBRateChanged = toolsViewModel::onLoanBRateChanged,
                                    onLoanBTenureChanged = toolsViewModel::onLoanBTenureChanged,
                                    onToggleLoanBTenureUnit = toolsViewModel::toggleLoanBTenureUnit,
                                    onCiPrincipalChanged = toolsViewModel::onCiPrincipalChanged,
                                    onCiMonthlyChanged = toolsViewModel::onCiMonthlyChanged,
                                    onCiRateChanged = toolsViewModel::onCiRateChanged,
                                    onCiYearsChanged = toolsViewModel::onCiYearsChanged,
                                    onSelectCiFrequency = toolsViewModel::selectCiFrequency,
                                    onSipMonthlyChanged = toolsViewModel::onSipMonthlyChanged,
                                    onSipRateChanged = toolsViewModel::onSipRateChanged,
                                    onSipYearsChanged = toolsViewModel::onSipYearsChanged,
                                    onSipStepUpChanged = toolsViewModel::onSipStepUpChanged,
                                    onSelectRetailMode = toolsViewModel::selectRetailMode,
                                    onBillAmountChanged = toolsViewModel::onBillAmountChanged,
                                    onTipPercentChanged = toolsViewModel::onTipPercentChanged,
                                    onBillTaxPercentChanged = toolsViewModel::onBillTaxPercentChanged,
                                    onSplitPeopleChanged = toolsViewModel::onSplitPeopleChanged,
                                    onDiscountPriceChanged = toolsViewModel::onDiscountPriceChanged,
                                    onDiscountPercentChanged = toolsViewModel::onDiscountPercentChanged,
                                    onExtraDiscountPercentChanged = toolsViewModel::onExtraDiscountPercentChanged,
                                    onDiscountTaxPercentChanged = toolsViewModel::onDiscountTaxPercentChanged,
                                    onToggleMarginTargetMode = toolsViewModel::toggleMarginTargetMode,
                                    onMarginCostChanged = toolsViewModel::onMarginCostChanged,
                                    onMarginSellingChanged = toolsViewModel::onMarginSellingChanged,
                                    onMarginTargetPctChanged = toolsViewModel::onMarginTargetPctChanged,
                                    onShareSummary = ::shareSummaryCard,
                                    onOpenSettings = { showSettings = true }
                                )

                                CalcDestination.SOLVER -> SolverScreen(
                                    state = solverState,
                                    angleMode = calcState.angleMode,
                                    onToggleAngleMode = calculatorViewModel::toggleAngleMode,
                                    onSelectTab = solverViewModel::selectTab,
                                    onQuadAChanged = solverViewModel::onQuadAChanged,
                                    onQuadBChanged = solverViewModel::onQuadBChanged,
                                    onQuadCChanged = solverViewModel::onQuadCChanged,
                                    onSelectSystemSize = solverViewModel::selectSystemSize,
                                    onMatrixCellChanged = solverViewModel::onMatrixCellChanged,
                                    onStatsXChanged = solverViewModel::onStatsXChanged,
                                    onStatsYChanged = solverViewModel::onStatsYChanged,
                                    onToggleRegression = solverViewModel::toggleRegression,
                                    onPlotExpression = { expr ->
                                        graphSeedExpression = expr
                                        showGraph = true
                                    },
                                    onCopyValue = { copyToClipboard(it, "CalcForge Solver Result") },
                                    onSendToCalculator = { value ->
                                        calculatorViewModel.insertValueFromExternal(value)
                                        currentDestination = CalcDestination.CALCULATOR
                                        showFeedback(sentMsg)
                                    },
                                    onProgSelectBase = solverViewModel::selectProgBase,
                                    onProgSelectBitWidth = solverViewModel::selectProgBitWidth,
                                    onProgToggleBitPanel = solverViewModel::toggleProgBitPanel,
                                    onProgDigit = solverViewModel::onProgDigit,
                                    onProgOperator = solverViewModel::onProgOperator,
                                    onProgNot = solverViewModel::onProgNot,
                                    onProgToggleSign = solverViewModel::onProgToggleSign,
                                    onProgBackspace = solverViewModel::onProgBackspace,
                                    onProgClear = solverViewModel::onProgClear,
                                    onProgEquals = solverViewModel::onProgEquals,
                                    onProgToggleBit = solverViewModel::onProgToggleBit,
                                    onSelectGeometryMode = solverViewModel::selectGeometryMode,
                                    onSelectTriangleCase = solverViewModel::selectTriangleCase,
                                    onSelectShape2D = solverViewModel::selectShape2D,
                                    onSelectSolid3D = solverViewModel::selectSolid3D,
                                    onGeoParam1Changed = solverViewModel::onGeoParam1Changed,
                                    onGeoParam2Changed = solverViewModel::onGeoParam2Changed,
                                    onGeoParam3Changed = solverViewModel::onGeoParam3Changed,
                                    onSelectCalculusMode = solverViewModel::selectCalculusMode,
                                    onCalculusExprChanged = solverViewModel::onCalculusExprChanged,
                                    onInsertCalculusToken = solverViewModel::insertCalculusToken,
                                    onCalculusIntervalMinChanged = solverViewModel::onCalculusIntervalMinChanged,
                                    onCalculusIntervalMaxChanged = solverViewModel::onCalculusIntervalMaxChanged,
                                    onCalculusInitialGuessChanged = solverViewModel::onCalculusInitialGuessChanged,
                                    onCalculusPointXChanged = solverViewModel::onCalculusPointXChanged,
                                    onCalculusIntegralAChanged = solverViewModel::onCalculusIntegralAChanged,
                                    onCalculusIntegralBChanged = solverViewModel::onCalculusIntegralBChanged,
                                    onSelectComplexMatrixMode = solverViewModel::selectComplexMatrixMode,
                                    onSelectComplexInputFormat = solverViewModel::selectComplexInputFormat,
                                    onSelectComplexOp = solverViewModel::selectComplexOp,
                                    onZ1AChanged = solverViewModel::onZ1AChanged,
                                    onZ1BChanged = solverViewModel::onZ1BChanged,
                                    onZ2AChanged = solverViewModel::onZ2AChanged,
                                    onZ2BChanged = solverViewModel::onZ2BChanged,
                                    onComplexPowChanged = solverViewModel::onComplexPowChanged,
                                    onSelectMatrixSize = solverViewModel::selectMatrixSize,
                                    onSelectMatrixOp = solverViewModel::selectMatrixOperation,
                                    onMatACellChanged = solverViewModel::onMatACellChanged,
                                    onMatBCellChanged = solverViewModel::onMatBCellChanged,
                                    onSetMatrixIdentity = solverViewModel::setMatrixIdentity,
                                    onClearMatrix = solverViewModel::clearMatrix,
                                    onSwapMatrices = solverViewModel::swapMatrices,
                                    onShareSummary = ::shareSummaryCard,
                                    onOpenSettings = { showSettings = true }
                                )

                                CalcDestination.HISTORY -> HistoryScreen(
                                    state = historyState,
                                    onSearchQueryChanged = historyViewModel::onSearchQueryChanged,
                                    onFilterSelected = historyViewModel::onFilterSelected,
                                    onTogglePin = historyViewModel::togglePin,
                                    onDeleteEntry = historyViewModel::deleteEntry,
                                    onReuseExpression = { expr ->
                                        calculatorViewModel.loadExpressionFromExternal(expr)
                                        currentDestination = CalcDestination.CALCULATOR
                                    },
                                    onUseResult = { rawValue ->
                                        calculatorViewModel.insertValueFromExternal(rawValue)
                                        currentDestination = CalcDestination.CALCULATOR
                                        showFeedback(sentMsg)
                                    },
                                    onCopyResult = { resultText ->
                                        copyToClipboard(resultText, "CalcForge History Result")
                                    },
                                    onCopyEquation = { equationText ->
                                        copyToClipboard(equationText, "CalcForge Equation")
                                    },
                                    onOpenNoteDialog = historyViewModel::openNoteDialog,
                                    onDismissNoteDialog = historyViewModel::dismissNoteDialog,
                                    onSaveNote = historyViewModel::saveNote,
                                    onOpenExportDialog = historyViewModel::openExportDialog,
                                    onDismissExportDialog = historyViewModel::dismissExportDialog,
                                    onShareCsv = {
                                        val csv = historyViewModel.buildCsvExport()
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/csv"
                                            putExtra(Intent.EXTRA_SUBJECT, "CalcForge History CSV")
                                            putExtra(Intent.EXTRA_TEXT, csv)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, shareCsvTitle))
                                    },
                                    onCopyCsv = {
                                        val csv = historyViewModel.buildCsvExport()
                                        copyToClipboard(csv, "CalcForge History CSV")
                                    },
                                    onOpenClearDialog = historyViewModel::openClearDialog,
                                    onDismissClearDialog = historyViewModel::dismissClearDialog,
                                    onClearUnpinned = historyViewModel::clearUnpinned,
                                    onClearAll = historyViewModel::clearAll,
                                    onOpenSettings = { showSettings = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun StartupTabPreference.toCalcDestination(): CalcDestination = when (this) {
    StartupTabPreference.CALCULATOR -> CalcDestination.CALCULATOR
    StartupTabPreference.CONVERTER -> CalcDestination.CONVERTER
    StartupTabPreference.TOOLS -> CalcDestination.TOOLS
    StartupTabPreference.SOLVER -> CalcDestination.SOLVER
    StartupTabPreference.HISTORY -> CalcDestination.HISTORY
}
