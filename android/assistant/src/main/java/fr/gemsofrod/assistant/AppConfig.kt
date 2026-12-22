package fr.gemsofrod.assistant

/** Identifiants OAuth Google de l'app — à remplacer une fois le client OAuth
 * de type "Android" créé dans Google Cloud Console (voir README.md). Un ID
 * client Android est un identifiant PUBLIC (pas de secret associé, PKCE
 * uniquement) : le mettre en dur dans le code source ne pose pas de
 * problème de sécurité, contrairement à un secret client "Web"/"Desktop".
 */
object AppConfig {
    // Renseigné une seule fois dans build.gradle.kts (googleOAuthClientId).
    const val GOOGLE_OAUTH_CLIENT_ID = BuildConfig.GOOGLE_OAUTH_CLIENT_ID

    /** Faux tant que l'ID client Google n'a pas été renseigné. */
    val isGoogleConfigured: Boolean get() = !GOOGLE_OAUTH_CLIENT_ID.startsWith("REMPLACER_MOI")

    /** Conversation avec Saphir (voix, devis) : le modèle le plus capable. */
    const val ANTHROPIC_MODEL = "claude-opus-4-8"

    /** Tri automatique des emails : petit modèle, bien moins cher, suffisant
     * pour classer un email (choix de Sébastien le 13/12/2026). Les cas
     * évidents sont tranchés avant, gratuitement, par triage/FreeRules.kt. */
    const val TRIAGE_MODEL = "claude-haiku-5-5"
}
