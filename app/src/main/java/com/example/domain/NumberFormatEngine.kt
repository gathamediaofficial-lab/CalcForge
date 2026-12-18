package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round

enum class OutputFormatMode(val shortLabel: String) {
    STANDARD("DEC"),
    FRACTION("a/b"),
    SCIENTIFIC("10ⁿ")
}

object NumberFormatEngine {

    fun format(value: Double, mode: OutputFormatMode): String {
        if (value.isNaN()) return "Undefined"
        if (value.isInfinite()) return "Overflow"
        val clean = if (abs(value) < 1e-12) 0.0 else value
        return when (mode) {
            OutputFormatMode.STANDARD -> MathEvaluator.formatDisplayNumber(clean)
            OutputFormatMode.FRACTION -> formatFraction(clean)
            OutputFormatMode.SCIENTIFIC -> formatScientific(clean)
        }
    }

    fun formatFraction(value: Double, maxDenominator: Long = 10_000L): String {
        if (!value.isFinite()) return "Error"
        val absVal = abs(value)
        if (absVal < 1e-12) return "0"

        val nearestInt = round(value)
        if (abs(value - nearestInt) < 1e-10 && abs(nearestInt) < 1e12) {
            return MathEvaluator.formatDisplayNumber(nearestInt)
        }
        if (absVal > 1e6 || absVal < 1e-4) {
            return MathEvaluator.formatDisplayNumber(value)
        }

        // Continued fraction convergents for best rational p/q with q <= maxDenominator
        var h1 = 1L
        var h2 = 0L
        var k1 = 0L
        var k2 = 1L
        var b = absVal

        for (step in 0 until 32) {
            val a = floor(b).toLong()
            val nextH = a * h1 + h2
            val nextK = a * k1 + k2
            if (nextK > maxDenominator || nextK < 0L) break
            h2 = h1
            h1 = nextH
            k2 = k1
            k1 = nextK

            val approx = h1.toDouble() / k1.toDouble()
            val rem = b - a
            if (abs(absVal - approx) < 1e-9 || rem < 1e-12) break
            b = 1.0 / rem
        }

        if (k1 <= 1L) {
            return MathEvaluator.formatDisplayNumber(value)
        }

        val err = abs(absVal - h1.toDouble() / k1.toDouble())
        if (err > 1e-3) {
            return MathEvaluator.formatDisplayNumber(value)
        }

        val sign = if (value < 0.0) "−" else ""
        val approxPrefix = if (err > 1e-7) "≈ " else ""
        val improper = "$approxPrefix$sign$h1/$k1"
        return if (h1 > k1) {
            val whole = h1 / k1
            val remNum = h1 % k1
            "$improper ($sign$whole $remNum/$k1)"
        } else {
            improper
        }
    }

    fun formatScientific(value: Double): String {
        if (!value.isFinite()) return "Error"
        if (abs(value) < 1e-12) return "0"

        var exp = floor(log10(abs(value))).toInt()
        var mantissa = value / 10.0.pow(exp)

        // Normalize rounding boundary (e.g. 9.999999999 -> 10.0)
        val roundedCheck = BigDecimal.valueOf(abs(mantissa)).setScale(8, RoundingMode.HALF_UP).toDouble()
        if (roundedCheck >= 10.0) {
            mantissa /= 10.0
            exp += 1
        }

        val mantissaStr = BigDecimal.valueOf(mantissa)
            .setScale(8, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
            .replace('-', '−')

        return "$mantissaStr × 10${toSuperscript(exp)}"
    }

    private fun toSuperscript(exp: Int): String {
        val raw = exp.toString()
        return buildString {
            for (c in raw) {
                append(
                    when (c) {
                        '-' -> '⁻'
                        '0' -> '⁰'
                        '1' -> '¹'
                        '2' -> '²'
                        '3' -> '³'
                        '4' -> '⁴'
                        '5' -> '⁵'
                        '6' -> '⁶'
                        '7' -> '⁷'
                        '8' -> '⁸'
                        '9' -> '⁹'
                        else -> c
                    }
                )
            }
        }
    }
}
