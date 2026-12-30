package com.example.expensetracker.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.expensetracker.theme.DarkBackground
import com.example.expensetracker.theme.DarkCard
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.NeonLimeDark

@Composable
fun SpendWiseLogo(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(
                    colors = listOf(DarkCard, Color(0xFF171C10))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
            val w = this.size.width
            val h = this.size.height

            // Outer wallet / rounded badge frame
            drawRoundRect(
                brush = Brush.linearGradient(listOf(NeonLime, NeonLimeDark)),
                topLeft = Offset(w * 0.06f, h * 0.14f),
                size = Size(w * 0.88f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                style = Stroke(width = w * 0.08f)
            )

            // Upward smart-finance pulse line inside
            val path = Path().apply {
                moveTo(w * 0.22f, h * 0.60f)
                lineTo(w * 0.40f, h * 0.42f)
                lineTo(w * 0.56f, h * 0.54f)
                lineTo(w * 0.78f, h * 0.30f)
            }
            drawPath(
                path = path,
                color = NeonLime,
                style = Stroke(
                    width = w * 0.085f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Glowing accent dot at peak
            drawCircle(
                color = DarkBackground,
                radius = w * 0.09f,
                center = Offset(w * 0.78f, h * 0.30f)
            )
            drawCircle(
                color = NeonLime,
                radius = w * 0.06f,
                center = Offset(w * 0.78f, h * 0.30f)
            )
        }
    }
}
