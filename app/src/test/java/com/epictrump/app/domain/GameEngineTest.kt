package com.epictrump.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class GameEngineTest {
    private val engine = GameEngine()

    @Test
    fun deckConfigurationAcceptsOnlyOwnerDefinedSizes() {
        assertEquals((50..100 step 2).toList(), DeckConfiguration.validSizes(2))
        assertEquals((75..99 step 3).toList(), DeckConfiguration.validSizes(3))
        assertEquals(listOf(100), DeckConfiguration.validSizes(4))
        for (playerCount in 2..4) {
            for (total in 0..110) {
                val expected = when (playerCount) {
                    2 -> total in 50..100 && total % 2 == 0
                    3 -> total in 75..99 && total % 3 == 0
                    4 -> total == 100
                    else -> false
                }
                assertEquals("playerCount=$playerCount total=$total", expected, DeckConfiguration(playerCount, total).isValid)
            }
        }
        listOf(
            DeckConfiguration(2, 49), DeckConfiguration(2, 51), DeckConfiguration(2, 102),
            DeckConfiguration(3, 74), DeckConfiguration(3, 76), DeckConfiguration(3, 100),
            DeckConfiguration(4, 99), DeckConfiguration(4, 101), DeckConfiguration(1, 50)
        ).forEach { assertFalse("Expected invalid configuration: $it", it.isValid) }
    }

    @Test
    fun distributionIsEqualDeterministicAndDoesNotMutatePool() {
        for (players in 2..4) {
            val total = players * 25
            val config = DeckConfiguration(players, total)
            val catalogue = (0 until total + 7).map { card("catalogue-$it") }
            val original = catalogue.toList()

            val dealt = DeckDistributor.distribute(catalogue, config, kotlin.random.Random(7123))
            val repeat = DeckDistributor.distribute(catalogue, config, kotlin.random.Random(7123))
            val dealtCards = dealt.flatMap { it.deck }

            assertEquals(original, catalogue)
            assertEquals(repeat, dealt)
            assertEquals(players, dealt.size)
            assertTrue(dealt.all { it.deck.size == total / players })
            assertEquals(total, dealtCards.size)
            assertEquals(total, dealtCards.map { it.id }.toSet().size)
            assertTrue(dealtCards.all { it.id in original.map(CharacterCard::id) })
        }
    }

    @Test
    fun differentSeedsCanSelectDifferentOrderedDeals() {
        val pool = (0 until 70).map { card("pool-$it") }
        val config = DeckConfiguration(2, 50)
        val first = DeckDistributor.distribute(pool, config, kotlin.random.Random(1)).flatMap { it.deck }
        val second = DeckDistributor.distribute(pool, config, kotlin.random.Random(2)).flatMap { it.deck }
        assertNotEquals(first.map { it.id }, second.map { it.id })
    }

    @Test
    fun preparationNumberingRemovalAndStableUnnumberedOrderingWork() {
        val source = listOf(card("a"), card("b"), card("c"), card("d"))
        val assignments = mapOf("a" to 2, "c" to 1)
        assertEquals(listOf("c", "a", "b", "d"), PreparationOrder.lock(source, assignments).map { it.id })

        val assigned = PreparationOrder.assignNext("a", emptyMap())
        assertEquals(mapOf("a" to 1), assigned)
        assertEquals(emptyMap<String, Int>(), PreparationOrder.assignNext("a", assigned))

        val removedGap = PreparationOrder.assignNext("x", mapOf("a" to 1, "b" to 2))
        assertEquals(3, removedGap["x"])
        val afterRemoval = PreparationOrder.assignNext("c", mapOf("a" to 1, "b" to 2) - "a")
        assertEquals(3, afterRemoval["c"] ?: -1)
    }

    @Test
    fun dragMovePreservesUnnumberedOrderAndRenumbersAssignedCards() {
        val source = listOf(card("a"), card("b"), card("c"), card("d"))
        val moved = PreparationOrder.moveAndRenumber(source, mapOf("a" to 1, "c" to 2), 2, 0, CharacterCard::id)
        assertEquals(listOf("c", "a", "b", "d"), moved.cards.map { it.id })
        assertEquals(mapOf("c" to 1, "a" to 2), moved.orderNumbers)
        assertEquals(listOf("c", "a", "b", "d"), PreparationOrder.lock(moved.cards, moved.orderNumbers, CharacterCard::id).map { it.id })
        assertTrue(runCatching { PreparationOrder.moveAndRenumber(moved.cards, moved.orderNumbers, 2, 0, CharacterCard::id) }.isFailure)
    }

    @Test
    fun preparationLockAcceptsExactDealtCardsAndAdvancesRevision() {
        val session = session(2, phase = Phase.PREPARATION)
        val ordered = session.players.associate { it.id to it.deck.reversed() }
        val locked = updated(engine.lockPreparation(session, ordered))
        assertEquals(Phase.FIRST_CALLER, locked.phase)
        assertEquals(session.revision + 1, locked.revision)
        assertTrue(locked.hasValidCardOwnership())
        assertEquals(session.expectedCards.keys, locked.players.flatMap { it.deck }.map { it.id }.toSet())
    }

    @Test
    fun preparationLockRejectsSubstitutedMissingDuplicateAndUnequalCards() {
        val session = session(2, phase = Phase.PREPARATION)
        val first = session.players[0]
        val second = session.players[1]
        val fake = card("not-dealt")

        val substituted = mapOf(first.id to (first.deck.drop(1) + fake), second.id to second.deck)
        assertRejected(engine.lockPreparation(session, substituted))

        val missing = mapOf(first.id to first.deck.drop(1), second.id to second.deck)
        assertRejected(engine.lockPreparation(session, missing))

        val duplicate = mapOf(first.id to (first.deck + second.deck.first()), second.id to second.deck.drop(1))
        assertRejected(engine.lockPreparation(session, duplicate))

        val unequal = mapOf(first.id to first.deck.drop(1), second.id to (second.deck + first.deck.first()))
        assertRejected(engine.lockPreparation(session, unequal))
        val alteredSameId = first.deck.first().copy(attributes = mapOf("POWER" to 999))
        val altered = mapOf(first.id to (listOf(alteredSameId) + first.deck.drop(1)), second.id to second.deck)
        assertRejected(engine.lockPreparation(session, altered))
    }

    @Test
    fun preparationLockRejectsOutsidePreparationAndSecondAttempt() {
        val active = session(2, phase = Phase.NORMAL_CALL)
        assertRejected(engine.lockPreparation(active, active.players.associate { it.id to it.deck }))

        val preparing = session(2, phase = Phase.PREPARATION)
        val locked = updated(engine.lockPreparation(preparing, preparing.players.associate { it.id to it.deck }))
        assertRejected(engine.lockPreparation(locked, locked.players.associate { it.id to it.deck }))
    }

    @Test
    fun invalidSessionConfigurationAndDuplicateOwnershipAreRejectedAtConstruction() {
        val valid = session(2)
        val invalidConfig = runCatching {
            valid.copy(configuredDeckSize = 51, totalCardCount = 51)
        }
        assertTrue(invalidConfig.isFailure)

        val duplicate = runCatching {
            val p1 = valid.players[0]
            val p2 = valid.players[1]
            val repeated = p1.deck.first()
            valid.copy(players = listOf(p1.copy(deck = p1.deck.drop(1) + repeated), p2))
        }
        assertTrue(duplicate.isFailure)
    }

    @Test
    fun rankOneHolderBecomesFirstCaller() {
        val preparing = session(2, phase = Phase.FIRST_CALLER)
        val started = updated(engine.selectFirstCaller(preparing))
        assertEquals("p1", started.callerId)
        assertEquals(Phase.NORMAL_CALL, started.phase)
        assertEquals(preparing.revision + 1, started.revision)
    }

    @Test
    fun normalCallComparesTopCardsCollectsAtBackAndSetsNextCaller() {
        val active = session(2, valuesByPlayer = mapOf(0 to listOf(10), 1 to listOf(3)))
        val originalP1 = active.players[0].deck
        val result = updated(engine.callNormal(active, "p1", "POWER"))

        assertEquals("p1", result.callerId)
        assertEquals(Phase.NORMAL_CALL, result.phase)
        assertEquals(originalP1.drop(1) + listOf(active.players[0].deck.first(), active.players[1].deck.first()), result.players[0].deck)
        assertEquals(active.players[1].deck.drop(1).size, result.players[1].deck.size)
        assertTrue(result.hasValidCardOwnership())
    }

    @Test
    fun onlyCurrentCallerCanCallAndMissingAttributeIsRejected() {
        val active = session(2)
        assertRejected(engine.callNormal(active, "p2", "POWER"))
        assertRejected(engine.callNormal(active, "p1", "MISSING"))
        assertRejected(engine.callNormal(active, "p1", " "))
    }

    @Test
    fun twoThreeAndFourPlayerTiesCreatePotWithOnlyTiedParticipants() {
        for (count in 2..4) {
            val values = when (count) {
                2 -> listOf(10, 10)
                3 -> listOf(10, 10, 4)
                else -> listOf(10, 10, 4, 3)
            }
            val active = session(count, valuesByPlayer = values.mapIndexed { index, value -> index to listOf(value) }.toMap())
            val tied = updated(engine.callNormal(active, "p1", "POWER"))

            assertEquals(Phase.CLASH_WAITING, tied.phase)
            assertEquals(setOf("p1", "p2"), tied.clashParticipants)
            assertEquals(count, tied.pendingPot.size)
            assertEquals(count * 25 - count, tied.players.sumOf { it.deck.size })
            assertTrue(tied.hasValidCardOwnership())
            if (count > 2) assertTrue(tied.players.drop(2).all { player -> tied.pendingPot.any { it.id == "p" + (player.id.drop(1)) + "-c1" } })
        }
    }

    @Test
    fun nonTiedPlayerCannotClaimClash() {
        val active = session(3, valuesByPlayer = mapOf(0 to listOf(9), 1 to listOf(9), 2 to listOf(1)))
        val tied = updated(engine.callNormal(active, "p1", "POWER"))
        assertRejected(engine.claimClash(tied, "p3"))
        assertEquals(Phase.CLASH_WAITING, tied.phase)
    }

    @Test
    fun repeatedClashPreservesAndAwardsEntirePot() {
        val active = session(2, valuesByPlayer = mapOf(
            0 to listOf(10, 7, 9),
            1 to listOf(10, 7, 4)
        ))
        val firstTie = updated(engine.callNormal(active, "p1", "POWER"))
        val claimed1 = updated(engine.claimClash(firstTie, "p1"))
        val secondTie = updated(engine.callClash(claimed1, "p1", "POWER"))
        assertEquals(4, secondTie.pendingPot.size)
        assertEquals(setOf("p1", "p2"), secondTie.clashParticipants)

        val claimed2 = updated(engine.claimClash(secondTie, "p2"))
        val winner = updated(engine.callClash(claimed2, "p2", "POWER"))
        assertEquals(Phase.NORMAL_CALL, winner.phase)
        assertEquals("p1", winner.callerId)
        assertTrue(winner.pendingPot.isEmpty())
        assertEquals(listOf("p1-c1", "p2-c1", "p1-c2", "p2-c2", "p1-c3", "p2-c3"), winner.players.first { it.id == "p1" }.deck.takeLast(6).map { it.id })
        assertEquals(50, winner.players.sumOf { it.deck.size })
        assertTrue(winner.hasValidCardOwnership())
    }

    @Test
    fun concurrentClashClaimsAcceptExactlyOneAndRejectTheOtherAsStale() {
        val tie = updated(engine.callNormal(
            session(2, valuesByPlayer = mapOf(0 to listOf(5), 1 to listOf(5))),
            "p1",
            "POWER"
        ))
        val processor = HostCommandProcessor(tie)
        val start = CountDownLatch(1)
        val pool = Executors.newFixedThreadPool(2)
        val receipts = Collections.synchronizedList(mutableListOf<HostCommandReceipt>())
        try {
            val futures = listOf("p1", "p2").mapIndexed { index, player ->
                pool.submit {
                    start.await()
                    receipts.add(processor.process(HostCommand(
                        commandId = "claim-" + index,
                        expectedRevision = tie.revision,
                        playerId = player,
                        action = HostAction.ClaimClash
                    )))
                }
            }
            start.countDown()
            futures.forEach { it.get(5, TimeUnit.SECONDS) }
        } finally {
            pool.shutdownNow()
        }

        assertEquals(1, receipts.count { it.accepted })
        assertEquals(1, receipts.count { !it.accepted })
        assertEquals("Stale session revision.", receipts.single { !it.accepted }.reason)
        assertEquals(Phase.CLASH_CALL, processor.snapshot().phase)
        assertEquals(receipts.single { it.accepted }.playerId, processor.snapshot().clashClaimantId)
    }

    @Test
    fun hostProcessorRejectsStaleRevisionAndDoesNotReapplyDuplicateCommand() {
        val tie = updated(engine.callNormal(
            session(2, valuesByPlayer = mapOf(0 to listOf(5), 1 to listOf(5))),
            "p1",
            "POWER"
        ))
        val processor = HostCommandProcessor(tie)
        val claim = HostCommand("claim-1", tie.revision, "p1", HostAction.ClaimClash)
        val accepted = processor.process(claim)
        assertTrue(accepted.accepted)
        assertEquals(tie.revision + 1, accepted.revision)
        val afterClaim = processor.snapshot()

        val duplicate = processor.process(claim)
        assertTrue(duplicate.duplicate)
        assertEquals(afterClaim, processor.snapshot())
        val reusedId = processor.process(HostCommand("claim-1", tie.revision, "p2", HostAction.ClaimClash))
        assertFalse(reusedId.accepted)
        assertEquals("Command ID was reused with different content.", reusedId.reason)
        assertEquals(afterClaim, processor.snapshot())

        val stale = processor.process(HostCommand("claim-2", tie.revision, "p2", HostAction.ClaimClash))
        assertFalse(stale.accepted)
        assertEquals("Stale session revision.", stale.reason)
        assertEquals(afterClaim, processor.snapshot())
    }

    @Test
    fun lastCardTieEliminatesZeroCardPlayersAndPreservesPot() {
        val active = session(
            2,
            deckSizes = listOf(1, 49),
            valuesByPlayer = mapOf(0 to listOf(8), 1 to listOf(8))
        )
        val stopped = updated(engine.callNormal(active, "p1", "POWER"))
        assertEquals(Phase.GAME_OVER, stopped.phase)
        assertEquals("p2", stopped.winnerId)
        assertEquals(MatchCompletionReason.LAST_ACTIVE_PLAYER, stopped.completionReason)
        assertEquals(2, stopped.pendingPot.size)
        assertEquals(setOf("p1"), stopped.players.filter { it.status == PlayerStatus.ELIMINATED }.map { it.id }.toSet())
        assertTrue(stopped.hasValidCardOwnership())
    }

    @Test
    fun emptyPlayersAreEliminatedAndRemainingPlayersContinue() {
        val active = session(
            3,
            deckSizes = listOf(0, 37, 38),
            valuesByPlayer = mapOf(1 to listOf(2), 2 to listOf(1)),
            callerId = "p2"
        )
        val continued = updated(engine.callNormal(active, "p2", "POWER"))
        assertEquals(Phase.NORMAL_CALL, continued.phase)
        assertEquals(PlayerStatus.ELIMINATED, continued.players.first { it.id == "p1" }.status)
        assertEquals(2, continued.players.count { it.status == PlayerStatus.ACTIVE })
        assertEquals(1, continued.players.first { it.id == "p2" }.points)
        assertTrue(continued.excludedCards.isEmpty())
        assertTrue(continued.hasValidCardOwnership())
    }

    @Test
    fun gameCompletesWhenWinnerOwnsEveryCardAndNoPotRemains() {
        val active = session(
            2,
            deckSizes = listOf(49, 1),
            valuesByPlayer = mapOf(0 to listOf(9), 1 to listOf(1))
        )
        val completed = updated(engine.callNormal(active, "p1", "POWER"))
        assertEquals(Phase.GAME_OVER, completed.phase)
        assertEquals(50, completed.players.single { it.id == "p1" }.deck.size)
        assertTrue(completed.players.single { it.id == "p2" }.deck.isEmpty())
        assertTrue(completed.pendingPot.isEmpty())
        assertTrue(completed.hasValidCardOwnership())
    }


    @Test
    fun leavingExcludesRemainingDeckAndAppliesTwoThreeFourPlayerOutcomes() {
        for (playerCount in 2..4) {
            val active = session(playerCount)
            val requested = updated(engine.requestElimination(active, "p1"))
            assertEquals(PlayerStatus.ELIMINATED, requested.players.first { it.id == "p1" }.status)
            assertTrue(requested.players.first { it.id == "p1" }.deck.isEmpty())
            assertEquals(active.players.first { it.id == "p1" }.deck, requested.excludedCards)
            assertEquals(active.pendingPot, requested.pendingPot)
            assertEquals(active.revision + 1, requested.revision)
            if (playerCount == 2) {
                assertEquals(Phase.GAME_OVER, requested.phase)
                assertEquals("p2", requested.winnerId)
                assertEquals(MatchCompletionReason.LAST_ACTIVE_PLAYER, requested.completionReason)
            } else {
                assertEquals(Phase.NORMAL_CALL, requested.phase)
                assertEquals(playerCount - 1, requested.activePlayers.size)
                assertTrue(requested.winnerId == null)
            }
            assertTrue(requested.hasValidCardOwnership())
        }
    }

    @Test
    fun leaveDuringClashPreservesPotAndStopsWithoutAwardingIt() {
        val tied = updated(engine.callNormal(
            session(3, valuesByPlayer = mapOf(0 to listOf(8), 1 to listOf(8), 2 to listOf(2))),
            "p1",
            "POWER"
        ))
        val beforePlayers = tied.players
        val beforePot = tied.pendingPot
        val requested = updated(engine.requestElimination(tied, "p1"))
        assertEquals(Phase.RULE_DECISION_REQUIRED, requested.phase)
        assertEquals(RuleDecision.CLASH_PARTICIPANTS_EXHAUSTED, requested.ruleDecision)
        assertEquals(PlayerStatus.ELIMINATED, requested.players.first { it.id == "p1" }.status)
        assertEquals(beforePlayers.first { it.id == "p1" }.deck, requested.excludedCards)
        assertEquals(beforePot, requested.pendingPot)
        assertEquals(setOf("p2"), requested.clashParticipants)
        assertTrue(requested.hasValidCardOwnership())
    }

    @Test
    fun nonTiedPlayerCanLeaveDuringClashWithoutChangingTiedParticipantsOrPot() {
        val tied = updated(engine.callNormal(
            session(3, valuesByPlayer = mapOf(0 to listOf(8), 1 to listOf(8), 2 to listOf(2))),
            "p1",
            "POWER"
        ))
        val requested = updated(engine.eliminatePlayer(tied, "p3"))
        assertEquals(Phase.CLASH_WAITING, requested.phase)
        assertEquals(setOf("p1", "p2"), requested.clashParticipants)
        assertEquals(tied.pendingPot, requested.pendingPot)
        assertEquals(tied.players.first { it.id == "p3" }.deck, requested.excludedCards)
        assertEquals(listOf(0, 0, 0), requested.players.map { it.points })
        assertTrue(requested.hasValidCardOwnership())
    }

    @Test
    fun eliminatedPlayerCannotEliminateTwiceOrCallInTheSameMatch() {
        val active = session(3)
        val eliminated = updated(engine.eliminatePlayer(active, "p2"))
        assertRejected(engine.eliminatePlayer(eliminated, "p2"))
        assertRejected(engine.callNormal(eliminated, "p2", "POWER"))
        assertEquals(25, eliminated.excludedCards.size)
        assertTrue(eliminated.hasValidCardOwnership())
    }

    @Test
    fun processorAcceptsOnlyOneLeaveRequestAndDeduplicatesRetry() {
        val active = session(2)
        val processor = HostCommandProcessor(active)
        val request = HostCommand("leave-1", active.revision, "p1", HostAction.RequestElimination)
        val accepted = processor.process(request)
        assertTrue(accepted.accepted)
        val stopped = processor.snapshot()
        assertEquals(PlayerStatus.ELIMINATED, stopped.players.first { it.id == "p1" }.status)
        assertEquals(25, stopped.excludedCards.size)
        assertTrue(stopped.hasValidCardOwnership())

        val duplicate = processor.process(request)
        assertTrue(duplicate.duplicate)
        assertEquals(stopped, processor.snapshot())
        val secondRequest = processor.process(HostCommand(
            "leave-2", stopped.revision, "p1", HostAction.RequestElimination
        ))
        assertFalse(secondRequest.accepted)
        assertEquals(stopped, processor.snapshot())
    }

    @Test
    fun leaveRequestOutsideActivePhaseOrFromUnknownPlayerIsRejected() {
        val prepared = session(2, phase = Phase.PREPARATION)
        assertRejected(engine.requestElimination(prepared, "p1"))
        assertRejected(engine.requestElimination(session(2), "unknown"))
        assertEquals(Phase.PREPARATION, prepared.phase)
        assertEquals(0L, prepared.revision)
        assertTrue(prepared.hasValidCardOwnership())
    }

    private fun session(
        playerCount: Int,
        deckSizes: List<Int> = List(playerCount) { 25 },
        valuesByPlayer: Map<Int, List<Int>> = emptyMap(),
        callerId: String = "p1",
        phase: Phase = Phase.NORMAL_CALL
    ): GameSession {
        val total = playerCount * 25
        require(deckSizes.sum() == total)
        val players = mutableListOf<Player>()
        var cardIndex = 0
        deckSizes.forEachIndexed { playerIndex, size ->
            val deck = List(size) { localIndex ->
                val value = valuesByPlayer[playerIndex]?.getOrNull(localIndex) ?: 1
                val id = "p" + (playerIndex + 1) + "-c" + (localIndex + 1)
                card(id, rank = if (cardIndex == 0) 1 else localIndex + 2, value = value)
                    .also { cardIndex++ }
            }
            players += Player("p" + (playerIndex + 1), "Player " + (playerIndex + 1), deck)
        }
        return GameSession(
            sessionId = "test-session",
            configuredPlayerCount = playerCount,
            configuredDeckSize = total,
            players = players,
            phase = phase,
            callerId = callerId
        )
    }

    private fun card(id: String, rank: Int = 2, value: Int = 1) = CharacterCard(
        id = id,
        name = id,
        epic = Epic.RAMAYANA,
        artworkAsset = "placeholder.webp",
        rank = rank,
        attributes = mapOf("POWER" to value)
    )

    private fun updated(result: EngineResult): GameSession =
        run {
            val value = (result as? EngineResult.Updated)?.session ?: throw AssertionError("Expected updated session, got $result")
            assertTrue("Card identity conservation failed", value.hasValidCardOwnership())
            value
        }

    private fun assertRejected(result: EngineResult) {
        assertTrue("Expected rejected transition, got $result", result is EngineResult.Rejected)
    }
}




