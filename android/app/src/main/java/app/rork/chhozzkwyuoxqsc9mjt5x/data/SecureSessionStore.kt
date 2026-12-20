package app.rork.chhozzkwyuoxqsc9mjt5x.data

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

/**
 * Keeps the session encrypted with an Android Keystore key so login persists across launches.
 * Mirrors ios/.../Services/KeychainStore.swift.
 */
class SecureSessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("session_store", Context.MODE_PRIVATE)

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build(),
        )
        return gen.generateKey()
    }

    fun load(): AuthSession? = try {
        val raw = prefs.getString("session", null) ?: return null
        val bytes = Base64.decode(raw, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        val o = JSONObject(String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8))
        AuthSession(o.getString("a"), o.getString("r"), o.getLong("e"), o.getString("u"), o.getString("m"))
    } catch (_: Exception) {
        clear()
        null
    }

    fun save(s: AuthSession) {
        try {
            val json = JSONObject().put("a", s.accessToken).put("r", s.refreshToken)
                .put("e", s.expiresAtMs).put("u", s.userId).put("m", s.email).toString()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key())
            val out = cipher.iv + cipher.doFinal(json.toByteArray(Charsets.UTF_8))
            prefs.edit().putString("session", Base64.encodeToString(out, Base64.NO_WRAP)).apply()
        } catch (_: Exception) {
            clear()
        }
    }

    fun clear() {
        prefs.edit().remove("session").apply()
    }

    private companion object {
        const val ALIAS = "creative_movie_studio_session"
    }
}
