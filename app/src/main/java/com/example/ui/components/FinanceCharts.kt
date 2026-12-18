package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AmortizationYearRow
import com.example.domain.CompoundYearRow
import com.example.domain.LoanComparisonResult
import com.example.domain.SipYearRow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import java.text.NumberFormat
import kotlin.math.roundToInt

private enum class LoanChartMode {
    CUMULATIVE,
    YEARLY_BARS
}

private data class CumulativeAmortizationPoint(
    val row: AmortizationYearRow,
    val cumPrincipal: Double,
    val cumInterest: Double
)

@Composable
fun LoanAmortizationChartCard(
    schedule: List<AmortizationYearRow>,
    initialPrincipal: Double,
    currencyFmt: NumberFormat,
    modifier: Modifier = Modifier
) {
    if (schedule.isEmpty()) return

    val calcColors = LocalCalcColors.current
    val principalColor = calcColors.positiveAccent
    val interestColor = MaterialTheme.colorScheme.error
    val balanceLineColor = MaterialTheme.colorScheme.primary
    val gridColor = calcColors.subtleDivider
    val guideColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    val bgColor = calcColors.displayBackground

    var chartMode by remember { mutableStateOf(LoanChartMode.CUMULATIVE) }
    var selectedIdx by remember(schedule) {
        mutableStateOf(schedule.lastIndex / 2)
    }

    val cumulativePoints = remember(schedule) {
        var accP = 0.0
        var accI = 0.0
        schedule.map { row ->
            accP += row.principalPaid
            accI += row.interestPaid
            CumulativeAmortizationPoint(
                row = row,
                cumPrincipal = accP,
                cumInterest = accI
            )
        }
    }
    val crossoverYear = remember(schedule) {
        schedule.firstOrNull { it.principalPaid > it.interestPaid && it.interestPaid > 0.0 }?.year
    }

    val safeIdx = selectedIdx.coerceIn(0, cumulativePoints.lastIndex)
    val selectedPoint = cumulativePoints[safeIdx]
    val selectedRow = selectedPoint.row

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, calcColors.displayBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("loan_amortization_chart")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.finance_chart_amortization_title).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (crossoverYear != null) {
                        Text(
                            text = "Principal > Interest from Yr $crossoverYear",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = principalColor
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.finance_chart_drag_hint),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Chart Mode Switcher: Cumulative Principal vs Interest Curves / Yearly Split Bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChartModeTogglePill(
                    label = stringResource(R.string.finance_chart_mode_cumulative),
                    selected = chartMode == LoanChartMode.CUMULATIVE,
                    onClick = { chartMode = LoanChartMode.CUMULATIVE },
                    testTag = "loan_chart_mode_cumulative",
                    modifier = Modifier.weight(1f)
                )
                ChartModeTogglePill(
                    label = stringResource(R.string.finance_chart_mode_yearly),
                    selected = chartMode == LoanChartMode.YEARLY_BARS,
                    onClick = { chartMode = LoanChartMode.YEARLY_BARS },
                    testTag = "loan_chart_mode_yearly",
                    modifier = Modifier.weight(1f)
                )
            }

            // Active Scrubbed Year Readout Pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Yr ${selectedRow.year}/${schedule.size}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Bal ${currencyFmt.format(selectedRow.endingBalance)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val (pVal, iVal, prefix) = if (chartMode == LoanChartMode.CUMULATIVE) {
                            Triple(selectedPoint.cumPrincipal, selectedPoint.cumInterest, "Cum")
                        } else {
                            Triple(selectedRow.principalPaid, selectedRow.interestPaid, "Yr")
                        }
                        Text(
                            text = "$prefix Prin: ${currencyFmt.format(pVal)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = principalColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$prefix Int: ${currencyFmt.format(iVal)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = interestColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Interactive Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
                    .pointerInput(schedule.size) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width.coerceAtLeast(1)) * schedule.size)
                                .toInt()
                                .coerceIn(0, schedule.lastIndex)
                            selectedIdx = idx
                        }
                    }
                    .pointerInput(schedule.size) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val idx = ((change.position.x / size.width.coerceAtLeast(1)) * schedule.size)
                                .toInt()
                                .coerceIn(0, schedule.lastIndex)
                            selectedIdx = idx
                        }
                    }
            ) {
                val padTop = 10.dp.toPx()
                val padBottom = 10.dp.toPx()
                val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)
                val chartW = size.width
                val baseLineY = padTop + chartH

                for (g in 0..3) {
                    val gy = padTop + chartH * (g / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gy),
                        end = Offset(chartW, gy),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val n = cumulativePoints.size

                if (chartMode == LoanChartMode.CUMULATIVE) {
                    val lastPoint = cumulativePoints.last()
                    val maxY = maxOf(
                        initialPrincipal,
                        lastPoint.cumPrincipal,
                        lastPoint.cumInterest,
                        cumulativePoints.maxOf { it.row.endingBalance }
                    ).coerceAtLeast(1.0)

                    val prinPath = Path()
                    val prinFillPath = Path()
                    val intPath = Path()
                    val intFillPath = Path()
                    val balPath = Path()

                    var selX = 0f
                    var selPrinY = 0f
                    var selIntY = 0f
                    var selBalY = 0f

                    cumulativePoints.forEachIndexed { idx, pt ->
                        val x = if (n == 1) chartW / 2f else (idx.toFloat() / (n - 1)) * chartW
                        val pY = padTop + chartH * (1f - (pt.cumPrincipal / maxY).toFloat().coerceIn(0f, 1f))
                        val iY = padTop + chartH * (1f - (pt.cumInterest / maxY).toFloat().coerceIn(0f, 1f))
                        val bY = padTop + chartH * (1f - (pt.row.endingBalance / maxY).toFloat().coerceIn(0f, 1f))

                        if (idx == 0) {
                            prinPath.moveTo(x, pY)
                            prinFillPath.moveTo(x, baseLineY)
                            prinFillPath.lineTo(x, pY)
                            intPath.moveTo(x, iY)
                            intFillPath.moveTo(x, baseLineY)
                            intFillPath.lineTo(x, iY)
                            balPath.moveTo(x, bY)
                        } else {
                            prinPath.lineTo(x, pY)
                            prinFillPath.lineTo(x, pY)
                            intPath.lineTo(x, iY)
                            intFillPath.lineTo(x, iY)
                            balPath.lineTo(x, bY)
                        }

                        if (idx == n - 1) {
                            prinFillPath.lineTo(x, baseLineY)
                            prinFillPath.close()
                            intFillPath.lineTo(x, baseLineY)
                            intFillPath.close()
                        }

                        if (idx == safeIdx) {
                            selX = x
                            selPrinY = pY
                            selIntY = iY
                            selBalY = bY
                        }
                    }

                    // Vertical selection cursor
                    drawLine(
                        color = guideColor,
                        start = Offset(selX, padTop),
                        end = Offset(selX, baseLineY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )

                    if (n > 1) {
                        drawPath(
                            path = prinFillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(principalColor.copy(alpha = 0.22f), Color.Transparent),
                                startY = padTop,
                                endY = baseLineY
                            )
                        )
                        drawPath(
                            path = intFillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(interestColor.copy(alpha = 0.16f), Color.Transparent),
                                startY = padTop,
                                endY = baseLineY
                            )
                        )
                    }

                    // Remaining balance dotted curve
                    drawPath(
                        path = balPath,
                        color = balanceLineColor.copy(alpha = 0.72f),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                    )

                    // Cumulative Interest curve
                    drawPath(
                        path = intPath,
                        color = interestColor,
                        style = Stroke(
                            width = 2.6.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Cumulative Principal curve
                    drawPath(
                        path = prinPath,
                        color = principalColor,
                        style = Stroke(
                            width = 2.8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Scrubbed focal markers
                    drawCircle(color = bgColor, radius = 5.dp.toPx(), center = Offset(selX, selBalY))
                    drawCircle(color = balanceLineColor, radius = 3.2.dp.toPx(), center = Offset(selX, selBalY))

                    drawCircle(color = bgColor, radius = 6.dp.toPx(), center = Offset(selX, selIntY))
                    drawCircle(color = interestColor, radius = 4.dp.toPx(), center = Offset(selX, selIntY))

                    drawCircle(color = bgColor, radius = 6.dp.toPx(), center = Offset(selX, selPrinY))
                    drawCircle(color = principalColor, radius = 4.2.dp.toPx(), center = Offset(selX, selPrinY))
                } else {
                    val maxAnnual = schedule.maxOf { it.principalPaid + it.interestPaid }.coerceAtLeast(1.0)
                    val maxBal = maxOf(initialPrincipal, schedule.maxOf { it.endingBalance }).coerceAtLeast(1.0)

                    val slotW = chartW / n.toFloat()
                    val barW = (slotW * 0.62f).coerceIn(3f, 26.dp.toPx())

                    val balancePath = Path()
                    var selX = 0f
                    var selBalY = 0f

                    schedule.forEachIndexed { idx, row ->
                        val centerX = slotW * (idx + 0.5f)
                        val barLeft = centerX - barW / 2f
                        val totalAnnual = (row.principalPaid + row.interestPaid).coerceAtLeast(0.0)
                        val totalBarH = ((totalAnnual / maxAnnual) * chartH * 0.78f).toFloat()
                        val prinH = ((row.principalPaid / maxAnnual) * chartH * 0.78f).toFloat()
                        val intH = (totalBarH - prinH).coerceAtLeast(0f)

                        val isSel = idx == safeIdx

                        if (isSel) {
                            drawLine(
                                color = guideColor,
                                start = Offset(centerX, padTop),
                                end = Offset(centerX, baseLineY),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        }

                        if (prinH > 0.5f) {
                            drawRoundRect(
                                color = if (isSel) principalColor else principalColor.copy(alpha = 0.72f),
                                topLeft = Offset(barLeft, baseLineY - prinH),
                                size = Size(barW, prinH),
                                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                            )
                        }
                        if (intH > 0.5f) {
                            drawRoundRect(
                                color = if (isSel) interestColor else interestColor.copy(alpha = 0.7f),
                                topLeft = Offset(barLeft, baseLineY - prinH - intH),
                                size = Size(barW, intH),
                                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                            )
                        }

                        val balY = padTop + chartH * (1f - (row.endingBalance / maxBal).toFloat().coerceIn(0f, 1f))
                        if (idx == 0) {
                            balancePath.moveTo(centerX, balY)
                        } else {
                            balancePath.lineTo(centerX, balY)
                        }
                        if (isSel) {
                            selX = centerX
                            selBalY = balY
                        }
                    }

                    drawPath(
                        path = balancePath,
                        color = balanceLineColor,
                        style = Stroke(
                            width = 2.4.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    drawCircle(color = bgColor, radius = 6.dp.toPx(), center = Offset(selX, selBalY))
                    drawCircle(color = balanceLineColor, radius = 4.dp.toPx(), center = Offset(selX, selBalY))
                }
            }

            // Axis timeline row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Yr 1",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (schedule.size > 2) {
                    Text(
                        text = "Yr ${(schedule.size + 1) / 2}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Yr ${schedule.size}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendItem(
                    color = principalColor,
                    label = if (chartMode == LoanChartMode.CUMULATIVE) {
                        stringResource(R.string.finance_cum_principal)
                    } else {
                        stringResource(R.string.finance_principal_label)
                    },
                    isLine = chartMode == LoanChartMode.CUMULATIVE
                )
                ChartLegendItem(
                    color = interestColor,
                    label = if (chartMode == LoanChartMode.CUMULATIVE) {
                        stringResource(R.string.finance_cum_interest)
                    } else {
                        stringResource(R.string.finance_interest_label)
                    },
                    isLine = chartMode == LoanChartMode.CUMULATIVE
                )
                ChartLegendItem(
                    color = balanceLineColor,
                    label = stringResource(R.string.finance_chart_balance_curve),
                    isLine = true
                )
            }
        }
    }
}

@Composable
private fun ChartModeTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 38.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CompoundGrowthChartCard(
    schedule: List<CompoundYearRow>,
    currencyFmt: NumberFormat,
    modifier: Modifier = Modifier
) {
    if (schedule.isEmpty()) return

    val calcColors = LocalCalcColors.current
    val contribColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
    val growthColor = calcColors.positiveAccent
    val curveLineColor = MaterialTheme.colorScheme.primary
    val gridColor = calcColors.subtleDivider
    val guideColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    val bgColor = calcColors.displayBackground

    var selectedIdx by remember(schedule) {
        mutableStateOf(schedule.lastIndex)
    }
    val safeIdx = selectedIdx.coerceIn(0, schedule.lastIndex)
    val selectedRow = schedule[safeIdx]

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, calcColors.displayBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("compound_growth_chart")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.finance_chart_growth_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.finance_chart_drag_hint),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Yr ${selectedRow.year}/${schedule.size}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "In ${compactCurrency(selectedRow.totalContributed)} • +${compactCurrency(selectedRow.interestEarned)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currencyFmt.format(selectedRow.balance),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = growthColor,
                        maxLines = 1
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .pointerInput(schedule.size) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width.coerceAtLeast(1)) * schedule.size)
                                .toInt()
                                .coerceIn(0, schedule.lastIndex)
                            selectedIdx = idx
                        }
                    }
                    .pointerInput(schedule.size) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val idx = ((change.position.x / size.width.coerceAtLeast(1)) * schedule.size)
                                .toInt()
                                .coerceIn(0, schedule.lastIndex)
                            selectedIdx = idx
                        }
                    }
            ) {
                val padTop = 10.dp.toPx()
                val padBottom = 8.dp.toPx()
                val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)
                val chartW = size.width

                for (g in 0..3) {
                    val gy = padTop + chartH * (g / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gy),
                        end = Offset(chartW, gy),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val maxBalance = schedule.maxOf { it.balance }.coerceAtLeast(1.0)
                val slotW = chartW / schedule.size.toFloat()
                val barW = (slotW * 0.64f).coerceIn(3f, 26.dp.toPx())
                val baseLineY = padTop + chartH

                val curvePath = Path()
                var selX = 0f
                var selTopY = 0f

                schedule.forEachIndexed { idx, row ->
                    val centerX = slotW * (idx + 0.5f)
                    val barLeft = centerX - barW / 2f
                    val contribH = ((row.totalContributed / maxBalance) * chartH).toFloat()
                    val interestH = ((row.interestEarned / maxBalance) * chartH).toFloat()
                    val totalTopY = baseLineY - contribH - interestH
                    val isSel = idx == safeIdx

                    if (isSel) {
                        drawLine(
                            color = guideColor,
                            start = Offset(centerX, padTop),
                            end = Offset(centerX, baseLineY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    }

                    if (contribH > 0.5f) {
                        drawRoundRect(
                            color = if (isSel) contribColor.copy(alpha = 0.85f) else contribColor,
                            topLeft = Offset(barLeft, baseLineY - contribH),
                            size = Size(barW, contribH),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }
                    if (interestH > 0.5f) {
                        drawRoundRect(
                            color = if (isSel) growthColor else growthColor.copy(alpha = 0.72f),
                            topLeft = Offset(barLeft, totalTopY),
                            size = Size(barW, interestH),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }

                    if (idx == 0) {
                        curvePath.moveTo(centerX, totalTopY)
                    } else {
                        curvePath.lineTo(centerX, totalTopY)
                    }
                    if (isSel) {
                        selX = centerX
                        selTopY = totalTopY
                    }
                }

                drawPath(
                    path = curvePath,
                    color = curveLineColor,
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawCircle(color = bgColor, radius = 6.dp.toPx(), center = Offset(selX, selTopY))
                drawCircle(color = curveLineColor, radius = 4.dp.toPx(), center = Offset(selX, selTopY))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendItem(color = contribColor, label = stringResource(R.string.finance_contributions_label))
                ChartLegendItem(color = growthColor, label = stringResource(R.string.finance_interest_earned))
            }
        }
    }
}

@Composable
fun SipGrowthChartCard(
    schedule: List<SipYearRow>,
    currencyFmt: NumberFormat,
    modifier: Modifier = Modifier
) {
    if (schedule.isEmpty()) return

    val calcColors = LocalCalcColors.current
    val investedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    val investedLineColor = MaterialTheme.colorScheme.onSurfaceVariant
    val returnsColor = calcColors.positiveAccent
    val valueLineColor = MaterialTheme.colorScheme.primary
    val gridColor = calcColors.subtleDivider
    val guideColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    val bgColor = calcColors.displayBackground

    var selectedIdx by remember(schedule) {
        mutableStateOf(schedule.lastIndex)
    }
    val safeIdx = selectedIdx.coerceIn(0, schedule.lastIndex)
    val selectedRow = schedule[safeIdx]

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, calcColors.displayBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("sip_growth_chart")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.finance_chart_sip_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.finance_chart_drag_hint),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Yr ${selectedRow.year}/${schedule.size}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Inv ${compactCurrency(selectedRow.totalInvested)} • +${compactCurrency(selectedRow.estimatedReturns)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currencyFmt.format(selectedRow.totalValue),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = returnsColor,
                        maxLines = 1
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .pointerInput(schedule.size) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width.coerceAtLeast(1)) * schedule.size)
                                .toInt()
                                .coerceIn(0, schedule.lastIndex)
                            selectedIdx = idx
                        }
                    }
                    .pointerInput(schedule.size) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val idx = ((change.position.x / size.width.coerceAtLeast(1)) * schedule.size)
                                .toInt()
                                .coerceIn(0, schedule.lastIndex)
                            selectedIdx = idx
                        }
                    }
            ) {
                val padTop = 10.dp.toPx()
                val padBottom = 8.dp.toPx()
                val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)
                val chartW = size.width

                for (g in 0..3) {
                    val gy = padTop + chartH * (g / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gy),
                        end = Offset(chartW, gy),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val maxValue = schedule.maxOf { it.totalValue }.coerceAtLeast(1.0)
                val slotW = chartW / schedule.size.toFloat()
                val barW = (slotW * 0.62f).coerceIn(3f, 26.dp.toPx())
                val baseLineY = padTop + chartH

                val totalCurve = Path()
                val invCurve = Path()
                var selX = 0f
                var selTopY = 0f

                schedule.forEachIndexed { idx, row ->
                    val centerX = slotW * (idx + 0.5f)
                    val barLeft = centerX - barW / 2f
                    val invH = ((row.totalInvested / maxValue) * chartH).toFloat()
                    val retH = ((row.estimatedReturns / maxValue) * chartH).toFloat()
                    val topY = baseLineY - invH - retH
                    val invY = baseLineY - invH
                    val isSel = idx == safeIdx

                    if (isSel) {
                        drawLine(
                            color = guideColor,
                            start = Offset(centerX, padTop),
                            end = Offset(centerX, baseLineY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    }

                    if (invH > 0.5f) {
                        drawRoundRect(
                            color = if (isSel) investedColor.copy(alpha = 0.85f) else investedColor,
                            topLeft = Offset(barLeft, invY),
                            size = Size(barW, invH),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }
                    if (retH > 0.5f) {
                        drawRoundRect(
                            color = if (isSel) returnsColor else returnsColor.copy(alpha = 0.72f),
                            topLeft = Offset(barLeft, topY),
                            size = Size(barW, retH),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }

                    if (idx == 0) {
                        totalCurve.moveTo(centerX, topY)
                        invCurve.moveTo(centerX, invY)
                    } else {
                        totalCurve.lineTo(centerX, topY)
                        invCurve.lineTo(centerX, invY)
                    }
                    if (isSel) {
                        selX = centerX
                        selTopY = topY
                    }
                }

                drawPath(
                    path = invCurve,
                    color = investedLineColor,
                    style = Stroke(
                        width = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )
                )
                drawPath(
                    path = totalCurve,
                    color = valueLineColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawCircle(color = bgColor, radius = 6.dp.toPx(), center = Offset(selX, selTopY))
                drawCircle(color = valueLineColor, radius = 4.dp.toPx(), center = Offset(selX, selTopY))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendItem(color = investedColor, label = stringResource(R.string.finance_sip_invested))
                ChartLegendItem(color = returnsColor, label = stringResource(R.string.finance_sip_returns))
                ChartLegendItem(color = valueLineColor, label = stringResource(R.string.finance_sip_maturity_value), isLine = true)
            }
        }
    }
}

@Composable
fun LoanComparisonChartCard(
    comparison: LoanComparisonResult,
    currencyFmt: NumberFormat,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    val colorA = MaterialTheme.colorScheme.primary
    val colorB = calcColors.positiveAccent
    val gridColor = calcColors.subtleDivider
    val bgColor = calcColors.displayBackground

    val maxYears = maxOf(comparison.offerA.schedule.size, comparison.offerB.schedule.size).coerceAtLeast(1)
    var selectedYearIdx by remember(comparison) {
        mutableStateOf(maxYears / 2)
    }
    val safeYearIdx = selectedYearIdx.coerceIn(0, maxYears - 1)

    val balA = comparison.offerA.schedule.getOrNull(safeYearIdx)?.endingBalance ?: 0.0
    val balB = comparison.offerB.schedule.getOrNull(safeYearIdx)?.endingBalance ?: 0.0

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, calcColors.displayBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("loan_comparison_chart")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.finance_chart_compare_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.finance_chart_drag_hint),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Yr ${safeYearIdx + 1}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "A Bal ${currencyFmt.format(balA)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorA
                    )
                    Text(
                        text = "B Bal ${currencyFmt.format(balB)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorB
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .pointerInput(maxYears) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width.coerceAtLeast(1)) * maxYears)
                                .toInt()
                                .coerceIn(0, maxYears - 1)
                            selectedYearIdx = idx
                        }
                    }
                    .pointerInput(maxYears) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val idx = ((change.position.x / size.width.coerceAtLeast(1)) * maxYears)
                                .toInt()
                                .coerceIn(0, maxYears - 1)
                            selectedYearIdx = idx
                        }
                    }
            ) {
                val padTop = 10.dp.toPx()
                val padBottom = 10.dp.toPx()
                val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)
                val chartW = size.width

                for (g in 0..3) {
                    val gy = padTop + chartH * (g / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, gy),
                        end = Offset(chartW, gy),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val maxBal = maxOf(
                    comparison.offerA.schedule.firstOrNull()?.let { it.endingBalance + it.principalPaid } ?: 1.0,
                    comparison.offerB.schedule.firstOrNull()?.let { it.endingBalance + it.principalPaid } ?: 1.0
                ).coerceAtLeast(1.0)

                val pathA = Path()
                val pathB = Path()
                var selX = 0f
                var selYA = 0f
                var selYB = 0f

                for (i in 0 until maxYears) {
                    val x = if (maxYears == 1) chartW / 2f else (i.toFloat() / (maxYears - 1)) * chartW
                    val aVal = comparison.offerA.schedule.getOrNull(i)?.endingBalance ?: 0.0
                    val bVal = comparison.offerB.schedule.getOrNull(i)?.endingBalance ?: 0.0
                    val yA = padTop + chartH * (1f - (aVal / maxBal).toFloat().coerceIn(0f, 1f))
                    val yB = padTop + chartH * (1f - (bVal / maxBal).toFloat().coerceIn(0f, 1f))
                    if (i == 0) {
                        pathA.moveTo(x, yA)
                        pathB.moveTo(x, yB)
                    } else {
                        pathA.lineTo(x, yA)
                        pathB.lineTo(x, yB)
                    }
                    if (i == safeYearIdx) {
                        selX = x
                        selYA = yA
                        selYB = yB
                    }
                }

                drawLine(
                    color = gridColor.copy(alpha = 0.9f),
                    start = Offset(selX, padTop),
                    end = Offset(selX, padTop + chartH),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )

                drawPath(
                    path = pathB,
                    color = colorB,
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                )
                drawPath(
                    path = pathA,
                    color = colorA,
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )

                drawCircle(color = bgColor, radius = 6.dp.toPx(), center = Offset(selX, selYB))
                drawCircle(color = colorB, radius = 4.dp.toPx(), center = Offset(selX, selYB))
                drawCircle(color = bgColor, radius = 6.dp.toPx(), center = Offset(selX, selYA))
                drawCircle(color = colorA, radius = 4.dp.toPx(), center = Offset(selX, selYA))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendItem(color = colorA, label = stringResource(R.string.finance_offer_a), isLine = true)
                ChartLegendItem(color = colorB, label = stringResource(R.string.finance_offer_b), isLine = true)
            }
        }
    }
}

@Composable
private fun ChartLegendItem(
    color: Color,
    label: String,
    isLine: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = if (isLine) 14.dp else 9.dp, height = if (isLine) 3.dp else 9.dp)
                .clip(if (isLine) RoundedCornerShape(50) else CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun compactCurrency(value: Double): String {
    val absV = kotlin.math.abs(value)
    return when {
        absV >= 1_000_000.0 -> String.format("%.1fM", value / 1_000_000.0)
        absV >= 1_000.0 -> String.format("%.1fk", value / 1_000.0)
        else -> value.roundToInt().toString()
    }
}
