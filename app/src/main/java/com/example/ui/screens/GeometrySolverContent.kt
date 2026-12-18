package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChangeHistory
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AngleMode
import com.example.domain.GeometryMode
import com.example.domain.MathEvaluator
import com.example.domain.Shape2DType
import com.example.domain.Solid3DType
import com.example.domain.SummaryCardBuilders
import com.example.domain.SummaryCardSpec
import com.example.domain.TriangleSolution
import com.example.domain.TriangleSolveCase
import com.example.ui.components.MinimalDropdownOption
import com.example.ui.components.MinimalDropdownSelector
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.SolverUiState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GeometrySolverContent(
    state: SolverUiState,
    angleMode: AngleMode,
    onToggleAngleMode: () -> Unit,
    onSelectGeometryMode: (GeometryMode) -> Unit,
    onSelectTriangleCase: (TriangleSolveCase) -> Unit,
    onSelectShape2D: (Shape2DType) -> Unit,
    onSelectSolid3D: (Solid3DType) -> Unit,
    onGeoParam1Changed: (String) -> Unit,
    onGeoParam2Changed: (String) -> Unit,
    onGeoParam3Changed: (String) -> Unit,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    onShareSummary: (SummaryCardSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Geometry Sub-Mode Dropdown (Triangle Solver / 2D Shapes / 3D Solids) + DEG/RAD Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val modeLabel = when (state.geometryMode) {
                    GeometryMode.TRIANGLE_SOLVER -> stringResource(R.string.geo_mode_triangle)
                    GeometryMode.SHAPES_2D -> stringResource(R.string.geo_mode_2d)
                    GeometryMode.SOLIDS_3D -> stringResource(R.string.geo_mode_3d)
                }
                val modeIcon = when (state.geometryMode) {
                    GeometryMode.TRIANGLE_SOLVER -> Icons.Outlined.ChangeHistory
                    GeometryMode.SHAPES_2D -> Icons.Outlined.CropSquare
                    GeometryMode.SOLIDS_3D -> Icons.Outlined.ViewInAr
                }
                MinimalDropdownSelector(
                    selectedLabel = modeLabel,
                    leadingIcon = modeIcon,
                    prefix = stringResource(R.string.geo_mode_prefix),
                    selectedValue = state.geometryMode,
                    options = listOf(
                        MinimalDropdownOption(GeometryMode.TRIANGLE_SOLVER, stringResource(R.string.geo_mode_triangle), Icons.Outlined.ChangeHistory),
                        MinimalDropdownOption(GeometryMode.SHAPES_2D, stringResource(R.string.geo_mode_2d), Icons.Outlined.CropSquare),
                        MinimalDropdownOption(GeometryMode.SOLIDS_3D, stringResource(R.string.geo_mode_3d), Icons.Outlined.ViewInAr)
                    ),
                    onSelect = onSelectGeometryMode,
                    testTag = "geo_mode_dropdown",
                    modifier = Modifier.weight(1f)
                )

                if (state.geometryMode == GeometryMode.TRIANGLE_SOLVER) {
                    Surface(
                        onClick = onToggleAngleMode,
                        shape = RoundedCornerShape(50),
                        color = calcColors.sciKeyContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("geo_angle_toggle")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (angleMode == AngleMode.DEG) "DEG" else "RAD",
                                style = MaterialTheme.typography.labelLarge,
                                color = calcColors.sciKeyContent
                            )
                        }
                    }
                }
            }
        }

        // Case / Shape Selector Dropdown
        item {
            when (state.geometryMode) {
                GeometryMode.TRIANGLE_SOLVER -> {
                    MinimalDropdownSelector(
                        selectedLabel = state.triangleCase.label,
                        leadingIcon = Icons.Outlined.ChangeHistory,
                        prefix = stringResource(R.string.geo_case_prefix),
                        selectedValue = state.triangleCase,
                        options = TriangleSolveCase.entries.map {
                            MinimalDropdownOption(it, it.label)
                        },
                        onSelect = onSelectTriangleCase,
                        testTag = "geo_triangle_case_dropdown",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                GeometryMode.SHAPES_2D -> {
                    MinimalDropdownSelector(
                        selectedLabel = state.shape2DType.label,
                        leadingIcon = Icons.Outlined.Category,
                        prefix = stringResource(R.string.geo_shape_prefix),
                        selectedValue = state.shape2DType,
                        options = Shape2DType.entries.map {
                            MinimalDropdownOption(it, it.label)
                        },
                        onSelect = onSelectShape2D,
                        testTag = "geo_shape_2d_dropdown",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                GeometryMode.SOLIDS_3D -> {
                    MinimalDropdownSelector(
                        selectedLabel = state.solid3DType.label,
                        leadingIcon = Icons.Outlined.ViewInAr,
                        prefix = stringResource(R.string.geo_solid_prefix),
                        selectedValue = state.solid3DType,
                        options = Solid3DType.entries.map {
                            MinimalDropdownOption(it, it.label)
                        },
                        onSelect = onSelectSolid3D,
                        testTag = "geo_solid_3d_dropdown",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Parameter Inputs Card
        item {
            val angleUnitSuffix = if (angleMode == AngleMode.DEG) "°" else "rad"
            val labels: List<String> = when (state.geometryMode) {
                GeometryMode.TRIANGLE_SOLVER -> when (state.triangleCase) {
                    TriangleSolveCase.SSS -> listOf("Side a", "Side b", "Side c")
                    TriangleSolveCase.SAS -> listOf("Side a", "Angle C ($angleUnitSuffix)", "Side b")
                    TriangleSolveCase.ASA -> listOf("Angle A ($angleUnitSuffix)", "Side c", "Angle B ($angleUnitSuffix)")
                    TriangleSolveCase.AAS -> listOf("Angle A ($angleUnitSuffix)", "Angle B ($angleUnitSuffix)", "Side a")
                }
                GeometryMode.SHAPES_2D -> when (state.shape2DType) {
                    Shape2DType.CIRCLE -> listOf("Radius (r)")
                    Shape2DType.RECTANGLE -> listOf("Width (w)", "Height (h)")
                    Shape2DType.TRAPEZOID -> listOf("Base a", "Base b", "Height (h)")
                    Shape2DType.REGULAR_POLYGON -> listOf("Sides (n ≥ 3)", "Side Length (s)")
                    Shape2DType.ELLIPSE -> listOf("Semi-major (a)", "Semi-minor (b)")
                }
                GeometryMode.SOLIDS_3D -> when (state.solid3DType) {
                    Solid3DType.SPHERE -> listOf("Radius (r)")
                    Solid3DType.CYLINDER -> listOf("Radius (r)", "Height (h)")
                    Solid3DType.CONE -> listOf("Radius (r)", "Height (h)")
                    Solid3DType.RECTANGULAR_PRISM -> listOf("Length (l)", "Width (w)", "Height (h)")
                    Solid3DType.SQUARE_PYRAMID -> listOf("Base Side (a)", "Height (h)")
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = calcColors.displayBackground,
                border = BorderStroke(1.dp, calcColors.displayBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = state.geoParam1Text,
                            onValueChange = onGeoParam1Changed,
                            label = { Text(labels[0]) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("geo_param_1")
                        )
                        if (labels.size >= 2) {
                            OutlinedTextField(
                                value = state.geoParam2Text,
                                onValueChange = onGeoParam2Changed,
                                label = { Text(labels[1]) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("geo_param_2")
                            )
                        }
                        if (labels.size >= 3) {
                            OutlinedTextField(
                                value = state.geoParam3Text,
                                onValueChange = onGeoParam3Changed,
                                label = { Text(labels[2]) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("geo_param_3")
                            )
                        }
                    }
                }
            }
        }

        // Results Section
        if (state.geometryMode == GeometryMode.TRIANGLE_SOLVER) {
            val sol = state.triangleSolution
            if (sol == null) {
                item {
                    GeometryErrorBanner(stringResource(R.string.geo_invalid_triangle))
                }
            } else {
                item {
                    TrianglePreviewCard(solution = sol)
                }
                item {
                    TriangleResultsCard(
                        solution = sol,
                        angleMode = angleMode,
                        onCopyValue = onCopyValue,
                        onSendToCalculator = onSendToCalculator,
                        onShareSummary = onShareSummary
                    )
                }
            }
        } else {
            val res = state.shapeGeometryResult
            if (res == null) {
                item {
                    GeometryErrorBanner(stringResource(R.string.geo_invalid_positive))
                }
            } else {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = calcColors.displayBackground,
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("geo_shape_result_card")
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
                                    text = res.title.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                IconButton(
                                    onClick = { onShareSummary(SummaryCardBuilders.fromShapeGeometry(res)) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("geo_shape_share_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = stringResource(R.string.share_summary_card),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            res.metrics.forEach { metric ->
                                val formatted = MathEvaluator.formatDisplayNumber(metric.value)
                                SolverRootRow(
                                    label = metric.label,
                                    valueText = formatted,
                                    numericValue = metric.value,
                                    onCopy = { onCopyValue(formatted) },
                                    onSend = { onSendToCalculator(metric.value) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrianglePreviewCard(solution: TriangleSolution) {
    val calcColors = LocalCalcColors.current
    val strokeColor = MaterialTheme.colorScheme.primary
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    val guideColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.dp, calcColors.displayBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = solution.classification,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "A + B + C = 180°",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val c = solution.sideC
                val b = solution.sideB
                val radA = Math.toRadians(solution.angleADeg)

                // Vertex A at (0,0), Vertex B at (c, 0), Vertex C at (b cos A, b sin A)
                val cx = b * cos(radA)
                val cy = b * sin(radA)

                val minX = minOf(0.0, minOf(c, cx))
                val maxX = maxOf(0.0, maxOf(c, cx))
                val minY = 0.0
                val maxY = cy.coerceAtLeast(1e-6)

                val spanX = (maxX - minX).coerceAtLeast(1e-6)
                val spanY = (maxY - minY).coerceAtLeast(1e-6)

                val pad = 18f
                val availW = (size.width - 2 * pad).coerceAtLeast(1f)
                val availH = (size.height - 2 * pad).coerceAtLeast(1f)
                val scale = minOf(availW / spanX, availH / spanY)

                val offsetX = (size.width - spanX * scale) / 2.0 - minX * scale
                val offsetY = size.height - ((size.height - spanY * scale) / 2.0)

                fun mapPt(wx: Double, wy: Double): Offset = Offset(
                    x = (offsetX + wx * scale).toFloat(),
                    y = (offsetY - wy * scale).toFloat()
                )

                val pA = mapPt(0.0, 0.0)
                val pB = mapPt(c, 0.0)
                val pC = mapPt(cx, cy)

                val path = Path().apply {
                    moveTo(pA.x, pA.y)
                    lineTo(pB.x, pB.y)
                    lineTo(pC.x, pC.y)
                    close()
                }
                drawPath(path = path, color = fillColor)
                drawPath(path = path, color = strokeColor, style = Stroke(width = 4f))

                // Draw altitude guide from C to AB line
                val foot = mapPt(cx, 0.0)
                drawLine(color = guideColor, start = pC, end = foot, strokeWidth = 2f)
                drawCircle(color = strokeColor, radius = 6f, center = pA)
                drawCircle(color = strokeColor, radius = 6f, center = pB)
                drawCircle(color = strokeColor, radius = 6f, center = pC)
            }
        }
    }
}

@Composable
private fun TriangleResultsCard(
    solution: TriangleSolution,
    angleMode: AngleMode,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (Double) -> Unit,
    onShareSummary: (SummaryCardSpec) -> Unit
) {
    val calcColors = LocalCalcColors.current
    val fmt = MathEvaluator::formatDisplayNumber
    val angleUnit = if (angleMode == AngleMode.DEG) "°" else " rad"
    val convAngle = { deg: Double -> if (angleMode == AngleMode.DEG) deg else deg * PI / 180.0 }

    val angA = convAngle(solution.angleADeg)
    val angB = convAngle(solution.angleBDeg)
    val angC = convAngle(solution.angleCDeg)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = calcColors.displayBackground,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("geo_triangle_result_card")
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
                        text = "AREA",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = fmt(solution.area),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onCopyValue(
                                "a=${fmt(solution.sideA)}, b=${fmt(solution.sideB)}, c=${fmt(solution.sideC)} | " +
                                    "A=${fmt(angA)}$angleUnit, B=${fmt(angB)}$angleUnit, C=${fmt(angC)}$angleUnit | " +
                                    "Area=${fmt(solution.area)}, Perimeter=${fmt(solution.perimeter)}"
                            )
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("geo_copy_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onShareSummary(SummaryCardBuilders.fromTriangle(solution, angleMode)) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("geo_triangle_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.share_summary_card),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SolverMetaBox("Side a", fmt(solution.sideA), Modifier.weight(1f))
                SolverMetaBox("Side b", fmt(solution.sideB), Modifier.weight(1f))
                SolverMetaBox("Side c", fmt(solution.sideC), Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SolverMetaBox("Angle A", "${fmt(angA)}$angleUnit", Modifier.weight(1f))
                SolverMetaBox("Angle B", "${fmt(angB)}$angleUnit", Modifier.weight(1f))
                SolverMetaBox("Angle C", "${fmt(angC)}$angleUnit", Modifier.weight(1f))
            }

            HorizontalDivider(color = calcColors.subtleDivider)

            SolverRootRow(
                label = "Area",
                valueText = fmt(solution.area),
                numericValue = solution.area,
                onCopy = { onCopyValue(fmt(solution.area)) },
                onSend = { onSendToCalculator(solution.area) }
            )
            SolverRootRow(
                label = "Perimeter",
                valueText = fmt(solution.perimeter),
                numericValue = solution.perimeter,
                onCopy = { onCopyValue(fmt(solution.perimeter)) },
                onSend = { onSendToCalculator(solution.perimeter) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SolverMetaBox("Inradius (r)", fmt(solution.inradius), Modifier.weight(1f))
                SolverMetaBox("Circumradius (R)", fmt(solution.circumradius), Modifier.weight(1f))
                SolverMetaBox("Height (hₐ)", fmt(solution.altitudeOnA), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun GeometryErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(14.dp)
        )
    }
}
