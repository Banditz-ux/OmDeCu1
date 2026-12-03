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
  
