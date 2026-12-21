package com.carlosjimz87.wandertrack.ui.composables.map

import kotlin.math.ceil
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/** Same dot and always-visible label for Google Maps and the deterministic offline renderer. */
internal fun cityMarkerBitmap(
    name: String,
    density: Float,
    fontScale: Float,
    ink: Color,
    paper: Color,
): Bitmap {
    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink.toArgb()
        textSize = 11f * density * fontScale
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    }
    val dotX = 5f * density
    val height = maxOf(14f * density, text.fontMetrics.bottom - text.fontMetrics.top + 4f * density)
    val labelX = 12f * density
    val width = labelX + text.measureText(name) + 3f * density
    return Bitmap.createBitmap(ceil(width).toInt().coerceAtLeast(1), ceil(height).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888).also { bitmap ->
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = paper.toArgb()
        canvas.drawRoundRect(labelX - density, 0f, width, height, 2f * density, 2f * density, paint)
        paint.color = Color.White.toArgb()
        canvas.drawCircle(dotX, height / 2f, 4.5f * density, paint)
        paint.color = ink.toArgb()
        canvas.drawCircle(dotX, height / 2f, 3f * density, paint)
        canvas.drawText(name, labelX, height / 2f - (text.fontMetrics.ascent + text.fontMetrics.descent) / 2f, text)
    }
}
