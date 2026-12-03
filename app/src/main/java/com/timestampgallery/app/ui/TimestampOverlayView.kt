package com.timestampgallery.app.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.timestampgallery.app.model.StampData
import kotlin.math.min

class TimestampOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var stampData: StampData = StampData()
        set(value) { field = value; invalidate() }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        shadowLayer = 2f, 0f, 0f, Color.BLACK
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawTimestampText(canvas)
    }

    private fun drawTimestampText(canvas: Canvas) {
        textPaint.textSize = stampData.textSize
        textPaint.alpha = stampData.textOpacity

        val lines = listOf(
            stampData.fullName,
            "${stampData.date}  ${stampData.time}",
            "📍 ${stampData.locationName}",
            "🌐 ${stampData.latitude}, ${stampData.longitude}",
            "⛰️ ${stampData.altitude} m  🚀 ${stampData.speed} km/jam"
        ).filter { it.isNotEmpty() }

        val lineHeight = textPaint.fontMetrics.descent - textPaint.fontMetrics.ascent
        val totalHeight = lines.size * lineHeight
        val padding = 16f

        val x = when (stampData.textPosition) {
            StampData.Position.TOP_LEFT, StampData.Position.BOTTOM_LEFT -> padding
            StampData.Position.TOP_CENTER, StampData.Position.BOTTOM_CENTER -> width/2f - getMaxWidth(lines)/2
            StampData.Position.TOP_RIGHT, StampData.Position.BOTTOM_RIGHT -> width - getMaxWidth(lines) - padding
        }

        var y = when (stampData.textPosition) {
            StampData.Position.TOP_LEFT, StampData.Position.TOP_CENTER, StampData.Position.TOP_RIGHT -> padding + lineHeight
            StampData.Position.BOTTOM_LEFT, StampData.Position.BOTTOM_CENTER, StampData.Position.BOTTOM_RIGHT -> height - totalHeight - padding
        }

        lines.forEach { line ->
            canvas.drawText(line, x, y, textPaint)
            y += lineHeight
        }
    }

    private fun getMaxWidth(lines: List<String>): Float {
        var max = 0f
        lines.forEach { max = maxOf(max, textPaint.measureText(it)) }
        return max
    }
}
