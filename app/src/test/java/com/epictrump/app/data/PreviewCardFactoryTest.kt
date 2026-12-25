package com.epictrump.app.data

import com.epictrump.app.domain.DeckConfiguration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewCardFactoryTest {
    @Test
    fun demoRanksAreStableByCharacterAndRankOneIsAlwaysDealtExactlyOnce() {
        listOf(DeckConfiguration(2, 50), DeckConfiguration(3, 75), DeckConfiguration(4, 100)).forEach { config ->
            val players = PreviewCardFactory.createDemoPlayers(config)
            val cards = players.flatMap { it.deck }
            assertEquals(config.totalCards, cards.size)
            assertEquals(1, cards.count { it.rank == 1 })
            cards.forEach { card ->
                val catalogueIndex = EpicTrumpCatalogue.characters.indexOfFirst { it.id == card.id }
                assertTrue(catalogueIndex >= 0)
                assertEquals(catalogueIndex + 1, card.rank)
            }
        }
    }
}
