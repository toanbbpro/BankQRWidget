package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.logic.WidgetConfigResolver
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import com.toanbb.bankqrwidget.domain.model.WidgetSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetConfigResolverTest {
    @Test
    fun `sanitize clamps alpha corner radius and normalizes slots`() {
        val raw = WidgetConfig(
            widgetId = 10,
            size = WidgetSize.SIZE_1X4,
            name = "   ",
            backgroundAlpha = -0.1f,
            cornerRadiusDp = 99,
            iconSizeDp = 120,
            slots = listOf(WidgetSlot(slotIndex = 0, accountId = "a1", customLabel = "  Custom  "))
        )

        val sanitized = WidgetConfigResolver.sanitize(raw)
        assertEquals("BankQR", sanitized.name)
        assertEquals(WidgetConfigResolver.MIN_ALPHA, sanitized.backgroundAlpha, 0.001f)
        assertEquals(WidgetConfigResolver.MAX_CORNER_RADIUS_DP, sanitized.cornerRadiusDp)
        assertEquals(50, sanitized.cornerRadiusDp)
        assertEquals(WidgetConfigResolver.MAX_ICON_SIZE_DP, sanitized.iconSizeDp)
        assertEquals(4, sanitized.slots.size)
        assertEquals("Custom", sanitized.slots[0].customLabel)

        val tooSmallIcon = WidgetConfigResolver.sanitize(raw.copy(iconSizeDp = 2))
        assertEquals(WidgetConfigResolver.MIN_ICON_SIZE_DP, tooSmallIcon.iconSizeDp)

        val directOn1x1 = WidgetConfigResolver.sanitize(
            WidgetConfig(widgetId = 1, size = WidgetSize.SIZE_1X1, showDirectQr = true)
        )
        assertFalse(directOn1x1.showDirectQr)

        val directOn2x2 = WidgetConfigResolver.sanitize(
            WidgetConfig(widgetId = 2, size = WidgetSize.SIZE_2X2, showDirectQr = true)
        )
        assertTrue(directOn2x2.showDirectQr)
    }

    @Test
    fun `resolveColors adapts to night mode only when autoAdaptTheme is enabled`() {
        val staticCfg = WidgetConfig(
            widgetId = 1,
            size = WidgetSize.SIZE_1X1,
            backgroundColor = 0xFFFFFFFFL,
            slotColor = 0xFFF1F5F9L,
            textColor = 0xFF0F172AL,
            autoAdaptTheme = false,
            darkBackgroundColor = 0xFF000000L
        )
        assertEquals(0xFFFFFFFFL, WidgetConfigResolver.resolveColors(staticCfg, isNightMode = true).backgroundColor)

        val autoCfg = staticCfg.copy(autoAdaptTheme = true)
        assertEquals(0xFFFFFFFFL, WidgetConfigResolver.resolveColors(autoCfg, isNightMode = false).backgroundColor)
        assertEquals(0xFF000000L, WidgetConfigResolver.resolveColors(autoCfg, isNightMode = true).backgroundColor)
    }

    @Test
    fun `resolveSlots uses custom label and falls back when account missing`() {
        val accounts = listOf(
            BankAccount(
                id = "a1",
                displayName = "Lương",
                source = QrSource.BankAccount("970436", "0123456")
            ),
            BankAccount(
                id = "a2",
                displayName = "Ví phụ",
                source = QrSource.SavedImage("/tmp/qr.jpg")
            ),
            BankAccount(
                id = "a3",
                displayName = "Quét nhanh",
                source = QrSource.RawPayload("000201", bankBin = "970422", accountNumber = "999")
            )
        )
        val config = WidgetConfig(
            widgetId = 5,
            size = WidgetSize.SIZE_2X2,
            slots = listOf(
                WidgetSlot(0, "a1", "VCB Lương"),
                WidgetSlot(1, "a2", null),
                WidgetSlot(2, "a3", null),
                WidgetSlot(3, "deleted-id", null)
            )
        )

        val resolved = WidgetConfigResolver.resolveSlots(config, accounts) { bin ->
            if (bin == "970436") "Vietcombank" else if (bin == "970422") "MBBank" else null
        }

        assertEquals(4, resolved.size)
        assertEquals("VCB Lương", resolved[0].label)
        assertEquals("Vietcombank", resolved[0].subtitle)
        assertTrue(resolved[0].isAssigned)

        assertEquals("Ví phụ", resolved[1].label)
        assertEquals("Ảnh QR", resolved[1].subtitle)

        assertEquals("Quét nhanh", resolved[2].label)
        assertEquals("MBBank", resolved[2].subtitle)

        assertFalse(resolved[3].isAssigned)
        assertEquals("Chưa gán", resolved[3].label)
    }

    @Test
    fun `applyAlpha computes expected ARGB color`() {
        val argb = WidgetConfigResolver.applyAlpha(0xFF112233L, 1.0f)
        assertEquals(0xFF112233.toInt(), argb)

        val semi = WidgetConfigResolver.applyAlpha(0xFF000000L, 0.5f)
        val alpha = (semi ushr 24) and 0xFF
        assertTrue(alpha in 126..129)

        val transparent = WidgetConfigResolver.applyAlpha(0xFF112233L, 0.0f)
        assertEquals(0x00112233, transparent)
    }
}
