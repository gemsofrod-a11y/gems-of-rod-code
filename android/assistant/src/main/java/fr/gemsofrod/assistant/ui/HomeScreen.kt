package fr.gemsofrod.assistant.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.gemsofrod.assistant.AssistantUiState
import fr.gemsofrod.assistant.ChatLine

/** Écran principal : conversation avec Saphir, à la voix OU par écrit
 * (demande de Sébastien du 13/12/2026 : pouvoir écrire quand on ne peut
 * pas parler). Le champ en bas sert aux deux : vide, le bouton est le micro ;
 * dès qu'on tape, il devient « envoyer ». Une demande écrite reçoit une
 * réponse écrite, sans voix (on ne peut pas parler, on ne veut sans doute
 * pas non plus que le téléphone parle). */
@Composable
fun HomeScreen(
    state: AssistantUiState,
    onMicClick: () -> Unit,
    onSendText: (String) -> Unit,
    onOpenPending: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf("") }
    val keyboard = LocalSoftwareKeyboardController.current
    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty() || state.isBusy) return
        onSendText(t)
        draft = ""
        keyboard?.hide()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Saphir.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Header(state.pendingCount, onOpenPending, onOpenSettings)

        if (!state.isConfigured) {
            Notice(
                if (!state.isSignedIn) "Connectez Gmail dans Réglages pour que Saphir lise vos emails."
                else "Ajoutez la clé Anthropic dans Réglages pour discuter avec Saphir.",
                onClick = onOpenSettings,
            )
        }
        if (state.pendingCount > 0) {
            Notice(
                "${state.pendingCount} email${if (state.pendingCount > 1) "s attendent" else " attend"} votre décision",
                onClick = onOpenPending,
                gold = true,
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (state.transcript.isEmpty() && !state.isBusy) {
                Welcome(onSuggestion = { send(it) })
            } else {
                Conversation(state.transcript, state.isBusy)
            }
        }

        Composer(
            draft = draft,
            onDraftChange = { draft = it },
            busy = state.isBusy,
            onSend = { send(draft) },
            onMic = onMicClick,
        )
    }
}

@Composable
private fun Header(pendingCount: Int, onOpenPending: () -> Unit, onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Gem(size = 40)
        Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
            Text("Saphir", style = MaterialTheme.typography.titleLarge, color = Saphir.Ivory)
            Text("GEMS OF ROD", style = MaterialTheme.typography.labelSmall, color = Saphir.Gold)
        }
        Box {
            IconButton(onClick = onOpenPending) {
                Icon(Icons.Filled.MarkEmailUnread, contentDescription = "Emails en attente", tint = Saphir.Muted)
            }
            if (pendingCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Saphir.Gold),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (pendingCount > 9) "9+" else "$pendingCount",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                        color = Color(0xFF1C1408),
                    )
                }
            }
        }
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Filled.Settings, contentDescription = "Réglages", tint = Saphir.Muted)
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Saphir.Line.copy(alpha = 0.6f)))
}

/** Pastille ronde saphir, emblème de l'assistante. */
@Composable
private fun Gem(size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Saphir.SapphireGlow)
            .border(1.dp, Saphir.Gold.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size((size * 0.5f).dp))
    }
}

@Composable
private fun Notice(text: String, onClick: () -> Unit, gold: Boolean = false) {
    val accent = if (gold) Saphir.Gold else Saphir.Sapphire
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = Saphir.Ivory,
            modifier = Modifier.padding(start = 12.dp).weight(1f),
        )
        Text("›", style = MaterialTheme.typography.titleLarge, color = accent)
    }
}

private val SUGGESTIONS = listOf(
    "Quoi de neuf dans ma boîte mail ?",
    "Quels emails attendent ma réponse ?",
    "Le dernier email avec des photos est-il sans danger ?",
    "Prépare un devis pour une demande reçue",
)

@Composable
private fun Welcome(onSuggestion: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Gem(size = 76)
        Spacer(Modifier.height(20.dp))
        Text("Bonjour Sébastien", style = MaterialTheme.typography.headlineMedium, color = Saphir.Ivory)
        Text(
            "Parlez-moi ou écrivez-moi : je lis vos emails, les trie et prépare vos réponses.",
            style = MaterialTheme.typography.bodyMedium,
            color = Saphir.Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
        )
        SUGGESTIONS.forEach { s ->
            Text(
                s,
                style = MaterialTheme.typography.bodyMedium,
                color = Saphir.Ivory,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Saphir.Surface.copy(alpha = 0.8f))
                    .border(1.dp, Saphir.Line, RoundedCornerShape(14.dp))
                    .clickable { onSuggestion(s) }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
            )
        }
    }
}

@Composable
private fun Conversation(lines: List<ChatLine>, busy: Boolean) {
    val listState = rememberLazyListState()
    val count = lines.size + if (busy) 1 else 0
    LaunchedEffect(count) { if (count > 0) listState.animateScrollToItem(count - 1) }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemsIndexed(lines) { _, line -> Bubble(line) }
        if (busy) item { Thinking() }
    }
}

@Composable
private fun Bubble(line: ChatLine) {
    val mine = line.fromUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        if (!mine) {
            Gem(size = 28)
            Spacer(Modifier.size(8.dp))
        }
        val shape = RoundedCornerShape(
            topStart = 18.dp, topEnd = 18.dp,
            bottomStart = if (mine) 18.dp else 4.dp,
            bottomEnd = if (mine) 4.dp else 18.dp,
        )
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .then(
                    if (mine) Modifier.background(Saphir.UserBubble).border(1.dp, Saphir.GoldDeep.copy(alpha = 0.5f), shape)
                    else Modifier.background(Saphir.Surface).border(1.dp, Saphir.Line, shape)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(
                line.text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (mine) Color(0xFFF3E6C8) else Saphir.Ivory,
            )
        }
    }
}

/** « Saphir réfléchit » : trois points qui s'allument tour à tour. */
@Composable
private fun Thinking() {
    val t = rememberInfiniteTransition(label = "thinking")
    val phase by t.animateFloat(0f, 3f, infiniteRepeatable(tween(1200), RepeatMode.Restart), label = "phase")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Gem(size = 28)
        Spacer(Modifier.size(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Saphir.Surface)
                .border(1.dp, Saphir.Line, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(3) { i ->
                val on = phase.toInt() == i
                Box(
                    Modifier
                        .size(8.dp)
                        .alpha(if (on) 1f else 0.35f)
                        .clip(CircleShape)
                        .background(Saphir.Sapphire),
                )
            }
        }
    }
}

@Composable
private fun Composer(
    draft: String,
    onDraftChange: (String) -> Unit,
    busy: Boolean,
    onSend: () -> Unit,
    onMic: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        TextField(
            value = draft,
            onValueChange = onDraftChange,
            placeholder = { Text("Écrire à Saphir…", color = Saphir.Muted) },
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(26.dp))
                .border(1.dp, Saphir.Line, RoundedCornerShape(26.dp)),
            maxLines = 5,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Send,
            ),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Saphir.Surface,
                unfocusedContainerColor = Saphir.Surface,
                disabledContainerColor = Saphir.Surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                cursorColor = Saphir.Gold,
                focusedTextColor = Saphir.Ivory,
                unfocusedTextColor = Saphir.Ivory,
            ),
        )
        Spacer(Modifier.size(10.dp))
        val writing = draft.isNotBlank()
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (busy) SolidColor(Saphir.SurfaceHigh) else Saphir.SapphireGlow)
                .border(1.dp, Saphir.Gold.copy(alpha = if (busy) 0.2f else 0.55f), CircleShape)
                .clickable(enabled = !busy) { if (writing) onSend() else onMic() },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = writing,
                transitionSpec = { (fadeIn() + scaleIn()) togetherWith (fadeOut() + scaleOut()) },
                label = "composer-button",
            ) { isWriting ->
                Icon(
                    if (isWriting) Icons.AutoMirrored.Filled.Send else Icons.Filled.Mic,
                    contentDescription = if (isWriting) "Envoyer" else "Parler",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}
