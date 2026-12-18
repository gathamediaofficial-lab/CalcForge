package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.GraphAnalysisEngine
import com.example.domain.GraphKeyPoint
import com.example.domain.GraphKeyPointType
import com.example.domain.MathEvaluator
import com.example.ui.components.CalcKeypadButton
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors

@Composable
internal fun KeyPointsStrip(
    keyPoints: List<GraphKeyPoint>,
    onSelectPoint: (GraphKeyPoint) -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    if (keyPoints.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.graph_no_key_points),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        return
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(keyPoints) { pt ->
            val dotColor = when (pt.type) {
                GraphKeyPointType.ROOT -> Color(0xFFFBBF24)
                GraphKeyPointType.LOCAL_MAX -> calcColors.positiveAccent
                GraphKeyPointType.LOCAL_MIN -> MaterialTheme.colorScheme.secondary
                GraphKeyPointType.INTERSECTION -> Color(0xFFA78BFA)
            }
            Surface(
                onClick = { onSelectPoint(pt) },
                shape = RoundedCornerShape(50),
                color = dotColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, dotColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 34.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                    ) {
                        Surface(color = dotColor, modifier = Modifier.matchParentSize()) {}
                    }
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun IntegralControlStrip(
    boundAText: String,
    boundBText: String,
    integralValue: Double?,
    onBoundAChanged: (String) -> Unit,
    onBoundBChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = boundAText,
                    onValueChange = onBoundAChanged,
                    label = { Text("a") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("graph_integral_a")
                )
                OutlinedTextField(
                    value = boundBText,
                    onValueChange = onBoundBChanged,
                    label = { Text("b") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("graph_integral_b")
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1.6f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "∫[$boundAText, $boundBText] f(x) dx",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = integralValue?.let { MathEvaluator.formatDisplayNumber(it) } ?: "Undefined",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("graph_integral_result")
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun GraphMathKeypad(
    onInsertToken: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    val pill = RoundedCornerShape(50)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val sciTokens = listOf(
            "x" to "x",
            "sin" to "sin(",
            "cos" to "cos(",
            "tan" to "tan(",
            "√" to "√(",
            "ln" to "ln(",
            "log" to "log(",
            "|x|" to "abs("
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            sciTokens.forEach { (label, tok) ->
                val isVarX = label == "x"
                CalcKeypadButton(
                    label = label,
                    containerColor = if (isVarX) MaterialTheme.colorScheme.primaryContainer else calcColors.sciKeyContainer,
                    contentColor = if (isVarX) MaterialTheme.colorScheme.primary else calcColors.sciKeyContent,
                    onClick = { onInsertToken(tok) },
                    shape = pill,
                    fontSizeSp = 12f,
                    minHeight = 38.dp,
                    testTag = "graph_key_$label",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val row2 = listOf("7", "8", "9", "÷", "^", "π", "e")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            row2.forEach { tok ->
                val isOp = tok in setOf("÷", "^")
                val isConst = tok in setOf("π", "e")
                CalcKeypadButton(
                    label = tok,
                    containerColor = when {
                        isOp -> calcColors.opKeyContainer
                        isConst -> calcColors.sciKeyContainer
                        else -> calcColors.numKeyContainer
                    },
                    contentColor = when {
                        isOp -> calcColors.opKeyContent
                        isConst -> calcColors.sciKeyContent
                        else -> calcColors.numKeyContent
                    },
                    onClick = { onInsertToken(tok) },
                    shape = pill,
                    fontSizeSp = 15f,
                    minHeight = 40.dp,
                    modifier = Modifier.weight(1f)
                )
            }
            CalcKeypadButton(
                label = "AC",
                containerColor = calcColors.clearKeyContainer,
                contentColor = calcColors.clearKeyContent,
                onClick = onClear,
                shape = pill,
                fontSizeSp = 13f,
                minHeight = 40.dp,
                modifier = Modifier.weight(1f)
            )
        }

        val row3 = listOf("4", "5", "6", "×", "(", ")", "0", "DEL")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            row3.forEach { tok ->
                if (tok == "DEL") {
                    CalcKeypadButton(
                        label = "DEL",
                        containerColor = calcColors.opKeyContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        onClick = onBackspace,
                        shape = pill,
                        icon = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = stringResource(R.string.cd_backspace),
                        minHeight = 40.dp,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    val isOp = tok in setOf("×", "(", ")")
                    CalcKeypadButton(
                        label = tok,
                        containerColor = if (isOp) calcColors.opKeyContainer else calcColors.numKeyContainer,
                        contentColor = if (isOp) calcColors.opKeyContent else calcColors.numKeyContent,
                        onClick = { onInsertToken(tok) },
                        shape = pill,
                        fontSizeSp = 15f,
                        minHeight = 40.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        val row4 = listOf("1", "2", "3", ".", "+", "−", "x²", "1/x")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            row4.forEach { tok ->
                val insertStr = when (tok) {
                    "x²" -> "x^2"
                    "1/x" -> "1÷x"
                    else -> tok
                }
                val isOp = tok in setOf("+", "−", "x²", "1/x")
                CalcKeypadButton(
                    label = tok,
                    containerColor = if (isOp) calcColors.opKeyContainer else calcColors.numKeyContainer,
                    contentColor = if (isOp) calcColors.opKeyContent else calcColors.numKeyContent,
                    onClick = { onInsertToken(insertStr) },
                    shape = pill,
                    fontSizeSp = if (tok.length > 1) 12f else 15f,
                    minHeight = 40.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ValueTableSheet(
    expression: String,
    compiled: MathEvaluator.CompiledExpression?,
    onCopyRow: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var startText by remember { mutableStateOf("-5") }
    var stepText by remember { mutableStateOf("1") }

    val startVal = startText.toDoubleOrNull() ?: -5.0
    val stepVal = (stepText.toDoubleOrNull() ?: 1.0).let { if (it == 0.0) 1.0 else it }

    val rows = remember(compiled, startVal, stepVal) {
        GraphAnalysisEngine.generateValueTable(compiled, startVal, stepVal, count = 25)
    }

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
                text = stringResource(R.string.graph_table_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "f(x) = $expression",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = startText,
                    onValueChange = { startText = it },
                    label = { Text(stringResource(R.string.graph_table_start)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = stepText,
                    onValueChange = { stepText = it },
                    label = { Text(stringResource(R.string.graph_table_step)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            // Step presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("0.25", "0.5", "1", "2", "5").forEach { preset ->
                    Surface(
                        onClick = { stepText = preset },
                        shape = RoundedCornerShape(50),
                        color = if (stepText == preset) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Δ$preset",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (stepText == preset) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            // Table header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "x",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.9f)
                )
                Text(
                    text = "f(x)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.2f)
                )
                Text(
                    text = "f'(x)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.1f)
                )
                Spacer(modifier = Modifier.width(28.dp))
            }
            HorizontalDivider()

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(rows) { row ->
                    val xStr = MathEvaluator.formatDisplayNumber(row.x)
                    val yStr = row.y?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"
                    val slopeStr = row.slope?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"
                    Surface(
                        onClick = { onCopyRow("($xStr, $yStr)") },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = xStr,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(0.9f)
                            )
                            Text(
                                text = yStr,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1.2f)
                            )
                            Text(
                                text = slopeStr,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1.1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_result),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
