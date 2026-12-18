package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.domain.AngleMode
import com.example.domain.GraphKeyPoint
import com.example.domain.GraphKeyPointType
import com.example.domain.MathEvaluator
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

data class GraphExportCurve(
    val label: String,
    val compiled: MathEvaluator.CompiledExpression?,
    val colorArgb: Int
)

object GraphPngExporter {

    fun renderGraphBitmap(
        widthPx: Int = 1440,
        heightPx: Int = 1080,
        backgroundArgb: Int,
        surfaceArgb: Int,
        gridArgb: Int,
        axisArgb: Int,
        textPrimaryArgb: Int,
        textSecondaryArgb: Int,
        centerX: Double,
        centerY: Double,
        unitsPerWidth: Double,
        curves: List<GraphExportCurve>,
        keyPoints: List<GraphKeyPoint>,
        isAnalyzeEnabled: Boolean,
        isIntegralOpen: Boolean,
        activeCurve: GraphExportCurve?,
        integralA: Double?,
        integralB: Double?,
        isTraceMode: Boolean,
        traceX: Double,
        traceY: Double?,
        traceSlope: Double?,
        angleMode: AngleMode
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()

        canvas.drawColor(backgroundArgb)

        val pxPerUnit = w / unitsPerWidth.toFloat()
        val xMin = centerX - (w / 2f) / pxPerUnit
        val xMax = centerX + (w / 2f) / pxPerUnit
        val yMin = centerY - (h / 2f) / pxPerUnit
        val yMax = centerY + (h / 2f) / pxPerUnit

        fun worldToScreenX(wx: Double): Float = ((wx - centerX) * pxPerUnit + w / 2f).toFloat()
        fun worldToScreenY(wy: Double): Float = (h / 2f - (wy - centerY) * pxPerUnit).toFloat()

        val rawStep = unitsPerWidth / 6.0
        val pow10 = 10.0.pow(floor(log10(rawStep)))
        val norm = rawStep / pow10
        val step = when {
            norm < 1.5 -> 1.0 * pow10
            norm < 3.5 -> 2.0 * pow10
            norm < 7.5 -> 5.0 * pow10
            else -> 10.0 * pow10
        }

        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gridArgb
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondaryArgb
            textSize = 26f
            typeface = Typeface.MONOSPACE
        }

        // Vertical grid lines & ticks
        var gx = floor(xMin / step) * step
        while (gx <= xMax) {
            val sx = worldToScreenX(gx)
            canvas.drawLine(sx, 0f, sx, h, gridPaint)
            if (abs(gx) > step * 0.1) {
                val labelY = worldToScreenY(0.0).coerceIn(34f, h - 16f)
                canvas.drawText(formatExportTick(gx), sx + 8f, labelY - 8f, tickPaint)
            }
            gx += step
        }

        // Horizontal grid lines & ticks
        var gy = floor(yMin / step) * step
        while (gy <= yMax) {
            val sy = worldToScreenY(gy)
            canvas.drawLine(0f, sy, w, sy, gridPaint)
            if (abs(gy) > step * 0.1) {
                val labelX = worldToScreenX(0.0).coerceIn(14f, w - 96f)
                canvas.drawText(formatExportTick(gy), labelX + 10f, sy - 8f, tickPaint)
            }
            gy += step
        }

        // Main axes
        val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = axisArgb
            strokeWidth = 3.5f
            style = Paint.Style.STROKE
        }
        val axisX = worldToScreenX(0.0)
        val axisY = worldToScreenY(0.0)
        if (axisY in -2f..h + 2f) canvas.drawLine(0f, axisY, w, axisY, axisPaint)
        if (axisX in -2f..w + 2f) canvas.drawLine(axisX, 0f, axisX, h, axisPaint)

        // Integral shaded region
        val activeCompiled = activeCurve?.compiled
        if (isIntegralOpen && activeCompiled != null && integralA != null && integralB != null && abs(integralB - integralA) > 1e-6) {
            val lo = minOf(integralA, integralB)
            val hi = maxOf(integralA, integralB)
            val shadePath = Path()
            val zeroY = worldToScreenY(0.0).coerceIn(-h, h * 2f)
            var started = false
            for (i in 0..100) {
                val wx = lo + (hi - lo) * i / 100.0
                val wy = activeCompiled.evaluateAt(wx)
                if (wy != null && wy.isFinite()) {
                    val sx = worldToScreenX(wx)
                    val sy = worldToScreenY(wy)
                    if (!started) {
                        shadePath.moveTo(sx, zeroY)
                        shadePath.lineTo(sx, sy)
                        started = true
                    } else {
                        shadePath.lineTo(sx, sy)
                    }
                }
            }
            if (started) {
                shadePath.lineTo(worldToScreenX(hi), zeroY)
                shadePath.close()
                val shadePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = (activeCurve.colorArgb and 0x00FFFFFF) or (0x3D shl 24)
                    style = Paint.Style.FILL
                }
                canvas.drawPath(shadePath, shadePaint)
            }
        }

        // Curves
        val samples = 720
        curves.forEach { curve ->
            val compiled = curve.compiled ?: return@forEach
            val path = Path()
            var penDown = false
            var prevSy = 0f
            for (i in 0..samples) {
                val sx = (i.toFloat() / samples) * w
                val wx = centerX + (sx - w / 2f) / pxPerUnit
                val wy = compiled.evaluateAt(wx)
                if (wy == null || wy.isNaN() || wy.isInfinite()) {
                    penDown = false
                    continue
                }
                val sy = worldToScreenY(wy)
                if (!penDown || abs(sy - prevSy) > h * 0.85f) {
                    path.moveTo(sx, sy)
                    penDown = true
                } else {
                    path.lineTo(sx, sy)
                }
                prevSy = sy
            }
            val curvePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = curve.colorArgb
                strokeWidth = 6f
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            canvas.drawPath(path, curvePaint)
        }

        // Key points (roots, extrema, intersections)
        if (isAnalyzeEnabled) {
            val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                style = Paint.Style.FILL
            }
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            keyPoints.forEach { pt ->
                val sx = worldToScreenX(pt.x)
                val sy = worldToScreenY(pt.y)
                if (sx in -16f..w + 16f && sy in -16f..h + 16f) {
                    dotPaint.color = when (pt.type) {
                        GraphKeyPointType.ROOT -> 0xFFFBBF24.toInt()
                        GraphKeyPointType.LOCAL_MAX -> 0xFF34D399.toInt()
                        GraphKeyPointType.LOCAL_MIN -> 0xFF38BDF8.toInt()
                        GraphKeyPointType.INTERSECTION -> 0xFFA78BFA.toInt()
                    }
                    canvas.drawCircle(sx, sy, 12f, haloPaint)
                    canvas.drawCircle(sx, sy, 8f, dotPaint)
                }
            }
        }

        // Trace marker & tangent
        if (isTraceMode && traceY != null && activeCurve != null) {
            val tx = worldToScreenX(traceX)
            val ty = worldToScreenY(traceY)
            if (traceSlope != null && traceSlope.isFinite()) {
                val span = unitsPerWidth * 0.18
                val tangentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFBBF24.toInt()
                    strokeWidth = 4f
                    style = Paint.Style.STROKE
                    pathEffect = DashPathEffect(floatArrayOf(14f, 10f), 0f)
                }
                canvas.drawLine(
                    worldToScreenX(traceX - span),
                    worldToScreenY(traceY - traceSlope * span),
                    worldToScreenX(traceX + span),
                    worldToScreenY(traceY + traceSlope * span),
                    tangentPaint
                )
            }
            val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                style = Paint.Style.FILL
            }
            val activeDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = activeCurve.colorArgb
                style = Paint.Style.FILL
            }
            canvas.drawCircle(tx, ty, 13f, haloPaint)
            canvas.drawCircle(tx, ty, 8.5f, activeDotPaint)
        }

        // Legend Overlay Pill
        val activeCurves = curves.filter { it.compiled != null }
        val legendLines = listOf("CalcForge • ${angleMode.name}") + activeCurves.map { it.label }
        val legendTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimaryArgb
            textSize = 28f
            typeface = Typeface.MONOSPACE
        }
        val legendSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondaryArgb
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val maxLineW = legendLines.maxOfOrNull { legendTextPaint.measureText(it) } ?: 240f
        val boxW = (maxLineW + 76f).coerceAtMost(w * 0.72f)
        val boxH = 38f + legendLines.size * 38f
        val rect = RectF(28f, 28f, 28f + boxW, 28f + boxH)
        val boxFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (surfaceArgb and 0x00FFFFFF) or (0xE6 shl 24)
            style = Paint.Style.FILL
        }
        val boxBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gridArgb
            strokeWidth = 2.5f
            style = Paint.Style.STROKE
        }
        canvas.drawRoundRect(rect, 24f, 24f, boxFillPaint)
        canvas.drawRoundRect(rect, 24f, 24f, boxBorderPaint)

        canvas.drawText(legendLines.first(), 52f, 70f, legendSubPaint)
        val swatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        activeCurves.forEachIndexed { idx, curve ->
            val yPos = 110f + idx * 38f
            swatchPaint.color = curve.colorArgb
            canvas.drawCircle(60f, yPos - 9f, 8f, swatchPaint)
            canvas.drawText(curve.label, 80f, yPos, legendTextPaint)
        }

        return bitmap
    }

    fun exportAndSharePng(
        context: Context,
        chooserTitle: String,
        bitmap: Bitmap
    ): Boolean {
        return runCatching {
            val cacheDir = File(context.cacheDir, "shared_graphs").apply { mkdirs() }
            val outFile = File(cacheDir, "calcforge_plot.png")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                stream.flush()
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "CalcForge 2D Graph Plot")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
            true
        }.getOrDefault(false)
    }

    private fun formatExportTick(value: Double): String {
        if (abs(value) < 1e-9) return "0"
        return if (abs(value - ceil(value)) < 1e-6 && abs(value) < 10000) {
            value.toLong().toString()
        } else if (abs(value) >= 1000 || abs(value) < 0.01) {
            String.format(Locale.US, "%.1e", value)
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }
}
