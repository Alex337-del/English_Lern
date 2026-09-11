package com.example.english_lern.ui.camera

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Rect
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import com.example.english_lern.domain.CaptureViewfinder
import java.util.concurrent.Executor

fun captureStillImage(
    controller: LifecycleCameraController,
    previewView: PreviewView,
    executor: Executor,
    onSuccess: (Bitmap) -> Unit,
    onError: () -> Unit,
) {
    val control = controller.cameraControl
    if (control == null || previewView.width <= 0 || previewView.height <= 0) {
        takeStillPicture(controller, executor, onSuccess, onError)
        return
    }
    val point = previewView.meteringPointFactory.createPoint(
        previewView.width * CaptureViewfinder.CENTER_X,
        previewView.height * CaptureViewfinder.CENTER_Y,
    )
    val action = FocusMeteringAction.Builder(
        point,
        FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE,
    ).build()
    val future = control.startFocusAndMetering(action)
    future.addListener({
        runCatching { future.get() }
        takeStillPicture(controller, executor, onSuccess, onError)
    }, executor)
}

private fun takeStillPicture(
    controller: LifecycleCameraController,
    executor: Executor,
    onSuccess: (Bitmap) -> Unit,
    onError: () -> Unit,
) {
    controller.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                try {
                    onSuccess(bitmapFromCapturedImage(image))
                } catch (_: Exception) {
                    onError()
                } finally {
                    image.close()
                }
            }

            override fun onError(exception: ImageCaptureException) {
                onError()
            }
        },
    )
}

internal fun bitmapFromCapturedImage(image: ImageProxy): Bitmap {
    val raw = image.toBitmap()
    val viewport = cropToViewport(raw, image.cropRect)
    return rotateBitmap(viewport, image.imageInfo.rotationDegrees)
}

internal fun cropToViewport(
    source: Bitmap,
    cropLeft: Int,
    cropTop: Int,
    cropRight: Int,
    cropBottom: Int,
): Bitmap {
    val left = cropLeft.coerceIn(0, (source.width - 1).coerceAtLeast(0))
    val top = cropTop.coerceIn(0, (source.height - 1).coerceAtLeast(0))
    val width = (cropRight - cropLeft).coerceIn(1, source.width - left)
    val height = (cropBottom - cropTop).coerceIn(1, source.height - top)
    if (left == 0 && top == 0 && width == source.width && height == source.height) {
        return source
    }
    return Bitmap.createBitmap(source, left, top, width, height)
}

private fun cropToViewport(source: Bitmap, crop: Rect): Bitmap {
    return cropToViewport(source, crop.left, crop.top, crop.right, crop.bottom)
}

private fun rotateBitmap(source: Bitmap, degrees: Int): Bitmap {
    if (degrees == 0) return source
    val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
}
