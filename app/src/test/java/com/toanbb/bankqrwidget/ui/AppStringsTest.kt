package com.toanbb.bankqrwidget.ui

import com.toanbb.bankqrwidget.domain.model.AppLanguage
import com.toanbb.bankqrwidget.ui.i18n.AppStringsResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class AppStringsTest {
    @Test
    fun `resolve returns Vietnamese and English strings accurately`() {
        val vi = AppStringsResolver.resolve(AppLanguage.VI, Locale.ENGLISH)
        assertTrue(vi.isVietnamese)
        assertEquals("Tài khoản", vi.tabAccounts)
        assertEquals("Chưa gán", vi.unassignedLabel)

        val en = AppStringsResolver.resolve(AppLanguage.EN, Locale.forLanguageTag("vi-VN"))
        assertFalse(en.isVietnamese)
        assertEquals("Accounts", en.tabAccounts)
        assertEquals("Unassigned", en.unassignedLabel)

        val sysEn = AppStringsResolver.resolve(AppLanguage.SYSTEM, Locale.US)
        assertFalse(sysEn.isVietnamese)

        val sysVi = AppStringsResolver.resolve(AppLanguage.SYSTEM, Locale.forLanguageTag("vi-VN"))
        assertTrue(sysVi.isVietnamese)
    }
}
