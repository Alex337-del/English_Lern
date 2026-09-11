package com.example.english_lern.ui.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.english_lern.data.OcrWordBox
import com.example.english_lern.domain.ImageCoordinateMapper
import com.example.english_lern.domain.NormalizedRect

@Composable
fun CameraWordOverlay(
    words: List<OcrWordBox>,
    selectedIds: Set<Int>,
    capturedBox: NormalizedRect?,
    imageAspect: Float,
    enabled: Boolean,
    onWordTapped: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier.pointerInput(words, imageAspect, enabled) {
            if (!enabled) return@pointerInput
            detectTapGestures { offset ->
                val mapped = words.mapIndexed { index, word ->
                    ImageCoordinateMapper.toViewRect(
                        rect = word.box,
                        imageAspect = imageAspect,
                        viewWidth = size.width.toFloat(),
                        viewHeight = size.height.toFloat(),
                    ).inflateToMinSize(minSize = 72f) to index
                }
                val hitIndex = ImageCoordinateMapper.hitTest(offset.x, offset.y, mapped)
                if (hitIndex != null) {
                    onWordTapped(words[hitIndex].id)
                }
            }
        },
    ) {
        if (!enabled) return@Canvas
        capturedBox?.let { box ->
            val viewRect = ImageCoordinateMapper.toViewRect(
                rect = box,
                imageAspect = imageAspect,
                viewWidth = size.width,
                viewHeight = size.height,
            )
            if (viewRect.width > 0f && viewRect.height > 0f) {
                drawRect(
                    color = Color(0xFF8BD450).copy(alpha = 0.16f),
                    topLeft = Offset(viewRect.left, viewRect.top),
                    size = Size(viewRect.width, viewRect.height),
                )
                drawRect(
                    color = Color(0xFF8BD450),
                    topLeft = Offset(viewRect.left, viewRect.top),
                    size = Size(viewRect.width, viewRect.height),
                    style = Stroke(width = 5f),
                )
            }
        }
        words.forEach { word ->
            if (word.id !in selectedIds) return@forEach
            val viewRect = ImageCoordinateMapper.toViewRect(
                rect = word.box,
                imageAspect = imageAspect,
                viewWidth = size.width,
                viewHeight = size.height,
            )
            if (viewRect.width <= 0f || viewRect.height <= 0f) return@forEach
            drawRect(
                color = Color(0xFFFF9600).copy(alpha = 0.28f),
                topLeft = Offset(viewRect.left, viewRect.top),
                size = Size(viewRect.width, viewRect.height),
            )
            drawRect(
                color = Color(0xFFFF9600),
                topLeft = Offset(viewRect.left, viewRect.top),
                size = Size(viewRect.width, viewRect.height),
                style = Stroke(width = 4f),
            )
        }
    }
}
