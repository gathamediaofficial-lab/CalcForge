package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ChangeHistory
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AngleMode
import com.example.domain.BitWidth
import com.example.domain.BitwiseOp
import com.example.domain.CalculusMode
import com.example.domain.ComplexInputFormat
import com.example.domain.ComplexMatrixMode
import com.example.domain.ComplexOp
import com.example.domain.GeometryMode
import com.example.domain.LinearSystemStatus
import com.example.domain.MathEvaluator
import com.example.domain.MatrixOperation
import com.example.domain.MatrixSize
import com.example.domain.NumberBase
import com.example.domain.QuadraticNature
import com.example.domain.Shape2DType
import com.example.domain.Solid3DType
import com.example.domain.SummaryCardBuilders
import com.example.domain.SummaryCardSpec
import com.example.domain.TriangleSolveCase
import com.example.ui.components.MinimalDropdownOption
import com.example.ui.components.MinimalDropdownSelector
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.LinearSystemSize
import com.example.ui.viewmodel.SolverSubTab
import com.example.ui.viewmodel.SolverUiState

@Composable
fun SolverScreen(
    state: SolverUiState,
    angleMode: AngleMode,
    onToggleAngleMode: () -> Unit,
    onSelectTab: (SolverSubTab) -> Unit,
    onQuadAChanged: (String) -> Unit,
    onQuadBChanged: (String) -> Unit,
    onQuadCChanged: (String) -> Unit,
    onSelectSystemSize: (LinearSystemSize) -> Unit,
    onMatrixCellChanged: (Int, Int, String) -> Unit,
    onStatsXChanged: (String) -> Unit,
    onStatsYChanged: (String) -> Unit,
    onToggleRegression: (Boolean) -> Unit,
    onPlotExpression: (String) -> Unit,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    onProgSelectBase: (NumberBase) -> Unit,
    onProgSelectBitWidth: (BitWidth) -> Unit,
    onProgToggleBitPanel: () -> Unit,
    onProgDigit: (String) -> Unit,
    onProgOperator: (BitwiseOp) -> Unit,
    onProgNot: () -> Unit,
    onProgToggleSign: () -> Unit,
    onProgBackspace: () -> Unit,
    onProgClear: () -> Unit,
    onProgEquals: () -> Unit,
    onProgToggleBit: (Int) -> Unit,
    onSelectGeometryMode: (GeometryMode) -> Unit,
    onSelectTriangleCase: (TriangleSolveCase) -> Unit,
    onSelectShape2D: (Shape2DType) -> Unit,
    onSelectSolid3D: (Solid3DType) -> Unit,
    onGeoParam1Changed: (String) -> Unit,
    onGeoParam2Changed: (String) -> Unit,
    onGeoParam3Changed: (String) -> Unit,
    onSelectCalculusMode: (CalculusMode) -> Unit,
    onCalculusExprChanged: (String) -> Unit,
    onInsertCalculusToken: (String) -> Unit,
    onCalculusIntervalMinChanged: (String) -> Unit,
    onCalculusIntervalMaxChanged: (String) -> Unit,
    onCalculusInitialGuessChanged: (String) -> Unit,
    onCalculusPointXChanged: (String) -> Unit,
    onCalculusIntegralAChanged: (String) -> Unit,
    onCalculusIntegralBChanged: (String) -> Unit,
    onSelectComplexMatrixMode: (ComplexMatrixMode) -> Unit,
    onSelectComplexInputFormat: (ComplexInputFormat) -> Unit,
    onSelectComplexOp: (ComplexOp) -> Unit,
    onZ1AChanged: (String) -> Unit,
    onZ1BChanged: (String) -> Unit,
    onZ2AChanged: (String) -> Unit,
    onZ2BChanged: (String) -> Unit,
    onComplexPowChanged: (String) -> Unit,
    onSelectMatrixSize: (MatrixSize) -> Unit,
    onSelectMatrixOp: (MatrixOperation) -> Unit,
    onMatACellChanged: (Int, Int, String) -> Unit,
    onMatBCellChanged: (Int, Int, String) -> Unit,
    onSetMatrixIdentity: (Boolean) -> Unit,
    onClearMatrix: (Boolean) -> Unit,
    onSwapMatrices: () -> Unit,
    onShareSummary: (SummaryCardSpec) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimal header row with inline mode dropdown + settings
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabLabel = when (state.activeTab) {
                SolverSubTab.QUADRATIC -> stringResource(R.string.solver_tab_quadratic_full)
                SolverSubTab.CALCULUS -> stringResource(R.string.solver_tab_calculus_full)
                SolverSubTab.LINEAR_SYSTEM -> stringResource(R.string.solver_tab_systems_full)
                SolverSubTab.COMPLEX_MATRIX -> stringResource(R.string.solver_tab_complex_matrix_full)
                SolverSubTab.STATISTICS -> stringResource(R.string.solver_tab_stats_full)
                SolverSubTab.PROGRAMMER -> stringResource(R.string.solver_tab_programmer_full)
                SolverSubTab.GEOMETRY -> stringResource(R.string.solver_tab_geometry_full)
            }
            val tabIcon = when (state.activeTab) {
                SolverSubTab.QUADRATIC -> Icons.Outlined.Functions
                SolverSubTab.CALCULUS -> Icons.Outlined.Timeline
                SolverSubTab.LINEAR_SYSTEM -> Icons.Outlined.GridOn
                SolverSubTab.COMPLEX_MATRIX -> Icons.Outlined.Calculate
                SolverSubTab.STATISTICS -> Icons.Outlined.BarChart
                SolverSubTab.PROGRAMMER -> Icons.Outlined.Memory
                SolverSubTab.GEOMETRY -> Icons.Outlined.ChangeHistory
            }
            MinimalDropdownSelector(
                selectedLabel = tabLabel,
                leadingIcon = tabIcon,
                prefix = stringResource(R.string.nav_solver),
                selectedValue = state.activeTab,
                options = listOf(
                    MinimalDropdownOption(
                        SolverSubTab.QUADRATIC,
                        stringResource(R.string.solver_tab_quadratic_full),
                        Icons.Outlined.Functions
                    ),
                    MinimalDropdownOption(
                        SolverSubTab.CALCULUS,
                        stringResource(R.string.solver_tab_calculus_full),
                        Icons.Outlined.Timeline
                    ),
                    MinimalDropdownOption(
                        SolverSubTab.LINEAR_SYSTEM,
                        stringResource(R.string.solver_tab_systems_full),
                        Icons.Outlined.GridOn
                    ),
                    MinimalDropdownOption(
                        SolverSubTab.COMPLEX_MATRIX,
                        stringResource(R.string.solver_tab_complex_matrix_full),
                        Icons.Outlined.Calculate
                    ),
                    MinimalDropdownOption(
                        SolverSubTab.STATISTICS,
                        stringResource(R.string.solver_tab_stats_full),
                        Icons.Outlined.BarChart
                    ),
                    MinimalDropdownOption(
                        SolverSubTab.PROGRAMMER,
                        stringResource(R.string.solver_tab_programmer_full),
                        Icons.Outlined.Memory
                    ),
                    MinimalDropdownOption(
                        SolverSubTab.GEOMETRY,
                        stringResource(R.string.solver_tab_geometry_full),
                        Icons.Outlined.ChangeHistory
                    )
                ),
                onSelect = onSelectTab,
                testTag = "solver_mode_dropdown",
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("solver_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.nav_settings),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (state.activeTab) {
            SolverSubTab.QUADRATIC -> QuadraticSolverContent(
                state = state,
                onQuadAChanged = onQuadAChanged,
                onQuadBChanged = onQuadBChanged,
                onQuadCChanged = onQuadCChanged,
                onPlotExpression = onPlotExpression,
                onCopyValue = onCopyValue,
                onSendToCalculator = onSendToCalculator,
                onShareSummary = onShareSummary,
                modifier = Modifier.weight(1f)
            )

            SolverSubTab.CALCULUS -> CalculusSolverContent(
                state = state,
                angleMode = angleMode,
                onToggleAngleMode = onToggleAngleMode,
                onSelectMode = onSelectCalculusMode,
                onExprChanged = onCalculusExprChanged,
                onInsertToken = onInsertCalculusToken,
                onIntervalMinChanged = onCalculusIntervalMinChanged,
                onIntervalMaxChanged = onCalculusIntervalMaxChanged,
                onInitialGuessChanged = onCalculusInitialGuessChanged,
                onPointXChanged = onCalculusPointXChanged,
                onIntegralAChanged = onCalculusIntegralAChanged,
                onIntegralBChanged = onCalculusIntegralBChanged,
                onPlotExpression = onPlotExpression,
                onCopyValue = onCopyValue,
                onSendToCalculator = onSendToCalculator,
                onShareSummary = onShareSummary,
                modifier = Modifier.weight(1f)
            )

            SolverSubTab.LINEAR_SYSTEM -> LinearSystemSolverContent(
                state = state,
                onSelectSystemSize = onSelectSystemSize,
                onMatrixCellChanged = onMatrixCellChanged,
                onCopyValue = onCopyValue,
                onSendToCalculator = onSendToCalculator,
                onShareSummary = onShareSummary,
                modifier = Modifier.weight(1f)
            )

            SolverSubTab.COMPLEX_MATRIX -> ComplexMatrixContent(
                state = state,
                angleMode = angleMode,
                onToggleAngleMode = onToggleAngleMode,
                onSelectMode = onSelectComplexMatrixMode,
                onSelectComplexFormat = onSelectComplexInputFormat,
                onSelectComplexOp = onSelectComplexOp,
                onZ1AChanged = onZ1AChanged,
                onZ1BChanged = onZ1BChanged,
                onZ2AChanged = onZ2AChanged,
                onZ2BChanged = onZ2BChanged,
                onComplexPowChanged = onComplexPowChanged,
                onSelectMatrixSize = onSelectMatrixSize,
                onSelectMatrixOp = onSelectMatrixOp,
                onMatACellChanged = onMatACellChanged,
                onMatBCellChanged = onMatBCellChanged,
                onSetMatrixIdentity = onSetMatrixIdentity,
                onClearMatrix = onClearMatrix,
                onSwapMatrices = onSwapMatrices,
                onCopyValue = onCopyValue,
                onSendToCalculator = onSendToCalculator,
                onShareSummary = onShareSummary,
                modifier = Modifier.weight(1f)
            )

            SolverSubTab.STATISTICS -> StatisticsSolverContent(
                state = state,
                onStatsXChanged = onStatsXChanged,
                onStatsYChanged = onStatsYChanged,
                onToggleRegression = onToggleRegression,
                onPlotExpression = onPlotExpression,
                onCopyValue = onCopyValue,
                onSendToCalculator = onSendToCalculator,
                onShareSummary = onShareSummary,
                modifier = Modifier.weight(1f)
            )

            SolverSubTab.PROGRAMMER -> ProgrammerSolverContent(
                state = state,
                onSelectBase = onProgSelectBase,
                onSelectBitWidth = onProgSelectBitWidth,
                onToggleBitPanel = onProgToggleBitPanel,
                onDigit = onProgDigit,
                onOperator = onProgOperator,
                onNot = onProgNot,
                onToggleSign = onProgToggleSign,
                onBackspace = onProgBackspace,
                onClear = onProgClear,
                onEquals = onProgEquals,
                onToggleBit = onProgToggleBit,
                onCopyValue = onCopyValue,
                onSendToCalculator = onSendToCalculator,
                modifier = Modifier.weight(1f)
            )

            SolverSubTab.GEOMETRY -> GeometrySolverContent(
                state = state,
                angleMode = angleMode,
                onToggleAngleMode = onToggleAngleMode,
                onSelectGeometryMode = onSelectGeometryMode,
                onSelectTriangleCase = onSelectTriangleCase,
                onSelectShape2D = onSelectShape2D,
                onSelectSolid3D = onSelectSolid3D,
                onGeoParam1Changed = onGeoParam1Changed,
                onGeoParam2Changed = onGeoParam2Changed,
                onGeoParam3Changed = onGeoParam3Changed,
                onCopyValue = onCopyValue,
                onSendToCalculator = onSendToCalculator,
                onShareSummary = onShareSummary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuadraticSolverContent(
    state: SolverUiState,
    onQuadAChanged: (String) -> Unit,
    onQuadBChanged: (String) -> Unit,
    onQuadCChanged: (String) -> Unit,
    onPlotExpression: (String) -> Unit,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    onShareSummary: (SummaryCardSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = calcColors.displayBackground,
                border = BorderStroke(1.dp, calcColors.displayBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${state.quadAText.ifEmpty { "a" }}x² + (${state.quadBText.ifEmpty { "b" }})x + (${state.quadCText.ifEmpty { "c" }}) = 0",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = state.quadAText,
                            onValueChange = onQuadAChanged,
                            label = { Text("a (x²)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quad_a_input")
                        )
                        OutlinedTextField(
                            value = state.quadBText,
                            onValueChange = onQuadBChanged,
                            label = { Text("b (x)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quad_b_input")
                        )
                        OutlinedTextField(
                            value = state.quadCText,
                            onValueChange = onQuadCChanged,
                            label = { Text("c") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quad_c_input")
                        )
                    }
                }
            }
        }

        state.quadraticResult?.let { qr ->
            item {
                val natureText = when (qr.nature) {
                    QuadraticNature.TWO_REAL -> stringResource(R.string.solver_nature_two_real)
                    QuadraticNature.ONE_REPEATED -> stringResource(R.string.solver_nature_one_real)
                    QuadraticNature.TWO_COMPLEX -> stringResource(R.string.solver_nature_complex)
                    QuadraticNature.LINEAR_DEGENERATE -> stringResource(R.string.solver_nature_linear)
                    QuadraticNature.NO_SOLUTION -> stringResource(R.string.solver_no_solution)
                    QuadraticNature.IDENTITY -> stringResource(R.string.solver_infinite_solutions)
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = calcColors.displayBackground,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quadratic_result_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = natureText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        onShareSummary(
                                            SummaryCardBuilders.fromQuadratic(
                                                state.quadAText.ifEmpty { "0" },
                                                state.quadBText.ifEmpty { "0" },
                                                state.quadCText.ifEmpty { "0" },
                                                qr
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("quad_share_card_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = stringResource(R.string.share_summary_card),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        val a = state.quadAText.toDoubleOrNull() ?: 1.0
                                        val b = state.quadBText.toDoubleOrNull() ?: 0.0
                                        val c = state.quadCText.toDoubleOrNull() ?: 0.0
                                        val bPart = if (b >= 0) "+${b}×x" else "−${-b}×x"
                                        val cPart = if (c >= 0) "+$c" else "−${-c}"
                                        onPlotExpression("${a}×x^2$bPart$cPart")
                                    },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ShowChart,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = stringResource(R.string.action_plot))
                                }
                            }
                        }

                        SolverRootRow(
                            label = if (qr.root2Text == null) "x" else "x₁",
                            valueText = qr.root1Text,
                            numericValue = qr.realRoot1,
                            onCopy = { onCopyValue(qr.root1Text) },
                            onSend = qr.realRoot1?.let { v -> { onSendToCalculator(v) } }
                        )

                        if (qr.root2Text != null) {
                            SolverRootRow(
                                label = "x₂",
                                valueText = qr.root2Text,
                                numericValue = qr.realRoot2,
                                onCopy = { onCopyValue(qr.root2Text) },
                                onSend = qr.realRoot2?.let { v -> { onSendToCalculator(v) } }
                            )
                        }

                        HorizontalDivider(color = calcColors.subtleDivider)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SolverMetaBox(
                                title = "Discriminant (Δ)",
                                value = MathEvaluator.formatDisplayNumber(qr.discriminant),
                                modifier = Modifier.weight(1f)
                            )
                            if (qr.vertexX != null && qr.vertexY != null) {
                                SolverMetaBox(
                                    title = "Vertex (h, k)",
                                    value = "(${MathEvaluator.formatDisplayNumber(qr.vertexX)}, ${MathEvaluator.formatDisplayNumber(qr.vertexY)})",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinearSystemSolverContent(
    state: SolverUiState,
    onSelectSystemSize: (LinearSystemSize) -> Unit,
    onMatrixCellChanged: (Int, Int, String) -> Unit,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    onShareSummary: (SummaryCardSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    val dim = state.systemSize.dim
    val varNames = if (dim == 2) listOf("x", "y") else listOf("x", "y", "z")

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MinimalDropdownSelector(
                selectedLabel = if (state.systemSize == LinearSystemSize.TWO_BY_TWO) {
                    stringResource(R.string.solver_2x2)
                } else {
                    stringResource(R.string.solver_3x3)
                },
                leadingIcon = Icons.Outlined.GridOn,
                prefix = stringResource(R.string.solver_size_prefix),
                selectedValue = state.systemSize,
                options = listOf(
                    MinimalDropdownOption(LinearSystemSize.TWO_BY_TWO, stringResource(R.string.solver_2x2)),
                    MinimalDropdownOption(LinearSystemSize.THREE_BY_THREE, stringResource(R.string.solver_3x3))
                ),
                onSelect = onSelectSystemSize,
                testTag = "system_size_dropdown",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = calcColors.displayBackground,
                border = BorderStroke(1.dp, calcColors.displayBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.solver_matrix_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    for (r in 0 until dim) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (c in 0 until dim) {
                                OutlinedTextField(
                                    value = state.matrixCells[r][c],
                                    onValueChange = { onMatrixCellChanged(r, c, it) },
                                    label = { Text("${varNames[c]}${r + 1}") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("matrix_${r}_${c}")
                                )
                            }
                            Text(
                                text = "=",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = state.matrixCells[r][3],
                                onValueChange = { onMatrixCellChanged(r, 3, it) },
                                label = { Text("c${r + 1}") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("matrix_${r}_rhs")
                            )
                        }
                    }
                }
            }
        }

        state.linearSystemResult?.let { sys ->
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = calcColors.displayBackground,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("linear_system_result_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val statusText = when (sys.status) {
                            LinearSystemStatus.UNIQUE -> stringResource(R.string.solver_unique_solution)
                            LinearSystemStatus.NO_SOLUTION -> stringResource(R.string.solver_no_solution)
                            LinearSystemStatus.INFINITE_SOLUTIONS -> stringResource(R.string.solver_infinite_solutions)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "det = ${MathEvaluator.formatDisplayNumber(sys.determinant)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                IconButton(
                                    onClick = { onShareSummary(SummaryCardBuilders.fromLinearSystem(dim, sys)) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("linear_share_card_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = stringResource(R.string.share_summary_card),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        if (sys.status == LinearSystemStatus.UNIQUE) {
                            sys.solutions.forEachIndexed { idx, value ->
                                val formatted = MathEvaluator.formatDisplayNumber(value)
                                SolverRootRow(
                                    label = varNames[idx],
                                    valueText = formatted,
                                    numericValue = value,
                                    onCopy = { onCopyValue(formatted) },
                                    onSend = { onSendToCalculator(value) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticsSolverContent(
    state: SolverUiState,
    onStatsXChanged: (String) -> Unit,
    onStatsYChanged: (String) -> Unit,
    onToggleRegression: (Boolean) -> Unit,
    onPlotExpression: (String) -> Unit,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    onShareSummary: (SummaryCardSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = calcColors.displayBackground,
                border = BorderStroke(1.dp, calcColors.displayBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = state.statsXText,
                        onValueChange = onStatsXChanged,
                        label = {
                            Text(
                                if (state.enableRegression) stringResource(R.string.stats_x_label)
                                else stringResource(R.string.stats_data_label)
                            )
                        },
                        placeholder = { Text(stringResource(R.string.stats_data_hint)) },
                        minLines = 2,
                        maxLines = 4,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stats_x_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.stats_regression_toggle),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.stats_regression_sub),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.enableRegression,
                            onCheckedChange = onToggleRegression,
                            modifier = Modifier.testTag("stats_regression_switch")
                        )
                    }

                    if (state.enableRegression) {
                        OutlinedTextField(
                            value = state.statsYText,
                            onValueChange = onStatsYChanged,
                            label = { Text(stringResource(R.string.stats_y_label)) },
                            placeholder = { Text(stringResource(R.string.stats_data_hint)) },
                            minLines = 2,
                            maxLines = 4,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("stats_y_input")
                        )
                    }
                }
            }
        }

        state.statsResult?.let { st ->
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = calcColors.displayBackground,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stats_result_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Mean & Median headline
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "MEAN (x̄) • n = ${st.count}",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = MathEvaluator.formatDisplayNumber(st.mean),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { onSendToCalculator(st.mean) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Calculate,
                                        contentDescription = stringResource(R.string.cd_send_to_calc),
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                IconButton(
                                    onClick = { onCopyValue(MathEvaluator.formatDisplayNumber(st.mean)) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_copy_result),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onShareSummary(SummaryCardBuilders.fromStatistics(st)) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("stats_share_card_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = stringResource(R.string.share_summary_card),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SolverMetaBox(
                                title = "Median",
                                value = MathEvaluator.formatDisplayNumber(st.median),
                                modifier = Modifier.weight(1f)
                            )
                            SolverMetaBox(
                                title = "Sum (Σx)",
                                value = MathEvaluator.formatDisplayNumber(st.sum),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SolverMetaBox(
                                title = "Sample σ (s)",
                                value = st.sampleStdDev?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—",
                                modifier = Modifier.weight(1f)
                            )
                            SolverMetaBox(
                                title = "Pop σ",
                                value = MathEvaluator.formatDisplayNumber(st.populationStdDev),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SolverMetaBox(
                                title = "Min / Max",
                                value = "${MathEvaluator.formatDisplayNumber(st.min)} / ${MathEvaluator.formatDisplayNumber(st.max)}",
                                modifier = Modifier.weight(1f)
                            )
                            SolverMetaBox(
                                title = "Q1 / Q3 (IQR)",
                                value = "${MathEvaluator.formatDisplayNumber(st.q1)} / ${MathEvaluator.formatDisplayNumber(st.q3)} (${MathEvaluator.formatDisplayNumber(st.iqr)})",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        SolverMetaBox(
                            title = "Mode(s)",
                            value = if (st.modes.isEmpty()) {
                                "None (all unique)"
                            } else {
                                st.modes.joinToString(", ") { MathEvaluator.formatDisplayNumber(it) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            st.regression?.let { reg ->
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = calcColors.displayBackground,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stats_regression_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.stats_linear_fit).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "y = ${reg.equationText}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onPlotExpression(reg.equationText) },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ShowChart,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = stringResource(R.string.action_plot))
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SolverMetaBox(
                                    title = "Correlation (r)",
                                    value = MathEvaluator.formatDisplayNumber(reg.correlationR),
                                    modifier = Modifier.weight(1f)
                                )
                                SolverMetaBox(
                                    title = "Fit (R²)",
                                    value = MathEvaluator.formatDisplayNumber(reg.rSquared),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SolverRootRow(
    label: String,
    valueText: String,
    numericValue: Double?,
    onCopy: () -> Unit,
    onSend: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "$label =",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = valueText,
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
                if (onSend != null && numericValue != null) {
                    IconButton(onClick = onSend, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = stringResource(R.string.cd_send_to_calc),
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(onClick = onCopy, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_result),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun SolverMetaBox(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
