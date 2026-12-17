package com.sickrager.nativewebapp.backup

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import org.bouncycastle.crypto.generators.Argon2BytesGenerator
import org.bouncycastle.crypto.params.Argon2Parameters
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

data class BackupKdfParams(
    val algorithm: String,
    val memoryKb: Int,
    val iterations: Int,
    val parallelism: Int
)

data class BackupEnvelope(
    val format: String,
    val version: Int,
    val kdf: BackupKdfParams,
    val salt: String,
    val iv: String,
    val data: String
)

open class BackupCryptoException(message: String, cause: Throwable? = null) : Exception(message, cause)

class WrongBackupPasswordException : BackupCryptoException("wrong password or corrupted backup")

/**
 * Password-based encryption for the full backup (refs #273).
 *
 * Key derivation: Argon2id via Bouncy Castle (pure Java, no native libraries),
 * parameters stored in the file so future migrations stay readable.
 * Encryption: AES-256-GCM via the platform javax.crypto stack, no custom
 * cryptography. The envelope is a JSON header with Base64 payload fields.
 */
object BackupCrypto {

    const val ENVELOPE_FORMAT = "NativeWebApp-Backup"
    const val ENVELOPE_VERSION = 1
    const val ARGON2_ALGORITHM = "Argon2id"

    // OWASP 2024 recommendation class for Argon2id; 64 MB memory keeps
    // offline brute force expensive while staying fluent on current devices.
    const val ARGON2_MEMORY_KB = 65536
    const val ARGON2_ITERATIONS = 3
    const val ARGON2_PARALLELISM = 4
    const val ARGON2_SALT_BYTES = 16
    const val GCM_IV_BYTES = 12
    const val GCM_TAG_BITS = 128
    const val KEY_BYTES = 32

    private val gson: Gson = GsonBuilder().disableHtmlEscaping().create()
    private val random = SecureRandom()

    fun encrypt(plaintext: ByteArray, password: CharArray): ByteArray {
        val salt = ByteArray(ARGON2_SALT_BYTES).also { random.nextBytes(it) }
        val iv = ByteArray(GCM_IV_BYTES).also { random.nextBytes(it) }
        val key = deriveKey(password, salt, ARGON2_MEMORY_KB, ARGON2_ITERATIONS, ARGON2_PARALLELISM)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plaintext)
        val envelope = BackupEnvelope(
            ENVELOPE_FORMAT,
            ENVELOPE_VERSION,
            BackupKdfParams(ARGON2_ALGORITHM, ARGON2_MEMORY_KB, ARGON2_ITERATIONS, ARGON2_PARALLELISM),
            Base64.getEncoder().encodeToString(salt),
            Base64.getEncoder().encodeToString(iv),
            Base64.getEncoder().encodeToString(ciphertext)
        )
        return gson.toJson(envelope).toByteArray(Charsets.UTF_8)
    }

    fun decrypt(payload: ByteArray, password: CharArray): ByteArray {
        val envelope = try {
            gson.fromJson(String(payload, Charsets.UTF_8), BackupEnvelope::class.java)
        } catch (e: Exception) {
            throw BackupCryptoException("not a NativeWebApp backup file", e)
        } ?: throw BackupCryptoException("empty backup file")
        if (envelope.format != ENVELOPE_FORMAT) {
            throw BackupCryptoException("unexpected backup format: " + envelope.format)
        }
        val kdf = envelope.kdf ?: throw BackupCryptoException("backup file has no kdf parameters")
        if (kdf.algorithm != ARGON2_ALGORITHM) {
            throw BackupCryptoException("unsupported kdf algorithm: " + kdf.algorithm)
        }
        try {
            val salt = Base64.getDecoder().decode(envelope.salt)
            val iv = Base64.getDecoder().decode(envelope.iv)
            val ciphertext = Base64.getDecoder().decode(envelope.data)
            val key = deriveKey(password, salt, kdf.memoryKb, kdf.iterations, kdf.parallelism)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
            return cipher.doFinal(ciphertext)
        } catch (e: GeneralSecurityException) {
            throw WrongBackupPasswordException()
        } catch (e: IllegalArgumentException) {
            throw BackupCryptoException("corrupted backup payload", e)
        }
    }

    internal fun deriveKey(
        password: CharArray,
        salt: ByteArray,
        memoryKb: Int,
        iterations: Int,
        parallelism: Int
    ): ByteArray {
        val params = Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
            .withVersion(Argon2Parameters.ARGON2_VERSION_13)
            .withIterations(iterations)
            .withMemoryAsKB(memoryKb)
            .withParallelism(parallelism)
            .withSalt(salt)
            .build()
        val generator = Argon2BytesGenerator()
        generator.init(params)
        val out = ByteArray(KEY_BYTES)
        generator.generateBytes(password.concatToString().toByteArray(Charsets.UTF_8), out)
        return out
    }
}
