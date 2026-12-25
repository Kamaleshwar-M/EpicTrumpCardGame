package com.epictrump.app.data

import com.epictrump.app.domain.RankCatalogueEntry
import com.epictrump.app.domain.RankCatalogueValidator
import com.epictrump.app.domain.RankValidationResult

data class AttributeDefinition(val key: String, val label: String)

enum class CollectionEpic(val label: String) { RAMAYANA("Ramayana"), MAHABHARATA("Mahabharata") }

/**
 * Presentation catalogue entries deliberately leave rank and attribute values unset until supplied
 * by the owner. Artwork paths are stable local-asset targets with an in-app fallback meanwhile.
 */
data class CatalogueCharacter(
    val id: String,
    val name: String,
    val epic: CollectionEpic,
    val artworkAsset: String,
    val rank: Int? = null,
    val attributes: Map<String, Int?> = EpicTrumpCatalogue.attributeDefinitions.associate { it.key to null }
)

object EpicTrumpCatalogue {
    val attributeDefinitions = listOf(
        AttributeDefinition("POWER", "POWER"),
        AttributeDefinition("SPEED", "SPEED"),
        AttributeDefinition("WISDOM", "WISDOM"),
        AttributeDefinition("STRATEGY", "STRATEGY"),
        AttributeDefinition("COURAGE", "COURAGE"),
        AttributeDefinition("DEVOTION", "DEVOTION")
    )

    private fun character(epic: CollectionEpic, name: String): CatalogueCharacter {
        val id = epic.name.lowercase() + "_" + name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        return CatalogueCharacter(id, name, epic, "cards/$id.webp")
    }

    val characters: List<CatalogueCharacter> = listOf(
        "Rama", "Sita", "Lakshmana", "Bharata", "Shatrughna", "Hanuman", "Ravana", "Lava", "Dasharatha", "Kaikeyi",
        "Kausalya", "Sumitra", "Janaka", "Urmila", "Mandavi", "Shrutakirti", "Vibhishana", "Kumbhakarna", "Indrajit", "Surpanakha",
        "Maricha", "Subahu", "Tataka", "Jatayu", "Sampati", "Sugriva", "Vali", "Angada", "Jambavan", "Nala",
        "Nila", "Tara", "Ruma", "Akampana", "Prahasta", "Atikaya", "Trishira", "Devantaka", "Narantaka", "Ahiravana",
        "Shabari", "Ahalya", "Vishwamitra", "Vashistha", "Agastya", "Parashurama", "Guha", "Valmiki", "Sumantra", "Trijata"
    ).map { character(CollectionEpic.RAMAYANA, it) } + listOf(
        "Krishna", "Arjuna", "Karna", "Bhima", "Yudhishthira", "Nakula", "Sahadeva", "Duryodhana", "Dushasana", "Bhishma",
        "Dronacharya", "Ashwatthama", "Kripacharya", "Shakuni", "Gandhari", "Dhritarashtra", "Kunti", "Madri", "Draupadi", "Subhadra",
        "Abhimanyu", "Ghatotkacha", "Vidura", "Pandu", "Shantanu", "Satyavati", "Vyasa", "Balarama", "Satyaki", "Kritavarma",
        "Jayadratha", "Shalya", "Shikhandi", "Dhrishtadyumna", "Dhrishtaketu", "Virata", "Uttara", "Ganga", "Hidimbi", "Hidimba",
        "Barbarika", "Ekalavya", "Jarasandha", "Shishupala", "Rukmini", "Devaki", "Vasudeva", "Ugrasena", "Sanjaya", "Yuyutsu"
    ).map { character(CollectionEpic.MAHABHARATA, it) }

    fun validateRanks(approvedRange: IntRange?): RankValidationResult =
        RankCatalogueValidator.validate(characters.map { RankCatalogueEntry(it.id, it.rank) }, approvedRange)

    init {
        require(characters.size == 100)
        require(characters.count { it.epic == CollectionEpic.RAMAYANA } == 50)
        require(characters.count { it.epic == CollectionEpic.MAHABHARATA } == 50)
        require(characters.map { it.id }.distinct().size == 100)
    }
}
