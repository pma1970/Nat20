package com.mastropaolo.grimoirednd.data

import android.content.Context
import com.mastropaolo.grimoirednd.model.CharacterSheet
import com.mastropaolo.grimoirednd.model.SpellEntry
import com.mastropaolo.grimoirednd.model.formatSigned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable
data class CompendiumSpell(
    val id: String = "",
    val name: String = "",
    val nameIt: String = "",
    val level: Int = 0,
    val schoolIt: String = "",
    val classesIt: List<String> = emptyList(),
    val castingTime: String = "1A",
    val range: String = "",
    val components: String = "",
    val material: String = "",
    val duration: String = "Istantanea",
    val concentration: Boolean = false,
    val ritual: Boolean = false,
    val saveOrAttack: String = "",
    val damageTypeIt: String = "",
    val damageFormula: String = "",
    val descriptionIt: String = "",
    val descriptionEn: String = "",
    val higherLevelEn: String = "",
    val source: String = "SRD 5.1"
) {
    val isBonusAction: Boolean
        get() {
            val t = castingTime.trim().lowercase()
            return t == "1ba" || t == "ba" || t.contains("bonus")
        }

    val isReaction: Boolean
        get() {
            val t = castingTime.trim().lowercase()
            return t == "1r" || t == "r" || t.contains("reaz") || t.contains("react")
        }

    val castingTimeLabel: String
        get() = when (castingTime.trim().uppercase()) {
            "1A" -> "1 Azione"
            "1BA", "BA" -> "Azione Bonus"
            "1R", "R" -> "Reazione"
            else -> castingTime
        }

    val levelLabel: String
        get() = if (level == 0) "Trucchetto" else "${level}° Livello"

    val displayName: String
        get() = if (nameIt.isNotBlank() && !nameIt.equals(name, ignoreCase = true)) "$name ($nameIt)" else name

    /**
     * Converts this compendium spell into a ready-to-use SpellEntry for the active character,
     * computing actual Spell Save DC or Spell Attack Bonus automatically.
     */
    fun toSpellEntry(character: CharacterSheet): SpellEntry {
        val computedAttackOrSave = when {
            saveOrAttack.contains("Attacco", ignoreCase = true) ->
                formatSigned(character.spellAttackBonus())
            saveOrAttack.trim().uppercase() in setOf("FOR", "DES", "COS", "INT", "SAG", "CAR") ->
                "${saveOrAttack.trim().uppercase()} ${character.spellSaveDc()}"
            else -> saveOrAttack
        }

        val combinedDescription = buildString {
            if (descriptionIt.isNotBlank()) {
                append(descriptionIt.trim())
            } else if (descriptionEn.isNotBlank()) {
                append(descriptionEn.trim())
            }
            if (descriptionIt.isBlank() && higherLevelEn.isNotBlank()) {
                if (isNotEmpty()) append("\n\n")
                append("Ai livelli superiori: ")
                append(higherLevelEn.trim())
            }
            if (material.isNotBlank() && !contains(material.take(20), ignoreCase = true)) {
                if (isNotEmpty()) append("\n")
                append("Materiali: $material")
            }
        }

        val noteTag = listOf(schoolIt, damageTypeIt).filter { it.isNotBlank() }.joinToString(" • ")

        return SpellEntry(
            id = UUID.randomUUID().toString(),
            name = name,
            level = level,
            source = "Compendio ($source)",
            saveOrAttack = computedAttackOrSave,
            castingTime = castingTime,
            range = range,
            components = components,
            duration = duration,
            concentration = concentration,
            ritual = ritual,
            prepared = true,
            notes = noteTag,
            description = combinedDescription,
            damageFormula = damageFormula
        )
    }
}

class SpellCompendiumRepository(private val context: Context) {

    private val customSpellsFile: File
        get() = File(context.filesDir, "custom_compendium_spells.json")

    @Volatile
    private var cachedBaseSpells: List<CompendiumSpell>? = null

    suspend fun loadAllSpells(): List<CompendiumSpell> = withContext(Dispatchers.IO) {
        val base = cachedBaseSpells ?: loadBuiltInSpells().also { cachedBaseSpells = it }
        val custom = loadCustomSpells()
        mergeSpells(base, custom)
    }

    private fun loadBuiltInSpells(): List<CompendiumSpell> = runCatching {
        context.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { reader ->
            parseSpellsJson(reader.readText()).getOrDefault(emptyList())
        }
    }.getOrDefault(emptyList())

    private fun loadCustomSpells(): List<CompendiumSpell> {
        if (!customSpellsFile.exists()) return emptyList()
        return runCatching {
            val raw = customSpellsFile.readText(Charsets.UTF_8)
            parseSpellsJson(raw).getOrDefault(emptyList())
        }.getOrDefault(emptyList())
    }

    suspend fun importCustomSpells(rawJson: String): Result<Pair<Int, List<CompendiumSpell>>> =
        withContext(Dispatchers.IO) {
            parseSpellsJson(rawJson).map { incoming ->
                val sanitized = incoming.filter { it.name.isNotBlank() }.map { sp ->
                    sp.copy(
                        id = sp.id.ifBlank { "custom-${UUID.randomUUID()}" },
                        source = sp.source.ifBlank { "Homebrew" }
                    )
                }
                if (sanitized.isEmpty()) error("Nessun incantesimo valido trovato nel JSON")
                val existingCustom = loadCustomSpells()
                val mergedCustom = mergeSpells(existingCustom, sanitized)
                val serialized = compendiumJson.encodeToString(
                    ListSerializer(CompendiumSpell.serializer()),
                    mergedCustom
                )
                customSpellsFile.writeText(serialized, Charsets.UTF_8)
                val base = cachedBaseSpells ?: loadBuiltInSpells().also { cachedBaseSpells = it }
                sanitized.size to mergeSpells(base, mergedCustom)
            }
        }

    companion object {
        const val ASSET_PATH = "spells/srd_5e_spells.json"

        val ALL_CLASSES_IT = listOf(
            "Bardo",
            "Chierico",
            "Druido",
            "Mago",
            "Paladino",
            "Ranger",
            "Stregone",
            "Warlock"
        )

        val ALL_SCHOOLS_IT = listOf(
            "Abiurazione",
            "Ammaliamento",
            "Divinazione",
            "Evocazione",
            "Illusione",
            "Invocazione",
            "Necromanzia",
            "Trasmutazione"
        )

        val compendiumJson = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            encodeDefaults = true
        }

        fun parseSpellsJson(rawJson: String): Result<List<CompendiumSpell>> = runCatching {
            val trimmed = rawJson.trim()
            runCatching {
                compendiumJson.decodeFromString(
                    ListSerializer(CompendiumSpell.serializer()),
                    trimmed
                )
            }.getOrElse {
                listOf(compendiumJson.decodeFromString(CompendiumSpell.serializer(), trimmed))
            }
        }

        fun mergeSpells(
            base: List<CompendiumSpell>,
            extras: List<CompendiumSpell>
        ): List<CompendiumSpell> {
            val byName = LinkedHashMap<String, CompendiumSpell>()
            for (sp in base) {
                if (sp.name.isNotBlank()) {
                    byName[sp.name.trim().lowercase()] = sp
                }
            }
            for (sp in extras) {
                if (sp.name.isNotBlank()) {
                    byName[sp.name.trim().lowercase()] = sp
                }
            }
            return byName.values.sortedWith(compareBy<CompendiumSpell> { it.level }.thenBy { it.name })
        }

        /**
         * Maps a character's class names (Italian or English, including multiclass) to matching
         * Compendium Italian class filter names.
         */
        fun matchingCompendiumClasses(character: CharacterSheet): Set<String> {
            val rawNames = character.classes.map { it.className.lowercase() } +
                listOfNotNull(character.spellcasting?.classLabel?.lowercase())
            val joined = rawNames.joinToString(" ")
            val matched = mutableSetOf<String>()
            if (joined.contains("bard")) matched += "Bardo"
            if (joined.contains("chieric") || joined.contains("cleric")) matched += "Chierico"
            if (joined.contains("druid")) matched += "Druido"
            if (joined.contains("mag") || joined.contains("wizard")) matched += "Mago"
            if (joined.contains("paladin")) matched += "Paladino"
            if (joined.contains("ranger")) matched += "Ranger"
            if (joined.contains("stregon") || joined.contains("sorcer")) matched += "Stregone"
            if (joined.contains("warlock")) matched += "Warlock"
            return matched
        }
    }
}
