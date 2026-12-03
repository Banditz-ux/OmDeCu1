package com.timestampgallery.app.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.timestampgallery.app.R
import com.timestampgallery.app.model.StampData
import kotlin.math.*

class MapCompassView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var bearing: Float = 0f
        set(value) { field = value; invalidate() }

    var stampData: StampData = StampData()
        set(value) { field = value; invalidate() }

    private val compassPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arrowPaint
   = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // Gambar Kompas
        val compassSize = stampData.compassSize
        val centerX = width / 2f
        val centerY = height / 2f
        val radius = compassSize / 2f - 4f

        compassPaint.style = Paint.Style.STROKE
        compassPaint.strokeWidth = 3f
        compassPaint.alpha = stampData.compassOpacity
        canvas.drawCircle(centerX, centerY, radius, compassPaint)

        // Putar sesuai arah
        canvas.save()
        canvas.rotate(bearing, centerX, centerY)

        // Panah Utara
        arrowPaint.style = Paint.Style.FILL
        arrowPaint.color = Color.RED
        arrowPaint.alpha = stampData.compassOpacity
        canvas.drawPath(
            Path().apply {
                moveTo(centerX, centerY - radius)
                lineTo(centerX - 6f, centerY - radius + 14f)
                lineTo(centerX + 6f, centerY - radius + 14f)
                close()
            }, arrowPaint
        )

        // Panah Selatan
        arrowPaint.color = Color.GRAY
        canvas.drawPath(
            Path().apply {
                moveTo(centerX, centerY + radius)
                lineTo(centerX - 6f, centerY + radius - 14f)
                lineTo(centerX + 6f, centerY + radius - 14f)
                close()
            }, arrowPaint
        )
        canvas.restore()

        // Huruf arah
        textPaint.textSize = compassSize / 5f
        textPaint.alpha = stampData.compassOpacity
        canvas.drawText("U", centerX, centerY - radius + 18f, textPaint)
        canvas.drawText("S", centerX, centerY + radius - 6f, textPaint)
        canvas.drawText("B", centerX - radius + 10f, centerY + 6f, textPaint)
        canvas.drawText("T", centerX + radius - 10f, centerY + 6f, textPaint)
    }
}

