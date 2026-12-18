package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily

sealed interface NaturalNode {
    data class TextRun(val text: String) : NaturalNode
    data class RowGroup(val nodes: List<NaturalNode>) : NaturalNode
    data class Fraction(val numerator: NaturalNode, val denominator: NaturalNode) : NaturalNode
    data class Root(val index: String?, val radicand: NaturalNode) : NaturalNode
    data class Power(val base: NaturalNode, val exponent: NaturalNode) : NaturalNode
}

/**
 * Lightweight recursive parser translating flat calculator strings containing ÷, /, √, ∛, ^
 * into structured 2D textbook nodes for fractions, radicals, and superscripts.
 */
object NaturalMathParser {

    fun hasStructuredMath(expression: String): Boolean {
        return expression.any { it == '÷' || it == '/' || it == '√' || it == '∛' || it == '^' }
    }

    fun parse(expression: String): NaturalNode {
        if (expression.isEmpty()) return NaturalNode.TextRun("")
        val state = ParserState(expression)
        return state.parseAdditive(stopAtCloseParen = false)
    }

    private class ParserState(private val src: String) {
        var pos: Int = 0

        fun parseAdditive(stopAtCloseParen: Boolean): NaturalNode {
            val parts = mutableListOf<NaturalNode>()
            while (pos < src.length) {
                val ch = src[pos]
                if (stopAtCloseParen && ch == ')') break
                if (parts.isEmpty() || ch == '+' || ch == '−' || ch == '-') {
                    if (ch == '+' || ch == '−' || ch == '-') {
                        parts.add(NaturalNode.TextRun(ch.toString()))
                        pos++
                    }
                    if (pos < src.length && !(stopAtCloseParen && src[pos] == ')')) {
                        val term = parseMultiplicative(stopAtCloseParen)
                        if (!term.isEmpty()) parts.add(term)
                    }
                } else {
                    val term = parseMultiplicative(stopAtCloseParen)
                    if (term.isEmpty()) {
                        // Consume stray character defensively to guarantee forward progress
                        parts.add(NaturalNode.TextRun(src[pos].toString()))
                        pos++
                    } else {
                        parts.add(term)
                    }
                }
            }
            return collapseRow(parts)
        }

        private fun parseMultiplicative(stopAtCloseParen: Boolean): NaturalNode {
            val terms = mutableListOf<NaturalNode>()
            while (pos < src.length) {
                val ch = src[pos]
                if ((stopAtCloseParen && ch == ')') || ch == '+' || ch == '−' || ch == '-') break
                if (ch == '×' || ch == '*') {
                    terms.add(NaturalNode.TextRun(ch.toString()))
                    pos++
                    continue
                }
                if (ch == ',') {
                    terms.add(NaturalNode.TextRun(", "))
                    pos++
                    continue
                }
                var factor = parsePowerChain(stopAtCloseParen)
                if (factor.isEmpty()) break

                while (pos < src.length && (src[pos] == '÷' || src[pos] == '/')) {
                    pos++
                    val denomRaw = parsePowerChain(stopAtCloseParen)
                    val denom = if (denomRaw.isEmpty()) NaturalNode.TextRun("□") else denomRaw
                    factor = NaturalNode.Fraction(
                        numerator = factor,
                        denominator = denom
                    )
                }
                terms.add(factor)
            }
            return collapseRow(terms)
        }

        private fun parsePowerChain(stopAtCloseParen: Boolean): NaturalNode {
            val base = parsePrimary(stopAtCloseParen)
            if (base.isEmpty()) return base
            if (pos < src.length && src[pos] == '^') {
                pos++
                val exp = if (pos < src.length && src[pos] == '(') {
                    parseParenthesized(keepParens = false)
                } else {
                    parsePowerChain(stopAtCloseParen)
                }
                val finalExp = if (exp.isEmpty()) NaturalNode.TextRun("□") else exp
                return NaturalNode.Power(base = base, exponent = finalExp)
            }
            return base
        }

        private fun parsePrimary(stopAtCloseParen: Boolean): NaturalNode {
            if (pos >= src.length) return NaturalNode.TextRun("")
            val ch = src[pos]
            if ((stopAtCloseParen && ch == ')') || ch in charArrayOf('+', '−', '-', '×', '*', '÷', '/', '^', ',')) {
                return NaturalNode.TextRun("")
            }

            if (ch == '√' || ch == '∛') {
                val rootIdx = if (ch == '∛') "3" else null
                pos++
                val inner = if (pos < src.length && src[pos] == '(') {
                    parseParenthesized(keepParens = false)
                } else {
                    parsePrimary(stopAtCloseParen)
                }
                val finalInner = if (inner.isEmpty()) NaturalNode.TextRun("□") else inner
                return NaturalNode.Root(index = rootIdx, radicand = finalInner)
            }

            if (ch == '(') {
                return parseParenthesized(keepParens = true)
            }

            // Function prefix like sin(, cos⁻¹(, log₂(, etc.
            if (ch.isLetter()) {
                val start = pos
                while (pos < src.length && (src[pos].isLetterOrDigit() || src[pos] in charArrayOf('⁻', '¹', '₂', '₀', 'ₐ', 'ₚ', 'ᵦ'))) {
                    pos++
                }
                val ident = src.substring(start, pos)
                if (pos < src.length && src[pos] == '(') {
                    val arg = parseParenthesized(keepParens = true)
                    return NaturalNode.RowGroup(listOf(NaturalNode.TextRun(ident), arg))
                }
                return NaturalNode.TextRun(ident)
            }

            if (ch.isDigit() || ch == '.') {
                val start = pos
                while (pos < src.length && (src[pos].isDigit() || src[pos] == '.')) {
                    pos++
                }
                return NaturalNode.TextRun(src.substring(start, pos))
            }

            pos++
            return NaturalNode.TextRun(ch.toString())
        }

        private fun parseParenthesized(keepParens: Boolean): NaturalNode {
            if (pos >= src.length || src[pos] != '(') return NaturalNode.TextRun("")
            pos++ // consume '('
            val inner = parseAdditive(stopAtCloseParen = true)
            val closed = pos < src.length && src[pos] == ')'
            if (closed) pos++

            return if (keepParens && inner !is NaturalNode.Fraction) {
                val items = mutableListOf<NaturalNode>(NaturalNode.TextRun("("))
                if (!inner.isEmpty()) items.add(inner)
                if (closed) items.add(NaturalNode.TextRun(")"))
                NaturalNode.RowGroup(items)
            } else {
                inner
            }
        }

        private fun collapseRow(nodes: List<NaturalNode>): NaturalNode {
            val nonEmpty = nodes.filterNot { it.isEmpty() }
            return when (nonEmpty.size) {
                0 -> NaturalNode.TextRun("")
                1 -> nonEmpty.first()
                else -> NaturalNode.RowGroup(nonEmpty)
            }
        }

        private fun NaturalNode.isEmpty(): Boolean = when (this) {
            is NaturalNode.TextRun -> text.isEmpty()
            is NaturalNode.RowGroup -> nodes.isEmpty()
            else -> false
        }
    }
}

@Composable
fun NaturalMathView(
    expression: String,
    textColor: Color,
    operatorColor: Color,
    scientificColor: Color,
    baseFontSize: TextUnit = 22.sp,
    modifier: Modifier = Modifier
) {
    val ast = remember(expression) { NaturalMathParser.parse(expression) }
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState, reverseScrolling = true),
        contentAlignment = Alignment.CenterEnd
    ) {
        NaturalNodeView(
            node = ast,
            textColor = textColor,
            operatorColor = operatorColor,
            scientificColor = scientificColor,
            fontSize = baseFontSize,
            depth = 0
        )
    }
}

@Composable
private fun NaturalNodeView(
    node: NaturalNode,
    textColor: Color,
    operatorColor: Color,
    scientificColor: Color,
    fontSize: TextUnit,
    depth: Int
) {
    val clampedFont = (fontSize.value).coerceAtLeast(11f).sp

    when (node) {
        is NaturalNode.TextRun -> {
            val tint = when {
                node.text.length == 1 && node.text[0] in charArrayOf('+', '−', '-', '×', '*') -> operatorColor
                node.text.any { it.isLetter() } && node.text != "x" -> scientificColor
                else -> textColor
            }
            Text(
                text = node.text,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = clampedFont,
                color = tint,
                maxLines = 1
            )
        }

        is NaturalNode.RowGroup -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                node.nodes.forEach { child ->
                    NaturalNodeView(
                        node = child,
                        textColor = textColor,
                        operatorColor = operatorColor,
                        scientificColor = scientificColor,
                        fontSize = clampedFont,
                        depth = depth
                    )
                }
            }
        }

        is NaturalNode.Fraction -> {
            val childFont = (clampedFont.value * 0.78f).coerceAtLeast(11f).sp
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(IntrinsicSize.Max)
                    .padding(horizontal = 3.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    NaturalNodeView(
                        node = node.numerator,
                        textColor = textColor,
                        operatorColor = operatorColor,
                        scientificColor = scientificColor,
                        fontSize = childFont,
                        depth = depth + 1
                    )
                }
                HorizontalDivider(
                    thickness = if (depth == 0) 1.6.dp else 1.2.dp,
                    color = operatorColor,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    NaturalNodeView(
                        node = node.denominator,
                        textColor = textColor,
                        operatorColor = operatorColor,
                        scientificColor = scientificColor,
                        fontSize = childFont,
                        depth = depth + 1
                    )
                }
            }
        }

        is NaturalNode.Root -> {
            val innerFont = (clampedFont.value * 0.90f).coerceAtLeast(11f).sp
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(if (node.index != null) 16.dp else 12.dp)
                        .fillMaxHeight()
                ) {
                    if (node.index != null) {
                        Text(
                            text = node.index,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (clampedFont.value * 0.48f).coerceAtLeast(9f).sp,
                            color = scientificColor,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 1.dp, top = 1.dp)
                        )
                    }
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val path = Path().apply {
                            moveTo(size.width * 0.12f, size.height * 0.56f)
                            lineTo(size.width * 0.42f, size.height * 0.88f)
                            lineTo(size.width * 0.98f, 1.dp.toPx())
                        }
                        drawPath(
                            path = path,
                            color = scientificColor,
                            style = Stroke(
                                width = 1.7.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
                Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.7.dp)
                            .background(scientificColor)
                    )
                    Box(
                        modifier = Modifier.padding(start = 3.dp, end = 4.dp, top = 2.dp, bottom = 1.dp)
                    ) {
                        NaturalNodeView(
                            node = node.radicand,
                            textColor = textColor,
                            operatorColor = operatorColor,
                            scientificColor = scientificColor,
                            fontSize = innerFont,
                            depth = depth + 1
                        )
                    }
                }
            }
        }

        is NaturalNode.Power -> {
            val expFont = (clampedFont.value * 0.64f).coerceAtLeast(10f).sp
            Row(verticalAlignment = Alignment.Top) {
                Box(modifier = Modifier.padding(top = 4.dp)) {
                    NaturalNodeView(
                        node = node.base,
                        textColor = textColor,
                        operatorColor = operatorColor,
                        scientificColor = scientificColor,
                        fontSize = clampedFont,
                        depth = depth
                    )
                }
                Box(modifier = Modifier.padding(start = 1.dp, bottom = 6.dp)) {
                    NaturalNodeView(
                        node = node.exponent,
                        textColor = scientificColor,
                        operatorColor = operatorColor,
                        scientificColor = scientificColor,
                        fontSize = expFont,
                        depth = depth + 1
                    )
                }
            }
        }
    }
}
