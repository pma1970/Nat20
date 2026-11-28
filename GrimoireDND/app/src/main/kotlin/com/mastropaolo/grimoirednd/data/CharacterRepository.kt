package com.mastropaolo.grimoirednd.data

import android.content.Context
import com.mastropaolo.grimoirednd.model.CharacterSheet
import com.mastropaolo.grimoirednd.model.GrimoireVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

class CharacterRepository(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val vaultFile: File
        get() = File(context.filesDir, "grimoire_vault.json")

    suspend fun loadVault(): GrimoireVault = withContext(Dispatchers.IO) {
        if (!vaultFile.exists()) {
            val seeded = GrimoireVault(
                activeCharacterId = SeedCharacters.defaultCharacters().first().id,
                darkTheme = true,
                characters = SeedCharacters.defaultCharacters()
            )
            saveVaultInternal(seeded)
            return@withContext seeded
        }
        try {
            val raw = vaultFile.readText(Charsets.UTF_8)
            val parsed = json.decodeFromString(GrimoireVault.serializer(), raw)
            if (parsed.characters.isEmpty()) {
                val seeded = parsed.copy(
                    activeCharacterId = SeedCharacters.defaultCharacters().first().id,
                    characters = SeedCharacters.defaultCharacters()
                )
                saveVaultInternal(seeded)
                seeded
            } else {
                val enriched = enrichVaultWithSeedDetails(parsed)
                if (enriched != parsed) {
                    saveVaultInternal(enriched)
                }
                enriched
            }
        } catch (_: Exception) {
            val fallback = GrimoireVault(
                activeCharacterId = SeedCharacters.defaultCharacters().first().id,
                darkTheme = true,
                characters = SeedCharacters.defaultCharacters()
            )
            saveVaultInternal(fallback)
            fallback
        }
    }

    suspend fun saveVault(vault: GrimoireVault) = withContext(Dispatchers.IO) {
        saveVaultInternal(vault)
    }

    private fun saveVaultInternal(vault: GrimoireVault) {
        val serialized = json.encodeToString(GrimoireVault.serializer(), vault)
        val tmpFile = File(context.filesDir, "grimoire_vault.json.tmp")
        tmpFile.writeText(serialized, Charsets.UTF_8)
        if (!tmpFile.renameTo(vaultFile)) {
            vaultFile.writeText(serialized, Charsets.UTF_8)
            tmpFile.delete()
        }
    }

    fun exportCharacterJson(character: CharacterSheet): String =
        json.encodeToString(CharacterSheet.serializer(), character)

    fun exportVaultJson(vault: GrimoireVault): String =
        json.encodeToString(GrimoireVault.serializer(), vault)

    /**
     * Imports either a single CharacterSheet JSON or a full GrimoireVault JSON.
     */
    fun parseImportedCharacters(rawJson: String): Result<List<CharacterSheet>> = runCatching {
        val trimmed = rawJson.trim()
        // Try full vault first
        runCatching {
            val vault = json.decodeFromString(GrimoireVault.serializer(), trimmed)
            if (vault.characters.isNotEmpty()) return@runCatching vault.characters
            error("Empty vault")
        }.getOrElse {
            // Fall back to single CharacterSheet
            val single = json.decodeFromString(CharacterSheet.serializer(), trimmed)
            listOf(single)
        }
    }

    fun duplicateCharacter(character: CharacterSheet): CharacterSheet =
        character.copy(
            id = UUID.randomUUID().toString(),
            name = "${character.name} (Copia)"
        )

    /**
     * Non-destructively fills in newly added Italian spell descriptions, damage formulas,
     * and resource details for preloaded characters without overwriting user HP, slots, or edits.
     */
    private fun enrichVaultWithSeedDetails(vault: GrimoireVault): GrimoireVault {
        val seedsById = SeedCharacters.defaultCharacters().associateBy { it.id }
        val updatedChars = vault.characters.map { char ->
            val seed = seedsById[char.id] ?: return@map char
            val seedSpellsById = seed.spellcasting?.spells?.associateBy { it.id }.orEmpty()
            val seedResById = seed.resources.associateBy { it.id }

            val updatedSpells = char.spellcasting?.let { sc ->
                sc.copy(
                    spells = sc.spells.map { sp ->
                        val ssp = seedSpellsById[sp.id]
                        if (ssp != null && sp.description.isBlank()) {
                            sp.copy(
                                notes = ssp.notes,
                                description = ssp.description,
                                damageFormula = ssp.damageFormula.ifBlank { sp.damageFormula }
                            )
                        } else sp
                    }
                )
            }
            val updatedResources = char.resources.map { r ->
                val sr = seedResById[r.id]
                if (sr != null && sr.description != r.description && r.description.length < sr.description.length) {
                    r.copy(description = sr.description)
                } else r
            }
            char.copy(spellcasting = updatedSpells, resources = updatedResources)
        }
        return vault.copy(characters = updatedChars)
    }
}
