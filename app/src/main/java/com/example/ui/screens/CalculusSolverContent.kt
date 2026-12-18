package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AreaChart
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AngleMode
import com.example.domain.CalculusMode
import com.example.domain.MathEvaluator
import com.example.domain.SummaryCardBuilders
import com.example.domain.SummaryCardSpec
import com.example.ui.components.MinimalDropdownOption
import com.example.ui.components.MinimalDropdownSelector
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.SolverUiState

@Composable
fun CalculusSolverContent(
    state: SolverUiState,
    angleMode: AngleMode,
    onToggleAngleMode: () -> Unit,
    onSelectMode: (CalculusMode) -> Unit,
    onExprChanged: (String) -> Unit,
    onInsertToken: (String) -> Unit,
    onIntervalMinChanged: (String) -> Unit,
    onIntervalMaxChanged: (String) -> Unit,
    onInitialGuessChanged: (String) -> Unit,
    onPointXChanged: (String) -> Unit,
    onIntegralAChanged: (String) -> Unit,
    onIntegralBChanged: (String) -> Unit,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val modeLabel = when (state.calculusMode) {
                    CalculusMode.EQUATION_ROOTS -> stringResource(R.string.calculus_mode_roots)
                    CalculusMode.DERIVATIVE -> stringResource(R.string.calculus_mode_derivative)
                    CalculusMode.INTEGRAL -> stringResource(R.string.calculus_mode_integral)
                }
                val modeIcon = when (state.calculusMode) {
                    CalculusMode.EQUATION_ROOTS -> Icons.Outlined.Functions
                    CalculusMode.DERIVATIVE -> Icons.Outlined.Timeline
                    CalculusMode.INTEGRAL -> Icons.Outlined.AreaChart
                }
                MinimalDropdownSelector(
                    selectedLabel = modeLabel,
                    leadingIcon = modeIcon,
                    prefix = stringResource(R.string.calculus_mode_prefix),
                    selectedValue = state.calculusMode,
                    options = listOf(
                        MinimalDropdownOption(
                            CalculusMode.EQUATION_ROOTS,
                            stringResource(R.string.calculus_mode_roots),
                            Icons.Outlined.Functions
                        ),
                        MinimalDropdownOption(
                            CalculusMode.DERIVATIVE,
                            stringResource(R.string.calculus_mode_derivative),
                            Icons.Outlined.Timeline
                        ),
                        MinimalDropdownOption(
                            CalculusMode.INTEGRAL,
                            stringResource(R.string.calculus_mode_integral),
                            Icons.Outlined.AreaChart
                        )
                    ),
                    onSelect = onSelectMode,
                    testTag = "calculus_mode_dropdown",
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    onClick = onToggleAngleMode,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .testTag("calculus_angle_pill")
                ) {
                    Text(
                        text = if (angleMode == AngleMode.DEG) "DEG" else "RAD",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }
        }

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
                    val exprLabel = if (state.calculusMode == CalculusMode.EQUATION_ROOTS) {
                        stringResource(R.string.calculus_equation_label)
                    } else {
                        stringResource(R.string.calculus_function_label)
                    }
                    OutlinedTextField(
                        value = state.calcExprText,
                        onValueChange = onExprChanged,
                        label = { Text(exprLabel) },
                        placeholder = {
                            Text(
                                if (state.calculusMode == CalculusMode.EQUATION_ROOTS) {
                                    "x^3 - 2x = 5"
                                } else {
                                    "x^2 * cos(x)"
                                }
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculus_expr_input")
                    )

                    // Quick math token insertion bar
                    val tokens = if (state.calculusMode == CalculusMode.EQUATION_ROOTS) {
                        listOf("x", "^2", "^", "=", "sin(", "cos(", "ln(", "√(", "π")
                    } else {
                        listOf("x", "^2", "^", "sin(", "cos(", "tan(", "ln(", "√(", "π")
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tokens.forEach { tok ->
                            Surface(
                                onClick = { onInsertToken(tok) },
                                shape = RoundedCornerShape(50),
                                color = calcColors.sciKeyContainer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = tok,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = calcColors.sciKeyContent,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    when (state.calculusMode) {
                        CalculusMode.EQUATION_ROOTS -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.calcIntervalMinText,
                                    onValueChange = onIntervalMinChanged,
                                    label = { Text(stringResource(R.string.calculus_min_x)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("calculus_xmin_input")
                                )
                                OutlinedTextField(
                                    value = state.calcIntervalMaxText,
                                    onValueChange = onIntervalMaxChanged,
                                    label = { Text(stringResource(R.string.calculus_max_x)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("calculus_xmax_input")
                                )
                                OutlinedTextField(
                                    value = state.calcInitialGuessText,
                                    onValueChange = onInitialGuessChanged,
                                    label = { Text(stringResource(R.string.calculus_guess_x)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("calculus_guess_input")
                                )
                            }
                        }

                        CalculusMode.DERIVATIVE -> {
                            OutlinedTextField(
                                value = state.calcPointXText,
                                onValueChange = onPointXChanged,
                                label = { Text(stringResource(R.string.calculus_eval_point_x)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calculus_point_x_input")
                            )
                        }

                        CalculusMode.INTEGRAL -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.calcIntegralAText,
                                    onValueChange = onIntegralAChanged,
                                    label = { Text(stringResource(R.string.calculus_lower_a)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("calculus_bound_a_input")
                                )
                                OutlinedTextField(
                                    value = state.calcIntegralBText,
                                    onValueChange = onIntegralBChanged,
                                    label = { Text(stringResource(R.string.calculus_upper_b)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("calculus_bound_b_input")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Results Section
        when (state.calculusMode) {
            CalculusMode.EQUATION_ROOTS -> {
                val res = state.equationSolveResult
                if (res != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = calcColors.displayBackground,
                            border = BorderStroke(
                                1.2.dp,
                                if (res.isSyntaxValid) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calculus_roots_result_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (res.roots.isEmpty()) {
                                            stringResource(R.string.calculus_roots_none).uppercase()
                                        } else {
                                            stringResource(R.string.calculus_roots_found, res.roots.size).uppercase()
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (res.isSyntaxValid && res.normalizedExpression.isNotEmpty()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onShareSummary(SummaryCardBuilders.fromEquationRoots(res)) },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("calculus_roots_share_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Share,
                                                    contentDescription = stringResource(R.string.share_summary_card),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { onPlotExpression(res.normalizedExpression) },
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
                                }

                                if (res.message != null) {
                                    Text(
                                        text = res.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (res.isSyntaxValid) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                                    )
                                }

                                res.roots.forEachIndexed { idx, root ->
                                    val label = if (res.roots.size == 1) "x" else "x${idx + 1}"
                                    SolverRootRow(
                                        label = label,
                                        valueText = root.formattedX,
                                        numericValue = root.x,
                                        onCopy = { onCopyValue(root.formattedX) },
                                        onSend = { onSendToCalculator(root.x) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            CalculusMode.DERIVATIVE -> {
                val res = state.derivativeResult
                if (res != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = calcColors.displayBackground,
                            border = BorderStroke(
                                1.2.dp,
                                if (res.isSyntaxValid) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calculus_derivative_result_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.calculus_deriv_header, MathEvaluator.formatDisplayNumber(res.x0)).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (res.isSyntaxValid) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onShareSummary(SummaryCardBuilders.fromDerivative(res)) },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("calculus_deriv_share_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Share,
                                                    contentDescription = stringResource(R.string.share_summary_card),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { onPlotExpression(res.rawExpression) },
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
                                }

                                if (res.message != null) {
                                    Text(
                                        text = res.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (res.isSyntaxValid) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                                    )
                                }

                                res.firstDerivative?.let { d1 ->
                                    val formatted = MathEvaluator.formatDisplayNumber(d1)
                                    SolverRootRow(
                                        label = "f'(x₀)",
                                        valueText = formatted,
                                        numericValue = d1,
                                        onCopy = { onCopyValue(formatted) },
                                        onSend = { onSendToCalculator(d1) }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SolverMetaBox(
                                        title = "f(x₀)",
                                        value = res.valueAtX0?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—",
                                        modifier = Modifier.weight(1f)
                                    )
                                    SolverMetaBox(
                                        title = "f''(x₀)",
                                        value = res.secondDerivative?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—",
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                res.tangentLineDisplay?.let { tangent ->
                                    HorizontalDivider(color = calcColors.subtleDivider)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.calculus_tangent_line).uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = tangent,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(
                                            onClick = { onCopyValue(tangent) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ContentCopy,
                                                contentDescription = stringResource(R.string.cd_copy_result),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            CalculusMode.INTEGRAL -> {
                val res = state.integralResult
                if (res != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = calcColors.displayBackground,
                            border = BorderStroke(
                                1.2.dp,
                                if (res.isSyntaxValid) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calculus_integral_result_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.calculus_integral_header,
                                            MathEvaluator.formatDisplayNumber(res.lowerBound),
                                            MathEvaluator.formatDisplayNumber(res.upperBound)
                                        ).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (res.isSyntaxValid) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onShareSummary(SummaryCardBuilders.fromIntegral(res)) },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("calculus_integral_share_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Share,
                                                    contentDescription = stringResource(R.string.share_summary_card),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { onPlotExpression(res.rawExpression) },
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
                                }

                                if (res.message != null) {
                                    Text(
                                        text = res.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (res.isSyntaxValid) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                                    )
                                }

                                res.definiteIntegral?.let { integral ->
                                    val formatted = MathEvaluator.formatDisplayNumber(integral)
                                    SolverRootRow(
                                        label = "∫ f(x)dx",
                                        valueText = formatted,
                                        numericValue = integral,
                                        onCopy = { onCopyValue(formatted) },
                                        onSend = { onSendToCalculator(integral) }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SolverMetaBox(
                                        title = stringResource(R.string.calculus_unsigned_area),
                                        value = res.unsignedArea?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—",
                                        modifier = Modifier.weight(1f)
                                    )
                                    SolverMetaBox(
                                        title = stringResource(R.string.calculus_avg_value),
                                        value = res.averageValue?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—",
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
}
