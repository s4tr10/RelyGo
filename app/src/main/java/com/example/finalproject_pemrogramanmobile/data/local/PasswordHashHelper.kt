package com.example.finalproject_pemrogramanmobile.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Password hashing and verification using PBKDF2-HMAC-SHA256 with legacy SHA-256 verification. */
object PasswordHashHelper {

    private const val PREFIX = "pbkdf2_sha256"
    private const val DEFAULT_ITERATIONS = 65_536
    private const val KEY_LENGTH_BITS = 256
    private val secureRandom = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytes.toHex()
    }

    fun hashPassword(salt: String, password: String): String {
        val hex = pbkdf2Hex(salt, password, DEFAULT_ITERATIONS)
        return "$PREFIX:$DEFAULT_ITERATIONS:$hex"
    }

    fun verifyPassword(salt: String, password: String, storedHash: String): Boolean {
        if (storedHash.isBlank()) return false
        val actual = if (storedHash.startsWith("$PREFIX:")) {
            val parts = storedHash.split(':')
            if (parts.size != 3) return false
            val iterations = parts[1].toIntOrNull()?.coerceIn(1000, 500_000) ?: return false
            "$PREFIX:$iterations:${pbkdf2Hex(salt, password, iterations)}"
        } else {
            legacySha256(salt, password)
        }
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            storedHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun needsUpgrade(storedHash: String): Boolean = !storedHash.startsWith("$PREFIX:")

    private fun pbkdf2Hex(salt: String, password: String, iterations: Int): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            salt.toByteArray(Charsets.UTF_8),
            iterations,
            KEY_LENGTH_BITS
        )
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded.toHex()
        } finally {
            spec.clearPassword()
        }
    }

    private fun legacySha256(salt: String, password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return digest.toHex()
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
