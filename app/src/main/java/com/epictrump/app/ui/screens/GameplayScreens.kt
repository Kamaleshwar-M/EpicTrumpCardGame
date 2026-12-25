package com.epictrump.app.ui.screens

import androidx.activity.compose.BackHandler
import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.epictrump.app.data.EpicTrumpCatalogue
import com.epictrump.app.domain.CharacterCard
import com.epictrump.app.domain.GameSession
import com.epictrump.app.domain.GameEngine
import com.epictrump.app.domain.GameMode
import com.epictrump.app.domain.MatchCompletionReason
import com.epictrump.app.domain.Phase
import com.epictrump.app.domain.PlayerStatus
import com.epictrump.app.domain.PlayerController
import com.epictrump.app.domain.RoundRecord
import com.epictrump.app.ui.EpicPalette

@Composable
fun GameplayScreen(
    session: GameSession,
    viewerPlayerId: String,
    connectionLabel: String = "DEMO DATA • synthetic values • not final",
    feedback: String? = null,
    onDismissFeedback: () -> Unit = {},
    onHome: (() -> Boolean)? = null,
    onCallAttribute: (String) -> Unit
) {
    val viewer = session.players.firstOrNull { it.id == viewerPlayerId }
    val deck = viewer?.deck.orEmpty()
    var inspectIndex by remember(viewerPlayerId, session.revision) { mutableIntStateOf(0) }
    var submittedRevision by remember(viewerPlayerId) { mutableStateOf<Long?>(null) }
    var selectedAttribute by remember(viewerPlayerId, session.revision) { mutableStateOf<String?>(null) }
    val canCall = session.phase == Phase.NORMAL_CALL &&
        session.callerId == viewerPlayerId && inspectIndex == 0 && deck.isNotEmpty() && submittedRevision != session.revision

    Scaffold(containerColor = EpicPalette.Ink) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ROUND " + session.roundNumber, color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
                    Text("Caller: " + (session.players.firstOrNull { it.id == session.callerId }?.displayName ?: "—"), color = EpicPalette.Parchment)
                }
                Text(connectionLabel, color = EpicPalette.Muted, fontSize = 9.sp, textAlign = TextAlign.End)
                onHome?.let { LeaveGameControl(onLeaveConfirmed = it) }
            }
            MatchStatusBar(session)
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                session.players.forEach { player ->
                    Surface(
                        color = if (player.id == session.callerId) EpicPalette.Maroon else EpicPalette.Panel,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.padding(8.dp)) {
                            Text(player.displayName, color = EpicPalette.Parchment, fontSize = 10.sp, maxLines = 1)
                            Text(player.deck.size.toString() + " cards", color = EpicPalette.Gold, fontSize = 10.sp)
                            Text(when {
                                player.status == PlayerStatus.ELIMINATED -> "Eliminated"
                                player.controller == PlayerController.AI -> "AI • ${player.aiDifficulty?.name?.lowercase()}"
                                player.id == session.callerId -> "Caller"
                                player.id in session.clashParticipants -> "Tied"
                                else -> "Active"
                            }, color = EpicPalette.Muted, fontSize = 9.sp)
                        }
                    }
                }
            }

            if (deck.isNotEmpty()) {
                val inspectedCard = deck[inspectIndex.coerceIn(0, deck.lastIndex)]
                CardFace(inspectedCard, Modifier.weight(1f).fillMaxWidth().padding(vertical = 6.dp)) { delta ->
                    if (delta < -56f) inspectIndex = (inspectIndex + 1).coerceAtMost(deck.lastIndex)
                    if (delta > 56f) inspectIndex = (inspectIndex - 1).coerceAtLeast(0)
                }
                Text(
                    (inspectIndex + 1).toString() + "/" + deck.size + if (inspectIndex == 0) "  •  Active card" else "  •  Inspection only",
                    color = if (inspectIndex == 0) EpicPalette.Gold else EpicPalette.Muted,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    fontSize = 11.sp
                )
            } else {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No card available. Match requires a rule decision.", color = EpicPalette.Muted)
                }
            }

            val caller = session.players.firstOrNull { it.id == session.callerId }
            Text(
                when { canCall -> "Choose one attribute"; caller?.controller == PlayerController.AI -> "${caller.displayName} is choosing an attribute"; else -> "Waiting for the active caller" },
                color = EpicPalette.Parchment, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp)
            )
            ErrorFeedback(feedback, onDismissFeedback)
            val attributes = EpicTrumpCatalogue.attributeDefinitions
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                attributes.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        row.forEach { definition ->
                            Button(
                                onClick = { if (submittedRevision != session.revision) { selectedAttribute = definition.key; submittedRevision = session.revision; onCallAttribute(definition.key) } },
                                enabled = canCall && deck.firstOrNull()?.attributes?.containsKey(definition.key) == true,
                                modifier = Modifier.weight(1f).height(46.dp),
                                contentPadding = PaddingValues(horizontal = 3.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (selectedAttribute == definition.key) EpicPalette.Maroon else MaterialTheme.colorScheme.primary)
                            ) { Text(definition.label, fontSize = 10.sp, textAlign = TextAlign.Center) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardFace(card: CharacterCard, modifier: Modifier = Modifier, onHorizontalSwipe: (Float) -> Unit = {}) {
    var swipeTotal by remember(card.id) { mutableFloatStateOf(0f) }
    val catalogueEntry = remember(card.id) { EpicTrumpCatalogue.characters.firstOrNull { it.id == card.id } }
    Surface(color = EpicPalette.Panel, shape = RoundedCornerShape(18.dp), modifier = modifier) {
        Column(
            Modifier.fillMaxSize().padding(10.dp).pointerInput(card.id) {
                detectHorizontalDragGestures(
                    onDragEnd = { onHorizontalSwipe(swipeTotal); swipeTotal = 0f },
                    onHorizontalDrag = { change, amount -> change.consume(); swipeTotal += amount }
                )
            }
        ) {
            CharacterArtwork(
                catalogueEntry?.artworkAsset ?: card.artworkAsset,
                card.name + " artwork",
                Modifier.fillMaxWidth().weight(1f)
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(card.name, color = EpicPalette.Parchment, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(catalogueEntry?.epic?.label ?: card.epic.name, color = EpicPalette.Gold, fontSize = 11.sp)
                }
                Text("RANK " + card.rank, color = EpicPalette.Gold, fontSize = 10.sp)
            }
            Spacer(Modifier.height(8.dp))
            card.attributes.entries.toList().take(6).chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    row.forEach { (key, value) ->
                        Surface(color = EpicPalette.Ink, shape = RoundedCornerShape(7.dp), modifier = Modifier.weight(1f)) {
                            Text(key + "  " + value, color = EpicPalette.Parchment, fontSize = 9.sp, modifier = Modifier.padding(7.dp), textAlign = TextAlign.Center)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
fun RoundResultScreen(
    record: RoundRecord,
    pendingPotCount: Int,
    cardsCollected: Int,
    nextCaller: String?,
    playerNames: Map<String, String> = emptyMap(),
    onContinue: () -> Unit,
    onHome: (() -> Boolean)? = null,
    matchSession: GameSession? = null
) {
    ScreenFrame("Round result", onHome) {
        matchSession?.let { MatchStatusBar(it) }
        Text(if (record.winnerId == null) "TIE • CLASH" else "ROUND WINNER", color = EpicPalette.Gold, fontSize = 13.sp, letterSpacing = 1.5.sp)
        Text("DEMO DATA • choose POWER to follow the scripted win, tie, repeated Clash, and completion sequence", color = EpicPalette.Muted, fontSize = 9.sp)
        Text("Called attribute: " + record.attributeKey, color = EpicPalette.Parchment, modifier = Modifier.padding(vertical = 8.dp))
        Text("DEMONSTRATION VALUES • NOT FINAL GAME DATA", color = EpicPalette.Muted, fontSize = 9.sp)
        val revealEntries = remember(record) { record.revealed.entries.toList() }
        var revealedCount by remember(record) { mutableIntStateOf(0) }
        var comparedCount by remember(record) { mutableIntStateOf(0) }
        LaunchedEffect(record) {
            revealEntries.indices.forEach { index ->
                delay(330)
                revealedCount = index + 1
            }
            delay(250)
            revealEntries.indices.forEach { index ->
                comparedCount = index + 1
                delay(300)
            }
        }
        revealEntries.forEachIndexed { index, entry ->
            val (playerId, card) = entry
            AnimatedVisibility(
                visible = index < revealedCount,
                enter = fadeIn(animationSpec = tween(350)) + slideInVertically(animationSpec = tween(350)) { it / 3 }
            ) {
                Surface(color = EpicPalette.Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        CharacterArtwork(card.artworkAsset, card.name, Modifier.size(54.dp, 68.dp))
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(card.name, color = EpicPalette.Parchment, fontWeight = FontWeight.SemiBold)
                            Text(playerNames[playerId] ?: playerId, color = EpicPalette.Muted, fontSize = 10.sp)
                        }
                        Text("REVEALED", color = EpicPalette.Gold, fontSize = 9.sp)
                    }
                }
            }
        }
        if (comparedCount > 0) Text("Attribute comparison • " + record.attributeKey, color = EpicPalette.Gold, modifier = Modifier.padding(top = 10.dp))
        revealEntries.forEachIndexed { index, entry ->
            val playerId = entry.key
            val recordValue = record.values[playerId]
            val animatedValue by animateIntAsState(
                targetValue = if (index < comparedCount) (recordValue ?: 0) else 0,
                animationSpec = tween(500)
            )
            AnimatedVisibility(
                visible = index < comparedCount,
                enter = fadeIn(animationSpec = tween(250)) + slideInVertically(animationSpec = tween(250)) { it / 4 }
            ) {
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(playerNames[playerId] ?: playerId, color = EpicPalette.Parchment)
                    Text(recordValue?.let { animatedValue.toString() } ?: "—", color = EpicPalette.Gold, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (comparedCount == revealEntries.size) {
            Text(
                if (record.winnerId == null) "Tie • no winner yet" else "Winner: " + (playerNames[record.winnerId] ?: record.winnerId),
                color = EpicPalette.Parchment,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Text("Cards collected: " + cardsCollected, color = EpicPalette.Parchment, fontSize = 12.sp)
        Text("Pending pot: " + pendingPotCount + " cards", color = EpicPalette.Muted, fontSize = 12.sp)
        nextCaller?.let { Text("Next caller: $it", color = EpicPalette.Gold, modifier = Modifier.padding(top = 5.dp)) }
        Spacer(Modifier.weight(1f))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text(if (record.winnerId == null) "Continue to CLASH" else "Continue") }
    }
}

@Composable
fun ClashScreen(
    session: GameSession,
    viewerPlayerId: String,
    onClaim: () -> Unit,
    feedback: String? = null,
    onDismissFeedback: () -> Unit = {},
    onHome: (() -> Boolean)? = null,
    onChooseAttribute: (String) -> Unit
) {
    val participant = viewerPlayerId in session.clashParticipants
    val claimant = session.clashClaimantId == viewerPlayerId
    ScreenFrame("CLASH", onHome.takeIf { session.phase == Phase.CLASH_WAITING || session.phase == Phase.CLASH_CALL }) {
        MatchStatusBar(session)
        val clashRound = session.roundHistory.count { it.clash } + 1
        Text("CLASH ROUND $clashRound", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
        Text("DEMO VALUES • NOT FINAL GAME DATA", color = EpicPalette.Muted, fontSize = 9.sp)
        ErrorFeedback(feedback, onDismissFeedback)
        Text("PENDING POT", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
        Text(session.pendingPot.size.toString() + " cards", color = EpicPalette.Parchment, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Tied players", color = EpicPalette.Gold, modifier = Modifier.padding(top = 18.dp))
        session.players.filter { it.id in session.clashParticipants }.forEach { player ->
            Text(player.displayName + "  •  " + player.deck.size + " cards remain", color = EpicPalette.Parchment, modifier = Modifier.padding(top = 6.dp))
        }
        Spacer(Modifier.height(20.dp))
        when {
            session.phase == Phase.CLASH_WAITING && participant ->
                Button(onClick = onClaim, modifier = Modifier.fillMaxWidth()) { Text("CLASH") }
            session.phase == Phase.CLASH_WAITING ->
                Text("Waiting for a tied player to claim.", color = EpicPalette.Muted)
            session.phase == Phase.CLASH_CALL && claimant -> {
                Text("You have the call. Choose a new attribute.", color = EpicPalette.Parchment)
                Spacer(Modifier.height(8.dp))
                EpicTrumpCatalogue.attributeDefinitions.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        row.forEach { definition ->
                            Button(onClick = { onChooseAttribute(definition.key) }, modifier = Modifier.weight(1f)) {
                                Text(definition.label, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
            session.phase == Phase.CLASH_CALL ->
                Text("Claim accepted by " + (session.players.firstOrNull { it.id == session.clashClaimantId }?.displayName ?: "another tied player") + ".", color = EpicPalette.Muted)
            session.phase == Phase.RULE_DECISION_REQUIRED && session.ruleDecision == com.epictrump.app.domain.RuleDecision.CLASH_PARTICIPANTS_EXHAUSTED ->
                Text("The remaining tied players cannot continue Clash. The pending pot is preserved; the owner must resolve this edge case.", color = EpicPalette.Warning)
            session.phase == Phase.RULE_DECISION_REQUIRED ->
                Text("This match requires the owner-approved global Rank range and 100 unique Rank values to finish the timed standings. No winner has been assigned.", color = EpicPalette.Warning)
            else -> Text("No Clash action is active.", color = EpicPalette.Muted)
        }
    }
}

@Composable
fun GameOverScreen(session: GameSession, onPlayAgain: () -> Unit, onHome: () -> Unit) {
    ScreenFrame("Game over") {
        Text("DEMO VALUES • NOT FINAL GAME DATA", color = EpicPalette.Muted, fontSize = 9.sp)
        Text("Mode: ${modeName(session.gameMode)}", color = EpicPalette.Parchment)
        if (session.completionReason == MatchCompletionReason.TIMER_EXPIRED && session.phase == Phase.RULE_DECISION_REQUIRED) {
            Text("Time expired. A points tie cannot be resolved because the 100 unique Rank assignments are still under owner review. No winner has been assigned.", color = EpicPalette.Warning)
            Text("Pending Clash pot preserved: ${session.pendingPot.size} cards", color = EpicPalette.Muted)
            MatchStatusBar(session)
            session.players.forEach { Text("${it.displayName} • ${it.points} points • ${it.status}", color = EpicPalette.Parchment) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onHome, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Home") }
            return@ScreenFrame
        }
        if (session.phase != Phase.GAME_OVER) {
            Text("The match has not reached a completed state.", color = EpicPalette.Warning)
            return@ScreenFrame
        }
        val winner = session.players.firstOrNull { it.id == session.winnerId }
        val winnerName = winner?.displayName ?: "—"
        if (winner != null) {
            val card = session.roundHistory.lastOrNull()?.revealed?.get(winner.id) ?: winner.deck.firstOrNull()
            if (card != null) CharacterArtwork(card.artworkAsset, card.name, Modifier.fillMaxWidth().height(250.dp))
        }
        Text("VICTORY", color = EpicPalette.Gold, fontSize = 13.sp, letterSpacing = 2.sp, modifier = Modifier.padding(top = 16.dp))
        Text(winnerName, color = EpicPalette.Parchment, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Final card count: " + (winner?.deck?.size ?: 0), color = EpicPalette.Parchment)
        Text("Rounds played: " + session.roundNumber, color = EpicPalette.Muted)
        Text("Ended: " + when (session.completionReason) {
            MatchCompletionReason.TIMER_EXPIRED -> "Timer expired"
            MatchCompletionReason.LAST_ACTIVE_PLAYER -> "Last active player"
            MatchCompletionReason.ALL_CARDS -> "All playable cards collected"
            null -> "—"
        }, color = EpicPalette.Gold)
        if (session.pendingPot.isNotEmpty()) Text("Unresolved pot preserved: ${session.pendingPot.size} cards", color = EpicPalette.Warning)
        Text("Normal calls: " + session.roundHistory.count { !it.clash } + "  •  Clash calls: " + session.roundHistory.count { it.clash }, color = EpicPalette.Muted, fontSize = 12.sp)
        session.finalStandings.forEach { standing ->
            val name = session.players.firstOrNull { it.id == standing.playerId }?.displayName ?: standing.playerId
            Text("${if (standing.position > 0) "#${standing.position}" else "Eliminated"}  $name • ${standing.points} points • best Rank ${standing.bestRemainingRank ?: "—"}", color = EpicPalette.Parchment, fontSize = 12.sp)
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth()) { Text("Play again") }
        TextButton(onClick = onHome, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Home") }
    }
}

@Composable
private fun LeaveGameControl(onLeaveConfirmed: () -> Boolean) {
    var confirmationVisible by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        if (!submitting) confirmationVisible = !confirmationVisible
    }

    TextButton(onClick = { confirmationVisible = true }, enabled = !submitting) {
        Text("⌂ Home", color = EpicPalette.Gold)
    }

    if (confirmationVisible) {
        AlertDialog(
            onDismissRequest = { if (!submitting) confirmationVisible = false },
            title = { Text("Leave Game?") },
            text = {
                Text("Leaving eliminates you from this match. Your remaining deck will be excluded and cannot re-enter. Cards already in the pending Clash pot stay there. This cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    enabled = !submitting,
                    onClick = {
                        if (!submitting) {
                            submitting = true
                            onLeaveConfirmed()
                            submitting = false
                            confirmationVisible = false
                        }
                    }
                ) { Text("Leave Game") }
            },
            dismissButton = {
                TextButton(onClick = { confirmationVisible = false }, enabled = !submitting) { Text("Cancel") }
            }
        )
    }
}
@Composable
private fun ScreenFrame(title: String, onHome: (() -> Boolean)? = null, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(containerColor = EpicPalette.Ink) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = EpicPalette.Parchment, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                onHome?.let { LeaveGameControl(onLeaveConfirmed = it) }
            }
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxSize(), content = content)
        }
    }
}

@Composable
private fun MatchStatusBar(session: GameSession) {
    var now by remember(session.sessionId) { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(session.sessionId, session.deadlineElapsedMillis) {
        while (session.deadlineElapsedMillis?.let { now < it } == true) {
            delay(250)
            now = SystemClock.elapsedRealtime()
        }
    }
    val remaining = session.remainingSeconds(now)
    Text(
        "${modeName(session.gameMode)}  •  ${remaining?.let { "%02d:%02d".format(it / 60, it % 60) } ?: if (session.gameMode == GameMode.ENDLESS_MODE) "No time limit" else if (session.startedAtElapsedMillis == null) "Starts after preparation" else "—"}",
        color = EpicPalette.Gold,
        fontSize = 11.sp,
        modifier = Modifier.padding(vertical = 3.dp)
    )
    val standings = remember(session.players) { GameEngine().currentStandings(session) }
    standings.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            row.forEach { standing ->
                val player = session.players.first { it.id == standing.playerId }
                Text(
                    "${if (standing.position > 0) "#${standing.position}" else "—"} ${player.displayName}: ${standing.points} pts • ${if (standing.status == PlayerStatus.ACTIVE) "Active" else "Eliminated"}",
                    color = if (standing.status == PlayerStatus.ACTIVE) EpicPalette.Parchment else EpicPalette.Muted,
                    fontSize = 9.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

private fun modeName(mode: GameMode): String = when (mode) {
    GameMode.QUICK_MATCH -> "Quick Match • 5 min"
    GameMode.STANDARD_MATCH -> "Standard Match • 10 min"
    GameMode.EXTENDED_MATCH -> "Extended Match • 15 min"
    GameMode.LONG_MATCH -> "Long Match • 30 min"
    GameMode.ENDLESS_MODE -> "Endless Mode"
}








@Composable
private fun ErrorFeedback(message: String?, onDismiss: () -> Unit) {
    if (message != null) {
        Surface(color = EpicPalette.Maroon, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(message, color = EpicPalette.Parchment, fontSize = 11.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Dismiss", color = EpicPalette.Gold) }
            }
        }
    }
}
