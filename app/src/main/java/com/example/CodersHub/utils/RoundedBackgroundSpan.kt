package com.example.CodersHub.utils

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.style.LineBackgroundSpan

class RoundedBackgroundSpan (
    private val backgroundColor: Int,
    private val borderColor: Int = Color.TRANSPARENT,
    private val cornerRadius: Float = 8f,
    private val padding: Float = 8f
) : LineBackgroundSpan {
    override fun drawBackground(
        canvas: Canvas,
        paint: Paint,
        left: Int,
        right: Int,
        top: Int,
        baseline: Int,
        bottom: Int,
        text: CharSequence,
        start: Int,
        end: Int,
        lineNumber: Int
    ) {
        val textWidth = paint.measureText(text, start, end)
        val rect = RectF(
            left - padding,
            top.toFloat(),
            left + textWidth + padding * 2,
            bottom.toFloat()
        )

        val originalColor = paint.color
        val originalStyle = paint.style

        paint.color = backgroundColor
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)

        if (borderColor != Color.TRANSPARENT){
            paint.color = borderColor
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)
        }

        paint.color = originalColor
        paint.style = originalStyle
    }
}