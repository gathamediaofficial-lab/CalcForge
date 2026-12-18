package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.domain.AlgebraStatsEngine
import com.example.domain.AngleMode
import com.example.domain.BaseReadouts
import com.example.domain.BitWidth
import com.example.domain.BitwiseOp
import com.example.domain.CalculusMode
import com.example.domain.CalculusSolverEngine
import com.example.domain.ComplexCalcResult
import com.example.domain.ComplexInputFormat
import com.example.domain.ComplexMatrixEngine
import com.example.domain.ComplexMatrixMode
import com.example.domain.ComplexNum
import com.example.domain.ComplexOp
import com.example.domain.DerivativeResult
import com.example.domain.EquationSolveResult
import com.example.domain.GeometryEngine
import com.example.domain.GeometryMode
import com.example.domain.IntegralResult
import com.example.domain.LinearSystemResult
import com.example.domain.MatrixCalcResult
import com.example.domain.MatrixOperation
import com.example.domain.MatrixSize
import com.example.domain.NumberBase
import com.example.domain.ProgrammerEngine
import com.example.domain.QuadraticResult
import com.example.domain.Shape2DType
import com.example.domain.ShapeGeometryResult
import com.example.domain.Solid3DType
import com.example.domain.StatisticsResult
import com.example.domain.TriangleSolution
import com.example.domain.TriangleSolveCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class SolverSubTab {
    QUADRATIC, CALCULUS, LINEAR_SYSTEM, COMPLEX_MATRIX, STATISTICS, PROGRAMMER, GEOMETRY
}

enum class LinearSystemSize(val dim: Int) {
    TWO_BY_TWO(2), THREE_BY_THREE(3)
}

data class SolverUiState(
    val activeTab: SolverSubTab = SolverSubTab.QUADRATIC,
    // Quadratic ax^2 + bx + c = 0
    val quadAText: String = "1",
    val quadBText: String = "-5",
    val quadCText: String = "6",
    val quadraticResult: QuadraticResult? = null,
    // 2x2 and 3x3 Linear Systems
    val systemSize: LinearSystemSize = LinearSystemSize.TWO_BY_TWO,
    val matrixCells: List<List<String>> = listOf(
        listOf("2", "1", "-1", "8"),
        listOf("-3", "-1", "2", "-11"),
        listOf("-2", "1", "2", "-3")
    ),
    val linearSystemResult: LinearSystemResult? = null,
    // Statistics & Regression
    val statsXText: String = "12, 15, 18, 22, 25, 29, 31",
    val statsYText: String = "24, 29, 37, 45, 49, 58, 63",
    val enableRegression: Boolean = false,
    val statsResult: StatisticsResult? = null,
    // Programmer Base-N & Bitwise
    val progBase: NumberBase = NumberBase.DEC,
    val progBitWidth: BitWidth = BitWidth.DWORD,
    val progInputText: String = "42",
    val progCurrentValue: Long = 42L,
    val progAccumulator: Long? = null,
    val progPendingOp: BitwiseOp? = null,
    val progStartNewInput: Boolean = false,
    val progError: String? = null,
    val progShowBitPanel: Boolean = false,
    val progReadouts: BaseReadouts = ProgrammerEngine.allReadouts(42L, BitWidth.DWORD),
    // Geometry & Triangle Solver
    val geometryMode: GeometryMode = GeometryMode.TRIANGLE_SOLVER,
    val triangleCase: TriangleSolveCase = TriangleSolveCase.SSS,
    val shape2DType: Shape2DType = Shape2DType.CIRCLE,
    val solid3DType: Solid3DType = Solid3DType.CYLINDER,
    val geoAngleMode: AngleMode = AngleMode.DEG,
    val geoParam1Text: String = "3",
    val geoParam2Text: String = "4",
    val geoParam3Text: String = "5",
    val triangleSolution: TriangleSolution? = null,
    val shapeGeometryResult: ShapeGeometryResult? = null,
    // Numerical Solver & Calculus Toolkit
    val calculusMode: CalculusMode = CalculusMode.EQUATION_ROOTS,
    val calcAngleMode: AngleMode = AngleMode.RAD,
    val calcExprText: String = "x^3 - 2x = 5",
    val calcIntervalMinText: String = "-10",
    val calcIntervalMaxText: String = "10",
    val calcInitialGuessText: String = "2",
    val calcPointXText: String = "1.5",
    val calcIntegralAText: String = "0",
    val calcIntegralBText: String = "3",
    val equationSolveResult: EquationSolveResult? = null,
    val derivativeResult: DerivativeResult? = null,
    val integralResult: IntegralResult? = null,
    // Complex Numbers & Matrix Algebra
    val complexMatrixMode: ComplexMatrixMode = ComplexMatrixMode.COMPLEX,
    val complexInputFormat: ComplexInputFormat = ComplexInputFormat.RECTANGULAR,
    val complexOp: ComplexOp = ComplexOp.ADD,
    val z1AText: String = "3",
    val z1BText: String = "4",
    val z2AText: String = "1",
    val z2BText: String = "-2",
    val complexPowText: String = "2",
    val complexResult: ComplexCalcResult? = null,
    val matrixSize: MatrixSize = MatrixSize.TWO,
    val matrixOperation: MatrixOperation = MatrixOperation.MULTIPLY,
    val matACells: List<List<String>> = listOf(
        listOf("2", "1", "0", "0"),
        listOf("1", "3", "0", "0"),
        listOf("0", "0", "1", "0"),
        listOf("0", "0", "0", "1")
    ),
    val matBCells: List<List<String>> = listOf(
        listOf("4", "-1", "0", "0"),
        listOf("2", "5", "0", "0"),
        listOf("0", "0", "1", "0"),
        listOf("0", "0", "0", "1")
    ),
    val matrixResult: MatrixCalcResult? = null
)

class SolverViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        recomputeAll(SolverUiState())
    )
    val uiState: StateFlow<SolverUiState> = _uiState.asStateFlow()

    fun selectTab(tab: SolverSubTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    // --- Quadratic Actions ---

    fun onQuadAChanged(raw: String) {
        val clean = sanitizeSignedDecimal(raw, 10)
        _uiState.update { recomputeQuadratic(it.copy(quadAText = clean)) }
    }

    fun onQuadBChanged(raw: String) {
        val clean = sanitizeSignedDecimal(raw, 10)
        _uiState.update { recomputeQuadratic(it.copy(quadBText = clean)) }
    }

    fun onQuadCChanged(raw: String) {
        val clean = sanitizeSignedDecimal(raw, 10)
        _uiState.update { recomputeQuadratic(it.copy(quadCText = clean)) }
    }

    fun buildQuadraticPlotExpression(): String? {
        val s = _uiState.value
        val a = parseSignedDouble(s.quadAText) ?: return null
        val b = parseSignedDouble(s.quadBText) ?: 0.0
        val c = parseSignedDouble(s.quadCText) ?: 0.0
        return buildString {
            append("${formatTermCoeff(a)}×x^2")
            append(if (b >= 0) "+${formatTermCoeff(b)}×x" else "−${formatTermCoeff(-b)}×x")
            append(if (c >= 0) "+${formatTermCoeff(c)}" else "−${formatTermCoeff(-c)}")
        }
    }

    // --- Linear System Actions ---

    fun selectSystemSize(size: LinearSystemSize) {
        _uiState.update { recomputeLinearSystem(it.copy(systemSize = size)) }
    }

    fun onMatrixCellChanged(row: Int, col: Int, raw: String) {
        val clean = sanitizeSignedDecimal(raw, 9)
        _uiState.update { state ->
            val updatedRows = state.matrixCells.mapIndexed { r, rowList ->
                if (r == row) {
                    rowList.mapIndexed { c, old -> if (c == col) clean else old }
                } else {
                    rowList
                }
            }
            recomputeLinearSystem(state.copy(matrixCells = updatedRows))
        }
    }

    // --- Statistics Actions ---

    fun onStatsXChanged(raw: String) {
        _uiState.update { recomputeStats(it.copy(statsXText = raw)) }
    }

    fun onStatsYChanged(raw: String) {
        _uiState.update { recomputeStats(it.copy(statsYText = raw)) }
    }

    fun toggleRegression(enabled: Boolean) {
        _uiState.update { recomputeStats(it.copy(enableRegression = enabled)) }
    }

    // --- Geometry Actions ---

    fun selectGeometryMode(mode: GeometryMode) {
        _uiState.update { state ->
            val updated = when (mode) {
                GeometryMode.TRIANGLE_SOLVER -> state.copy(
                    geometryMode = mode,
                    geoParam1Text = "3",
                    geoParam2Text = "4",
                    geoParam3Text = "5"
                )
                GeometryMode.SHAPES_2D -> state.copy(
                    geometryMode = mode,
                    geoParam1Text = "5",
                    geoParam2Text = "8",
                    geoParam3Text = "4"
                )
                GeometryMode.SOLIDS_3D -> state.copy(
                    geometryMode = mode,
                    geoParam1Text = "4",
                    geoParam2Text = "10",
                    geoParam3Text = "6"
                )
            }
            recomputeGeometry(updated)
        }
    }

    fun selectTriangleCase(solveCase: TriangleSolveCase) {
        _uiState.update { state ->
            val updated = when (solveCase) {
                TriangleSolveCase.SSS -> state.copy(triangleCase = solveCase, geoParam1Text = "3", geoParam2Text = "4", geoParam3Text = "5")
                TriangleSolveCase.SAS -> state.copy(
                    triangleCase = solveCase,
                    geoParam1Text = "5",
                    geoParam2Text = if (state.geoAngleMode == AngleMode.DEG) "60" else "1.0472",
                    geoParam3Text = "7"
                )
                TriangleSolveCase.ASA -> state.copy(
                    triangleCase = solveCase,
                    geoParam1Text = if (state.geoAngleMode == AngleMode.DEG) "45" else "0.7854",
                    geoParam2Text = "10",
                    geoParam3Text = if (state.geoAngleMode == AngleMode.DEG) "60" else "1.0472"
                )
                TriangleSolveCase.AAS -> state.copy(
                    triangleCase = solveCase,
                    geoParam1Text = if (state.geoAngleMode == AngleMode.DEG) "35" else "0.6109",
                    geoParam2Text = if (state.geoAngleMode == AngleMode.DEG) "75" else "1.309",
                    geoParam3Text = "8"
                )
            }
            recomputeGeometry(updated)
        }
    }

    fun selectShape2D(shape: Shape2DType) {
        _uiState.update { recomputeGeometry(it.copy(shape2DType = shape)) }
    }

    fun selectSolid3D(solid: Solid3DType) {
        _uiState.update { recomputeGeometry(it.copy(solid3DType = solid)) }
    }

    fun syncGeometryAngleMode(angleMode: AngleMode) {
        _uiState.update { state ->
            val updated = state.copy(
                geoAngleMode = angleMode,
                calcAngleMode = angleMode
            )
            recomputeComplex(recomputeCalculus(recomputeGeometry(updated)))
        }
    }

    fun onGeoParam1Changed(raw: String) {
        _uiState.update { recomputeGeometry(it.copy(geoParam1Text = sanitizePositiveDecimal(raw))) }
    }

    fun onGeoParam2Changed(raw: String) {
        _uiState.update { recomputeGeometry(it.copy(geoParam2Text = sanitizePositiveDecimal(raw))) }
    }

    fun onGeoParam3Changed(raw: String) {
        _uiState.update { recomputeGeometry(it.copy(geoParam3Text = sanitizePositiveDecimal(raw))) }
    }

    // --- Numerical Solver & Calculus Actions ---

    fun selectCalculusMode(mode: CalculusMode) {
        _uiState.update { state ->
            val defaultExpr = when (mode) {
                CalculusMode.EQUATION_ROOTS -> if (state.calcExprText.contains('=')) state.calcExprText else "x^3 - 2x = 5"
                CalculusMode.DERIVATIVE, CalculusMode.INTEGRAL -> {
                    if (state.calcExprText.contains('=') || state.calcExprText.isBlank()) "x^2 * cos(x)" else state.calcExprText
                }
            }
            recomputeCalculus(state.copy(calculusMode = mode, calcExprText = defaultExpr))
        }
    }

    fun onCalculusExprChanged(raw: String) {
        _uiState.update { recomputeCalculus(it.copy(calcExprText = raw)) }
    }

    fun insertCalculusToken(token: String) {
        _uiState.update { state ->
            recomputeCalculus(state.copy(calcExprText = state.calcExprText + token))
        }
    }

    fun onCalculusIntervalMinChanged(raw: String) {
        _uiState.update { recomputeCalculus(it.copy(calcIntervalMinText = sanitizeSignedDecimal(raw, 10))) }
    }

    fun onCalculusIntervalMaxChanged(raw: String) {
        _uiState.update { recomputeCalculus(it.copy(calcIntervalMaxText = sanitizeSignedDecimal(raw, 10))) }
    }

    fun onCalculusInitialGuessChanged(raw: String) {
        _uiState.update { recomputeCalculus(it.copy(calcInitialGuessText = sanitizeSignedDecimal(raw, 10))) }
    }

    fun onCalculusPointXChanged(raw: String) {
        _uiState.update { recomputeCalculus(it.copy(calcPointXText = sanitizeSignedDecimal(raw, 10))) }
    }

    fun onCalculusIntegralAChanged(raw: String) {
        _uiState.update { recomputeCalculus(it.copy(calcIntegralAText = sanitizeSignedDecimal(raw, 10))) }
    }

    fun onCalculusIntegralBChanged(raw: String) {
        _uiState.update { recomputeCalculus(it.copy(calcIntegralBText = sanitizeSignedDecimal(raw, 10))) }
    }

    // --- Complex Numbers & Matrix Algebra Actions ---

    fun selectComplexMatrixMode(mode: ComplexMatrixMode) {
        _uiState.update { it.copy(complexMatrixMode = mode) }
    }

    fun selectComplexInputFormat(format: ComplexInputFormat) {
        _uiState.update { recomputeComplex(it.copy(complexInputFormat = format)) }
    }

    fun selectComplexOp(op: ComplexOp) {
        _uiState.update { recomputeComplex(it.copy(complexOp = op)) }
    }

    fun onZ1AChanged(raw: String) {
        _uiState.update { recomputeComplex(it.copy(z1AText = sanitizeSignedDecimal(raw, 10))) }
    }

    fun onZ1BChanged(raw: String) {
        _uiState.update { recomputeComplex(it.copy(z1BText = sanitizeSignedDecimal(raw, 10))) }
    }

    fun onZ2AChanged(raw: String) {
        _uiState.update { recomputeComplex(it.copy(z2AText = sanitizeSignedDecimal(raw, 10))) }
    }

    fun onZ2BChanged(raw: String) {
        _uiState.update { recomputeComplex(it.copy(z2BText = sanitizeSignedDecimal(raw, 10))) }
    }

    fun onComplexPowChanged(raw: String) {
        _uiState.update { recomputeComplex(it.copy(complexPowText = sanitizeSignedDecimal(raw, 6))) }
    }

    fun selectMatrixSize(size: MatrixSize) {
        _uiState.update { recomputeMatrix(it.copy(matrixSize = size)) }
    }

    fun selectMatrixOperation(op: MatrixOperation) {
        _uiState.update { recomputeMatrix(it.copy(matrixOperation = op)) }
    }

    fun onMatACellChanged(row: Int, col: Int, raw: String) {
        val clean = sanitizeSignedDecimal(raw, 8)
        _uiState.update { state ->
            val updated = state.matACells.mapIndexed { r, rowList ->
                if (r == row) rowList.mapIndexed { c, old -> if (c == col) clean else old } else rowList
            }
            recomputeMatrix(state.copy(matACells = updated))
        }
    }

    fun onMatBCellChanged(row: Int, col: Int, raw: String) {
        val clean = sanitizeSignedDecimal(raw, 8)
        _uiState.update { state ->
            val updated = state.matBCells.mapIndexed { r, rowList ->
                if (r == row) rowList.mapIndexed { c, old -> if (c == col) clean else old } else rowList
            }
            recomputeMatrix(state.copy(matBCells = updated))
        }
    }

    fun setMatrixIdentity(isMatrixA: Boolean) {
        val identity = List(4) { r ->
            List(4) { c -> if (r == c) "1" else "0" }
        }
        _uiState.update { state ->
            val next = if (isMatrixA) state.copy(matACells = identity) else state.copy(matBCells = identity)
            recomputeMatrix(next)
        }
    }

    fun clearMatrix(isMatrixA: Boolean) {
        val zeros = List(4) { List(4) { "0" } }
        _uiState.update { state ->
            val next = if (isMatrixA) state.copy(matACells = zeros) else state.copy(matBCells = zeros)
            recomputeMatrix(next)
        }
    }

    fun swapMatrices() {
        _uiState.update { state ->
            recomputeMatrix(state.copy(matACells = state.matBCells, matBCells = state.matACells))
        }
    }

    // --- Programmer Base-N Actions ---

    fun selectProgBase(base: NumberBase) {
        _uiState.update { state ->
            val formatted = ProgrammerEngine.formatRaw(state.progCurrentValue, base, state.progBitWidth)
            state.copy(
                progBase = base,
                progInputText = formatted,
                progStartNewInput = false,
                progError = null
            )
        }
    }

    fun selectProgBitWidth(width: BitWidth) {
        _uiState.update { state ->
            val masked = ProgrammerEngine.maskValue(state.progCurrentValue, width)
            val accMasked = state.progAccumulator?.let { ProgrammerEngine.maskValue(it, width) }
            val formatted = ProgrammerEngine.formatRaw(masked, state.progBase, width)
            state.copy(
                progBitWidth = width,
                progCurrentValue = masked,
                progAccumulator = accMasked,
                progInputText = formatted,
                progError = null,
                progReadouts = ProgrammerEngine.allReadouts(masked, width)
            )
        }
    }

    fun toggleProgBitPanel() {
        _uiState.update { it.copy(progShowBitPanel = !it.progShowBitPanel) }
    }

    fun onProgDigit(digit: String) {
        _uiState.update { state ->
            val upper = digit.uppercase()
            if (upper.length != 1 || !ProgrammerEngine.isValidDigitForBase(upper[0], state.progBase)) {
                return@update state
            }
            val nextText = if (state.progStartNewInput || state.progInputText == "0") {
                upper
            } else {
                state.progInputText + upper
            }
            val parsed = ProgrammerEngine.parseInput(nextText, state.progBase, state.progBitWidth)
                ?: return@update state
            state.copy(
                progInputText = nextText,
                progCurrentValue = parsed,
                progStartNewInput = false,
                progError = null,
                progReadouts = ProgrammerEngine.allReadouts(parsed, state.progBitWidth)
            )
        }
    }

    fun onProgBackspace() {
        _uiState.update { state ->
            val nextText = if (state.progStartNewInput || state.progInputText.length <= 1 ||
                (state.progInputText.length == 2 && state.progInputText.startsWith("-"))
            ) {
                "0"
            } else {
                state.progInputText.dropLast(1)
            }
            val parsed = ProgrammerEngine.parseInput(nextText, state.progBase, state.progBitWidth) ?: 0L
            state.copy(
                progInputText = nextText,
                progCurrentValue = parsed,
                progStartNewInput = false,
                progError = null,
                progReadouts = ProgrammerEngine.allReadouts(parsed, state.progBitWidth)
            )
        }
    }

    fun onProgClear() {
        _uiState.update { state ->
            state.copy(
                progInputText = "0",
                progCurrentValue = 0L,
                progAccumulator = null,
                progPendingOp = null,
                progStartNewInput = false,
                progError = null,
                progReadouts = ProgrammerEngine.allReadouts(0L, state.progBitWidth)
            )
        }
    }

    fun onProgToggleSign() {
        _uiState.update { state ->
            val negated = ProgrammerEngine.maskValue(
                -ProgrammerEngine.signExtend(state.progCurrentValue, state.progBitWidth),
                state.progBitWidth
            )
            val formatted = ProgrammerEngine.formatRaw(negated, state.progBase, state.progBitWidth)
            state.copy(
                progCurrentValue = negated,
                progInputText = formatted,
                progStartNewInput = false,
                progError = null,
                progReadouts = ProgrammerEngine.allReadouts(negated, state.progBitWidth)
            )
        }
    }

    fun onProgNot() {
        _uiState.update { state ->
            val inverted = ProgrammerEngine.applyNot(state.progCurrentValue, state.progBitWidth)
            val formatted = ProgrammerEngine.formatRaw(inverted, state.progBase, state.progBitWidth)
            state.copy(
                progCurrentValue = inverted,
                progInputText = formatted,
                progStartNewInput = true,
                progError = null,
                progReadouts = ProgrammerEngine.allReadouts(inverted, state.progBitWidth)
            )
        }
    }

    fun onProgOperator(op: BitwiseOp) {
        _uiState.update { state ->
            val lhs = state.progAccumulator
            val pending = state.progPendingOp
            if (lhs != null && pending != null && !state.progStartNewInput) {
                val res = ProgrammerEngine.applyBinaryOp(lhs, state.progCurrentValue, pending, state.progBitWidth)
                if (res == null) {
                    return@update state.copy(
                        progError = "Division by zero",
                        progAccumulator = null,
                        progPendingOp = null,
                        progStartNewInput = true
                    )
                }
                val formatted = ProgrammerEngine.formatRaw(res, state.progBase, state.progBitWidth)
                state.copy(
                    progCurrentValue = res,
                    progInputText = formatted,
                    progAccumulator = res,
                    progPendingOp = op,
                    progStartNewInput = true,
                    progError = null,
                    progReadouts = ProgrammerEngine.allReadouts(res, state.progBitWidth)
                )
            } else {
                state.copy(
                    progAccumulator = state.progCurrentValue,
                    progPendingOp = op,
                    progStartNewInput = true,
                    progError = null
                )
            }
        }
    }

    fun onProgEquals() {
        _uiState.update { state ->
            val lhs = state.progAccumulator ?: return@update state
            val pending = state.progPendingOp ?: return@update state
            val res = ProgrammerEngine.applyBinaryOp(lhs, state.progCurrentValue, pending, state.progBitWidth)
            if (res == null) {
                return@update state.copy(
                    progError = "Division by zero",
                    progAccumulator = null,
                    progPendingOp = null,
                    progStartNewInput = true
                )
            }
            val formatted = ProgrammerEngine.formatRaw(res, state.progBase, state.progBitWidth)
            state.copy(
                progCurrentValue = res,
                progInputText = formatted,
                progAccumulator = null,
                progPendingOp = null,
                progStartNewInput = true,
                progError = null,
                progReadouts = ProgrammerEngine.allReadouts(res, state.progBitWidth)
            )
        }
    }

    fun onProgToggleBit(bitIndex: Int) {
        _uiState.update { state ->
            val next = ProgrammerEngine.toggleBit(state.progCurrentValue, bitIndex, state.progBitWidth)
            val formatted = ProgrammerEngine.formatRaw(next, state.progBase, state.progBitWidth)
            state.copy(
                progCurrentValue = next,
                progInputText = formatted,
                progStartNewInput = false,
                progError = null,
                progReadouts = ProgrammerEngine.allReadouts(next, state.progBitWidth)
            )
        }
    }

    private fun recomputeAll(state: SolverUiState): SolverUiState =
        recomputeMatrix(
            recomputeComplex(
                recomputeCalculus(
                    recomputeGeometry(
                        recomputeStats(recomputeLinearSystem(recomputeQuadratic(state)))
                    )
                )
            )
        )

    private fun recomputeCalculus(state: SolverUiState): SolverUiState {
        return when (state.calculusMode) {
            CalculusMode.EQUATION_ROOTS -> {
                val xMin = parseSignedDouble(state.calcIntervalMinText) ?: -10.0
                val xMax = parseSignedDouble(state.calcIntervalMaxText) ?: 10.0
                val guess = parseSignedDouble(state.calcInitialGuessText)
                val res = CalculusSolverEngine.solveEquation(
                    rawExpression = state.calcExprText,
                    xMin = xMin,
                    xMax = xMax,
                    initialGuess = guess,
                    angleMode = state.calcAngleMode
                )
                state.copy(equationSolveResult = res, derivativeResult = null, integralResult = null)
            }

            CalculusMode.DERIVATIVE -> {
                val x0 = parseSignedDouble(state.calcPointXText) ?: Double.NaN
                val res = CalculusSolverEngine.evaluateDerivative(
                    rawExpression = state.calcExprText,
                    x0 = x0,
                    angleMode = state.calcAngleMode
                )
                state.copy(derivativeResult = res, equationSolveResult = null, integralResult = null)
            }

            CalculusMode.INTEGRAL -> {
                val a = parseSignedDouble(state.calcIntegralAText) ?: Double.NaN
                val b = parseSignedDouble(state.calcIntegralBText) ?: Double.NaN
                val res = CalculusSolverEngine.evaluateIntegral(
                    rawExpression = state.calcExprText,
                    lowerBound = a,
                    upperBound = b,
                    angleMode = state.calcAngleMode
                )
                state.copy(integralResult = res, equationSolveResult = null, derivativeResult = null)
            }
        }
    }

    private fun recomputeGeometry(state: SolverUiState): SolverUiState {
        val p1 = state.geoParam1Text.toDoubleOrNull()
        val p2 = state.geoParam2Text.toDoubleOrNull()
        val p3 = state.geoParam3Text.toDoubleOrNull()

        return when (state.geometryMode) {
            GeometryMode.TRIANGLE_SOLVER -> {
                val sol = if (p1 != null && p2 != null && p3 != null) {
                    GeometryEngine.solveTriangle(state.triangleCase, p1, p2, p3, state.geoAngleMode)
                } else null
                state.copy(triangleSolution = sol, shapeGeometryResult = null)
            }
            GeometryMode.SHAPES_2D -> {
                val res = if (p1 != null) {
                    GeometryEngine.calculate2D(state.shape2DType, p1, p2 ?: -1.0, p3 ?: -1.0)
                } else null
                state.copy(shapeGeometryResult = res, triangleSolution = null)
            }
            GeometryMode.SOLIDS_3D -> {
                val res = if (p1 != null) {
                    GeometryEngine.calculate3D(state.solid3DType, p1, p2 ?: -1.0, p3 ?: -1.0)
                } else null
                state.copy(shapeGeometryResult = res, triangleSolution = null)
            }
        }
    }

    private fun recomputeQuadratic(state: SolverUiState): SolverUiState {
        val a = parseSignedDouble(state.quadAText)
        val b = parseSignedDouble(state.quadBText)
        val c = parseSignedDouble(state.quadCText)
        val res = if (a != null && b != null && c != null) {
            AlgebraStatsEngine.solveQuadratic(a, b, c)
        } else null
        return state.copy(quadraticResult = res)
    }

    private fun recomputeLinearSystem(state: SolverUiState): SolverUiState {
        val n = state.systemSize.dim
        val matrix = mutableListOf<DoubleArray>()
        for (r in 0 until n) {
            val row = DoubleArray(n + 1)
            for (c in 0 until n) {
                val parsed = parseSignedDouble(state.matrixCells[r][c])
                    ?: return state.copy(linearSystemResult = null)
                row[c] = parsed
            }
            val rhsCol = 3
            val rhs = parseSignedDouble(state.matrixCells[r][rhsCol])
                ?: return state.copy(linearSystemResult = null)
            row[n] = rhs
            matrix.add(row)
        }
        return state.copy(linearSystemResult = AlgebraStatsEngine.solveLinearSystem(matrix))
    }

    private fun recomputeStats(state: SolverUiState): SolverUiState {
        val xVals = AlgebraStatsEngine.parseNumberList(state.statsXText)
        val yVals = if (state.enableRegression) {
            AlgebraStatsEngine.parseNumberList(state.statsYText)
        } else {
            emptyList()
        }
        val res = if (xVals.isNotEmpty()) {
            AlgebraStatsEngine.analyzeStats(xVals, yVals)
        } else null
        return state.copy(statsResult = res)
    }

    private fun recomputeComplex(state: SolverUiState): SolverUiState {
        val a1 = parseSignedDouble(state.z1AText) ?: return state.copy(complexResult = null)
        val b1 = parseSignedDouble(state.z1BText) ?: return state.copy(complexResult = null)
        val usesZ2 = state.complexOp in setOf(
            ComplexOp.ADD, ComplexOp.SUBTRACT, ComplexOp.MULTIPLY, ComplexOp.DIVIDE
        )
        val a2 = if (usesZ2) {
            parseSignedDouble(state.z2AText) ?: return state.copy(complexResult = null)
        } else {
            parseSignedDouble(state.z2AText) ?: 0.0
        }
        val b2 = if (usesZ2) {
            parseSignedDouble(state.z2BText) ?: return state.copy(complexResult = null)
        } else {
            parseSignedDouble(state.z2BText) ?: 0.0
        }
        val powExp = if (state.complexOp == ComplexOp.POWER) {
            parseSignedDouble(state.complexPowText) ?: return state.copy(complexResult = null)
        } else {
            parseSignedDouble(state.complexPowText) ?: 2.0
        }

        val z1 = if (state.complexInputFormat == ComplexInputFormat.POLAR) {
            ComplexNum.fromPolar(a1, b1, state.calcAngleMode)
        } else {
            ComplexNum(a1, b1)
        }
        val z2 = if (state.complexInputFormat == ComplexInputFormat.POLAR) {
            ComplexNum.fromPolar(a2, b2, state.calcAngleMode)
        } else {
            ComplexNum(a2, b2)
        }
        return state.copy(
            complexResult = ComplexMatrixEngine.evaluateComplex(
                z1 = z1,
                z2 = z2,
                op = state.complexOp,
                powerExponent = powExp,
                angleMode = state.calcAngleMode
            )
        )
    }

    private fun recomputeMatrix(state: SolverUiState): SolverUiState {
        val n = state.matrixSize.dim
        val matA = List(n) { r ->
            List(n) { c ->
                parseSignedDouble(state.matACells[r][c]) ?: return state.copy(matrixResult = null)
            }
        }
        val matB = List(n) { r ->
            List(n) { c ->
                val parsed = parseSignedDouble(state.matBCells[r][c])
                if (state.matrixOperation.usesMatrixB && parsed == null) {
                    return state.copy(matrixResult = null)
                }
                parsed ?: 0.0
            }
        }
        return state.copy(
            matrixResult = ComplexMatrixEngine.evaluateMatrix(
                matrixA = matA,
                matrixB = matB,
                op = state.matrixOperation
            )
        )
    }

    private fun sanitizePositiveDecimal(raw: String, maxLen: Int = 10): String {
        var dotSeen = false
        return buildString {
            for (c in raw) {
                if (length >= maxLen) break
                when {
                    c.isDigit() -> append(c)
                    c == '.' && !dotSeen -> {
                        dotSeen = true
                        append(c)
                    }
                }
            }
        }
    }

    private fun sanitizeSignedDecimal(raw: String, maxLen: Int): String {
        var dotSeen = false
        return buildString {
            for ((idx, c) in raw.withIndex()) {
                if (length >= maxLen) break
                when {
                    c.isDigit() -> append(c)
                    (c == '-' || c == '−') && idx == 0 && isEmpty() -> append('-')
                    c == '.' && !dotSeen -> {
                        dotSeen = true
                        append(c)
                    }
                }
            }
        }
    }

    private fun parseSignedDouble(raw: String): Double? =
        raw.replace('−', '-').toDoubleOrNull()?.takeIf { it.isFinite() }

    private fun formatTermCoeff(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
}
