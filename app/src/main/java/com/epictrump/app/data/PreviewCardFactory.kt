package com.epictrump.app.data

import com.epictrump.app.domain.CharacterCard
import com.epictrump.app.domain.DeckConfiguration
import com.epictrump.app.domain.DeckDistributor
import com.epictrump.app.domain.Epic
import com.epictrump.app.domain.Player
import kotlin.random.Random

/**
 * Deterministic presentation-only data. Rank and values are generated for the demo flow and must
 * never be treated as approved catalogue data. Preview Rank is stable by character identity so
 * human and AI copies of the same character never receive different values. POWER is scripted to show a win, a tie, repeated
 * Clash, and eventual Game Over when the engine's normal completion condition is reached.
 */
object PreviewCardFactory {
    fun createDemoPlayers(
        configuration: DeckConfiguration,
        seed: Int = 42_617
    ): List<Player> {
        val catalogue = EpicTrumpCatalogue.characters.mapIndexed { index, character ->
            CharacterCard(
                id = character.id,
                name = character.name,
                epic = if (character.epic == CollectionEpic.RAMAYANA) Epic.RAMAYANA else Epic.MAHABHARATA,
                artworkAsset = character.artworkAsset,
                rank = index + 1,
                attributes = EpicTrumpCatalogue.attributeDefinitions.associate { it.key to 1 }
            )
        }
        val random = Random(seed)
        val rankOne = catalogue.first { it.rank == 1 }
        val selected = (listOf(rankOne) + catalogue.filterNot { it.id == rankOne.id }.shuffled(random).take(configuration.totalCards - 1))
        return DeckDistributor.distribute(selected, configuration, random).mapIndexed { playerIndex, player ->
            player.copy(
                displayName = "Preview Player " + (playerIndex + 1),
                deck = player.deck.mapIndexed { position, card ->
                    card.copy(
                        attributes = demoAttributes(playerIndex, position, card.id)
                    )
                }
            )
        }
    }

    private fun demoAttributes(playerIndex: Int, position: Int, cardId: String): Map<String, Int> =
        EpicTrumpCatalogue.attributeDefinitions.mapIndexed { attributeIndex, definition ->
            val value = if (definition.key == "POWER") {
                when (position) {
                    0 -> when (playerIndex) { 0 -> 12; 1 -> 8; else -> 5 - playerIndex }
                    1 -> if (playerIndex < 2) 7 else 2
                    2 -> if (playerIndex < 2) 8 else 2
                    3 -> when (playerIndex) { 0 -> 10; 1 -> 3; else -> 2 }
                    else -> if (playerIndex == 0) 12 else 1
                }
            } else {
                val stableIdValue = cardId.fold(0) { total, char -> total + char.code }
                ((stableIdValue + playerIndex * 7 + position * 3 + attributeIndex) % 10) + 1
            }
            definition.key to value
        }.toMap()

}


