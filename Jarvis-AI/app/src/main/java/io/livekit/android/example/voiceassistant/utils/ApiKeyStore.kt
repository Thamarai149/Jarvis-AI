package io.livekit.android.example.voiceassistant.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object ApiKeyStore {
    // Legacy (plain) prefs used for non-sensitive settings — keep for migration
    private const val LEGACY_PREFS = "jarvis_prefs"
    // Secure prefs file for encrypted storage of secrets
    private const val SECURE_PREFS = "jarvis_secure_prefs"
    private const val KEY_GEMINI = "gemini_api_key"

    private fun getEncryptedPrefs(ctx: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(ctx)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            ctx,
            SECURE_PREFS,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun setApiKey(ctx: Context, key: String) {
        // write to encrypted prefs and remove legacy plain value (if present)
        val enc = getEncryptedPrefs(ctx)
        enc.edit().putString(KEY_GEMINI, key).apply()
        ctx.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE).edit().remove(KEY_GEMINI).apply()
    }

    fun getApiKey(ctx: Context): String? {
        // if a legacy plain key exists in `LEGACY_PREFS`, migrate it once to encrypted prefs
        val legacy = ctx.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
        val legacyKey = legacy.getString(KEY_GEMINI, null)
        if (!legacyKey.isNullOrEmpty()) {
            val enc = getEncryptedPrefs(ctx)
            enc.edit().putString(KEY_GEMINI, legacyKey).apply()
            legacy.edit().remove(KEY_GEMINI).apply()
            return legacyKey
        }

        val enc = getEncryptedPrefs(ctx)
        return enc.getString(KEY_GEMINI, null)
    }
}
