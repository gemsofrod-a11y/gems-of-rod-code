package fr.gemsofrod.assistant.auth

import android.accounts.Account
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Connexion Gmail directement dans l'app, par la connexion Google intégrée
 * au téléphone (Google Identity Services, `AuthorizationClient`).
 *
 * Remplace AppAuth le 13/12/2026 : Google ne propose plus le « schéma d'URI
 * personnalisé » sur les nouveaux clients OAuth Android, dont AppAuth avait
 * besoin pour revenir dans l'app. Ici, Google reconnaît l'app à son nom de
 * package et à l'empreinte SHA-1 de sa clé de signature (déclarés dans le
 * client OAuth « Android » de Google Cloud) : aucun ID client ni redirection
 * à gérer dans le code, aucun jeton à stocker. Les services Google Play
 * gardent l'autorisation et renouvellent eux-mêmes le jeton d'accès, y
 * compris en tâche de fond pour le tri automatique.
 */
class GoogleAuthManager(
    context: Context,
    private val tokenStore: TokenStore,
) {
    private val client = Identity.getAuthorizationClient(context.applicationContext)

    /** Connecté = un compte Google a autorisé Gmail ; son adresse est gardée
     * pour redemander un jeton à ce compte-là sans rien afficher. */
    val isSignedIn: Boolean
        get() = !tokenStore.googleAccountEmail.isNullOrBlank()

    private fun request(account: String?): AuthorizationRequest {
        val builder = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(GMAIL_SCOPE)))
        if (!account.isNullOrBlank()) builder.setAccount(Account(account, "com.google"))
        return builder.build()
    }

    /** Première étape de la connexion. Renvoie l'écran Google à afficher
     * (choix du compte, accord pour Gmail), ou null si l'accès était déjà
     * accordé : la connexion est alors terminée. */
    suspend fun beginSignIn(): PendingIntent? {
        val result = client.authorize(request(null)).await()
        if (result.hasResolution()) return result.pendingIntent
        finish(result)
        return null
    }

    /** À appeler avec l'Intent reçu au retour de l'écran Google. */
    suspend fun handleSignInResult(data: Intent?): Result<Unit> = runCatching {
        if (data == null) error("Connexion annulée.")
        finish(client.getAuthorizationResultFromIntent(data))
    }

    private suspend fun finish(result: AuthorizationResult) {
        val token = result.accessToken ?: error("Google n'a pas donné d'accès à Gmail.")
        tokenStore.googleAccountEmail = gmailAddress(token)
    }

    /** Adresse du compte autorisé, lue dans Gmail lui-même (sans demander
     * d'autre autorisation que Gmail). */
    private suspend fun gmailAddress(token: String): String = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("https://gmail.googleapis.com/gmail/v1/users/me/profile")
            .header("Authorization", "Bearer $token")
            .build()
        OkHttpClient().newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) error("Gmail a refusé l'accès (${resp.code}).")
            JSONObject(body).getString("emailAddress")
        }
    }

    /** Jeton d'accès valide pour un appel Gmail, renouvelé par les services
     * Google Play, sans rien afficher. Lève une exception si l'autorisation
     * a été retirée : il faut alors se reconnecter dans Réglages. */
    suspend fun getFreshAccessToken(): String {
        val account = tokenStore.googleAccountEmail
            ?: throw IllegalStateException("Pas connecté à Google.")
        val result = client.authorize(request(account)).await()
        if (result.hasResolution()) {
            throw IllegalStateException("Accès Gmail à renouveler : reconnectez-vous dans Réglages.")
        }
        return result.accessToken ?: throw IllegalStateException("Jeton d'accès indisponible.")
    }

    fun signOut() {
        tokenStore.clearAuthState()
    }

    fun dispose() {}

    companion object {
        const val GMAIL_SCOPE = "https://www.googleapis.com/auth/gmail.modify"
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
    addOnCanceledListener { cont.cancel() }
}
