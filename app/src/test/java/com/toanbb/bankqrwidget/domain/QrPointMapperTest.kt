package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.qr.QrPointMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class QrPointMapperTest {
    @Test
    fun `mapPoints returns null for empty or invalid dimensions`() {
        assertNull(QrPointMapper.mapPoints(emptyList(), 640, 480, 90, 1080f, 1920f))
        assertNull(QrPointMapper.mapPoints(listOf(10f to 10f), 0, 480, 0, 1080f, 1920f))
        assertNull(QrPointMapper.mapPoints(listOf(10f to 10f), 640, 480, 0, 0f, 1920f))
    }

    @Test
    fun `mapPoints maps centered QR points accurately at 90 degrees rotation`() {
        // Landscape sensor 800x600 rotated 90 deg -> 600x800 portrait on 600x800 screen
        // Center of 800x600 is (400, 300) -> rotated 90 -> (600-300, 400) = (300, 400) -> (0.5, 0.5)
        val detection = QrPointMapper.mapPoints(
            rawPoints = listOf(300f to 200f, 300f to 400f, 500f to 400f),
            imageWidth = 800,
            imageHeight = 600,
            rotationDegrees = 90,
            viewWidth = 600f,
            viewHeight = 800f
        )
        assertNotNull(detection)
        assertEquals(3, detection!!.cornerDots.size)
        assertEquals(0.5f, detection.center.x, 0.01f)
        assertEquals(0.5f, detection.center.y, 0.01f)
    }

    @Test
    fun `mapPoints handles 0 180 and 270 rotations and clamps out of bounds`() {
        val d0 = QrPointMapper.mapPoints(listOf(500f to 500f), 1000, 1000, 0, 1000f, 1000f)!!
        assertEquals(0.5f, d0.center.x, 0.01f)

        val d180 = QrPointMapper.mapPoints(listOf(250f to 250f), 1000, 1000, 180, 1000f, 1000f)!!
        assertEquals(0.75f, d180.center.x, 0.01f)
        assertEquals(0.75f, d180.center.y, 0.01f)

        val d270 = QrPointMapper.mapPoints(listOf(0f to 0f), 1000, 1000, 270, 1000f, 1000f)!!
        assertEquals(0.02f, d270.center.x, 0.01f)
        assertEquals(0.98f, d270.center.y, 0.01f)
    }
}
