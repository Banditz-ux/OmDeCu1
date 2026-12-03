package com.timestampgallery.app.util

import java.text.SimpleDateFormat
import java.util.*

object TimestampHelper {
    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        return sdf.format(Date())
    }

    fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatCoordinate(value: Double, isLatitude: Boolean): String {
        val direction = if (isLatitude) {
            if (value >= 0) "LU" else "LS"
        } else {
            if (value >= 0) "BT" else "BB"
        }
        return String.format("%.6f° %s", kotlin.math.abs(value), direction)
    }

    fun formatAltitude(meters: Double): String = String.format("%.1f m", meters)
    fun formatSpeed(speed: Float): String = String.format("%.1f km/jam", speed * 3.6f)
}
