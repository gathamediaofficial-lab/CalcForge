package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.domain.ActivityLevel
import com.example.domain.BiologicalSex
import com.example.domain.BillSplitResult
import com.example.domain.CompoundInterestResult
import com.example.domain.DateCalculatorEngine
import com.example.domain.DateDiffResult
import com.example.domain.DateOffsetUnit
import com.example.domain.DiscountResult
import com.example.domain.FinanceCalculatorEngine
import com.example.domain.FitnessGoal
import com.example.domain.HealthCalculatorEngine
import com.example.domain.HealthMetricsResult
import com.example.domain.LoanComparisonResult
import com.example.domain.LoanResult
import com.example.domain.MacroPlanResult
import com.example.domain.MarginResult
import com.example.domain.RetailCalculatorEngine
import com.example.domain.SipResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ToolsSubTab {
    DATE, HEALTH, FINANCE, RETAIL
}

enum class RetailMode {
    BILL_SPLIT, DISCOUNT, MARGIN
}

enum class FinanceMode {
    LOAN_EMI, LOAN_COMPARE, COMPOUND_INTEREST, SIP_CALCULATOR
}

enum class CompoundFrequency(val label: String, val perYear: Int) {
    MONTHLY("Monthly", 12),
    QUARTERLY("Quarterly", 4),
    SEMI_ANNUALLY("Half-Yr", 2),
    ANNUALLY("Annual", 1)
}

enum class DateCalcMode {
    BETWEEN_DATES, ADD_SUBTRACT
}

enum class DatePickerTarget {
    START, END, OFFSET_BASE
}

data class ToolsUiState(
    val activeTab: ToolsSubTab = ToolsSubTab.DATE,
    // Date Calculator
    val dateCalcMode: DateCalcMode = DateCalcMode.BETWEEN_DATES,
    val startDateMillis: Long = DateCalculatorEngine.todayUtcMillis(),
    val endDateMillis: Long = DateCalculatorEngine.addOffset(
        DateCalculatorEngine.todayUtcMillis(), 30, DateOffsetUnit.DAYS
    ),
    val includeEndDate: Boolean = false,
    val dateDiff: DateDiffResult = DateCalculatorEngine.daysBetween(
        DateCalculatorEngine.todayUtcMillis(),
        DateCalculatorEngine.addOffset(DateCalculatorEngine.todayUtcMillis(), 30, DateOffsetUnit.DAYS),
        false
    ),
    val offsetBaseMillis: Long = DateCalculatorEngine.todayUtcMillis(),
    val offsetAmountText: String = "45",
    val offsetUnit: DateOffsetUnit = DateOffsetUnit.DAYS,
    val isSubtractOffset: Boolean = false,
    val offsetResultMillis: Long = DateCalculatorEngine.addOffset(
        DateCalculatorEngine.todayUtcMillis(), 45, DateOffsetUnit.DAYS, false
    ),
    val activeDatePicker: DatePickerTarget? = null,
    // Health Calculator
    val useMetricUnits: Boolean = true,
    val sex: BiologicalSex = BiologicalSex.MALE,
    val ageText: String = "28",
    val heightPrimaryText: String = "175", // cm when metric, feet when imperial
    val heightInchesText: String = "9",    // inches when imperial
    val weightText: String = "72",         // kg when metric, lb when imperial
    val waistText: String = "82",          // cm or in
    val neckText: String = "38",           // cm or in
    val hipText: String = "96",            // cm or in (female US Navy)
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val fitnessGoal: FitnessGoal = FitnessGoal.MAINTAIN,
    val healthResult: HealthMetricsResult? = null,
    val macroPlan: MacroPlanResult? = null,
    // Finance Calculators
    val financeMode: FinanceMode = FinanceMode.LOAN_EMI,
    val loanPrincipalText: String = "250000",
    val loanRateText: String = "6.5",
    val loanTenureText: String = "20",
    val loanTenureInYears: Boolean = true,
    val loanResult: LoanResult? = null,
    val loanBPrincipalText: String = "250000",
    val loanBRateText: String = "5.8",
    val loanBTenureText: String = "15",
    val loanBTenureInYears: Boolean = true,
    val loanComparisonResult: LoanComparisonResult? = null,
    val ciPrincipalText: String = "10000",
    val ciMonthlyText: String = "500",
    val ciRateText: String = "8.0",
    val ciYearsText: String = "15",
    val ciFrequency: CompoundFrequency = CompoundFrequency.MONTHLY,
    val compoundResult: CompoundInterestResult? = null,
    val sipMonthlyText: String = "5000",
    val sipRateText: String = "12.0",
    val sipYearsText: String = "10",
    val sipStepUpText: String = "0",
    val sipResult: SipResult? = null,
    // Retail & Quick Money Calculators
    val retailMode: RetailMode = RetailMode.BILL_SPLIT,
    val billAmountText: String = "120",
    val tipPercentText: String = "15",
    val billTaxPercentText: String = "8",
    val splitPeopleCount: Int = 3,
    val billSplitResult: BillSplitResult? = null,
    val discountPriceText: String = "150",
    val discountPercentText: String = "25",
    val extraDiscountPercentText: String = "10",
    val discountTaxPercentText: String = "0",
    val discountResult: DiscountResult? = null,
    val marginFromTargetMode: Boolean = false,
    val marginCostText: String = "60",
    val marginSellingText: String = "100",
    val marginTargetPctText: String = "40",
    val marginResult: MarginResult? = null
)

class ToolsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        recomputeRetail(recomputeSip(recomputeCompound(recomputeLoan(recomputeHealth(ToolsUiState())))))
    )
    val uiState: StateFlow<ToolsUiState> = _uiState.asStateFlow()

    fun selectTab(tab: ToolsSubTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    // --- Date Calculator Actions ---

    fun selectDateMode(mode: DateCalcMode) {
        _uiState.update { it.copy(dateCalcMode = mode) }
    }

    fun openDatePicker(target: DatePickerTarget) {
        _uiState.update { it.copy(activeDatePicker = target) }
    }

    fun dismissDatePicker() {
        _uiState.update { it.copy(activeDatePicker = null) }
    }

    fun onDatePicked(utcMillis: Long) {
        val normalized = DateCalculatorEngine.normalizeToUtcMidnight(utcMillis)
        _uiState.update { state ->
            when (state.activeDatePicker) {
                DatePickerTarget.START -> recomputeDateDiff(
                    state.copy(startDateMillis = normalized, activeDatePicker = null)
                )
                DatePickerTarget.END -> recomputeDateDiff(
                    state.copy(endDateMillis = normalized, activeDatePicker = null)
                )
                DatePickerTarget.OFFSET_BASE -> recomputeOffset(
                    state.copy(offsetBaseMillis = normalized, activeDatePicker = null)
                )
                null -> state
            }
        }
    }

    fun swapDates() {
        _uiState.update { state ->
            recomputeDateDiff(
                state.copy(
                    startDateMillis = state.endDateMillis,
                    endDateMillis = state.startDateMillis
                )
            )
        }
    }

    fun toggleIncludeEndDate() {
        _uiState.update { state ->
            recomputeDateDiff(state.copy(includeEndDate = !state.includeEndDate))
        }
    }

    fun applyQuickDateRange(amount: Int, unit: DateOffsetUnit) {
        val today = DateCalculatorEngine.todayUtcMillis()
        val end = DateCalculatorEngine.addOffset(today, amount, unit, subtract = false)
        _uiState.update { state ->
            recomputeDateDiff(state.copy(startDateMillis = today, endDateMillis = end))
        }
    }

    fun onOffsetAmountChanged(value: String) {
        val filtered = value.filter { it.isDigit() }.take(5)
        _uiState.update { state ->
            recomputeOffset(state.copy(offsetAmountText = filtered))
        }
    }

    fun selectOffsetUnit(unit: DateOffsetUnit) {
        _uiState.update { state ->
            recomputeOffset(state.copy(offsetUnit = unit))
        }
    }

    fun setSubtractOffset(subtract: Boolean) {
        _uiState.update { state ->
            recomputeOffset(state.copy(isSubtractOffset = subtract))
        }
    }

    private fun recomputeDateDiff(state: ToolsUiState): ToolsUiState {
        return state.copy(
            dateDiff = DateCalculatorEngine.daysBetween(
                state.startDateMillis,
                state.endDateMillis,
                state.includeEndDate
            )
        )
    }

    private fun recomputeOffset(state: ToolsUiState): ToolsUiState {
        val amount = state.offsetAmountText.toIntOrNull() ?: 0
        return state.copy(
            offsetResultMillis = DateCalculatorEngine.addOffset(
                state.offsetBaseMillis,
                amount,
                state.offsetUnit,
                state.isSubtractOffset
            )
        )
    }

    // --- Health Calculator Actions ---

    fun toggleUnitSystem(metric: Boolean) {
        _uiState.update { state ->
            if (state.useMetricUnits == metric) return@update state
            if (metric) {
                // Convert imperial inputs to metric
                val ft = state.heightPrimaryText.toDoubleOrNull() ?: 5.0
                val inches = state.heightInchesText.toDoubleOrNull() ?: 9.0
                val cm = ((ft * 12.0 + inches) * 2.54).toInt().toString()
                val kg = state.weightText.toDoubleOrNull()?.let { String.format(java.util.Locale.US, "%.1f", it * 0.45359237) } ?: "72"
                val waistCm = state.waistText.toDoubleOrNull()?.let { String.format(java.util.Locale.US, "%.1f", it * 2.54) } ?: ""
                val neckCm = state.neckText.toDoubleOrNull()?.let { String.format(java.util.Locale.US, "%.1f", it * 2.54) } ?: ""
                val hipCm = state.hipText.toDoubleOrNull()?.let { String.format(java.util.Locale.US, "%.1f", it * 2.54) } ?: ""
                recomputeHealth(
                    state.copy(
                        useMetricUnits = true,
                        heightPrimaryText = cm,
                        weightText = kg,
                        waistText = waistCm,
                        neckText = neckCm,
                        hipText = hipCm
                    )
                )
            } else {
                // Convert metric inputs to imperial
                val cm = state.heightPrimaryText.toDoubleOrNull() ?: 175.0
                val totalIn = cm / 2.54
                val ft = (totalIn / 12.0).toInt()
                val remIn = (totalIn - ft * 12.0).toInt()
                val lb = state.weightText.toDoubleOrNull()?.let { String.format(java.util.Locale.US, "%.1f", it / 0.45359237) } ?: "158"
                val waistIn = state.waistText.toDoubleOrNull()?.let { String.format(java.util.Locale.US, "%.1f", it / 2.54) } ?: ""
                val neckIn = state.neckText.toDoubleOrNull()?.let { String.format(java.util.Locale.US, "%.1f", it / 2.54) } ?: ""
                val hipIn = state.hipText.toDoubleOrNull()?.let { String.format(java.util.Locale.US, "%.1f", it / 2.54) } ?: ""
                recomputeHealth(
                    state.copy(
                        useMetricUnits = false,
                        heightPrimaryText = ft.toString(),
                        heightInchesText = remIn.toString(),
                        weightText = lb,
                        waistText = waistIn,
                        neckText = neckIn,
                        hipText = hipIn
                    )
                )
            }
        }
    }

    fun selectSex(sex: BiologicalSex) {
        _uiState.update { recomputeHealth(it.copy(sex = sex)) }
    }

    fun selectActivityLevel(level: ActivityLevel) {
        _uiState.update { recomputeHealth(it.copy(activityLevel = level)) }
    }

    fun selectFitnessGoal(goal: FitnessGoal) {
        _uiState.update { recomputeHealth(it.copy(fitnessGoal = goal)) }
    }

    fun onAgeChanged(value: String) {
        val clean = value.filter { it.isDigit() }.take(3)
        _uiState.update { recomputeHealth(it.copy(ageText = clean)) }
    }

    fun onHeightPrimaryChanged(value: String) {
        val clean = sanitizeDecimal(value, 5)
        _uiState.update { recomputeHealth(it.copy(heightPrimaryText = clean)) }
    }

    fun onHeightInchesChanged(value: String) {
        val clean = sanitizeDecimal(value, 4)
        _uiState.update { recomputeHealth(it.copy(heightInchesText = clean)) }
    }

    fun onWeightChanged(value: String) {
        val clean = sanitizeDecimal(value, 6)
        _uiState.update { recomputeHealth(it.copy(weightText = clean)) }
    }

    fun onWaistChanged(value: String) {
        val clean = sanitizeDecimal(value, 5)
        _uiState.update { recomputeHealth(it.copy(waistText = clean)) }
    }

    fun onNeckChanged(value: String) {
        val clean = sanitizeDecimal(value, 5)
        _uiState.update { recomputeHealth(it.copy(neckText = clean)) }
    }

    fun onHipChanged(value: String) {
        val clean = sanitizeDecimal(value, 5)
        _uiState.update { recomputeHealth(it.copy(hipText = clean)) }
    }

    private fun sanitizeDecimal(raw: String, maxLen: Int): String {
        var dotSeen = false
        return buildString {
            for (c in raw) {
                if (length >= maxLen) break
                if (c.isDigit()) {
                    append(c)
                } else if (c == '.' && !dotSeen) {
                    dotSeen = true
                    append(c)
                }
            }
        }
    }

    private fun recomputeHealth(state: ToolsUiState): ToolsUiState {
        val age = state.ageText.toIntOrNull() ?: return state.copy(healthResult = null, macroPlan = null)
        val heightCm = if (state.useMetricUnits) {
            state.heightPrimaryText.toDoubleOrNull() ?: return state.copy(healthResult = null, macroPlan = null)
        } else {
            val ft = state.heightPrimaryText.toDoubleOrNull() ?: 0.0
            val inches = state.heightInchesText.toDoubleOrNull() ?: 0.0
            (ft * 12.0 + inches) * 2.54
        }
        val weightKg = if (state.useMetricUnits) {
            state.weightText.toDoubleOrNull() ?: return state.copy(healthResult = null, macroPlan = null)
        } else {
            (state.weightText.toDoubleOrNull() ?: return state.copy(healthResult = null, macroPlan = null)) * 0.45359237
        }
        val lenFactor = if (state.useMetricUnits) 1.0 else 2.54
        val waistCm = state.waistText.toDoubleOrNull()?.times(lenFactor)
        val neckCm = state.neckText.toDoubleOrNull()?.times(lenFactor)
        val hipCm = state.hipText.toDoubleOrNull()?.times(lenFactor)

        val result = HealthCalculatorEngine.calculate(
            sex = state.sex,
            ageYears = age,
            heightCm = heightCm,
            weightKg = weightKg,
            waistCm = waistCm,
            neckCm = neckCm,
            hipCm = hipCm,
            activityLevel = state.activityLevel
        )
        val macro = result?.let {
            HealthCalculatorEngine.calculateMacroPlan(
                tdeeKcal = it.tdeeKcal,
                weightKg = weightKg,
                goal = state.fitnessGoal
            )
        }
        return state.copy(healthResult = result, macroPlan = macro)
    }

    // --- Finance Calculator Actions ---

    fun selectFinanceMode(mode: FinanceMode) {
        _uiState.update { it.copy(financeMode = mode) }
    }

    fun onLoanPrincipalChanged(value: String) {
        val clean = sanitizeDecimal(value, 10)
        _uiState.update { recomputeLoan(it.copy(loanPrincipalText = clean)) }
    }

    fun onLoanRateChanged(value: String) {
        val clean = sanitizeDecimal(value, 6)
        _uiState.update { recomputeLoan(it.copy(loanRateText = clean)) }
    }

    fun onLoanTenureChanged(value: String) {
        val clean = value.filter { it.isDigit() }.take(3)
        _uiState.update { recomputeLoan(it.copy(loanTenureText = clean)) }
    }

    fun toggleLoanTenureUnit(inYears: Boolean) {
        _uiState.update { state ->
            if (state.loanTenureInYears == inYears) return@update state
            val current = state.loanTenureText.toIntOrNull() ?: 1
            val converted = if (inYears) (current / 12).coerceAtLeast(1) else (current * 12).coerceAtMost(600)
            recomputeLoan(state.copy(loanTenureInYears = inYears, loanTenureText = converted.toString()))
        }
    }

    fun onLoanBPrincipalChanged(value: String) {
        val clean = sanitizeDecimal(value, 10)
        _uiState.update { recomputeLoan(it.copy(loanBPrincipalText = clean)) }
    }

    fun onLoanBRateChanged(value: String) {
        val clean = sanitizeDecimal(value, 6)
        _uiState.update { recomputeLoan(it.copy(loanBRateText = clean)) }
    }

    fun onLoanBTenureChanged(value: String) {
        val clean = value.filter { it.isDigit() }.take(3)
        _uiState.update { recomputeLoan(it.copy(loanBTenureText = clean)) }
    }

    fun toggleLoanBTenureUnit(inYears: Boolean) {
        _uiState.update { state ->
            if (state.loanBTenureInYears == inYears) return@update state
            val current = state.loanBTenureText.toIntOrNull() ?: 1
            val converted = if (inYears) (current / 12).coerceAtLeast(1) else (current * 12).coerceAtMost(600)
            recomputeLoan(state.copy(loanBTenureInYears = inYears, loanBTenureText = converted.toString()))
        }
    }

    fun onCiPrincipalChanged(value: String) {
        val clean = sanitizeDecimal(value, 10)
        _uiState.update { recomputeCompound(it.copy(ciPrincipalText = clean)) }
    }

    fun onCiMonthlyChanged(value: String) {
        val clean = sanitizeDecimal(value, 8)
        _uiState.update { recomputeCompound(it.copy(ciMonthlyText = clean)) }
    }

    fun onCiRateChanged(value: String) {
        val clean = sanitizeDecimal(value, 6)
        _uiState.update { recomputeCompound(it.copy(ciRateText = clean)) }
    }

    fun onCiYearsChanged(value: String) {
        val clean = value.filter { it.isDigit() }.take(2)
        _uiState.update { recomputeCompound(it.copy(ciYearsText = clean)) }
    }

    fun selectCiFrequency(frequency: CompoundFrequency) {
        _uiState.update { recomputeCompound(it.copy(ciFrequency = frequency)) }
    }

    fun onSipMonthlyChanged(value: String) {
        val clean = sanitizeDecimal(value, 10)
        _uiState.update { recomputeSip(it.copy(sipMonthlyText = clean)) }
    }

    fun onSipRateChanged(value: String) {
        val clean = sanitizeDecimal(value, 6)
        _uiState.update { recomputeSip(it.copy(sipRateText = clean)) }
    }

    fun onSipYearsChanged(value: String) {
        val clean = value.filter { it.isDigit() }.take(2)
        _uiState.update { recomputeSip(it.copy(sipYearsText = clean)) }
    }

    fun onSipStepUpChanged(value: String) {
        val clean = sanitizeDecimal(value, 5)
        _uiState.update { recomputeSip(it.copy(sipStepUpText = clean)) }
    }

    private fun recomputeLoan(state: ToolsUiState): ToolsUiState {
        val principalA = state.loanPrincipalText.toDoubleOrNull()
        val rateA = state.loanRateText.toDoubleOrNull()
        val tenureARaw = state.loanTenureText.toIntOrNull()
        val monthsA = tenureARaw?.let { if (state.loanTenureInYears) it * 12 else it }

        val loanA = if (principalA != null && rateA != null && monthsA != null) {
            FinanceCalculatorEngine.calculateLoan(principalA, rateA, monthsA)
        } else null

        val principalB = state.loanBPrincipalText.toDoubleOrNull()
        val rateB = state.loanBRateText.toDoubleOrNull()
        val tenureBRaw = state.loanBTenureText.toIntOrNull()
        val monthsB = tenureBRaw?.let { if (state.loanBTenureInYears) it * 12 else it }

        val comparison = if (principalA != null && rateA != null && monthsA != null &&
            principalB != null && rateB != null && monthsB != null
        ) {
            FinanceCalculatorEngine.compareLoans(
                principalA = principalA,
                rateA = rateA,
                monthsA = monthsA,
                principalB = principalB,
                rateB = rateB,
                monthsB = monthsB
            )
        } else null

        return state.copy(loanResult = loanA, loanComparisonResult = comparison)
    }

    private fun recomputeCompound(state: ToolsUiState): ToolsUiState {
        val principal = state.ciPrincipalText.toDoubleOrNull() ?: 0.0
        val monthly = state.ciMonthlyText.toDoubleOrNull() ?: 0.0
        val rate = state.ciRateText.toDoubleOrNull() ?: return state.copy(compoundResult = null)
        val years = state.ciYearsText.toIntOrNull() ?: return state.copy(compoundResult = null)
        return state.copy(
            compoundResult = FinanceCalculatorEngine.calculateCompoundInterest(
                initialPrincipal = principal,
                monthlyContribution = monthly,
                annualRatePercent = rate,
                years = years,
                compoundsPerYear = state.ciFrequency.perYear
            )
        )
    }

    private fun recomputeSip(state: ToolsUiState): ToolsUiState {
        val monthly = state.sipMonthlyText.toDoubleOrNull() ?: return state.copy(sipResult = null)
        val rate = state.sipRateText.toDoubleOrNull() ?: return state.copy(sipResult = null)
        val years = state.sipYearsText.toIntOrNull() ?: return state.copy(sipResult = null)
        val stepUp = state.sipStepUpText.toDoubleOrNull() ?: 0.0
        return state.copy(
            sipResult = FinanceCalculatorEngine.calculateSip(
                monthlyInvestment = monthly,
                annualReturnPercent = rate,
                years = years,
                annualStepUpPercent = stepUp
            )
        )
    }

    // --- Retail & Quick Money Actions ---

    fun selectRetailMode(mode: RetailMode) {
        _uiState.update { it.copy(retailMode = mode) }
    }

    fun onBillAmountChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(billAmountText = sanitizeDecimal(value, 10))) }
    }

    fun onTipPercentChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(tipPercentText = sanitizeDecimal(value, 6))) }
    }

    fun onBillTaxPercentChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(billTaxPercentText = sanitizeDecimal(value, 6))) }
    }

    fun onSplitPeopleChanged(delta: Int) {
        _uiState.update { state ->
            val next = (state.splitPeopleCount + delta).coerceIn(1, 50)
            recomputeRetail(state.copy(splitPeopleCount = next))
        }
    }

    fun onDiscountPriceChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(discountPriceText = sanitizeDecimal(value, 10))) }
    }

    fun onDiscountPercentChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(discountPercentText = sanitizeDecimal(value, 6))) }
    }

    fun onExtraDiscountPercentChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(extraDiscountPercentText = sanitizeDecimal(value, 6))) }
    }

    fun onDiscountTaxPercentChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(discountTaxPercentText = sanitizeDecimal(value, 6))) }
    }

    fun toggleMarginTargetMode(fromTarget: Boolean) {
        _uiState.update { recomputeRetail(it.copy(marginFromTargetMode = fromTarget)) }
    }

    fun onMarginCostChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(marginCostText = sanitizeDecimal(value, 10))) }
    }

    fun onMarginSellingChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(marginSellingText = sanitizeDecimal(value, 10))) }
    }

    fun onMarginTargetPctChanged(value: String) {
        _uiState.update { recomputeRetail(it.copy(marginTargetPctText = sanitizeDecimal(value, 6))) }
    }

    private fun recomputeRetail(state: ToolsUiState): ToolsUiState {
        val bill = state.billAmountText.toDoubleOrNull()
        val tip = state.tipPercentText.toDoubleOrNull() ?: 0.0
        val billTax = state.billTaxPercentText.toDoubleOrNull() ?: 0.0
        val splitRes = if (bill != null) {
            RetailCalculatorEngine.calculateBillSplit(bill, tip, billTax, state.splitPeopleCount)
        } else null

        val orig = state.discountPriceText.toDoubleOrNull()
        val disc1 = state.discountPercentText.toDoubleOrNull() ?: 0.0
        val disc2 = state.extraDiscountPercentText.toDoubleOrNull() ?: 0.0
        val discTax = state.discountTaxPercentText.toDoubleOrNull() ?: 0.0
        val discountRes = if (orig != null) {
            RetailCalculatorEngine.calculateDiscount(orig, disc1, disc2, discTax)
        } else null

        val cost = state.marginCostText.toDoubleOrNull()
        val marginRes = if (cost != null) {
            if (state.marginFromTargetMode) {
                val target = state.marginTargetPctText.toDoubleOrNull()
                if (target != null) RetailCalculatorEngine.calculateMarginFromTarget(cost, target) else null
            } else {
                val selling = state.marginSellingText.toDoubleOrNull()
                if (selling != null) RetailCalculatorEngine.calculateMargin(cost, selling) else null
            }
        } else null

        return state.copy(
            billSplitResult = splitRes,
            discountResult = discountRes,
            marginResult = marginRes
        )
    }
}
