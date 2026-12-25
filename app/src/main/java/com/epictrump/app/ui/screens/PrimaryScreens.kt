package com.epictrump.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.epictrump.app.domain.DeckConfiguration
import com.epictrump.app.domain.GameMode
import com.epictrump.app.domain.GameType
import com.epictrump.app.domain.AiDifficulty
import com.epictrump.app.data.EpicTrumpCatalogue
import com.epictrump.app.ui.EpicPalette

@Composable
private fun EpicPage(title: String, onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(containerColor = EpicPalette.Ink) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    TextButton(onClick = onBack) { Text("‹  Back", color = EpicPalette.Gold) }
                    Spacer(Modifier.width(8.dp))
                }
                Text(title, color = EpicPalette.Parchment, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            }
            HorizontalDivider(color = EpicPalette.Gold.copy(alpha = .35f))
            Column(Modifier.fillMaxSize().padding(18.dp), content = content)
        }
    }
}

private fun GameMode.displayName(): String = when (this) {
    GameMode.QUICK_MATCH -> "Quick • 5 min"
    GameMode.STANDARD_MATCH -> "Standard • 10 min"
    GameMode.EXTENDED_MATCH -> "Extended • 15 min"
    GameMode.LONG_MATCH -> "Long • 30 min"
    GameMode.ENDLESS_MODE -> "Endless"
}

@Composable
fun SplashScreen(onContinue: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(900)
        onContinue()
    }
    Box(Modifier.fillMaxSize().background(EpicPalette.Ink), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("EPIC", color = EpicPalette.Parchment, fontSize = 19.sp, letterSpacing = 9.sp)
            Text("TRUMP", color = EpicPalette.Gold, fontSize = 43.sp, fontWeight = FontWeight.Black, letterSpacing = 6.sp)
            Spacer(Modifier.height(18.dp))
            Text("LEGENDS • STRATEGY • GLORY", color = EpicPalette.Muted, fontSize = 10.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(34.dp))
            CircularProgressIndicator(color = EpicPalette.Gold, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun HomeScreen(onCreate: () -> Unit, onJoin: () -> Unit, onCollection: () -> Unit, onHowTo: () -> Unit, onSettings: () -> Unit, statusMessage: String? = null) {
    Scaffold(containerColor = EpicPalette.Ink) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))
            Text("EPIC", color = EpicPalette.Parchment, fontSize = 18.sp, letterSpacing = 9.sp)
            Text("TRUMP", color = EpicPalette.Gold, fontSize = 44.sp, fontWeight = FontWeight.Black, letterSpacing = 6.sp)
            Spacer(Modifier.height(10.dp))
            Text("Legends. Strategy. Glory.", color = EpicPalette.Muted, fontSize = 15.sp)
            statusMessage?.let { message ->
                Surface(color = EpicPalette.Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                    Text(message, color = EpicPalette.Warning, fontSize = 12.sp, modifier = Modifier.padding(12.dp), textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(32.dp))
            HomeButton("PLAY LOCAL GAME", onCreate, primary = true)
            Spacer(Modifier.height(10.dp))
            HomeButton("JOIN A GAME", onJoin)
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onCollection, modifier = Modifier.weight(1f)) { Text("Collection") }
                OutlinedButton(onClick = onHowTo, modifier = Modifier.weight(1f)) { Text("How to Play") }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onSettings) { Text("Settings  •  Ad-free purchase", color = EpicPalette.Gold) }
            Spacer(Modifier.weight(1f))
            Text("RAMAYANA  •  MAHABHARATA", color = EpicPalette.Gold.copy(alpha = .72f), fontSize = 10.sp, letterSpacing = 2.sp)
        }
    }
}

@Composable
private fun HomeButton(label: String, onClick: () -> Unit, primary: Boolean = false) {
    val shape = RoundedCornerShape(14.dp)
    if (primary) {
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(58.dp), shape = shape) {
            Text(label, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
        }
    } else {
        OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().height(56.dp), shape = shape) {
            Text(label, color = EpicPalette.Parchment, letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun GameTypeScreen(onBack: () -> Unit, onSelect: (GameType) -> Unit) {
    EpicPage("Choose game type", onBack) {
        Text("SELECT HOW YOU WANT TO PLAY", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { onSelect(GameType.SINGLE_PLAYER) }, modifier = Modifier.fillMaxWidth().height(62.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SINGLE PLAYER", fontWeight = FontWeight.Bold)
                Text("Play with 1–3 AI opponents", fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { onSelect(GameType.MULTIPLAYER) }, modifier = Modifier.fillMaxWidth().height(62.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("MULTIPLAYER", fontWeight = FontWeight.Bold)
                Text("Local preview; network play is not connected", fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun CreateGameScreen(singlePlayer: Boolean, onBack: () -> Unit, onContinue: (Int, Int, GameMode, AiDifficulty) -> Unit) {
    var players by remember { mutableIntStateOf(2) }
    var deckSize by remember { mutableIntStateOf(50) }
    var gameMode by remember { mutableStateOf(GameMode.STANDARD_MATCH) }
    var aiDifficulty by remember { mutableStateOf(AiDifficulty.NORMAL) }
    val validSizes = remember(players) { DeckConfiguration.validSizes(players).toSet() }

    LaunchedEffect(players) {
        if (deckSize !in validSizes) deckSize = DeckConfiguration.validSizes(players).first()
    }

    EpicPage(if (singlePlayer) "Single player setup" else "Multiplayer setup", onBack) {
        Text("GAME MODE", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
        Text("The match timer starts after preparation locks.", color = EpicPalette.Muted, fontSize = 12.sp)
        Column(Modifier.fillMaxWidth()) {
            GameMode.entries.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { mode ->
                        FilterChip(
                            selected = gameMode == mode,
                            onClick = { gameMode = mode },
                            label = { Text(mode.displayName(), fontSize = 10.sp) }
                        )
                    }
                }
            }
        }
        Text("Selected: ${gameMode.displayName()}", color = EpicPalette.Parchment, fontSize = 12.sp)
        val rankCheck = remember { EpicTrumpCatalogue.validateRanks(approvedRange = 1..100) }
        if (!rankCheck.valid) {
            Text("Rank data is incomplete (${rankCheck.errors.filter { it.contains("Missing Rank") }.firstOrNull() ?: "validation failed"}). The approved Rank range is 1–100; timed points ties pause until every character has its approved unique Rank.", color = EpicPalette.Warning, fontSize = 10.sp)
        }
        Text(if (singlePlayer) "OPPONENTS" else "PLAYER COUNT", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (2..4).forEach { count ->
                FilterChip(
                    selected = players == count,
                    onClick = { players = count },
                    label = { Text(if (singlePlayer) "1 human + ${count - 1} AI" else "$count players", fontSize = 10.sp) }
                )
            }
        }
        if (singlePlayer) {
            Spacer(Modifier.height(8.dp))
            Text("AI DIFFICULTY", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.3.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AiDifficulty.entries.forEach { difficulty ->
                    FilterChip(
                        selected = aiDifficulty == difficulty,
                        onClick = { aiDifficulty = difficulty },
                        label = { Text(difficulty.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 10.sp) }
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("TOTAL CARDS", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
        Text("Unavailable totals are disabled by the game rules.", color = EpicPalette.Muted, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 78.dp),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items((50..100).toList()) { total ->
                val config = DeckConfiguration(players, total)
                FilterChip(
                    selected = deckSize == total,
                    enabled = config.isValid,
                    onClick = { deckSize = total },
                    label = { Text(total.toString(), textAlign = TextAlign.Center) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        val config = DeckConfiguration(players, deckSize)
        Surface(color = EpicPalette.Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            Text(
                if (config.isValid) deckSize.toString() + " cards  •  " + config.cardsPerPlayer + " per player" else "Choose a valid player and deck size.",
                color = EpicPalette.Parchment,
                modifier = Modifier.padding(14.dp),
                textAlign = TextAlign.Center
            )
        }
        Button(onClick = { if (config.isValid) onContinue(players, deckSize, gameMode, aiDifficulty) }, enabled = config.isValid, modifier = Modifier.fillMaxWidth().height(54.dp)) {
            Text("Continue to ${if (singlePlayer) "AI game" else "room preview"}")
        }
        if (!singlePlayer) Text("Local networking is not connected in this build.", color = EpicPalette.Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun JoinGameScreen(onBack: () -> Unit) {
    var address by remember { mutableStateOf("") }
    EpicPage("Join a game", onBack) {
        Surface(color = EpicPalette.Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("LOCAL SESSIONS", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(10.dp))
                Text("No live session discovery is available yet.", color = EpicPalette.Parchment)
                Text("This screen does not simulate host discovery.", color = EpicPalette.Muted, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Discover games — unavailable") }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("MANUAL CONNECTION", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Host address") }, placeholder = { Text("Example: 192.168.1.12") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Connection status: Not connected", color = EpicPalette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }
}

@Composable
fun WaitingRoomScreen(
    playerCount: Int,
    deckSize: Int,
    gameMode: GameMode = GameMode.STANDARD_MATCH,
    gameType: GameType = GameType.MULTIPLAYER,
    aiDifficulty: AiDifficulty = AiDifficulty.NORMAL,
    onLeave: () -> Unit,
    onStartPreview: () -> Unit
) {
    EpicPage("Waiting room", onLeave) {
        Text(if (gameType == GameType.SINGLE_PLAYER) "SINGLE PLAYER • AI OPPONENTS" else "PRESENTATION PREVIEW — NOT A LIVE ROOM", color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(10.dp))
        Text("Host device", color = EpicPalette.Parchment, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(playerCount.toString() + " players  •  " + deckSize + " cards  •  " + (deckSize / playerCount) + " each", color = EpicPalette.Muted)
        Text("Mode: ${gameMode.displayName()}", color = EpicPalette.Gold, modifier = Modifier.padding(top = 4.dp))
        if (gameType == GameType.SINGLE_PLAYER) Text("1 human vs ${playerCount - 1} ${aiDifficulty.name.lowercase()} AI opponent(s)", color = EpicPalette.Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        repeat(playerCount) { index ->
            val isHost = index == 0
            Surface(color = EpicPalette.Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isHost) "✦" else "○", color = EpicPalette.Gold, fontSize = 20.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(when { isHost -> if (gameType == GameType.SINGLE_PLAYER) "You" else "Host (preview)"; gameType == GameType.SINGLE_PLAYER -> "AI Opponent $index"; else -> "Open player slot" }, color = EpicPalette.Parchment)
                        Text(when { isHost -> "Ready"; gameType == GameType.SINGLE_PLAYER -> "${aiDifficulty.name.lowercase()} difficulty"; else -> "Waiting for connection" }, color = EpicPalette.Muted, fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onStartPreview, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Preview preparation screen") }
        TextButton(onClick = onLeave, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Leave preview", color = EpicPalette.Muted) }
    }
}

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    EpicPage("How to play", onBack) {
        val sections = listOf(
            "Prepare" to "Inspect your deck for 45 seconds. Number selected cards; numbered cards play first in ascending order.",
            "Call" to "The player holding Rank 1 starts. The caller chooses one of the six card attributes.",
            "Win a round" to "The highest value wins. All revealed cards are placed at the back of the winner's deck, who calls next.",
            "CLASH" to "A tie creates a pending pot. Only tied players participate. The first valid host-accepted claim gets to choose the next attribute.",
            "Victory" to "Win cards until one player owns the complete deck. Unresolved deck-exhaustion cases require an owner decision."
        )
        sections.forEach { (title, body) ->
            Text(title.uppercase(), color = EpicPalette.Gold, fontSize = 11.sp, letterSpacing = 1.3.sp)
            Text(body, color = EpicPalette.Parchment, modifier = Modifier.padding(top = 5.dp, bottom = 17.dp))
        }
        Text("This guide reflects the documented rules; unresolved exhaustion behavior is not guessed.", color = EpicPalette.Muted, fontSize = 12.sp)
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var sound by remember { mutableStateOf(true) }
    var music by remember { mutableStateOf(true) }
    var haptics by remember { mutableStateOf(true) }
    var displayName by remember { mutableStateOf("") }
    EpicPage("Settings", onBack) {
        OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Display name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        SettingToggle("Sound effects", sound) { sound = it }
        SettingToggle("Music", music) { music = it }
        SettingToggle("Haptic feedback", haptics) { haptics = it }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = EpicPalette.Bronze)
        TextButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Remove Ads — billing not connected") }
        Text("Preferences are preview-only until persistent settings are added.", color = EpicPalette.Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = EpicPalette.Parchment, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}


@Composable
fun RecoveryScreen(
    message: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    Scaffold(containerColor = EpicPalette.Ink) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("PREVIEW UNAVAILABLE", color = EpicPalette.Gold, fontSize = 12.sp, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(12.dp))
            Text(message, color = EpicPalette.Parchment, textAlign = TextAlign.Center)
            Spacer(Modifier.height(22.dp))
            Button(onClick = onPrimary, modifier = Modifier.fillMaxWidth()) { Text(primaryLabel) }
            if (secondaryLabel != null && onSecondary != null) {
                TextButton(onClick = onSecondary) { Text(secondaryLabel, color = EpicPalette.Gold) }
            }
        }
    }
}
