package com.example

import com.example.data.CalculationHistoryEntity
import com.example.data.CustomFormula
import com.example.data.StartupTabPreference
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.domain.ActivityLevel
import com.example.domain.AlgebraStatsEngine
import com.example.domain.AngleMode
import com.example.domain.BiologicalSex
import com.example.domain.BitWidth
import com.example.domain.BitwiseOp
import com.example.domain.CalculusSolverEngine
import com.example.domain.ComplexMatrixEngine
import com.example.domain.ComplexNum
import com.example.domain.ComplexOp
import com.example.domain.CustomUnitSpec
import com.example.domain.DateCalculatorEngine
import com.example.domain.DateOffsetUnit
import com.example.domain.EvalResult
import com.example.domain.FinanceCalculatorEngine
import com.example.domain.FitnessGoal
import com.example.domain.GeometryEngine
import com.example.domain.GraphAnalysisEngine
import com.example.domain.GraphKeyPointType
import com.example.domain.HealthCalculatorEngine
import com.example.domain.LinearSystemStatus
import com.example.domain.MathEvaluator
import com.example.domain.MatrixOperation
import com.example.domain.NumberBase
import com.example.domain.NumberFormatEngine
import com.example.domain.OutputFormatMode
import com.example.domain.PhysicalConstants
import com.example.domain.ProgrammerEngine
import com.example.domain.QuadraticNature
import com.example.domain.RetailCalculatorEngine
import com.example.domain.Shape2DType
import com.example.domain.Solid3DType
import com.example.domain.SummaryCardBuilders
import com.example.domain.TapeEngine
import com.example.domain.TapeEntry
import com.example.domain.TapeOperator
import com.example.domain.TriangleSolveCase
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import com.example.ui.components.NaturalMathParser
import com.example.ui.components.NaturalNode
import com.example.ui.viewmodel.CalculatorUiState
import com.example.ui.viewmodel.HistoryViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class CalcForgeDomainTest {

    @Test
    fun basicArithmeticAndPrecedence() {
        val r1 = MathEvaluator.evaluate("2+3×4") as EvalResult.Success
        assertEquals(14.0, r1.value, 1e-9)

        val r2 = MathEvaluator.evaluate("(2+3)×4−10÷2") as EvalResult.Success
        assertEquals(15.0, r2.value, 1e-9)
    }

    @Test
    fun scientificFunctionsDegAndRad() {
        val sin30Deg = MathEvaluator.evaluate("sin(30)", AngleMode.DEG) as EvalResult.Success
        assertEquals(0.5, sin30Deg.value, 1e-9)

        val sin180Deg = MathEvaluator.evaluate("sin(180)", AngleMode.DEG) as EvalResult.Success
        assertEquals(0.0, sin180Deg.value, 1e-9)

        val cosPiRad = MathEvaluator.evaluate("cos(π)", AngleMode.RAD) as EvalResult.Success
        assertEquals(-1.0, cosPiRad.value, 1e-9)

        val asinHalf = MathEvaluator.evaluate("sin⁻¹(0.5)", AngleMode.DEG) as EvalResult.Success
        assertEquals(30.0, asinHalf.value, 1e-9)
    }

    @Test
    fun implicitMultiplicationAndPowersAndFactorial() {
        val twoPi = MathEvaluator.evaluate("2π") as EvalResult.Success
        assertEquals(2 * PI, twoPi.value, 1e-9)

        val powerRightAssoc = MathEvaluator.evaluate("2^3^2") as EvalResult.Success
        assertEquals(512.0, powerRightAssoc.value, 1e-9)

        val fact = MathEvaluator.evaluate("5!") as EvalResult.Success
        assertEquals(120.0, fact.value, 1e-9)

        val sqrtImplicit = MathEvaluator.evaluate("3√(16)") as EvalResult.Success
        assertEquals(12.0, sqrtImplicit.value, 1e-9)

        val autoClose = MathEvaluator.evaluate("log(1000") as EvalResult.Success
        assertEquals(3.0, autoClose.value, 1e-9)
    }

    @Test
    fun combinatoricsHyperbolicModAndPhysicalConstants() {
        val ncr = MathEvaluator.evaluate("nCr(10,3)") as EvalResult.Success
        assertEquals(120.0, ncr.value, 1e-9)

        val npr = MathEvaluator.evaluate("nPr(5,2)") as EvalResult.Success
        assertEquals(20.0, npr.value, 1e-9)

        val modVal = MathEvaluator.evaluate("17 mod 5") as EvalResult.Success
        assertEquals(2.0, modVal.value, 1e-9)

        val modCompact = MathEvaluator.evaluate("17mod5") as EvalResult.Success
        assertEquals(2.0, modCompact.value, 1e-9)

        val log2Val = MathEvaluator.evaluate("log₂(64)") as EvalResult.Success
        assertEquals(6.0, log2Val.value, 1e-9)

        val sinhZero = MathEvaluator.evaluate("sinh(0)") as EvalResult.Success
        assertEquals(0.0, sinhZero.value, 1e-9)

        val coshZero = MathEvaluator.evaluate("cosh(0)") as EvalResult.Success
        assertEquals(1.0, coshZero.value, 1e-9)

        val golden = MathEvaluator.evaluate("φ") as EvalResult.Success
        assertEquals(PhysicalConstants.bySymbol.getValue("φ"), golden.value, 1e-12)

        val speedOfLight = MathEvaluator.evaluate("c₀÷1000") as EvalResult.Success
        assertEquals(299792.458, speedOfLight.value, 1e-6)

        val avogadro = MathEvaluator.evaluate("Nₐ") as EvalResult.Success
        assertEquals(6.02214076e23, avogadro.value, 1e15)
    }

    @Test
    fun graphCompilationAndVariableX() {
        assertTrue(MathEvaluator.containsVariableX("2x+1"))
        assertFalse(MathEvaluator.containsVariableX("2+3×4"))

        val compiled = MathEvaluator.compileForGraph("x^2−4", AngleMode.RAD)
        assertNotNull(compiled)
        compiled!!
        assertEquals(-4.0, compiled.evaluateAt(0.0)!!, 1e-9)
        assertEquals(0.0, compiled.evaluateAt(2.0)!!, 1e-9)
        assertEquals(5.0, compiled.evaluateAt(-3.0)!!, 1e-9)

        val trigCompiled = MathEvaluator.compileForGraph("sin(x)", AngleMode.DEG)!!
        assertEquals(0.5, trigCompiled.evaluateAt(30.0)!!, 1e-9)
    }

    @Test
    fun contextualPercentageAndErrorHandling() {
        val addPercent = MathEvaluator.evaluate("200+10%") as EvalResult.Success
        assertEquals(220.0, addPercent.value, 1e-9)

        val divZero = MathEvaluator.evaluate("10÷0")
        assertTrue(divZero is EvalResult.Error)

        val tan90 = MathEvaluator.evaluate("tan(90)", AngleMode.DEG)
        assertTrue(tan90 is EvalResult.Error)
    }

    @Test
    fun unitConversionsIncludingCurrencyTimePhysicsChemistry() {
        // Currency (default + custom offline override)
        val cur = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.CURRENCY)
        val usd = cur.first { it.id == "usd" }
        val eur = cur.first { it.id == "eur" }
        assertEquals(92.0, UnitConverterEngine.convert(100.0, usd, eur), 1e-6)
        assertEquals(
            105.0,
            UnitConverterEngine.convert(100.0, usd, eur, mapOf("eur" to 1.05)),
            1e-6
        )

        // Expanded Time (week, fortnight, decade, century)
        val time = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.TIME)
        val wk = time.first { it.id == "wk" }
        val day = time.first { it.id == "d" }
        val dec = time.first { it.id == "dec" }
        val yr = time.first { it.id == "yr" }
        assertEquals(14.0, UnitConverterEngine.convert(2.0, wk, day), 1e-6)
        assertEquals(10.0, UnitConverterEngine.convert(1.0, dec, yr), 1e-6)

        // Physics (Force & Power & Charge)
        val force = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.FORCE)
        val kn = force.first { it.id == "kn" }
        val n = force.first { it.id == "n" }
        assertEquals(1000.0, UnitConverterEngine.convert(1.0, kn, n), 1e-6)

        val charge = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.ELECTRIC_CHARGE)
        val ah = charge.first { it.id == "ah" }
        val c = charge.first { it.id == "c" }
        assertEquals(3600.0, UnitConverterEngine.convert(1.0, ah, c), 1e-6)

        // Chemistry (Moles, Molarity, Density)
        val mols = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.AMOUNT_OF_SUBSTANCE)
        assertEquals(1000.0, UnitConverterEngine.convert(1.0, mols.first { it.id == "mol" }, mols.first { it.id == "mmol" }), 1e-6)

        val density = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.DENSITY)
        assertEquals(1000.0, UnitConverterEngine.convert(1.0, density.first { it.id == "g_cm3" }, density.first { it.id == "kg_m3" }), 1e-6)

        // Every category has valid default pairs
        UnitCategory.entries.forEach { category ->
            val (from, to) = UnitConverterEngine.defaultPair(category)
            val result = UnitConverterEngine.convert(1.0, from, to)
            assertTrue("Expected finite result for $category", result.isFinite())
        }
    }

    @Test
    fun dateCalculatorExactDaysAndOffsets() {
        // 2024 is a leap year -> Jan 1, 2024 to Jan 1, 2025 = 366 days
        val jan1_2024 = DateCalculatorEngine.utcDateMillis(2024, 0, 1)
        val jan1_2025 = DateCalculatorEngine.utcDateMillis(2025, 0, 1)
        val diff = DateCalculatorEngine.daysBetween(jan1_2024, jan1_2025, includeEndDate = false)
        assertEquals(366L, diff.totalDays)
        assertEquals(1, diff.years)
        assertEquals(0, diff.months)
        assertEquals(0, diff.days)
        assertEquals(366L, diff.weekdays + diff.weekendDays)

        // Add 2 weeks to Jan 1, 2025 -> Jan 15, 2025
        val plus2Weeks = DateCalculatorEngine.addOffset(jan1_2025, 2, DateOffsetUnit.WEEKS, subtract = false)
        assertEquals(DateCalculatorEngine.utcDateMillis(2025, 0, 15), plus2Weeks)
    }

    @Test
    fun healthCalculatorMetricsValid() {
        val metrics = HealthCalculatorEngine.calculate(
            sex = BiologicalSex.MALE,
            ageYears = 28,
            heightCm = 175.0,
            weightKg = 72.0,
            waistCm = 82.0,
            neckCm = 38.0,
            hipCm = 96.0,
            activityLevel = ActivityLevel.MODERATE
        )
        assertNotNull(metrics)
        metrics!!
        assertEquals(23.51, metrics.bmi, 0.05)
        assertEquals("Normal", metrics.bmiCategory)
        assertTrue(metrics.bodyFatPercent in 8.0..25.0)
        assertTrue(metrics.boneMassKg in 2.2..4.2)
        assertTrue(metrics.muscleMassKg in 25.0..40.0)
        assertTrue(metrics.bodyWaterPercent in 50.0..66.0)
        assertTrue(metrics.idealBodyWeightKg in 62.0..76.0)
        assertEquals(82.0 / 96.0, metrics.waistToHipRatio!!, 1e-4)
        assertEquals("Low Risk", metrics.whrCategory)
        assertTrue(metrics.dailyWaterLiters in 2.0..3.5)
        assertTrue(metrics.dailyProteinGrams in 80..120)
        assertTrue(metrics.visceralFatRating in 1..15)
        assertTrue(metrics.estimatedBodyAge in 18..40)
        assertTrue(metrics.bmrKcal > 1400)
        assertTrue(metrics.tdeeKcal > metrics.bmrKcal)
    }

    @Test
    fun historyCsvEscapesQuotesAndCommasWithNotes() {
        val csv = HistoryViewModel.toCsv(
            listOf(
                CalculationHistoryEntity(
                    id = 1,
                    expression = "nCr(10,3)",
                    result = "120",
                    rawResult = 120.0,
                    angleMode = "DEG",
                    isScientific = true,
                    isPinned = true,
                    timestamp = 1700000000000L,
                    note = "Lab \"Trial\", A"
                )
            )
        )
        assertTrue(csv.startsWith("Timestamp,Expression,Result,AngleMode,Scientific,Pinned,Label"))
        assertTrue(csv.contains("\"nCr(10,3)\""))
        assertTrue(csv.contains("\"Lab \"\"Trial\"\", A\""))
    }

    @Test
    fun graphAnalysisRootsExtremaIntersectionsDerivativeIntegralAndTable() {
        val quad = MathEvaluator.compileForGraph("x^2−4", AngleMode.RAD)!!
        val roots = GraphAnalysisEngine.findRoots(quad, -5.0, 5.0)
        assertEquals(2, roots.size)
        assertEquals(-2.0, roots[0].x, 1e-4)
        assertEquals(2.0, roots[1].x, 1e-4)

        val inverted = MathEvaluator.compileForGraph("5−(x−1)^2", AngleMode.RAD)!!
        val extrema = GraphAnalysisEngine.findExtrema(inverted, -3.0, 5.0)
        assertEquals(1, extrema.size)
        assertEquals(GraphKeyPointType.LOCAL_MAX, extrema[0].type)
        assertEquals(1.0, extrema[0].x, 1e-3)
        assertEquals(5.0, extrema[0].y, 1e-3)

        val line = MathEvaluator.compileForGraph("x", AngleMode.RAD)!!
        val parabola = MathEvaluator.compileForGraph("x^2", AngleMode.RAD)!!
        val intersections = GraphAnalysisEngine.findIntersections(line, parabola, -2.0, 2.0)
        assertEquals(2, intersections.size)
        assertEquals(0.0, intersections[0].x, 1e-3)
        assertEquals(1.0, intersections[1].x, 1e-3)

        val slopeAt3 = GraphAnalysisEngine.numericalDerivative(parabola, 3.0)!!
        assertEquals(6.0, slopeAt3, 1e-4)

        val area0To3 = GraphAnalysisEngine.numericalIntegral(parabola, 0.0, 3.0)!!
        assertEquals(9.0, area0To3, 1e-5)

        val table = GraphAnalysisEngine.generateValueTable(parabola, startX = 0.0, stepX = 1.0, count = 4)
        assertEquals(4, table.size)
        assertEquals(0.0, table[0].y!!, 1e-9)
        assertEquals(9.0, table[3].y!!, 1e-9)
        assertEquals(6.0, table[3].slope!!, 1e-4)
    }

    @Test
    fun financeLoanAndCompoundInterestCalculations() {
        // 100,000 at 6% APR over 10 years (120 months) -> EMI ≈ 1110.205
        val loan = FinanceCalculatorEngine.calculateLoan(
            principal = 100_000.0,
            annualRatePercent = 6.0,
            tenureMonths = 120
        )!!
        assertEquals(1110.21, loan.monthlyEmi, 0.02)
        assertEquals(10, loan.schedule.size)
        assertEquals(0.0, loan.schedule.last().endingBalance, 0.01)
        assertEquals(100.0, loan.principalPercent + loan.interestPercent, 1e-6)

        // Zero-rate loan sanity check
        val zeroLoan = FinanceCalculatorEngine.calculateLoan(12_000.0, 0.0, 12)!!
        assertEquals(1000.0, zeroLoan.monthlyEmi, 1e-6)
        assertEquals(0.0, zeroLoan.totalInterest, 1e-6)

        // Compound interest: 10,000 initial + 0 monthly at 12% compounded monthly for 2 years
        val compound = FinanceCalculatorEngine.calculateCompoundInterest(
            initialPrincipal = 10_000.0,
            monthlyContribution = 0.0,
            annualRatePercent = 12.0,
            years = 2,
            compoundsPerYear = 12
        )!!
        // 10000 * (1.01)^24 ≈ 12697.35
        assertEquals(12697.35, compound.futureValue, 0.05)
        assertEquals(2697.35, compound.totalInterest, 0.05)
        assertEquals(2, compound.schedule.size)
    }

    @Test
    fun customFormulasRoundTripWithUnicodeAndDelimiters() {
        val original = listOf(
            CustomFormula("f1", "Circle Area", "π×r^2"),
            CustomFormula("f2", "Pipe;Test|Name", "sin⁻¹(x)+Nₐ÷2")
        )
        val encoded = UserPreferencesRepository.encodeFormulas(original)
        val decoded = UserPreferencesRepository.decodeFormulas(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun numberFormatFractionAndScientificNotation() {
        assertEquals("3/4", NumberFormatEngine.format(0.75, OutputFormatMode.FRACTION))
        assertEquals("5/4 (1 1/4)", NumberFormatEngine.format(1.25, OutputFormatMode.FRACTION))
        assertEquals("−1/3", NumberFormatEngine.format(-1.0 / 3.0, OutputFormatMode.FRACTION))
        assertEquals("4", NumberFormatEngine.format(4.0, OutputFormatMode.FRACTION))

        assertEquals("1.25 × 10⁴", NumberFormatEngine.format(12500.0, OutputFormatMode.SCIENTIFIC))
        assertEquals("3.5 × 10⁻⁴", NumberFormatEngine.format(0.00035, OutputFormatMode.SCIENTIFIC))
        assertEquals("−2.5 × 10⁻²", NumberFormatEngine.format(-0.025, OutputFormatMode.SCIENTIFIC))
    }

    @Test
    fun algebraQuadraticLinearSystemsAndStatistics() {
        // Quadratic: x^2 - 5x + 6 = 0 -> roots 3 and 2, vertex (2.5, -0.25)
        val qReal = AlgebraStatsEngine.solveQuadratic(1.0, -5.0, 6.0)!!
        assertEquals(QuadraticNature.TWO_REAL, qReal.nature)
        assertEquals(3.0, qReal.realRoot1!!, 1e-9)
        assertEquals(2.0, qReal.realRoot2!!, 1e-9)
        assertEquals(2.5, qReal.vertexX!!, 1e-9)
        assertEquals(-0.25, qReal.vertexY!!, 1e-9)

        // Complex: x^2 + 1 = 0 -> ±i
        val qComplex = AlgebraStatsEngine.solveQuadratic(1.0, 0.0, 1.0)!!
        assertEquals(QuadraticNature.TWO_COMPLEX, qComplex.nature)
        assertEquals("1i", qComplex.root1Text)

        // 2x2 Linear system: 2x + y = 5, x - y = 1 -> (2, 1)
        val sys2 = AlgebraStatsEngine.solveLinear2x2(2.0, 1.0, 5.0, 1.0, -1.0, 1.0)!!
        assertEquals(LinearSystemStatus.UNIQUE, sys2.status)
        assertEquals(2.0, sys2.solutions[0], 1e-9)
        assertEquals(1.0, sys2.solutions[1], 1e-9)

        // 3x3 Linear system -> (2, 3, -1)
        val sys3 = AlgebraStatsEngine.solveLinear3x3(
            2.0, 1.0, -1.0, 8.0,
            -3.0, -1.0, 2.0, -11.0,
            -2.0, 1.0, 2.0, -3.0
        )!!
        assertEquals(LinearSystemStatus.UNIQUE, sys3.status)
        assertEquals(2.0, sys3.solutions[0], 1e-9)
        assertEquals(3.0, sys3.solutions[1], 1e-9)
        assertEquals(-1.0, sys3.solutions[2], 1e-9)

        // Parallel inconsistent lines -> NO_SOLUTION
        val noSol = AlgebraStatsEngine.solveLinear2x2(1.0, 1.0, 2.0, 1.0, 1.0, 5.0)!!
        assertEquals(LinearSystemStatus.NO_SOLUTION, noSol.status)

        // Stats & Linear regression
        val stats = AlgebraStatsEngine.analyzeStats(listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0))!!
        assertEquals(8, stats.count)
        assertEquals(5.0, stats.mean, 1e-9)
        assertEquals(4.5, stats.median, 1e-9)
        assertEquals(listOf(4.0), stats.modes)
        assertEquals(2.0, stats.populationStdDev, 1e-9)

        val regStats = AlgebraStatsEngine.analyzeStats(
            listOf(1.0, 2.0, 3.0, 4.0),
            listOf(3.0, 5.0, 7.0, 9.0)
        )!!
        assertNotNull(regStats.regression)
        assertEquals(2.0, regStats.regression!!.slope, 1e-9)
        assertEquals(1.0, regStats.regression!!.intercept, 1e-9)
        assertEquals(1.0, regStats.regression!!.rSquared, 1e-9)
    }

    @Test
    fun financeLoanComparisonIdentifiesBetterOffer() {
        val cmp = FinanceCalculatorEngine.compareLoans(
            principalA = 250_000.0,
            rateA = 6.5,
            monthsA = 240,
            principalB = 250_000.0,
            rateB = 5.8,
            monthsB = 180
        )!!
        assertEquals("B", cmp.cheaperOffer)
        assertTrue(cmp.offerB.totalInterest < cmp.offerA.totalInterest)
        assertTrue(cmp.totalPaymentDiff > 50_000.0)
    }

    @Test
    fun programmerBaseNBitwiseAndSignExtension() {
        // Parse 0xFF in BYTE -> signed -1, unsigned 255
        val ffByte = ProgrammerEngine.parseInput("FF", NumberBase.HEX, BitWidth.BYTE)!!
        assertEquals(0xFFL, ffByte)
        assertEquals("-1", ProgrammerEngine.formatRaw(ffByte, NumberBase.DEC, BitWidth.BYTE))
        assertEquals("1111 1111", ProgrammerEngine.formatGrouped(ffByte, NumberBase.BIN, BitWidth.BYTE))

        // Bitwise AND / OR / XOR / NAND / NOT / SHL
        assertEquals(0x0AL, ProgrammerEngine.applyBinaryOp(0x0FL, 0x1AL, BitwiseOp.AND, BitWidth.BYTE))
        assertEquals(0x1FL, ProgrammerEngine.applyBinaryOp(0x0FL, 0x1AL, BitwiseOp.OR, BitWidth.BYTE))
        assertEquals(0x15L, ProgrammerEngine.applyBinaryOp(0x0FL, 0x1AL, BitwiseOp.XOR, BitWidth.BYTE))
        assertEquals(0xF5L, ProgrammerEngine.applyBinaryOp(0x0FL, 0x1AL, BitwiseOp.NAND, BitWidth.BYTE))
        assertEquals(0xF0L, ProgrammerEngine.applyNot(0x0FL, BitWidth.BYTE))
        assertEquals(0x80L, ProgrammerEngine.applyBinaryOp(0x01L, 7L, BitwiseOp.SHL, BitWidth.BYTE))

        // Bit toggle
        assertEquals(0b1010L, ProgrammerEngine.toggleBit(0b1000L, 1, BitWidth.BYTE))
        assertEquals(0b1000L, ProgrammerEngine.toggleBit(0b1010L, 1, BitWidth.BYTE))
    }

    @Test
    fun retailBillSplitDiscountAndMarginCalculations() {
        // Bill split: $100 + 10% tax ($10) + 20% tip ($20) = $130 / 2 = $65 per person
        val split = RetailCalculatorEngine.calculateBillSplit(
            billAmount = 100.0,
            tipPercent = 20.0,
            taxPercent = 10.0,
            people = 2
        )!!
        assertEquals(130.0, split.grandTotal, 1e-6)
        assertEquals(65.0, split.perPerson, 1e-6)
        assertEquals(10.0, split.tipPerPerson, 1e-6)

        // Stacked discount: $200, 20% off ($160), extra 10% off ($144), 5% tax ($151.20)
        val disc = RetailCalculatorEngine.calculateDiscount(
            originalPrice = 200.0,
            discountPercent = 20.0,
            extraDiscountPercent = 10.0,
            taxPercent = 5.0
        )!!
        assertEquals(56.0, disc.totalSavings, 1e-6)
        assertEquals(28.0, disc.effectiveDiscountPercent, 1e-6)
        assertEquals(151.20, disc.finalPrice, 1e-6)

        // Margin & Markup: cost 60, price 100 -> profit 40, margin 40%, markup 66.667%
        val margin = RetailCalculatorEngine.calculateMargin(60.0, 100.0)!!
        assertEquals(40.0, margin.grossProfit, 1e-6)
        assertEquals(40.0, margin.marginPercent, 1e-6)
        assertEquals(66.666667, margin.markupPercent, 1e-4)

        val targetMargin = RetailCalculatorEngine.calculateMarginFromTarget(60.0, 40.0)!!
        assertEquals(100.0, targetMargin.sellingPrice, 1e-6)
    }

    @Test
    fun customUnitConversionAndCodecRoundTrip() {
        val cm = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.LENGTH).first { it.id == "cm" }
        // Define 1 "Span" = 20 cm -> base is meters -> factorToBase = 0.20 m
        val factor = UnitConverterEngine.factorToBaseFromReference(cm, 20.0)!!
        assertEquals(0.20, factor, 1e-9)

        val spec = CustomUnitSpec(
            id = "custom_span",
            categoryName = UnitCategory.LENGTH.name,
            name = "Hand Span",
            symbol = "span",
            factorToBase = factor
        )
        val resolved = UnitConverterEngine.resolveUnits(UnitCategory.LENGTH, customUnits = listOf(spec))
        val spanUnit = resolved.first { it.id == "custom_span" }
        val meterUnit = resolved.first { it.id == "m" }
        assertTrue(spanUnit.isCustom)
        assertEquals(1.0, UnitConverterEngine.convert(5.0, spanUnit, meterUnit), 1e-9)

        val encoded = UserPreferencesRepository.encodeCustomUnits(listOf(spec))
        val decoded = UserPreferencesRepository.decodeCustomUnits(encoded)
        assertEquals(listOf(spec), decoded)
    }

    @Test
    fun geometryTriangleSolver2DShapesAnd3DSolids() {
        // 3-4-5 right triangle
        val tri = GeometryEngine.solveTriangle(TriangleSolveCase.SSS, 3.0, 4.0, 5.0, AngleMode.DEG)!!
        assertEquals(6.0, tri.area, 1e-9)
        assertEquals(12.0, tri.perimeter, 1e-9)
        assertEquals(90.0, tri.angleCDeg, 1e-6)
        assertEquals("Scalene Right", tri.classification)

        // Triangle inequality violation
        assertNull(GeometryEngine.solveTriangle(TriangleSolveCase.SSS, 1.0, 2.0, 10.0, AngleMode.DEG))

        // SAS: a=5, C=60°, b=5 -> Equilateral triangle side c = 5
        val eq = GeometryEngine.solveTriangle(TriangleSolveCase.SAS, 5.0, 60.0, 5.0, AngleMode.DEG)!!
        assertEquals(5.0, eq.sideC, 1e-6)
        assertEquals("Equilateral", eq.classification)

        // 2D Circle radius 3 -> area 9*pi
        val circle = GeometryEngine.calculate2D(Shape2DType.CIRCLE, 3.0)!!
        assertEquals(9.0 * PI, circle.metrics.first().value, 1e-9)

        // 3D Cylinder r=2, h=5 -> volume 20*pi
        val cyl = GeometryEngine.calculate3D(Solid3DType.CYLINDER, 2.0, 5.0)!!
        assertEquals(20.0 * PI, cyl.metrics.first().value, 1e-9)
    }

    @Test
    fun calculatorTapeSubtotalsAndCodecRoundTrip() {
        val raw = listOf(
            TapeEntry("1", "Items", TapeOperator.ADD, 100.0),
            TapeEntry("2", "Shipping", TapeOperator.ADD, 50.0),
            TapeEntry("3", "Tax 8%", TapeOperator.MUL, 1.08),
            TapeEntry("4", "Coupon", TapeOperator.SUB, 12.0)
        )
        val recalculated = TapeEngine.recalculate(raw)
        assertEquals(100.0, recalculated[0].runningSubtotal, 1e-9)
        assertEquals(150.0, recalculated[1].runningSubtotal, 1e-9)
        assertEquals(162.0, recalculated[2].runningSubtotal, 1e-9)
        assertEquals(150.0, recalculated[3].runningSubtotal, 1e-9)

        val encoded = UserPreferencesRepository.encodeTape(recalculated)
        val decoded = UserPreferencesRepository.decodeTape(encoded)
        assertEquals(recalculated, decoded)
    }

    @Test
    fun calculusSolverEquationsDerivativesAndIntegrals() {
        // Solve x^3 - 2x = 5 on [-5, 5] -> unique real root x ≈ 2.09455148
        val eq = CalculusSolverEngine.solveEquation("x^3 - 2x = 5", -5.0, 5.0, 2.0, AngleMode.RAD)
        assertTrue(eq.isSyntaxValid)
        assertEquals(1, eq.roots.size)
        assertEquals(2.09455148, eq.roots[0].x, 1e-5)

        // Tangent double root: (x - 3)^2 = 0
        val dbl = CalculusSolverEngine.solveEquation("(x-3)^2 = 0", 0.0, 6.0, 2.5, AngleMode.RAD)
        assertEquals(1, dbl.roots.size)
        assertEquals(3.0, dbl.roots[0].x, 1e-4)

        // Derivative at x0 = 2 for x^3 -> f(2)=8, f'(2)=12, f''(2)=12
        val deriv = CalculusSolverEngine.evaluateDerivative("x^3", 2.0, AngleMode.RAD)
        assertEquals(8.0, deriv.valueAtX0!!, 1e-9)
        assertEquals(12.0, deriv.firstDerivative!!, 1e-5)
        assertEquals(12.0, deriv.secondDerivative!!, 1e-3)
        assertNotNull(deriv.tangentLineDisplay)

        // Integral of x from -1 to 1 -> definite = 0, unsigned area = 1
        val integ = CalculusSolverEngine.evaluateIntegral("x", -1.0, 1.0, AngleMode.RAD)
        assertEquals(0.0, integ.definiteIntegral!!, 1e-6)
        assertEquals(1.0, integ.unsignedArea!!, 1e-3)
        assertEquals(0.0, integ.averageValue!!, 1e-6)
    }

    @Test
    fun naturalMathParserStructuresFractionsRootsAndPowers() {
        assertFalse(NaturalMathParser.hasStructuredMath("12+34"))
        assertTrue(NaturalMathParser.hasStructuredMath("3÷4"))
        assertTrue(NaturalMathParser.hasStructuredMath("√(16)+x^2"))

        val fracNode = NaturalMathParser.parse("(1+2)÷(3+4)")
        assertTrue(fracNode is NaturalNode.Fraction)

        val rootNode = NaturalMathParser.parse("∛(27)")
        assertTrue(rootNode is NaturalNode.Root)
        assertEquals("3", (rootNode as NaturalNode.Root).index)

        val powNode = NaturalMathParser.parse("2^(x+1)")
        assertTrue(powNode is NaturalNode.Power)
    }

    @Test
    fun healthMacroTargetPlannerComputesBalancedTargets() {
        val cutPlan = HealthCalculatorEngine.calculateMacroPlan(
            tdeeKcal = 2500,
            weightKg = 75.0,
            goal = FitnessGoal.CUT_AGGRESSIVE
        )!!
        assertEquals(2000, cutPlan.targetCaloriesKcal)
        assertEquals(-500, cutPlan.calorieDeltaKcal)
        assertEquals(100, cutPlan.proteinPercent + cutPlan.carbsPercent + cutPlan.fatPercent)
        assertTrue(cutPlan.proteinGrams >= 140)
        assertTrue(cutPlan.carbsGrams > 0 && cutPlan.fatGrams > 0)

        val bulkPlan = HealthCalculatorEngine.calculateMacroPlan(
            tdeeKcal = 2400,
            weightKg = 70.0,
            goal = FitnessGoal.LEAN_BULK
        )!!
        assertEquals(2650, bulkPlan.targetCaloriesKcal)
        assertEquals(250, bulkPlan.calorieDeltaKcal)
    }

    @Test
    fun visibleBottomTabsCodecRoundTripAndFallback() {
        // Default blank string returns all 5 destinations
        val defaultTabs = UserPreferencesRepository.decodeVisibleTabs(null)
        assertEquals(StartupTabPreference.entries.toSet(), defaultTabs)

        // Subset round-trip preserves order and set equality
        val custom = setOf(StartupTabPreference.CALCULATOR, StartupTabPreference.SOLVER)
        val encoded = UserPreferencesRepository.encodeVisibleTabs(custom)
        assertEquals("CALCULATOR,SOLVER", encoded)
        assertEquals(custom, UserPreferencesRepository.decodeVisibleTabs(encoded))

        // Corrupt string falls back safely to Calculator
        assertEquals(
            setOf(StartupTabPreference.CALCULATOR),
            UserPreferencesRepository.decodeVisibleTabs("INVALID_TAB")
        )
    }

    @Test
    fun complexNumbersOperationsAndPolarConversion() {
        val z1 = ComplexNum(3.0, 4.0)
        val z2 = ComplexNum(1.0, -2.0)

        // Addition & Multiplication
        val add = ComplexMatrixEngine.evaluateComplex(z1, z2, ComplexOp.ADD, 2.0, AngleMode.DEG)
        assertNull(add.error)
        assertEquals(4.0, add.result!!.re, 1e-9)
        assertEquals(2.0, add.result.im, 1e-9)
        assertEquals("4 + 2i", add.rectText)

        val mul = ComplexMatrixEngine.evaluateComplex(z1, z2, ComplexOp.MULTIPLY, 2.0, AngleMode.DEG)
        assertEquals(11.0, mul.result!!.re, 1e-9)
        assertEquals(-2.0, mul.result.im, 1e-9)

        // Division by zero guard
        val divZero = ComplexMatrixEngine.evaluateComplex(z1, ComplexNum(0.0, 0.0), ComplexOp.DIVIDE, 2.0, AngleMode.DEG)
        assertNotNull(divZero.error)

        // Power and principal sqrt
        val pow2 = ComplexMatrixEngine.evaluateComplex(ComplexNum(0.0, 1.0), z2, ComplexOp.POWER, 2.0, AngleMode.RAD)
        assertEquals(-1.0, pow2.result!!.re, 1e-9)
        assertEquals(0.0, pow2.result.im, 1e-9)

        val sqrtNeg4 = ComplexMatrixEngine.evaluateComplex(ComplexNum(-4.0, 0.0), z2, ComplexOp.SQRT, 2.0, AngleMode.DEG)
        assertEquals(0.0, sqrtNeg4.result!!.re, 1e-9)
        assertEquals(2.0, sqrtNeg4.result.im, 1e-9)

        // Polar round-trip: r = 5, angle = 53.13010235 deg -> ~ (3, 4)
        val fromPolar = ComplexNum.fromPolar(5.0, 53.13010235415598, AngleMode.DEG)
        assertEquals(3.0, fromPolar.re, 1e-6)
        assertEquals(4.0, fromPolar.im, 1e-6)
    }

    @Test
    fun matrixAlgebraOperationsAndSingularGuard() {
        val a = listOf(
            listOf(2.0, 1.0, 0.0),
            listOf(0.0, 1.0, -1.0),
            listOf(1.0, 2.0, 3.0)
        )
        val b = listOf(
            listOf(1.0, 0.0, 0.0),
            listOf(0.0, 1.0, 0.0),
            listOf(0.0, 0.0, 1.0)
        )

        // Determinant (2*(3+2) - 1*(0+1) = 9) & trace (2+1+3 = 6)
        val detRes = ComplexMatrixEngine.evaluateMatrix(a, b, MatrixOperation.DET_A)
        assertNull(detRes.error)
        assertEquals(9.0, detRes.scalar!!, 1e-9)
        assertEquals(6.0, detRes.traceA!!, 1e-9)
        assertEquals(3, detRes.rankA)
        assertEquals(true, detRes.isInvertible)

        // A * I = A
        val mulRes = ComplexMatrixEngine.evaluateMatrix(a, b, MatrixOperation.MULTIPLY)
        assertEquals(a, mulRes.matrix)

        // Inverse of 2x2: [[4, 7], [2, 6]] -> det = 10 -> [[0.6, -0.7], [-0.2, 0.4]]
        val m2 = listOf(listOf(4.0, 7.0), listOf(2.0, 6.0))
        val invRes = ComplexMatrixEngine.evaluateMatrix(m2, m2, MatrixOperation.INV_A)
        assertNull(invRes.error)
        assertEquals(0.6, invRes.matrix!![0][0], 1e-9)
        assertEquals(-0.7, invRes.matrix[0][1], 1e-9)
        assertEquals(-0.2, invRes.matrix[1][0], 1e-9)
        assertEquals(0.4, invRes.matrix[1][1], 1e-9)

        // Singular 2x2 guard
        val singular = listOf(listOf(1.0, 2.0), listOf(2.0, 4.0))
        val singInv = ComplexMatrixEngine.evaluateMatrix(singular, singular, MatrixOperation.INV_A)
        assertNotNull(singInv.error)
        assertEquals(false, singInv.isInvertible)
        assertEquals(1, singInv.rankA)
    }

    @Test
    fun variableRegistersEvaluateAndEncodeRoundTrip() {
        val vars = mapOf("A" to 3.0, "B" to 4.0, "X" to 5.0)
        val res = MathEvaluator.evaluate("2A+B^2", AngleMode.DEG, 0.0, vars) as EvalResult.Success
        assertEquals(22.0, res.value, 1e-9)

        // Lowercase 'e' remains Euler's constant unless 'E' is assigned; X assigned disables grapher trigger
        val euler = MathEvaluator.evaluate("e^0+A", AngleMode.DEG, 0.0, vars) as EvalResult.Success
        assertEquals(4.0, euler.value, 1e-9)
        assertFalse(MathEvaluator.containsVariableX("X+2", vars.keys))
        assertTrue(MathEvaluator.containsVariableX("x+2", vars.keys))

        val xAssigned = MathEvaluator.evaluate("X×2", AngleMode.DEG, 0.0, vars) as EvalResult.Success
        assertEquals(10.0, xAssigned.value, 1e-9)

        // Unassigned variable produces error
        val missing = MathEvaluator.evaluate("A+Z", AngleMode.DEG, 0.0, vars)
        assertTrue(missing is EvalResult.Error)

        // Codec round-trip
        val encoded = UserPreferencesRepository.encodeVariables(vars)
        val decoded = UserPreferencesRepository.decodeVariables(encoded)
        assertEquals(vars, decoded)
    }

    @Test
    fun summaryCardBuildersProduceFormattedCards() {
        val loan = FinanceCalculatorEngine.calculateLoan(100_000.0, 6.0, 120)!!
        val loanCard = SummaryCardBuilders.fromLoan(100_000.0, 6.0, "10 yr", loan)
        assertEquals("FINANCE • LOAN EMI", loanCard.categoryBadge)
        assertTrue(loanCard.metrics.size >= 4)
        val plain = SummaryCardBuilders.formatPlainText(loanCard)
        assertTrue(plain.contains("MONTHLY PAYMENT (EMI)"))
        assertTrue(plain.contains("Total Interest"))

        val complexRes = ComplexMatrixEngine.evaluateComplex(
            ComplexNum(3.0, 4.0),
            ComplexNum(1.0, 2.0),
            ComplexOp.ADD,
            2.0,
            AngleMode.DEG
        )
        val complexCard = SummaryCardBuilders.fromComplex(complexRes, AngleMode.DEG)
        assertEquals("SOLVER • COMPLEX NUMBERS", complexCard.categoryBadge)
        assertEquals("4 + 6i", complexCard.heroValue)
    }

    @Test
    fun sipCalculatorStandardStepUpAndStandardCalculatorDefault() {
        // Default calculator opens in Standard mode (scientific drawer collapsed) on Calculator tab
        val defaultPrefs = UserPreferences()
        assertFalse(defaultPrefs.isScientificExpanded)
        assertEquals(StartupTabPreference.CALCULATOR, defaultPrefs.startupTab)
        assertFalse(CalculatorUiState().isScientificExpanded)

        // Standard SIP: 5,000/mo @ 12% p.a. for 10 years -> FV ≈ 1,161,695.38, Invested = 600,000
        val sip = FinanceCalculatorEngine.calculateSip(
            monthlyInvestment = 5_000.0,
            annualReturnPercent = 12.0,
            years = 10,
            annualStepUpPercent = 0.0
        )!!
        assertEquals(600_000.0, sip.totalInvested, 1e-6)
        assertEquals(1_161_695.38, sip.maturityValue, 1.0)
        assertEquals(10, sip.schedule.size)
        assertEquals(100.0, sip.investedPercent + sip.returnsPercent, 1e-6)

        // Step-up SIP (+10%/yr) strictly exceeds flat SIP
        val stepSip = FinanceCalculatorEngine.calculateSip(
            monthlyInvestment = 5_000.0,
            annualReturnPercent = 12.0,
            years = 10,
            annualStepUpPercent = 10.0
        )!!
        assertTrue(stepSip.totalInvested > sip.totalInvested)
        assertTrue(stepSip.maturityValue > sip.maturityValue)
        assertEquals(10, stepSip.schedule.size)

        // Invalid input guard
        assertNull(FinanceCalculatorEngine.calculateSip(0.0, 12.0, 10))
        assertNull(FinanceCalculatorEngine.calculateSip(5_000.0, -1.0, 10))

        // Summary card builder
        val sipCard = SummaryCardBuilders.fromSip(5_000.0, 12.0, 10, 10.0, stepSip)
        assertEquals("FINANCE • SIP CALCULATOR", sipCard.categoryBadge)
        assertTrue(SummaryCardBuilders.formatPlainText(sipCard).contains("EXPECTED MATURITY VALUE"))
    }

    @Test
    fun auditMathAccuracyAndEdgeCases() {
        // 1. Unary minus vs exponentiation precedence
        val negSquare = MathEvaluator.evaluate("-2^2") as EvalResult.Success
        assertEquals(-4.0, negSquare.value, 1e-9)
        val parenNegSquare = MathEvaluator.evaluate("(-2)^2") as EvalResult.Success
        assertEquals(4.0, parenNegSquare.value, 1e-9)
        val negExp = MathEvaluator.evaluate("2^-3") as EvalResult.Success
        assertEquals(0.125, negExp.value, 1e-9)
        val graphNegSquare = MathEvaluator.compileForGraph("-x^2", AngleMode.RAD)!!
        assertEquals(-9.0, graphNegSquare.evaluateAt(3.0)!!, 1e-9)

        // 2. tan(pi/2) undefined in RAD mode & multi-letter variables AB = A*B
        assertTrue(MathEvaluator.evaluate("tan(π÷2)", AngleMode.RAD) is EvalResult.Error)
        val vars = mapOf("A" to 3.0, "B" to 4.0, "C" to 2.0)
        val ab = MathEvaluator.evaluate("AB+C", AngleMode.DEG, 0.0, vars) as EvalResult.Success
        assertEquals(14.0, ab.value, 1e-9)

        // 3. DateCalculatorEngine month-end Jan 31 -> Mar 1 never produces negative days
        val jan31_2024 = DateCalculatorEngine.utcDateMillis(2024, 0, 31)
        val mar1_2024 = DateCalculatorEngine.utcDateMillis(2024, 2, 1)
        val diffLeap = DateCalculatorEngine.daysBetween(jan31_2024, mar1_2024)
        assertEquals(30L, diffLeap.totalDays)
        assertEquals(0, diffLeap.years)
        assertEquals(1, diffLeap.months)
        assertTrue(diffLeap.days >= 0)

        val jan31_2023 = DateCalculatorEngine.utcDateMillis(2023, 0, 31)
        val mar1_2023 = DateCalculatorEngine.utcDateMillis(2023, 2, 1)
        val diffNonLeap = DateCalculatorEngine.daysBetween(jan31_2023, mar1_2023)
        assertEquals(29L, diffNonLeap.totalDays)
        assertTrue(diffNonLeap.days >= 0)

        // 4. Quadratic catastrophic cancellation immunity: x^2 + 10^7 x + 1 = 0 -> smaller root ≈ -1e-7
        val illCondQuad = AlgebraStatsEngine.solveQuadratic(1.0, 1e7, 1.0)!!
        assertEquals(QuadraticNature.TWO_REAL, illCondQuad.nature)
        assertEquals(-1e-7, illCondQuad.realRoot1!!, 1e-12)

        // 5. Rank-deficient inconsistent 3x3 system with zero first column -> NO_SOLUTION
        val rankDefInconsistent = AlgebraStatsEngine.solveLinear3x3(
            0.0, 1.0, 1.0, 1.0,
            0.0, 2.0, 2.0, 5.0,
            0.0, 0.0, 0.0, 0.0
        )!!
        assertEquals(LinearSystemStatus.NO_SOLUTION, rankDefInconsistent.status)

        // Small-scale well-conditioned 3x3 system (0.001*I) still solves uniquely
        val scaledIdentity = AlgebraStatsEngine.solveLinear3x3(
            0.001, 0.0, 0.0, 1.0,
            0.0, 0.001, 0.0, 2.0,
            0.0, 0.0, 0.001, 3.0
        )!!
        assertEquals(LinearSystemStatus.UNIQUE, scaledIdentity.status)
        assertEquals(1000.0, scaledIdentity.solutions[0], 1e-6)
        assertEquals(2000.0, scaledIdentity.solutions[1], 1e-6)
        assertEquals(3000.0, scaledIdentity.solutions[2], 1e-6)

        // 6. Steep continuous polynomial root x^5 - 100000 = 0 on [0, 20] succeeds; poles 1/x & tan(x) produce no false root
        val steep = CalculusSolverEngine.solveEquation("x^5 - 100000 = 0", 0.0, 20.0, null, AngleMode.RAD)
        assertEquals(1, steep.roots.size)
        assertEquals(10.0, steep.roots[0].x, 1e-5)

        val poleReciprocal = GraphAnalysisEngine.findRoots(MathEvaluator.compileForGraph("1÷x", AngleMode.RAD)!!, -2.0, 2.0)
        assertTrue(poleReciprocal.isEmpty())
        val poleTan = CalculusSolverEngine.solveEquation("tan(x)", 1.0, 2.0, null, AngleMode.RAD)
        assertTrue(poleTan.roots.isEmpty())

        // 7. Small-scale invertible 3x3 matrix consistency across operations
        val smallI = listOf(
            listOf(0.001, 0.0, 0.0),
            listOf(0.0, 0.001, 0.0),
            listOf(0.0, 0.0, 0.001)
        )
        val detSmall = ComplexMatrixEngine.evaluateMatrix(smallI, smallI, MatrixOperation.DET_A)
        assertEquals(true, detSmall.isInvertible)
    }
}
