package com.epictrump.app.domain

enum class Epic { RAMAYANA, MAHABHARATA }
enum class Phase { PREPARATION, FIRST_CALLER, NORMAL_CALL, CLASH_WAITING, CLASH_CALL, GAME_OVER, RULE_DECISION_REQUIRED }
enum class RuleDecision { RANK_CATALOGUE_REQUIRED, CLASH_PARTICIPANTS_EXHAUSTED }
enum class PlayerStatus { ACTIVE, ELIMINATED }
enum class PlayerController { HUMAN, AI }
enum class AiDifficulty { EASY, NORMAL, HARD }
enum class GameType { SINGLE_PLAYER, MULTIPLAYER }
enum class GameMode(val durationSeconds: Int?) {
    QUICK_MATCH(300), STANDARD_MATCH(600), EXTENDED_MATCH(900), LONG_MATCH(1_800), ENDLESS_MODE(null)
}
enum class MatchCompletionReason { ALL_CARDS, LAST_ACTIVE_PLAYER, TIMER_EXPIRED }

data class RankCatalogueEntry(val characterId: String, val rank: Int?)

data class Standing(
    val position: Int,
    val playerId: String,
    val points: Int,
    val bestRemainingRank: Int?,
    val status: PlayerStatus
)

data class CharacterCard(
    val id: String,
    val name: String,
    val epic: Epic,
    val artworkAsset: String,
    val rank: Int,
    val attributes: Map<String, Int>,
    val description: String? = null
) {
    init {
        require(id.isNotBlank() && name.isNotBlank())
        require(rank > 0 && attributes.isNotEmpty())
        require(attributes.keys.none(String::isBlank))
    }
}

data class Player(
    val id: String,
    val displayName: String,
    val deck: List<CharacterCard>,
    val ready: Boolean = false,
    val points: Int = 0,
    val status: PlayerStatus = PlayerStatus.ACTIVE,
    val controller: PlayerController = PlayerController.HUMAN,
    val aiDifficulty: AiDifficulty? = null
) {
    init {
        require(id.isNotBlank() && displayName.isNotBlank())
        require(points >= 0)
        require(status != PlayerStatus.ELIMINATED || deck.isEmpty())
        require((controller == PlayerController.AI) == (aiDifficulty != null))
    }
}

data class RoundRecord(
    val roundNumber: Int,
    val callerId: String,
    val attributeKey: String,
    val revealed: Map<String, CharacterCard>,
    val values: Map<String, Int>,
    val winnerId: String?,
    val clash: Boolean
)

data class GameSession(
    val sessionId: String,
    val configuredPlayerCount: Int,
    val configuredDeckSize: Int,
    val players: List<Player>,
    val phase: Phase = Phase.PREPARATION,
    val callerId: String? = null,
    val roundNumber: Int = 0,
    val pendingPot: List<CharacterCard> = emptyList(),
    val clashParticipants: Set<String> = emptySet(),
    val clashClaimantId: String? = null,
    val roundHistory: List<RoundRecord> = emptyList(),
    val excludedCards: List<CharacterCard> = emptyList(),
    val totalCardCount: Int = players.sumOf { it.deck.size } + pendingPot.size + excludedCards.size,
    /** Immutable-by-convention snapshot of the host-dealt card identities and card data. */
    val expectedCards: Map<String, CharacterCard> =
        (players.flatMap { it.deck } + pendingPot + excludedCards).associateBy { it.id },
    val revision: Long = 0,
    val ruleDecision: RuleDecision? = null,
    val gameMode: GameMode = GameMode.STANDARD_MATCH,
    val gameType: GameType = GameType.MULTIPLAYER,
    val startedAtElapsedMillis: Long? = null,
    val deadlineElapsedMillis: Long? = null,
    val completionReason: MatchCompletionReason? = null,
    val winnerId: String? = null,
    val finalStandings: List<Standing> = emptyList(),
    val rankCatalogue: List<RankCatalogueEntry> = emptyList(),
    val rankRange: IntRange? = null
) {
    init {
        require(sessionId.isNotBlank())
        require(DeckConfiguration(configuredPlayerCount, configuredDeckSize).isValid)
        require(configuredDeckSize == totalCardCount)
        require(players.size == configuredPlayerCount)
        require(players.map { it.id }.distinct().size == players.size)
        require(if (gameType == GameType.SINGLE_PLAYER) {
            players.count { it.controller == PlayerController.HUMAN } == 1 && players.count { it.controller == PlayerController.AI } == configuredPlayerCount - 1
        } else players.all { it.controller == PlayerController.HUMAN })
        require(revision >= 0)
        require(startedAtElapsedMillis == null || startedAtElapsedMillis >= 0)
        require(deadlineElapsedMillis == null || startedAtElapsedMillis != null)
        require(deadlineElapsedMillis == null || deadlineElapsedMillis >= startedAtElapsedMillis!!)
        require(if (startedAtElapsedMillis == null) deadlineElapsedMillis == null
        else if (gameMode.durationSeconds == null) deadlineElapsedMillis == null
        else deadlineElapsedMillis == startedAtElapsedMillis + gameMode.durationSeconds * 1_000L) {
            "Timed modes need a consistent start/deadline; Endless Mode must not have a deadline."
        }
        require(winnerId == null || players.any { it.id == winnerId })
        require(hasValidCardOwnership()) { "Session card identities are not conserved." }
    }

    /** Validates exact identity and card-data conservation across player decks and the pending pot. */
    fun hasValidCardOwnership(): Boolean {
        val ownedNow = players.flatMap { it.deck } + pendingPot + excludedCards
        if (ownedNow.size != totalCardCount) return false
        if (ownedNow.map { it.id }.distinct().size != totalCardCount) return false
        if (expectedCards.size != totalCardCount) return false
        if (expectedCards.keys != ownedNow.map { it.id }.toSet()) return false
        return ownedNow.all { expectedCards[it.id] == it }
    }

    val activePlayers: List<Player> get() = players.filter { it.status == PlayerStatus.ACTIVE }
    val pointsByPlayerId: Map<String, Int> get() = players.associate { it.id to it.points }
    fun remainingSeconds(nowElapsedMillis: Long): Int? = deadlineElapsedMillis?.let { deadline ->
        ((deadline - nowElapsedMillis + 999L) / 1_000L).coerceAtLeast(0L).toInt()
    }
}

sealed interface EngineResult {
    data class Updated(val session: GameSession) : EngineResult
    data class Rejected(val reason: String) : EngineResult
}
