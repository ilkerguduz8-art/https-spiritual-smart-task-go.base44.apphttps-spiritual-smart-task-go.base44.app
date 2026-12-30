package com.ilker.shieldfive

import android.content.SharedPreferences
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PinCredentials {
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    @JvmStatic
    fun save(prefs: SharedPreferences, pin: String): String {
        val salt = ByteArray(SALT_BYTES).also(SecureRandom()::nextBytes)
        val hash = derive(pin, salt)
        prefs.edit()
            .putString("pin_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("pin_hash", hash)
            .remove("pin")
            .apply()
        return hash
    }

    @JvmStatic
    fun verify(prefs: SharedPreferences, pin: String): String? {
        val expected = prefs.getString("pin_hash", null)
        val saltValue = prefs.getString("pin_salt", null)

        if (expected != null && saltValue != null) {
            val salt = Base64.decode(saltValue, Base64.NO_WRAP)
            return if (MessageDigest.isEqual(decodeHex(derive(pin, salt)), decodeHex(expected))) {
                expected
            } else {
                null
            }
        }

        val legacyHash = legacyHash(pin)
        val matchesLegacyHash = expected != null &&
            MessageDigest.isEqual(legacyHash.toByteArray(Charsets.UTF_8), expected.toByteArray(Charsets.UTF_8))
        val legacyPin = prefs.getString("pin", null)
        if (matchesLegacyHash || legacyPin == pin) return save(prefs, pin)
        return null
    }

    @JvmStatic
    fun legacyHash(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun derive(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
                .joinToString("") { "%02x".format(it) }
        } finally {
            spec.clearPassword()
        }
    }

    private fun decodeHex(value: String): ByteArray {
        require(value.length % 2 == 0) { "Invalid PIN hash encoding" }
        return ByteArray(value.length / 2) { index ->
            value.substring(index * 2, index * 2 + 2).toInt(16).toByte()
        }
    }
}
