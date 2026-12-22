package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.logic.BackupHelper
import com.toanbb.bankqrwidget.domain.model.AppDataSnapshot
import com.toanbb.bankqrwidget.domain.model.AppSettings
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupHelperTest {
    @Test
    fun `encodeManifest and decodeManifest round-trip snapshot cleanly`() {
        val snapshot = AppDataSnapshot(
            accounts = listOf(
                BankAccount("a1", "TPBank", QrSource.BankAccount("970423", "91196797979"), category = "Cá nhân"),
                BankAccount("a2", "Ảnh", QrSource.SavedImage("/old/dir/qr_1.jpg"))
            ),
            widgets = listOf(WidgetConfig(widgetId = 5, size = WidgetSize.SIZE_1X1)),
            settings = AppSettings(maskAccountNumber = true)
        )

        val encoded = BackupHelper.encodeManifest(snapshot, timestampMs = 123456L)
        val decoded = BackupHelper.decodeManifest(encoded)
        assertEquals(1, decoded.backupVersion)
        assertEquals(123456L, decoded.createdAtEpochMs)
        assertEquals(2, decoded.snapshot.accounts.size)
        assertEquals("Cá nhân", decoded.snapshot.accounts[0].category)
        assertTrue(decoded.snapshot.settings.maskAccountNumber)
    }

    @Test
    fun `sanitizeZipFileName blocks path traversal and extracts safe filename`() {
        assertNull(BackupHelper.sanitizeZipFileName("../evil.jpg"))
        assertNull(BackupHelper.sanitizeZipFileName("images/../../evil.jpg"))
        assertNull(BackupHelper.sanitizeZipFileName("/abs/path.jpg"))
        assertNull(BackupHelper.sanitizeZipFileName("images/"))
        assertEquals("qr_1.jpg", BackupHelper.sanitizeZipFileName("images/qr_1.jpg"))
        assertEquals("qr_2.jpg", BackupHelper.sanitizeZipFileName("images\\qr_2.jpg"))
    }

    @Test
    fun `collectReferencedImagePaths and remapImagePaths update saved image and custom icon paths`() {
        val snapshot = AppDataSnapshot(
            accounts = listOf(
                BankAccount("a1", "TPB", QrSource.BankAccount("970423", "111"), customIconPath = "/old/phone/icon_1.png"),
                BankAccount("a2", "Img", QrSource.SavedImage("/old/phone/qr_1.jpg")),
                BankAccount("a3", "ImgMissing", QrSource.SavedImage("/old/phone/missing.jpg"))
            ),
            widgets = listOf(WidgetConfig(widgetId = 9, size = WidgetSize.SIZE_1X1, showDirectQr = true))
        )

        val refs = BackupHelper.collectReferencedImagePaths(snapshot)
        assertEquals(listOf("/old/phone/qr_1.jpg", "/old/phone/missing.jpg", "/old/phone/icon_1.png"), refs)

        val remapped = BackupHelper.remapImagePaths(
            snapshot,
            mapOf(
                "qr_1.jpg" to "/new/phone/qr_images/qr_1.jpg",
                "icon_1.png" to "/new/phone/custom_icons/icon_1.png"
            )
        )
        assertEquals("/new/phone/custom_icons/icon_1.png", remapped.accounts[0].customIconPath)
        assertEquals("/new/phone/qr_images/qr_1.jpg", (remapped.accounts[1].source as QrSource.SavedImage).imagePath)
        assertEquals("/old/phone/missing.jpg", (remapped.accounts[2].source as QrSource.SavedImage).imagePath)
        assertEquals(false, remapped.widgets[0].showDirectQr)
    }
}
