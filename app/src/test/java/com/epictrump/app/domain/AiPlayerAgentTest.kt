package com.epictrump.app.domain

import org.junit.Assert.*
import org.junit.Test

class AiPlayerAgentTest {
    @Test
    fun singlePlayerSupportsOneTwoAndThreeAiOpponents() {
        (2..4).forEach { totalPlayers ->
            val session = session(totalPlayers = totalPlayers)
            assertEquals(GameType.SINGLE_PLAYER, session.gameType)
            assertEquals(1, session.players.count { it.controller == PlayerController.HUMAN })
            assertEquals(totalPlayers - 1, session.players.count { it.controller == PlayerController.AI })
            assertTrue(session.players.filter { it.controller == PlayerController.AI }.all { it.aiDifficulty == AiDifficulty.NORMAL })
        }
    }

    @Test
    fun aiDifficultyChoosesFromItsOwnTopCardAttributes() {
        val view = AiDecisionView(
            playerId = "ai-1", difficulty = AiDifficulty.NORMAL, phase = Phase.NORMAL_CALL,
            isCaller = true, isClashParticipant = false, isClashClaimant = false,
            ownDeckAttributes = listOf(mapOf("POWER" to 9, "SPEED" to 2), mapOf("POWER" to 1, "SPEED" to 8)),
            publicAttributeKeys = listOf("POWER", "SPEED"), publicRounds = emptyList(),
            publicDeckCounts = mapOf("human" to 2, "ai-1" to 2), pendingPotCount = 0, roundNumber = 0, revision = 4
        )
        assertEquals(HostAction.NormalAttributeCall("SPEED"), AiPlayerAgent.nextAction(view.copy(difficulty = AiDifficulty.EASY)))
        assertEquals(HostAction.NormalAttributeCall("POWER"), AiPlayerAgent.nextAction(view.copy(difficulty = AiDifficulty.NORMAL)))
        assertTrue(AiPlayerAgent.nextAction(view.copy(difficulty = AiDifficulty.HARD)) is HostAction.NormalAttributeCall)
    }

    @Test
    fun aiDecisionViewContainsOwnDeckAndPublicHistoryButNoHumanHiddenCards() {
        val match = session(totalPlayers = 2, phase = Phase.NORMAL_CALL, caller = "ai-1")
        val view = requireNotNull(AiDecisionViewFactory.create(match, "ai-1", listOf("POWER", "SPEED")))
        assertEquals(match.players[1].deck.map { it.attributes }, view.ownDeckAttributes)
        assertFalse(view.toString().contains("human-secret-card"))
        assertFalse(view.ownDeckAttributes.any { it["SPEED"] == 777 })
        assertEquals(2, view.publicDeckCounts.size)
    }

    @Test
    fun aiCanClaimClashOnlyWhenTiedAndCanSelectWhenAcceptedClaimant() {
        val tied = session(totalPlayers = 3, phase = Phase.CLASH_WAITING, clashParticipants = setOf("ai-1", "human"))
        val aiView = requireNotNull(AiDecisionViewFactory.create(tied, "ai-1", listOf("POWER", "SPEED")))
        val excludedView = requireNotNull(AiDecisionViewFactory.create(tied, "ai-2", listOf("POWER", "SPEED")))
        assertEquals(HostAction.ClaimClash, AiPlayerAgent.nextAction(aiView))
        assertNull(AiPlayerAgent.nextAction(excludedView))

        val claimant = tied.copy(phase = Phase.CLASH_CALL, clashClaimantId = "ai-1", revision = 1)
        val claimantView = requireNotNull(AiDecisionViewFactory.create(claimant, "ai-1", listOf("POWER", "SPEED")))
        assertTrue(AiPlayerAgent.nextAction(claimantView) is HostAction.ClashAttributeCall)
    }

    @Test
    fun aiUsesHostProcessorForPointsAndCannotActAfterElimination() {
        val start = session(totalPlayers = 2, phase = Phase.NORMAL_CALL, caller = "ai-1")
        val processor = HostCommandProcessor(start)
        val view = requireNotNull(AiDecisionViewFactory.create(start, "ai-1", listOf("POWER", "SPEED")))
        val action = requireNotNull(AiPlayerAgent.nextAction(view))
        val command = HostCommand("ai-call", start.revision, "ai-1", action)
        val call = processor.process(command)
        assertTrue(call.accepted)
        assertTrue(processor.process(command).duplicate)
        assertEquals(1, processor.snapshot().players.first { it.id == "ai-1" }.points)

        val current = processor.snapshot()
        assertTrue(processor.process(HostCommand("ai-leave", current.revision, "ai-1", HostAction.RequestElimination)).accepted)
        val eliminated = processor.snapshot()
        assertNull(AiDecisionViewFactory.create(eliminated, "ai-1", listOf("POWER", "SPEED")))
        val staleAttempt = processor.process(HostCommand("ai-after-exit", eliminated.revision, "ai-1", HostAction.ClaimClash))
        assertFalse(staleAttempt.accepted)
    }

    @Test
    fun aiDoesNotProduceActionsAfterMatchCompletion() {
        val finished = session(totalPlayers = 2, phase = Phase.GAME_OVER, caller = "ai-1")
        val view = requireNotNull(AiDecisionViewFactory.create(finished, "ai-1", listOf("POWER", "SPEED")))
        assertNull(AiPlayerAgent.nextAction(view))
    }

    private fun session(
        totalPlayers: Int,
        phase: Phase = Phase.NORMAL_CALL,
        caller: String = "human",
        clashParticipants: Set<String> = emptySet()
    ): GameSession {
        val totalCards = when (totalPlayers) { 2 -> 50; 3 -> 75; else -> 100 }
        val allCards = (0 until totalCards).map { index ->
            val values = if (index == 0) mapOf("POWER" to 1, "SPEED" to 777)
                else mapOf("POWER" to (index % 10 + 1), "SPEED" to (10 - index % 10))
            card(if (index == 0) "human-secret-card" else "card-$index", index + 1, values)
        }
        val perPlayer = totalCards / totalPlayers
        val players = (0 until totalPlayers).map { index ->
            val id = if (index == 0) "human" else "ai-$index"
            val isAi = index > 0
            Player(
                id = id,
                displayName = if (isAi) "AI Opponent $index" else "You",
                deck = allCards.drop(index * perPlayer).take(perPlayer),
                controller = if (isAi) PlayerController.AI else PlayerController.HUMAN,
                aiDifficulty = if (isAi) AiDifficulty.NORMAL else null
            )
        }
        return GameSession(
            sessionId = "ai-test-$totalPlayers", configuredPlayerCount = totalPlayers,
            configuredDeckSize = totalCards, players = players, phase = phase, callerId = caller,
            clashParticipants = clashParticipants, gameType = GameType.SINGLE_PLAYER,
            gameMode = GameMode.ENDLESS_MODE
        )
    }

    private fun card(id: String, rank: Int, attributes: Map<String, Int>) = CharacterCard(
        id = id, name = id, epic = Epic.RAMAYANA, artworkAsset = "cards/$id.webp", rank = rank,
        attributes = attributes
    )
}
