package com.toanbb.bankqrwidget.domain

import com.toanbb.bankqrwidget.domain.logic.LockScreenOem
import com.toanbb.bankqrwidget.domain.logic.LockScreenResolver
import com.toanbb.bankqrwidget.domain.logic.LockScreenStrategy
import com.toanbb.bankqrwidget.domain.model.AppSettings
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockScreenResolverTest {
    private val sampleAccounts = listOf(
        BankAccount("a1", "TPBank", QrSource.BankAccount("970423", "111")),
        BankAccount("a2", "Vietcombank", QrSource.BankAccount("970436", "222")),
        BankAccount("a3", "MBBank", QrSource.BankAccount("970422", "333"))
    )

    @Test
    fun `detectOemAdvice selects optimal strategy per manufacturer and SDK`() {
        val samsung = LockScreenResolver.detectOemAdvice("Samsung", 35)
        assertEquals(LockScreenOem.SAMSUNG, samsung.oem)
        assertEquals(LockScreenStrategy.REAL_WIDGET_LOCKSTAR, samsung.recommendedStrategy)
        assertTrue(samsung.supportsNativeRealWidget)

        val honor = LockScreenResolver.detectOemAdvice("HONOR", 35)
        assertEquals(LockScreenOem.HONOR, honor.oem)
        assertEquals(LockScreenStrategy.CUSTOM_LOCK_CARD, honor.recommendedStrategy)
        assertFalse(honor.supportsNativeRealWidget)

        listOf("OPPO", "OnePlus", "realme").forEach { brand ->
            val advice = LockScreenResolver.detectOemAdvice(brand, 35)
            assertEquals(LockScreenOem.OPPO, advice.oem)
            assertEquals(LockScreenStrategy.CUSTOM_LOCK_CARD, advice.recommendedStrategy)
            assertFalse(advice.supportsNativeRealWidget)
        }

        val pixel16 = LockScreenResolver.detectOemAdvice("Google", 36)
        assertEquals(LockScreenOem.PIXEL_ANDROID16, pixel16.oem)
        assertEquals(LockScreenStrategy.REAL_WIDGET_HUB, pixel16.recommendedStrategy)
        assertTrue(pixel16.supportsNativeRealWidget)

        val pixel15 = LockScreenResolver.detectOemAdvice("Google", 35)
        assertEquals(LockScreenOem.OTHER, pixel15.oem)
        assertEquals(LockScreenStrategy.CUSTOM_LOCK_CARD, pixel15.recommendedStrategy)
        assertFalse(pixel15.supportsNativeRealWidget)

        val xiaomi = LockScreenResolver.detectOemAdvice("Xiaomi", 35)
        assertEquals(LockScreenOem.OTHER, xiaomi.oem)
        assertEquals(LockScreenStrategy.CUSTOM_LOCK_CARD, xiaomi.recommendedStrategy)
    }

    @Test
    fun `resolveCardAccounts handles empty fallback stale ids duplicates and limit`() {
        assertEquals(emptyList<BankAccount>(), LockScreenResolver.resolveCardAccounts(listOf("a1"), emptyList()))
        assertEquals(emptyList<BankAccount>(), LockScreenResolver.resolveCardAccounts(listOf("a1"), sampleAccounts, maxSlots = 0))

        val fallback = LockScreenResolver.resolveCardAccounts(emptyList(), sampleAccounts)
        assertEquals(listOf("a1", "a2"), fallback.map { it.id })

        val staleOnly = LockScreenResolver.resolveCardAccounts(listOf("deleted"), sampleAccounts)
        assertEquals(listOf("a1", "a2"), staleOnly.map { it.id })

        val deduped = LockScreenResolver.resolveCardAccounts(listOf("a3", "a3", "deleted", "a2", "a1"), sampleAccounts)
        assertEquals(listOf("a3", "a2"), deduped.map { it.id })
    }

    @Test
    fun `toggleAccountSelection adds removes and replaces oldest beyond max slots`() {
        assertEquals(emptyList<String>(), LockScreenResolver.toggleAccountSelection(listOf("a1"), "a2", maxSlots = 0))
        assertEquals(listOf("a1"), LockScreenResolver.toggleAccountSelection(emptyList(), "a1"))
        assertEquals(listOf("a1", "a2"), LockScreenResolver.toggleAccountSelection(listOf("a1"), "a2"))
        assertEquals(listOf("a2"), LockScreenResolver.toggleAccountSelection(listOf("a1", "a2"), "a1"))
        assertEquals(listOf("a2", "a3"), LockScreenResolver.toggleAccountSelection(listOf("a1", "a2"), "a3"))
    }

    @Test
    fun `AppSettings deserializes older json with safe lockscreen defaults`() {
        val json = Json { ignoreUnknownKeys = true }
        val legacy = json.decodeFromString<AppSettings>("""{"autoMaxBrightness":false}""")
        assertFalse(legacy.autoMaxBrightness)
        assertFalse(legacy.lockScreenCardEnabled)
        assertTrue(legacy.showQrOnLockScreen)
        assertEquals(emptyList<String>(), legacy.lockScreenAccountIds)
        assertFalse(legacy.requireAuthOnAppOpen)
        assertFalse(legacy.requireAuthOnEditDelete)
        assertFalse(legacy.requireAuthOnRestore)
    }
}
