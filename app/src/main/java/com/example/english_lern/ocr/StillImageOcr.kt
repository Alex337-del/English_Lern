package com.example.english_lern.ocr

import android.graphics.Bitmap
import com.example.english_lern.data.OcrFrameResult
import com.example.english_lern.data.OcrWordBox
import com.example.english_lern.domain.ImageCoordinateMapper
import com.example.english_lern.domain.OcrElementCandidate
import com.example.english_lern.domain.OcrTextFilter
import com.example.english_lern.domain.OcrWordParser
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

class StillImageOcr {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun recognize(bitmap: Bitmap): OcrFrameResult {
        val prepared = BitmapCrop.prepareForOcr(bitmap)
        val image = InputImage.fromBitmap(prepared, 0)
        val visionText = recognizer.process(image).await()
        return mapVisionText(visionText, prepared.width, prepared.height)
    }

    fun close() {
        recognizer.close()
    }

    companion object {
        private const val MAX_WORDS = 80

        fun mapVisionText(
            visionText: Text,
            imageWidth: Int,
            imageHeight: Int,
        ): OcrFrameResult {
            if (imageWidth <= 0 || imageHeight <= 0) {
                return OcrFrameResult(fullText = "", words = emptyList(), imageAspect = 1f)
            }
            val elements = ArrayList<OcrElementCandidate>()
            for (block in visionText.textBlocks) {
                for (line in block.lines) {
                    for (element in line.elements) {
                        val box = element.boundingBox ?: continue
                        elements += OcrElementCandidate(
                            rawText = element.text.trim(),
                            studyWord = OcrWordParser.extractStudyWord(element.text),
                            left = box.left,
                            top = box.top,
                            right = box.right,
                            bottom = box.bottom,
                        )
                    }
                }
            }
            val focused = OcrTextFilter.pickFocusedCapture(elements, imageWidth, imageHeight)
                ?: return OcrFrameResult(
                    fullText = "",
                    words = emptyList(),
                    imageAspect = imageWidth.toFloat() / imageHeight.toFloat(),
                )
            val words = focused.elements.mapNotNull { element ->
                val studyWord = element.studyWord ?: return@mapNotNull null
                OcrWordBox(
                    id = 0,
                    text = element.rawText,
                    studyWord = studyWord,
                    selectionKey = OcrWordParser.selectionKey(studyWord),
                    box = ImageCoordinateMapper.fromBoundingBox(
                        left = element.left,
                        top = element.top,
                        right = element.right,
                        bottom = element.bottom,
                        imageWidth = imageWidth,
                        imageHeight = imageHeight,
                    ),
                )
            }.take(MAX_WORDS).mapIndexed { index, word -> word.copy(id = index) }
            return OcrFrameResult(
                fullText = focused.text,
                words = words,
                imageAspect = imageWidth.toFloat() / imageHeight.toFloat(),
                textBox = ImageCoordinateMapper.fromBoundingBox(
                    left = focused.left,
                    top = focused.top,
                    right = focused.right,
                    bottom = focused.bottom,
                    imageWidth = imageWidth,
                    imageHeight = imageHeight,
                ),
            )
        }
    }
}
