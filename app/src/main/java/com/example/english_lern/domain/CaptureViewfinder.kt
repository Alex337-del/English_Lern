package com.example.english_lern.domain

object CaptureViewfinder {
    const val LEFT = 0.08f
    const val TOP = 0.22f
    const val RIGHT = 0.92f
    const val BOTTOM = 0.50f

    val RECT = NormalizedRect(LEFT, TOP, RIGHT, BOTTOM)
    val CENTER_X = (LEFT + RIGHT) / 2f
    val CENTER_Y = (TOP + BOTTOM) / 2f

    /** Запас вокруг рамки, чтобы OCR не срезал края букв. */
    val OCR_RECT = RECT.padded(horizontal = 0.03f, vertical = 0.05f)
}

data class OcrBlockCandidate(
    val text: String,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
    val area: Int get() = width.coerceAtLeast(0) * height.coerceAtLeast(0)
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
    val charCount: Int get() = text.trim().length
}

data class OcrElementCandidate(
    val rawText: String,
    val studyWord: String?,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
    val area: Int get() = width.coerceAtLeast(0) * height.coerceAtLeast(0)
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
}

data class FocusedOcr(
    val text: String,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
    val elements: List<OcrElementCandidate>,
)

object OcrTextFilter {
    fun pickPrimaryBlock(
        blocks: List<OcrBlockCandidate>,
        imageWidth: Int,
        imageHeight: Int,
    ): OcrBlockCandidate? {
        if (blocks.isEmpty() || imageWidth <= 0 || imageHeight <= 0) return null
        val minHeight = imageHeight * 0.08f
        val candidates = blocks.filter { block ->
            block.charCount > 0 && (block.height >= minHeight || block.charCount >= 3)
        }.ifEmpty { blocks.filter { it.charCount > 0 } }
        if (candidates.isEmpty()) return null
        val cx = imageWidth / 2f
        val cy = imageHeight / 2f
        return candidates.maxByOrNull { block ->
            score(
                area = block.area.toFloat(),
                charCount = block.charCount,
                centerX = block.centerX,
                centerY = block.centerY,
                imageWidth = imageWidth,
                imageHeight = imageHeight,
                cx = cx,
                cy = cy,
            )
        }
    }

    fun pickFocusedCapture(
        elements: List<OcrElementCandidate>,
        imageWidth: Int,
        imageHeight: Int,
    ): FocusedOcr? {
        if (elements.isEmpty() || imageWidth <= 0 || imageHeight <= 0) return null
        val minHeight = imageHeight * 0.10f
        val focusable = elements.filter { element ->
            element.studyWord != null && element.height >= minHeight
        }.ifEmpty {
            elements.filter { it.studyWord != null }
        }
        if (focusable.isEmpty()) return null
        val cx = imageWidth / 2f
        val cy = imageHeight / 2f
        val ranked = focusable.sortedByDescending { element ->
            score(
                area = element.area.toFloat(),
                charCount = element.studyWord?.length ?: 0,
                centerX = element.centerX,
                centerY = element.centerY,
                imageWidth = imageWidth,
                imageHeight = imageHeight,
                cx = cx,
                cy = cy,
            )
        }
        val best = ranked.first()
        val line = elements.filter { sameLine(it, best) }.sortedBy { it.left }
        val studyOnLine = line.filter { it.studyWord != null }
        val selected = if (studyOnLine.size <= 1) listOf(best) else line
        return FocusedOcr(
            text = selected.joinToString(" ") { it.rawText }.replace(Regex("\\s+"), " ").trim(),
            left = selected.minOf { it.left },
            top = selected.minOf { it.top },
            right = selected.maxOf { it.right },
            bottom = selected.maxOf { it.bottom },
            elements = selected,
        )
    }

    private fun sameLine(a: OcrElementCandidate, b: OcrElementCandidate): Boolean {
        val maxHeight = maxOf(a.height, b.height).coerceAtLeast(1)
        val dy = kotlin.math.abs(a.centerY - b.centerY)
        val heightRatio = a.height.toFloat() / b.height.coerceAtLeast(1)
        return dy <= maxHeight * 0.45f && heightRatio in 0.5f..2.0f
    }

    private fun score(
        area: Float,
        charCount: Int,
        centerX: Float,
        centerY: Float,
        imageWidth: Int,
        imageHeight: Int,
        cx: Float,
        cy: Float,
    ): Float {
        val sizeScore = (area * (1f + charCount)).coerceAtLeast(1f)
        val dx = (centerX - cx) / imageWidth
        val dy = (centerY - cy) / imageHeight
        return sizeScore / (1f + (dx * dx + dy * dy) * 10f)
    }
}
