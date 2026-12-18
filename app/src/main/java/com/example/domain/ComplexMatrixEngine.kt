package com.example.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class ComplexMatrixMode {
    COMPLEX,
    MATRIX
}

enum class ComplexInputFormat {
    RECTANGULAR,
    POLAR
}

enum class ComplexOp(val symbol: String, val label: String) {
    ADD("+", "z₁ + z₂"),
    SUBTRACT("−", "z₁ − z₂"),
    MULTIPLY("×", "z₁ × z₂"),
    DIVIDE("÷", "z₁ ÷ z₂"),
    POWER("z₁ⁿ", "z₁ⁿ"),
    SQRT("√z₁", "√z₁"),
    CONJUGATE("z₁*", "z₁*")
}

data class ComplexNum(val re: Double, val im: Double) {
    fun magnitude(): Double = hypot(re, im)

    fun argumentRad(): Double = atan2(im, re)

    fun argumentDeg(): Double = Math.toDegrees(argumentRad())

    fun conjugate(): ComplexNum = ComplexNum(re, if (abs(im) < 1e-12) 0.0 else -im)

    operator fun plus(other: ComplexNum): ComplexNum =
        ComplexNum(cleanZero(re + other.re), cleanZero(im + other.im))

    operator fun minus(other: ComplexNum): ComplexNum =
        ComplexNum(cleanZero(re - other.re), cleanZero(im - other.im))

    operator fun times(other: ComplexNum): ComplexNum = ComplexNum(
        cleanZero(re * other.re - im * other.im),
        cleanZero(re * other.im + im * other.re)
    )

    operator fun div(other: ComplexNum): ComplexNum? {
        val denom = other.re * other.re + other.im * other.im
        if (denom < 1e-20 || !denom.isFinite()) return null
        return ComplexNum(
            cleanZero((re * other.re + im * other.im) / denom),
            cleanZero((im * other.re - re * other.im) / denom)
        )
    }

    fun powReal(exponent: Double): ComplexNum? {
        if (!exponent.isFinite()) return null
        val r = magnitude()
        if (r < 1e-15) {
            return when {
                exponent == 0.0 -> ComplexNum(1.0, 0.0)
                exponent > 0.0 -> ComplexNum(0.0, 0.0)
                else -> null
            }
        }
        val theta = argumentRad()
        val newR = r.pow(exponent)
        if (!newR.isFinite()) return null
        val newTheta = theta * exponent
        return ComplexNum(cleanZero(newR * cos(newTheta)), cleanZero(newR * sin(newTheta)))
    }

    fun principalSqrt(): ComplexNum {
        val r = magnitude()
        if (r < 1e-15) return ComplexNum(0.0, 0.0)
        val halfTheta = argumentRad() / 2.0
        val rootR = sqrt(r)
        return ComplexNum(cleanZero(rootR * cos(halfTheta)), cleanZero(rootR * sin(halfTheta)))
    }

    fun formatRect(): String {
        val r = cleanZero(re)
        val i = cleanZero(im)
        val hasRe = abs(r) > 1e-10
        val hasIm = abs(i) > 1e-10
        return when {
            !hasRe && !hasIm -> "0"
            hasRe && !hasIm -> MathEvaluator.formatDisplayNumber(r)
            !hasRe && hasIm -> formatImagOnly(i)
            else -> {
                val reStr = MathEvaluator.formatDisplayNumber(r)
                val absI = abs(i)
                val imStr = if (abs(absI - 1.0) < 1e-10) "i" else "${MathEvaluator.formatDisplayNumber(absI)}i"
                if (i >= 0) "$reStr + $imStr" else "$reStr − $imStr"
            }
        }
    }

    fun formatPolar(angleMode: AngleMode): String {
        val r = cleanZero(magnitude())
        val angle = if (angleMode == AngleMode.DEG) cleanZero(argumentDeg()) else cleanZero(argumentRad())
        val unit = if (angleMode == AngleMode.DEG) "°" else " rad"
        return "${MathEvaluator.formatDisplayNumber(r)} ∠ ${MathEvaluator.formatDisplayNumber(angle)}$unit"
    }

    companion object {
        fun fromPolar(r: Double, angle: Double, angleMode: AngleMode): ComplexNum {
            val rad = if (angleMode == AngleMode.DEG) angle * PI / 180.0 else angle
            return ComplexNum(cleanZero(r * cos(rad)), cleanZero(r * sin(rad)))
        }

        private fun formatImagOnly(im: Double): String {
            return when {
                abs(im - 1.0) < 1e-10 -> "i"
                abs(im + 1.0) < 1e-10 -> "−i"
                else -> "${MathEvaluator.formatDisplayNumber(im)}i"
            }
        }

        private fun cleanZero(v: Double): Double = if (abs(v) < 1e-11) 0.0 else v
    }
}

data class ComplexCalcResult(
    val z1: ComplexNum,
    val z2: ComplexNum,
    val operation: ComplexOp,
    val result: ComplexNum? = null,
    val rectText: String = "",
    val polarText: String = "",
    val magnitude: Double = 0.0,
    val angleDeg: Double = 0.0,
    val angleRad: Double = 0.0,
    val conjugateText: String = "",
    val error: String? = null
)

enum class MatrixSize(val dim: Int, val label: String) {
    TWO(2, "2 × 2"),
    THREE(3, "3 × 3"),
    FOUR(4, "4 × 4")
}

enum class MatrixOperation(val label: String, val usesMatrixB: Boolean) {
    ADD("A + B", true),
    SUBTRACT("A − B", true),
    MULTIPLY("A × B", true),
    DET_A("det(A)", false),
    INV_A("A⁻¹", false),
    TRANSPOSE_A("Aᵀ", false),
    TRACE_A("tr(A)", false)
}

data class MatrixCalcResult(
    val operation: MatrixOperation,
    val dimension: Int,
    val matrix: List<List<Double>>? = null,
    val scalar: Double? = null,
    val determinantA: Double? = null,
    val traceA: Double? = null,
    val rankA: Int? = null,
    val isInvertible: Boolean? = null,
    val error: String? = null
)

object ComplexMatrixEngine {

    fun evaluateComplex(
        z1: ComplexNum,
        z2: ComplexNum,
        op: ComplexOp,
        powerExponent: Double,
        angleMode: AngleMode
    ): ComplexCalcResult {
        if (!z1.re.isFinite() || !z1.im.isFinite() || !z2.re.isFinite() || !z2.im.isFinite()) {
            return ComplexCalcResult(z1, z2, op, error = "Invalid complex operands")
        }
        val computed: ComplexNum? = when (op) {
            ComplexOp.ADD -> z1 + z2
            ComplexOp.SUBTRACT -> z1 - z2
            ComplexOp.MULTIPLY -> z1 * z2
            ComplexOp.DIVIDE -> z1 / z2
            ComplexOp.POWER -> z1.powReal(powerExponent)
            ComplexOp.SQRT -> z1.principalSqrt()
            ComplexOp.CONJUGATE -> z1.conjugate()
        }
        if (computed == null || !computed.re.isFinite() || !computed.im.isFinite()) {
            val err = when (op) {
                ComplexOp.DIVIDE -> "Cannot divide by 0 + 0i"
                ComplexOp.POWER -> "Invalid power for 0 + 0i"
                else -> "Domain error"
            }
            return ComplexCalcResult(z1, z2, op, error = err)
        }
        return ComplexCalcResult(
            z1 = z1,
            z2 = z2,
            operation = op,
            result = computed,
            rectText = computed.formatRect(),
            polarText = computed.formatPolar(angleMode),
            magnitude = computed.magnitude(),
            angleDeg = computed.argumentDeg(),
            angleRad = computed.argumentRad(),
            conjugateText = computed.conjugate().formatRect(),
            error = null
        )
    }

    fun evaluateMatrix(
        matrixA: List<List<Double>>,
        matrixB: List<List<Double>>,
        op: MatrixOperation
    ): MatrixCalcResult {
        val n = matrixA.size
        if (n !in 2..4 || matrixA.any { it.size != n || it.any { v -> !v.isFinite() } }) {
            return MatrixCalcResult(op, n, error = "Matrix A must be square (2×2 to 4×4)")
        }
        if (op.usesMatrixB && (matrixB.size != n || matrixB.any { it.size != n || it.any { v -> !v.isFinite() } })) {
            return MatrixCalcResult(op, n, error = "Matrix B must match Matrix A dimensions")
        }

        val detA = determinant(matrixA)
        val trA = trace(matrixA)
        val rankA = rank(matrixA)
        val invertible = rankA == n

        return when (op) {
            MatrixOperation.ADD -> {
                val res = List(n) { r -> List(n) { c -> cleanVal(matrixA[r][c] + matrixB[r][c]) } }
                MatrixCalcResult(op, n, matrix = res, determinantA = detA, traceA = trA, rankA = rankA, isInvertible = invertible)
            }
            MatrixOperation.SUBTRACT -> {
                val res = List(n) { r -> List(n) { c -> cleanVal(matrixA[r][c] - matrixB[r][c]) } }
                MatrixCalcResult(op, n, matrix = res, determinantA = detA, traceA = trA, rankA = rankA, isInvertible = invertible)
            }
            MatrixOperation.MULTIPLY -> {
                val res = List(n) { r ->
                    List(n) { c ->
                        var sum = 0.0
                        for (k in 0 until n) sum += matrixA[r][k] * matrixB[k][c]
                        cleanVal(sum)
                    }
                }
                MatrixCalcResult(op, n, matrix = res, determinantA = detA, traceA = trA, rankA = rankA, isInvertible = invertible)
            }
            MatrixOperation.DET_A -> {
                MatrixCalcResult(op, n, scalar = cleanVal(detA), determinantA = detA, traceA = trA, rankA = rankA, isInvertible = invertible)
            }
            MatrixOperation.TRACE_A -> {
                MatrixCalcResult(op, n, scalar = cleanVal(trA), determinantA = detA, traceA = trA, rankA = rankA, isInvertible = invertible)
            }
            MatrixOperation.TRANSPOSE_A -> {
                val res = List(n) { r -> List(n) { c -> cleanVal(matrixA[c][r]) } }
                MatrixCalcResult(op, n, matrix = res, determinantA = detA, traceA = trA, rankA = rankA, isInvertible = invertible)
            }
            MatrixOperation.INV_A -> {
                val inv = inverse(matrixA)
                if (inv == null) {
                    MatrixCalcResult(
                        op, n,
                        determinantA = detA,
                        traceA = trA,
                        rankA = rankA,
                        isInvertible = false,
                        error = "Matrix A is singular (det = 0); inverse does not exist"
                    )
                } else {
                    MatrixCalcResult(op, n, matrix = inv, determinantA = detA, traceA = trA, rankA = rankA, isInvertible = true)
                }
            }
        }
    }

    fun trace(matrix: List<List<Double>>): Double {
        var sum = 0.0
        for (i in matrix.indices) {
            sum += matrix[i][i]
        }
        return cleanVal(sum)
    }

    fun determinant(matrix: List<List<Double>>): Double {
        val n = matrix.size
        val work = Array(n) { r -> DoubleArray(n) { c -> matrix[r][c] } }
        var det = 1.0
        for (col in 0 until n) {
            var pivotRow = col
            var maxVal = abs(work[col][col])
            for (r in col + 1 until n) {
                val v = abs(work[r][col])
                if (v > maxVal) {
                    maxVal = v
                    pivotRow = r
                }
            }
            if (maxVal < 1e-11) return 0.0
            if (pivotRow != col) {
                val tmp = work[col]
                work[col] = work[pivotRow]
                work[pivotRow] = tmp
                det = -det
            }
            val pivot = work[col][col]
            det *= pivot
            for (r in col + 1 until n) {
                val factor = work[r][col] / pivot
                for (c in col until n) {
                    work[r][c] -= factor * work[col][c]
                }
            }
        }
        return cleanVal(det)
    }

    fun rank(matrix: List<List<Double>>): Int {
        val n = matrix.size
        val work = Array(n) { r -> DoubleArray(n) { c -> matrix[r][c] } }
        var rank = 0
        var row = 0
        for (col in 0 until n) {
            if (row >= n) break
            var pivotRow = row
            var maxVal = abs(work[row][col])
            for (r in row + 1 until n) {
                val v = abs(work[r][col])
                if (v > maxVal) {
                    maxVal = v
                    pivotRow = r
                }
            }
            if (maxVal < 1e-9) continue
            val tmp = work[row]
            work[row] = work[pivotRow]
            work[pivotRow] = tmp
            val pivot = work[row][col]
            for (r in row + 1 until n) {
                val factor = work[r][col] / pivot
                for (c in col until n) {
                    work[r][c] -= factor * work[row][c]
                }
            }
            rank++
            row++
        }
        return rank
    }

    fun inverse(matrix: List<List<Double>>): List<List<Double>>? {
        val n = matrix.size
        val aug = Array(n) { r ->
            DoubleArray(2 * n) { c ->
                if (c < n) matrix[r][c] else if (c - n == r) 1.0 else 0.0
            }
        }
        for (col in 0 until n) {
            var pivotRow = col
            var maxVal = abs(aug[col][col])
            for (r in col + 1 until n) {
                val v = abs(aug[r][col])
                if (v > maxVal) {
                    maxVal = v
                    pivotRow = r
                }
            }
            if (maxVal < 1e-10) return null
            if (pivotRow != col) {
                val tmp = aug[col]
                aug[col] = aug[pivotRow]
                aug[pivotRow] = tmp
            }
            val pivot = aug[col][col]
            for (c in 0 until 2 * n) {
                aug[col][c] /= pivot
            }
            for (r in 0 until n) {
                if (r != col) {
                    val factor = aug[r][col]
                    for (c in 0 until 2 * n) {
                        aug[r][c] -= factor * aug[col][c]
                    }
                }
            }
        }
        return List(n) { r ->
            List(n) { c -> cleanVal(aug[r][n + c]) }
        }
    }

    fun formatMatrixText(matrix: List<List<Double>>): String {
        return matrix.joinToString("\n") { row ->
            "[ " + row.joinToString("   ") { MathEvaluator.formatDisplayNumber(it) } + " ]"
        }
    }

    private fun cleanVal(v: Double): Double = if (abs(v) < 1e-10) 0.0 else v
}
