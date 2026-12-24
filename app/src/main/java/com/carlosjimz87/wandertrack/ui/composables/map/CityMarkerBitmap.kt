package com.carlosjimz87.wandertrack.ui.composables.map

import kotlin.math.ceil
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.carlosjimz87.wandertrack.core.designsystem.theme.AtlasColors

/** Atlas roles for the city chip: warm paper, Ember dot ringed in paper, hairline outline, no shadow. */
internal data class CityLabelColors(
    val ink: Color,
    val paper: Color,
    val dot: Color,
    val outline: Color,
)

internal fun AtlasColors.cityLabelColors() = CityLabelColors(
    ink = textPrimary,
    paper = canvas,
    dot = travelVisited,
    outline = textPrimary.copy(alpha = 0.10f),
)

/** Same dot and always-visible label for Google Maps and the deterministic offline renderer. */
internal fun cityMarkerBitmap(
    name: String,
    density: Float,
    fontScale: Float,
    colors: CityLabelColors,
): Bitmap {
    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colors.ink.toArgb()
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
        val radius = 2f * density
        val stroke = 0.75f * density
        val inset = stroke / 2f
        paint.color = colors.paper.toArgb()
        canvas.drawRoundRect(labelX - density, 0f, width, height, radius, radius, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.color = colors.outline.toArgb()
        canvas.drawRoundRect(labelX - density + inset, inset, width - inset, height - inset, radius, radius, paint)
        paint.style = Paint.Style.FILL
        // The paper ring keeps the Ember dot legible over Ember-filled visited countries.
        paint.color = colors.paper.toArgb()
        canvas.drawCircle(dotX, height / 2f, 4.5f * density, paint)
        paint.color = colors.dot.toArgb()
        canvas.drawCircle(dotX, height / 2f, 3f * density, paint)
        canvas.drawText(name, labelX, height / 2f - (text.fontMetrics.ascent + text.fontMetrics.descent) / 2f, text)
    }
}
