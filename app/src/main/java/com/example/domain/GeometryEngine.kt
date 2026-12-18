package com.example.domain

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class GeometryMode {
    TRIANGLE_SOLVER, SHAPES_2D, SOLIDS_3D
}

enum class TriangleSolveCase(val code: String, val label: String) {
    SSS("SSS", "SSS (3 Sides)"),
    SAS("SAS", "SAS (Side-Angle-Side)"),
    ASA("ASA", "ASA (Angle-Side-Angle)"),
    AAS("AAS", "AAS (Angle-Angle-Side)")
}

enum class Shape2DType(val label: String) {
    CIRCLE("Circle"),
    RECTANGLE("Rectangle"),
    TRAPEZOID("Trapezoid"),
    REGULAR_POLYGON("Regular Polygon"),
    ELLIPSE("Ellipse")
}

enum class Solid3DType(val label: String) {
    SPHERE("Sphere"),
    CYLINDER("Cylinder"),
    CONE("Cone"),
    RECTANGULAR_PRISM("Rectangular Prism"),
    SQUARE_PYRAMID("Square Pyramid")
}

data class TriangleSolution(
    val sideA: Double,
    val sideB: Double,
    val sideC: Double,
    val angleADeg: Double,
    val angleBDeg: Double,
    val angleCDeg: Double,
    val perimeter: Double,
    val area: Double,
    val inradius: Double,
    val circumradius: Double,
    val altitudeOnA: Double,
    val classification: String
)

data class GeometryMetric(
    val label: String,
    val value: Double,
    val isPrimary: Boolean = false
)

data class ShapeGeometryResult(
    val title: String,
    val metrics: List<GeometryMetric>
)

object GeometryEngine {

    fun solveTriangle(
        solveCase: TriangleSolveCase,
        param1: Double,
        param2: Double,
        param3: Double,
        angleMode: AngleMode = AngleMode.DEG
    ): TriangleSolution? {
        if (!param1.isFinite() || !param2.isFinite() || !param3.isFinite()) return null

        fun toDeg(raw: Double): Double =
            if (angleMode == AngleMode.DEG) raw else raw * 180.0 / PI

        var a = 0.0
        var b = 0.0
        var c = 0.0
        var degA = 0.0
        var degB = 0.0
        var degC = 0.0

        when (solveCase) {
            TriangleSolveCase.SSS -> {
                a = param1
                b = param2
                c = param3
                if (a <= 0.0 || b <= 0.0 || c <= 0.0) return null
                if (a + b <= c + 1e-9 || a + c <= b + 1e-9 || b + c <= a + 1e-9) return null
                degA = Math.toDegrees(acos(((b * b + c * c - a * a) / (2.0 * b * c)).coerceIn(-1.0, 1.0)))
                degB = Math.toDegrees(acos(((a * a + c * c - b * b) / (2.0 * a * c)).coerceIn(-1.0, 1.0)))
                degC = 180.0 - degA - degB
            }
            TriangleSolveCase.SAS -> {
                a = param1
                degC = toDeg(param2)
                b = param3
                if (a <= 0.0 || b <= 0.0 || degC <= 0.0 || degC >= 180.0) return null
                val radC = Math.toRadians(degC)
                val cSq = a * a + b * b - 2.0 * a * b * cos(radC)
                if (cSq <= 1e-12) return null
                c = sqrt(cSq)
                degA = Math.toDegrees(acos(((b * b + c * c - a * a) / (2.0 * b * c)).coerceIn(-1.0, 1.0)))
                degB = 180.0 - degA - degC
            }
            TriangleSolveCase.ASA -> {
                degA = toDeg(param1)
                c = param2
                degB = toDeg(param3)
                if (c <= 0.0 || degA <= 0.0 || degB <= 0.0 || degA + degB >= 180.0) return null
                degC = 180.0 - degA - degB
                val sinC = sin(Math.toRadians(degC))
                if (sinC <= 1e-12) return null
                a = c * sin(Math.toRadians(degA)) / sinC
                b = c * sin(Math.toRadians(degB)) / sinC
            }
            TriangleSolveCase.AAS -> {
                degA = toDeg(param1)
                degB = toDeg(param2)
                a = param3
                if (a <= 0.0 || degA <= 0.0 || degB <= 0.0 || degA + degB >= 180.0) return null
                degC = 180.0 - degA - degB
                val sinA = sin(Math.toRadians(degA))
                if (sinA <= 1e-12) return null
                b = a * sin(Math.toRadians(degB)) / sinA
                c = a * sin(Math.toRadians(degC)) / sinA
            }
        }

        if (!a.isFinite() || !b.isFinite() || !c.isFinite() ||
            a <= 0.0 || b <= 0.0 || c <= 0.0 ||
            degA <= 0.0 || degB <= 0.0 || degC <= 0.0
        ) return null

        val perimeter = a + b + c
        val s = perimeter / 2.0
        val areaSq = s * (s - a) * (s - b) * (s - c)
        if (areaSq <= 1e-14) return null
        val area = sqrt(areaSq)
        val inradius = area / s
        val circumradius = (a * b * c) / (4.0 * area)
        val altitudeOnA = (2.0 * area) / a

        val sideClass = when {
            kotlin.math.abs(a - b) < 1e-4 && kotlin.math.abs(b - c) < 1e-4 -> "Equilateral"
            kotlin.math.abs(a - b) < 1e-4 || kotlin.math.abs(b - c) < 1e-4 || kotlin.math.abs(a - c) < 1e-4 -> "Isosceles"
            else -> "Scalene"
        }
        val maxDeg = maxOf(degA, maxOf(degB, degC))
        val angleClass = when {
            kotlin.math.abs(maxDeg - 90.0) < 0.05 -> "Right"
            maxDeg > 90.0 -> "Obtuse"
            else -> "Acute"
        }
        val classification = if (sideClass == "Equilateral") "Equilateral" else "$sideClass $angleClass"

        return TriangleSolution(
            sideA = a,
            sideB = b,
            sideC = c,
            angleADeg = degA,
            angleBDeg = degB,
            angleCDeg = degC,
            perimeter = perimeter,
            area = area,
            inradius = inradius,
            circumradius = circumradius,
            altitudeOnA = altitudeOnA,
            classification = classification
        )
    }

    fun calculate2D(
        shape: Shape2DType,
        p1: Double,
        p2: Double = 1.0,
        p3: Double = 1.0
    ): ShapeGeometryResult? {
        if (!p1.isFinite() || p1 <= 0.0) return null
        return when (shape) {
            Shape2DType.CIRCLE -> {
                val r = p1
                ShapeGeometryResult(
                    title = "Circle (r = ${MathEvaluator.formatDisplayNumber(r)})",
                    metrics = listOf(
                        GeometryMetric("Area (πr²)", PI * r * r, isPrimary = true),
                        GeometryMetric("Circumference (2πr)", 2.0 * PI * r),
                        GeometryMetric("Diameter (2r)", 2.0 * r)
                    )
                )
            }
            Shape2DType.RECTANGLE -> {
                if (!p2.isFinite() || p2 <= 0.0) return null
                val w = p1
                val h = p2
                ShapeGeometryResult(
                    title = "Rectangle",
                    metrics = listOf(
                        GeometryMetric("Area (w × h)", w * h, isPrimary = true),
                        GeometryMetric("Perimeter", 2.0 * (w + h)),
                        GeometryMetric("Diagonal", hypot(w, h))
                    )
                )
            }
            Shape2DType.TRAPEZOID -> {
                if (!p2.isFinite() || !p3.isFinite() || p2 <= 0.0 || p3 <= 0.0) return null
                val a = p1
                val b = p2
                val h = p3
                val mid = (a + b) / 2.0
                ShapeGeometryResult(
                    title = "Trapezoid",
                    metrics = listOf(
                        GeometryMetric("Area", mid * h, isPrimary = true),
                        GeometryMetric("Midsegment", mid)
                    )
                )
            }
            Shape2DType.REGULAR_POLYGON -> {
                if (!p2.isFinite() || p2 <= 0.0) return null
                val n = p1.toInt()
                if (n < 3 || n > 1000) return null
                val s = p2
                val perimeter = n * s
                val area = (n * s * s) / (4.0 * tan(PI / n))
                val interiorDeg = ((n - 2) * 180.0) / n
                val apothem = s / (2.0 * tan(PI / n))
                ShapeGeometryResult(
                    title = "$n-Sided Regular Polygon",
                    metrics = listOf(
                        GeometryMetric("Area", area, isPrimary = true),
                        GeometryMetric("Perimeter", perimeter),
                        GeometryMetric("Apothem", apothem),
                        GeometryMetric("Interior Angle (°)", interiorDeg)
                    )
                )
            }
            Shape2DType.ELLIPSE -> {
                if (!p2.isFinite() || p2 <= 0.0) return null
                val a = maxOf(p1, p2)
                val b = minOf(p1, p2)
                val area = PI * a * b
                val hVal = ((a - b) * (a - b)) / ((a + b) * (a + b))
                val circumApprox = PI * (a + b) * (1.0 + (3.0 * hVal) / (10.0 + sqrt(4.0 - 3.0 * hVal)))
                val eccentricity = sqrt((1.0 - (b * b) / (a * a)).coerceAtLeast(0.0))
                ShapeGeometryResult(
                    title = "Ellipse",
                    metrics = listOf(
                        GeometryMetric("Area (πab)", area, isPrimary = true),
                        GeometryMetric("Perimeter (~)", circumApprox),
                        GeometryMetric("Eccentricity (e)", eccentricity)
                    )
                )
            }
        }
    }

    fun calculate3D(
        solid: Solid3DType,
        p1: Double,
        p2: Double = 1.0,
        p3: Double = 1.0
    ): ShapeGeometryResult? {
        if (!p1.isFinite() || p1 <= 0.0) return null
        return when (solid) {
            Solid3DType.SPHERE -> {
                val r = p1
                ShapeGeometryResult(
                    title = "Sphere",
                    metrics = listOf(
                        GeometryMetric("Volume (4/3 πr³)", (4.0 / 3.0) * PI * r * r * r, isPrimary = true),
                        GeometryMetric("Surface Area (4πr²)", 4.0 * PI * r * r),
                        GeometryMetric("Great Circle Area", PI * r * r)
                    )
                )
            }
            Solid3DType.CYLINDER -> {
                if (!p2.isFinite() || p2 <= 0.0) return null
                val r = p1
                val h = p2
                val volume = PI * r * r * h
                val lateral = 2.0 * PI * r * h
                val totalArea = lateral + 2.0 * PI * r * r
                ShapeGeometryResult(
                    title = "Cylinder",
                    metrics = listOf(
                        GeometryMetric("Volume (πr²h)", volume, isPrimary = true),
                        GeometryMetric("Total Surface Area", totalArea),
                        GeometryMetric("Lateral Area", lateral)
                    )
                )
            }
            Solid3DType.CONE -> {
                if (!p2.isFinite() || p2 <= 0.0) return null
                val r = p1
                val h = p2
                val slant = hypot(r, h)
                val volume = (1.0 / 3.0) * PI * r * r * h
                val totalArea = PI * r * (r + slant)
                ShapeGeometryResult(
                    title = "Right Circular Cone",
                    metrics = listOf(
                        GeometryMetric("Volume (1/3 πr²h)", volume, isPrimary = true),
                        GeometryMetric("Total Surface Area", totalArea),
                        GeometryMetric("Slant Height (l)", slant),
                        GeometryMetric("Lateral Area (πrl)", PI * r * slant)
                    )
                )
            }
            Solid3DType.RECTANGULAR_PRISM -> {
                if (!p2.isFinite() || !p3.isFinite() || p2 <= 0.0 || p3 <= 0.0) return null
                val l = p1
                val w = p2
                val h = p3
                val volume = l * w * h
                val surface = 2.0 * (l * w + l * h + w * h)
                val diag = sqrt(l * l + w * w + h * h)
                ShapeGeometryResult(
                    title = "Rectangular Prism",
                    metrics = listOf(
                        GeometryMetric("Volume (l·w·h)", volume, isPrimary = true),
                        GeometryMetric("Surface Area", surface),
                        GeometryMetric("Space Diagonal", diag)
                    )
                )
            }
            Solid3DType.SQUARE_PYRAMID -> {
                if (!p2.isFinite() || p2 <= 0.0) return null
                val a = p1
                val h = p2
                val volume = (1.0 / 3.0) * a * a * h
                val slant = hypot(a / 2.0, h)
                val surface = a * a + 2.0 * a * slant
                ShapeGeometryResult(
                    title = "Square Pyramid",
                    metrics = listOf(
                        GeometryMetric("Volume (1/3 a²h)", volume, isPrimary = true),
                        GeometryMetric("Total Surface Area", surface),
                        GeometryMetric("Slant Height (s)", slant)
                    )
                )
            }
        }
    }
}
