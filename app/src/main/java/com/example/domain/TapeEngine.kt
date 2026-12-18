package com.example.domain

enum class TapeOperator(val symbol: String) {
    ADD("+"),
    SUB("−"),
    MUL("×");

    fun next(): TapeOperator = when (this) {
        ADD -> SUB
        SUB -> MUL
        MUL -> ADD
    }
}

data class TapeEntry(
    val id: String,
    val label: String,
    val operator: TapeOperator,
    val value: Double,
    val runningSubtotal: Double = 0.0
)

/**
 * Multi-line running calculator tape with cascading subtotals.
 */
object TapeEngine {

    fun recalculate(entries: List<TapeEntry>): List<TapeEntry> {
        var running = 0.0
        return entries.mapIndexed { idx, entry ->
            val safeVal = if (entry.value.isFinite()) entry.value else 0.0
            running = when (entry.operator) {
                TapeOperator.ADD -> running + safeVal
                TapeOperator.SUB -> running - safeVal
                TapeOperator.MUL -> if (idx == 0) safeVal else running * safeVal
            }
            if (!running.isFinite()) running = 0.0
            entry.copy(value = safeVal, runningSubtotal = running)
        }
    }

    fun formatTapeText(entries: List<TapeEntry>): String {
        if (entries.isEmpty()) return ""
        val recalculated = recalculate(entries)
        val lines = recalculated.mapIndexed { idx, entry ->
            val num = MathEvaluator.formatDisplayNumber(entry.value)
            val sub = MathEvaluator.formatDisplayNumber(entry.runningSubtotal)
            val notePart = if (entry.label.isNotBlank()) " (${entry.label.trim()})" else ""
            "${idx + 1}. ${entry.operator.symbol} $num$notePart  = $sub"
        }
        val grand = MathEvaluator.formatDisplayNumber(recalculated.last().runningSubtotal)
        return (lines + "Total: $grand").joinToString("\n")
    }
}
