package com.epictrump.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import com.epictrump.app.domain.RankCatalogueEntry
import com.epictrump.app.domain.RankCatalogueValidator

class EpicTrumpCatalogueTest {
    @Test
    fun catalogueContainsTheApprovedHundredUniqueNames() {
        assertEquals(100, EpicTrumpCatalogue.characters.size)
        assertEquals(50, EpicTrumpCatalogue.characters.count { it.epic == CollectionEpic.RAMAYANA })
        assertEquals(50, EpicTrumpCatalogue.characters.count { it.epic == CollectionEpic.MAHABHARATA })
        assertEquals(100, EpicTrumpCatalogue.characters.map { it.id }.toSet().size)
        assertEquals(100, EpicTrumpCatalogue.characters.map { it.name to it.epic }.toSet().size)
    }

    @Test
    fun ownerSuppliedRankAndAttributeValuesRemainUnset() {
        EpicTrumpCatalogue.characters.forEach { character ->
            assertNull(character.rank)
            assertEquals(EpicTrumpCatalogue.attributeDefinitions.map { it.key }.toSet(), character.attributes.keys)
            assertTrue(character.attributes.values.all { it == null })
        }
    }

    @Test
    fun artworkAssetPathsFollowTheLocalCatalogueConvention() {
        EpicTrumpCatalogue.characters.forEach { character ->
            assertTrue(character.artworkAsset.startsWith("cards/"))
            assertTrue(character.artworkAsset.endsWith(".webp"))
        }
    }

    @Test
    fun currentCatalogueReportsMissingRanksWithinApprovedRangeWithoutChangingAssignments() {
        val before = EpicTrumpCatalogue.characters.map { it.rank }
        val result = EpicTrumpCatalogue.validateRanks(approvedRange = 1..100)
        assertTrue(result.errors.any { it.contains("Missing Rank for 100") })
        assertFalse(result.errors.any { it.contains("outside the approved range") })
        assertEquals(before, EpicTrumpCatalogue.characters.map { it.rank })
    }

    @Test
    fun rankValidatorRejectsDuplicateMissingAndOutOfRangeValues() {
        val ids = (1..100).map { "character-$it" }
        val valid = ids.mapIndexed { index, id -> RankCatalogueEntry(id, index + 1) }
        assertTrue(RankCatalogueValidator.validate(valid, 1..100).valid)

        val duplicate = valid.toMutableList().also { it[99] = it[99].copy(rank = 1) }
        assertTrue(RankCatalogueValidator.validate(duplicate, 1..100).errors.any { it.contains("Duplicate Rank") })

        val missing = valid.toMutableList().also { it[20] = it[20].copy(rank = null) }
        assertTrue(RankCatalogueValidator.validate(missing, 1..100).errors.any { it.contains("Missing Rank") })

        assertTrue(RankCatalogueValidator.validate(valid, 1..99).errors.any { it.contains("outside the approved range") })
    }

    @Test
    fun validatingAnApprovedRankMappingDoesNotReassignRanks() {
        val entries = (1..100).map { index -> RankCatalogueEntry("character-$index", index) }
        val before = entries.toList()

        assertTrue(RankCatalogueValidator.validate(entries, 1..100).valid)
        assertEquals(before, entries)
    }
}
