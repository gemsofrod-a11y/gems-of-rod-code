package fr.gemsofrod.assistant

import android.app.Application
import android.app.PendingIntent
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.gemsofrod.assistant.ai.AnthropicApiException
import fr.gemsofrod.assistant.ai.AnthropicClient
import fr.gemsofrod.assistant.ai.SaphirAgent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import fr.gemsofrod.assistant.auth.GoogleAuthManager
import fr.gemsofrod.assistant.auth.TokenStore
import fr.gemsofrod.assistant.data.LocalStore
import fr.gemsofrod.assistant.data.PendingAction
import fr.gemsofrod.assistant.gmail.GmailClient
import fr.gemsofrod.assistant.triage.TriageScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/** Message de confirmation sous un champ de clé : `ok` vert, sinon rouge,
 * `checking` pendant la vérification. */
data class KeyStatus(val text: String, val ok: Boolean, val checking: Boolean = false)

data class ChatLine(val fromUser: Boolean, val text: String)

data class AssistantUiState(
    val isSignedIn: Boolean = false,
    val hasApiKey: Boolean = false,
    val isConfigured: Boolean = false,
    val anthropicApiKey: String = "",
    val virusTotalApiKey: String = "",
    /** Résultat du dernier enregistrement de clé, affiché sous le bouton. */
    val apiKeyStatus: KeyStatus? = null,
    val virusTotalKeyStatus: KeyStatus? = null,
    val transcript: List<ChatLine> = emptyList(),
    val isBusy: Boolean = false,
    val error: String? = null,
    val pendingItems: List<PendingAction> = emptyList(),
    val pendingCount: Int = 0,
)

/** Tout tourne désormais directement sur le téléphone : plus d'appel à un
 * serveur distant. GoogleAuthManager gère la connexion Gmail, SaphirAgent
 * appelle l'API Anthropic directement avec la clé enregistrée dans
 * Réglages, LocalStore remplace la base SQLite du serveur.
 */
class AssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenStore = TokenStore(application)
    private val localStore = LocalStore(application)
    private val authManager = GoogleAuthManager(application, tokenStore)
    private val gmailClient = GmailClient(authManager)
    private val saphirAgent = SaphirAgent(
        context = application,
        gmailClient = gmailClient,
        localStore = localStore,
        apiKeyProvider = { tokenStore.anthropicApiKey },
        virusTotalKeyProvider = { tokenStore.virusTotalApiKey },
    )

    private val sessionId = UUID.randomUUID().toString()

    private val _state = MutableStateFlow(AssistantUiState())
    val state: StateFlow<AssistantUiState> = _state

    var onSpeakReply: ((String) -> Unit)? = null

    init {
        refreshConfigState()
        if (_state.value.isSignedIn) TriageScheduler.schedule(application)
        if (_state.value.isSignedIn) refreshPendingDigest()
    }

    private fun refreshConfigState() {
        val signedIn = authManager.isSignedIn
        val apiKey = tokenStore.anthropicApiKey
        _state.update {
            it.copy(
                isSignedIn = signedIn,
                hasApiKey = apiKey.isNotBlank(),
                isConfigured = signedIn && apiKey.isNotBlank(),
                anthropicApiKey = apiKey,
                virusTotalApiKey = tokenStore.virusTotalApiKey,
            )
        }
    }

    /** Lance la connexion Google : `showGoogleScreen` reçoit l'écran Google à
     * afficher (choix du compte, accord pour Gmail) s'il y en a un. */
    fun startSignIn(showGoogleScreen: (PendingIntent) -> Unit) {
        viewModelScope.launch {
            runCatching { authManager.beginSignIn() }
                .onSuccess { screen -> if (screen != null) showGoogleScreen(screen) else afterSignIn() }
                .onFailure { e -> _state.update { it.copy(error = "Connexion Google échouée : ${e.message}") } }
        }
    }

    fun handleSignInResult(data: Intent?) {
        viewModelScope.launch {
            authManager.handleSignInResult(data).onFailure { e ->
                _state.update { it.copy(error = "Connexion Google échouée : ${e.message}") }
            }
            afterSignIn()
        }
    }

    private fun afterSignIn() {
        refreshConfigState()
        if (_state.value.isSignedIn) TriageScheduler.schedule(getApplication())
        if (_state.value.isSignedIn) refreshPendingDigest()
    }

    fun signOut() {
        authManager.signOut()
        TriageScheduler.cancel(getApplication())
        refreshConfigState()
    }

    fun saveVirusTotalKey(key: String) {
        tokenStore.virusTotalApiKey = key
        refreshConfigState()
        _state.update {
            it.copy(
                virusTotalKeyStatus = if (key.isBlank()) KeyStatus("Clé VirusTotal retirée.", ok = true)
                else KeyStatus("✓ Clé VirusTotal enregistrée.", ok = true)
            )
        }
    }

    /** Enregistre la clé Anthropic puis la vérifie par un tout petit appel
     * (1 jeton au modèle le moins cher, coût négligeable) : Sébastien voit
     * tout de suite si la clé est bonne et s'il reste du crédit — avant,
     * rien ne s'affichait et on croyait que l'enregistrement avait échoué. */
    fun saveApiKey(apiKey: String) {
        val key = apiKey.trim()
        tokenStore.anthropicApiKey = key
        refreshConfigState()
        if (key.isBlank()) {
            _state.update { it.copy(apiKeyStatus = KeyStatus("Clé retirée.", ok = true)) }
            return
        }
        if (!key.startsWith("sk-ant-")) {
            _state.update {
                it.copy(apiKeyStatus = KeyStatus("Enregistrée, mais une clé Anthropic commence par « sk-ant- » : vérifiez le copier-coller.", ok = false))
            }
            return
        }
        if (_state.value.isConfigured) {
            TriageScheduler.schedule(getApplication())
            refreshPendingDigest()
        }
        _state.update { it.copy(apiKeyStatus = KeyStatus("✓ Clé enregistrée. Vérification auprès d'Anthropic…", ok = true, checking = true)) }
        viewModelScope.launch {
            val status = try {
                withContext(Dispatchers.IO) {
                    AnthropicClient.createMessage(
                        apiKey = key,
                        model = AppConfig.TRIAGE_MODEL,
                        system = "Réponds « ok ».",
                        messages = JSONArray().put(JSONObject().put("role", "user").put("content", "ok")),
                        maxTokens = 1,
                    )
                }
                KeyStatus("✓ Clé enregistrée et valide. Saphir est prête.", ok = true)
            } catch (e: AnthropicApiException) {
                val msg = e.message.orEmpty().lowercase()
                when {
                    e.statusCode == 401 -> KeyStatus("Clé enregistrée, mais Anthropic la refuse : recopiez-la ou créez-en une nouvelle.", ok = false)
                    "credit" in msg || "billing" in msg -> KeyStatus("Clé valide, mais il n'y a plus de crédit sur le compte Anthropic : ajoutez-en dans « Billing ».", ok = false)
                    e.statusCode == 403 -> KeyStatus("Clé enregistrée, mais ce compte n'a pas accès à l'API (${e.statusCode}).", ok = false)
                    else -> KeyStatus("✓ Clé enregistrée. Anthropic n'a pas pu confirmer pour l'instant (${e.statusCode}) : réessayez plus tard.", ok = true)
                }
            } catch (e: Exception) {
                KeyStatus("✓ Clé enregistrée. Vérification impossible sans internet pour l'instant.", ok = true)
            }
            _state.update { it.copy(apiKeyStatus = status) }
        }
    }

    /** Demande à Saphir. `speak` : réponse lue à voix haute (demande dictée) ;
     * une demande écrite reçoit une réponse écrite seulement. */
    fun sendVoiceText(text: String, speak: Boolean = true) {
        if (!_state.value.isConfigured) {
            _state.update {
                it.copy(error = "Connectez-vous à Google et renseignez votre clé Anthropic dans Réglages.")
            }
            return
        }
        _state.update { it.copy(transcript = it.transcript + ChatLine(true, text), isBusy = true, error = null) }
        viewModelScope.launch {
            try {
                // Réseau (Anthropic, Gmail) et fichiers : jamais sur le fil de
                // l'écran — Android l'interdit (NetworkOnMainThreadException,
                // affichée « Erreur : null » avant le 13/12/2026).
                val result = withContext(Dispatchers.IO) { saphirAgent.handleTurn(text, sessionId) }
                _state.update { it.copy(transcript = it.transcript + ChatLine(false, result.reply), isBusy = false) }
                if (speak) onSpeakReply?.invoke(result.reply)
                refreshPendingDigest()
            } catch (e: Exception) {
                // La question reste dans la conversation, avec la raison en clair.
                val why = explain(e)
                _state.update {
                    it.copy(transcript = it.transcript + ChatLine(false, "⚠ $why"), isBusy = false)
                }
            }
        }
    }

    fun refreshPendingDigest() {
        viewModelScope.launch {
            try {
                val (pending, pendingCount) = withContext(Dispatchers.IO) {
                    localStore.listPending() to localStore.countTodayActions().second
                }
                _state.update { it.copy(pendingItems = pending, pendingCount = pendingCount) }
            } catch (_: Exception) {
                // Le résumé n'est qu'indicatif ; on ne bloque pas l'UI en cas d'échec.
            }
        }
    }

    fun approvePending(id: String, editedReply: String?) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { saphirAgent.resolvePendingAction(id, "approve", editedReply) }
                refreshPendingDigest()
            } catch (e: Exception) {
                _state.update { it.copy(error = "Impossible d'approuver : ${explain(e)}") }
            }
        }
    }

    fun rejectPending(id: String) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { saphirAgent.resolvePendingAction(id, "reject", null) }
                refreshPendingDigest()
            } catch (e: Exception) {
                _state.update { it.copy(error = "Impossible de rejeter : ${explain(e)}") }
            }
        }
    }

    /** Raison d'un échec en français clair, jamais « null ». */
    private fun explain(e: Exception): String {
        val msg = e.message.orEmpty()
        return when {
            e is AnthropicApiException && e.statusCode == 401 -> "Anthropic refuse la clé : changez-la dans Réglages."
            e is AnthropicApiException && ("credit" in msg.lowercase() || "billing" in msg.lowercase()) ->
                "Plus de crédit sur le compte Anthropic : ajoutez-en sur console.anthropic.com (Billing)."
            e is AnthropicApiException && (e.statusCode == 429 || e.statusCode == 529) ->
                "Anthropic est surchargé pour le moment : réessayez dans une minute."
            e is AnthropicApiException -> "Anthropic a répondu une erreur (${e.statusCode}) : $msg"
            e is java.net.UnknownHostException || e is java.net.SocketTimeoutException || e is java.net.ConnectException ->
                "Pas de connexion internet, ou réseau trop lent : réessayez."
            "Gmail" in msg || "Google" in msg || "connect" in msg.lowercase() -> msg
            msg.isNotBlank() -> "Un problème est survenu : $msg"
            else -> "Un problème est survenu (${e.javaClass.simpleName})."
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    override fun onCleared() {
        authManager.dispose()
        super.onCleared()
    }
}
