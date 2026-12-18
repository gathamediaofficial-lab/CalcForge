package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.SummaryCardBuilders
import com.example.domain.SummaryCardSpec
import com.example.ui.components.CompoundGrowthChartCard
import com.example.ui.components.LoanAmortizationChartCard
import com.example.ui.components.LoanComparisonChartCard
import com.example.ui.components.MinimalDropdownOption
import com.example.ui.components.MinimalDropdownSelector
import com.example.ui.components.SipGrowthChartCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.CompoundFrequency
import com.example.ui.viewmodel.FinanceMode
import com.example.ui.viewmodel.ToolsUiState
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun FinanceCalculatorContent(
    state: ToolsUiState,
    onSelectFinanceMode: (FinanceMode) -> Unit,
    onLoanPrincipalChanged: (String) -> Unit,
    onLoanRateChanged: (String) -> Unit,
    onLoanTenureChanged: (String) -> Unit,
    onToggleLoanTenureUnit: (Boolean) -> Unit,
    onLoanBPrincipalChanged: (String) -> Unit,
    onLoanBRateChanged: (String) -> Unit,
    onLoanBTenureChanged: (String) -> Unit,
    onToggleLoanBTenureUnit: (Boolean) -> Unit,
    onCiPrincipalChanged: (String) -> Unit,
    onCiMonthlyChanged: (String) -> Unit,
    onCiRateChanged: (String) -> Unit,
    onCiYearsChanged: (String) -> Unit,
    onSelectCiFrequency: (CompoundFrequency) -> Unit,
    onSipMonthlyChanged: (String) -> Unit,
    onSipRateChanged: (String) -> Unit,
    onSipYearsChanged: (String) -> Unit,
    onSipStepUpChanged: (String) -> Unit,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    onShareSummary: (SummaryCardSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    val currencyFmt = remember {
        NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }
    var showSchedule by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Compact dropdown mode selector: Loan / EMI, Compare Offers, Compound Interest, SIP Calculator
        item {
            val modeLabel = when (state.financeMode) {
                FinanceMode.LOAN_EMI -> stringResource(R.string.finance_mode_loan)
                FinanceMode.LOAN_COMPARE -> stringResource(R.string.finance_mode_compare_full)
                FinanceMode.COMPOUND_INTEREST -> stringResource(R.string.finance_mode_compound_full)
                FinanceMode.SIP_CALCULATOR -> stringResource(R.string.finance_mode_sip)
            }
            val modeIcon = when (state.financeMode) {
                FinanceMode.LOAN_EMI -> Icons.Outlined.AccountBalance
                FinanceMode.LOAN_COMPARE -> Icons.Outlined.CompareArrows
                FinanceMode.COMPOUND_INTEREST -> Icons.Outlined.Savings
                FinanceMode.SIP_CALCULATOR -> Icons.Outlined.TrendingUp
            }
            MinimalDropdownSelector(
                selectedLabel = modeLabel,
                leadingIcon = modeIcon,
                prefix = stringResource(R.string.finance_mode_prefix),
                selectedValue = state.financeMode,
                options = listOf(
                    MinimalDropdownOption(
                        FinanceMode.LOAN_EMI,
                        stringResource(R.string.finance_mode_loan),
                        Icons.Outlined.AccountBalance
                    ),
                    MinimalDropdownOption(
                        FinanceMode.LOAN_COMPARE,
                        stringResource(R.string.finance_mode_compare_full),
                        Icons.Outlined.CompareArrows
                    ),
                    MinimalDropdownOption(
                        FinanceMode.COMPOUND_INTEREST,
                        stringResource(R.string.finance_mode_compound_full),
                        Icons.Outlined.Savings
                    ),
                    MinimalDropdownOption(
                        FinanceMode.SIP_CALCULATOR,
                        stringResource(R.string.finance_mode_sip),
                        Icons.Outlined.TrendingUp
                    )
                ),
                onSelect = onSelectFinanceMode,
                testTag = "finance_mode_dropdown",
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (state.financeMode == FinanceMode.LOAN_EMI) {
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
                            value = state.loanPrincipalText,
                            onValueChange = onLoanPrincipalChanged,
                            label = { Text(stringResource(R.string.finance_loan_amount)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("loan_principal_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = state.loanRateText,
                                onValueChange = onLoanRateChanged,
                                label = { Text(stringResource(R.string.finance_interest_rate)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("loan_rate_input")
                            )
                            OutlinedTextField(
                                value = state.loanTenureText,
                                onValueChange = onLoanTenureChanged,
                                label = {
                                    Text(
                                        if (state.loanTenureInYears) {
                                            stringResource(R.string.finance_tenure_years)
                                        } else {
                                            stringResource(R.string.finance_tenure_months)
                                        }
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("loan_tenure_input")
                            )
                        }

                        // Years / Months quick toggle pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { onToggleLoanTenureUnit(true) },
                                shape = RoundedCornerShape(50),
                                color = if (state.loanTenureInYears) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.finance_unit_years),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (state.loanTenureInYears) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                            Surface(
                                onClick = { onToggleLoanTenureUnit(false) },
                                shape = RoundedCornerShape(50),
                                color = if (!state.loanTenureInYears) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.finance_unit_months),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (!state.loanTenureInYears) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            state.loanResult?.let { loan ->
                item {
                    val principalVal = state.loanPrincipalText.toDoubleOrNull() ?: 0.0
                    val rateVal = state.loanRateText.toDoubleOrNull() ?: 0.0
                    val tenureUnit = if (state.loanTenureInYears) "yrs" else "mos"
                    FinanceHeroCard(
                        headlineLabel = stringResource(R.string.finance_monthly_emi),
                        headlineValue = currencyFmt.format(loan.monthlyEmi),
                        primaryShareLabel = stringResource(R.string.finance_principal_label),
                        primarySharePct = loan.principalPercent,
                        secondaryShareLabel = stringResource(R.string.finance_interest_label),
                        secondarySharePct = loan.interestPercent,
                        kpiLeftTitle = stringResource(R.string.finance_total_interest),
                        kpiLeftValue = currencyFmt.format(loan.totalInterest),
                        kpiRightTitle = stringResource(R.string.finance_total_payment),
                        kpiRightValue = currencyFmt.format(loan.totalPayment),
                        onCopy = { onCopyValue(currencyFmt.format(loan.monthlyEmi)) },
                        onSendToCalc = { onSendToCalculator(loan.monthlyEmi) },
                        onShareCard = {
                            onShareSummary(
                                SummaryCardBuilders.fromLoan(
                                    principal = principalVal,
                                    annualRate = rateVal,
                                    tenureText = "${state.loanTenureText} $tenureUnit",
                                    result = loan
                                )
                            )
                        }
                    )
                }

                item {
                    LoanAmortizationChartCard(
                        schedule = loan.schedule,
                        initialPrincipal = state.loanPrincipalText.toDoubleOrNull() ?: loan.totalPayment,
                        currencyFmt = currencyFmt
                    )
                }

                item {
                    FinanceScheduleCard(
                        title = stringResource(R.string.finance_amortization_schedule),
                        expanded = showSchedule,
                        onToggle = { showSchedule = !showSchedule },
                        col1 = "Yr",
                        col2 = "Principal",
                        col3 = "Interest",
                        col4 = "Balance",
                        rows = loan.schedule.map {
                            listOf(
                                "${it.year}",
                                currencyFmt.format(it.principalPaid),
                                currencyFmt.format(it.interestPaid),
                                currencyFmt.format(it.endingBalance)
                            )
                        }
                    )
                }
            }
        } else if (state.financeMode == FinanceMode.LOAN_COMPARE) {
            item {
                LoanOfferInputCard(
                    title = stringResource(R.string.finance_offer_a),
                    accentColor = MaterialTheme.colorScheme.primary,
                    principalText = state.loanPrincipalText,
                    rateText = state.loanRateText,
                    tenureText = state.loanTenureText,
                    tenureInYears = state.loanTenureInYears,
                    onPrincipalChanged = onLoanPrincipalChanged,
                    onRateChanged = onLoanRateChanged,
                    onTenureChanged = onLoanTenureChanged,
                    onToggleTenureUnit = onToggleLoanTenureUnit,
                    tagPrefix = "compare_a"
                )
            }

            item {
                LoanOfferInputCard(
                    title = stringResource(R.string.finance_offer_b),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    principalText = state.loanBPrincipalText,
                    rateText = state.loanBRateText,
                    tenureText = state.loanBTenureText,
                    tenureInYears = state.loanBTenureInYears,
                    onPrincipalChanged = onLoanBPrincipalChanged,
                    onRateChanged = onLoanBRateChanged,
                    onTenureChanged = onLoanBTenureChanged,
                    onToggleTenureUnit = onToggleLoanBTenureUnit,
                    tagPrefix = "compare_b"
                )
            }

            state.loanComparisonResult?.let { cmp ->
                item {
                    LoanComparisonSummaryCard(
                        comparison = cmp,
                        currencyFmt = currencyFmt,
                        onCopySavings = { onCopyValue(currencyFmt.format(cmp.totalInterestDiff)) },
                        onSendBetterEmi = {
                            val emi = if (cmp.cheaperOffer == "B") cmp.offerB.monthlyEmi else cmp.offerA.monthlyEmi
                            onSendToCalculator(emi)
                        },
                        onShareCard = {
                            onShareSummary(SummaryCardBuilders.fromLoanComparison(cmp))
                        }
                    )
                }

                item {
                    LoanComparisonChartCard(
                        comparison = cmp,
                        currencyFmt = currencyFmt
                    )
                }
            }
        } else if (state.financeMode == FinanceMode.COMPOUND_INTEREST) {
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
                            OutlinedTextField(
                                value = state.ciPrincipalText,
                                onValueChange = onCiPrincipalChanged,
                                label = { Text(stringResource(R.string.finance_initial_deposit)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ci_principal_input")
                            )
                            OutlinedTextField(
                                value = state.ciMonthlyText,
                                onValueChange = onCiMonthlyChanged,
                                label = { Text(stringResource(R.string.finance_monthly_deposit)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ci_monthly_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = state.ciRateText,
                                onValueChange = onCiRateChanged,
                                label = { Text(stringResource(R.string.finance_interest_rate)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ci_rate_input")
                            )
                            OutlinedTextField(
                                value = state.ciYearsText,
                                onValueChange = onCiYearsChanged,
                                label = { Text(stringResource(R.string.finance_tenure_years)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ci_years_input")
                            )
                        }

                        Text(
                            text = stringResource(R.string.finance_compounding_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CompoundFrequency.entries.forEach { freq ->
                                val selected = freq == state.ciFrequency
                                Surface(
                                    onClick = { onSelectCiFrequency(freq) },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = freq.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            state.compoundResult?.let { ci ->
                item {
                    val initP = state.ciPrincipalText.toDoubleOrNull() ?: 0.0
                    val monthlyDep = state.ciMonthlyText.toDoubleOrNull() ?: 0.0
                    val ciRate = state.ciRateText.toDoubleOrNull() ?: 0.0
                    val ciYears = state.ciYearsText.toIntOrNull() ?: 1
                    FinanceHeroCard(
                        headlineLabel = stringResource(R.string.finance_future_value),
                        headlineValue = currencyFmt.format(ci.futureValue),
                        primaryShareLabel = stringResource(R.string.finance_contributions_label),
                        primarySharePct = ci.principalPercent,
                        secondaryShareLabel = stringResource(R.string.finance_interest_earned),
                        secondarySharePct = ci.interestPercent,
                        kpiLeftTitle = stringResource(R.string.finance_contributions_label),
                        kpiLeftValue = currencyFmt.format(ci.totalContributions),
                        kpiRightTitle = "${stringResource(R.string.finance_interest_earned)} (${String.format(Locale.US, "%.2f", ci.effectiveAnnualYieldPercent)}% APY)",
                        kpiRightValue = currencyFmt.format(ci.totalInterest),
                        onCopy = { onCopyValue(currencyFmt.format(ci.futureValue)) },
                        onSendToCalc = { onSendToCalculator(ci.futureValue) },
                        onShareCard = {
                            onShareSummary(
                                SummaryCardBuilders.fromCompoundInterest(
                                    initialPrincipal = initP,
                                    monthlyDeposit = monthlyDep,
                                    annualRate = ciRate,
                                    years = ciYears,
                                    frequencyLabel = state.ciFrequency.label,
                                    result = ci
                                )
                            )
                        }
                    )
                }

                item {
                    CompoundGrowthChartCard(
                        schedule = ci.schedule,
                        currencyFmt = currencyFmt
                    )
                }

                item {
                    FinanceScheduleCard(
                        title = stringResource(R.string.finance_growth_schedule),
                        expanded = showSchedule,
                        onToggle = { showSchedule = !showSchedule },
                        col1 = "Yr",
                        col2 = "Invested",
                        col3 = "Interest",
                        col4 = "Balance",
                        rows = ci.schedule.map {
                            listOf(
                                "${it.year}",
                                currencyFmt.format(it.totalContributed),
                                currencyFmt.format(it.interestEarned),
                                currencyFmt.format(it.balance)
                            )
                        }
                    )
                }
            }
        } else {
            // SIP Calculator Mode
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
                            OutlinedTextField(
                                value = state.sipMonthlyText,
                                onValueChange = onSipMonthlyChanged,
                                label = { Text(stringResource(R.string.finance_sip_monthly)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sip_monthly_input")
                            )
                            OutlinedTextField(
                                value = state.sipRateText,
                                onValueChange = onSipRateChanged,
                                label = { Text(stringResource(R.string.finance_sip_return_rate)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sip_rate_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = state.sipYearsText,
                                onValueChange = onSipYearsChanged,
                                label = { Text(stringResource(R.string.finance_tenure_years)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sip_years_input")
                            )
                            OutlinedTextField(
                                value = state.sipStepUpText,
                                onValueChange = onSipStepUpChanged,
                                label = { Text(stringResource(R.string.finance_sip_step_up)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sip_step_up_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("0", "5", "10", "15").forEach { pct ->
                                val selected = state.sipStepUpText == pct
                                Surface(
                                    onClick = { onSipStepUpChanged(pct) },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 36.dp)
                                        .testTag("sip_step_up_preset_$pct")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (pct == "0") "No Step" else "+$pct%/yr",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            state.sipResult?.let { sip ->
                item {
                    val monthlyVal = state.sipMonthlyText.toDoubleOrNull() ?: 0.0
                    val rateVal = state.sipRateText.toDoubleOrNull() ?: 0.0
                    val yearsVal = state.sipYearsText.toIntOrNull() ?: 1
                    val stepUpVal = state.sipStepUpText.toDoubleOrNull() ?: 0.0
                    FinanceHeroCard(
                        headlineLabel = stringResource(R.string.finance_sip_maturity_value),
                        headlineValue = currencyFmt.format(sip.maturityValue),
                        primaryShareLabel = stringResource(R.string.finance_sip_invested),
                        primarySharePct = sip.investedPercent,
                        secondaryShareLabel = stringResource(R.string.finance_sip_returns),
                        secondarySharePct = sip.returnsPercent,
                        kpiLeftTitle = stringResource(R.string.finance_sip_invested),
                        kpiLeftValue = currencyFmt.format(sip.totalInvested),
                        kpiRightTitle = "${stringResource(R.string.finance_sip_returns)} (+${String.format(Locale.US, "%.1f", sip.wealthGainPercent)}%)",
                        kpiRightValue = currencyFmt.format(sip.estimatedReturns),
                        onCopy = { onCopyValue(currencyFmt.format(sip.maturityValue)) },
                        onSendToCalc = { onSendToCalculator(sip.maturityValue) },
                        onShareCard = {
                            onShareSummary(
                                SummaryCardBuilders.fromSip(
                                    monthlyInvestment = monthlyVal,
                                    annualReturnPercent = rateVal,
                                    years = yearsVal,
                                    annualStepUpPercent = stepUpVal,
                                    result = sip
                                )
                            )
                        }
                    )
                }

                item {
                    SipGrowthChartCard(
                        schedule = sip.schedule,
                        currencyFmt = currencyFmt
                    )
                }

                item {
                    FinanceScheduleCard(
                        title = stringResource(R.string.finance_sip_schedule),
                        expanded = showSchedule,
                        onToggle = { showSchedule = !showSchedule },
                        col1 = "Yr",
                        col2 = "Invested",
                        col3 = "Returns",
                        col4 = "Value",
                        rows = sip.schedule.map {
                            listOf(
                                "${it.year}",
                                currencyFmt.format(it.totalInvested),
                                currencyFmt.format(it.estimatedReturns),
                                currencyFmt.format(it.totalValue)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoanOfferInputCard(
    title: String,
    accentColor: Color,
    principalText: String,
    rateText: String,
    tenureText: String,
    tenureInYears: Boolean,
    onPrincipalChanged: (String) -> Unit,
    onRateChanged: (String) -> Unit,
    onTenureChanged: (String) -> Unit,
    onToggleTenureUnit: (Boolean) -> Unit,
    tagPrefix: String
) {
    val calcColors = LocalCalcColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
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
                    color = accentColor
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = { onToggleTenureUnit(true) },
                        shape = RoundedCornerShape(50),
                        color = if (tenureInYears) accentColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = stringResource(R.string.finance_unit_years),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (tenureInYears) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        onClick = { onToggleTenureUnit(false) },
                        shape = RoundedCornerShape(50),
                        color = if (!tenureInYears) accentColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = stringResource(R.string.finance_unit_months),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!tenureInYears) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = principalText,
                    onValueChange = onPrincipalChanged,
                    label = { Text(stringResource(R.string.finance_principal_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("${tagPrefix}_principal")
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = onRateChanged,
                    label = { Text("Rate %") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("${tagPrefix}_rate")
                )
                OutlinedTextField(
                    value = tenureText,
                    onValueChange = onTenureChanged,
                    label = { Text(if (tenureInYears) "Yrs" else "Mos") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("${tagPrefix}_tenure")
                )
            }
        }
    }
}

@Composable
private fun LoanComparisonSummaryCard(
    comparison: com.example.domain.LoanComparisonResult,
    currencyFmt: NumberFormat,
    onCopySavings: () -> Unit,
    onSendBetterEmi: () -> Unit,
    onShareCard: () -> Unit
) {
    val calcColors = LocalCalcColors.current
    val winnerLabel = when (comparison.cheaperOffer) {
        "A" -> stringResource(R.string.finance_offer_a_wins, currencyFmt.format(comparison.totalPaymentDiff))
        "B" -> stringResource(R.string.finance_offer_b_wins, currencyFmt.format(comparison.totalPaymentDiff))
        else -> stringResource(R.string.finance_offers_equal)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("loan_comparison_card")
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
                    color = calcColors.positiveAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, calcColors.positiveAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = winnerLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = calcColors.positiveAccent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSendBetterEmi, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = stringResource(R.string.cd_send_to_calc),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = onCopySavings, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onShareCard,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("finance_compare_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.share_summary_card),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Header columns
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Metric", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                Text(stringResource(R.string.finance_offer_a), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                Text(stringResource(R.string.finance_offer_b), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            }
            HorizontalDivider(color = calcColors.subtleDivider)

            ComparisonMetricRow(
                label = stringResource(R.string.finance_monthly_emi),
                valA = currencyFmt.format(comparison.offerA.monthlyEmi),
                valB = currencyFmt.format(comparison.offerB.monthlyEmi),
                highlightA = comparison.offerA.monthlyEmi < comparison.offerB.monthlyEmi
            )
            ComparisonMetricRow(
                label = stringResource(R.string.finance_total_interest),
                valA = currencyFmt.format(comparison.offerA.totalInterest),
                valB = currencyFmt.format(comparison.offerB.totalInterest),
                highlightA = comparison.offerA.totalInterest < comparison.offerB.totalInterest
            )
            ComparisonMetricRow(
                label = stringResource(R.string.finance_total_payment),
                valA = currencyFmt.format(comparison.offerA.totalPayment),
                valB = currencyFmt.format(comparison.offerB.totalPayment),
                highlightA = comparison.offerA.totalPayment < comparison.offerB.totalPayment
            )
        }
    }
}

@Composable
private fun ComparisonMetricRow(
    label: String,
    valA: String,
    valB: String,
    highlightA: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.9f)
        )
        Text(
            text = valA,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (highlightA) FontWeight.Bold else FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valB,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (!highlightA) FontWeight.Bold else FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun FinanceHeroCard(
    headlineLabel: String,
    headlineValue: String,
    primaryShareLabel: String,
    primarySharePct: Double,
    secondaryShareLabel: String,
    secondarySharePct: Double,
    kpiLeftTitle: String,
    kpiLeftValue: String,
    kpiRightTitle: String,
    kpiRightValue: String,
    onCopy: () -> Unit,
    onSendToCalc: () -> Unit,
    onShareCard: () -> Unit
) {
    val calcColors = LocalCalcColors.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(calcColors.displayGlowPrimary, Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.25f),
                            radius = size.maxDimension * 0.65f
                        )
                    )
                }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headlineLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = headlineValue,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("finance_hero_value")
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSendToCalc,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = stringResource(R.string.cd_send_to_calc),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onShareCard,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("finance_hero_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.share_summary_card),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Principal vs Interest breakdown bar
            val pWeight = primarySharePct.toFloat().coerceIn(2f, 98f)
            val sWeight = secondarySharePct.toFloat().coerceIn(2f, 98f)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .weight(pWeight)
                            .height(10.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Box(
                        modifier = Modifier
                            .weight(sWeight)
                            .height(10.dp)
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$primaryShareLabel ${String.format(Locale.US, "%.1f", primarySharePct)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$secondaryShareLabel ${String.format(Locale.US, "%.1f", secondarySharePct)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = kpiLeftTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = kpiLeftValue,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = kpiRightTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = kpiRightValue,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceScheduleCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    col1: String,
    col2: String,
    col3: String,
    col4: String,
    rows: List<List<String>>
) {
    val calcColors = LocalCalcColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, calcColors.displayBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = onToggle,
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$title (${rows.size} yrs)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (expanded) {
                HorizontalDivider(color = calcColors.subtleDivider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(col1, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.5f))
                    Text(col2, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    Text(col3, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    Text(col4, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
                }
                rows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(row[0], style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.5f))
                        Text(row[1], style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        Text(row[2], style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp), color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        Text(row[3], style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp), color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
