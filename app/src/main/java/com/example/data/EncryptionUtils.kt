package com.example.data

import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptionUtils {

    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    private const val KEY_ALGORITHM = "AES"

    /**
     * Generates a 256-bit AES key from a string password using SHA-256.
     */
    private fun deriveKey(password: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val keyBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(keyBytes, KEY_ALGORITHM)
    }

    /**
     * Generates an initialization vector (IV) from the password for simplicity
     * and reproducibility, ensuring we don't need to distribute a separate IV.
     */
    private fun deriveIv(password: String): IvParameterSpec {
        val digest = MessageDigest.getInstance("MD5")
        val ivBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return IvParameterSpec(ivBytes)
    }

    /**
     * Encrypts a string of text using AES-256 with the provided password.
     */
    fun encrypt(data: String, password: String): String {
        return try {
            val secretKey = deriveKey(password)
            val ivSpec = deriveIv(password)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
            val encryptedBytes = cipher.doFinal(data.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
        } catch (e: Exception) {
            throw RuntimeException("Encryption failed: ${e.localizedMessage}")
        }
    }

    /**
     * Decrypts an AES-256 encrypted base64 string using the provided password.
     */
    fun decrypt(encryptedBase64: String, password: String): String {
        return try {
            val secretKey = deriveKey(password)
            val ivSpec = deriveIv(password)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)
            val decodedBytes = Base64.decode(encryptedBase64, Base64.DEFAULT)
            val decryptedBytes = cipher.doFinal(decodedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            throw RuntimeException("Decryption failed. Please check your security password.")
        }
    }
}
