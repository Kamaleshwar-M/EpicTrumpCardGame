package com.epictrump.app.domain

/** Public history deliberately omits card identities, descriptions, and unrevealed card data. */
data class PublicAiRound(val attributeKey: String, val values: Map<String, Int>, val winnerId: String?)

/** The AI receives its own full remaining deck and public match facts, never another player's deck. */
data class AiDecisionView(
    val playerId: String,
    val difficulty: AiDifficulty,
    val phase: Phase,
    val isCaller: Boolean,
    val isClashParticipant: Boolean,
    val isClashClaimant: Boolean,
    val ownDeckAttributes: List<Map<String, Int>>,
    val publicAttributeKeys: List<String>,
    val publicRounds: List<PublicAiRound>,
    val publicDeckCounts: Map<String, Int>,
    val pendingPotCount: Int,
    val roundNumber: Int,
    val revision: Long
)

object AiDecisionViewFactory {
    fun create(session: GameSession, playerId: String, attributeKeys: List<String>): AiDecisionView? {
        val player = session.players.firstOrNull { it.id == playerId } ?: return null
        val difficulty = player.aiDifficulty ?: return null
        if (player.controller != PlayerController.AI || player.status != PlayerStatus.ACTIVE) return null
        return AiDecisionView(
            playerId = player.id,
            difficulty = difficulty,
            phase = session.phase,
            isCaller = session.callerId == player.id,
            isClashParticipant = player.id in session.clashParticipants,
            isClashClaimant = session.clashClaimantId == player.id,
            ownDeckAttributes = player.deck.map { it.attributes.toMap() },
            publicAttributeKeys = attributeKeys.toList(),
            publicRounds = session.roundHistory.map { PublicAiRound(it.attributeKey, it.values.toMap(), it.winnerId) },
            publicDeckCounts = session.players.associate { it.id to it.deck.size },
            pendingPotCount = session.pendingPot.size,
            roundNumber = session.roundNumber,
            revision = session.revision
        )
    }
}

/** Plans legal actions from the redacted view; all outcomes remain in GameEngine. */
object AiPlayerAgent {
    fun nextAction(view: AiDecisionView): HostAction? = when (view.phase) {
        Phase.NORMAL_CALL -> if (view.isCaller && view.ownDeckAttributes.isNotEmpty()) {
            HostAction.NormalAttributeCall(chooseAttribute(view))
        } else null
        Phase.CLASH_WAITING -> if (view.isClashParticipant) HostAction.ClaimClash else null
        Phase.CLASH_CALL -> if (view.isClashClaimant && view.ownDeckAttributes.isNotEmpty()) {
            HostAction.ClashAttributeCall(chooseAttribute(view))
        } else null
        else -> null
    }

    private fun chooseAttribute(view: AiDecisionView): String {
        val top = view.ownDeckAttributes.first()
        val keys = view.publicAttributeKeys.filter { it in top }
        require(keys.isNotEmpty()) { "AI has no available attribute on its top card." }
        val topOrder = keys.sortedByDescending { top.getValue(it) }
        return when (view.difficulty) {
            AiDifficulty.EASY -> topOrder.last()
            AiDifficulty.NORMAL -> topOrder.first()
            AiDifficulty.HARD -> keys.maxBy { key ->
                val topValues = keys.map { top.getValue(it) }
                val ownMeans = keys.associateWith { attribute ->
                    view.ownDeckAttributes.mapNotNull { it[attribute] }.average()
                }
                val priorOpponentValues = view.publicRounds.flatMap { round ->
                    round.values.filterKeys { it != view.playerId }.values
                }
                val ownPotential = percentile(top.getValue(key), topValues)
                val deckPotential = percentile(ownMeans.getValue(key), ownMeans.values)
                val opponentEvidence = view.publicRounds.asReversed().take(8)
                    .filter { it.attributeKey == key }
                    .flatMap { it.values.filterKeys { id -> id != view.playerId }.values }
                val opponentPenalty = if (opponentEvidence.isEmpty()) 0.5
                    else 1.0 - percentile(opponentEvidence.average(), priorOpponentValues.ifEmpty { opponentEvidence })
                ownPotential * 0.55 + deckPotential * 0.30 + opponentPenalty * 0.15
            }
        }
    }

    private fun percentile(value: Double, population: Collection<Double>): Double {
        if (population.size <= 1) return 0.5
        return population.count { it <= value }.toDouble() / population.size
    }

    private fun percentile(value: Int, population: Collection<Int>): Double =
        percentile(value.toDouble(), population.map(Int::toDouble))
}
