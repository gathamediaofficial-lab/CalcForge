package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.BitWidth
import com.example.domain.BitwiseOp
import com.example.domain.NumberBase
import com.example.domain.ProgrammerEngine
import com.example.ui.components.MinimalDropdownOption
import com.example.ui.components.MinimalDropdownSelector
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.SolverUiState

@Composable
fun ProgrammerSolverContent(
    state: SolverUiState,
    onSelectBase: (NumberBase) -> Unit,
    onSelectBitWidth: (BitWidth) -> Unit,
    onToggleBitPanel: () -> Unit,
    onDigit: (String) -> Unit,
    onOperator: (BitwiseOp) -> Unit,
    onNot: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onToggleBit: (Int) -> Unit,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Bit-width dropdown + Bits toggle + Send DEC
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MinimalDropdownSelector(
                    selectedLabel = state.progBitWidth.label,
                    leadingIcon = Icons.Outlined.Memory,
                    prefix = stringResource(R.string.prog_width_prefix),
                    selectedValue = state.progBitWidth,
                    options = BitWidth.entries.map { width ->
                        MinimalDropdownOption(width, width.label)
                    },
                    onSelect = onSelectBitWidth,
                    testTag = "prog_bit_width_dropdown",
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    onClick = onToggleBitPanel,
                    shape = RoundedCornerShape(50),
                    color = if (state.progShowBitPanel) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        calcColors.sciKeyContainer
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("prog_bit_panel_toggle")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.prog_bit_toggle),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.progShowBitPanel) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }

        // Display & Base Readouts Card (HEX / DEC / OCT / BIN)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = calcColors.displayBackground,
                border = BorderStroke(1.dp, calcColors.displayBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = buildString {
                                append(state.progBase.label)
                                state.progAccumulator?.let { acc ->
                                    append("  •  ")
                                    append(ProgrammerEngine.formatGrouped(acc, state.progBase, state.progBitWidth))
                                    state.progPendingOp?.let { append(" ${it.symbol}") }
                                }
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { onCopyValue(state.progInputText) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("prog_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_result),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = if (state.progError != null) {
                            state.progError
                        } else {
                            ProgrammerEngine.formatGrouped(
                                state.progCurrentValue,
                                state.progBase,
                                state.progBitWidth
                            )
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (state.progError != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("prog_main_display")
                    )

                    val rows = listOf(
                        Triple(NumberBase.HEX, state.progReadouts.hex, "prog_base_hex"),
                        Triple(NumberBase.DEC, state.progReadouts.dec, "prog_base_dec"),
                        Triple(NumberBase.OCT, state.progReadouts.oct, "prog_base_oct"),
                        Triple(NumberBase.BIN, state.progReadouts.bin, "prog_base_bin")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        rows.forEach { (base, valueText, tag) ->
                            val selected = base == state.progBase
                            Surface(
                                onClick = { onSelectBase(base) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                border = if (selected) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag(tag)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = base.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Text(
                                        text = valueText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { onSendToCalculator(state.progReadouts.signedDecValue.toDouble()) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("prog_send_to_calc")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.prog_send_dec))
                    }
                }
            }
        }

        // Interactive Bit Toggles (up to 32 or 16/8 or lower 32 of 64 bits)
        item {
            AnimatedVisibility(visible = state.progShowBitPanel) {
                val visibleBits = state.progBitWidth.bits.coerceAtMost(32)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = calcColors.displayBackground,
                    border = BorderStroke(1.dp, calcColors.displayBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val nibbles = (visibleBits / 4)
                        val rowsCount = (nibbles + 3) / 4
                        for (r in 0 until rowsCount) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (nibbleIdx in 0 until 4) {
                                    val highBit = visibleBits - 1 - (r * 16 + nibbleIdx * 4)
                                    if (highBit >= 0) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                for (offset in 0..3) {
                                                    val bit = highBit - offset
                                                    val isOn = ProgrammerEngine.bitAt(state.progCurrentValue, bit)
                                                    Surface(
                                                        onClick = { onToggleBit(bit) },
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = if (isOn) {
                                                            MaterialTheme.colorScheme.primary
                                                        } else {
                                                            MaterialTheme.colorScheme.surfaceVariant
                                                        },
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .minimumInteractiveComponentSize()
                                                            .heightIn(min = 32.dp)
                                                            .testTag("prog_bit_$bit")
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = if (isOn) "1" else "0",
                                                                style = MaterialTheme.typography.labelMedium.copy(
                                                                    fontFamily = JetBrainsMonoFontFamily,
                                                                    fontWeight = FontWeight.Bold
                                                                ),
                                                                color = if (isOn) {
                                                                    MaterialTheme.colorScheme.onPrimary
                                                                } else {
                                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "${highBit - 3}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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

        // Bitwise operators row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val bitwiseRow1 = listOf(
                    BitwiseOp.AND to "AND",
                    BitwiseOp.OR to "OR",
                    BitwiseOp.XOR to "XOR",
                    BitwiseOp.NAND to "NAND"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    bitwiseRow1.forEach { (op, label) ->
                        ProgrammerKey(
                            label = label,
                            enabled = true,
                            highlighted = state.progPendingOp == op,
                            onClick = { onOperator(op) },
                            testTag = "prog_op_${op.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProgrammerKey(
                        label = "NOR",
                        enabled = true,
                        highlighted = state.progPendingOp == BitwiseOp.NOR,
                        onClick = { onOperator(BitwiseOp.NOR) },
                        testTag = "prog_op_nor",
                        modifier = Modifier.weight(1f)
                    )
                    ProgrammerKey(
                        label = "NOT",
                        enabled = true,
                        highlighted = false,
                        onClick = onNot,
                        testTag = "prog_op_not",
                        modifier = Modifier.weight(1f)
                    )
                    ProgrammerKey(
                        label = "<<",
                        enabled = true,
                        highlighted = state.progPendingOp == BitwiseOp.SHL,
                        onClick = { onOperator(BitwiseOp.SHL) },
                        testTag = "prog_op_shl",
                        modifier = Modifier.weight(1f)
                    )
                    ProgrammerKey(
                        label = ">>",
                        enabled = true,
                        highlighted = state.progPendingOp == BitwiseOp.SHR,
                        onClick = { onOperator(BitwiseOp.SHR) },
                        testTag = "prog_op_shr",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Hex + Digit + Arithmetic Keypad
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val keypadRows = listOf(
                    listOf("A", "B", "C", "D", "AC"),
                    listOf("E", "F", "7", "8", "9"),
                    listOf("÷", "×", "4", "5", "6"),
                    listOf("−", "+", "1", "2", "3"),
                    listOf("MOD", "±", "0", "DEL", "=")
                )
                keypadRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { key ->
                            when (key) {
                                "AC" -> ProgrammerKey(
                                    label = "AC",
                                    enabled = true,
                                    isClear = true,
                                    onClick = onClear,
                                    testTag = "prog_key_ac",
                                    modifier = Modifier.weight(1f)
                                )
                                "DEL" -> Surface(
                                    onClick = onBackspace,
                                    shape = RoundedCornerShape(50),
                                    color = calcColors.opKeyContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("prog_key_del")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = stringResource(R.string.cd_backspace),
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                "=" -> ProgrammerKey(
                                    label = "=",
                                    enabled = true,
                                    isEquals = true,
                                    onClick = onEquals,
                                    testTag = "prog_key_equals",
                                    modifier = Modifier.weight(1f)
                                )
                                "±" -> ProgrammerKey(
                                    label = "±",
                                    enabled = true,
                                    onClick = onToggleSign,
                                    testTag = "prog_key_sign",
                                    modifier = Modifier.weight(1f)
                                )
                                "+" -> ProgrammerKey(
                                    label = "+",
                                    enabled = true,
                                    highlighted = state.progPendingOp == BitwiseOp.ADD,
                                    onClick = { onOperator(BitwiseOp.ADD) },
                                    testTag = "prog_key_add",
                                    modifier = Modifier.weight(1f)
                                )
                                "−" -> ProgrammerKey(
                                    label = "−",
                                    enabled = true,
                                    highlighted = state.progPendingOp == BitwiseOp.SUB,
                                    onClick = { onOperator(BitwiseOp.SUB) },
                                    testTag = "prog_key_sub",
                                    modifier = Modifier.weight(1f)
                                )
                                "×" -> ProgrammerKey(
                                    label = "×",
                                    enabled = true,
                                    highlighted = state.progPendingOp == BitwiseOp.MUL,
                                    onClick = { onOperator(BitwiseOp.MUL) },
                                    testTag = "prog_key_mul",
                                    modifier = Modifier.weight(1f)
                                )
                                "÷" -> ProgrammerKey(
                                    label = "÷",
                                    enabled = true,
                                    highlighted = state.progPendingOp == BitwiseOp.DIV,
                                    onClick = { onOperator(BitwiseOp.DIV) },
                                    testTag = "prog_key_div",
                                    modifier = Modifier.weight(1f)
                                )
                                "MOD" -> ProgrammerKey(
                                    label = "%",
                                    enabled = true,
                                    highlighted = state.progPendingOp == BitwiseOp.MOD,
                                    onClick = { onOperator(BitwiseOp.MOD) },
                                    testTag = "prog_key_mod",
                                    modifier = Modifier.weight(1f)
                                )
                                else -> {
                                    val valid = ProgrammerEngine.isValidDigitForBase(key[0], state.progBase)
                                    ProgrammerKey(
                                        label = key,
                                        enabled = valid,
                                        isDigit = true,
                                        onClick = { onDigit(key) },
                                        testTag = "prog_key_$key",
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

@Composable
private fun ProgrammerKey(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    isDigit: Boolean = false,
    isClear: Boolean = false,
    isEquals: Boolean = false,
    highlighted: Boolean = false
) {
    val calcColors = LocalCalcColors.current
    val bg = when {
        !enabled -> MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
        isEquals -> calcColors.equalsKeyContainer
        isClear -> calcColors.clearKeyContainer
        highlighted -> MaterialTheme.colorScheme.primary
        isDigit -> calcColors.numKeyContainer
        else -> calcColors.opKeyContainer
    }
    val fg = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        isEquals -> calcColors.equalsKeyContent
        isClear -> calcColors.clearKeyContent
        highlighted -> MaterialTheme.colorScheme.onPrimary
        isDigit -> calcColors.numKeyContent
        else -> calcColors.opKeyContent
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(
            1.dp,
            if (isDigit && enabled) calcColors.numKeyBorder else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = if (isDigit || isEquals) FontWeight.Bold else FontWeight.Medium
                ),
                color = fg,
                maxLines = 1
            )
        }
    }
}
