package com.epictrump.app.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.epictrump.app.data.EpicTrumpCatalogue
import com.epictrump.app.data.PreviewCardFactory
import com.epictrump.app.domain.DeckConfiguration
import com.epictrump.app.domain.EngineResult
import com.epictrump.app.domain.GameEngine
import com.epictrump.app.domain.GameSession
import com.epictrump.app.domain.GameMode
import com.epictrump.app.domain.GameType
import com.epictrump.app.domain.AiDifficulty
import com.epictrump.app.domain.AiDecisionViewFactory
import com.epictrump.app.domain.AiPlayerAgent
import com.epictrump.app.domain.PlayerController
import com.epictrump.app.domain.HostAction
import com.epictrump.app.domain.HostCommand
import com.epictrump.app.domain.HostCommandProcessor
import com.epictrump.app.domain.HostCommandReceipt
import com.epictrump.app.domain.Phase
import com.epictrump.app.domain.MatchCompletionReason
import com.epictrump.app.domain.RankCatalogueEntry
import com.epictrump.app.ui.EpicTrumpTheme
import com.epictrump.app.ui.screens.*
import java.util.UUID
import kotlinx.coroutines.delay

private object Route {
    const val Splash = "splash"
    const val Home = "home"
    const val Create = "create"
    const val GameType = "game-type"
    const val Join = "join"
    const val Waiting = "waiting"
    const val Preparation = "preparation-preview"
    const val Gameplay = "gameplay-preview"
    const val Result = "round-result-preview"
    const val Clash = "clash-preview"
    const val GameOver = "game-over-preview"
    const val Collection = "collection"
    const val Details = "card/{cardId}"
    const val HowTo = "how-to"
    const val Settings = "settings"
}

@Composable
fun EpicTrumpApp() {
    val nav = rememberNavController()
    var configuredPlayers by remember { mutableIntStateOf(2) }
    var configuredDeck by remember { mutableIntStateOf(50) }
    var configuredMode by remember { mutableStateOf(GameMode.STANDARD_MATCH) }
    var configuredGameType by remember { mutableStateOf(GameType.MULTIPLAYER) }
    var configuredAiDifficulty by remember { mutableStateOf(AiDifficulty.NORMAL) }
    var commandProcessor by remember { mutableStateOf<HostCommandProcessor?>(null) }
    var processorRefresh by remember { mutableLongStateOf(0L) }
    var nextCommandNumber by remember { mutableLongStateOf(1L) }
    var actionFeedback by remember { mutableStateOf<String?>(null) }
    var homeNotice by remember { mutableStateOf<String?>(null) }

    fun createPreviewSession(playerCount: Int, deckSize: Int, gameMode: GameMode, gameType: GameType, aiDifficulty: AiDifficulty): Boolean {
        val config = DeckConfiguration(playerCount, deckSize)
        if (!config.isValid) return false
        val players = PreviewCardFactory.createDemoPlayers(config).mapIndexed { index, player ->
            if (gameType == GameType.SINGLE_PLAYER && index > 0) {
                player.copy(displayName = "AI Opponent $index", controller = PlayerController.AI, aiDifficulty = aiDifficulty)
            } else if (gameType == GameType.SINGLE_PLAYER) {
                player.copy(displayName = "You", controller = PlayerController.HUMAN, aiDifficulty = null)
            } else player
        }
        val initialSession = GameSession(
            sessionId = UUID.randomUUID().toString(),
            configuredPlayerCount = playerCount,
            configuredDeckSize = deckSize,
            players = players,
            gameMode = gameMode,
            gameType = gameType,
            rankCatalogue = EpicTrumpCatalogue.characters.map { RankCatalogueEntry(it.id, it.rank) },
            rankRange = 1..100
        )
        commandProcessor = HostCommandProcessor(initialSession)
        processorRefresh++
        nextCommandNumber = 1L
        actionFeedback = null
        homeNotice = null
        return true
    }

    fun processCommand(playerId: String, expectedRevision: Long, action: HostAction): HostCommandReceipt {
        val processor = commandProcessor
            ?: return HostCommandReceipt("unavailable", playerId, false, expectedRevision, "No active preview session is available.")
        val command = HostCommand(
            commandId = "ui-preview-" + nextCommandNumber++,
            expectedRevision = expectedRevision,
            playerId = playerId,
            action = action
        )
        val receipt = processor.process(command)
        processorRefresh++
        return receipt
    }

    fun rejectionMessage(reason: String?): String = when {
        reason == null -> "The host did not accept this action. Review the game state and try again if the action is still available."
        reason.contains("Stale session revision", ignoreCase = true) -> "The game changed before this action was accepted. The latest state is shown; try again only if the action is still available."
        reason.contains("Only the current caller", ignoreCase = true) -> "Only the active caller can choose this attribute."
        reason.contains("Only tied players", ignoreCase = true) -> "Only players in the current tie can claim CLASH."
        reason.contains("Only the accepted Clash claimant", ignoreCase = true) -> "Only the player whose Clash claim was accepted can choose this attribute."
        reason.contains("not active", ignoreCase = true) || reason.contains("No Clash claim is open", ignoreCase = true) -> "This action is unavailable in the current game phase."
        reason.contains("Attribute", ignoreCase = true) -> "That attribute is invalid or unavailable on one of the participating cards."
        else -> "The host rejected this action: $reason"
    }

    fun requestElimination(playerId: String, expectedRevision: Long): Boolean {
        val receipt = processCommand(playerId, expectedRevision, HostAction.RequestElimination)
        return if (receipt.accepted) {
            actionFeedback = null
            val updated = commandProcessor?.snapshot()
            val winner = updated?.winnerId?.let { id -> updated.players.firstOrNull { it.id == id }?.displayName }
            homeNotice = if (winner != null) "You left the match. Your remaining deck was excluded. $winner wins as the last active player; cards already in the Clash pot remain preserved."
                else "You left the match. Your remaining deck was excluded; cards already in any pending Clash pot remain there. The other active players continue."
            nav.navigate(Route.Home) {
                popUpTo(Route.Home) { inclusive = false }
                launchSingleTop = true
            }
            true
        } else {
            actionFeedback = rejectionMessage(receipt.reason)
            false
        }
    }

    fun navigateAfterResult() {
        when (commandProcessor?.snapshot()?.phase) {
            Phase.GAME_OVER -> nav.navigate(Route.GameOver)
            Phase.CLASH_WAITING, Phase.CLASH_CALL, Phase.RULE_DECISION_REQUIRED -> nav.navigate(Route.Clash)
            else -> nav.navigate(Route.Gameplay)
        }
    }

    // This immutable render snapshot is always derived from the processor; it is not a second state store.
    val session = remember(commandProcessor, processorRefresh) { commandProcessor?.snapshot() }
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(session?.sessionId, session?.deadlineElapsedMillis, session?.phase) {
        val starting = session ?: return@LaunchedEffect
        if (starting.deadlineElapsedMillis == null || starting.phase !in setOf(Phase.NORMAL_CALL, Phase.CLASH_WAITING, Phase.CLASH_CALL)) return@LaunchedEffect
        var observedRevision = starting.revision
        while (true) {
            delay(250)
            val processor = commandProcessor ?: break
            val updated = processor.processTimerTick()
            if (updated.revision != observedRevision) {
                observedRevision = updated.revision
                processorRefresh++
            }
            if (updated.completionReason == MatchCompletionReason.TIMER_EXPIRED) {
                nav.navigate(Route.GameOver) { popUpTo(Route.Gameplay) { inclusive = false }; launchSingleTop = true }
                break
            }
            if (updated.phase !in setOf(Phase.NORMAL_CALL, Phase.CLASH_WAITING, Phase.CLASH_CALL)) break
        }
    }

    LaunchedEffect(session?.sessionId, session?.revision, session?.phase, currentRoute) {
        val starting = session ?: return@LaunchedEffect
        val routeAllowsAction = when (starting.phase) {
            Phase.NORMAL_CALL -> currentRoute == Route.Gameplay
            Phase.CLASH_WAITING, Phase.CLASH_CALL -> currentRoute == Route.Clash
            else -> false
        }
        if (!routeAllowsAction) return@LaunchedEffect
        val actor = when (starting.phase) {
            Phase.NORMAL_CALL -> starting.players.firstOrNull { it.id == starting.callerId && it.controller == PlayerController.AI }
            Phase.CLASH_WAITING -> starting.players.firstOrNull { it.id in starting.clashParticipants && it.controller == PlayerController.AI && it.status == com.epictrump.app.domain.PlayerStatus.ACTIVE }
            Phase.CLASH_CALL -> starting.players.firstOrNull { it.id == starting.clashClaimantId && it.controller == PlayerController.AI }
            else -> null
        } ?: return@LaunchedEffect
        val view = AiDecisionViewFactory.create(starting, actor.id, EpicTrumpCatalogue.attributeDefinitions.map { it.key })
            ?: return@LaunchedEffect
        val action = AiPlayerAgent.nextAction(view) ?: return@LaunchedEffect
        delay(650)
        val processor = commandProcessor ?: return@LaunchedEffect
        val latest = processor.snapshot()
        if (latest.revision != starting.revision || latest.phase != starting.phase) return@LaunchedEffect
        val receipt = processor.process(HostCommand(
            commandId = "ai-${starting.sessionId}-${starting.revision}-${actor.id}-${action.hashCode()}",
            expectedRevision = starting.revision,
            playerId = actor.id,
            action = action
        ))
        processorRefresh++
        if (receipt.accepted) {
            actionFeedback = when (action) {
                is HostAction.NormalAttributeCall -> "${actor.displayName} chose ${action.attributeKey}."
                is HostAction.ClashAttributeCall -> "${actor.displayName} chose ${action.attributeKey} for Clash."
                HostAction.ClaimClash -> "${actor.displayName} claimed Clash."
                HostAction.RequestElimination -> ""
            }
            if (action is HostAction.NormalAttributeCall || action is HostAction.ClashAttributeCall) {
                nav.navigate(Route.Result) { launchSingleTop = true }
            }
        }
    }

    EpicTrumpTheme {
        NavHost(navController = nav, startDestination = Route.Splash) {
            composable(Route.Splash) {
                SplashScreen { nav.navigate(Route.Home) { popUpTo(Route.Splash) { inclusive = true } } }
            }
            composable(Route.Home) {
                HomeScreen(
                    statusMessage = homeNotice,
                    onCreate = { nav.navigate(Route.GameType) },
                    onJoin = { nav.navigate(Route.Join) },
                    onCollection = { nav.navigate(Route.Collection) },
                    onHowTo = { nav.navigate(Route.HowTo) },
                    onSettings = { nav.navigate(Route.Settings) }
                )
            }
            composable(Route.GameType) {
                GameTypeScreen(
                    onBack = { nav.popBackStack() },
                    onSelect = { type -> configuredGameType = type; nav.navigate(Route.Create) }
                )
            }
            composable(Route.Create) {
                CreateGameScreen(
                    singlePlayer = configuredGameType == GameType.SINGLE_PLAYER,
                    onBack = { nav.popBackStack() },
                    onContinue = { players, deck, mode, difficulty ->
                        configuredPlayers = players
                        configuredDeck = deck
                        configuredMode = mode
                        configuredAiDifficulty = difficulty
                        nav.navigate(Route.Waiting)
                    }
                )
            }
            composable(Route.Join) { JoinGameScreen(onBack = { nav.popBackStack() }) }
            composable(Route.Waiting) {
                WaitingRoomScreen(
                    playerCount = configuredPlayers,
                    deckSize = configuredDeck,
                    gameMode = configuredMode,
                    gameType = configuredGameType,
                    aiDifficulty = configuredAiDifficulty,
                    onLeave = { nav.popBackStack(Route.Home, inclusive = false) },
                    onStartPreview = {
                        if (createPreviewSession(configuredPlayers, configuredDeck, configuredMode, configuredGameType, configuredAiDifficulty)) nav.navigate(Route.Preparation)
                        else nav.navigate(Route.Home) { popUpTo(Route.Home) { inclusive = false }; launchSingleTop = true }
                    }
                )
            }
            composable(Route.Preparation) {
                val activeSession = session
                if (activeSession == null) {
                    RecoveryScreen(
                        message = "The preview session is unavailable. Return to the room preview or Home to start again.",
                        primaryLabel = "Back to room",
                        onPrimary = { nav.popBackStack(Route.Waiting, inclusive = false) },
                        secondaryLabel = "Home",
                        onSecondary = { nav.navigate(Route.Home) { popUpTo(Route.Home) { inclusive = false }; launchSingleTop = true } }
                    )
                } else {
                    val host = activeSession.players.first()
                    val cards = host.deck.mapNotNull { dealt -> EpicTrumpCatalogue.characters.firstOrNull { it.id == dealt.id } }
                    PreparationPreviewScreen(
                        cards = cards,
                        onBack = { nav.popBackStack() },
                        onDeckLocked = { orderedCatalogue ->
                            val processor = commandProcessor
                            val sourceSession = processor?.snapshot()
                            if (processor == null || sourceSession == null) {
                                "The host session is unavailable. Return to the room preview and start again."
                            } else {
                                val cardById = host.deck.associateBy { it.id }
                                val orderedDecks = sourceSession.players.associate { player ->
                                    player.id to if (player.id == host.id) orderedCatalogue.mapNotNull { cardById[it.id] } else player.deck
                                }
                                when (val locked = GameEngine().lockPreparation(sourceSession, orderedDecks)) {
                                    is EngineResult.Rejected -> "Preparation lock rejected: ${locked.reason}"
                                    is EngineResult.Updated -> when (val started = GameEngine().selectFirstCaller(locked.session)) {
                                        is EngineResult.Rejected -> "First caller selection rejected: ${started.reason}"
                                        is EngineResult.Updated -> {
                                            commandProcessor = HostCommandProcessor(started.session)
                                            processorRefresh++
                                            actionFeedback = null
                                            nav.navigate(Route.Gameplay) {
                                                popUpTo(Route.Preparation) { inclusive = true }
                                            }
                                            null
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            }
            composable(Route.Gameplay) {
                val activeSession = session
                if (activeSession == null) {
                    RecoveryScreen(
                        message = "There is no active preview game. Return Home to create a new preview.",
                        primaryLabel = "Home",
                        onPrimary = { nav.navigate(Route.Home) { popUpTo(Route.Home) { inclusive = false }; launchSingleTop = true } }
                    )
                } else {
                    val viewerId = activeSession.players.firstOrNull { it.controller == PlayerController.HUMAN }?.id
                        ?: activeSession.players.first().id
                    GameplayScreen(
                        session = activeSession,
                        viewerPlayerId = viewerId,
                        onHome = { requestElimination(viewerId, activeSession.revision) },
                        feedback = actionFeedback,
                        onDismissFeedback = { actionFeedback = null },
                        onCallAttribute = { key ->
                            val receipt = processCommand(viewerId, activeSession.revision, HostAction.NormalAttributeCall(key))
                            if (receipt.accepted) {
                                actionFeedback = null
                                nav.navigate(Route.Result)
                            } else actionFeedback = rejectionMessage(receipt.reason)
                        }
                    )
                }
            }
            composable(Route.Result) {
                val activeSession = session
                val record = activeSession?.roundHistory?.lastOrNull()
                if (activeSession == null || record == null) {
                    RecoveryScreen(
                        message = "The round result is unavailable. Return to gameplay or Home.",
                        primaryLabel = if (activeSession == null) "Home" else "Return to gameplay",
                        onPrimary = {
                            if (activeSession == null) {
                                nav.navigate(Route.Home) { popUpTo(Route.Home) { inclusive = false }; launchSingleTop = true }
                            } else {
                                nav.navigate(Route.Gameplay) { popUpTo(Route.Result) { inclusive = true } }
                            }
                        }
                    )
                } else {
                    val leaveActor = activeSession.players.firstOrNull { it.controller == PlayerController.HUMAN && it.status == com.epictrump.app.domain.PlayerStatus.ACTIVE }?.id
                    val previousWinnerIndex = activeSession.roundHistory.dropLast(1).indexOfLast { it.winnerId != null }
                    val cardsCollected = if (record.winnerId == null) 0
                        else activeSession.roundHistory.drop(previousWinnerIndex + 1).sumOf { it.revealed.size }
                    val nextCaller = if (record.winnerId != null) activeSession.players.firstOrNull { it.id == activeSession.callerId }?.displayName else null
                    RoundResultScreen(
                        record = record,
                        pendingPotCount = activeSession.pendingPot.size,
                        cardsCollected = cardsCollected,
                        nextCaller = nextCaller,
                        playerNames = activeSession.players.associate { it.id to it.displayName },
                        onContinue = { navigateAfterResult() },
                        onHome = leaveActor?.let { id -> { requestElimination(id, activeSession.revision) } },
                        matchSession = activeSession
                    )
                }
            }
            composable(Route.Clash) {
                val activeSession = session
                if (activeSession == null) {
                    RecoveryScreen(
                        message = "The Clash session is unavailable. No outcome has been assigned.",
                        primaryLabel = "Home",
                        onPrimary = { nav.navigate(Route.Home) { popUpTo(Route.Home) { inclusive = false }; launchSingleTop = true } }
                    )
                } else {
                    val previewActor = activeSession.players.firstOrNull { it.controller == PlayerController.HUMAN }?.id
                        ?: activeSession.clashParticipants.firstOrNull() ?: activeSession.players.first().id
                    ClashScreen(
                        session = activeSession,
                        viewerPlayerId = previewActor,
                        onHome = if (activeSession.phase == Phase.CLASH_WAITING || activeSession.phase == Phase.CLASH_CALL) ({ requestElimination(previewActor, activeSession.revision) }) else null,
                        feedback = actionFeedback,
                        onDismissFeedback = { actionFeedback = null },
                        onClaim = {
                            val receipt = processCommand(previewActor, activeSession.revision, HostAction.ClaimClash)
                            if (receipt.accepted) actionFeedback = null else actionFeedback = rejectionMessage(receipt.reason)
                        },
                        onChooseAttribute = { key ->
                            val receipt = processCommand(previewActor, activeSession.revision, HostAction.ClashAttributeCall(key))
                            if (receipt.accepted) {
                                actionFeedback = null
                                nav.navigate(Route.Result)
                            } else actionFeedback = rejectionMessage(receipt.reason)
                        }
                    )
                }
            }
            composable(Route.GameOver) {
                val activeSession = session
                if (activeSession == null) {
                    RecoveryScreen(
                        message = "There is no completed preview match to show.",
                        primaryLabel = "Home",
                        onPrimary = { nav.navigate(Route.Home) { popUpTo(Route.Home) { inclusive = false }; launchSingleTop = true } }
                    )
                } else GameOverScreen(
                    session = activeSession,
                    onPlayAgain = {
                        commandProcessor = null
                        processorRefresh++
                        actionFeedback = null
                        nav.navigate(Route.Create) { popUpTo(Route.Home) { inclusive = false } }
                    },
                    onHome = {
                        commandProcessor = null
                        processorRefresh++
                        actionFeedback = null
                        nav.popBackStack(Route.Home, inclusive = false)
                    }
                )
            }
            composable(Route.Collection) {
                CardCollectionScreen(onBack = { nav.popBackStack() }, onCharacter = { id -> nav.navigate("card/$id") })
            }
            composable(Route.Details, arguments = listOf(navArgument("cardId") { type = NavType.StringType })) { entry ->
                CharacterDetailsScreen(cardId = entry.arguments?.getString("cardId").orEmpty(), onBack = { nav.popBackStack() })
            }
            composable(Route.HowTo) { HowToPlayScreen(onBack = { nav.popBackStack() }) }
            composable(Route.Settings) { SettingsScreen(onBack = { nav.popBackStack() }) }
        }
    }
}
