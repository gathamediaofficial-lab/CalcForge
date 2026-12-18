package com.example.domain

import kotlin.math.abs
import kotlin.math.sqrt

enum class QuadraticNature {
    TWO_REAL, ONE_REPEATED, TWO_COMPLEX, LINEAR_DEGENERATE, NO_SOLUTION, IDENTITY
}

data class QuadraticResult(
    val nature: QuadraticNature,
    val discriminant: Double,
    val root1Text: String,
    val root2Text: String?,
    val realRoot1: Double?,
    val realRoot2: Double?,
    val vertexX: Double?,
    val vertexY: Double?,
    val axisEquation: String?
)

enum class LinearSystemStatus {
    UNIQUE, NO_SOLUTION, INFINITE_SOLUTIONS
}

data class LinearSystemResult(
    val status: LinearSystemStatus,
    val solutions: List<Double>,
    val determinant: Double
)

data class LinearRegressionResult(
    val slope: Double,
    val intercept: Double,
    val correlationR: Double,
    val rSquared: Double,
    val equationText: String
)

data class StatisticsResult(
    val count: Int,
    val sum: Double,
    val mean: Double,
    val median: Double,
    val modes: List<Double>,
    val min: Double,
    val max: Double,
    val range: Double,
    val sampleVariance: Double?,
    val populationVariance: Double,
    val sampleStdDev: Double?,
    val populationStdDev: Double,
    val q1: Double,
    val q3: Double,
    val iqr: Double,
    val regression: LinearRegressionResult?
)

object AlgebraStatsEngine {

    fun solveQuadratic(a: Double, b: Double, c: Double): QuadraticResult? {
        if (!a.isFinite() || !b.isFinite() || !c.isFinite()) return null

        if (abs(a) < 1e-12) {
            if (abs(b) < 1e-12) {
                return if (abs(c) < 1e-12) {
                    QuadraticResult(
                        nature = QuadraticNature.IDENTITY,
                        discriminant = 0.0,
                        root1Text = "All real numbers",
                        root2Text = null,
                        realRoot1 = null,
                        realRoot2 = null,
                        vertexX = null,
                        vertexY = null,
                        axisEquation = null
                    )
                } else {
                    QuadraticResult(
                        nature = QuadraticNature.NO_SOLUTION,
                        discriminant = 0.0,
                        root1Text = "No solution",
                        root2Text = null,
                        realRoot1 = null,
                        realRoot2 = null,
                        vertexX = null,
                        vertexY = null,
                        axisEquation = null
                    )
                }
            }
            val root = cleanZero(-c / b)
            return QuadraticResult(
                nature = QuadraticNature.LINEAR_DEGENERATE,
                discriminant = b * b,
                root1Text = MathEvaluator.formatDisplayNumber(root),
                root2Text = null,
                realRoot1 = root,
                realRoot2 = null,
                vertexX = null,
                vertexY = null,
                axisEquation = null
            )
        }

        val disc = cleanZero(b * b - 4.0 * a * c)
        val vertexX = cleanZero(-b / (2.0 * a))
        val vertexY = cleanZero(a * vertexX * vertexX + b * vertexX + c)
        val axis = "x = ${MathEvaluator.formatDisplayNumber(vertexX)}"

        return when {
            disc > 1e-11 -> {
                val sqrtDisc = sqrt(disc)
                val (r1, r2) = if (b >= 0.0) {
                    val negTerm = -b - sqrtDisc
                    val root2 = negTerm / (2.0 * a)
                    val root1 = if (abs(negTerm) > 1e-15) (2.0 * c) / negTerm else (-b + sqrtDisc) / (2.0 * a)
                    cleanZero(root1) to cleanZero(root2)
                } else {
                    val posTerm = -b + sqrtDisc
                    val root1 = posTerm / (2.0 * a)
                    val root2 = if (abs(posTerm) > 1e-15) (2.0 * c) / posTerm else (-b - sqrtDisc) / (2.0 * a)
                    cleanZero(root1) to cleanZero(root2)
                }
                QuadraticResult(
                    nature = QuadraticNature.TWO_REAL,
                    discriminant = disc,
                    root1Text = MathEvaluator.formatDisplayNumber(r1),
                    root2Text = MathEvaluator.formatDisplayNumber(r2),
                    realRoot1 = r1,
                    realRoot2 = r2,
                    vertexX = vertexX,
                    vertexY = vertexY,
                    axisEquation = axis
                )
            }
            abs(disc) <= 1e-11 -> {
                QuadraticResult(
                    nature = QuadraticNature.ONE_REPEATED,
                    discriminant = 0.0,
                    root1Text = MathEvaluator.formatDisplayNumber(vertexX),
                    root2Text = MathEvaluator.formatDisplayNumber(vertexX),
                    realRoot1 = vertexX,
                    realRoot2 = vertexX,
                    vertexX = vertexX,
                    vertexY = vertexY,
                    axisEquation = axis
                )
            }
            else -> {
                val realPart = cleanZero(-b / (2.0 * a))
                val imagPart = cleanZero(sqrt(-disc) / (2.0 * abs(a)))
                val realStr = if (abs(realPart) < 1e-11) "" else MathEvaluator.formatDisplayNumber(realPart)
                val imagStr = "${MathEvaluator.formatDisplayNumber(imagPart)}i"
                val r1Str = if (realStr.isEmpty()) imagStr else "$realStr + $imagStr"
                val r2Str = if (realStr.isEmpty()) "−$imagStr" else "$realStr − $imagStr"
                QuadraticResult(
                    nature = QuadraticNature.TWO_COMPLEX,
                    discriminant = disc,
                    root1Text = r1Str,
                    root2Text = r2Str,
                    realRoot1 = null,
                    realRoot2 = null,
                    vertexX = vertexX,
                    vertexY = vertexY,
                    axisEquation = axis
                )
            }
        }
    }

    fun solveLinear2x2(
        a1: Double, b1: Double, c1: Double,
        a2: Double, b2: Double, c2: Double
    ): LinearSystemResult? {
        return solveLinearSystem(
            listOf(
                doubleArrayOf(a1, b1, c1),
                doubleArrayOf(a2, b2, c2)
            )
        )
    }

    fun solveLinear3x3(
        a1: Double, b1: Double, c1: Double, d1: Double,
        a2: Double, b2: Double, c2: Double, d2: Double,
        a3: Double, b3: Double, c3: Double, d3: Double
    ): LinearSystemResult? {
        return solveLinearSystem(
            listOf(
                doubleArrayOf(a1, b1, c1, d1),
                doubleArrayOf(a2, b2, c2, d2),
                doubleArrayOf(a3, b3, c3, d3)
            )
        )
    }

    /**
     * Gaussian elimination with partial pivoting on an n x (n+1) augmented matrix.
     */
    fun solveLinearSystem(augmented: List<DoubleArray>): LinearSystemResult? {
        val n = augmented.size
        if (n == 0 || augmented.any { it.size != n + 1 || it.any { v -> !v.isFinite() } }) {
            return null
        }

        val m = Array(n) { r -> augmented[r].copyOf() }
        var det = 1.0
        var swapCount = 0
        var rank = 0

        for (col in 0 until n) {
            if (rank >= n) break
            var pivotRow = rank
            var maxAbs = abs(m[rank][col])
            for (row in (rank + 1) until n) {
                val candidate = abs(m[row][col])
                if (candidate > maxAbs) {
                    maxAbs = candidate
                    pivotRow = row
                }
            }
            if (maxAbs < 1e-11) {
                det = 0.0
                continue
            }
            if (pivotRow != rank) {
                val tmp = m[rank]
                m[rank] = m[pivotRow]
                m[pivotRow] = tmp
                swapCount++
            }

            val pivot = m[rank][col]
            det *= pivot

            for (row in (rank + 1) until n) {
                val factor = m[row][col] / pivot
                for (k in col..n) {
                    m[row][k] -= factor * m[rank][k]
                }
            }
            rank++
        }

        if (swapCount % 2 == 1) det = -det
        det = cleanZero(det)

        // Check rank deficiency (singular matrix)
        if (rank < n) {
            for (row in 0 until n) {
                val coeffZero = (0 until n).all { abs(m[row][it]) < 1e-9 }
                val rhsNonZero = abs(m[row][n]) >= 1e-7
                if (coeffZero && rhsNonZero) {
                    return LinearSystemResult(
                        status = LinearSystemStatus.NO_SOLUTION,
                        solutions = emptyList(),
                        determinant = 0.0
                    )
                }
            }
            return LinearSystemResult(
                status = LinearSystemStatus.INFINITE_SOLUTIONS,
                solutions = emptyList(),
                determinant = 0.0
            )
        }

        // Back substitution
        val x = DoubleArray(n)
        for (row in (n - 1) downTo 0) {
            var sum = m[row][n]
            for (col in (row + 1) until n) {
                sum -= m[row][col] * x[col]
            }
            x[row] = cleanZero(sum / m[row][row])
        }

        return LinearSystemResult(
            status = LinearSystemStatus.UNIQUE,
            solutions = x.toList(),
            determinant = det
        )
    }

    fun parseNumberList(raw: String): List<Double> {
        if (raw.isBlank()) return emptyList()
        return raw
            .replace("−", "-")
            .replace("–", "-")
            .split(',', ';', '\n', '\t', ' ')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { token ->
                token.toDoubleOrNull()?.takeIf { it.isFinite() }
            }
    }

    fun analyzeStats(
        xValues: List<Double>,
        yValues: List<Double> = emptyList()
    ): StatisticsResult? {
        if (xValues.isEmpty() || xValues.any { !it.isFinite() }) return null
        val n = xValues.size
        val sorted = xValues.sorted()
        val sum = sorted.sum()
        val mean = sum / n
        val median = computeMedian(sorted)
        val minVal = sorted.first()
        val maxVal = sorted.last()
        val range = maxVal - minVal

        // Frequency map for modes
        val freq = sorted.groupingBy { it }.eachCount()
        val maxFreq = freq.values.maxOrNull() ?: 1
        val modes = if (maxFreq > 1) {
            freq.filterValues { it == maxFreq }.keys.sorted()
        } else {
            emptyList()
        }

        val sqDiffSum = sorted.sumOf { (it - mean) * (it - mean) }
        val popVar = sqDiffSum / n
        val sampleVar = if (n > 1) sqDiffSum / (n - 1) else null
        val popStd = sqrt(popVar)
        val sampleStd = sampleVar?.let { sqrt(it) }

        val mid = n / 2
        val lowerHalf = sorted.subList(0, mid)
        val upperHalf = if (n % 2 == 0) sorted.subList(mid, n) else sorted.subList(mid + 1, n)
        val q1 = if (lowerHalf.isEmpty()) sorted.first() else computeMedian(lowerHalf)
        val q3 = if (upperHalf.isEmpty()) sorted.last() else computeMedian(upperHalf)
        val iqr = q3 - q1

        val regression = if (yValues.size == n && n >= 2 && yValues.all { it.isFinite() }) {
            computeLinearRegression(xValues, yValues)
        } else {
            null
        }

        return StatisticsResult(
            count = n,
            sum = cleanZero(sum),
            mean = cleanZero(mean),
            median = cleanZero(median),
            modes = modes,
            min = cleanZero(minVal),
            max = cleanZero(maxVal),
            range = cleanZero(range),
            sampleVariance = sampleVar?.let(::cleanZero),
            populationVariance = cleanZero(popVar),
            sampleStdDev = sampleStd?.let(::cleanZero),
            populationStdDev = cleanZero(popStd),
            q1 = cleanZero(q1),
            q3 = cleanZero(q3),
            iqr = cleanZero(iqr),
            regression = regression
        )
    }

    private fun computeLinearRegression(x: List<Double>, y: List<Double>): LinearRegressionResult? {
        val n = x.size
        val meanX = x.sum() / n
        val meanY = y.sum() / n
        var sxx = 0.0
        var syy = 0.0
        var sxy = 0.0
        for (i in 0 until n) {
            val dx = x[i] - meanX
            val dy = y[i] - meanY
            sxx += dx * dx
            syy += dy * dy
            sxy += dx * dy
        }
        if (sxx < 1e-12) return null

        val slope = cleanZero(sxy / sxx)
        val intercept = cleanZero(meanY - slope * meanX)
        val r = if (syy < 1e-12) {
            1.0
        } else {
            (sxy / sqrt(sxx * syy)).coerceIn(-1.0, 1.0)
        }
        val r2 = (r * r).coerceIn(0.0, 1.0)

        val slopeStr = MathEvaluator.formatDisplayNumber(slope)
        val interceptAbsStr = MathEvaluator.formatDisplayNumber(abs(intercept))
        val eq = when {
            abs(intercept) < 1e-10 -> "${slopeStr}×x"
            intercept >= 0 -> "${slopeStr}×x + $interceptAbsStr"
            else -> "${slopeStr}×x − $interceptAbsStr"
        }

        return LinearRegressionResult(
            slope = slope,
            intercept = intercept,
            correlationR = cleanZero(r),
            rSquared = cleanZero(r2),
            equationText = eq
        )
    }

    private fun computeMedian(sorted: List<Double>): Double {
        val n = sorted.size
        return if (n % 2 == 1) sorted[n / 2] else (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
    }

    private fun cleanZero(v: Double): Double = if (abs(v) < 1e-11) 0.0 else v
}
