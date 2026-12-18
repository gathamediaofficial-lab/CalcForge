package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.domain.SummaryCardSpec
import java.io.File
import java.io.FileOutputStream

object SummaryCardExporter {

    fun renderCardBitmap(
        spec: SummaryCardSpec,
        isDarkMode: Boolean,
        widthPx: Int = 1080
    ): Bitmap {
        val bgArgb = if (isDarkMode) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        val cardArgb = if (isDarkMode) 0xFF0C0C0C.toInt() else 0xFFF8F8F8.toInt()
        val tileArgb = if (isDarkMode) 0xFF161616.toInt() else 0xFFEEEEEE.toInt()
        val borderArgb = if (isDarkMode) 0xFF2E2E2E.toInt() else 0xFFD4D4D4.toInt()
        val primaryArgb = if (isDarkMode) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        val secondaryArgb = if (isDarkMode) 0xFFA3A3A3.toInt() else 0xFF525252.toInt()
        val pillBgArgb = if (isDarkMode) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        val pillTextArgb = if (isDarkMode) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()

        val outerPad = 48f
        val innerPad = 40f
        val cardW = widthPx - outerPad * 2f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryArgb
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryArgb
            textSize = 27f
            typeface = Typeface.MONOSPACE
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillTextArgb
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryArgb
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        val heroLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryArgb
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.09f
        }
        val heroValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryArgb
            textSize = if (spec.heroValue.length > 22) 40f else 56f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val metricLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryArgb
            textSize = 21f
            typeface = Typeface.DEFAULT
        }
        val metricValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryArgb
            textSize = 28f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryArgb
            textSize = 23f
            typeface = Typeface.MONOSPACE
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryArgb
            textSize = 20f
            typeface = Typeface.DEFAULT
        }

        val contentW = cardW - innerPad * 2f
        val subtitleLines = wrapText(spec.subtitle, subtitlePaint, contentW)
        val heroLines = wrapText(spec.heroValue, heroValPaint, contentW - 36f)
        val metricRows = (spec.metrics.size + 1) / 2
        val detailCount = spec.detailRows.size

        // Measure dynamic canvas height cleanly
        var totalHeight = outerPad * 2f + innerPad * 2f
        totalHeight += 54f // badge row
        totalHeight += 56f // title
        if (subtitleLines.isNotEmpty()) {
            totalHeight += subtitleLines.size * 34f + 16f
        }
        totalHeight += 36f + heroLines.size * (heroValPaint.textSize + 10f) + 46f // hero block + gap
        if (metricRows > 0) {
            totalHeight += metricRows * 114f + (metricRows - 1) * 16f + 24f
        }
        if (detailCount > 0) {
            totalHeight += 28f + detailCount * 40f + 20f
        }
        totalHeight += 42f // divider + footer

        val heightPx = totalHeight.toInt().coerceAtLeast(520)
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(bgArgb)

        val cardRect = RectF(outerPad, outerPad, widthPx - outerPad, heightPx - outerPad)
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardArgb
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderArgb
            strokeWidth = 2.5f
            style = Paint.Style.STROKE
        }
        val tileFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tileArgb
            style = Paint.Style.FILL
        }
        val pillFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillBgArgb
            style = Paint.Style.FILL
        }

        canvas.drawRoundRect(cardRect, 36f, 36f, cardFillPaint)
        canvas.drawRoundRect(cardRect, 36f, 36f, borderPaint)

        val left = outerPad + innerPad
        val right = widthPx - outerPad - innerPad
        var y = outerPad + innerPad

        // Top badge + CalcForge wordmark
        val badgeTextW = badgePaint.measureText(spec.categoryBadge)
        val badgeRect = RectF(left, y, left + badgeTextW + 32f, y + 40f)
        canvas.drawRoundRect(badgeRect, 20f, 20f, pillFillPaint)
        canvas.drawText(spec.categoryBadge, left + 16f, y + 27f, badgePaint)

        val brandText = "CALCFORGE"
        val brandW = brandPaint.measureText(brandText)
        canvas.drawText(brandText, right - brandW, y + 28f, brandPaint)
        y += 74f

        // Title
        canvas.drawText(spec.title, left, y, titlePaint)
        y += 38f

        // Subtitle lines
        subtitleLines.forEach { line ->
            canvas.drawText(line, left, y, subtitlePaint)
            y += 34f
        }
        y += 18f

        // Hero Box
        val heroBoxH = 44f + heroLines.size * (heroValPaint.textSize + 10f) + 14f
        val heroRect = RectF(left, y, right, y + heroBoxH)
        canvas.drawRoundRect(heroRect, 24f, 24f, tileFillPaint)
        canvas.drawRoundRect(heroRect, 24f, 24f, borderPaint)

        // Left vertical accent stripe
        val accentRect = RectF(left + 12f, y + 16f, left + 18f, y + heroBoxH - 16f)
        canvas.drawRoundRect(accentRect, 3f, 3f, pillFillPaint)

        canvas.drawText(spec.heroLabel, left + 34f, y + 36f, heroLabelPaint)
        var hy = y + 48f + heroValPaint.textSize
        heroLines.forEach { line ->
            canvas.drawText(line, left + 34f, hy, heroValPaint)
            hy += heroValPaint.textSize + 10f
        }
        y += heroBoxH + 24f

        // 2-column metrics grid
        if (spec.metrics.isNotEmpty()) {
            val colGap = 16f
            val colW = (contentW - colGap) / 2f
            val tileH = 114f
            spec.metrics.chunked(2).forEach { pair ->
                pair.forEachIndexed { colIdx, item ->
                    val tx = left + colIdx * (colW + colGap)
                    val mRect = RectF(tx, y, tx + colW, y + tileH)
                    canvas.drawRoundRect(mRect, 20f, 20f, tileFillPaint)
                    canvas.drawText(
                        ellipsizeText(item.label, metricLabelPaint, colW - 36f),
                        tx + 18f,
                        y + 38f,
                        metricLabelPaint
                    )
                    canvas.drawText(
                        ellipsizeText(item.value, metricValPaint, colW - 36f),
                        tx + 18f,
                        y + 84f,
                        metricValPaint
                    )
                }
                y += tileH + 16f
            }
            y += 8f
        }

        // Detail rows (e.g. yearly highlights or matrix rows)
        if (spec.detailRows.isNotEmpty()) {
            canvas.drawLine(left, y, right, y, borderPaint)
            y += 32f
            spec.detailRows.forEach { row ->
                val text = if (row.label.isNotBlank()) "${row.label}: ${row.value}" else row.value
                canvas.drawText(ellipsizeText(text, detailPaint, contentW), left, y, detailPaint)
                y += 38f
            }
            y += 10f
        }

        // Footer
        canvas.drawLine(left, y, right, y, borderPaint)
        y += 32f
        canvas.drawText(spec.footerNote, left, y, footerPaint)

        return bitmap
    }

    fun exportAndShareCard(
        context: Context,
        spec: SummaryCardSpec,
        isDarkMode: Boolean,
        chooserTitle: String
    ): Boolean {
        return runCatching {
            val bitmap = renderCardBitmap(spec = spec, isDarkMode = isDarkMode)
            val cacheDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val outFile = File(cacheDir, "calcforge_summary.png")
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
                putExtra(Intent.EXTRA_SUBJECT, "CalcForge • ${spec.title}")
                putExtra(Intent.EXTRA_TEXT, com.example.domain.SummaryCardBuilders.formatPlainText(spec))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
            true
        }.getOrDefault(false)
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isBlank()) return emptyList()
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(ellipsizeText(word, paint, maxWidth))
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }
}
