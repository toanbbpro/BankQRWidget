package com.toanbb.bankqrwidget.ui

import com.toanbb.bankqrwidget.data.FakeImageStore
import com.toanbb.bankqrwidget.data.FakeLocalStorage
import com.toanbb.bankqrwidget.data.QrWidgetRepository
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.qr.VietQrParser
import com.toanbb.bankqrwidget.ui.viewer.QrDisplayContent
import com.toanbb.bankqrwidget.ui.viewer.QrViewerViewModel
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QrViewerViewModelTest {
    @Test
    fun `loadAccount handles missing and deleted accounts`() {
        val repo = QrWidgetRepository(FakeLocalStorage(), FakeImageStore())
        val vm = QrViewerViewModel(repo)

        assertFalse(vm.loadAccount(null).found)
        assertFalse(vm.loadAccount("missing-id").found)
    }

    @Test
    fun `loadAccount builds VietQR content for bank account`() {
        val repo = QrWidgetRepository(FakeLocalStorage(), FakeImageStore())
        repo.upsertAccount(
            BankAccount(
                id = "a1",
                displayName = "Lương VCB",
                source = QrSource.BankAccount("970436", "0123456789", "TRAN VAN B")
            )
        )
        val state = QrViewerViewModel(repo).loadAccount("a1", overrideLabel = "Alias")

        assertTrue(state.found)
        assertEquals("a1", state.accountId)
        assertTrue(state.isEditableManual)
        assertEquals("Alias", state.title)
        assertEquals("Vietcombank", state.bankName)
        assertEquals("bank_logos/vcb.png", state.bankLogoAssetPath)
        assertEquals("0123456789", state.accountNumber)
        assertTrue(state.content is QrDisplayContent.GeneratedQr)
    }

    @Test
    fun `loadAccount returns saved image and raw payload contents`() {
        val repo = QrWidgetRepository(FakeLocalStorage(), FakeImageStore())
        repo.upsertAccount(BankAccount("img", "Ảnh QR Techcombank", QrSource.SavedImage("/files/my_qr.jpg")))
        repo.upsertAccount(BankAccount("raw", "QR Quét", QrSource.RawPayload("RAW-DATA", "970422", "555666")))

        val vm = QrViewerViewModel(repo)
        val imgState = vm.loadAccount("img")
        assertTrue(imgState.content is QrDisplayContent.SavedQrImage)
        assertFalse(imgState.isEditableManual)
        assertEquals("Techcombank", imgState.bankName)
        assertEquals("bank_logos/tcb.png", imgState.bankLogoAssetPath)
        assertEquals("/files/my_qr.jpg", (imgState.content as QrDisplayContent.SavedQrImage).imagePath)

        val rawState = vm.loadAccount("raw")
        assertTrue(rawState.content is QrDisplayContent.GeneratedQr)
        assertFalse(rawState.isEditableManual)
        assertEquals("MBBank", rawState.bankName)
        assertEquals("bank_logos/mb.png", rawState.bankLogoAssetPath)
        assertEquals("555666", rawState.accountNumber)
        assertTrue(rawState.canGenerateDynamicQr)
        assertFalse(imgState.canGenerateDynamicQr)
    }

    @Test
    fun `buildPayloadWithAmount and presets work end-to-end`() {
        val repo = QrWidgetRepository(FakeLocalStorage(), FakeImageStore())
        repo.upsertAccount(BankAccount("a1", "TPB", QrSource.BankAccount("970423", "91196797979")))
        val vm = QrViewerViewModel(repo)

        val state = vm.loadAccount("a1")
        assertTrue(state.canGenerateDynamicQr)
        val payload = vm.buildPayloadWithAmount(state, 50_000L, "Trà sữa")
        val tags = VietQrParser.parseTlv(payload!!)
        assertEquals("12", tags["01"])
        assertEquals("50000", tags["54"])

        val saved = vm.savePreset("a1", "", 35_000L, "Cà phê")
        assertEquals("35k", saved?.label)
        assertEquals("Ca phe", saved?.note)
        assertEquals(1, vm.loadAccount("a1").presets.size)
        assertEquals(null, vm.savePreset("a1", "Invalid", 0L, ""))
        assertEquals(null, vm.savePreset("missing", "X", 10_000L, ""))

        assertTrue(vm.deletePreset("a1", saved!!.id))
        assertFalse(vm.deletePreset("a1", saved.id))
        assertEquals(0, vm.loadAccount("a1").presets.size)
    }

    @Test
    fun `legacy BankAccount json without presets deserializes cleanly`() {
        val json = Json { ignoreUnknownKeys = true }
        val legacy = json.decodeFromString<BankAccount>(
            """{"id":"x","displayName":"VCB","source":{"type":"bank_account","bankBin":"970436","accountNumber":"123"}}"""
        )
        assertEquals(emptyList<Any>(), legacy.presets)
    }
}
