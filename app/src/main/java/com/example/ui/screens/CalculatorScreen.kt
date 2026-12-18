package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CalculationHistoryEntity
import com.example.data.CustomFormula
import com.example.domain.AngleMode
import com.example.domain.MathEvaluator
import com.example.domain.OutputFormatMode
import com.example.domain.PhysicalConstant
import com.example.domain.PhysicalConstants
import com.example.domain.TapeOperator
import com.example.ui.components.CalcKeypadButton
import com.example.ui.components.EditableCursorDisplay
import com.example.ui.components.NaturalMathParser
import com.example.ui.components.NaturalMathView
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.CalculatorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onSelectionChanged: (TextRange) -> Unit,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onComma: () -> Unit,
    onPostfix: (String) -> Unit,
    onParenthesis: (String) -> Unit,
    onReciprocal: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onEquals: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onSelectOutputFormat: (OutputFormatMode) -> Unit,
    onToggleScientific: () -> Unit,
    onToggleInverse: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onMemoryStore: () -> Unit,
    onCopyResult: () -> Unit,
    onSendToConverter: () -> Unit,
    onInsertFormula: (String) -> Unit,
    onSaveFormula: (String, String) -> Unit,
    onDeleteFormula: (String) -> Unit,
    onInsertHistoryValue: (Double) -> Unit,
    onLoadHistoryExpression: (String) -> Unit,
    onCopyHistoryText: (String) -> Unit,
    onAddTapeLine: (String, TapeOperator, Double) -> Unit,
    onCycleTapeOperator: (String) -> Unit,
    onUpdateTapeLine: (String, String, TapeOperator, Double) -> Unit,
    onDeleteTapeLine: (String) -> Unit,
    onClearTape: () -> Unit,
    onCopyTape: () -> Unit,
    onInsertVariable: (String) -> Unit,
    onStoreCurrentToVariable: (String) -> Boolean,
    onSetVariableExpr: (String, String) -> Boolean,
    onClearVariable: (String) -> Unit,
    onClearAllVariables: () -> Unit,
    currentSendableNumericValue: () -> Double?,
    onOpenGraph: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    var showConstantsSheet by remember { mutableStateOf(false) }
    var showFormulasSheet by remember { mutableStateOf(false) }
    var showQuickHistorySheet by remember { mutableStateOf(false) }
    var showTapeSheet by remember { mutableStateOf(false) }
    var showVariablesSheet by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        val isWideLayout = maxWidth >= 600.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalculatorHeaderBar(
                angleMode = state.angleMode,
                isScientificExpanded = state.isScientificExpanded,
                isDarkMode = state.isDarkMode,
                formulaCount = state.customFormulas.size,
                tapeCount = state.tapeEntries.size,
                variableCount = state.variables.size,
                showSciToggle = !isWideLayout,
                onToggleAngleMode = onToggleAngleMode,
                onToggleScientific = onToggleScientific,
                onToggleDarkMode = onToggleDarkMode,
                onOpenVariables = { showVariablesSheet = true },
                onOpenFormulas = { showFormulasSheet = true },
                onOpenTape = { showTapeSheet = true },
                onOpenGraph = onOpenGraph,
                onOpenSettings = onOpenSettings
            )

            CalculatorDisplayPanel(
                state = state,
                onSelectionChanged = onSelectionChanged,
                onSelectOutputFormat = onSelectOutputFormat,
                onCopyResult = onCopyResult,
                onSendToConverter = onSendToConverter,
                onOpenGraph = onOpenGraph,
                onOpenQuickHistory = { showQuickHistorySheet = true },
                onOpenTape = { showTapeSheet = true },
                onOpenVariables = { showVariablesSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (isWideLayout) 0.30f else if (state.isScientificExpanded) 0.25f else 0.35f)
            )

            if (isWideLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.70f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MemoryUtilityRow(
                            hasMemory = state.hasMemory,
                            variableCount = state.variables.size,
                            onMemoryClear = onMemoryClear,
                            onMemoryRecall = onMemoryRecall,
                            onMemoryAdd = onMemoryAdd,
                            onMemorySubtract = onMemorySubtract,
                            onMemoryStore = onMemoryStore,
                            onAns = { onConstant("Ans") },
                            onOpenVariables = { showVariablesSheet = true }
                        )
                        ScientificKeypadPager(
                            isInverseMode = state.isInverseMode,
                            onToggleInverse = onToggleInverse,
                            onFunction = onFunction,
                            onConstant = onConstant,
                            onComma = onComma,
                            onOperator = onOperator,
                            onPostfix = onPostfix,
                            onParenthesis = onParenthesis,
                            onReciprocal = onReciprocal,
                            onOpenConstants = { showConstantsSheet = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    BasicKeypadGrid(
                        onDigit = onDigit,
                        onDecimal = onDecimal,
                        onOperator = onOperator,
                        onPostfix = onPostfix,
                        onToggleSign = onToggleSign,
                        onBackspace = onBackspace,
                        onClearAll = onClearAll,
                        onEquals = onEquals,
                        modifier = Modifier
                            .weight(0.54f)
                            .fillMaxHeight()
                    )
                }
            } else {
                AnimatedVisibility(
                    visible = state.isScientificExpanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MemoryUtilityRow(
                            hasMemory = state.hasMemory,
                            variableCount = state.variables.size,
                            onMemoryClear = onMemoryClear,
                            onMemoryRecall = onMemoryRecall,
                            onMemoryAdd = onMemoryAdd,
                            onMemorySubtract = onMemorySubtract,
                            onMemoryStore = onMemoryStore,
                            onAns = { onConstant("Ans") },
                            onOpenVariables = { showVariablesSheet = true }
                        )
                        ScientificKeypadPager(
                            isInverseMode = state.isInverseMode,
                            onToggleInverse = onToggleInverse,
                            onFunction = onFunction,
                            onConstant = onConstant,
                            onComma = onComma,
                            onOperator = onOperator,
                            onPostfix = onPostfix,
                            onParenthesis = onParenthesis,
                            onReciprocal = onReciprocal,
                            onOpenConstants = { showConstantsSheet = true },
                            modifier = Modifier.height(174.dp)
                        )
                    }
                }

                BasicKeypadGrid(
                    onDigit = onDigit,
                    onDecimal = onDecimal,
                    onOperator = onOperator,
                    onPostfix = onPostfix,
                    onToggleSign = onToggleSign,
                    onBackspace = onBackspace,
                    onClearAll = onClearAll,
                    onEquals = onEquals,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(if (state.isScientificExpanded) 0.48f else 0.65f)
                )
            }
        }
    }

    if (showConstantsSheet) {
        PhysicalConstantsSheet(
            onSelectConstant = { c ->
                onConstant(c.symbol)
                showConstantsSheet = false
            },
            onDismiss = { showConstantsSheet = false }
        )
    }

    if (showFormulasSheet) {
        FormulaSnippetsSheet(
            currentExpression = state.expression,
            formulas = state.customFormulas,
            onSaveFormula = onSaveFormula,
            onInsertFormula = { expr ->
                onInsertFormula(expr)
                showFormulasSheet = false
            },
            onDeleteFormula = onDeleteFormula,
            onDismiss = { showFormulasSheet = false }
        )
    }

    if (showQuickHistorySheet) {
        QuickHistoryDrawerSheet(
            entries = state.recentHistory,
            onInsertValue = { valDouble ->
                onInsertHistoryValue(valDouble)
                showQuickHistorySheet = false
            },
            onLoadExpression = { expr ->
                onLoadHistoryExpression(expr)
                showQuickHistorySheet = false
            },
            onCopyText = onCopyHistoryText,
            onDismiss = { showQuickHistorySheet = false }
        )
    }

    if (showTapeSheet) {
        CalculatorTapeSheet(
            entries = state.tapeEntries,
            grandTotal = state.tapeTotal,
            currentCalcValue = currentSendableNumericValue(),
            onAddLine = onAddTapeLine,
            onCycleOperator = onCycleTapeOperator,
            onUpdateLine = onUpdateTapeLine,
            onDeleteLine = onDeleteTapeLine,
            onClearTape = onClearTape,
            onUseTotalInCalc = { total -> onInsertHistoryValue(total) },
            onCopyTape = onCopyTape,
            onDismiss = { showTapeSheet = false }
        )
    }

    if (showVariablesSheet) {
        CalculatorVariablesSheet(
            variables = state.variables,
            currentCalcValue = currentSendableNumericValue(),
            onInsertVariable = { letter ->
                onInsertVariable(letter)
                showVariablesSheet = false
            },
            onStoreCurrentToVariable = { letter ->
                onStoreCurrentToVariable(letter)
            },
            onSetVariableExpr = onSetVariableExpr,
            onClearVariable = onClearVariable,
            onClearAllVariables = onClearAllVariables,
            onDismiss = { showVariablesSheet = false }
        )
    }
}

@Composable
private fun CalculatorHeaderBar(
    angleMode: AngleMode,
    isScientificExpanded: Boolean,
    isDarkMode: Boolean,
    formulaCount: Int,
    tapeCount: Int,
    variableCount: Int,
    showSciToggle: Boolean,
    onToggleAngleMode: () -> Unit,
    onToggleScientific: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenVariables: () -> Unit,
    onOpenFormulas: () -> Unit,
    onOpenTape: () -> Unit,
    onOpenGraph: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Functions,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(16.dp)
                )
            }
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = onToggleAngleMode,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("angle_mode_toggle"),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (angleMode == AngleMode.DEG) {
                            stringResource(R.string.mode_deg)
                        } else {
                            stringResource(R.string.mode_rad)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (showSciToggle) {
                Surface(
                    onClick = onToggleScientific,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sci_mode_toggle"),
                    shape = RoundedCornerShape(50),
                    color = if (isScientificExpanded) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isScientificExpanded) {
                                stringResource(R.string.mode_sci)
                            } else {
                                stringResource(R.string.mode_std)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                            color = if (isScientificExpanded) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("calc_more_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = stringResource(R.string.action_more_options),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.graph_title)) },
                        leadingIcon = {
                            Icon(Icons.Outlined.ShowChart, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenGraph()
                        },
                        modifier = Modifier.testTag("open_graph_button")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (tapeCount > 0) {
                                    "${stringResource(R.string.calc_tape_title)} ($tapeCount)"
                                } else {
                                    stringResource(R.string.calc_tape_title)
                                }
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.ReceiptLong, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenTape()
                        },
                        modifier = Modifier.testTag("calc_open_tape_button")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (variableCount > 0) {
                                    "${stringResource(R.string.vars_menu_title)} ($variableCount)"
                                } else {
                                    stringResource(R.string.vars_menu_title)
                                }
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Functions, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenVariables()
                        },
                        modifier = Modifier.testTag("open_variables_button")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (formulaCount > 0) {
                                    "${stringResource(R.string.formula_snippets_title)} ($formulaCount)"
                                } else {
                                    stringResource(R.string.formula_snippets_title)
                                }
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.Bookmarks, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenFormulas()
                        },
                        modifier = Modifier.testTag("open_formulas_button")
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (isDarkMode) stringResource(R.string.action_light_mode)
                                else stringResource(R.string.action_dark_mode)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleDarkMode()
                        },
                        modifier = Modifier.testTag("theme_toggle_button")
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.nav_settings)) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Settings, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenSettings()
                        },
                        modifier = Modifier.testTag("top_settings_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorDisplayPanel(
    state: CalculatorUiState,
    onSelectionChanged: (TextRange) -> Unit,
    onSelectOutputFormat: (OutputFormatMode) -> Unit,
    onCopyResult: () -> Unit,
    onSendToConverter: () -> Unit,
    onOpenGraph: () -> Unit,
    onOpenQuickHistory: () -> Unit,
    onOpenTape: () -> Unit,
    onOpenVariables: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current

    val displayLen = state.expression.length
    val dynamicFontSize = when {
        displayLen > 22 -> 24.sp
        displayLen > 15 -> 30.sp
        displayLen > 10 -> 38.sp
        else -> 44.sp
    }

    val defaultInk = MaterialTheme.colorScheme.onSurface
    val operatorInk = MaterialTheme.colorScheme.primary
    val scientificInk = MaterialTheme.colorScheme.secondary
    val hasXVariable = remember(state.expression, state.variables) {
        MathEvaluator.containsVariableX(state.expression, state.variables.keys)
    }
    val showNaturalExpr = state.naturalDisplayEnabled &&
        remember(state.expression) { NaturalMathParser.hasStructuredMath(state.expression) }
    val exprFontSize = if (showNaturalExpr) {
        minOf(dynamicFontSize.value, 22f).sp
    } else {
        dynamicFontSize
    }
    val hasSendableValue = state.previewResult.isNotEmpty() ||
        (state.expression.isNotEmpty() && !hasXVariable)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .pointerInput(Unit) {
                var draggedDown = 0f
                detectVerticalDragGestures(
                    onDragStart = { draggedDown = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        draggedDown += dragAmount
                        if (draggedDown > 48f) {
                            draggedDown = 0f
                            onOpenQuickHistory()
                        }
                    }
                )
            },
        shape = RoundedCornerShape(26.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, calcColors.displayBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(calcColors.displayGlowPrimary, Color.Transparent),
                            center = Offset(size.width * 0.92f, size.height * 0.15f),
                            radius = size.maxDimension * 0.65f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(calcColors.displayGlowSecondary, Color.Transparent),
                            center = Offset(size.width * 0.08f, size.height * 0.92f),
                            radius = size.maxDimension * 0.55f
                        )
                    )
                }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Status row: memory indicator, previous expression, Send-to-Converter, Copy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (state.hasMemory) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "${stringResource(R.string.label_memory_active)} ${MathEvaluator.formatDisplayNumber(state.memoryValue)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (state.tapeEntries.isNotEmpty()) {
                            Surface(
                                onClick = onOpenTape,
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("calc_tape_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ReceiptLong,
                                        contentDescription = stringResource(R.string.cd_open_tape),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = MathEvaluator.formatDisplayNumber(state.tapeTotal),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (state.variables.isNotEmpty()) {
                            Surface(
                                onClick = onOpenVariables,
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("calc_vars_chip")
                            ) {
                                Text(
                                    text = "A–Z (${state.variables.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    maxLines = 1
                                )
                            }
                        }
                        if (state.evaluatedExpression.isNotEmpty()) {
                            Text(
                                text = "${state.evaluatedExpression} =",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("evaluated_expression_text")
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (hasXVariable) {
                            Surface(
                                onClick = onOpenGraph,
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 34.dp)
                                    .testTag("display_plot_x_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ShowChart,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.action_plot_fx),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        } else if (hasSendableValue) {
                            Surface(
                                onClick = onSendToConverter,
                                shape = RoundedCornerShape(50),
                                color = calcColors.sciKeyContainer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 34.dp)
                                    .testTag("calc_send_to_converter_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.SwapHoriz,
                                        contentDescription = stringResource(R.string.cd_send_to_converter),
                                        tint = calcColors.sciKeyContent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.action_to_convert),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = calcColors.sciKeyContent
                                    )
                                }
                            }
                        }

                        Box {
                            var formatMenuOpen by remember { mutableStateOf(false) }
                            Surface(
                                onClick = { formatMenuOpen = true },
                                shape = RoundedCornerShape(50),
                                color = if (state.outputFormatMode == OutputFormatMode.STANDARD) {
                                    MaterialTheme.colorScheme.surfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("output_format_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = state.outputFormatMode.shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (state.outputFormatMode == OutputFormatMode.STANDARD) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onPrimary
                                        }
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = if (state.outputFormatMode == OutputFormatMode.STANDARD) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onPrimary
                                        },
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = formatMenuOpen,
                                onDismissRequest = { formatMenuOpen = false },
                                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                val fmtLabels = mapOf(
                                    OutputFormatMode.STANDARD to R.string.format_decimal,
                                    OutputFormatMode.FRACTION to R.string.format_fraction,
                                    OutputFormatMode.SCIENTIFIC to R.string.format_scientific
                                )
                                OutputFormatMode.entries.forEach { mode ->
                                    val selected = mode == state.outputFormatMode
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = stringResource(fmtLabels.getValue(mode)),
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        },
                                        trailingIcon = if (selected) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                        } else null,
                                        onClick = {
                                            formatMenuOpen = false
                                            onSelectOutputFormat(mode)
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onOpenQuickHistory,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("calc_quick_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = stringResource(R.string.cd_open_quick_history),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = onCopyResult,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("copy_result_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_result),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Natural 2D textbook display (when fractions, roots, or powers are present) + cursor expression line
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (showNaturalExpr) {
                        NaturalMathView(
                            expression = state.expression,
                            textColor = defaultInk,
                            operatorColor = operatorInk,
                            scientificColor = scientificInk,
                            baseFontSize = if (state.expression.length > 22) 15.sp else 19.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calculator_natural_display")
                        )
                    }

                    EditableCursorDisplay(
                        text = state.expression,
                        selection = state.selection,
                        onSelectionChange = onSelectionChanged,
                        textStyle = MaterialTheme.typography.displayLarge.copy(
                            fontSize = exprFontSize,
                            lineHeight = (exprFontSize.value + 6f).sp,
                            color = if (showNaturalExpr) defaultInk.copy(alpha = 0.72f) else defaultInk,
                            textAlign = TextAlign.End
                        ),
                        cursorColor = operatorInk,
                        placeholder = "0",
                        placeholderColor = defaultInk,
                        highlighter = { expr ->
                            buildHighlightedExpression(
                                expression = expr,
                                defaultColor = if (showNaturalExpr) defaultInk.copy(alpha = 0.72f) else defaultInk,
                                operatorColor = operatorInk,
                                scientificColor = scientificInk
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculator_display_expression")
                    )

                    val secondaryLineText = when {
                        hasXVariable -> stringResource(R.string.hint_tap_plot_fx)
                        state.errorMessage != null -> state.errorMessage
                        (!state.justEvaluated || state.outputFormatMode != OutputFormatMode.STANDARD) &&
                            state.previewResult.isNotEmpty() -> "= ${state.previewResult}"
                        else -> ""
                    }
                    val secondaryColor = when {
                        hasXVariable -> MaterialTheme.colorScheme.primary
                        state.errorMessage != null -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.secondary
                    }

                    val showNaturalFractionPreview = state.naturalDisplayEnabled &&
                        state.outputFormatMode == OutputFormatMode.FRACTION &&
                        !hasXVariable &&
                        state.errorMessage == null &&
                        state.previewResult.contains("/")

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                    ) {
                        if (showNaturalFractionPreview) {
                            val rawFrac = state.previewResult.substringBefore(" (").trim()
                            NaturalMathView(
                                expression = rawFrac,
                                textColor = secondaryColor,
                                operatorColor = operatorInk,
                                scientificColor = secondaryColor,
                                baseFontSize = 15.sp,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .testTag("calculator_natural_fraction_preview")
                            )
                        }
                        Text(
                            text = secondaryLineText,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = if (hasXVariable) 14.sp else 20.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = secondaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("calculator_live_preview")
                        )
                    }

                    // Subtle visual drag indicator for Quick-Swipe History Drawer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryUtilityRow(
    hasMemory: Boolean,
    variableCount: Int,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onMemoryStore: () -> Unit,
    onAns: () -> Unit,
    onOpenVariables: () -> Unit
) {
    val calcColors = LocalCalcColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val items = listOf(
            Triple("MC", hasMemory, onMemoryClear),
            Triple("MR", hasMemory, onMemoryRecall),
            Triple("M+", true, onMemoryAdd),
            Triple("M−", true, onMemorySubtract),
            Triple("MS", true, onMemoryStore),
            Triple("Ans", true, onAns),
            Triple(if (variableCount > 0) "Var·$variableCount" else "Var", true, onOpenVariables)
        )
        items.forEach { (label, enabled, action) ->
            Surface(
                onClick = action,
                enabled = enabled,
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 34.dp)
                    .testTag("mem_${label.lowercase().substringBefore('·')}"),
                shape = RoundedCornerShape(50),
                color = calcColors.memChipContainer,
                border = BorderStroke(1.dp, calcColors.subtleDivider)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (enabled) {
                            if (label == "Ans") MaterialTheme.colorScheme.secondary else calcColors.memChipContent
                        } else {
                            calcColors.memChipContent.copy(alpha = 0.35f)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScientificKeypadPager(
    isInverseMode: Boolean,
    onToggleInverse: () -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onComma: () -> Unit,
    onOperator: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onParenthesis: (String) -> Unit,
    onReciprocal: () -> Unit,
    onOpenConstants: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    val sciShape = RoundedCornerShape(50)
    val pagerState = rememberPagerState(pageCount = { 2 })

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("sci_keypad_pager")
        ) { page ->
            if (page == 0) {
                // Page 1: Core Scientific Functions
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CalcKeypadButton(
                            label = "2nd",
                            containerColor = if (isInverseMode) calcColors.sciKeyActiveContainer else calcColors.sciKeyContainer,
                            contentColor = if (isInverseMode) calcColors.sciKeyActiveContent else calcColors.sciKeyContent,
                            borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = if (isInverseMode) 0.7f else 0.2f),
                            onClick = onToggleInverse,
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_2nd",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = if (isInverseMode) "sin⁻¹" else "sin",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction(if (isInverseMode) "sin⁻¹(" else "sin(") },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_sin",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = if (isInverseMode) "cos⁻¹" else "cos",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction(if (isInverseMode) "cos⁻¹(" else "cos(") },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_cos",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = if (isInverseMode) "tan⁻¹" else "tan",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction(if (isInverseMode) "tan⁻¹(" else "tan(") },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_tan",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = if (isInverseMode) "eˣ" else "ln",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction(if (isInverseMode) "e^(" else "ln(") },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_ln",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CalcKeypadButton(
                            label = if (isInverseMode) "10ˣ" else "log",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction(if (isInverseMode) "10^(" else "log(") },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_log",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = if (isInverseMode) "∛" else "√",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction(if (isInverseMode) "∛(" else "√(") },
                            shape = sciShape,
                            fontSizeSp = 15f,
                            minHeight = 42.dp,
                            testTag = "key_sqrt",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = if (isInverseMode) "x³" else "x²",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onPostfix(if (isInverseMode) "^3" else "^2") },
                            shape = sciShape,
                            fontSizeSp = 14f,
                            minHeight = 42.dp,
                            testTag = "key_square",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "xʸ",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onOperator("^") },
                            shape = sciShape,
                            fontSizeSp = 14f,
                            minHeight = 42.dp,
                            testTag = "key_power",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "1/x",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = onReciprocal,
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_reciprocal",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CalcKeypadButton(
                            label = "π",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onConstant("π") },
                            shape = sciShape,
                            fontSizeSp = 16f,
                            minHeight = 42.dp,
                            testTag = "key_pi",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "e",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onConstant("e") },
                            shape = sciShape,
                            fontSizeSp = 15f,
                            minHeight = 42.dp,
                            testTag = "key_e",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = if (isInverseMode) "|x|" else "n!",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = {
                                if (isInverseMode) onFunction("abs(") else onPostfix("!")
                            },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_factorial",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "(",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onParenthesis("(") },
                            shape = sciShape,
                            fontSizeSp = 16f,
                            minHeight = 42.dp,
                            testTag = "key_lparen",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = ")",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onParenthesis(")") },
                            shape = sciShape,
                            fontSizeSp = 16f,
                            minHeight = 42.dp,
                            testTag = "key_rparen",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            } else {
                // Page 2: Hyperbolics, Combinatorics (nCr/nPr), Variable x, and Physical Constants
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CalcKeypadButton(
                            label = "sinh",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction("sinh(") },
                            shape = sciShape,
                            fontSizeSp = 12f,
                            minHeight = 42.dp,
                            testTag = "key_sinh",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "cosh",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction("cosh(") },
                            shape = sciShape,
                            fontSizeSp = 12f,
                            minHeight = 42.dp,
                            testTag = "key_cosh",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "tanh",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction("tanh(") },
                            shape = sciShape,
                            fontSizeSp = 12f,
                            minHeight = 42.dp,
                            testTag = "key_tanh",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "log₂",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction("log₂(") },
                            shape = sciShape,
                            fontSizeSp = 12f,
                            minHeight = 42.dp,
                            testTag = "key_log2",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "mod",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onOperator("mod") },
                            shape = sciShape,
                            fontSizeSp = 12f,
                            minHeight = 42.dp,
                            testTag = "key_mod",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CalcKeypadButton(
                            label = "nCr",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction("nCr(") },
                            shape = sciShape,
                            fontSizeSp = 12f,
                            minHeight = 42.dp,
                            testTag = "key_ncr",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "nPr",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction("nPr(") },
                            shape = sciShape,
                            fontSizeSp = 12f,
                            minHeight = 42.dp,
                            testTag = "key_npr",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = ",",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = onComma,
                            shape = sciShape,
                            fontSizeSp = 16f,
                            minHeight = 42.dp,
                            testTag = "key_comma",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "|x|",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onFunction("abs(") },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_abs",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "x",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            onClick = { onConstant("x") },
                            shape = sciShape,
                            fontSizeSp = 15f,
                            minHeight = 42.dp,
                            testTag = "key_var_x",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CalcKeypadButton(
                            label = "φ",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onConstant("φ") },
                            shape = sciShape,
                            fontSizeSp = 15f,
                            minHeight = 42.dp,
                            testTag = "key_phi",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "c₀",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onConstant("c₀") },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_c0",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "g₀",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onConstant("g₀") },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_g0",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "Nₐ",
                            containerColor = calcColors.sciKeyContainer,
                            contentColor = calcColors.sciKeyContent,
                            onClick = { onConstant("Nₐ") },
                            shape = sciShape,
                            fontSizeSp = 13f,
                            minHeight = 42.dp,
                            testTag = "key_na",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        CalcKeypadButton(
                            label = "Const…",
                            containerColor = calcColors.sciKeyActiveContainer,
                            contentColor = calcColors.sciKeyActiveContent,
                            onClick = onOpenConstants,
                            shape = sciShape,
                            fontSizeSp = 11f,
                            minHeight = 42.dp,
                            testTag = "key_constants_sheet",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        // Page indicator dots + hint
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(2) { idx ->
                val selected = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(5.dp)
                        .width(if (selected) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            }
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhysicalConstantsSheet(
    onSelectConstant: (PhysicalConstant) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.constants_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(PhysicalConstants.all, key = { it.symbol }) { item ->
                    Surface(
                        onClick = { onSelectConstant(item) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("constant_option_${item.symbol}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = item.symbol,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${item.category} • ${item.unit}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = MathEvaluator.formatDisplayNumber(item.numericValue),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormulaSnippetsSheet(
    currentExpression: String,
    formulas: List<CustomFormula>,
    onSaveFormula: (String, String) -> Unit,
    onInsertFormula: (String) -> Unit,
    onDeleteFormula: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameInput by remember { mutableStateOf("") }
    var exprInput by remember(currentExpression) { mutableStateOf(currentExpression) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.formula_snippets_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.formula_snippets_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(stringResource(R.string.formula_name_label)) },
                        placeholder = { Text(stringResource(R.string.formula_name_hint)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("formula_name_input")
                    )
                    OutlinedTextField(
                        value = exprInput,
                        onValueChange = { exprInput = it },
                        label = { Text(stringResource(R.string.formula_expr_label)) },
                        placeholder = { Text(stringResource(R.string.formula_expr_hint)) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("formula_expr_input")
                    )
                    val canSave = nameInput.isNotBlank() && exprInput.isNotBlank()
                    Button(
                        onClick = {
                            onSaveFormula(nameInput.trim(), exprInput.trim())
                            nameInput = ""
                        },
                        enabled = canSave,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("formula_save_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.formula_save_action))
                    }
                }
            }

            if (formulas.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.formula_empty_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.formula_empty_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(formulas, key = { it.id }) { formula ->
                        Surface(
                            onClick = { onInsertFormula(formula.expression) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("formula_item_${formula.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = formula.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formula.expression,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteFormula(formula.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("formula_delete_${formula.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_formula),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickHistoryDrawerSheet(
    entries: List<CalculationHistoryEntity>,
    onInsertValue: (Double) -> Unit,
    onLoadExpression: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.calc_quick_history_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.calc_quick_history_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (entries.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.calc_quick_history_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries, key = { it.id }) { item ->
                        Surface(
                            onClick = { onInsertValue(item.rawResult) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_history_item_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (item.note.isNotBlank()) {
                                        Text(
                                            text = item.note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = item.expression,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "= ${item.result}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        onClick = { onLoadExpression(item.expression) },
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("quick_history_load_${item.id}")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.calc_load_expr),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onCopyText(item.result) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("quick_history_copy_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = stringResource(R.string.cd_copy_item),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BasicKeypadGrid(
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    val keyShape = RoundedCornerShape(50)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: AC, ⌫, %, ÷
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalcKeypadButton(
                label = "AC",
                containerColor = calcColors.clearKeyContainer,
                contentColor = calcColors.clearKeyContent,
                onClick = onClearAll,
                shape = keyShape,
                fontSizeSp = 18f,
                testTag = "key_ac",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeypadButton(
                label = "DEL",
                containerColor = calcColors.opKeyContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = onBackspace,
                shape = keyShape,
                icon = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                testTag = "key_backspace",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeypadButton(
                label = "%",
                containerColor = calcColors.opKeyContainer,
                contentColor = calcColors.opKeyContent,
                onClick = { onPostfix("%") },
                shape = keyShape,
                fontSizeSp = 20f,
                testTag = "key_percent",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeypadButton(
                label = "÷",
                containerColor = calcColors.opKeyContainer,
                contentColor = calcColors.opKeyContent,
                onClick = { onOperator("÷") },
                shape = keyShape,
                fontSizeSp = 24f,
                testTag = "key_div",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("7", "8", "9").forEach { d ->
                CalcKeypadButton(
                    label = d,
                    containerColor = calcColors.numKeyContainer,
                    contentColor = calcColors.numKeyContent,
                    borderColor = calcColors.numKeyBorder,
                    onClick = { onDigit(d) },
                    shape = keyShape,
                    fontSizeSp = 22f,
                    testTag = "key_$d",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            CalcKeypadButton(
                label = "×",
                containerColor = calcColors.opKeyContainer,
                contentColor = calcColors.opKeyContent,
                onClick = { onOperator("×") },
                shape = keyShape,
                fontSizeSp = 24f,
                testTag = "key_mul",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Row 3: 4, 5, 6, −
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("4", "5", "6").forEach { d ->
                CalcKeypadButton(
                    label = d,
                    containerColor = calcColors.numKeyContainer,
                    contentColor = calcColors.numKeyContent,
                    borderColor = calcColors.numKeyBorder,
                    onClick = { onDigit(d) },
                    shape = keyShape,
                    fontSizeSp = 22f,
                    testTag = "key_$d",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            CalcKeypadButton(
                label = "−",
                containerColor = calcColors.opKeyContainer,
                contentColor = calcColors.opKeyContent,
                onClick = { onOperator("−") },
                shape = keyShape,
                fontSizeSp = 24f,
                testTag = "key_sub",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("1", "2", "3").forEach { d ->
                CalcKeypadButton(
                    label = d,
                    containerColor = calcColors.numKeyContainer,
                    contentColor = calcColors.numKeyContent,
                    borderColor = calcColors.numKeyBorder,
                    onClick = { onDigit(d) },
                    shape = keyShape,
                    fontSizeSp = 22f,
                    testTag = "key_$d",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            CalcKeypadButton(
                label = "+",
                containerColor = calcColors.opKeyContainer,
                contentColor = calcColors.opKeyContent,
                onClick = { onOperator("+") },
                shape = keyShape,
                fontSizeSp = 24f,
                testTag = "key_add",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Row 5: ±, 0, ., =
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalcKeypadButton(
                label = "±",
                containerColor = calcColors.numKeyContainer,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                borderColor = calcColors.numKeyBorder,
                onClick = onToggleSign,
                shape = keyShape,
                fontSizeSp = 20f,
                testTag = "key_sign",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeypadButton(
                label = "0",
                containerColor = calcColors.numKeyContainer,
                contentColor = calcColors.numKeyContent,
                borderColor = calcColors.numKeyBorder,
                onClick = { onDigit("0") },
                shape = keyShape,
                fontSizeSp = 22f,
                testTag = "key_0",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeypadButton(
                label = ".",
                containerColor = calcColors.numKeyContainer,
                contentColor = calcColors.numKeyContent,
                borderColor = calcColors.numKeyBorder,
                onClick = onDecimal,
                shape = keyShape,
                fontSizeSp = 24f,
                testTag = "key_dot",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeypadButton(
                label = "=",
                containerColor = calcColors.equalsKeyContainer,
                contentColor = calcColors.equalsKeyContent,
                onClick = onEquals,
                shape = keyShape,
                fontSizeSp = 26f,
                fontWeight = FontWeight.Bold,
                testTag = "key_equals",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

private fun buildHighlightedExpression(
    expression: String,
    defaultColor: Color,
    operatorColor: Color,
    scientificColor: Color
): AnnotatedString = buildAnnotatedString {
    val operators = setOf('+', '−', '-', '×', '÷', '^', '%', ',')
    val sciChars = setOf('π', 'φ', '√', '∛', '!', '(', ')')
    var i = 0
    while (i < expression.length) {
        val c = expression[i]
        when {
            c in operators -> {
                withStyle(SpanStyle(color = operatorColor)) { append(c) }
                i++
            }
            c in sciChars -> {
                withStyle(SpanStyle(color = scientificColor)) { append(c) }
                i++
            }
            i + 1 < expression.length && PhysicalConstants.bySymbol.containsKey(expression.substring(i, i + 2)) -> {
                withStyle(SpanStyle(color = scientificColor)) { append(expression.substring(i, i + 2)) }
                i += 2
            }
            c.isLetter() -> {
                val start = i
                while (i < expression.length && (expression[i].isLetter() || expression[i] == '⁻' || expression[i] == '¹' || expression[i] == '₂')) {
                    i++
                }
                val token = expression.substring(start, i)
                val color = when {
                    token == "E" -> defaultColor
                    token.equals("x", ignoreCase = true) -> operatorColor
                    else -> scientificColor
                }
                withStyle(SpanStyle(color = color)) { append(token) }
            }
            else -> {
                withStyle(SpanStyle(color = defaultColor)) { append(c) }
                i++
            }
        }
    }
}
