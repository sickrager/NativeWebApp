package com.sickrager.nativewebapp.backup

import com.google.gson.Gson
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCryptoTest {

    private val password = "correct horse battery staple".toCharArray()

    @Test
    fun roundTripRestoresPlaintext() {
        val plaintext = "{\"webApps\":[],\"globalSettings\":{}}".toByteArray(Charsets.UTF_8)
        val encrypted = BackupCrypto.encrypt(plaintext, password)
        val decrypted = BackupCrypto.decrypt(encrypted, password)
        assertArrayEquals(plaintext, decrypted)
    }

    @Test
    fun roundTripWorksWithNonAsciiPassword() {
        val plaintext = "payload".toByteArray(Charsets.UTF_8)
        val encrypted = BackupCrypto.encrypt(plaintext, "tästß-Paßwörd".toCharArray())
        val decrypted = BackupCrypto.decrypt(encrypted, "tästß-Paßwörd".toCharArray())
        assertArrayEquals(plaintext, decrypted)
    }

    @Test
    fun wrongPasswordThrowsWrongBackupPasswordException() {
        val encrypted = BackupCrypto.encrypt("payload".toByteArray(), password)
        assertThrows(
            WrongBackupPasswordException::class.java
        ) { BackupCrypto.decrypt(encrypted, "wrong password".toCharArray()) }
    }

    @Test
    fun envelopeContainsHeaderAndKdfParams() {
        val encrypted = BackupCrypto.encrypt("payload".toByteArray(), password)
        val envelope = Gson().fromJson(String(encrypted, Charsets.UTF_8), BackupEnvelope::class.java)
        assertEquals(BackupCrypto.ENVELOPE_FORMAT, envelope.format)
        assertEquals(BackupCrypto.ENVELOPE_VERSION, envelope.version)
        assertEquals(BackupCrypto.ARGON2_ALGORITHM, envelope.kdf.algorithm)
        assertEquals(BackupCrypto.ARGON2_MEMORY_KB, envelope.kdf.memoryKb)
        assertEquals(BackupCrypto.ARGON2_ITERATIONS, envelope.kdf.iterations)
        assertEquals(BackupCrypto.ARGON2_PARALLELISM, envelope.kdf.parallelism)
        assertEquals(BackupCrypto.ARGON2_SALT_BYTES, java.util.Base64.getDecoder().decode(envelope.salt).size)
        assertEquals(BackupCrypto.GCM_IV_BYTES, java.util.Base64.getDecoder().decode(envelope.iv).size)
        // The plaintext must never appear anywhere in the envelope.
        val asText = String(encrypted, Charsets.UTF_8)
        assertTrue(!asText.contains("payload"))
    }

    @Test
    fun everyEncryptionUsesFreshSaltAndIv() {
        val plaintext = "payload".toByteArray()
        val first = Gson().fromJson(
            String(BackupCrypto.encrypt(plaintext, password), Charsets.UTF_8),
            BackupEnvelope::class.java
        )
        val second = Gson().fromJson(
            String(BackupCrypto.encrypt(plaintext, password), Charsets.UTF_8),
            BackupEnvelope::class.java
        )
        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.iv, second.iv)
        assertNotEquals(first.data, second.data)
    }

    @Test
    fun tamperedCiphertextIsRejected() {
        val encrypted = BackupCrypto.encrypt("payload".toByteArray(), password)
        val envelope = Gson().fromJson(String(encrypted, Charsets.UTF_8), BackupEnvelope::class.java)
        val ciphertext = java.util.Base64.getDecoder().decode(envelope.data)
        ciphertext[ciphertext.size / 2] = (ciphertext[ciphertext.size / 2].toInt() xor 0x0F).toByte()
        val tampered = envelope.copy(
            data = java.util.Base64.getEncoder().encodeToString(ciphertext)
        )
        val tamperedBytes = Gson().toJson(tampered).toByteArray(Charsets.UTF_8)
        assertThrows(
            WrongBackupPasswordException::class.java
        ) { BackupCrypto.decrypt(tamperedBytes, password) }
    }

    @Test
    fun garbageInputThrowsBackupCryptoException() {
        assertThrows(
            BackupCryptoException::class.java
        ) { BackupCrypto.decrypt("this is not json".toByteArray(), password) }
        assertThrows(
            BackupCryptoException::class.java
        ) { BackupCrypto.decrypt("{\"format\":\"something-else\"}".toByteArray(), password) }
    }
}
