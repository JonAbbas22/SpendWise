package com.example.expensetracker.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.expensetracker.models.CategoryBreakdown
import com.example.expensetracker.models.ChartPoint
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.utils.CurrencyFormatter
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max

@Composable
fun MonthlyExpenseBarChart(
    points: List<ChartPoint>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    var selectedIndex by remember(points) { mutableIntStateOf(-1) }

    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing))
    }

    if (points.isEmpty() || points.all { it.expense == 0.0 }) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No expense activity recorded yet",
                style = MaterialTheme.typography.bodyMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
        }
        return
    }

    val maxExpense = max(1.0, points.maxOf { it.expense })
    val activeIdx = if (selectedIndex in points.indices) selectedIndex else points.indices.maxByOrNull { points[it].expense } ?: 0
    val selectedPoint = points.getOrNull(activeIdx)

    Column(modifier = modifier.fillMaxWidth()) {
        if (selectedPoint != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Selected: ${selectedPoint.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SpendWiseTheme.colors.textSecondary
                )
                Text(
                    text = CurrencyFormatter.format(selectedPoint.expense, currencySymbol),
                    style = MaterialTheme.typography.labelLarge,
                    color = SpendWiseTheme.colors.accentText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        val gridColor = SpendWiseTheme.colors.outlineSubtle.copy(alpha = 0.45f)
        val barInactiveColor = SpendWiseTheme.colors.cardElevated

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        val slotWidth = size.width / points.size.toFloat()
                        val idx = (offset.x / slotWidth).toInt().coerceIn(0, points.lastIndex)
                        selectedIndex = idx
                    }
                }
        ) {
            val chartHeight = size.height - 8.dp.toPx()
            val slotWidth = size.width / points.size
            val barWidth = (slotWidth * 0.52f).coerceAtMost(28.dp.toPx())

            // Subtle horizontal guide lines
            for (i in 0..2) {
                val y = chartHeight * (i / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            points.forEachIndexed { index, point ->
                val ratio = (point.expense / maxExpense).toFloat().coerceIn(0f, 1f)
                val barHeight = (chartHeight * ratio * progress.value).coerceAtLeast(
                    if (point.expense > 0) 6.dp.toPx() else 0f
                )
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                val top = chartHeight - barHeight
                val isSelected = index == activeIdx

                // Track background
                drawRoundRect(
                    color = barInactiveColor.copy(alpha = 0.4f),
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, chartHeight),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )

                if (barHeight > 0f) {
                    drawRoundRect(
                        color = if (isSelected) NeonLime else NeonLime.copy(alpha = 0.45f),
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { idx, point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == activeIdx) SpendWiseTheme.colors.accentText else SpendWiseTheme.colors.textSecondary,
                    fontWeight = if (idx == activeIdx) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

@Composable
fun IncomeExpenseComparisonChart(
    points: List<ChartPoint>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    var selectedIndex by remember(points) { mutableIntStateOf(-1) }

    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 750, easing = FastOutSlowInEasing))
    }

    if (points.isEmpty() || points.all { it.income == 0.0 && it.expense == 0.0 }) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(170.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Add income or expense entries to compare cash flow",
                style = MaterialTheme.typography.bodyMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
        }
        return
    }

    val maxVal = max(1.0, points.maxOf { max(it.income, it.expense) })
    val incomeColor = SpendWiseTheme.colors.income
    val expenseColor = SpendWiseTheme.colors.expense
    val gridColor = SpendWiseTheme.colors.outlineSubtle.copy(alpha = 0.4f)
    val selected = points.getOrNull(selectedIndex)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendDot(color = incomeColor, label = "Income")
                LegendDot(color = expenseColor, label = "Expenses")
            }
            if (selected != null) {
                Text(
                    text = "${selected.label}: +${CurrencyFormatter.formatCompact(selected.income, currencySymbol)} / -${CurrencyFormatter.formatCompact(selected.expense, currencySymbol)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SpendWiseTheme.colors.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        val slot = size.width / points.size.toFloat()
                        selectedIndex = (offset.x / slot).toInt().coerceIn(0, points.lastIndex)
                    }
                }
        ) {
            val h = size.height - 6.dp.toPx()
            val slotWidth = size.width / points.size
            val barWidth = (slotWidth * 0.28f).coerceAtMost(18.dp.toPx())
            val gap = 4.dp.toPx()

            for (i in 0..3) {
                val y = h * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            points.forEachIndexed { idx, pt ->
                val centerX = idx * slotWidth + slotWidth / 2f
                val incH = (h * (pt.income / maxVal).toFloat() * progress.value).coerceAtLeast(
                    if (pt.income > 0) 4.dp.toPx() else 0f
                )
                val expH = (h * (pt.expense / maxVal).toFloat() * progress.value).coerceAtLeast(
                    if (pt.expense > 0) 4.dp.toPx() else 0f
                )
                val alpha = if (selectedIndex == -1 || selectedIndex == idx) 1f else 0.45f

                if (incH > 0f) {
                    drawRoundRect(
                        color = incomeColor.copy(alpha = alpha),
                        topLeft = Offset(centerX - barWidth - gap / 2f, h - incH),
                        size = Size(barWidth, incH),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
                if (expH > 0f) {
                    drawRoundRect(
                        color = expenseColor.copy(alpha = alpha),
                        topLeft = Offset(centerX + gap / 2f, h - expH),
                        size = Size(barWidth, expH),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { idx, point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == selectedIndex) SpendWiseTheme.colors.accentText else SpendWiseTheme.colors.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SpendingTrendLineChart(
    points: List<ChartPoint>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    var selectedIndex by remember(points) { mutableIntStateOf(-1) }

    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 800, easing = FastOutSlowInEasing))
    }

    if (points.size < 2 || points.all { it.expense == 0.0 }) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Not enough expense data to plot trend",
                style = MaterialTheme.typography.bodyMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
        }
        return
    }

    val maxExpense = max(1.0, points.maxOf { it.expense })
    val activeIndex = if (selectedIndex in points.indices) selectedIndex else points.lastIndex
    val activePoint = points[activeIndex]
    val gridColor = SpendWiseTheme.colors.outlineSubtle.copy(alpha = 0.4f)
    val dotCenter = SpendWiseTheme.colors.card

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = activePoint.label,
                style = MaterialTheme.typography.labelMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
            Text(
                text = CurrencyFormatter.format(activePoint.expense, currencySymbol),
                style = MaterialTheme.typography.titleSmall,
                color = SpendWiseTheme.colors.accentText,
                fontWeight = FontWeight.Bold
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                        selectedIndex = ((offset.x + stepX / 2f) / stepX).toInt().coerceIn(0, points.lastIndex)
                    }
                }
        ) {
            val topPad = 12.dp.toPx()
            val bottomPad = 10.dp.toPx()
            val chartH = size.height - topPad - bottomPad
            val stepX = size.width / (points.size - 1).coerceAtLeast(1)

            for (i in 0..2) {
                val y = topPad + chartH * (i / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = idx * stepX
                val ratio = (pt.expense / maxExpense).toFloat() * progress.value
                val y = topPad + chartH * (1f - ratio)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 0 until coords.lastIndex) {
                    val p0 = coords[i]
                    val p1 = coords[i + 1]
                    val cx = (p0.x + p1.x) / 2f
                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, topPad + chartH)
                lineTo(coords.first().x, topPad + chartH)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(NeonLime.copy(alpha = 0.32f), Color.Transparent),
                    startY = topPad,
                    endY = topPad + chartH
                )
            )

            drawPath(
                path = linePath,
                color = NeonLime,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            coords.forEachIndexed { idx, point ->
                val isSelected = idx == activeIndex
                drawCircle(
                    color = NeonLime,
                    radius = if (isSelected) 6.dp.toPx() else 3.5.dp.toPx(),
                    center = point
                )
                if (isSelected) {
                    drawCircle(
                        color = dotCenter,
                        radius = 3.dp.toPx(),
                        center = point
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { idx, pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == activeIndex) SpendWiseTheme.colors.accentText else SpendWiseTheme.colors.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CategoryDonutChart(
    breakdowns: List<CategoryBreakdown>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    var selectedIdx by remember(breakdowns) { mutableIntStateOf(0) }

    LaunchedEffect(breakdowns) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 800, easing = FastOutSlowInEasing))
    }

    if (breakdowns.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No categorized expenses for this period",
                style = MaterialTheme.typography.bodyMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
        }
        return
    }

    val totalAmount = breakdowns.sumOf { it.amount }
    val selected = breakdowns.getOrNull(selectedIdx) ?: breakdowns.first()

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(164.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .pointerInput(breakdowns) {
                        detectTapGestures { tap ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = tap.x - cx
                            val dy = tap.y - cy
                            val dist = hypot(dx, dy)
                            if (dist > size.width * 0.18f) {
                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                if (angle < 0f) angle += 360f
                                var acc = 0f
                                breakdowns.forEachIndexed { index, item ->
                                    val sweep = (item.percentage / 100f) * 360f
                                    if (angle in acc..(acc + sweep)) {
                                        selectedIdx = index
                                        return@detectTapGestures
                                    }
                                    acc += sweep
                                }
                            }
                        }
                    }
            ) {
                val strokeWidth = 22.dp.toPx()
                var startAngle = -90f
                val gapDegrees = if (breakdowns.size > 1) 2.5f else 0f

                breakdowns.forEachIndexed { idx, item ->
                    val rawSweep = ((item.percentage / 100f) * 360f) * progress.value
                    val sweep = (rawSweep - gapDegrees).coerceAtLeast(1f)
                    val isSelected = idx == selectedIdx
                    drawArc(
                        color = Color(item.colorHex),
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(
                            width = if (isSelected) strokeWidth + 4.dp.toPx() else strokeWidth,
                            cap = StrokeCap.Butt
                        )
                    )
                    startAngle += rawSweep
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = selected.categoryName,
                    style = MaterialTheme.typography.labelSmall,
                    color = SpendWiseTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = CurrencyFormatter.formatCompact(selected.amount, currencySymbol),
                    style = MaterialTheme.typography.titleMedium,
                    color = SpendWiseTheme.colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${selected.percentage.toInt()}% of ${CurrencyFormatter.formatCompact(totalAmount, currencySymbol)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SpendWiseTheme.colors.accentText
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            breakdowns.take(5).forEachIndexed { idx, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (idx == selectedIdx) SpendWiseTheme.colors.cardElevated else Color.Transparent
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(item.colorHex))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.categoryName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpendWiseTheme.colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${item.percentage.toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = SpendWiseTheme.colors.textSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SpendWiseTheme.colors.textSecondary
        )
    }
}
