package com.example.domain

import kotlin.math.abs
import kotlin.math.max

enum class CalculusMode {
    EQUATION_ROOTS,
    DERIVATIVE,
    INTEGRAL
}

data class EquationRootSolution(
    val x: Double,
    val residual: Double,
    val formattedX: String
)

data class EquationSolveResult(
    val rawExpression: String,
    val normalizedExpression: String,
    val roots: List<EquationRootSolution>,
    val isSyntaxValid: Boolean,
    val message: String? = null
)

data class DerivativeResult(
    val rawExpression: String,
    val x0: Double,
    val valueAtX0: Double?,
    val firstDerivative: Double?,
    val secondDerivative: Double?,
    val tangentLineDisplay: String?,
    val tangentPlotExpression: String?,
    val isSyntaxValid: Boolean,
    val message: String? = null
)

data class IntegralResult(
    val rawExpression: String,
    val lowerBound: Double,
    val upperBound: Double,
    val definiteIntegral: Double?,
    val unsignedArea: Double?,
    val averageValue: Double?,
    val isSyntaxValid: Boolean,
    val message: String? = null
)

object CalculusSolverEngine {

    /**
     * Normalizes an equation like "x^3 - 2x = 5" into "(x^3 - 2x)-(5)".
     * If no '=' sign is present, assumes f(x) = 0 and returns the trimmed expression.
     * Returns null if malformed (e.g., blank or multiple '=' signs).
     */
    fun normalizeEquation(rawExpression: String): String? {
        val trimmed = rawExpression.trim()
        if (trimmed.isEmpty()) return null
        val equalsCount = trimmed.count { it == '=' }
        if (equalsCount == 0) return trimmed
        if (equalsCount > 1) return null
        val parts = trimmed.split("=")
        val lhs = parts[0].trim()
        val rhs = parts[1].trim()
        if (lhs.isEmpty() || rhs.isEmpty()) return null
        return if (rhs == "0") lhs else "($lhs)-($rhs)"
    }

    fun solveEquation(
        rawExpression: String,
        xMin: Double,
        xMax: Double,
        initialGuess: Double? = null,
        angleMode: AngleMode = AngleMode.RAD
    ): EquationSolveResult {
        val normalized = normalizeEquation(rawExpression)
            ?: return EquationSolveResult(
                rawExpression = rawExpression,
                normalizedExpression = "",
                roots = emptyList(),
                isSyntaxValid = false,
                message = "Enter f(x) or LHS = RHS"
            )

        if (!xMin.isFinite() || !xMax.isFinite() || xMax <= xMin) {
            return EquationSolveResult(
                rawExpression = rawExpression,
                normalizedExpression = normalized,
                roots = emptyList(),
                isSyntaxValid = true,
                message = "Upper bound must be greater than lower bound"
            )
        }

        val compiled = MathEvaluator.compileForGraph(normalized, angleMode)
            ?: return EquationSolveResult(
                rawExpression = rawExpression,
                normalizedExpression = normalized,
                roots = emptyList(),
                isSyntaxValid = false,
                message = "Invalid math syntax"
            )

        val found = mutableListOf<Double>()
        val samples = 480
        val step = (xMax - xMin) / samples
        val dedupTol = max(1e-4, (xMax - xMin) * 1e-4)

        var prevX = xMin
        var prevY = compiled.evaluateAt(prevX)
        var prevSlope = GraphAnalysisEngine.numericalDerivative(compiled, prevX)

        for (i in 1..samples) {
            val currX = xMin + i * step
            val currY = compiled.evaluateAt(currX)
            val currSlope = GraphAnalysisEngine.numericalDerivative(compiled, currX)

            if (prevY != null && currY != null && prevY.isFinite() && currY.isFinite()) {
                when {
                    abs(currY) < 1e-8 -> {
                        addUniqueRoot(found, cleanZero(currX), dedupTol)
                    }
                    prevY * currY < 0.0 -> {
                        val bracketed = bisectRoot(prevX, currX) { compiled.evaluateAt(it) }
                        val refined = bracketed?.let { refineNewton(compiled, it, prevX, currX) ?: it }
                        val check = refined?.let { compiled.evaluateAt(it) }
                        val eps = (currX - prevX) * 1e-3
                        val nearLeft = refined?.let { compiled.evaluateAt(it - eps) }
                        val nearRight = refined?.let { compiled.evaluateAt(it + eps) }
                        val bracketBound = max(abs(prevY), abs(currY)) * 1.1 + 1.0
                        if (refined != null && check != null && abs(check) < 1e-4 &&
                            nearLeft != null && nearRight != null &&
                            abs(nearLeft) <= bracketBound && abs(nearRight) <= bracketBound
                        ) {
                            addUniqueRoot(found, cleanZero(refined), dedupTol)
                        }
                    }
                    prevSlope != null && currSlope != null && prevSlope * currSlope < 0.0 -> {
                        // Catch even-multiplicity tangent roots (e.g., (x-2)^2 = 0)
                        val candidate = bisectRoot(prevX, currX) {
                            GraphAnalysisEngine.numericalDerivative(compiled, it)
                        }
                        val check = candidate?.let { compiled.evaluateAt(it) }
                        if (candidate != null && check != null && abs(check) < 1e-4) {
                            addUniqueRoot(found, cleanZero(candidate), dedupTol)
                        }
                    }
                }
            }

            prevX = currX
            prevY = currY
            prevSlope = currSlope
        }

        // Also run a local Newton search from initialGuess if provided
        if (initialGuess != null && initialGuess.isFinite()) {
            val guessRoot = refineNewton(compiled, initialGuess, xMin - 100.0, xMax + 100.0)
            val check = guessRoot?.let { compiled.evaluateAt(it) }
            if (guessRoot != null && check != null && abs(check) < 1e-5) {
                addUniqueRoot(found, cleanZero(guessRoot), dedupTol)
            }
        }

        val sortedRoots = found.sorted().take(16).mapNotNull { root ->
            val residual = compiled.evaluateAt(root) ?: return@mapNotNull null
            EquationRootSolution(
                x = root,
                residual = cleanZero(residual),
                formattedX = MathEvaluator.formatDisplayNumber(root)
            )
        }

        return EquationSolveResult(
            rawExpression = rawExpression,
            normalizedExpression = normalized,
            roots = sortedRoots,
            isSyntaxValid = true,
            message = if (sortedRoots.isEmpty()) "No real roots found in [$xMin, $xMax]" else null
        )
    }

    fun evaluateDerivative(
        rawExpression: String,
        x0: Double,
        angleMode: AngleMode = AngleMode.RAD
    ): DerivativeResult {
        val expr = normalizeEquation(rawExpression)
            ?: return DerivativeResult(
                rawExpression = rawExpression,
                x0 = x0,
                valueAtX0 = null,
                firstDerivative = null,
                secondDerivative = null,
                tangentLineDisplay = null,
                tangentPlotExpression = null,
                isSyntaxValid = false,
                message = "Enter a valid expression in x"
            )

        if (!x0.isFinite()) {
            return DerivativeResult(
                rawExpression = rawExpression,
                x0 = 0.0,
                valueAtX0 = null,
                firstDerivative = null,
                secondDerivative = null,
                tangentLineDisplay = null,
                tangentPlotExpression = null,
                isSyntaxValid = true,
                message = "Enter a valid numeric point x₀"
            )
        }

        val compiled = MathEvaluator.compileForGraph(expr, angleMode)
            ?: return DerivativeResult(
                rawExpression = rawExpression,
                x0 = x0,
                valueAtX0 = null,
                firstDerivative = null,
                secondDerivative = null,
                tangentLineDisplay = null,
                tangentPlotExpression = null,
                isSyntaxValid = false,
                message = "Invalid math syntax"
            )

        val fx0 = compiled.evaluateAt(x0)?.let { cleanZero(it) }
        val d1 = fivePointFirstDerivative(compiled, x0) ?: GraphAnalysisEngine.numericalDerivative(compiled, x0)
        val d2 = secondDerivative(compiled, x0)

        var tangentDisplay: String? = null
        var tangentPlot: String? = null
        if (fx0 != null && d1 != null) {
            val m = cleanZero(d1)
            val intercept = cleanZero(fx0 - m * x0)
            val mStr = MathEvaluator.formatDisplayNumber(m)
            val bAbsStr = MathEvaluator.formatDisplayNumber(abs(intercept))
            tangentDisplay = when {
                abs(m) < 1e-11 -> "y = ${MathEvaluator.formatDisplayNumber(intercept)}"
                abs(intercept) < 1e-11 -> "y = ${mStr}x"
                intercept > 0 -> "y = ${mStr}x + $bAbsStr"
                else -> "y = ${mStr}x − $bAbsStr"
            }
            val plotSlope = if (m == 0.0) "0" else "$m×x"
            tangentPlot = when {
                abs(m) < 1e-11 -> "$intercept"
                abs(intercept) < 1e-11 -> plotSlope
                intercept > 0 -> "$plotSlope+$intercept"
                else -> "$plotSlope−${abs(intercept)}"
            }
        }

        return DerivativeResult(
            rawExpression = rawExpression,
            x0 = x0,
            valueAtX0 = fx0,
            firstDerivative = d1,
            secondDerivative = d2,
            tangentLineDisplay = tangentDisplay,
            tangentPlotExpression = tangentPlot,
            isSyntaxValid = true,
            message = if (fx0 == null || d1 == null) "Function or derivative undefined at x₀" else null
        )
    }

    fun evaluateIntegral(
        rawExpression: String,
        lowerBound: Double,
        upperBound: Double,
        angleMode: AngleMode = AngleMode.RAD
    ): IntegralResult {
        val expr = normalizeEquation(rawExpression)
            ?: return IntegralResult(
                rawExpression = rawExpression,
                lowerBound = lowerBound,
                upperBound = upperBound,
                definiteIntegral = null,
                unsignedArea = null,
                averageValue = null,
                isSyntaxValid = false,
                message = "Enter a valid integrand f(x)"
            )

        if (!lowerBound.isFinite() || !upperBound.isFinite()) {
            return IntegralResult(
                rawExpression = rawExpression,
                lowerBound = lowerBound,
                upperBound = upperBound,
                definiteIntegral = null,
                unsignedArea = null,
                averageValue = null,
                isSyntaxValid = true,
                message = "Enter valid finite bounds [a, b]"
            )
        }

        val compiled = MathEvaluator.compileForGraph(expr, angleMode)
            ?: return IntegralResult(
                rawExpression = rawExpression,
                lowerBound = lowerBound,
                upperBound = upperBound,
                definiteIntegral = null,
                unsignedArea = null,
                averageValue = null,
                isSyntaxValid = false,
                message = "Invalid math syntax"
            )

        val definite = GraphAnalysisEngine.numericalIntegral(
            compiled = compiled,
            a = lowerBound,
            b = upperBound,
            subintervals = 600
        )

        val unsignedArea = simpsonUnsignedArea(compiled, lowerBound, upperBound, subintervals = 600)
        val span = upperBound - lowerBound
        val avg = if (definite != null && abs(span) > 1e-12) cleanZero(definite / span) else null

        return IntegralResult(
            rawExpression = rawExpression,
            lowerBound = lowerBound,
            upperBound = upperBound,
            definiteIntegral = definite,
            unsignedArea = unsignedArea,
            averageValue = avg,
            isSyntaxValid = true,
            message = if (definite == null) "Integrand has discontinuity or undefined points in [a, b]" else null
        )
    }

    private fun fivePointFirstDerivative(compiled: MathEvaluator.CompiledExpression, x: Double): Double? {
        val h = 1e-3 * max(1.0, abs(x))
        val fm2 = compiled.evaluateAt(x - 2.0 * h) ?: return null
        val fm1 = compiled.evaluateAt(x - h) ?: return null
        val fp1 = compiled.evaluateAt(x + h) ?: return null
        val fp2 = compiled.evaluateAt(x + 2.0 * h) ?: return null
        val deriv = (fm2 - 8.0 * fm1 + 8.0 * fp1 - fp2) / (12.0 * h)
        return if (deriv.isFinite()) cleanZero(deriv) else null
    }

    private fun secondDerivative(compiled: MathEvaluator.CompiledExpression, x: Double): Double? {
        val h = 5e-4 * max(1.0, abs(x))
        val fm1 = compiled.evaluateAt(x - h) ?: return null
        val f0 = compiled.evaluateAt(x) ?: return null
        val fp1 = compiled.evaluateAt(x + h) ?: return null
        val deriv2 = (fp1 - 2.0 * f0 + fm1) / (h * h)
        return if (deriv2.isFinite()) cleanZero(deriv2) else null
    }

    private fun simpsonUnsignedArea(
        compiled: MathEvaluator.CompiledExpression,
        a: Double,
        b: Double,
        subintervals: Int
    ): Double? {
        if (abs(b - a) < 1e-12) return 0.0
        val lo = minOf(a, b)
        val hi = maxOf(a, b)
        val n = if (subintervals % 2 == 0) subintervals else subintervals + 1
        val h = (hi - lo) / n
        var sum = 0.0
        for (i in 0..n) {
            val x = lo + i * h
            val y = compiled.evaluateAt(x) ?: return null
            if (!y.isFinite()) return null
            val weight = when {
                i == 0 || i == n -> 1.0
                i % 2 == 1 -> 4.0
                else -> 2.0
            }
            sum += weight * abs(y)
        }
        val res = sum * h / 3.0
        return if (res.isFinite()) cleanZero(res) else null
    }

    private fun refineNewton(
        compiled: MathEvaluator.CompiledExpression,
        startX: Double,
        minBound: Double,
        maxBound: Double
    ): Double? {
        var x = startX
        repeat(24) {
            val fx = compiled.evaluateAt(x) ?: return null
            if (abs(fx) < 1e-12) return x
            val dfx = GraphAnalysisEngine.numericalDerivative(compiled, x) ?: return null
            if (abs(dfx) < 1e-12) return null
            val nextX = x - fx / dfx
            if (!nextX.isFinite() || nextX < minBound - 1e-6 || nextX > maxBound + 1e-6) return null
            if (abs(nextX - x) < 1e-12) return nextX
            x = nextX
        }
        return x
    }

    private inline fun bisectRoot(
        aInit: Double,
        bInit: Double,
        crossinline fn: (Double) -> Double?
    ): Double? {
        var lo = aInit
        var hi = bInit
        var fLo = fn(lo) ?: return null
        repeat(36) {
            val mid = 0.5 * (lo + hi)
            val fMid = fn(mid) ?: return null
            if (abs(fMid) < 1e-12) return mid
            if (fLo * fMid <= 0.0) {
                hi = mid
            } else {
                lo = mid
                fLo = fMid
            }
        }
        return 0.5 * (lo + hi)
    }

    private fun addUniqueRoot(roots: MutableList<Double>, x: Double, tol: Double) {
        if (roots.none { abs(it - x) < tol }) {
            roots.add(x)
        }
    }

    private fun cleanZero(v: Double): Double = if (abs(v) < 1e-10) 0.0 else v
}
