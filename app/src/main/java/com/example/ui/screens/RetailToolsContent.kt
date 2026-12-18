package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.Calculate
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
import com.example.R
import com.example.ui.components.MinimalDropdownOption
import com.example.ui.components.MinimalDropdownSelector
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.RetailMode
import com.example.ui.viewmodel.ToolsUiState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RetailCalculatorContent(
    state: ToolsUiState,
    onSelectRetailMode: (RetailMode) -> Unit,
    onBillAmountChanged: (String) -> Unit,
    onTipPercentChanged: (String) -> Unit,
    onBillTaxPercentChanged: (String) -> Unit,
    onSplitPeopleChanged: (Int) -> Unit,
    onDiscountPriceChanged: (String) -> Unit,
    onDiscountPercentChanged: (String) -> Unit,
    onExtraDiscountPercentChanged: (String) -> Unit,
    onDiscountTaxPercentChanged: (String) -> Unit,
    onToggleMarginTargetMode: (Boolean) -> Unit,
    onMarginCostChanged: (String) -> Unit,
    onMarginSellingChanged: (String) -> Unit,
    onMarginTargetPctChanged: (String) -> Unit,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }
    val pctFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 2
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val activeLabel = when (state.retailMode) {
                RetailMode.BILL_SPLIT -> stringResource(R.string.retail_mode_bill)
                RetailMode.DISCOUNT -> stringResource(R.string.retail_mode_discount)
                RetailMode.MARGIN -> stringResource(R.string.retail_mode_margin)
            }
            val activeIcon = when (state.retailMode) {
                RetailMode.BILL_SPLIT -> Icons.Outlined.ReceiptLong
                RetailMode.DISCOUNT -> Icons.Outlined.LocalOffer
                RetailMode.MARGIN -> Icons.Outlined.TrendingUp
            }
            MinimalDropdownSelector(
                selectedLabel = activeLabel,
                leadingIcon = activeIcon,
                prefix = stringResource(R.string.retail_mode_prefix),
                selectedValue = state.retailMode,
                options = listOf(
                    MinimalDropdownOption(
                        RetailMode.BILL_SPLIT,
                        stringResource(R.string.retail_mode_bill),
                        Icons.Outlined.ReceiptLong
                    ),
                    MinimalDropdownOption(
                        RetailMode.DISCOUNT,
                        stringResource(R.string.retail_mode_discount),
                        Icons.Outlined.LocalOffer
                    ),
                    MinimalDropdownOption(
                        RetailMode.MARGIN,
                        stringResource(R.string.retail_mode_margin),
                        Icons.Outlined.TrendingUp
                    )
                ),
                onSelect = onSelectRetailMode,
                testTag = "retail_mode_dropdown"
            )
        }

        when (state.retailMode) {
            RetailMode.BILL_SPLIT -> {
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
                                value = state.billAmountText,
                                onValueChange = onBillAmountChanged,
                                label = { Text(stringResource(R.string.retail_bill_amount)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("retail_bill_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.tipPercentText,
                                    onValueChange = onTipPercentChanged,
                                    label = { Text(stringResource(R.string.retail_tip_pct)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("retail_tip_input")
                                )
                                OutlinedTextField(
                                    value = state.billTaxPercentText,
                                    onValueChange = onBillTaxPercentChanged,
                                    label = { Text(stringResource(R.string.retail_tax_pct)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("retail_bill_tax_input")
                                )
                            }

                            // Quick Tip % Presets
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("10", "15", "18", "20").forEach { tipOpt ->
                                    val selected = state.tipPercentText == tipOpt
                                    Surface(
                                        onClick = { onTipPercentChanged(tipOpt) },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .heightIn(min = 40.dp)
                                            .testTag("retail_tip_preset_$tipOpt")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$tipOpt%",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // People stepper
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.retail_people),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(
                                        onClick = { onSplitPeopleChanged(-1) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("retail_people_minus")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Remove,
                                            contentDescription = "Decrease people"
                                        )
                                    }
                                    Text(
                                        text = state.splitPeopleCount.toString(),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("retail_people_count")
                                    )
                                    IconButton(
                                        onClick = { onSplitPeopleChanged(1) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("retail_people_plus")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = "Increase people"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                state.billSplitResult?.let { res ->
                    item {
                        RetailHeroCard(
                            headlineLabel = stringResource(R.string.retail_per_person),
                            headlineValue = nf.format(res.perPerson),
                            rows = listOf(
                                stringResource(R.string.retail_grand_total) to nf.format(res.grandTotal),
                                stringResource(R.string.retail_tip_amount) to nf.format(res.tipAmount),
                                stringResource(R.string.retail_tax_pct) to nf.format(res.taxAmount)
                            ),
                            onCopy = { onCopyValue(nf.format(res.perPerson)) },
                            onUseInCalc = { onSendToCalculator(res.perPerson) }
                        )
                    }
                }
            }

            RetailMode.DISCOUNT -> {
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
                                value = state.discountPriceText,
                                onValueChange = onDiscountPriceChanged,
                                label = { Text(stringResource(R.string.retail_orig_price)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("retail_discount_price_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.discountPercentText,
                                    onValueChange = onDiscountPercentChanged,
                                    label = { Text(stringResource(R.string.retail_discount_pct)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("retail_discount_pct_input")
                                )
                                OutlinedTextField(
                                    value = state.extraDiscountPercentText,
                                    onValueChange = onExtraDiscountPercentChanged,
                                    label = { Text(stringResource(R.string.retail_extra_pct)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("retail_discount_extra_input")
                                )
                            }

                            OutlinedTextField(
                                value = state.discountTaxPercentText,
                                onValueChange = onDiscountTaxPercentChanged,
                                label = { Text(stringResource(R.string.retail_tax_pct)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("retail_discount_tax_input")
                            )
                        }
                    }
                }

                state.discountResult?.let { res ->
                    item {
                        RetailHeroCard(
                            headlineLabel = stringResource(R.string.retail_final_price),
                            headlineValue = nf.format(res.finalPrice),
                            rows = listOf(
                                stringResource(R.string.retail_total_savings) to nf.format(res.totalSavings),
                                stringResource(R.string.retail_effective_off) to "${pctFormat.format(res.effectiveDiscountPercent)}%",
                                stringResource(R.string.retail_tax_pct) to nf.format(res.taxAmount)
                            ),
                            onCopy = { onCopyValue(nf.format(res.finalPrice)) },
                            onUseInCalc = { onSendToCalculator(res.finalPrice) }
                        )
                    }
                }
            }

            RetailMode.MARGIN -> {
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    false to stringResource(R.string.retail_mode_by_selling),
                                    true to stringResource(R.string.retail_mode_by_target)
                                ).forEach { (isTarget, label) ->
                                    val selected = state.marginFromTargetMode == isTarget
                                    Surface(
                                        onClick = { onToggleMarginTargetMode(isTarget) },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("retail_margin_toggle_$isTarget")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.marginCostText,
                                    onValueChange = onMarginCostChanged,
                                    label = { Text(stringResource(R.string.retail_cost_price)) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("retail_margin_cost_input")
                                )
                                if (state.marginFromTargetMode) {
                                    OutlinedTextField(
                                        value = state.marginTargetPctText,
                                        onValueChange = onMarginTargetPctChanged,
                                        label = { Text(stringResource(R.string.retail_target_margin)) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("retail_margin_target_input")
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = state.marginSellingText,
                                        onValueChange = onMarginSellingChanged,
                                        label = { Text(stringResource(R.string.retail_selling_price)) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("retail_margin_selling_input")
                                    )
                                }
                            }
                        }
                    }
                }

                state.marginResult?.let { res ->
                    item {
                        RetailHeroCard(
                            headlineLabel = if (state.marginFromTargetMode) {
                                stringResource(R.string.retail_selling_price)
                            } else {
                                stringResource(R.string.retail_margin_pct)
                            },
                            headlineValue = if (state.marginFromTargetMode) {
                                nf.format(res.sellingPrice)
                            } else {
                                "${pctFormat.format(res.marginPercent)}%"
                            },
                            rows = listOf(
                                stringResource(R.string.retail_gross_profit) to nf.format(res.grossProfit),
                                stringResource(R.string.retail_markup_pct) to "${pctFormat.format(res.markupPercent)}%",
                                stringResource(R.string.retail_margin_pct) to "${pctFormat.format(res.marginPercent)}%"
                            ),
                            onCopy = {
                                val text = if (state.marginFromTargetMode) nf.format(res.sellingPrice) else "${pctFormat.format(res.marginPercent)}%"
                                onCopyValue(text)
                            },
                            onUseInCalc = {
                                onSendToCalculator(if (state.marginFromTargetMode) res.sellingPrice else res.grossProfit)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RetailHeroCard(
    headlineLabel: String,
    headlineValue: String,
    rows: List<Pair<String, String>>,
    onCopy: () -> Unit,
    onUseInCalc: () -> Unit
) {
    val calcColors = LocalCalcColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headlineLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = headlineValue,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("retail_copy_result")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_result),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = calcColors.subtleDivider)

            rows.forEach { (label, valText) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = valText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            OutlinedButton(
                onClick = onUseInCalc,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("retail_use_in_calc")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Calculate,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.converter_send_to_calc))
            }
        }
    }
}
