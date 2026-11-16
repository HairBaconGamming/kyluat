package com.cainghien.companion

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class DevicePair(val baseUrl: String, val token: String)

class SecureStore(context: Context) {
    private val prefs = context.getSharedPreferences("secure", Context.MODE_PRIVATE)
    private val alias = "cainghien_pair_key"

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = store.getEntry(alias, null) as? KeyStore.SecretKeyEntry
        if (existing != null) {
            return existing.secretKey
        }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(payload: String): String? {
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key())
            val body = Base64.encodeToString(cipher.doFinal(payload.toByteArray()), Base64.NO_WRAP)
            val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            "$iv:$body"
        } catch (error: Exception) {
            null
        }
    }

    private fun decrypt(raw: String): String? {
        return try {
            val parts = raw.split(":")
            if (parts.size != 2) return null
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                key(),
                GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP))
            )
            String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)))
        } catch (error: Exception) {
            null
        }
    }

    fun save(pair: DevicePair): Boolean {
        val payload = JSONObject().put("base", pair.baseUrl).put("token", pair.token).toString()
        val raw = encrypt(payload) ?: return false
        return prefs.edit().putString("pair", raw).commit()
    }

    fun load(): DevicePair? {
        val raw = prefs.getString("pair", null) ?: return null
        val text = decrypt(raw) ?: return null
        return try {
            val json = JSONObject(text)
            DevicePair(json.getString("base"), json.getString("token"))
        } catch (error: Exception) {
            null
        }
    }

    fun clear() {
        prefs.edit().remove("pair").apply()
    }

    /** Tên kênh ntfy là chìa khoá đọc tin, nên giữ trong Keystore như mã ghép nối. */
    fun saveBuddy(topic: String): Boolean {
        val raw = encrypt(topic) ?: return false
        return prefs.edit().putString("buddy", raw).commit()
    }

    fun loadBuddy(): String? {
        val raw = prefs.getString("buddy", null) ?: return null
        return decrypt(raw)?.takeIf { it.isNotEmpty() }
    }

    fun clearBuddy() {
        prefs.edit().remove("buddy").apply()
    }
}