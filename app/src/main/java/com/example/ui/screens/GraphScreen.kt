package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableRows
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AngleMode
import com.example.domain.GraphAnalysisEngine
import com.example.domain.GraphKeyPointType
import com.example.domain.MathEvaluator
import com.example.ui.components.EditableCursorDisplay
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

private data class GraphFunction(
    val id: Int,
    val expression: String,
    val color: Color,
    val visible: Boolean = true
)

@Composable
fun GraphScreen(
    initialExpression: String,
    angleMode: AngleMode,
    lastAnswer: Double,
    onToggleAngleMode: () -> Unit,
    onCopyText: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shareChooserTitle = stringResource(R.string.graph_share_chooser)
    val shareErrorMsg = stringResource(R.string.graph_share_error)
    val calcColors = LocalCalcColors.current
    val palette = listOf(
        MaterialTheme.colorScheme.primary,
        Color(0xFF38BDF8),
        calcColors.positiveAccent,
        Color(0xFFA78BFA)
    )

    val functions = remember {
        mutableStateListOf(
            GraphFunction(
                id = 1,
                expression = initialExpression.takeIf { it.isNotBlank() && MathEvaluator.containsVariableX(it) } ?: "sin(x)",
                color = palette[0]
            )
        )
    }
    var nextId by remember { mutableIntStateOf(2) }
    var activeFunctionId by remember { mutableIntStateOf(1) }
    var draftExpression by remember(activeFunctionId) {
        mutableStateOf(functions.firstOrNull { it.id == activeFunctionId }?.expression ?: "")
    }
    var draftSelection by remember(activeFunctionId) {
        mutableStateOf(TextRange(draftExpression.length))
    }

    LaunchedEffect(initialExpression) {
        if (initialExpression.isNotBlank() && MathEvaluator.containsVariableX(initialExpression)) {
            val idx = functions.indexOfFirst { it.id == activeFunctionId }
            if (idx >= 0) {
                functions[idx] = functions[idx].copy(expression = initialExpression)
                draftExpression = initialExpression
                draftSelection = TextRange(initialExpression.length)
            }
        }
    }

    // Viewport state (world coordinates)
    var centerX by remember { mutableDoubleStateOf(0.0) }
    var centerY by remember { mutableDoubleStateOf(0.0) }
    var unitsPerWidth by remember { mutableDoubleStateOf(14.0) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    // Analysis, Calculus, Table & Built-in Keypad states
    var isTraceMode by remember { mutableStateOf(false) }
    var traceX by remember { mutableDoubleStateOf(0.0) }
    var isAnalyzeEnabled by remember { mutableStateOf(true) }
    var isIntegralOpen by remember { mutableStateOf(false) }
    var integralAText by remember { mutableStateOf("0") }
    var integralBText by remember { mutableStateOf("3.1416") }
    var showValueTable by remember { mutableStateOf(false) }
    var isKeypadExpanded by remember { mutableStateOf(true) }

    val compiledMap = remember(functions.toList(), angleMode, lastAnswer) {
        functions.associate { fn ->
            fn.id to if (fn.visible) MathEvaluator.compileForGraph(fn.expression, angleMode, lastAnswer) else null
        }
    }

    val activeCompiled = compiledMap[activeFunctionId]
    val activeTraceY = remember(activeCompiled, traceX, isTraceMode) {
        if (!isTraceMode || activeCompiled == null) null else activeCompiled.evaluateAt(traceX)
    }
    val activeTraceSlope = remember(activeCompiled, traceX, isTraceMode) {
        if (!isTraceMode || activeCompiled == null) null else GraphAnalysisEngine.numericalDerivative(activeCompiled, traceX)
    }

    val visibleXMin = centerX - unitsPerWidth / 2.0
    val visibleXMax = centerX + unitsPerWidth / 2.0

    val keyPoints = remember(activeCompiled, compiledMap, visibleXMin, visibleXMax, isAnalyzeEnabled) {
        if (!isAnalyzeEnabled || activeCompiled == null) {
            emptyList()
        } else {
            val roots = GraphAnalysisEngine.findRoots(activeCompiled, visibleXMin, visibleXMax)
            val extrema = GraphAnalysisEngine.findExtrema(activeCompiled, visibleXMin, visibleXMax)
            val intersections = compiledMap.entries
                .filter { it.key != activeFunctionId && it.value != null }
                .flatMap { GraphAnalysisEngine.findIntersections(activeCompiled, it.value!!, visibleXMin, visibleXMax) }
            (roots + extrema + intersections).take(14)
        }
    }

    val integralA = integralAText.toDoubleOrNull()
    val integralB = integralBText.toDoubleOrNull()
    val integralResult = remember(activeCompiled, isIntegralOpen, integralA, integralB) {
        if (!isIntegralOpen || activeCompiled == null || integralA == null || integralB == null) {
            null
        } else {
            GraphAnalysisEngine.numericalIntegral(activeCompiled, integralA, integralB)
        }
    }

    fun updateActiveExpression(newExpr: String, newSel: TextRange) {
        draftExpression = newExpr
        draftSelection = TextRange(newSel.start.coerceIn(0, newExpr.length), newSel.end.coerceIn(0, newExpr.length))
        val idx = functions.indexOfFirst { it.id == activeFunctionId }
        if (idx >= 0) {
            functions[idx] = functions[idx].copy(expression = newExpr)
        }
    }

    val surfaceColorArgb = MaterialTheme.colorScheme.surface.toArgb()
    val bgColorArgb = calcColors.displayBackground.toArgb()
    val gridColorArgb = calcColors.subtleDivider.toArgb()
    val axisColorArgb = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f).toArgb()
    val primaryTextArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val secondaryTextArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("graph_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = stringResource(R.string.graph_title).uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    onClick = onToggleAngleMode,
                    shape = RoundedCornerShape(50),
                    color = calcColors.sciKeyContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("graph_angle_toggle")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (angleMode == AngleMode.DEG) "DEG" else "RAD",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                            color = calcColors.sciKeyContent
                        )
                    }
                }

                IconButton(
                    onClick = {
                        val exportCurves = functions.mapIndexed { idx, fn ->
                            GraphExportCurve(
                                label = "f${idx + 1}(x) = ${fn.expression.ifBlank { "?" }}",
                                compiled = compiledMap[fn.id],
                                colorArgb = fn.color.toArgb()
                            )
                        }
                        val activeExport = exportCurves.getOrNull(
                            functions.indexOfFirst { it.id == activeFunctionId }.coerceAtLeast(0)
                        )
                        val bitmap = GraphPngExporter.renderGraphBitmap(
                            backgroundArgb = bgColorArgb,
                            surfaceArgb = surfaceColorArgb,
                            gridArgb = gridColorArgb,
                            axisArgb = axisColorArgb,
                            textPrimaryArgb = primaryTextArgb,
                            textSecondaryArgb = secondaryTextArgb,
                            centerX = centerX,
                            centerY = centerY,
                            unitsPerWidth = unitsPerWidth,
                            curves = exportCurves,
                            keyPoints = keyPoints,
                            isAnalyzeEnabled = isAnalyzeEnabled,
                            isIntegralOpen = isIntegralOpen,
                            activeCurve = activeExport,
                            integralA = integralA,
                            integralB = integralB,
                            isTraceMode = isTraceMode,
                            traceX = traceX,
                            traceY = activeTraceY,
                            traceSlope = activeTraceSlope,
                            angleMode = angleMode
                        )
                        val shared = GraphPngExporter.exportAndSharePng(context, shareChooserTitle, bitmap)
                        bitmap.recycle()
                        if (!shared) {
                            onShowMessage(shareErrorMsg)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("graph_share_png_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.graph_share_png),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = { showValueTable = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("graph_table_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TableRows,
                        contentDescription = stringResource(R.string.graph_table_title),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }

                IconButton(
                    onClick = {
                        centerX = 0.0
                        centerY = 0.0
                        unitsPerWidth = 14.0
                        traceX = 0.0
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("graph_reset_view")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = stringResource(R.string.graph_reset_view),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Mode Toolbar: Trace, Roots/Extrema, Integral, Keypad toggle
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                GraphToolToggleChip(
                    label = stringResource(R.string.graph_trace),
                    icon = Icons.Outlined.MyLocation,
                    selected = isTraceMode,
                    onClick = {
                        isTraceMode = !isTraceMode
                        if (isTraceMode) traceX = centerX
                    },
                    testTag = "graph_trace_toggle"
                )
            }
            item {
                GraphToolToggleChip(
                    label = stringResource(R.string.graph_analyze),
                    icon = Icons.Outlined.AutoGraph,
                    selected = isAnalyzeEnabled,
                    onClick = { isAnalyzeEnabled = !isAnalyzeEnabled },
                    testTag = "graph_analyze_toggle"
                )
            }
            item {
                GraphToolToggleChip(
                    label = stringResource(R.string.graph_integral_chip),
                    icon = Icons.Outlined.Functions,
                    selected = isIntegralOpen,
                    onClick = { isIntegralOpen = !isIntegralOpen },
                    testTag = "graph_integral_toggle"
                )
            }
            item {
                GraphToolToggleChip(
                    label = stringResource(R.string.graph_keypad_chip),
                    icon = Icons.Outlined.Dialpad,
                    selected = isKeypadExpanded,
                    onClick = { isKeypadExpanded = !isKeypadExpanded },
                    testTag = "graph_keypad_toggle"
                )
            }
        }

        // Function pills row + Add curve button
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(functions, key = { _, fn -> fn.id }) { idx, fn ->
                val isActive = fn.id == activeFunctionId
                Surface(
                    onClick = {
                        activeFunctionId = fn.id
                        draftExpression = fn.expression
                        draftSelection = TextRange(fn.expression.length)
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isActive) fn.color.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (isActive) fn.color else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 40.dp)
                        .testTag("graph_fn_chip_${fn.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(fn.color)
                        )
                        Text(
                            text = "f${idx + 1}(x) = ${fn.expression.ifBlank { "?" }}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (functions.size > 1) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        functions.removeAll { it.id == fn.id }
                                        if (activeFunctionId == fn.id && functions.isNotEmpty()) {
                                            activeFunctionId = functions.first().id
                                            draftExpression = functions.first().expression
                                            draftSelection = TextRange(draftExpression.length)
                                        }
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.cd_delete_item),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (functions.size < 4) {
                item {
                    Surface(
                        onClick = {
                            val id = nextId++
                            val color = palette[(id - 1) % palette.size]
                            val defaultExpr = when (id % 3) {
                                2 -> "x^2−2"
                                0 -> "cos(x)"
                                else -> "0.5x"
                            }
                            functions.add(GraphFunction(id, defaultExpr, color))
                            activeFunctionId = id
                            draftExpression = defaultExpr
                            draftSelection = TextRange(defaultExpr.length)
                        },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 40.dp)
                            .testTag("graph_add_function")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.graph_add_curve),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Interactive Canvas Plot Area
        val axisColor = MaterialTheme.colorScheme.onSurfaceVariant
        val gridColor = calcColors.subtleDivider
        val labelInk = MaterialTheme.colorScheme.onSurfaceVariant
        val bgColor = calcColors.displayBackground
        val activeColor = functions.firstOrNull { it.id == activeFunctionId }?.color ?: MaterialTheme.colorScheme.primary
        val positiveColor = calcColors.positiveAccent
        val secondaryColor = MaterialTheme.colorScheme.secondary

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(bgColor)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, calcColors.displayBorder),
                modifier = Modifier.fillMaxSize()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(isTraceMode, unitsPerWidth, centerX) {
                            if (isTraceMode) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val w = size.width.toDouble().coerceAtLeast(1.0)
                                        val scale = unitsPerWidth / w
                                        traceX = centerX + (offset.x - w / 2.0) * scale
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val w = size.width.toDouble().coerceAtLeast(1.0)
                                        val scale = unitsPerWidth / w
                                        traceX = centerX + (change.position.x - w / 2.0) * scale
                                    }
                                )
                            } else {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val w = size.width.toDouble().coerceAtLeast(1.0)
                                    val newUnitsPerWidth = (unitsPerWidth / zoom.toDouble()).coerceIn(0.2, 2000.0)
                                    val scale = newUnitsPerWidth / w
                                    unitsPerWidth = newUnitsPerWidth
                                    centerX -= pan.x * scale
                                    centerY += pan.y * scale
                                }
                            }
                        }
                        .testTag("graph_canvas")
                ) {
                    val w = size.width
                    val h = size.height
                    if (w <= 1f || h <= 1f) return@Canvas

                    val pxPerUnit = w / unitsPerWidth.toFloat()
                    val xMin = centerX - (w / 2f) / pxPerUnit
                    val xMax = centerX + (w / 2f) / pxPerUnit
                    val yMin = centerY - (h / 2f) / pxPerUnit
                    val yMax = centerY + (h / 2f) / pxPerUnit

                    fun worldToScreenX(wx: Double): Float =
                        ((wx - centerX) * pxPerUnit + w / 2f).toFloat()

                    fun worldToScreenY(wy: Double): Float =
                        (h / 2f - (wy - centerY) * pxPerUnit).toFloat()

                    // Dynamic nice grid step
                    val rawStep = unitsPerWidth / 6.0
                    val pow10 = 10.0.pow(floor(log10(rawStep)))
                    val norm = rawStep / pow10
                    val step = when {
                        norm < 1.5 -> 1.0 * pow10
                        norm < 3.5 -> 2.0 * pow10
                        norm < 7.5 -> 5.0 * pow10
                        else -> 10.0 * pow10
                    }

                    val textPaint = android.graphics.Paint().apply {
                        color = labelInk.toArgb()
                        textSize = 24f
                        isAntiAlias = true
                        typeface = android.graphics.Typeface.MONOSPACE
                    }

                    // Vertical grid lines
                    val firstX = floor(xMin / step) * step
                    var gx = firstX
                    while (gx <= xMax) {
                        val sx = worldToScreenX(gx)
                        drawLine(
                            color = gridColor,
                            start = Offset(sx, 0f),
                            end = Offset(sx, h),
                            strokeWidth = 1.5f
                        )
                        if (abs(gx) > step * 0.1) {
                            val labelY = worldToScreenY(0.0).coerceIn(28f, h - 12f)
                            drawContext.canvas.nativeCanvas.drawText(
                                formatGridTick(gx),
                                sx + 6f,
                                labelY - 6f,
                                textPaint
                            )
                        }
                        gx += step
                    }

                    // Horizontal grid lines
                    val firstY = floor(yMin / step) * step
                    var gy = firstY
                    while (gy <= yMax) {
                        val sy = worldToScreenY(gy)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, sy),
                            end = Offset(w, sy),
                            strokeWidth = 1.5f
                        )
                        if (abs(gy) > step * 0.1) {
                            val labelX = worldToScreenX(0.0).coerceIn(10f, w - 72f)
                            drawContext.canvas.nativeCanvas.drawText(
                                formatGridTick(gy),
                                labelX + 8f,
                                sy - 6f,
                                textPaint
                            )
                        }
                        gy += step
                    }

                    // Main X and Y Axes
                    val axisX = worldToScreenX(0.0)
                    val axisY = worldToScreenY(0.0)
                    if (axisY in -2f..h + 2f) {
                        drawLine(
                            color = axisColor.copy(alpha = 0.7f),
                            start = Offset(0f, axisY),
                            end = Offset(w, axisY),
                            strokeWidth = 3f
                        )
                    }
                    if (axisX in -2f..w + 2f) {
                        drawLine(
                            color = axisColor.copy(alpha = 0.7f),
                            start = Offset(axisX, 0f),
                            end = Offset(axisX, h),
                            strokeWidth = 3f
                        )
                    }

                    // Definite integral shaded region under active curve
                    if (isIntegralOpen && activeCompiled != null && integralA != null && integralB != null && abs(integralB - integralA) > 1e-6) {
                        val lo = minOf(integralA, integralB)
                        val hi = maxOf(integralA, integralB)
                        val steps = 80
                        val shadePath = Path()
                        val zeroY = worldToScreenY(0.0).coerceIn(-h, h * 2f)
                        var started = false
                        for (i in 0..steps) {
                            val wx = lo + (hi - lo) * i / steps.toDouble()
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
                            drawPath(
                                path = shadePath,
                                color = activeColor.copy(alpha = 0.24f)
                            )
                        }
                    }

                    // Plot curves
                    val samples = (w / 2f).toInt().coerceIn(160, 720)
                    functions.forEach { fn ->
                        val compiled = compiledMap[fn.id] ?: return@forEach
                        val path = Path()
                        var isPenDown = false
                        var prevSy = 0f

                        for (i in 0..samples) {
                            val sx = (i.toFloat() / samples) * w
                            val wx = centerX + (sx - w / 2f) / pxPerUnit
                            val wy = compiled.evaluateAt(wx)
                            if (wy == null || wy.isNaN() || wy.isInfinite()) {
                                isPenDown = false
                                continue
                            }
                            val sy = worldToScreenY(wy)
                            if (!isPenDown || abs(sy - prevSy) > h * 0.85f) {
                                path.moveTo(sx, sy)
                                isPenDown = true
                            } else {
                                path.lineTo(sx, sy)
                            }
                            prevSy = sy
                        }

                        drawPath(
                            path = path,
                            color = fn.color,
                            style = Stroke(
                                width = if (fn.id == activeFunctionId) 5.5f else 4f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Roots, Extrema & Intersection markers
                    if (isAnalyzeEnabled) {
                        keyPoints.forEach { pt ->
                            val sx = worldToScreenX(pt.x)
                            val sy = worldToScreenY(pt.y)
                            if (sx in -16f..w + 16f && sy in -16f..h + 16f) {
                                val markerColor = when (pt.type) {
                                    GraphKeyPointType.ROOT -> Color(0xFFFBBF24)
                                    GraphKeyPointType.LOCAL_MAX -> positiveColor
                                    GraphKeyPointType.LOCAL_MIN -> secondaryColor
                                    GraphKeyPointType.INTERSECTION -> Color(0xFFA78BFA)
                                }
                                drawCircle(color = Color.White, radius = 11f, center = Offset(sx, sy))
                                drawCircle(color = markerColor, radius = 7.5f, center = Offset(sx, sy))
                            }
                        }
                    }

                    // Trace crosshair + Tangent line
                    if (isTraceMode && activeTraceY != null) {
                        val tx = worldToScreenX(traceX)
                        val ty = worldToScreenY(activeTraceY)
                        if (activeTraceSlope != null && activeTraceSlope.isFinite()) {
                            val span = unitsPerWidth * 0.18
                            val x1 = traceX - span
                            val y1 = activeTraceY - activeTraceSlope * span
                            val x2 = traceX + span
                            val y2 = activeTraceY + activeTraceSlope * span
                            drawLine(
                                color = Color(0xFFFBBF24),
                                start = Offset(worldToScreenX(x1), worldToScreenY(y1)),
                                end = Offset(worldToScreenX(x2), worldToScreenY(y2)),
                                strokeWidth = 3.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                            )
                        }
                        drawLine(
                            color = activeColor.copy(alpha = 0.45f),
                            start = Offset(tx, 0f),
                            end = Offset(tx, h),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = activeColor.copy(alpha = 0.45f),
                            start = Offset(0f, ty),
                            end = Offset(w, ty),
                            strokeWidth = 2f
                        )
                        drawCircle(color = Color.White, radius = 12f, center = Offset(tx, ty))
                        drawCircle(color = activeColor, radius = 8f, center = Offset(tx, ty))
                    }
                }
            }

            // Trace readout (x, y, dy/dx) or Pan/Zoom hint pill
            if (isTraceMode) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, activeColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    val yText = activeTraceY?.let { MathEvaluator.formatDisplayNumber(it) } ?: "Undefined"
                    val slopeText = activeTraceSlope?.let { MathEvaluator.formatDisplayNumber(it) } ?: "—"
                    Text(
                        text = "x=${MathEvaluator.formatDisplayNumber(traceX)}  y=$yText  dy/dx=$slopeText",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timeline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.graph_gesture_hint),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Discovered Roots / Extrema / Intersections strip
        AnimatedVisibility(
            visible = isAnalyzeEnabled,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            KeyPointsStrip(
                keyPoints = keyPoints,
                onSelectPoint = { pt ->
                    isTraceMode = true
                    traceX = pt.x
                    centerX = pt.x
                    centerY = pt.y
                }
            )
        }

        // Definite Integral [a, b] bounds & readout
        AnimatedVisibility(
            visible = isIntegralOpen,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            IntegralControlStrip(
                boundAText = integralAText,
                boundBText = integralBText,
                integralValue = integralResult,
                onBoundAChanged = { integralAText = it },
                onBoundBChanged = { integralBText = it }
            )
        }

        // Cursor-editable f(x) display bar
        val isSyntaxValid = draftExpression.isBlank() ||
            MathEvaluator.compileForGraph(draftExpression, angleMode, lastAnswer) != null

        Surface(
            shape = RoundedCornerShape(50),
            color = calcColors.displayBackground,
            border = BorderStroke(
                1.2.dp,
                if (isSyntaxValid) activeColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("graph_expression_input")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "f(x) = ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = activeColor
                )
                EditableCursorDisplay(
                    text = draftExpression,
                    selection = draftSelection,
                    onSelectionChange = { sel ->
                        draftSelection = TextRange(
                            sel.start.coerceIn(0, draftExpression.length),
                            sel.end.coerceIn(0, draftExpression.length)
                        )
                    },
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorColor = activeColor,
                    placeholder = "sin(x), x^2 − 4",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Collapsible Built-In Math Keypad
        AnimatedVisibility(
            visible = isKeypadExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            GraphMathKeypad(
                onInsertToken = { tok ->
                    val s = draftSelection.min.coerceIn(0, draftExpression.length)
                    val e = draftSelection.max.coerceIn(0, draftExpression.length)
                    val next = draftExpression.substring(0, s) + tok + draftExpression.substring(e)
                    updateActiveExpression(next, TextRange(s + tok.length))
                },
                onBackspace = {
                    val s = draftSelection.min.coerceIn(0, draftExpression.length)
                    val e = draftSelection.max.coerceIn(0, draftExpression.length)
                    if (s != e) {
                        val next = draftExpression.removeRange(s, e)
                        updateActiveExpression(next, TextRange(s))
                    } else if (s > 0) {
                        val next = draftExpression.removeRange(s - 1, s)
                        updateActiveExpression(next, TextRange(s - 1))
                    }
                },
                onClear = {
                    updateActiveExpression("", TextRange.Zero)
                }
            )
        }
    }

    if (showValueTable) {
        ValueTableSheet(
            expression = draftExpression,
            compiled = activeCompiled,
            onCopyRow = { pairText ->
                onCopyText(pairText)
            },
            onDismiss = { showValueTable = false }
        )
    }
}

@Composable
private fun GraphToolToggleChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 38.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatGridTick(value: Double): String {
    if (abs(value) < 1e-9) return "0"
    return if (abs(value - ceil(value)) < 1e-6 && abs(value) < 10000) {
        value.toLong().toString()
    } else if (abs(value) >= 1000 || abs(value) < 0.01) {
        String.format(java.util.Locale.US, "%.1e", value)
    } else {
        String.format(java.util.Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
    }
}
