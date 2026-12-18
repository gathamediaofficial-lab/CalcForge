package com.example.domain

import kotlin.math.abs
import kotlin.math.max

enum class GraphKeyPointType {
    ROOT, LOCAL_MAX, LOCAL_MIN, INTERSECTION
}

data class GraphKeyPoint(
    val x: Double,
    val y: Double,
    val type: GraphKeyPointType,
    val label: String
)

data class ValueTableRow(
    val x: Double,
    val y: Double?,
    val slope: Double?
)

object GraphAnalysisEngine {

    fun numericalDerivative(
        compiled: MathEvaluator.CompiledExpression,
        x: Double
    ): Double? {
        val h = 1e-5 * max(1.0, abs(x))
        val yPlus = compiled.evaluateAt(x + h) ?: return null
        val yMinus = compiled.evaluateAt(x - h) ?: return null
        val slope = (yPlus - yMinus) / (2.0 * h)
        return if (slope.isNaN() || slope.isInfinite()) null else cleanZero(slope)
    }

    fun numericalIntegral(
        compiled: MathEvaluator.CompiledExpression,
        a: Double,
        b: Double,
        subintervals: Int = 200
    ): Double? {
        if (!a.isFinite() || !b.isFinite()) return null
        if (abs(b - a) < 1e-12) return 0.0
        val sign = if (b < a) -1.0 else 1.0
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
            sum += weight * y
        }
        val result = sign * sum * h / 3.0
        return if (result.isFinite()) cleanZero(result) else null
    }

    fun findRoots(
        compiled: MathEvaluator.CompiledExpression,
        xMin: Double,
        xMax: Double,
        samples: Int = 360
    ): List<GraphKeyPoint> {
        if (xMax <= xMin) return emptyList()
        val roots = mutableListOf<Double>()
        val step = (xMax - xMin) / samples
        val tol = (xMax - xMin) * 1e-4

        var prevX = xMin
        var prevY = compiled.evaluateAt(prevX)

        for (i in 1..samples) {
            val currX = xMin + i * step
            val currY = compiled.evaluateAt(currX)
            if (prevY != null && currY != null && prevY.isFinite() && currY.isFinite()) {
                when {
                    abs(currY) < 1e-9 -> {
                        addUniqueCoordinate(roots, cleanZero(currX), tol)
                    }
                    prevY * currY < 0.0 -> {
                        val root = bisect(prevX, currX) { x -> compiled.evaluateAt(x) }
                        val check = root?.let { compiled.evaluateAt(it) }
                        val eps = (currX - prevX) * 1e-3
                        val nearLeft = root?.let { compiled.evaluateAt(it - eps) }
                        val nearRight = root?.let { compiled.evaluateAt(it + eps) }
                        val bracketBound = max(abs(prevY), abs(currY)) * 1.1 + 1.0
                        if (root != null && check != null && abs(check) < 1e-3 &&
                            nearLeft != null && nearRight != null &&
                            abs(nearLeft) <= bracketBound && abs(nearRight) <= bracketBound
                        ) {
                            addUniqueCoordinate(roots, cleanZero(root), tol)
                        }
                    }
                }
            }
            prevX = currX
            prevY = currY
        }

        return roots.take(12).map { rx ->
            GraphKeyPoint(
                x = rx,
                y = 0.0,
                type = GraphKeyPointType.ROOT,
                label = "Root (${MathEvaluator.formatDisplayNumber(rx)}, 0)"
            )
        }
    }

    fun findExtrema(
        compiled: MathEvaluator.CompiledExpression,
        xMin: Double,
        xMax: Double,
        samples: Int = 320
    ): List<GraphKeyPoint> {
        if (xMax <= xMin) return emptyList()
        val found = mutableListOf<GraphKeyPoint>()
        val step = (xMax - xMin) / samples
        val tol = (xMax - xMin) * 1e-3

        var prevX = xMin
        var prevD = numericalDerivative(compiled, prevX)

        for (i in 1..samples) {
            val currX = xMin + i * step
            val currD = numericalDerivative(compiled, currX)
            if (currD != null && abs(currD) < 1e-7) {
                val leftD = numericalDerivative(compiled, currX - step * 0.25)
                val rightD = numericalDerivative(compiled, currX + step * 0.25)
                if (leftD != null && rightD != null && leftD * rightD < 0.0 && abs(leftD) < 1e4 && abs(rightD) < 1e4) {
                    val isMax = leftD > 0.0 && rightD < 0.0
                    val peakY = compiled.evaluateAt(currX)
                    if (peakY != null && peakY.isFinite()) {
                        val cleanX = cleanZero(currX)
                        val cleanY = cleanZero(peakY)
                        if (found.none { abs(it.x - cleanX) < tol }) {
                            val type = if (isMax) GraphKeyPointType.LOCAL_MAX else GraphKeyPointType.LOCAL_MIN
                            val prefix = if (isMax) "Max" else "Min"
                            found.add(
                                GraphKeyPoint(
                                    x = cleanX,
                                    y = cleanY,
                                    type = type,
                                    label = "$prefix (${MathEvaluator.formatDisplayNumber(cleanX)}, ${MathEvaluator.formatDisplayNumber(cleanY)})"
                                )
                            )
                        }
                    }
                }
            } else if (prevD != null && currD != null && prevD * currD < 0.0) {
                // Guard against asymptotes / sharp spikes where derivative explodes
                if (abs(prevD) < 1e4 && abs(currD) < 1e4) {
                    val isMax = prevD > 0.0 && currD < 0.0
                    val peakX = bisect(prevX, currX) { x -> numericalDerivative(compiled, x) }
                    val peakY = peakX?.let { compiled.evaluateAt(it) }
                    if (peakX != null && peakY != null && peakY.isFinite()) {
                        val cleanX = cleanZero(peakX)
                        val cleanY = cleanZero(peakY)
                        if (found.none { abs(it.x - cleanX) < tol }) {
                            val type = if (isMax) GraphKeyPointType.LOCAL_MAX else GraphKeyPointType.LOCAL_MIN
                            val prefix = if (isMax) "Max" else "Min"
                            found.add(
                                GraphKeyPoint(
                                    x = cleanX,
                                    y = cleanY,
                                    type = type,
                                    label = "$prefix (${MathEvaluator.formatDisplayNumber(cleanX)}, ${MathEvaluator.formatDisplayNumber(cleanY)})"
                                )
                            )
                        }
                    }
                }
            }
            prevX = currX
            prevD = currD
        }
        return found.take(10)
    }

    fun findIntersections(
        first: MathEvaluator.CompiledExpression,
        second: MathEvaluator.CompiledExpression,
        xMin: Double,
        xMax: Double,
        samples: Int = 360
    ): List<GraphKeyPoint> {
        if (xMax <= xMin) return emptyList()
        val found = mutableListOf<GraphKeyPoint>()
        val step = (xMax - xMin) / samples
        val tol = (xMax - xMin) * 1e-4

        fun diffAt(x: Double): Double? {
            val y1 = first.evaluateAt(x) ?: return null
            val y2 = second.evaluateAt(x) ?: return null
            return y1 - y2
        }

        var prevX = xMin
        var prevDiff = diffAt(prevX)

        for (i in 1..samples) {
            val currX = xMin + i * step
            val currDiff = diffAt(currX)
            if (prevDiff != null && currDiff != null && prevDiff.isFinite() && currDiff.isFinite()) {
                val hitX = when {
                    abs(currDiff) < 1e-8 -> currX
                    prevDiff * currDiff < 0.0 && abs(currDiff - prevDiff) < max(50.0, (xMax - xMin) * 8.0) ->
                        bisect(prevX, currX) { x -> diffAt(x) }
                    else -> null
                }
                if (hitX != null) {
                    val verifyDiff = diffAt(hitX)
                    val yVal = first.evaluateAt(hitX)
                    if (verifyDiff != null && abs(verifyDiff) < 1e-3 && yVal != null && yVal.isFinite()) {
                        val cleanX = cleanZero(hitX)
                        val cleanY = cleanZero(yVal)
                        if (found.none { abs(it.x - cleanX) < tol }) {
                            found.add(
                                GraphKeyPoint(
                                    x = cleanX,
                                    y = cleanY,
                                    type = GraphKeyPointType.INTERSECTION,
                                    label = "Intersect (${MathEvaluator.formatDisplayNumber(cleanX)}, ${MathEvaluator.formatDisplayNumber(cleanY)})"
                                )
                            )
                        }
                    }
                }
            }
            prevX = currX
            prevDiff = currDiff
        }
        return found.take(10)
    }

    fun generateValueTable(
        compiled: MathEvaluator.CompiledExpression?,
        startX: Double,
        stepX: Double,
        count: Int = 21
    ): List<ValueTableRow> {
        if (compiled == null || !startX.isFinite() || !stepX.isFinite() || stepX == 0.0) {
            return emptyList()
        }
        return (0 until count).map { i ->
            val x = cleanZero(startX + i * stepX)
            val y = compiled.evaluateAt(x)?.let { cleanZero(it) }
            val slope = if (y != null) numericalDerivative(compiled, x) else null
            ValueTableRow(x = x, y = y, slope = slope)
        }
    }

    private inline fun bisect(
        aInit: Double,
        bInit: Double,
        crossinline fn: (Double) -> Double?
    ): Double? {
        var lo = aInit
        var hi = bInit
        var fLo = fn(lo) ?: return null
        repeat(32) {
            val mid = 0.5 * (lo + hi)
            val fMid = fn(mid) ?: return null
            if (abs(fMid) < 1e-11) return mid
            if (fLo * fMid <= 0.0) {
                hi = mid
            } else {
                lo = mid
                fLo = fMid
            }
        }
        return 0.5 * (lo + hi)
    }

    private fun addUniqueCoordinate(list: MutableList<Double>, x: Double, tol: Double) {
        if (list.none { abs(it - x) < tol }) {
            list.add(x)
        }
    }

    private fun cleanZero(v: Double): Double = if (abs(v) < 1e-11) 0.0 else v
}
