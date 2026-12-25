package com.epictrump.app.domain

data class DeckConfiguration(val playerCount: Int, val totalCards: Int) {
    val isValid: Boolean
        get() = when (playerCount) {
            2 -> totalCards in 50..100 && totalCards % 2 == 0
            3 -> totalCards in 75..99 && totalCards % 3 == 0
            4 -> totalCards == 100
            else -> false
        }

    val cardsPerPlayer: Int
        get() {
            require(isValid) { "Invalid player/deck-size configuration." }
            return totalCards / playerCount
        }

    companion object {
        fun validSizes(playerCount: Int): List<Int> = (50..100).filter {
            DeckConfiguration(playerCount, it).isValid
        }
    }
}

object DeckDistributor {
    fun distribute(
        catalogue: List<CharacterCard>,
        configuration: DeckConfiguration,
        random: kotlin.random.Random = kotlin.random.Random.Default
    ): List<Player> {
        require(configuration.isValid) { "Invalid player/deck-size configuration." }
        require(catalogue.map { it.id }.distinct().size == catalogue.size) { "Duplicate card IDs." }
        require(catalogue.size >= configuration.totalCards) { "Not enough catalogue cards." }

        val selectedAndShuffled = catalogue.shuffled(random).take(configuration.totalCards)
        val count = configuration.cardsPerPlayer
        return List(configuration.playerCount) { index ->
            Player(
                id = "player-" + (index + 1),
                displayName = "Player " + (index + 1),
                deck = selectedAndShuffled.drop(index * count).take(count)
            )
        }
    }
}

data class PreparationArrangement<T>(val cards: List<T>, val orderNumbers: Map<String, Int>)

object PreparationOrder {
    fun lock(sourceOrder: List<CharacterCard>, assignedNumbers: Map<String, Int>): List<CharacterCard> =
        lock(sourceOrder, assignedNumbers) { it.id }

    /** Generic adapter lets presentation catalogue items use the same ordering rules without engine-card fabrication. */
    fun <T> lock(sourceOrder: List<T>, assignedNumbers: Map<String, Int>, idOf: (T) -> String): List<T> {
        val ids = sourceOrder.map(idOf)
        require(ids.distinct().size == ids.size) { "Duplicate card IDs." }
        require(assignedNumbers.keys.all { id -> id in ids }) { "Number assigned to unknown card." }
        require(assignedNumbers.values.all { it > 0 } && assignedNumbers.values.distinct().size == assignedNumbers.size) {
            "Ordering numbers must be unique positive integers."
        }

        val indexed = sourceOrder.withIndex()
        val numbered = indexed.filter { idOf(it.value) in assignedNumbers }
            .sortedBy { assignedNumbers.getValue(idOf(it.value)) }
            .map { it.value }
        val unnumbered = indexed.filter { idOf(it.value) !in assignedNumbers }.map { it.value }
        return numbered + unnumbered
    }

    fun assignNext(cardId: String, current: Map<String, Int>): Map<String, Int> {
        require(cardId.isNotBlank())
        if (cardId in current) return current - cardId
        return current + (cardId to ((current.values.maxOrNull() ?: 0) + 1))
    }

    /** Reorders the visible source list and refreshes only explicitly assigned order numbers. */
    fun <T> moveAndRenumber(
        sourceOrder: List<T>,
        assignedNumbers: Map<String, Int>,
        fromIndex: Int,
        toIndex: Int,
        idOf: (T) -> String
    ): PreparationArrangement<T> {
        lock(sourceOrder, assignedNumbers, idOf)
        require(fromIndex in sourceOrder.indices && toIndex in sourceOrder.indices) { "Card index is outside the deck." }
        require(idOf(sourceOrder[fromIndex]) in assignedNumbers) { "Only numbered cards can be dragged into a new order." }
        val moved = sourceOrder.toMutableList()
        val card = moved.removeAt(fromIndex)
        moved.add(toIndex, card)
        val numberedIdsInVisibleOrder = moved.map(idOf).filter { it in assignedNumbers }
        val refreshed = numberedIdsInVisibleOrder.mapIndexed { index, id -> id to (index + 1) }.toMap()
        return PreparationArrangement(moved, refreshed)
    }
}
