package com.epictrump.app.domain

data class RankValidationResult(val valid: Boolean, val errors: List<String>)

/** Validates supplied ranks without choosing or assuming an owner-approved range. */
object RankCatalogueValidator {
    const val EXPECTED_CHARACTER_COUNT = 100

    fun validate(entries: List<RankCatalogueEntry>, allowedRange: IntRange?): RankValidationResult {
        val errors = mutableListOf<String>()
        if (entries.size != EXPECTED_CHARACTER_COUNT) errors += "Expected exactly 100 catalogue entries; found ${entries.size}."
        val ids = entries.map { it.characterId }
        if (ids.any(String::isBlank)) errors += "Character IDs must not be blank."
        if (ids.distinct().size != ids.size) errors += "Duplicate character IDs exist."
        if (allowedRange == null) errors += "The owner-approved Rank range is not configured."
        val missing = entries.filter { it.rank == null }.map { it.characterId }
        if (missing.isNotEmpty()) errors += "Missing Rank for ${missing.size} character(s)."
        val ranks = entries.mapNotNull { it.rank }
        if (ranks.any { it <= 0 }) errors += "Rank values must be positive integers."
        if (ranks.distinct().size != ranks.size) errors += "Duplicate Rank values exist."
        if (allowedRange != null && ranks.any { it !in allowedRange }) errors += "A Rank is outside the approved range."
        return RankValidationResult(errors.isEmpty(), errors)
    }
}
