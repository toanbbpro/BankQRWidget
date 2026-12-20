package com.toanbb.bankqrwidget.ui

import com.toanbb.bankqrwidget.data.FakeImageStore
import com.toanbb.bankqrwidget.data.FakeLocalStorage
import com.toanbb.bankqrwidget.data.QrWidgetRepository
import com.toanbb.bankqrwidget.domain.logic.ValidationResult
import com.toanbb.bankqrwidget.domain.model.AppSettings
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.toanbb.bankqrwidget.ui.settings.SettingsViewModel

class SettingsViewModelTest {
    @Test
    fun `saveAccount validates and triggers widget refresh callback`() {
        var refreshCount = 0
        val repo = QrWidgetRepository(FakeLocalStorage(), FakeImageStore())
        val vm = SettingsViewModel(repo) { refreshCount++ }

        val invalid = vm.saveAccount(null, "", QrSource.BankAccount("970436", "12345"), 0xFF000000L)
        assertTrue(invalid is ValidationResult.Invalid)
        assertEquals(0, refreshCount)

        val valid = vm.saveAccount(null, "VCB Cá nhân", QrSource.BankAccount("970436", "12345678"), 0xFF1D4ED8L)
        assertTrue(valid is ValidationResult.Valid)
        assertEquals(1, refreshCount)
        assertEquals(1, vm.snapshot.value.accounts.size)

        vm.deleteAccount(vm.snapshot.value.accounts.first().id)
        assertEquals(2, refreshCount)
        assertTrue(vm.snapshot.value.accounts.isEmpty())
    }

    @Test
    fun `saveWidgetConfig and updateSettings persist properly`() {
        var refreshCount = 0
        val repo = QrWidgetRepository(FakeLocalStorage(), FakeImageStore())
        val vm = SettingsViewModel(repo) { refreshCount++ }

        vm.saveWidgetConfig(WidgetConfig(widgetId = 9, size = WidgetSize.SIZE_1X1, name = "Top"))
        assertEquals(1, refreshCount)
        assertEquals("Top", vm.snapshot.value.widgets.first().name)

        vm.updateSettings(
            AppSettings(
                autoMaxBrightness = false,
                keepScreenOn = true,
                themeMode = com.toanbb.bankqrwidget.domain.model.AppThemeMode.DARK,
                language = com.toanbb.bankqrwidget.domain.model.AppLanguage.EN,
                hasCompletedOnboarding = true
            ),
            refreshWidgets = true
        )
        assertEquals(2, refreshCount)
        assertEquals(false, vm.snapshot.value.settings.autoMaxBrightness)
        assertEquals(com.toanbb.bankqrwidget.domain.model.AppThemeMode.DARK, vm.snapshot.value.settings.themeMode)
        assertEquals(com.toanbb.bankqrwidget.domain.model.AppLanguage.EN, vm.snapshot.value.settings.language)
        assertTrue(vm.snapshot.value.settings.hasCompletedOnboarding)
    }

    @Test
    fun `buildSourceFromScannedPayload and suggestNameForPayload parse VietQR`() {
        val repo = QrWidgetRepository(FakeLocalStorage(), FakeImageStore())
        val vm = SettingsViewModel(repo)
        val raw = VietQrEncoder.buildStaticPayload("970436", "0011223344")

        val source = vm.buildSourceFromScannedPayload(raw)
        assertEquals("970436", source.bankBin)
        assertEquals("0011223344", source.accountNumber)
        assertEquals("Vietcombank 3344", vm.suggestNameForPayload(raw))
        assertEquals("QR đã quét", vm.suggestNameForPayload("https://example.com"))
    }
}
