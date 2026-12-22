package fr.gemsofrod.assistant.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** Stockage chiffré (Android Keystore) des secrets de l'app : l'état
 * du compte Google connecté et
 * la clé API Anthropic. Remplace les variables d'environnement du serveur
 * (GOOGLE_TOKEN_JSON, ANTHROPIC_API_KEY) — tout reste sur le téléphone.
 */
class TokenStore(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "assistant_secrets",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    /** Adresse du compte Google qui a autorisé Gmail (les jetons eux-mêmes
     * sont gardés par les services Google Play, pas par l'app). */
    var googleAccountEmail: String?
        get() = prefs.getString(KEY_GOOGLE_ACCOUNT, null)
        set(value) = prefs.edit().putString(KEY_GOOGLE_ACCOUNT, value).apply()

    var anthropicApiKey: String
        get() = prefs.getString(KEY_ANTHROPIC_KEY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_ANTHROPIC_KEY, value.trim()).apply()

    /** Clé VirusTotal (gratuite, optionnelle) pour le second avis antivirus
     * de l'analyse de sécurité — voir security/VirusTotalClient.kt. */
    var virusTotalApiKey: String
        get() = prefs.getString(KEY_VIRUSTOTAL_KEY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_VIRUSTOTAL_KEY, value.trim()).apply()

    fun clearAuthState() {
        prefs.edit().remove(KEY_GOOGLE_ACCOUNT).remove(KEY_AUTH_STATE).apply()
    }

    companion object {
        private const val KEY_AUTH_STATE = "google_auth_state" // ancien état AppAuth, effacé
        private const val KEY_GOOGLE_ACCOUNT = "google_account_email"
        private const val KEY_ANTHROPIC_KEY = "anthropic_api_key"
        private const val KEY_VIRUSTOTAL_KEY = "virustotal_api_key"
    }
}
