package com.example.english_lern.ocr

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.example.english_lern.domain.NormalizedRect

object BitmapCrop {
    fun crop(source: Bitmap, rect: NormalizedRect): Bitmap {
        val maxLeft = (source.width - 1).coerceAtLeast(0)
        val maxTop = (source.height - 1).coerceAtLeast(0)
        val left = (rect.left * source.width).toInt().coerceIn(0, maxLeft)
        val top = (rect.top * source.height).toInt().coerceIn(0, maxTop)
        val right = (rect.right * source.width).toInt().coerceIn(left + 1, source.width)
        val bottom = (rect.bottom * source.height).toInt().coerceIn(top + 1, source.height)
        return Bitmap.createBitmap(
            source,
            left,
            top,
            (right - left).coerceAtLeast(1),
            (bottom - top).coerceAtLeast(1),
        )
    }

    /**
     * Готовит кроп для OCR: ч/б и контраст, без сильного апскейла.
     * Сильное увеличение мыльного превью как раз порождает «soup» → «dnop».
     */
    fun prepareForOcr(source: Bitmap): Bitmap {
        if (source.height >= 80 && source.width >= 120) {
            return source
        }
        val contrasted = contrastGrayscale(source)
        if (contrasted.height >= 48 && contrasted.width >= 80) {
            return contrasted
        }
        return Bitmap.createScaledBitmap(
            contrasted,
            (contrasted.width * 2).coerceAtLeast(1),
            (contrasted.height * 2).coerceAtLeast(1),
            true,
        )
    }

    private fun contrastGrayscale(source: Bitmap): Bitmap {
        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val contrast = 1.4f
        val translate = (-0.5f * contrast + 0.5f) * 255f
        val matrix = ColorMatrix().apply {
            setSaturation(0f)
            postConcat(
                ColorMatrix(
                    floatArrayOf(
                        contrast, 0f, 0f, 0f, translate,
                        0f, contrast, 0f, 0f, translate,
                        0f, 0f, contrast, 0f, translate,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(matrix)
        }
        Canvas(output).drawBitmap(source, 0f, 0f, paint)
        return output
    }
}
