package com.example.domain

import java.text.NumberFormat
import java.util.Locale

data class SummaryMetricItem(
    val label: String,
    val value: String
)

data class SummaryCardSpec(
    val categoryBadge: String,
    val title: String,
    val subtitle: String,
    val heroLabel: String,
    val heroValue: String,
    val metrics: List<SummaryMetricItem>,
    val detailRows: List<SummaryMetricItem> = emptyList(),
    val footerNote: String = "CalcForge • Offline Precision Summary"
)

object SummaryCardBuilders {

    private fun moneyFmt(): NumberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun formatPlainText(spec: SummaryCardSpec): String = buildString {
        appendLine("${spec.categoryBadge} — ${spec.title}")
        if (spec.subtitle.isNotBlank()) appendLine(spec.subtitle)
        appendLine("${spec.heroLabel}: ${spec.heroValue}")
        spec.metrics.forEach { appendLine("• ${it.label}: ${it.value}") }
        if (spec.detailRows.isNotEmpty()) {
            spec.detailRows.forEach { appendLine("  ${it.label}: ${it.value}") }
        }
        append(spec.footerNote)
    }

    fun fromLoan(
        principal: Double,
        annualRate: Double,
        tenureText: String,
        result: LoanResult
    ): SummaryCardSpec {
        val fmt = moneyFmt()
        return SummaryCardSpec(
            categoryBadge = "FINANCE • LOAN EMI",
            title = "Amortization Summary",
            subtitle = "Principal ${fmt.format(principal)} @ ${MathEvaluator.formatDisplayNumber(annualRate)}% • $tenureText",
            heroLabel = "MONTHLY PAYMENT (EMI)",
            heroValue = fmt.format(result.monthlyEmi),
            metrics = listOf(
                SummaryMetricItem("Total Principal", fmt.format(principal)),
                SummaryMetricItem("Total Interest", fmt.format(result.totalInterest)),
                SummaryMetricItem("Total Repayment", fmt.format(result.totalPayment)),
                SummaryMetricItem(
                    "Principal / Interest",
                    "${String.format(Locale.US, "%.1f", result.principalPercent)}% / ${String.format(Locale.US, "%.1f", result.interestPercent)}%"
                )
            ),
            detailRows = result.schedule.take(4).map { row ->
                SummaryMetricItem(
                    "Year ${row.year}",
                    "Prin ${fmt.format(row.principalPaid)} • Int ${fmt.format(row.interestPaid)} • Bal ${fmt.format(row.endingBalance)}"
                )
            }
        )
    }

    fun fromLoanComparison(comparison: LoanComparisonResult): SummaryCardSpec {
        val fmt = moneyFmt()
        val winner = when (comparison.cheaperOffer) {
            "A" -> "Offer A Saves ${fmt.format(comparison.totalPaymentDiff)}"
            "B" -> "Offer B Saves ${fmt.format(comparison.totalPaymentDiff)}"
            else -> "Both Offers Equal"
        }
        return SummaryCardSpec(
            categoryBadge = "FINANCE • LOAN COMPARE",
            title = "Loan Offer Comparison",
            subtitle = "Side-by-side EMI, interest & total payoff analysis",
            heroLabel = "RECOMMENDATION",
            heroValue = winner,
            metrics = listOf(
                SummaryMetricItem("Offer A EMI", fmt.format(comparison.offerA.monthlyEmi)),
                SummaryMetricItem("Offer B EMI", fmt.format(comparison.offerB.monthlyEmi)),
                SummaryMetricItem("Offer A Total Int.", fmt.format(comparison.offerA.totalInterest)),
                SummaryMetricItem("Offer B Total Int.", fmt.format(comparison.offerB.totalInterest)),
                SummaryMetricItem("Offer A Total Pay", fmt.format(comparison.offerA.totalPayment)),
                SummaryMetricItem("Offer B Total Pay", fmt.format(comparison.offerB.totalPayment))
            )
        )
    }

    fun fromCompoundInterest(
        initialPrincipal: Double,
        monthlyDeposit: Double,
        annualRate: Double,
        years: Int,
        frequencyLabel: String,
        result: CompoundInterestResult
    ): SummaryCardSpec {
        val fmt = moneyFmt()
        return SummaryCardSpec(
            categoryBadge = "FINANCE • COMPOUND GROWTH",
            title = "Future Value Projection",
            subtitle = "Initial ${fmt.format(initialPrincipal)} + ${fmt.format(monthlyDeposit)}/mo @ ${MathEvaluator.formatDisplayNumber(annualRate)}% ($frequencyLabel, ${years}y)",
            heroLabel = "PROJECTED FUTURE VALUE",
            heroValue = fmt.format(result.futureValue),
            metrics = listOf(
                SummaryMetricItem("Total Invested", fmt.format(result.totalContributions)),
                SummaryMetricItem("Interest Earned", fmt.format(result.totalInterest)),
                SummaryMetricItem("Effective APY", "${String.format(Locale.US, "%.2f", result.effectiveAnnualYieldPercent)}%"),
                SummaryMetricItem("Growth Share", "${String.format(Locale.US, "%.1f", result.interestPercent)}% interest")
            ),
            detailRows = result.schedule.takeLast(3).map { row ->
                SummaryMetricItem(
                    "Year ${row.year}",
                    "Invested ${fmt.format(row.totalContributed)} • Bal ${fmt.format(row.balance)}"
                )
            }
        )
    }

    fun fromSip(
        monthlyInvestment: Double,
        annualReturnPercent: Double,
        years: Int,
        annualStepUpPercent: Double,
        result: SipResult
    ): SummaryCardSpec {
        val fmt = moneyFmt()
        val stepNote = if (annualStepUpPercent > 0.0) {
            " • +${MathEvaluator.formatDisplayNumber(annualStepUpPercent)}%/yr step-up"
        } else ""
        return SummaryCardSpec(
            categoryBadge = "FINANCE • SIP CALCULATOR",
            title = "SIP Wealth Projection",
            subtitle = "${fmt.format(monthlyInvestment)}/mo @ ${MathEvaluator.formatDisplayNumber(annualReturnPercent)}% p.a. • ${years}y$stepNote",
            heroLabel = "EXPECTED MATURITY VALUE",
            heroValue = fmt.format(result.maturityValue),
            metrics = listOf(
                SummaryMetricItem("Total Invested", fmt.format(result.totalInvested)),
                SummaryMetricItem("Est. Returns", fmt.format(result.estimatedReturns)),
                SummaryMetricItem("Wealth Gain", "+${String.format(Locale.US, "%.1f", result.wealthGainPercent)}%"),
                SummaryMetricItem(
                    "Invested / Returns",
                    "${String.format(Locale.US, "%.1f", result.investedPercent)}% / ${String.format(Locale.US, "%.1f", result.returnsPercent)}%"
                )
            ),
            detailRows = result.schedule.takeLast(3).map { row ->
                SummaryMetricItem(
                    "Year ${row.year}",
                    "Invested ${fmt.format(row.totalInvested)} • Value ${fmt.format(row.totalValue)}"
                )
            }
        )
    }

    fun fromQuadratic(a: String, b: String, c: String, result: QuadraticResult): SummaryCardSpec {
        val rootsLine = listOfNotNull(
            "x₁ = ${result.root1Text}",
            result.root2Text?.let { "x₂ = $it" }
        ).joinToString("   ")
        return SummaryCardSpec(
            categoryBadge = "SOLVER • QUADRATIC",
            title = "Quadratic Equation Roots",
            subtitle = "${a}x² + (${b})x + (${c}) = 0",
            heroLabel = "SOLUTIONS",
            heroValue = rootsLine,
            metrics = listOfNotNull(
                SummaryMetricItem("Discriminant (Δ)", MathEvaluator.formatDisplayNumber(result.discriminant)),
                SummaryMetricItem("Root Type", result.nature.name.replace('_', ' ')),
                if (result.vertexX != null && result.vertexY != null) {
                    SummaryMetricItem(
                        "Vertex (h, k)",
                        "(${MathEvaluator.formatDisplayNumber(result.vertexX)}, ${MathEvaluator.formatDisplayNumber(result.vertexY)})"
                    )
                } else null
            )
        )
    }

    fun fromEquationRoots(result: EquationSolveResult): SummaryCardSpec {
        val hero = if (result.roots.isEmpty()) "No roots found"
        else result.roots.take(3).joinToString(", ") { it.formattedX }
        return SummaryCardSpec(
            categoryBadge = "SOLVER • EQUATION ROOTS",
            title = "Numerical Root Finder",
            subtitle = result.rawExpression,
            heroLabel = "${result.roots.size} ROOT(S) FOUND",
            heroValue = hero,
            metrics = result.roots.take(6).mapIndexed { i, root ->
                SummaryMetricItem("Root x${i + 1}", root.formattedX)
            }
        )
    }

    fun fromDerivative(result: DerivativeResult): SummaryCardSpec {
        val d1 = result.firstDerivative?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"
        val d2 = result.secondDerivative?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"
        val fx = result.valueAtX0?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"
        return SummaryCardSpec(
            categoryBadge = "SOLVER • DERIVATIVE",
            title = "Numerical Differentiation",
            subtitle = "f(x) = ${result.rawExpression} at x₀ = ${MathEvaluator.formatDisplayNumber(result.x0)}",
            heroLabel = "FIRST DERIVATIVE f'(x₀)",
            heroValue = d1,
            metrics = listOfNotNull(
                SummaryMetricItem("Value f(x₀)", fx),
                SummaryMetricItem("Second Deriv. f''(x₀)", d2),
                result.tangentLineDisplay?.let { SummaryMetricItem("Tangent Line", it) }
            )
        )
    }

    fun fromIntegral(result: IntegralResult): SummaryCardSpec {
        val integral = result.definiteIntegral?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"
        val area = result.unsignedArea?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"
        val avg = result.averageValue?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"
        return SummaryCardSpec(
            categoryBadge = "SOLVER • INTEGRAL",
            title = "Definite Integral",
            subtitle = "∫(${result.rawExpression}) dx from ${MathEvaluator.formatDisplayNumber(result.lowerBound)} to ${MathEvaluator.formatDisplayNumber(result.upperBound)}",
            heroLabel = "DEFINITE INTEGRAL",
            heroValue = integral,
            metrics = listOf(
                SummaryMetricItem("Total Area ∫|f|dx", area),
                SummaryMetricItem("Mean Value", avg)
            )
        )
    }

    fun fromLinearSystem(dim: Int, result: LinearSystemResult): SummaryCardSpec {
        val vars = listOf("x", "y", "z")
        val hero = if (result.status == LinearSystemStatus.UNIQUE) {
            result.solutions.mapIndexed { idx, v -> "${vars[idx]}=${MathEvaluator.formatDisplayNumber(v)}" }.joinToString(", ")
        } else {
            result.status.name.replace('_', ' ')
        }
        return SummaryCardSpec(
            categoryBadge = "SOLVER • ${dim}×${dim} LINEAR SYSTEM",
            title = "Linear System Solution",
            subtitle = "Determinant = ${MathEvaluator.formatDisplayNumber(result.determinant)}",
            heroLabel = "SOLUTION VECTOR",
            heroValue = hero,
            metrics = result.solutions.mapIndexed { idx, v ->
                SummaryMetricItem(vars[idx], MathEvaluator.formatDisplayNumber(v))
            }
        )
    }

    fun fromStatistics(result: StatisticsResult): SummaryCardSpec {
        val metrics = mutableListOf(
            SummaryMetricItem("Count (n)", "${result.count}"),
            SummaryMetricItem("Median", MathEvaluator.formatDisplayNumber(result.median)),
            SummaryMetricItem("Sample σ", result.sampleStdDev?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"),
            SummaryMetricItem("Min / Max", "${MathEvaluator.formatDisplayNumber(result.min)} / ${MathEvaluator.formatDisplayNumber(result.max)}")
        )
        result.regression?.let { reg ->
            metrics.add(SummaryMetricItem("Regression", "y = ${reg.equationText}"))
            metrics.add(SummaryMetricItem("Fit R²", MathEvaluator.formatDisplayNumber(reg.rSquared)))
        }
        return SummaryCardSpec(
            categoryBadge = "SOLVER • STATISTICS",
            title = "Statistical Analysis",
            subtitle = if (result.regression != null) "Includes 2-variable linear regression" else "Single-variable distribution metrics",
            heroLabel = "MEAN (x̄)",
            heroValue = MathEvaluator.formatDisplayNumber(result.mean),
            metrics = metrics
        )
    }

    fun fromTriangle(solution: TriangleSolution, angleMode: AngleMode): SummaryCardSpec {
        val fmt = MathEvaluator::formatDisplayNumber
        val unit = if (angleMode == AngleMode.DEG) "°" else " rad"
        val conv = { deg: Double -> if (angleMode == AngleMode.DEG) deg else deg * kotlin.math.PI / 180.0 }
        return SummaryCardSpec(
            categoryBadge = "SOLVER • TRIANGLE",
            title = solution.classification,
            subtitle = "Sides: a=${fmt(solution.sideA)}, b=${fmt(solution.sideB)}, c=${fmt(solution.sideC)}",
            heroLabel = "TRIANGLE AREA",
            heroValue = fmt(solution.area),
            metrics = listOf(
                SummaryMetricItem("Perimeter", fmt(solution.perimeter)),
                SummaryMetricItem("Angle A", "${fmt(conv(solution.angleADeg))}$unit"),
                SummaryMetricItem("Angle B", "${fmt(conv(solution.angleBDeg))}$unit"),
                SummaryMetricItem("Angle C", "${fmt(conv(solution.angleCDeg))}$unit"),
                SummaryMetricItem("Inradius / Circumradius", "${fmt(solution.inradius)} / ${fmt(solution.circumradius)}")
            )
        )
    }

    fun fromShapeGeometry(result: ShapeGeometryResult): SummaryCardSpec {
        val fmt = MathEvaluator::formatDisplayNumber
        val first = result.metrics.firstOrNull()
        return SummaryCardSpec(
            categoryBadge = "SOLVER • GEOMETRY",
            title = result.title,
            subtitle = "2D & 3D Geometric Properties",
            heroLabel = first?.label?.uppercase(Locale.US) ?: "RESULT",
            heroValue = first?.let { fmt(it.value) } ?: "—",
            metrics = result.metrics.map { SummaryMetricItem(it.label, fmt(it.value)) }
        )
    }

    fun fromComplex(result: ComplexCalcResult, angleMode: AngleMode): SummaryCardSpec {
        val expr = when (result.operation) {
            ComplexOp.SQRT -> "√(${result.z1.formatRect()})"
            ComplexOp.CONJUGATE -> "conj(${result.z1.formatRect()})"
            else -> "(${result.z1.formatRect()}) ${result.operation.symbol} (${result.z2.formatRect()})"
        }
        return SummaryCardSpec(
            categoryBadge = "SOLVER • COMPLEX NUMBERS",
            title = "Complex Algebra (${angleMode.name})",
            subtitle = expr,
            heroLabel = "RECTANGULAR (a + bi)",
            heroValue = result.rectText,
            metrics = listOf(
                SummaryMetricItem("Polar (r ∠ θ)", result.polarText),
                SummaryMetricItem("Magnitude |z|", MathEvaluator.formatDisplayNumber(result.magnitude)),
                SummaryMetricItem("Arg (deg)", "${MathEvaluator.formatDisplayNumber(result.angleDeg)}°"),
                SummaryMetricItem("Conjugate z*", result.conjugateText)
            )
        )
    }

    fun fromMatrix(result: MatrixCalcResult): SummaryCardSpec {
        val fmt = MathEvaluator::formatDisplayNumber
        val hero = when {
            result.scalar != null -> fmt(result.scalar)
            result.matrix != null -> "${result.dimension}×${result.dimension} Matrix"
            else -> "—"
        }
        val rows = result.matrix?.mapIndexed { idx, row ->
            SummaryMetricItem(
                "Row ${idx + 1}",
                "[ " + row.joinToString(", ") { fmt(it) } + " ]"
            )
        } ?: emptyList()
        return SummaryCardSpec(
            categoryBadge = "SOLVER • MATRIX ALGEBRA",
            title = "${result.dimension}×${result.dimension} Operation: ${result.operation.label}",
            subtitle = "Linear algebra evaluation",
            heroLabel = if (result.scalar != null) result.operation.label.uppercase(Locale.US) else "MATRIX RESULT",
            heroValue = hero,
            metrics = listOfNotNull(
                result.determinantA?.let { SummaryMetricItem("det(A)", fmt(it)) },
                result.traceA?.let { SummaryMetricItem("trace(A)", fmt(it)) },
                result.rankA?.let { SummaryMetricItem("rank(A)", "$it") },
                result.isInvertible?.let { SummaryMetricItem("Invertible", if (it) "Yes" else "Singular") }
            ),
            detailRows = rows
        )
    }
}
