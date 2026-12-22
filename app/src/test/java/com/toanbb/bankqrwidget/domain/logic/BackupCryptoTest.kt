package com.toanbb.bankqrwidget.domain.logic

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCryptoTest {
    @Test
    fun `encrypt and decrypt roundtrip restores original payload`() {
        val plain = "BankQRWidget secret backup payload 🚀".toByteArray(Charsets.UTF_8)
        val encrypted = BackupCrypto.encrypt(plain, "MatKhau@123")

        assertTrue(BackupCrypto.isEncrypted(encrypted))
        val decrypted = BackupCrypto.decrypt(encrypted, "MatKhau@123")
        assertArrayEquals(plain, decrypted)
    }

    @Test
    fun `isEncrypted returns false for plain zip or short bytes`() {
        assertFalse(BackupCrypto.isEncrypted(byteArrayOf(0x50, 0x4B, 0x03, 0x04)))
        assertFalse(BackupCrypto.isEncrypted("hello".toByteArray()))
    }

    @Test(expected = BackupInvalidPasswordException::class)
    fun `decrypt throws BackupInvalidPasswordException on wrong password`() {
        val encrypted = BackupCrypto.encrypt("secret".toByteArray(), "correct-pwd")
        BackupCrypto.decrypt(encrypted, "wrong-pwd")
    }

    @Test(expected = BackupPasswordRequiredException::class)
    fun `decrypt throws BackupPasswordRequiredException on empty password`() {
        val encrypted = BackupCrypto.encrypt("secret".toByteArray(), "correct-pwd")
        BackupCrypto.decrypt(encrypted, "")
    }
}
