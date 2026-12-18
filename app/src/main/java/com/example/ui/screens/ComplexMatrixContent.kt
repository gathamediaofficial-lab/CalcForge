package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AngleMode
import com.example.domain.ComplexInputFormat
import com.example.domain.ComplexMatrixEngine
import com.example.domain.ComplexMatrixMode
import com.example.domain.ComplexOp
import com.example.domain.MathEvaluator
import com.example.domain.MatrixOperation
import com.example.domain.MatrixSize
import com.example.domain.SummaryCardBuilders
import com.example.domain.SummaryCardSpec
import com.example.ui.components.MinimalDropdownOption
import com.example.ui.components.MinimalDropdownSelector
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.SolverUiState

@Composable
fun ComplexMatrixContent(
    state: SolverUiState,
    angleMode: AngleMode,
    onToggleAngleMode: () -> Unit,
    onSelectMode: (ComplexMatrixMode) -> Unit,
    onSelectComplexFormat: (ComplexInputFormat) -> Unit,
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val modeLabel = when (state.complexMatrixMode) {
                    ComplexMatrixMode.COMPLEX -> stringResource(R.string.cm_mode_complex)
                    ComplexMatrixMode.MATRIX -> stringResource(R.string.cm_mode_matrix)
                }
                val modeIcon = when (state.complexMatrixMode) {
                    ComplexMatrixMode.COMPLEX -> Icons.Outlined.Calculate
                    ComplexMatrixMode.MATRIX -> Icons.Outlined.GridOn
                }
                MinimalDropdownSelector(
                    selectedLabel = modeLabel,
                    leadingIcon = modeIcon,
                    prefix = stringResource(R.string.cm_mode_prefix),
                    selectedValue = state.complexMatrixMode,
                    options = listOf(
                        MinimalDropdownOption(
                            ComplexMatrixMode.COMPLEX,
                            stringResource(R.string.cm_mode_complex),
                            Icons.Outlined.Calculate
                        ),
                        MinimalDropdownOption(
                            ComplexMatrixMode.MATRIX,
                            stringResource(R.string.cm_mode_matrix),
                            Icons.Outlined.GridOn
                        )
                    ),
                    onSelect = onSelectMode,
                    testTag = "cm_mode_dropdown",
                    modifier = Modifier.weight(1f)
                )

                if (state.complexMatrixMode == ComplexMatrixMode.COMPLEX) {
                    Surface(
                        onClick = onToggleAngleMode,
                        shape = RoundedCornerShape(50),
                        color = calcColors.sciKeyContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .testTag("cm_angle_pill")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (angleMode == AngleMode.DEG) "DEG" else "RAD",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        if (state.complexMatrixMode == ComplexMatrixMode.COMPLEX) {
            item {
                // Complex form selector & operations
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                ComplexInputFormat.RECTANGULAR to stringResource(R.string.cm_form_rect),
                                ComplexInputFormat.POLAR to stringResource(R.string.cm_form_polar)
                            ).forEach { (fmt, label) ->
                                val selected = state.complexInputFormat == fmt
                                Surface(
                                    onClick = { onSelectComplexFormat(fmt) },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        val isPolar = state.complexInputFormat == ComplexInputFormat.POLAR
                        val firstLabel = if (isPolar) "r₁" else "Re(z₁)"
                        val secondLabel = if (isPolar) "θ₁ (${if (angleMode == AngleMode.DEG) "°" else "rad"})" else "Im(z₁)"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = state.z1AText,
                                onValueChange = onZ1AChanged,
                                label = { Text(firstLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("complex_z1_a")
                            )
                            OutlinedTextField(
                                value = state.z1BText,
                                onValueChange = onZ1BChanged,
                                label = { Text(secondLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("complex_z1_b")
                            )
                        }

                        // Complex operation pills
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComplexOp.entries.forEach { op ->
                                val selected = op == state.complexOp
                                Surface(
                                    onClick = { onSelectComplexOp(op) },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) MaterialTheme.colorScheme.primary else calcColors.sciKeyContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 48.dp)
                                        .testTag("complex_op_${op.name.lowercase()}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = op.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else calcColors.sciKeyContent
                                        )
                                    }
                                }
                            }
                        }

                        if (state.complexOp == ComplexOp.POWER) {
                            OutlinedTextField(
                                value = state.complexPowText,
                                onValueChange = onComplexPowChanged,
                                label = { Text(stringResource(R.string.cm_power_exp)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("complex_pow_input")
                            )
                        } else if (state.complexOp in listOf(
                                ComplexOp.ADD,
                                ComplexOp.SUBTRACT,
                                ComplexOp.MULTIPLY,
                                ComplexOp.DIVIDE
                            )
                        ) {
                            val z2FirstLabel = if (isPolar) "r₂" else "Re(z₂)"
                            val z2SecondLabel = if (isPolar) "θ₂ (${if (angleMode == AngleMode.DEG) "°" else "rad"})" else "Im(z₂)"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.z2AText,
                                    onValueChange = onZ2AChanged,
                                    label = { Text(z2FirstLabel) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("complex_z2_a")
                                )
                                OutlinedTextField(
                                    value = state.z2BText,
                                    onValueChange = onZ2BChanged,
                                    label = { Text(z2SecondLabel) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("complex_z2_b")
                                )
                            }
                        }
                    }
                }
            }

            state.complexResult?.let { cr ->
                item {
                    if (cr.error != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cr.error,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = calcColors.displayBackground,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("complex_result_card")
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.cm_rect_result).uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = cr.rectText,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.testTag("complex_rect_value")
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onCopyValue(cr.rectText) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ContentCopy,
                                                contentDescription = stringResource(R.string.cd_copy_result),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                onShareSummary(
                                                    SummaryCardBuilders.fromComplex(cr, angleMode)
                                                )
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("complex_share_card_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Share,
                                                contentDescription = stringResource(R.string.share_summary_card),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                SolverRootRow(
                                    label = stringResource(R.string.cm_polar_short),
                                    valueText = cr.polarText,
                                    numericValue = cr.magnitude,
                                    onCopy = { onCopyValue(cr.polarText) },
                                    onSend = { onSendToCalculator(cr.magnitude) }
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SolverMetaBox(
                                        title = stringResource(R.string.cm_magnitude),
                                        value = MathEvaluator.formatDisplayNumber(cr.magnitude),
                                        modifier = Modifier.weight(1f)
                                    )
                                    SolverMetaBox(
                                        title = stringResource(R.string.cm_conjugate),
                                        value = cr.conjugateText,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SolverMetaBox(
                                        title = "θ (DEG)",
                                        value = "${MathEvaluator.formatDisplayNumber(cr.angleDeg)}°",
                                        modifier = Modifier.weight(1f)
                                    )
                                    SolverMetaBox(
                                        title = "θ (RAD)",
                                        value = MathEvaluator.formatDisplayNumber(cr.angleRad),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Matrix Algebra Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MinimalDropdownSelector(
                        selectedLabel = state.matrixSize.label,
                        prefix = stringResource(R.string.cm_dim_prefix),
                        selectedValue = state.matrixSize,
                        options = MatrixSize.entries.map {
                            MinimalDropdownOption(it, it.label)
                        },
                        onSelect = onSelectMatrixSize,
                        testTag = "matrix_size_dropdown",
                        modifier = Modifier.weight(0.9f)
                    )

                    MinimalDropdownSelector(
                        selectedLabel = state.matrixOperation.label,
                        prefix = stringResource(R.string.cm_op_prefix),
                        selectedValue = state.matrixOperation,
                        options = MatrixOperation.entries.map {
                            MinimalDropdownOption(it, it.label)
                        },
                        onSelect = onSelectMatrixOp,
                        testTag = "matrix_op_dropdown",
                        modifier = Modifier.weight(1.1f)
                    )
                }
            }

            item {
                MatrixInputGridCard(
                    title = stringResource(R.string.cm_matrix_a),
                    dim = state.matrixSize.dim,
                    cells = state.matACells,
                    onCellChanged = onMatACellChanged,
                    onSetIdentity = { onSetMatrixIdentity(true) },
                    onClear = { onClearMatrix(true) },
                    tagPrefix = "mat_a"
                )
            }

            if (state.matrixOperation.usesMatrixB) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        OutlinedButton(
                            onClick = onSwapMatrices,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("matrix_swap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.cm_swap_ab))
                        }
                    }
                }

                item {
                    MatrixInputGridCard(
                        title = stringResource(R.string.cm_matrix_b),
                        dim = state.matrixSize.dim,
                        cells = state.matBCells,
                        onCellChanged = onMatBCellChanged,
                        onSetIdentity = { onSetMatrixIdentity(false) },
                        onClear = { onClearMatrix(false) },
                        tagPrefix = "mat_b"
                    )
                }
            }

            state.matrixResult?.let { mr ->
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = calcColors.displayBackground,
                        border = BorderStroke(
                            1.2.dp,
                            if (mr.error == null) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("matrix_result_card")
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
                                    text = "${mr.operation.label} (${mr.dimension}×${mr.dimension})".uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val copyStr = when {
                                        mr.scalar != null -> MathEvaluator.formatDisplayNumber(mr.scalar)
                                        mr.matrix != null -> ComplexMatrixEngine.formatMatrixText(mr.matrix)
                                        else -> ""
                                    }
                                    if (copyStr.isNotEmpty()) {
                                        IconButton(
                                            onClick = { onCopyValue(copyStr) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ContentCopy,
                                                contentDescription = stringResource(R.string.cd_copy_result),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                onShareSummary(SummaryCardBuilders.fromMatrix(mr))
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("matrix_share_card_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Share,
                                                contentDescription = stringResource(R.string.share_summary_card),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            if (mr.error != null) {
                                Text(
                                    text = mr.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else if (mr.scalar != null) {
                                val fmtScalar = MathEvaluator.formatDisplayNumber(mr.scalar)
                                SolverRootRow(
                                    label = mr.operation.label,
                                    valueText = fmtScalar,
                                    numericValue = mr.scalar,
                                    onCopy = { onCopyValue(fmtScalar) },
                                    onSend = { onSendToCalculator(mr.scalar) }
                                )
                            } else if (mr.matrix != null) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        mr.matrix.forEach { row ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                row.forEach { cell ->
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = calcColors.displayBackground,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = MathEvaluator.formatDisplayNumber(cell),
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontFamily = JetBrainsMonoFontFamily,
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontSize = if (mr.dimension >= 4) 11.sp else 13.sp
                                                            ),
                                                            color = MaterialTheme.colorScheme.primary,
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = calcColors.subtleDivider)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SolverMetaBox(
                                    title = "det(A)",
                                    value = mr.determinantA?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—",
                                    modifier = Modifier.weight(1f)
                                )
                                SolverMetaBox(
                                    title = "tr(A)",
                                    value = mr.traceA?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—",
                                    modifier = Modifier.weight(1f)
                                )
                                SolverMetaBox(
                                    title = "rank(A)",
                                    value = mr.rankA?.toString() ?: "—",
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
private fun MatrixInputGridCard(
    title: String,
    dim: Int,
    cells: List<List<String>>,
    onCellChanged: (Int, Int, String) -> Unit,
    onSetIdentity: () -> Unit,
    onClear: () -> Unit,
    tagPrefix: String
) {
    val calcColors = LocalCalcColors.current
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = onSetIdentity,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(
                                text = stringResource(R.string.cm_identity),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        onClick = onClear,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(
                                text = stringResource(R.string.action_clear_short),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            for (r in 0 until dim) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (c in 0 until dim) {
                        OutlinedTextField(
                            value = cells[r][c],
                            onValueChange = { onCellChanged(r, c, it) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                textAlign = TextAlign.Center,
                                fontSize = if (dim >= 4) 12.sp else 14.sp
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("${tagPrefix}_${r}_${c}")
                        )
                    }
                }
            }
        }
    }
}
