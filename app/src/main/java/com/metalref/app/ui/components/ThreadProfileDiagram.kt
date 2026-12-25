package com.metalref.app.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metalref.app.domain.thread.ThreadResult
import com.metalref.app.ui.theme.*

/**
 * Условная схема профиля резьбы: где d, d₂, d₃/D₁, P и h.
 * Не в масштабе — пропорции зуба увеличены для наглядности.
 */
@Composable
fun ThreadProfileDiagram(r: ThreadResult, modifier: Modifier = Modifier) {
    val gold = Gold
    val steel = SteelBlue
    val green = Color(0xFF2FA36B)
    val textColor = TextPrimary
    val dimColor = TextDim
    Column(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
            .background(BgDeep).border(1.dp, GoldDark, RoundedCornerShape(8.dp)).padding(8.dp)
    ) {
        Canvas(Modifier.fillMaxWidth().height(176.dp)) {
            val w = size.width
            val h = size.height
            val left = w * 0.20f
            val right = w * 0.94f
            val yMajor = h * 0.27f
            val yPitch = h * 0.49f
            val yMinor = h * 0.71f
            val stroke = 2.2.dp.toPx()
            val thin = 1.2.dp.toPx()
            val labelPaint = Paint().apply {
                isAntiAlias = true
                textSize = 11.sp.toPx()
                typeface = Typeface.DEFAULT_BOLD
            }

            // Профиль наружной резьбы (3 шага)
            val profileW = right - left
            val pitchPx = profileW / 3f
            val path = Path()
            path.moveTo(left, yMinor)
            for (k in 0..2) {
                val x0 = left + k * pitchPx
                path.lineTo(x0 + pitchPx * 0.18f, yMinor)
                path.lineTo(x0 + pitchPx * 0.34f, yMajor)
                path.lineTo(x0 + pitchPx * 0.56f, yMajor)
                path.lineTo(x0 + pitchPx * 0.72f, yMinor)
                path.lineTo(x0 + pitchPx * 0.90f, yMinor)
            }
            path.lineTo(right, yMinor)
            drawPath(path, color = gold, style = Stroke(width = stroke))

            // Линии диаметров
            drawLine(gold, Offset(left, yMajor), Offset(right, yMajor), strokeWidth = thin)
            drawLine(steel, Offset(left, yPitch), Offset(right, yPitch), strokeWidth = thin,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx())))
            drawLine(green, Offset(left, yMinor), Offset(right, yMinor), strokeWidth = thin)

            // Стрелки-размеры слева: h (рабочая высота профиля)
            val xDim = w * 0.10f
            drawLine(gold, Offset(xDim, yMajor), Offset(xDim, yMinor), strokeWidth = thin)
            drawLine(gold, Offset(xDim - 5.dp.toPx(), yMajor + 5.dp.toPx()), Offset(xDim, yMajor), strokeWidth = thin)
            drawLine(gold, Offset(xDim + 5.dp.toPx(), yMajor + 5.dp.toPx()), Offset(xDim, yMajor), strokeWidth = thin)
            drawLine(gold, Offset(xDim - 5.dp.toPx(), yMinor - 5.dp.toPx()), Offset(xDim, yMinor), strokeWidth = thin)
            drawLine(gold, Offset(xDim + 5.dp.toPx(), yMinor - 5.dp.toPx()), Offset(xDim, yMinor), strokeWidth = thin)
            drawLine(gold, Offset(xDim, yMajor), Offset(left, yMajor), strokeWidth = thin)
            drawLine(gold, Offset(xDim, yMinor), Offset(left, yMinor), strokeWidth = thin)

            // Шаг P: горизонтальная размерная линия над вершинами
            val yP = h * 0.10f
            val xa = left + pitchPx * 0.45f
            val xb = left + pitchPx * 1.45f
            drawLine(gold, Offset(xa, yP), Offset(xb, yP), strokeWidth = thin)
            drawLine(gold, Offset(xa, yP), Offset(xa, yMajor - 4.dp.toPx()), strokeWidth = thin)
            drawLine(gold, Offset(xb, yP), Offset(xb, yMajor - 4.dp.toPx()), strokeWidth = thin)
            drawLine(gold, Offset(xa + 5.dp.toPx(), yP - 4.dp.toPx()), Offset(xa, yP), strokeWidth = thin)
            drawLine(gold, Offset(xa + 5.dp.toPx(), yP + 4.dp.toPx()), Offset(xa, yP), strokeWidth = thin)
            drawLine(gold, Offset(xb - 5.dp.toPx(), yP - 4.dp.toPx()), Offset(xb, yP), strokeWidth = thin)
            drawLine(gold, Offset(xb - 5.dp.toPx(), yP + 4.dp.toPx()), Offset(xb, yP), strokeWidth = thin)

            // Подписи
            labelPaint.color = android.graphics.Color.WHITE
            labelPaint.color = textColor.copy(alpha = 0.0f).let { android.graphics.Color.TRANSPARENT }
            fun label(text: String, x: Float, y: Float, c: Color) {
                labelPaint.color = android.graphics.Color.argb(
                    (c.alpha * 255).toInt(), (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt()
                )
                drawContext.canvas.nativeCanvas.drawText(text, x, y, labelPaint)
            }
            label("P — шаг", xb + 8.dp.toPx(), yP + 4.dp.toPx(), gold)
            label("d — наружный", right - 92.dp.toPx(), yMajor - 6.dp.toPx(), gold)
            label("d₂ — средний", right - 92.dp.toPx(), yPitch - 6.dp.toPx(), steel)
            label("d₃ / D₁ — внутренний", right - 150.dp.toPx(), yMinor + 14.dp.toPx(), green)
            label("h", xDim - 16.dp.toPx(), (yMajor + yMinor) / 2f + 4.dp.toPx(), gold)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "d = ${fmt(r.d_nom)} · d₂ = ${fmt(r.d2_bolt)} · d₃ = ${fmt(r.d3_bolt)} · D₁ = ${fmt(r.D1_nut)} · " +
                "P = ${fmt(r.pitch)} · H = ${fmt(r.profileH)} · h = ${fmt(r.profileh)} мм",
            color = TextPrimary, fontSize = 11.sp, lineHeight = 15.sp
        )
        Text(
            "Схема условная (не в масштабе): d — наружный диаметр болта (D — гайки), d₂ — средний, d₃/D₁ — внутренний; " +
                "P — шаг резьбы, H — высота исходного треугольника, h — рабочая высота профиля.",
            color = dimColor, fontSize = 10.sp, lineHeight = 14.sp
        )
    }
}

private fun fmt(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString()
    else java.math.BigDecimal.valueOf(v).stripTrailingZeros().toPlainString()
