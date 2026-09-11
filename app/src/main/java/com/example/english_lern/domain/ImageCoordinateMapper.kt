package com.example.english_lern.domain

data class NormalizedRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    fun padded(horizontal: Float, vertical: Float): NormalizedRect {
        return NormalizedRect(
            left = (left - horizontal).coerceAtLeast(0f),
            top = (top - vertical).coerceAtLeast(0f),
            right = (right + horizontal).coerceAtMost(1f),
            bottom = (bottom + vertical).coerceAtMost(1f),
        )
    }
}

data class ViewRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    fun contains(x: Float, y: Float): Boolean {
        return x in left..right && y in top..bottom
    }

    fun area(): Float = width * height

    fun inflateToMinSize(minSize: Float): ViewRect {
        val extraW = ((minSize - width) / 2f).coerceAtLeast(0f)
        val extraH = ((minSize - height) / 2f).coerceAtLeast(0f)
        return ViewRect(
            left = left - extraW,
            top = top - extraH,
            right = right + extraW,
            bottom = bottom + extraH,
        )
    }
}

/**
 * Перевод координат OCR (после поворота кадра) в пиксели PreviewView
 * при ScaleType.FILL_CENTER.
 */
object ImageCoordinateMapper {
    fun fromBoundingBox(
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        imageWidth: Int,
        imageHeight: Int,
    ): NormalizedRect {
        if (imageWidth <= 0 || imageHeight <= 0) {
            return NormalizedRect(0f, 0f, 0f, 0f)
        }
        val width = imageWidth.toFloat()
        val height = imageHeight.toFloat()
        return NormalizedRect(
            left = (left.toFloat() / width).coerceIn(0f, 1f),
            top = (top.toFloat() / height).coerceIn(0f, 1f),
            right = (right.toFloat() / width).coerceIn(0f, 1f),
            bottom = (bottom.toFloat() / height).coerceIn(0f, 1f),
        )
    }

    fun toViewRect(
        rect: NormalizedRect,
        imageAspect: Float,
        viewWidth: Float,
        viewHeight: Float,
    ): ViewRect {
        if (viewWidth <= 0f || viewHeight <= 0f || imageAspect <= 0f) {
            return ViewRect(0f, 0f, 0f, 0f)
        }
        val viewAspect = viewWidth / viewHeight
        val contentWidth: Float
        val contentHeight: Float
        val offsetX: Float
        val offsetY: Float
        if (imageAspect > viewAspect) {
            contentHeight = viewHeight
            contentWidth = viewHeight * imageAspect
            offsetX = (viewWidth - contentWidth) / 2f
            offsetY = 0f
        } else {
            contentWidth = viewWidth
            contentHeight = viewWidth / imageAspect
            offsetX = 0f
            offsetY = (viewHeight - contentHeight) / 2f
        }
        return ViewRect(
            left = rect.left * contentWidth + offsetX,
            top = rect.top * contentHeight + offsetY,
            right = rect.right * contentWidth + offsetX,
            bottom = rect.bottom * contentHeight + offsetY,
        )
    }

    /**
     * Переводит рамку видоискателя (0..1 от PreviewView, FILL_CENTER)
     * в нормализованные координаты снимка ImageCapture.
     */
    fun viewfinderToImageRect(
        viewfinder: NormalizedRect,
        imageWidth: Int,
        imageHeight: Int,
        viewWidth: Float,
        viewHeight: Float,
    ): NormalizedRect {
        if (imageWidth <= 0 || imageHeight <= 0 || viewWidth <= 0f || viewHeight <= 0f) {
            return viewfinder
        }
        val imageAspect = imageWidth.toFloat() / imageHeight.toFloat()
        val viewAspect = viewWidth / viewHeight
        val contentWidth: Float
        val contentHeight: Float
        val offsetX: Float
        val offsetY: Float
        if (imageAspect > viewAspect) {
            contentHeight = viewHeight
            contentWidth = viewHeight * imageAspect
            offsetX = (viewWidth - contentWidth) / 2f
            offsetY = 0f
        } else {
            contentWidth = viewWidth
            contentHeight = viewWidth / imageAspect
            offsetX = 0f
            offsetY = (viewHeight - contentHeight) / 2f
        }
        fun toImageX(viewX: Float): Float {
            return ((viewX - offsetX) / contentWidth).coerceIn(0f, 1f)
        }
        fun toImageY(viewY: Float): Float {
            return ((viewY - offsetY) / contentHeight).coerceIn(0f, 1f)
        }
        return NormalizedRect(
            left = toImageX(viewfinder.left * viewWidth),
            top = toImageY(viewfinder.top * viewHeight),
            right = toImageX(viewfinder.right * viewWidth),
            bottom = toImageY(viewfinder.bottom * viewHeight),
        )
    }

    fun hitTest(x: Float, y: Float, boxes: List<Pair<ViewRect, Int>>): Int? {
        return boxes
            .filter { (rect, _) -> rect.contains(x, y) }
            .minByOrNull { (rect, _) -> rect.area() }
            ?.second
    }
}
