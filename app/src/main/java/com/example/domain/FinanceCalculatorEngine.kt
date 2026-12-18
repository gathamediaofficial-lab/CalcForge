package com.example.domain

import kotlin.math.ceil
import kotlin.math.pow

data class AmortizationYearRow(
    val year: Int,
    val principalPaid: Double,
    val interestPaid: Double,
    val endingBalance: Double
)

data class LoanResult(
    val monthlyEmi: Double,
    val totalPayment: Double,
    val totalInterest: Double,
    val principalPercent: Double,
    val interestPercent: Double,
    val schedule: List<AmortizationYearRow>
)

data class CompoundYearRow(
    val year: Int,
    val totalContributed: Double,
    val interestEarned: Double,
    val balance: Double
)

data class CompoundInterestResult(
    val futureValue: Double,
    val totalContributions: Double,
    val totalInterest: Double,
    val effectiveAnnualYieldPercent: Double,
    val principalPercent: Double,
    val interestPercent: Double,
    val schedule: List<CompoundYearRow>
)

data class SipYearRow(
    val year: Int,
    val annualContribution: Double,
    val totalInvested: Double,
    val estimatedReturns: Double,
    val totalValue: Double
)

data class SipResult(
    val maturityValue: Double,
    val totalInvested: Double,
    val estimatedReturns: Double,
    val wealthGainPercent: Double,
    val investedPercent: Double,
    val returnsPercent: Double,
    val finalMonthlySip: Double,
    val schedule: List<SipYearRow>
)

object FinanceCalculatorEngine {

    fun calculateLoan(
        principal: Double,
        annualRatePercent: Double,
        tenureMonths: Int
    ): LoanResult? {
        if (!principal.isFinite() || !annualRatePercent.isFinite() ||
            principal <= 0.0 || annualRatePercent < 0.0 || tenureMonths <= 0 || tenureMonths > 600
        ) {
            return null
        }

        val monthlyRate = annualRatePercent / 1200.0
        val emi = if (monthlyRate == 0.0) {
            principal / tenureMonths
        } else {
            val factor = (1.0 + monthlyRate).pow(tenureMonths)
            principal * monthlyRate * factor / (factor - 1.0)
        }

        if (!emi.isFinite()) return null

        val totalPayment = emi * tenureMonths
        val totalInterest = (totalPayment - principal).coerceAtLeast(0.0)
        val principalPct = if (totalPayment > 0.0) (principal / totalPayment * 100.0) else 100.0
        val interestPct = (100.0 - principalPct).coerceAtLeast(0.0)

        // Yearly amortization schedule
        val schedule = mutableListOf<AmortizationYearRow>()
        var balance = principal
        var yearPrincipal = 0.0
        var yearInterest = 0.0

        for (month in 1..tenureMonths) {
            val interestForMonth = balance * monthlyRate
            val principalForMonth = (emi - interestForMonth).coerceAtMost(balance)
            balance = (balance - principalForMonth).coerceAtLeast(0.0)
            yearPrincipal += principalForMonth
            yearInterest += interestForMonth

            if (month % 12 == 0 || month == tenureMonths) {
                val yearIndex = ceil(month / 12.0).toInt()
                schedule.add(
                    AmortizationYearRow(
                        year = yearIndex,
                        principalPaid = yearPrincipal,
                        interestPaid = yearInterest,
                        endingBalance = balance
                    )
                )
                yearPrincipal = 0.0
                yearInterest = 0.0
            }
        }

        return LoanResult(
            monthlyEmi = emi,
            totalPayment = totalPayment,
            totalInterest = totalInterest,
            principalPercent = principalPct,
            interestPercent = interestPct,
            schedule = schedule
        )
    }

    fun calculateCompoundInterest(
        initialPrincipal: Double,
        monthlyContribution: Double,
        annualRatePercent: Double,
        years: Int,
        compoundsPerYear: Int = 12
    ): CompoundInterestResult? {
        if (!initialPrincipal.isFinite() || !monthlyContribution.isFinite() || !annualRatePercent.isFinite() ||
            initialPrincipal < 0.0 || monthlyContribution < 0.0 || annualRatePercent < 0.0 ||
            years <= 0 || years > 80 || compoundsPerYear <= 0
        ) {
            return null
        }
        if (initialPrincipal == 0.0 && monthlyContribution == 0.0) return null

        val r = annualRatePercent / 100.0
        // Convert compounding frequency to equivalent effective monthly growth rate
        val effectiveAnnualRate = if (r == 0.0) 0.0 else (1.0 + r / compoundsPerYear).pow(compoundsPerYear) - 1.0
        val effectiveMonthlyRate = if (effectiveAnnualRate == 0.0) 0.0 else (1.0 + effectiveAnnualRate).pow(1.0 / 12.0) - 1.0

        val schedule = mutableListOf<CompoundYearRow>()
        var balance = initialPrincipal
        var contributed = initialPrincipal

        for (year in 1..years) {
            for (month in 1..12) {
                balance = balance * (1.0 + effectiveMonthlyRate) + monthlyContribution
                contributed += monthlyContribution
            }
            schedule.add(
                CompoundYearRow(
                    year = year,
                    totalContributed = contributed,
                    interestEarned = (balance - contributed).coerceAtLeast(0.0),
                    balance = balance
                )
            )
        }

        val totalInterest = (balance - contributed).coerceAtLeast(0.0)
        val principalPct = if (balance > 0.0) (contributed / balance * 100.0) else 100.0
        val interestPct = (100.0 - principalPct).coerceAtLeast(0.0)

        return CompoundInterestResult(
            futureValue = balance,
            totalContributions = contributed,
            totalInterest = totalInterest,
            effectiveAnnualYieldPercent = effectiveAnnualRate * 100.0,
            principalPercent = principalPct,
            interestPercent = interestPct,
            schedule = schedule
        )
    }

    fun compareLoans(
        principalA: Double,
        rateA: Double,
        monthsA: Int,
        principalB: Double,
        rateB: Double,
        monthsB: Int
    ): LoanComparisonResult? {
        val loanA = calculateLoan(principalA, rateA, monthsA) ?: return null
        val loanB = calculateLoan(principalB, rateB, monthsB) ?: return null
        val emiDiff = kotlin.math.abs(loanA.monthlyEmi - loanB.monthlyEmi)
        val interestDiff = kotlin.math.abs(loanA.totalInterest - loanB.totalInterest)
        val paymentDiff = kotlin.math.abs(loanA.totalPayment - loanB.totalPayment)
        val cheaper = when {
            paymentDiff < 0.01 -> "EQUAL"
            loanA.totalPayment < loanB.totalPayment -> "A"
            else -> "B"
        }
        return LoanComparisonResult(
            offerA = loanA,
            offerB = loanB,
            monthlyEmiDiff = emiDiff,
            totalInterestDiff = interestDiff,
            totalPaymentDiff = paymentDiff,
            cheaperOffer = cheaper
        )
    }

    /**
     * Calculates Systematic Investment Plan (SIP) maturity value and yearly schedule,
     * with optional annual step-up percentage.
     * Standard beginning-of-month investment with monthly rate = annualReturnPercent / 1200.
     */
    fun calculateSip(
        monthlyInvestment: Double,
        annualReturnPercent: Double,
        years: Int,
        annualStepUpPercent: Double = 0.0
    ): SipResult? {
        if (!monthlyInvestment.isFinite() || !annualReturnPercent.isFinite() || !annualStepUpPercent.isFinite() ||
            monthlyInvestment <= 0.0 || annualReturnPercent < 0.0 || annualStepUpPercent < 0.0 ||
            annualStepUpPercent > 100.0 || years <= 0 || years > 60
        ) {
            return null
        }

        val monthlyRate = annualReturnPercent / 1200.0
        val stepFactor = 1.0 + annualStepUpPercent / 100.0
        val schedule = mutableListOf<SipYearRow>()

        var currentMonthly = monthlyInvestment
        var balance = 0.0
        var totalInvested = 0.0

        for (year in 1..years) {
            if (year > 1 && annualStepUpPercent > 0.0) {
                currentMonthly *= stepFactor
            }
            var yearInvested = 0.0
            for (month in 1..12) {
                balance = (balance + currentMonthly) * (1.0 + monthlyRate)
                totalInvested += currentMonthly
                yearInvested += currentMonthly
            }
            if (!balance.isFinite() || !totalInvested.isFinite()) return null
            val estReturns = (balance - totalInvested).coerceAtLeast(0.0)
            schedule.add(
                SipYearRow(
                    year = year,
                    annualContribution = yearInvested,
                    totalInvested = totalInvested,
                    estimatedReturns = estReturns,
                    totalValue = balance
                )
            )
        }

        val estimatedReturns = (balance - totalInvested).coerceAtLeast(0.0)
        val wealthGainPct = if (totalInvested > 0.0) (estimatedReturns / totalInvested) * 100.0 else 0.0
        val investedPct = if (balance > 0.0) (totalInvested / balance) * 100.0 else 100.0
        val returnsPct = (100.0 - investedPct).coerceAtLeast(0.0)

        return SipResult(
            maturityValue = balance,
            totalInvested = totalInvested,
            estimatedReturns = estimatedReturns,
            wealthGainPercent = wealthGainPct,
            investedPercent = investedPct,
            returnsPercent = returnsPct,
            finalMonthlySip = currentMonthly,
            schedule = schedule
        )
    }
}

data class LoanComparisonResult(
    val offerA: LoanResult,
    val offerB: LoanResult,
    val monthlyEmiDiff: Double,
    val totalInterestDiff: Double,
    val totalPaymentDiff: Double,
    val cheaperOffer: String
)
