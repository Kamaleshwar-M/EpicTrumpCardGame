package com.epictrump.app.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterReviewDataTest {
    @Test
    fun artworkManifestMapsEachCatalogueEntryExactlyOnceAndPromptsCoverAllEntries() {
        val root = projectRoot()
        val manifest = File(root, "docs/ARTWORK_MANIFEST.md").readText()
        val manifestMatches = Regex("(?m)^\\| (ramayana|mahabharata) \\| (.+?) \\| `([^`]+)` \\| `cards/([^`]+)` \\| Missing \\| NOT_GENERATED \\| NOT_REVIEWED \\|")
            .findAll(manifest)
            .toList()
        val manifestRows = manifestMatches.map { it.groupValues[2] to it.groupValues[1].uppercase() }
        assertEquals(100, manifestMatches.size)
        assertEquals(100, manifestRows.toSet().size)
        assertEquals(100, manifestMatches.map { it.groupValues[3] }.toSet().size)
        assertTrue(manifestMatches.all { it.groupValues[3] == it.groupValues[4].removeSuffix(".webp") })
        assertEquals(EpicTrumpCatalogue.characters.map { it.name to it.epic.name }.toSet(), manifestRows.toSet())

        val prompts = File(root, "docs/CHARACTER_ARTWORK_PROMPTS.md").readText()
        val promptEntries = Regex("(?m)^## (.+) — (Ramayana|Mahabharata)$")
            .findAll(prompts)
            .map { it.groupValues[1] to it.groupValues[2].uppercase() }
            .toSet()
        assertEquals(100, promptEntries.size)
        assertEquals(EpicTrumpCatalogue.characters.map { it.name to it.epic.name }.toSet(), promptEntries)
    }

    @Test
    fun sevenBenchmarkRecordsHaveSixBoundedScoresAndPerAttributeReviewStatus() {
        val root = projectRoot()
        val json = File(root, "docs/scoring/benchmark_proposals.json").readText()
        assertTrue(json.contains("\"status\": \"OWNER_REVIEW_REQUIRED\""))
        assertTrue(json.contains("\"remainingCharactersScored\": false"))
        val scoreBlocks = Regex("(?s)\"scores\": \\{(.*?)\\}").findAll(json).map { it.groupValues[1] }.toList()
        assertEquals(7, scoreBlocks.size)
        val expectedKeys = setOf("POWER", "SPEED", "WISDOM", "STRATEGY", "COURAGE", "DEVOTION")
        scoreBlocks.forEach { block ->
            val values = Regex("\"([A-Z]+)\": (\\d+)").findAll(block).associate { it.groupValues[1] to it.groupValues[2].toInt() }
            assertEquals(expectedKeys, values.keys)
            assertTrue(values.values.all { it in 1..100 })
            assertFalse(block.contains("RANK"))
        }
        assertEquals(42, Regex("OWNER_REVIEW_REQUIRED").findAll(json).count() - 1)
    }

    private fun projectRoot(): File {
        var candidate: File? = File(System.getProperty("user.dir")).absoluteFile
        while (candidate != null) {
            if (File(candidate, "docs/ARTWORK_MANIFEST.md").isFile) return candidate
            candidate = candidate.parentFile
        }
        error("Could not locate the project documentation root from ${System.getProperty("user.dir")}")
    }
}
