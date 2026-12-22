package com.toanbb.bankqrwidget.domain.logic

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class BackupPasswordRequiredException : IllegalStateException("Backup password required")
class BackupInvalidPasswordException(cause: Throwable? = null) :
    IllegalArgumentException("Invalid backup password", cause)

/**
 * Encrypts and decrypts backup archives using PBKDF2WithHmacSHA256 + AES-256-GCM.
 */
object BackupCrypto {
    private val MAGIC = byteArrayOf('B'.code.toByte(), 'Q'.code.toByte(), 'W'.code.toByte(), 'E'.code.toByte(), 'N'.code.toByte(), 'C'.code.toByte(), '1'.code.toByte(), 0)
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val KEY_BITS = 256
    private const val TAG_BITS = 128
    private const val PBKDF2_ITERATIONS = 100_000
    private val HEADER_BYTES = MAGIC.size + SALT_BYTES + IV_BYTES

    fun isEncrypted(data: ByteArray): Boolean {
        if (data.size < HEADER_BYTES) return false
        return MAGIC.indices.all { i -> data[i] == MAGIC[i] }
    }

    fun encrypt(plainBytes: ByteArray, password: String): ByteArray {
        require(password.isNotEmpty()) { "Password must not be empty" }
        val rng = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also(rng::nextBytes)
        val iv = ByteArray(IV_BYTES).also(rng::nextBytes)
        val key = deriveKey(password, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plainBytes)

        return ByteArray(HEADER_BYTES + ciphertext.size).apply {
            System.arraycopy(MAGIC, 0, this, 0, MAGIC.size)
            System.arraycopy(salt, 0, this, MAGIC.size, SALT_BYTES)
            System.arraycopy(iv, 0, this, MAGIC.size + SALT_BYTES, IV_BYTES)
            System.arraycopy(ciphertext, 0, this, HEADER_BYTES, ciphertext.size)
        }
    }

    fun decrypt(encryptedBytes: ByteArray, password: String): ByteArray {
        if (!isEncrypted(encryptedBytes)) {
            throw IllegalArgumentException("Not an encrypted BankQRWidget backup")
        }
        if (password.isEmpty()) {
            throw BackupPasswordRequiredException()
        }
        val salt = encryptedBytes.copyOfRange(MAGIC.size, MAGIC.size + SALT_BYTES)
        val iv = encryptedBytes.copyOfRange(MAGIC.size + SALT_BYTES, HEADER_BYTES)
        val ciphertext = encryptedBytes.copyOfRange(HEADER_BYTES, encryptedBytes.size)
        val key = deriveKey(password, salt)

        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
            cipher.doFinal(ciphertext)
        } catch (e: Exception) {
            throw BackupInvalidPasswordException(e)
        }
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val encoded = factory.generateSecret(spec).encoded
            SecretKeySpec(encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }
}
