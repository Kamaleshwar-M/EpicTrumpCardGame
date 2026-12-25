package com.epictrump.app.domain

/** Pure deterministic transitions. The host processor serializes commands and supplies monotonic time. */
class GameEngine {
    fun lockPreparation(session: GameSession, orderedDecks: Map<String, List<CharacterCard>>): EngineResult {
        if (session.phase != Phase.PREPARATION) return EngineResult.Rejected("Preparation is not active.")
        val configuration = DeckConfiguration(session.configuredPlayerCount, session.configuredDeckSize)
        if (!configuration.isValid || session.configuredDeckSize != session.totalCardCount) {
            return EngineResult.Rejected("Session deck configuration is invalid.")
        }
        if (session.pendingPot.isNotEmpty() || session.excludedCards.isNotEmpty()) {
            return EngineResult.Rejected("Preparation cannot contain a pot or excluded cards.")
        }
        if (orderedDecks.keys != session.players.map { it.id }.toSet()) return EngineResult.Rejected("Deck set does not match players.")
        val cards = orderedDecks.values.flatten()
        if (orderedDecks.values.any { it.size != configuration.cardsPerPlayer }) {
            return EngineResult.Rejected("Every player must receive the configured equal deck size.")
        }
        if (cards.size != session.totalCardCount || cards.map { it.id }.distinct().size != session.totalCardCount ||
            cards.map { it.id }.toSet() != session.expectedCards.keys
        ) return EngineResult.Rejected("Locked decks must contain every dealt card ID exactly once.")
        if (cards.any { session.expectedCards[it.id] != it }) return EngineResult.Rejected("A locked card does not match the host-dealt card.")
        return advance(session, session.copy(
            players = session.players.map { player -> player.copy(deck = orderedDecks.getValue(player.id)) },
            phase = Phase.FIRST_CALLER,
            revision = session.revision + 1
        ))
    }

    /** Starts the session clock only after preparation and caller selection have completed. */
    fun selectFirstCaller(session: GameSession, nowElapsedMillis: Long = monotonicNowMillis()): EngineResult {
        if (session.phase != Phase.FIRST_CALLER) return EngineResult.Rejected("First caller selection is not active.")
        val owner = session.players.singleOrNull { it.status == PlayerStatus.ACTIVE && it.deck.any { card -> card.rank == 1 } }
            ?: return EngineResult.Rejected("Exactly one active player must hold Rank 1.")
        val deadline = session.gameMode.durationSeconds?.let { nowElapsedMillis + it * 1_000L }
        return advance(session, session.copy(
            callerId = owner.id,
            phase = Phase.NORMAL_CALL,
            startedAtElapsedMillis = nowElapsedMillis,
            deadlineElapsedMillis = deadline,
            revision = session.revision + 1
        ))
    }

    /** Excludes only the leaving player's remaining deck. Cards already in the pending pot stay there. */
    fun eliminatePlayer(session: GameSession, playerId: String): EngineResult {
        if (session.phase !in setOf(Phase.NORMAL_CALL, Phase.CLASH_WAITING, Phase.CLASH_CALL)) {
            return EngineResult.Rejected("Player elimination is available only during active gameplay or Clash.")
        }
        val leaving = session.players.firstOrNull { it.id == playerId }
            ?: return EngineResult.Rejected("Player is not part of this match.")
        if (leaving.status != PlayerStatus.ACTIVE) return EngineResult.Rejected("Player is already eliminated.")

        val excluded = session.excludedCards + leaving.deck
        val playersAfterLeave = session.players.map { player ->
            when {
                player.id == playerId -> player.copy(deck = emptyList(), status = PlayerStatus.ELIMINATED)
                player.status == PlayerStatus.ACTIVE && player.deck.isEmpty() -> player.copy(status = PlayerStatus.ELIMINATED)
                else -> player
            }
        }
        val active = playersAfterLeave.filter { it.status == PlayerStatus.ACTIVE }
        val participants = session.clashParticipants - playerId
        val claimantLeft = session.clashClaimantId == playerId
        val nextCaller = if (session.callerId == playerId) nextActivePlayer(session.players, playerId, playersAfterLeave)?.id else session.callerId

        if (active.isEmpty()) return EngineResult.Rejected("The only remaining active player cannot leave and produce a winner.")
        val soleWinner = active.singleOrNull()
        val interruptedClash = soleWinner == null &&
            session.phase in setOf(Phase.CLASH_WAITING, Phase.CLASH_CALL) && participants.count { id -> playersAfterLeave.any { it.id == id && it.status == PlayerStatus.ACTIVE } } < 2
        val nextPhase = when {
            soleWinner != null -> Phase.GAME_OVER
            interruptedClash -> Phase.RULE_DECISION_REQUIRED
            claimantLeft -> Phase.CLASH_WAITING
            else -> session.phase
        }
        val updated = session.copy(
            players = playersAfterLeave,
            excludedCards = excluded,
            clashParticipants = participants,
            clashClaimantId = if (claimantLeft || interruptedClash) null else session.clashClaimantId,
            callerId = soleWinner?.id ?: nextCaller,
            phase = nextPhase,
            ruleDecision = if (interruptedClash) RuleDecision.CLASH_PARTICIPANTS_EXHAUSTED else null,
            winnerId = soleWinner?.id,
            completionReason = if (soleWinner != null) MatchCompletionReason.LAST_ACTIVE_PLAYER else null,
            finalStandings = if (soleWinner != null) standingsForLastPlayer(playersAfterLeave, soleWinner.id) else emptyList(),
            revision = session.revision + 1
        )
        return advance(session, updated)
    }

    /** Compatibility name for existing UI wiring; it now performs the confirmed elimination rule. */
    fun requestElimination(session: GameSession, playerId: String): EngineResult = eliminatePlayer(session, playerId)

    fun callNormal(session: GameSession, playerId: String, attributeKey: String): EngineResult {
        if (session.phase != Phase.NORMAL_CALL) return EngineResult.Rejected("A normal call is not active.")
        if (session.callerId != playerId) return EngineResult.Rejected("Only the current caller may choose an attribute.")
        if (attributeKey.isBlank()) return EngineResult.Rejected("Attribute is required.")
        val normalizedPlayers = session.players.map { player ->
            if (player.status == PlayerStatus.ACTIVE && player.deck.isEmpty()) player.copy(status = PlayerStatus.ELIMINATED) else player
        }
        val playSession = if (normalizedPlayers == session.players) session else session.copy(players = normalizedPlayers)
        if (playSession.players.none { it.id == playerId && it.status == PlayerStatus.ACTIVE }) return EngineResult.Rejected("Eliminated players cannot call.")
        val active = playSession.activePlayers
        if (active.size < 2) return finishLastActive(playSession, session.revision + 1)
        val revealed = active.associate { it.id to it.deck.first() }
        if (revealed.values.any { attributeKey !in it.attributes }) return EngineResult.Rejected("Attribute is missing from a card.")
        return resolveReveal(playSession, attributeKey, revealed, clash = false)
    }

    fun claimClash(session: GameSession, playerId: String): EngineResult {
        if (session.phase != Phase.CLASH_WAITING) return EngineResult.Rejected("No Clash claim is open.")
        if (playerId !in session.clashParticipants || session.players.none { it.id == playerId && it.status == PlayerStatus.ACTIVE }) {
            return EngineResult.Rejected("Only active tied players may claim CLASH.")
        }
        return advance(session, session.copy(phase = Phase.CLASH_CALL, clashClaimantId = playerId, revision = session.revision + 1))
    }

    fun callClash(session: GameSession, playerId: String, attributeKey: String): EngineResult {
        if (session.phase != Phase.CLASH_CALL) return EngineResult.Rejected("Clash attribute selection is not active.")
        if (session.clashClaimantId != playerId) return EngineResult.Rejected("Only the accepted Clash claimant may call.")
        if (attributeKey.isBlank()) return EngineResult.Rejected("Attribute is required.")
        val tiedPlayers = session.players.filter { it.id in session.clashParticipants && it.status == PlayerStatus.ACTIVE }
        if (tiedPlayers.size < 2 || tiedPlayers.any { it.deck.isEmpty() }) {
            return EngineResult.Rejected("A Clash with fewer than two active card holders requires a rule decision.")
        }
        val revealed = tiedPlayers.associate { it.id to it.deck.first() }
        if (revealed.values.any { attributeKey !in it.attributes }) return EngineResult.Rejected("Attribute is missing from a card.")
        return resolveReveal(session, attributeKey, revealed, clash = true)
    }

    /** Resolves an expired timer exactly once. The processor calls this while holding its command lock. */
    fun expireMatch(session: GameSession, nowElapsedMillis: Long): EngineResult {
        val deadline = session.deadlineElapsedMillis ?: return EngineResult.Rejected("This match has no timer.")
        if (session.phase !in setOf(Phase.NORMAL_CALL, Phase.CLASH_WAITING, Phase.CLASH_CALL)) {
            return EngineResult.Rejected("The match is not accepting timed gameplay.")
        }
        if (nowElapsedMillis < deadline) return EngineResult.Rejected("The match timer has not expired.")
        val active = session.activePlayers.filter { it.deck.isNotEmpty() }
        if (active.isEmpty()) return EngineResult.Rejected("No active player is available for timed standings.")
        val highScore = active.maxOf { it.points }
        val scoreLeaders = active.filter { it.points == highScore }
        val ranks = session.rankCatalogue.associate { it.characterId to it.rank }
        val rankValidation = RankCatalogueValidator.validate(session.rankCatalogue, session.rankRange)
        val rankDataMatches = rankValidation.valid && active.flatMap { it.deck }.all { ranks[it.id] == it.rank }
        if (scoreLeaders.size > 1 && !rankDataMatches) {
            return advance(session, session.copy(
                phase = Phase.RULE_DECISION_REQUIRED,
                ruleDecision = RuleDecision.RANK_CATALOGUE_REQUIRED,
                completionReason = MatchCompletionReason.TIMER_EXPIRED,
                winnerId = null,
                finalStandings = emptyList(),
                revision = session.revision + 1
            ))
        }
        val ordered = active.sortedWith(compareByDescending<Player> { it.points }.thenBy { player ->
            if (scoreLeaders.size > 1) player.deck.mapNotNull { ranks[it.id] }.minOrNull() ?: Int.MAX_VALUE else 0
        })
        val final = ordered.mapIndexed { index, player ->
            Standing(index + 1, player.id, player.points, player.deck.mapNotNull { ranks[it.id] }.minOrNull(), player.status)
        } + session.players.filter { it.status == PlayerStatus.ELIMINATED }.map {
            Standing(0, it.id, it.points, null, it.status)
        }
        return advance(session, session.copy(
            phase = Phase.GAME_OVER,
            completionReason = MatchCompletionReason.TIMER_EXPIRED,
            winnerId = ordered.first().id,
            finalStandings = final,
            ruleDecision = null,
            revision = session.revision + 1
        ))
    }

    fun currentStandings(session: GameSession): List<Standing> {
        val active = session.players.filter { it.status == PlayerStatus.ACTIVE }
            .sortedByDescending { it.points }
        var previousPoints: Int? = null
        var previousPosition = 0
        val activeRows = active.mapIndexed { index, player ->
            val position = if (player.points == previousPoints) previousPosition else index + 1
            previousPoints = player.points
            previousPosition = position
            Standing(position, player.id, player.points, player.deck.map { it.rank }.minOrNull(), player.status)
        }
        return activeRows + session.players.filter { it.status == PlayerStatus.ELIMINATED }
            .map { Standing(0, it.id, it.points, null, it.status) }
    }

    private fun resolveReveal(session: GameSession, attributeKey: String, revealed: Map<String, CharacterCard>, clash: Boolean): EngineResult {
        val values = revealed.mapValues { (_, card) -> card.attributes.getValue(attributeKey) }
        val highest = values.values.maxOrNull() ?: return EngineResult.Rejected("No cards can be compared.")
        val tiedIds = values.filterValues { it == highest }.keys
        val playedIds = revealed.keys
        val afterPlay = session.players.map { player -> if (player.id in playedIds) player.copy(deck = player.deck.drop(1)) else player }
        val playedCards = session.players.filter { it.id in playedIds }.map { revealed.getValue(it.id) }
        val accumulatedPot = session.pendingPot + playedCards
        val record = RoundRecord(
            roundNumber = session.roundNumber + 1,
            callerId = if (clash) session.clashClaimantId!! else session.callerId!!,
            attributeKey = attributeKey,
            revealed = revealed,
            values = values,
            winnerId = tiedIds.singleOrNull(),
            clash = clash
        )
        val history = session.roundHistory + record

        if (tiedIds.size > 1) {
            val normalized = afterPlay.map { player ->
                if (player.status == PlayerStatus.ACTIVE && player.deck.isEmpty()) player.copy(status = PlayerStatus.ELIMINATED) else player
            }
            val participants = tiedIds.filterTo(mutableSetOf()) { id -> normalized.any { it.id == id && it.status == PlayerStatus.ACTIVE } }
            val sole = normalized.singleOrNull { it.status == PlayerStatus.ACTIVE }
            val decision = if (sole == null && participants.size < 2) RuleDecision.CLASH_PARTICIPANTS_EXHAUSTED else null
            val updated = session.copy(
                players = normalized,
                phase = when { sole != null -> Phase.GAME_OVER; decision != null -> Phase.RULE_DECISION_REQUIRED; else -> Phase.CLASH_WAITING },
                callerId = sole?.id ?: session.callerId,
                winnerId = sole?.id,
                completionReason = if (sole != null) MatchCompletionReason.LAST_ACTIVE_PLAYER else null,
                roundNumber = session.roundNumber + 1,
                pendingPot = accumulatedPot,
                clashParticipants = participants,
                clashClaimantId = null,
                roundHistory = history,
                ruleDecision = decision,
                finalStandings = if (sole != null) standingsForLastPlayer(normalized, sole.id) else emptyList(),
                revision = session.revision + 1
            )
            return advance(session, updated)
        }

        val winnerId = tiedIds.single()
        val collected = afterPlay.map { player ->
            if (player.id == winnerId) player.copy(deck = player.deck + accumulatedPot, points = player.points + 1) else player
        }.map { player ->
            if (player.status == PlayerStatus.ACTIVE && player.id != winnerId && player.deck.isEmpty()) player.copy(status = PlayerStatus.ELIMINATED) else player
        }
        val onlySurvivor = collected.singleOrNull { it.status == PlayerStatus.ACTIVE }
        val allCollected = onlySurvivor != null && onlySurvivor.deck.size == session.totalCardCount && session.excludedCards.isEmpty()
        val reason = when { allCollected -> MatchCompletionReason.ALL_CARDS; onlySurvivor != null -> MatchCompletionReason.LAST_ACTIVE_PLAYER; else -> null }
        return advance(session, session.copy(
            players = collected,
            phase = if (reason != null) Phase.GAME_OVER else Phase.NORMAL_CALL,
            callerId = winnerId,
            winnerId = if (reason != null) winnerId else null,
            completionReason = reason,
            roundNumber = session.roundNumber + 1,
            pendingPot = emptyList(),
            clashParticipants = emptySet(),
            clashClaimantId = null,
            roundHistory = history,
            ruleDecision = null,
            finalStandings = if (reason != null) standingsForLastPlayer(collected, winnerId) else emptyList(),
            revision = session.revision + 1
        ))
    }

    private fun finishLastActive(session: GameSession, revision: Long = session.revision + 1): EngineResult {
        val only = session.activePlayers.singleOrNull() ?: return EngineResult.Rejected("At least one active player is required.")
        return advance(session, session.copy(
            phase = Phase.GAME_OVER, callerId = only.id, winnerId = only.id,
            completionReason = MatchCompletionReason.LAST_ACTIVE_PLAYER,
            finalStandings = standingsForLastPlayer(session.players, only.id), revision = revision
        ))
    }

    private fun nextActivePlayer(before: List<Player>, leavingId: String, after: List<Player>): Player? {
        val start = before.indexOfFirst { it.id == leavingId }
        if (start < 0) return after.firstOrNull { it.status == PlayerStatus.ACTIVE }
        return (1..before.size).asSequence()
            .map { before[(start + it) % before.size].id }
            .mapNotNull { id -> after.firstOrNull { it.id == id && it.status == PlayerStatus.ACTIVE } }
            .firstOrNull()
    }

    private fun standingsForLastPlayer(players: List<Player>, winnerId: String) =
        players.filter { it.id == winnerId }.map { Standing(1, it.id, it.points, it.deck.map { card -> card.rank }.minOrNull(), it.status) } +
            players.filter { it.id != winnerId }.map { Standing(0, it.id, it.points, null, PlayerStatus.ELIMINATED) }

    private fun advance(previous: GameSession, updated: GameSession): EngineResult {
        if (updated.revision != previous.revision + 1) return EngineResult.Rejected("Session revision did not advance exactly once.")
        return if (updated.hasValidCardOwnership()) EngineResult.Updated(updated)
        else EngineResult.Rejected("Card identity conservation invariant failed.")
    }
}

fun monotonicNowMillis(): Long = System.nanoTime() / 1_000_000L
