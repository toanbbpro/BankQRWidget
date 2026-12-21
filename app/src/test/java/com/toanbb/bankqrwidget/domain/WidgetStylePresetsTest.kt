package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.logic.WidgetPresetId
import com.toanbb.bankqrwidget.domain.logic.WidgetStylePresets
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetOrientation
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import com.toanbb.bankqrwidget.domain.model.WidgetSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetStylePresetsTest {
    @Test
    fun `applyPreset updates style while preserving identity and size`() {
        val base1x1 = WidgetConfig(widgetId = 5, size = WidgetSize.SIZE_1X1, name = "Main")

        val minimal = WidgetStylePresets.applyPreset(base1x1, WidgetPresetId.MINIMAL_TRANSPARENT)
        assertEquals(0f, minimal.backgroundAlpha, 0.001f)
        assertFalse(minimal.showAccountLabel)
        assertFalse(minimal.showBankName)
        assertEquals(44, minimal.iconSizeDp)
        assertEquals(5, minimal.widgetId)
        assertEquals("Main", minimal.name)

        val frosted = WidgetStylePresets.applyPreset(base1x1, WidgetPresetId.FROSTED_DARK)
        assertEquals(0.72f, frosted.backgroundAlpha, 0.001f)
        assertTrue(frosted.showAccountLabel)

        val cleanLight = WidgetStylePresets.applyPreset(base1x1, WidgetPresetId.CLEAN_LIGHT)
        assertTrue(cleanLight.autoAdaptTheme)
        assertEquals(0xFF0F172A, cleanLight.textColor)

        val brand = WidgetStylePresets.applyPreset(base1x1, WidgetPresetId.BANK_BRAND, brandColorHex = 0xFF6B2D90L)
        assertEquals(0xFF6B2D90L, brand.slotColor)
        assertEquals(0xFF6B2D90L, brand.accentColor)
    }

    @Test
    fun `copyStyle transfers visual attributes without overwriting identity slots or directQr`() {
        val source = WidgetConfig(
            widgetId = 1,
            size = WidgetSize.SIZE_2X2,
            name = "Source",
            orientation = WidgetOrientation.VERTICAL,
            backgroundColor = 0xFF112233L,
            textColor = 0xFF445566L,
            accentColor = 0xFF778899L,
            slotColor = 0xFFAABBCCL,
            backgroundAlpha = 0.5f,
            cornerRadiusDp = 32,
            showHeader = false,
            showBankName = false,
            showAccountLabel = false,
            showQrBadge = true,
            iconSizeDp = 36,
            showDirectQr = true,
            autoAdaptTheme = true,
            darkBackgroundColor = 0xFF000001L,
            darkSlotColor = 0xFF000002L,
            darkTextColor = 0xFF000003L,
            slots = listOf(WidgetSlot(0, "acc-src", "Src"))
        )
        val target = WidgetConfig(
            widgetId = 2,
            size = WidgetSize.SIZE_1X2,
            name = "Target",
            orientation = WidgetOrientation.HORIZONTAL,
            showDirectQr = false,
            slots = listOf(WidgetSlot(0, "acc-tgt", "Tgt"), WidgetSlot(1, null, null))
        )

        val copied = WidgetStylePresets.copyStyle(source, target)
        assertEquals(2, copied.widgetId)
        assertEquals(WidgetSize.SIZE_1X2, copied.size)
        assertEquals("Target", copied.name)
        assertEquals(WidgetOrientation.HORIZONTAL, copied.orientation)
        assertFalse(copied.showDirectQr)
        assertEquals("acc-tgt", copied.slots[0].accountId)

        assertEquals(0xFF112233L, copied.backgroundColor)
        assertEquals(0.5f, copied.backgroundAlpha, 0.001f)
        assertEquals(32, copied.cornerRadiusDp)
        assertEquals(36, copied.iconSizeDp)
        assertFalse(copied.showAccountLabel)
        assertTrue(copied.autoAdaptTheme)
        assertEquals(0xFF000001L, copied.darkBackgroundColor)
    }
}
