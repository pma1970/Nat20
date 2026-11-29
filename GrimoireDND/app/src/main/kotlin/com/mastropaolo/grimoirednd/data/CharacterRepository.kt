package com.mastropaolo.grimoirednd.data

import android.content.Context
import android.net.Uri
import com.mastropaolo.grimoirednd.model.CharacterSheet
import com.mastropaolo.grimoirednd.model.GrimoireVault
import com.mastropaolo.grimoirednd.model.WorldMapEntry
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
            val defaultMaps = SeedMaps.defaultMaps()
            val seeded = GrimoireVault(
                activeCharacterId = SeedCharacters.defaultCharacters().first().id,
                activeMapId = defaultMaps.first().id,
                darkTheme = true,
                characters = SeedCharacters.defaultCharacters(),
                maps = defaultMaps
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

    suspend fun importCustomMapImage(
        uri: Uri,
        name: String,
        subtitle: String
    ): Result<WorldMapEntry> = withContext(Dispatchers.IO) {
        runCatching {
            val mapsDir = File(context.filesDir, "maps").apply { mkdirs() }
            val mapId = UUID.randomUUID().toString()
            val destFile = File(mapsDir, "map_$mapId.img")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Impossibile leggere l'immagine selezionata")
            WorldMapEntry(
                id = mapId,
                name = name.ifBlank { "Mappa Personalizzata" },
                regionSubtitle = subtitle.ifBlank { "Mappa importata in locale" },
                builtInKey = null,
                localImagePath = destFile.absolutePath,
                pins = emptyList()
            )
        }
    }

    fun deleteCustomMapFile(localImagePath: String?) {
        if (!localImagePath.isNullOrBlank()) {
            runCatching { File(localImagePath).delete() }
        }
    }

    /**
     * Non-destructively updates preloaded seed characters with localized Italian labels,
     * spell metadata/descriptions, items, and attacks while preserving the player's live state
     * (current HP, temp HP, hit dice spent, used spell slots, current resource counters, coins,
     * custom notes, and any custom items/spells/features added by the user).
     */
    private fun enrichVaultWithSeedDetails(vault: GrimoireVault): GrimoireVault {
        val currentVersion = 2
        val forceLocalizationSync = vault.version < currentVersion
        val seedsById = SeedCharacters.defaultCharacters().associateBy { it.id }

        val updatedChars = vault.characters.map { char ->
            val seed = seedsById[char.id] ?: return@map char
            val seedSpellsById = seed.spellcasting?.spells?.associateBy { it.id }.orEmpty()
            val seedResById = seed.resources.associateBy { it.id }
            val seedAttacksById = seed.attacks.associateBy { it.id }
            val seedFeaturesById = seed.features.associateBy { it.id }
            val seedItemsById = seed.inventory.items.associateBy { it.id }

            val updatedSpells = char.spellcasting?.let { sc ->
                sc.copy(
                    classLabel = if (forceLocalizationSync) seed.spellcasting?.classLabel ?: sc.classLabel else sc.classLabel,
                    spells = sc.spells.map { sp ->
                        val ssp = seedSpellsById[sp.id]
                        if (ssp != null && (forceLocalizationSync || sp.description.isBlank())) {
                            sp.copy(
                                source = ssp.source,
                                saveOrAttack = ssp.saveOrAttack,
                                castingTime = ssp.castingTime,
                                range = ssp.range,
                                duration = ssp.duration,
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
                if (sr != null && (forceLocalizationSync || r.description.length < sr.description.length)) {
                    r.copy(
                        name = sr.name,
                        category = sr.category,
                        description = sr.description
                    )
                } else r
            }

            if (!forceLocalizationSync) {
                return@map char.copy(spellcasting = updatedSpells, resources = updatedResources)
            }

            val updatedClasses = char.classes.map { cls ->
                val scls = seed.classes.find { it.id == cls.id }
                if (scls != null) cls.copy(className = scls.className, subclassName = scls.subclassName) else cls
            }
            val updatedAttacks = char.attacks.map { atk ->
                val satk = seedAttacksById[atk.id]
                if (satk != null) atk.copy(name = satk.name, damageType = satk.damageType, notes = satk.notes) else atk
            }
            val updatedFeatures = char.features.map { f ->
                val sf = seedFeaturesById[f.id]
                if (sf != null) f.copy(name = sf.name, description = sf.description) else f
            }
            val updatedItems = char.inventory.items.map { item ->
                val sitem = seedItemsById[item.id]
                if (sitem != null) item.copy(name = sitem.name, notes = sitem.notes) else item
            }

            char.copy(
                species = seed.species,
                background = seed.background,
                alignment = seed.alignment,
                size = seed.size,
                experienceText = seed.experienceText,
                classes = updatedClasses,
                savingThrowNotes = seed.savingThrowNotes,
                combat = char.combat.copy(
                    armorClassNote = seed.combat.armorClassNote,
                    speedText = seed.combat.speedText,
                    senses = seed.combat.senses
                ),
                attacks = updatedAttacks,
                resources = updatedResources,
                spellcasting = updatedSpells,
                features = updatedFeatures,
                proficiencies = seed.proficiencies,
                inventory = char.inventory.copy(items = updatedItems)
            )
        }
        val seedMaps = SeedMaps.defaultMaps()
        val seedById = seedMaps.associateBy { it.id }
        // Remove retired illustrated map (faerun_5e.jpg) while preserving user pins & custom imported maps
        val cleanedExistingMaps = vault.maps
            .filterNot { it.builtInKey == SeedMaps.LEGACY_KEY_FAERUN_ILLUSTRATED || it.id == "map-fr-faerun-hd" }
            .map { existing ->
                val seed = seedById[existing.id]
                if (seed != null && existing.builtInKey != null) {
                    existing.copy(regionSubtitle = seed.regionSubtitle)
                } else {
                    existing
                }
            }
        val existingMapIds = cleanedExistingMaps.map { it.id }.toSet()
        val missingSeedMaps = seedMaps.filterNot { it.id in existingMapIds }
        val ensuredMaps = if (cleanedExistingMaps.isEmpty()) {
            seedMaps
        } else if (missingSeedMaps.isNotEmpty()) {
            missingSeedMaps + cleanedExistingMaps
        } else {
            cleanedExistingMaps
        }
        val ensuredActiveMapId = vault.activeMapId
            ?.takeIf { id -> ensuredMaps.any { it.id == id } }
            ?: ensuredMaps.firstOrNull()?.id
        return vault.copy(
            version = maxOf(vault.version, currentVersion),
            activeMapId = ensuredActiveMapId,
            characters = updatedChars,
            maps = ensuredMaps
        )
    }
}
