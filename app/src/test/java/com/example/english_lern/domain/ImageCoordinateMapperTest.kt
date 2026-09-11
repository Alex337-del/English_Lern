package com.example.english_lern.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageCoordinateMapperTest {
    @Test
    fun normalizesBoundingBox() {
        val rect = ImageCoordinateMapper.fromBoundingBox(
            left = 100,
            top = 50,
            right = 300,
            bottom = 150,
            imageWidth = 1000,
            imageHeight = 500,
        )
        assertEquals(0.1f, rect.left, 0.0001f)
        assertEquals(0.1f, rect.top, 0.0001f)
        assertEquals(0.3f, rect.right, 0.0001f)
        assertEquals(0.3f, rect.bottom, 0.0001f)
    }

    @Test
    fun fillCenterMatchesViewWhenAspectEqual() {
        val source = NormalizedRect(0.25f, 0.25f, 0.75f, 0.75f)
        val mapped = ImageCoordinateMapper.toViewRect(
            rect = source,
            imageAspect = 16f / 9f,
            viewWidth = 1600f,
            viewHeight = 900f,
        )
        assertEquals(400f, mapped.left, 0.5f)
        assertEquals(225f, mapped.top, 0.5f)
        assertEquals(1200f, mapped.right, 0.5f)
        assertEquals(675f, mapped.bottom, 0.5f)
    }

    @Test
    fun fillCenterCropsWiderImage() {
        val full = NormalizedRect(0f, 0f, 1f, 1f)
        val mapped = ImageCoordinateMapper.toViewRect(
            rect = full,
            imageAspect = 2f,
            viewWidth = 100f,
            viewHeight = 100f,
        )
        assertEquals(-50f, mapped.left, 0.5f)
        assertEquals(0f, mapped.top, 0.5f)
        assertEquals(150f, mapped.right, 0.5f)
        assertEquals(100f, mapped.bottom, 0.5f)
    }

    @Test
    fun hitTestPicksSmallestContainingBox() {
        val outer = ViewRect(0f, 0f, 100f, 100f)
        val inner = ViewRect(20f, 20f, 40f, 40f)
        val hit = ImageCoordinateMapper.hitTest(
            x = 30f,
            y = 30f,
            boxes = listOf(outer to 0, inner to 1),
        )
        assertEquals(1, hit)
        assertNull(ImageCoordinateMapper.hitTest(200f, 200f, listOf(outer to 0)))
        assertTrue(inner.contains(30f, 30f))
    }

    @Test
    fun inflateGrowsSmallBoxToMinTouchSize() {
        val tiny = ViewRect(10f, 10f, 20f, 16f)
        val inflated = tiny.inflateToMinSize(48f)
        assertEquals(48f, inflated.width, 0.1f)
        assertEquals(48f, inflated.height, 0.1f)
        assertTrue(inflated.contains(14f, 13f))
    }

    @Test
    fun paddedGrowsRectWithoutLeavingUnitSquare() {
        val padded = NormalizedRect(0.10f, 0.27f, 0.90f, 0.42f).padded(
            horizontal = 0.03f,
            vertical = 0.05f,
        )
        assertEquals(0.07f, padded.left, 0.0001f)
        assertEquals(0.22f, padded.top, 0.0001f)
        assertEquals(0.93f, padded.right, 0.0001f)
        assertEquals(0.47f, padded.bottom, 0.0001f)
        val clamped = NormalizedRect(0.01f, 0.01f, 0.99f, 0.99f).padded(0.05f, 0.05f)
        assertEquals(0f, clamped.left, 0.0001f)
        assertEquals(0f, clamped.top, 0.0001f)
        assertEquals(1f, clamped.right, 0.0001f)
        assertEquals(1f, clamped.bottom, 0.0001f)
    }

    @Test
    fun viewfinderToImageRectIsIdentityWhenAspectEqual() {
        val viewfinder = NormalizedRect(0.1f, 0.27f, 0.9f, 0.42f)
        val mapped = ImageCoordinateMapper.viewfinderToImageRect(
            viewfinder = viewfinder,
            imageWidth = 1600,
            imageHeight = 900,
            viewWidth = 1600f,
            viewHeight = 900f,
        )
        assertEquals(0.1f, mapped.left, 0.001f)
        assertEquals(0.27f, mapped.top, 0.001f)
        assertEquals(0.9f, mapped.right, 0.001f)
        assertEquals(0.42f, mapped.bottom, 0.001f)
    }

    @Test
    fun viewfinderToImageRectAccountsForFillCenterCrop() {
        val mapped = ImageCoordinateMapper.viewfinderToImageRect(
            viewfinder = NormalizedRect(0f, 0f, 1f, 1f),
            imageWidth = 200,
            imageHeight = 100,
            viewWidth = 100f,
            viewHeight = 100f,
        )
        assertEquals(0.25f, mapped.left, 0.001f)
        assertEquals(0f, mapped.top, 0.001f)
        assertEquals(0.75f, mapped.right, 0.001f)
        assertEquals(1f, mapped.bottom, 0.001f)
    }
}
