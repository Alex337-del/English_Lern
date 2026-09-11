package com.example.english_lern.ui.camera

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import com.example.english_lern.domain.CaptureViewfinder

@Composable
fun CaptureViewfinderOverlay(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
    ) {
        val holeLeft = size.width * CaptureViewfinder.LEFT
        val holeTop = size.height * CaptureViewfinder.TOP
        val holeWidth = size.width * (CaptureViewfinder.RIGHT - CaptureViewfinder.LEFT)
        val holeHeight = size.height * (CaptureViewfinder.BOTTOM - CaptureViewfinder.TOP)
        drawRect(Color(0x99000000))
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(holeLeft, holeTop),
            size = Size(holeWidth, holeHeight),
            cornerRadius = CornerRadius(28f, 28f),
            blendMode = BlendMode.Clear,
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(holeLeft, holeTop),
            size = Size(holeWidth, holeHeight),
            cornerRadius = CornerRadius(28f, 28f),
            style = Stroke(width = 6f),
        )
    }
}
