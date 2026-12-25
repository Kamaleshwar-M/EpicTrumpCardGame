package com.epictrump.app.domain

import org.junit.Assert.*
import org.junit.Test

class TimedGameEngineTest {
    private val engine = GameEngine()

    @Test
    fun modesHaveOwnerSpecifiedDurationsAndEndlessHasNoLimit() {
        assertEquals(300, GameMode.QUICK_MATCH.durationSeconds)
        assertEquals(600, GameMode.STANDARD_MATCH.durationSeconds)
        assertEquals(900, GameMode.EXTENDED_MATCH.durationSeconds)
        assertEquals(1_800, GameMode.LONG_MATCH.durationSeconds)
        assertNull(GameMode.ENDLESS_MODE.durationSeconds)
    }

    @Test
    fun timerStartsAtCallerSelectionAfterPreparationAndNotBefore() {
        val preparing = match(GameMode.QUICK_MATCH, Phase.FIRST_CALLER)
        assertNull(preparing.deadlineElapsedMillis)
        val started = updated(engine.selectFirstCaller(preparing, 50_000L))
        assertEquals(50_000L, started.startedAtElapsedMillis)
        assertEquals(350_000L, started.deadlineElapsedMillis)
        assertEquals(300, started.remainingSeconds(50_000L))
    }

    @Test
    fun normalWinningCallAwardsExactlyOnePointAndDuplicateCommandCannotRepeatIt() {
        var now = 10_000L
        val started = updated(engine.selectFirstCaller(match(GameMode.QUICK_MATCH, Phase.FIRST_CALLER, points = listOf(1, 0)), now))
        val processor = HostCommandProcessor(started, elapsedRealtimeMillis = { now })
        val command = HostCommand("normal-1", started.revision, "p1", HostAction.NormalAttributeCall("POWER"))
        assertTrue(processor.process(command).accepted)
        assertEquals(1, processor.snapshot().players.first { it.id == "p1" }.points)
        assertTrue(processor.process(command).duplicate)
        assertEquals(1, processor.snapshot().players.first { it.id == "p1" }.points)
    }

    @Test
    fun pointsPersistAcrossCompletedNormalRounds() {
        var session = match(GameMode.ENDLESS_MODE, Phase.NORMAL_CALL)
        session = updated(engine.callNormal(session, "p1", "POWER"))
        assertEquals(1, session.players.first { it.id == "p1" }.points)
        session = updated(engine.callNormal(session, "p1", "POWER"))
        assertEquals(2, session.players.first { it.id == "p1" }.points)
    }

    @Test
    fun intermediateClashTiesAwardNoPointsAndFinalClashWinnerGetsOne() {
        var tied = match(GameMode.ENDLESS_MODE, Phase.NORMAL_CALL, values = listOf(9, 9, 6, 6, 8, 3))
        tied = updated(engine.callNormal(tied, "p1", "POWER"))
        assertEquals(listOf(0, 0), tied.players.map { it.points })
        tied = updated(engine.claimClash(tied, "p2"))
        tied = updated(engine.callClash(tied, "p2", "POWER"))
        assertEquals(listOf(0, 0), tied.players.map { it.points })
        tied = updated(engine.claimClash(tied, "p1"))
        val resolved = updated(engine.callClash(tied, "p1", "POWER"))
        assertEquals(1, resolved.players.first { it.id == "p1" }.points)
        assertEquals(0, resolved.players.first { it.id == "p2" }.points)
        assertTrue(resolved.pendingPot.isEmpty())
    }

    @Test
    fun timerExpiresAtExactBoundaryAndCompletesOnlyOnce() {
        var now = 2_000L
        val started = updated(engine.selectFirstCaller(match(GameMode.QUICK_MATCH, Phase.FIRST_CALLER, points = listOf(1, 0)), now))
        val processor = HostCommandProcessor(started, elapsedRealtimeMillis = { now })
        now = 301_999L
        assertEquals(Phase.NORMAL_CALL, processor.processTimerTick().phase)
        now = 302_000L
        val expired = processor.processTimerTick()
        assertEquals(Phase.GAME_OVER, expired.phase)
        assertEquals(MatchCompletionReason.TIMER_EXPIRED, expired.completionReason)
        assertEquals("p1", expired.winnerId)
        val revision = expired.revision
        assertEquals(revision, processor.processTimerTick().revision)
    }

    @Test
    fun expiryWinsTheHostSerializationBoundaryOverCommandAtDeadline() {
        var now = 0L
        val started = updated(engine.selectFirstCaller(match(GameMode.QUICK_MATCH, Phase.FIRST_CALLER, points = listOf(1, 0)), now))
        val processor = HostCommandProcessor(started, elapsedRealtimeMillis = { now })
        now = 300_000L
        val receipt = processor.process(HostCommand("at-deadline", started.revision, "p1", HostAction.NormalAttributeCall("POWER")))
        assertFalse(receipt.accepted)
        assertEquals(Phase.GAME_OVER, processor.snapshot().phase)
        assertTrue(processor.snapshot().roundHistory.isEmpty())
        assertEquals(0, processor.snapshot().players.first { it.id == "p1" }.points)
    }

    @Test
    fun tiedPointsUseLowestRankAcrossEveryRemainingCardAndIgnoreExcludedCards() {
        val base = match(GameMode.QUICK_MATCH, Phase.NORMAL_CALL, points = listOf(5, 5))
        val p1 = base.players[0].copy(deck = base.players[0].deck.take(24).mapIndexed { i, card -> card.copy(rank = 40 + i) })
        val p2 = base.players[1].copy(deck = base.players[1].deck.mapIndexed { i, card -> card.copy(rank = 15 + i) })
        val excluded = base.players[0].deck.last().copy(rank = 1)
        val usedEntries = (p1.deck + p2.deck).map { RankCatalogueEntry(it.id, it.rank) } + RankCatalogueEntry(excluded.id, 1)
        val usedRanks = usedEntries.map { it.rank }.toSet()
        val fillers = (1..100).filterNot { it in usedRanks }.mapIndexed { index, rank -> RankCatalogueEntry("filler-$index", rank) }
        val rankEntries = usedEntries + fillers
        val ranked = base.copy(
            players = listOf(p1, p2), excludedCards = listOf(excluded), totalCardCount = 50,
            expectedCards = (p1.deck + p2.deck + excluded).associateBy { it.id },
            rankCatalogue = rankEntries, rankRange = 1..100,
            startedAtElapsedMillis = 10L, deadlineElapsedMillis = 300_010L
        )
        val expired = updated(engine.expireMatch(ranked, 300_010L))
        assertEquals("p2", expired.winnerId)
        assertEquals(15, expired.finalStandings.first { it.playerId == "p2" }.bestRemainingRank)
        assertTrue(expired.hasValidCardOwnership())
    }

    @Test
    fun tiedPointsWithoutApprovedCompleteRankCatalogueStopWithoutInventingWinner() {
        val started = updated(engine.selectFirstCaller(match(GameMode.QUICK_MATCH, Phase.FIRST_CALLER, points = listOf(2, 2)), 0L))
        val stopped = updated(engine.expireMatch(started, 300_000L))
        assertEquals(Phase.RULE_DECISION_REQUIRED, stopped.phase)
        assertEquals(RuleDecision.RANK_CATALOGUE_REQUIRED, stopped.ruleDecision)
        assertEquals(MatchCompletionReason.TIMER_EXPIRED, stopped.completionReason)
        assertNull(stopped.winnerId)
        assertEquals(started.players, stopped.players)
    }

    @Test
    fun eliminatedPlayersAndTheirExcludedCardsDoNotAffectTimedWinnerOrTieBreak() {
        val all = (1..75).map { card("three-$it", rank = it, value = 1) }
        val eliminatedDeck = all.drop(50)
        val players = listOf(
            Player("p1", "Player 1", all.take(25), points = 2),
            Player("p2", "Player 2", all.drop(25).take(25), points = 1),
            Player("p3", "Player 3", emptyList(), points = 99, status = PlayerStatus.ELIMINATED)
        )
        val rankEntries = (all.map { RankCatalogueEntry(it.id, it.rank) } +
            (76..100).map { RankCatalogueEntry("filler-$it", it) })
        val session = GameSession(
            sessionId = "eliminated-timed", configuredPlayerCount = 3, configuredDeckSize = 75,
            players = players, phase = Phase.NORMAL_CALL, callerId = "p1", excludedCards = eliminatedDeck,
            gameMode = GameMode.QUICK_MATCH, startedAtElapsedMillis = 0L, deadlineElapsedMillis = 300_000L,
            rankCatalogue = rankEntries, rankRange = 1..100
        )
        val expired = updated(engine.expireMatch(session, 300_000L))
        assertEquals("p1", expired.winnerId)
        assertFalse(expired.finalStandings.any { it.playerId == "p3" && it.position > 0 })
        assertEquals(99, expired.players.first { it.id == "p3" }.points)
        assertEquals(eliminatedDeck.map { it.id }.toSet(), expired.excludedCards.map { it.id }.toSet())
        assertTrue(expired.hasValidCardOwnership())
    }

    @Test
    fun endlessModeNeverExpiresAndPointsRemainAvailable() {
        val endless = updated(engine.selectFirstCaller(match(GameMode.ENDLESS_MODE, Phase.FIRST_CALLER), 0L))
        assertNull(endless.deadlineElapsedMillis)
        assertTrue(engine.expireMatch(endless, Long.MAX_VALUE) is EngineResult.Rejected)
        assertEquals(Phase.NORMAL_CALL, endless.phase)
    }

    private fun match(
        mode: GameMode,
        phase: Phase,
        values: List<Int> = listOf(9, 3, 8, 4),
        points: List<Int> = listOf(0, 0),
        rankConfigured: Boolean = false
    ): GameSession {
        val all = (1..50).map { i ->
            val playerIndex = (i - 1) / 25
            val position = (i - 1) % 25
            card("card-$i", rank = i, value = values.getOrElse(position * 2 + playerIndex) { 1 })
        }
        val players = listOf(
            Player("p1", "Player 1", all.take(25), points = points[0]),
            Player("p2", "Player 2", all.drop(25), points = points[1])
        )
        val globalRanks = if (rankConfigured) (1..100).map { RankCatalogueEntry("card-$it", it) } else emptyList()
        return GameSession(
            sessionId = "timed-test", configuredPlayerCount = 2, configuredDeckSize = 50,
            players = players, phase = phase, callerId = "p1", gameMode = mode,
            rankCatalogue = globalRanks, rankRange = if (rankConfigured) 1..100 else null
        )
    }

    private fun card(id: String, rank: Int, value: Int) = CharacterCard(
        id, id, Epic.RAMAYANA, "cards/$id.webp", rank,
        mapOf("POWER" to value, "SPEED" to value, "WISDOM" to value, "STRATEGY" to value, "COURAGE" to value, "DEVOTION" to value)
    )

    private fun updated(result: EngineResult): GameSession =
        (result as? EngineResult.Updated)?.session ?: error("Expected updated session, got $result")
}
