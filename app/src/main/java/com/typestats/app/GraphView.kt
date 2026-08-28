package com.typestats.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.TypedValue
import android.view.View

/**
 * График, похожий на верхнюю часть оригинала: жёлтый фон, красная линия среднего уровня,
 * пунктирные горизонтальные направляющие, кривая скорости по времени.
 */
class GraphView(context: Context) : View(context) {

    private var dataPoints: List<Float> = emptyList()

    private val bgPaint = Paint().apply { color = Color.parseColor("#FFFDD0") }
    private val axisPaint = Paint().apply { color = Color.parseColor("#F5C400"); strokeWidth = dp(6f) }
    private val gridPaint = Paint().apply {
        color = Color.parseColor("#B8BC7A")
        strokeWidth = 1f
        pathEffect = android.graphics.DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    private val zeroLinePaint = Paint().apply { color = Color.BLACK; strokeWidth = dp(2f) }
    private val redLinePaint = Paint().apply { color = Color.parseColor("#B33A3A"); strokeWidth = dp(2f) }
    private val curvePaint = Paint().apply {
        color = Color.parseColor("#2255AA")
        strokeWidth = dp(2.5f)
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    private val labelPaint = Paint().apply {
        color = Color.parseColor("#B33A3A")
        textSize = dp(11f)
        isAntiAlias = true
    }

    fun setData(points: List<Float>) {
        dataPoints = points
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val axisWidth = dp(46f)

        canvas.drawRect(axisWidth, 0f, w, h, bgPaint)
        canvas.drawRect(0f, 0f, axisWidth, h, axisPaint)

        // Горизонтальные направляющие + подписи значений слева (условная шкала 0..max)
        val maxVal = (dataPoints.maxOrNull() ?: 100f).coerceAtLeast(100f)
        val lines = 8
        for (i in 0..lines) {
            val y = h - (h / lines) * i
            canvas.drawLine(axisWidth, y, w, y, gridPaint)
            val value = (maxVal / lines) * i
            canvas.drawText(value.toInt().toString(), dp(4f), y + dp(4f), labelPaint)
        }

        // Нулевая линия (жирная чёрная снизу графика)
        canvas.drawLine(axisWidth, h - dp(2f), w, h - dp(2f), zeroLinePaint)

        // Красная контрольная линия на уровне ~25% высоты (аналог красной линии в оригинале)
        val redY = h - h * 0.25f
        canvas.drawLine(axisWidth, redY, w, redY, redLinePaint)

        // Кривая данных
        if (dataPoints.size > 1) {
            val stepX = (w - axisWidth) / (dataPoints.size - 1).coerceAtLeast(1)
            val path = android.graphics.Path()
            dataPoints.forEachIndexed { index, value ->
                val x = axisWidth + stepX * index
                val y = h - (value / maxVal) * h
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            canvas.drawPath(path, curvePaint)
        }
    }

    private fun dp(value: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics
        )
    }
}
