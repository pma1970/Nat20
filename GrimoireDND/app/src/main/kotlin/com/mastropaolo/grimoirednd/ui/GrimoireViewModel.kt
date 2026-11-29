package com.mastropaolo.grimoirednd.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mastropaolo.grimoirednd.data.CharacterRepository
import com.mastropaolo.grimoirednd.data.ClassOptionEntry
import com.mastropaolo.grimoirednd.data.CompendiumCreature
import com.mastropaolo.grimoirednd.data.CompendiumExtrasRepository
import com.mastropaolo.grimoirednd.data.CompendiumItem
import com.mastropaolo.grimoirednd.data.CompendiumSpell
import com.mastropaolo.grimoirednd.data.SeedCharacters
import com.mastropaolo.grimoirednd.data.SpellCompendiumRepository
import com.mastropaolo.grimoirednd.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ConcentrationCheckPrompt(
    val spellName: String,
    val damageTaken: Int,
    val dc: Int,
    val hasAdvantage: Boolean
)

data class GrimoireUiState(
    val isLoaded: Boolean = false,
    val vault: GrimoireVault = GrimoireVault(),
    val compendiumSpells: List<CompendiumSpell> = emptyList(),
    val compendiumCreatures: List<CompendiumCreature> = emptyList(),
    val compendiumItems: List<CompendiumItem> = emptyList(),
    val isCompendiumLoading: Boolean = true,
    val rollHistory: List<DiceRollResult> = emptyList(),
    val rollMode: RollMode = RollMode.NORMAL,
    val latestRollBanner: DiceRollResult? = null,
    val concentrationPrompt: ConcentrationCheckPrompt? = null,
    val statusMessage: String? = null
) {
    val activeCharacter: CharacterSheet?
        get() = vault.characters.find { it.id == vault.activeCharacterId }
            ?: vault.characters.firstOrNull()

    val activeMap: WorldMapEntry?
        get() = vault.maps.find { it.id == vault.activeMapId }
            ?: vault.maps.firstOrNull()
}

class GrimoireViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CharacterRepository(application.applicationContext)
    private val compendiumRepository = SpellCompendiumRepository(application.applicationContext)
    private val compendiumExtrasRepository = CompendiumExtrasRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(GrimoireUiState())
    val uiState: StateFlow<GrimoireUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.loadVault()
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    vault = loaded
                )
            }
        }
        viewModelScope.launch {
            val spells = compendiumRepository.loadAllSpells()
            val creatures = compendiumExtrasRepository.loadCreatures()
            val items = compendiumExtrasRepository.loadItems()
            _uiState.update {
                it.copy(
                    compendiumSpells = spells,
                    compendiumCreatures = creatures,
                    compendiumItems = items,
                    isCompendiumLoading = false
                )
            }
        }
    }

    private fun persistVault(newVault: GrimoireVault, statusMessage: String? = null) {
        _uiState.update { state ->
            state.copy(
                vault = newVault,
                statusMessage = statusMessage ?: state.statusMessage
            )
        }
        viewModelScope.launch {
            repository.saveVault(newVault)
        }
    }

    fun updateActiveCharacter(
        statusMessage: String? = null,
        transform: (CharacterSheet) -> CharacterSheet
    ) {
        val currentVault = _uiState.value.vault
        val active = _uiState.value.activeCharacter ?: return
        val updated = transform(active)
        val newList = currentVault.characters.map { if (it.id == active.id) updated else it }
        persistVault(currentVault.copy(characters = newList), statusMessage)
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun clearRollBanner() {
        _uiState.update { it.copy(latestRollBanner = null) }
    }

    fun toggleDarkTheme() {
        val v = _uiState.value.vault
        persistVault(v.copy(darkTheme = !v.darkTheme))
    }

    fun toggleKeepScreenOn() {
        val v = _uiState.value.vault
        val next = !v.keepScreenOn
        persistVault(
            v.copy(keepScreenOn = next),
            statusMessage = if (next) "Schermo sempre acceso attivo" else "Schermo sempre acceso disattivato"
        )
    }

    fun selectCharacter(id: String) {
        val v = _uiState.value.vault
        if (v.characters.any { it.id == id }) {
            persistVault(v.copy(activeCharacterId = id))
        }
    }

    fun createCharacter(
        name: String,
        species: String,
        template: SeedCharacters.NewCharacterTemplate,
        ruleset: RulesetEdition
    ) {
        val v = _uiState.value.vault
        val created = SeedCharacters.createFromTemplate(
            name = name,
            species = species,
            template = template,
            ruleset = ruleset,
            playerName = _uiState.value.activeCharacter?.playerName?.ifBlank { "MastroPaolo" } ?: "MastroPaolo"
        )
        persistVault(
            v.copy(
                activeCharacterId = created.id,
                characters = v.characters + created
            ),
            statusMessage = "Creato ${created.name}"
        )
    }

    fun duplicateCharacter(id: String) {
        val v = _uiState.value.vault
        val source = v.characters.find { it.id == id } ?: return
        val copy = repository.duplicateCharacter(source)
        persistVault(
            v.copy(
                activeCharacterId = copy.id,
                characters = v.characters + copy
            ),
            statusMessage = "Duplicato ${copy.name}"
        )
    }

    fun renameCharacter(id: String, newName: String) {
        val cleanName = newName.trim()
        if (cleanName.isBlank()) return
        val v = _uiState.value.vault
        if (v.characters.none { it.id == id }) return
        val updated = v.characters.map { ch ->
            if (ch.id == id) ch.copy(name = cleanName) else ch
        }
        persistVault(
            v.copy(characters = updated),
            statusMessage = "Personaggio rinominato in \"$cleanName\""
        )
    }

    fun deleteCharacter(id: String) {
        val v = _uiState.value.vault
        if (v.characters.size <= 1) {
            _uiState.update { it.copy(statusMessage = "Serve almeno un personaggio nell'archivio.") }
            return
        }
        val remaining = v.characters.filterNot { it.id == id }
        val newActive = if (v.activeCharacterId == id) remaining.first().id else v.activeCharacterId
        persistVault(
            v.copy(activeCharacterId = newActive, characters = remaining),
            statusMessage = "Personaggio rimosso"
        )
    }

    // --- Combat & Vitals ---

    fun adjustHp(delta: Int) {
        val activeBefore = _uiState.value.activeCharacter
        val concSpell = activeBefore?.combat?.concentratingOn?.takeIf { it.isNotBlank() }
        updateActiveCharacter { char ->
            val c = char.combat
            if (delta < 0) {
                var damage = -delta
                var newTemp = c.tempHp
                if (newTemp > 0) {
                    val absorbed = minOf(newTemp, damage)
                    newTemp -= absorbed
                    damage -= absorbed
                }
                val newHp = (c.currentHp - damage).coerceIn(0, c.effectiveMaxHp)
                char.copy(combat = c.copy(currentHp = newHp, tempHp = newTemp))
            } else {
                val newHp = (c.currentHp + delta).coerceIn(0, c.effectiveMaxHp)
                char.copy(
                    combat = c.copy(
                        currentHp = newHp,
                        deathSaveSuccesses = if (newHp > 0) 0 else c.deathSaveSuccesses,
                        deathSaveFailures = if (newHp > 0) 0 else c.deathSaveFailures
                    )
                )
            }
        }
        if (delta < 0 && activeBefore != null && concSpell != null) {
            val dmg = -delta
            val dc = maxOf(10, dmg / 2)
            _uiState.update {
                it.copy(
                    concentrationPrompt = ConcentrationCheckPrompt(
                        spellName = concSpell,
                        damageTaken = dmg,
                        dc = dc,
                        hasAdvantage = activeBefore.hasConcentrationAdvantage
                    )
                )
            }
        }
    }

    fun dismissConcentrationPrompt() {
        _uiState.update { it.copy(concentrationPrompt = null) }
    }

    fun rollConcentrationCheck() {
        val prompt = _uiState.value.concentrationPrompt ?: return
        val active = _uiState.value.activeCharacter ?: return
        val conSave = active.savingThrowBonus(Ability.CON)
        val mode = if (prompt.hasAdvantage) RollMode.ADVANTAGE else _uiState.value.rollMode
        val result = DiceRoller.rollD20("TS Concentrazione (${prompt.spellName})", conSave, mode)
        recordRoll(result)
        val passed = result.total >= prompt.dc
        _uiState.update { it.copy(concentrationPrompt = null) }
        if (passed) {
            _uiState.update {
                it.copy(statusMessage = "Concentrazione mantenuta! (${result.total} vs CD ${prompt.dc})")
            }
        } else {
            updateActiveCharacter(statusMessage = "Concentrazione persa su ${prompt.spellName} (${result.total} vs CD ${prompt.dc})") { char ->
                char.copy(combat = char.combat.copy(concentratingOn = null))
            }
        }
    }

    fun setExhaustionLevel(level: Int) {
        updateActiveCharacter { char ->
            char.copy(combat = char.combat.copy(exhaustionLevel = level.coerceIn(0, 6)))
        }
    }

    fun setFiendishResilience(damageType: String) {
        updateActiveCharacter(
            statusMessage = if (damageType.isBlank()) "Fiendish Resilience azzerata" else "Fiendish Resilience: resistenza a $damageType"
        ) { char ->
            char.copy(combat = char.combat.copy(fiendishResilienceType = damageType.trim()))
        }
    }

    fun chargeBastionOfLaw(spToSpend: Int) {
        val spend = spToSpend.coerceIn(1, 5)
        updateActiveCharacter(statusMessage = "Bastion of Law attivo con ${spend}d8!") { char ->
            val spIdx = char.resources.indexOfFirst { it.name.contains("Font of Magic", ignoreCase = true) }
            val bastionIdx = char.resources.indexOfFirst { it.name.contains("Bastion of Law", ignoreCase = true) }
            if (spIdx < 0 || bastionIdx < 0 || char.resources[spIdx].current < spend) return@updateActiveCharacter char
            char.copy(
                resources = char.resources.mapIndexed { idx, r ->
                    when (idx) {
                        spIdx -> r.copy(current = (r.current - spend).coerceAtLeast(0))
                        bastionIdx -> r.copy(current = spend.coerceAtMost(r.max))
                        else -> r
                    }
                }
            )
        }
    }

    fun rollBastionOfLawWard(diceCount: Int) {
        val active = _uiState.value.activeCharacter ?: return
        val bastion = active.resources.find { it.name.contains("Bastion of Law", ignoreCase = true) } ?: return
        val spend = diceCount.coerceIn(1, bastion.current.coerceAtLeast(1))
        if (bastion.current < spend) return
        val roll = DiceRoller.rollMultiple("Bastion of Law (Scudo)", spend, 8, 0)
        recordRoll(roll)
        updateActiveCharacter(statusMessage = "Bastion of Law riduce il danno di ${roll.total}!") { char ->
            char.copy(
                resources = char.resources.map { r ->
                    if (r.id == bastion.id) r.copy(current = (r.current - spend).coerceAtLeast(0)) else r
                }
            )
        }
    }

    fun convertSlotToSorceryPoints(slotLevel: Int) {
        val active = _uiState.value.activeCharacter ?: return
        val updated = active.convertSlotToSorceryPoints(slotLevel)
        if (updated != null) {
            updateActiveCharacter(statusMessage = "Convertito slot ${slotLevel}° → +$slotLevel Punti Stregoneria") { updated }
        }
    }

    fun createSlotFromSorceryPoints(slotLevel: Int) {
        val active = _uiState.value.activeCharacter ?: return
        val cost = fontOfMagicSlotCost(slotLevel) ?: return
        val updated = active.createSlotFromSorceryPoints(slotLevel)
        if (updated != null) {
            updateActiveCharacter(statusMessage = "Creato slot di ${slotLevel}° livello (-$cost SP)") { updated }
        }
    }

    fun levelUpClass(classIndex: Int, hpGain: Int, autoUpdateSlots: Boolean) {
        updateActiveCharacter(statusMessage = "Livello aumentato! +$hpGain PF max") { char ->
            char.applyLevelUp(classIndex, hpGain, autoUpdateSlots)
        }
    }

    fun saveJournalEntry(entry: CampaignJournalEntry) {
        updateActiveCharacter { char ->
            val exists = char.journalEntries.any { it.id == entry.id }
            val next = if (exists) {
                char.journalEntries.map { if (it.id == entry.id) entry else it }
            } else {
                listOf(entry) + char.journalEntries
            }
            char.copy(journalEntries = next)
        }
    }

    fun toggleJournalCompleted(entryId: String) {
        updateActiveCharacter { char ->
            char.copy(
                journalEntries = char.journalEntries.map { e ->
                    if (e.id == entryId) e.copy(completed = !e.completed) else e
                }
            )
        }
    }

    fun deleteJournalEntry(entryId: String) {
        updateActiveCharacter { char ->
            char.copy(journalEntries = char.journalEntries.filterNot { it.id == entryId })
        }
    }

    fun setTempHp(tempHp: Int) {
        updateActiveCharacter { char ->
            char.copy(combat = char.combat.copy(tempHp = tempHp.coerceAtLeast(0)))
        }
    }

    fun setTempMaxHpBonus(bonus: Int) {
        updateActiveCharacter { char ->
            val c = char.combat
            val safeBonus = bonus.coerceIn(0, 200)
            val delta = safeBonus - c.tempMaxHpBonus
            val newEffMax = (c.maxHp + safeBonus).coerceAtLeast(1)
            val newCurrent = if (delta > 0) {
                (c.currentHp + delta).coerceAtMost(newEffMax)
            } else {
                c.currentHp.coerceAtMost(newEffMax)
            }
            char.copy(combat = c.copy(tempMaxHpBonus = safeBonus, currentHp = newCurrent))
        }
    }

    fun setTempAcBonus(bonus: Int, label: String) {
        updateActiveCharacter { char ->
            char.copy(
                combat = char.combat.copy(
                    tempAcBonus = bonus.coerceIn(-10, 20),
                    tempAcLabel = if (bonus == 0) "" else label.trim()
                )
            )
        }
    }

    fun toggleInspiration() {
        updateActiveCharacter { char -> char.copy(heroicInspiration = !char.heroicInspiration) }
    }

    fun setConcentration(spellName: String?) {
        updateActiveCharacter { char ->
            char.copy(combat = char.combat.copy(concentratingOn = spellName?.ifBlank { null }))
        }
    }

    fun toggleCondition(condition: String) {
        updateActiveCharacter { char ->
            val list = char.combat.conditions
            val next = if (condition in list) list - condition else list + condition
            char.copy(combat = char.combat.copy(conditions = next))
        }
    }

    fun setDeathSaves(successes: Int, failures: Int) {
        updateActiveCharacter { char ->
            char.copy(
                combat = char.combat.copy(
                    deathSaveSuccesses = successes.coerceIn(0, 3),
                    deathSaveFailures = failures.coerceIn(0, 3)
                )
            )
        }
    }

    fun rollDeathSave() {
        val active = _uiState.value.activeCharacter ?: return
        val roll = DiceRoller.rollD20("TS contro la Morte", 0, RollMode.NORMAL)
        recordRoll(roll)
        val updated = active.applyDeathSaveRoll(roll.total)
        val msg = when {
            roll.isNat20 -> "20 NATURALE! Torni cosciente con 1 PF!"
            roll.isNat1 -> if (updated.combat.deathSaveFailures >= 3) "1 naturale: 3 fallimenti contro la morte!" else "1 naturale: +2 fallimenti!"
            roll.total >= 10 -> if (updated.combat.deathSaveSuccesses >= 3) "Stabilizzato! (3 successi)" else "TS Morte: Successo (${updated.combat.deathSaveSuccesses}/3)"
            else -> if (updated.combat.deathSaveFailures >= 3) "3 fallimenti contro la morte!" else "TS Morte: Fallimento (${updated.combat.deathSaveFailures}/3)"
        }
        updateActiveCharacter(statusMessage = msg) { updated }
    }

    fun cycleSkillProficiency(skill: Skill) {
        updateActiveCharacter { char ->
            val current = char.skillProficiencies[skill] ?: ProficiencyLevel.NONE
            val nextMap = char.skillProficiencies.toMutableMap()
            val nextLevel = current.next()
            if (nextLevel == ProficiencyLevel.NONE) nextMap.remove(skill) else nextMap[skill] = nextLevel
            char.copy(skillProficiencies = nextMap)
        }
    }

    fun setSkillProficiency(skill: Skill, level: ProficiencyLevel) {
        updateActiveCharacter(statusMessage = "Abilità ${skill.nameIt} aggiornata") { char ->
            val nextMap = char.skillProficiencies.toMutableMap()
            if (level == ProficiencyLevel.NONE) nextMap.remove(skill) else nextMap[skill] = level
            char.copy(skillProficiencies = nextMap)
        }
    }

    fun toggleSavingThrowProficiency(ability: Ability) {
        updateActiveCharacter(statusMessage = "Competenza TS ${ability.nameIt} aggiornata") { char ->
            val next = if (ability in char.savingThrowProficiencies) {
                char.savingThrowProficiencies - ability
            } else {
                char.savingThrowProficiencies + ability
            }
            char.copy(savingThrowProficiencies = next)
        }
    }

    // --- Resources & Spell Slots ---

    fun adjustResource(resourceId: String, delta: Int) {
        updateActiveCharacter { char ->
            char.copy(
                resources = char.resources.map { r ->
                    if (r.id == resourceId) {
                        r.copy(current = (r.current + delta).coerceIn(0, r.max.coerceAtLeast(1)))
                    } else r
                }
            )
        }
    }

    fun saveResource(resource: ClassResource) {
        updateActiveCharacter { char ->
            val exists = char.resources.any { it.id == resource.id }
            val next = if (exists) {
                char.resources.map { if (it.id == resource.id) resource else it }
            } else {
                char.resources + resource
            }
            char.copy(resources = next)
        }
    }

    fun deleteResource(resourceId: String) {
        updateActiveCharacter { char ->
            char.copy(resources = char.resources.filterNot { it.id == resourceId })
        }
    }

    fun togglePactSlot(index: Int) {
        updateActiveCharacter { char ->
            val sc = char.spellcasting ?: return@updateActiveCharacter char
            val pact = sc.pactMagic ?: return@updateActiveCharacter char
            val available = pact.available
            val nextUsed = if (index < available) {
                (pact.usedSlots + 1).coerceAtMost(pact.maxSlots)
            } else {
                (pact.usedSlots - 1).coerceAtLeast(0)
            }
            char.copy(spellcasting = sc.copy(pactMagic = pact.copy(usedSlots = nextUsed)))
        }
    }

    fun toggleStandardSlot(level: Int, index: Int) {
        updateActiveCharacter { char ->
            val sc = char.spellcasting ?: return@updateActiveCharacter char
            val nextSlots = sc.standardSlots.map { slot ->
                if (slot.level == level) {
                    val available = slot.available
                    val nextUsed = if (index < available) {
                        (slot.usedSlots + 1).coerceAtMost(slot.maxSlots)
                    } else {
                        (slot.usedSlots - 1).coerceAtLeast(0)
                    }
                    slot.copy(usedSlots = nextUsed)
                } else slot
            }
            char.copy(spellcasting = sc.copy(standardSlots = nextSlots))
        }
    }

    fun castSpell(spell: SpellEntry, usePactSlot: Boolean = false, castAtLevel: Int = spell.level) {
        updateActiveCharacter(statusMessage = "Lanciato ${spell.name}") { char ->
            var updated = char
            val sc = char.spellcasting
            if (sc != null && spell.level > 0) {
                val updatedSc = if (usePactSlot && sc.pactMagic != null && sc.pactMagic.available > 0) {
                    sc.copy(pactMagic = sc.pactMagic.copy(usedSlots = sc.pactMagic.usedSlots + 1))
                } else {
                    sc.copy(
                        standardSlots = sc.standardSlots.map { slot ->
                            if (slot.level == castAtLevel && slot.available > 0) {
                                slot.copy(usedSlots = slot.usedSlots + 1)
                            } else slot
                        }
                    )
                }
                updated = updated.copy(spellcasting = updatedSc)
            }
            if (spell.concentration) {
                updated = updated.copy(combat = updated.combat.copy(concentratingOn = spell.name))
            }
            updated
        }
    }

    fun performShortRest(healAmount: Int, hitDiceUsed: Int) {
        updateActiveCharacter(statusMessage = "Riposo Breve completato") { char ->
            char.applyShortRest(healAmount = healAmount, hitDiceUsedNow = hitDiceUsed)
        }
    }

    fun performLongRest() {
        updateActiveCharacter(statusMessage = "Riposo Lungo completato: PF, slot e risorse ripristinati") { char ->
            char.applyLongRest()
        }
    }

    // --- Attacks, Spells, Features, Inventory CRUD ---

    fun saveAttack(attack: AttackAction) {
        updateActiveCharacter { char ->
            val exists = char.attacks.any { it.id == attack.id }
            val next = if (exists) char.attacks.map { if (it.id == attack.id) attack else it } else char.attacks + attack
            char.copy(attacks = next)
        }
    }

    fun deleteAttack(id: String) {
        updateActiveCharacter { char -> char.copy(attacks = char.attacks.filterNot { it.id == id }) }
    }

    fun saveSpell(spell: SpellEntry) {
        updateActiveCharacter { char ->
            val sc = char.spellcasting ?: SpellcastingProfile(enabled = true)
            val exists = sc.spells.any { it.id == spell.id }
            val nextSpells = if (exists) sc.spells.map { if (it.id == spell.id) spell else it } else sc.spells + spell
            char.copy(spellcasting = sc.copy(enabled = true, spells = nextSpells))
        }
    }

    fun deleteSpell(id: String) {
        updateActiveCharacter { char ->
            val sc = char.spellcasting ?: return@updateActiveCharacter char
            char.copy(spellcasting = sc.copy(spells = sc.spells.filterNot { it.id == id }))
        }
    }

    fun toggleSpellPrepared(id: String) {
        updateActiveCharacter { char ->
            val sc = char.spellcasting ?: return@updateActiveCharacter char
            char.copy(
                spellcasting = sc.copy(
                    spells = sc.spells.map { sp ->
                        if (sp.id == id && !sp.alwaysPrepared) sp.copy(prepared = !sp.prepared) else sp
                    }
                )
            )
        }
    }

    fun saveFeature(feature: FeatureTrait) {
        updateActiveCharacter { char ->
            val exists = char.features.any { it.id == feature.id }
            val next = if (exists) char.features.map { if (it.id == feature.id) feature else it } else char.features + feature
            char.copy(features = next)
        }
    }

    fun deleteFeature(id: String) {
        updateActiveCharacter { char -> char.copy(features = char.features.filterNot { it.id == id }) }
    }

    fun saveInventoryItem(item: InventoryItem) {
        updateActiveCharacter { char ->
            val exists = char.inventory.items.any { it.id == item.id }
            val next = if (exists) char.inventory.items.map { if (it.id == item.id) item else it } else char.inventory.items + item
            char.copy(inventory = char.inventory.copy(items = next))
        }
    }

    fun adjustItemQuantity(itemId: String, delta: Int) {
        updateActiveCharacter { char ->
            val next = char.inventory.items.mapNotNull { item ->
                if (item.id == itemId) {
                    val q = item.quantity + delta
                    if (q <= 0) null else item.copy(quantity = q)
                } else item
            }
            char.copy(inventory = char.inventory.copy(items = next))
        }
    }

    fun deleteInventoryItem(itemId: String) {
        updateActiveCharacter { char ->
            char.copy(inventory = char.inventory.copy(items = char.inventory.items.filterNot { it.id == itemId }))
        }
    }

    fun updateCoins(cp: Int, sp: Int, ep: Int, gp: Int, pp: Int) {
        updateActiveCharacter { char ->
            char.copy(
                inventory = char.inventory.copy(
                    cp = cp.coerceAtLeast(0),
                    sp = sp.coerceAtLeast(0),
                    ep = ep.coerceAtLeast(0),
                    gp = gp.coerceAtLeast(0),
                    pp = pp.coerceAtLeast(0)
                )
            )
        }
    }

    fun updateNotes(backstory: String, sessionNotes: String) {
        updateActiveCharacter { char ->
            char.copy(profile = char.profile.copy(backstory = backstory, sessionNotes = sessionNotes))
        }
    }

    // --- Dice Rolling ---

    fun setRollMode(mode: RollMode) {
        _uiState.update { it.copy(rollMode = mode) }
    }

    fun rollD20(title: String, modifier: Int) {
        val result = DiceRoller.rollD20(title, modifier, _uiState.value.rollMode)
        recordRoll(result)
    }

    fun rollFormula(title: String, formula: String) {
        val result = DiceRoller.rollFormula(title, formula, _uiState.value.rollMode)
        recordRoll(result)
    }

    fun rollCustomDice(count: Int, sides: Int, modifier: Int) {
        val result = DiceRoller.rollMultiple("Tiro libero", count, sides, modifier)
        recordRoll(result)
    }

    private fun recordRoll(result: DiceRollResult) {
        _uiState.update { state ->
            state.copy(
                rollHistory = (listOf(result) + state.rollHistory).take(25),
                latestRollBanner = result
            )
        }
    }

    // --- Maps & Pins ---

    fun selectMap(mapId: String) {
        val v = _uiState.value.vault
        if (v.maps.any { it.id == mapId }) {
            persistVault(v.copy(activeMapId = mapId))
        }
    }

    fun setPartyLocation(mapId: String, normX: Float, normY: Float, locationLabel: String) {
        val v = _uiState.value.vault
        val cleanX = normX.coerceIn(0.01f, 0.99f)
        val cleanY = normY.coerceIn(0.01f, 0.99f)
        val title = if (locationLabel.isNotBlank()) "Gruppo ($locationLabel)" else "Siamo qui"
        val updatedMaps = v.maps.map { map ->
            if (map.id != mapId) map else {
                val otherPins = map.pins.filterNot { it.isPartyLocation }
                val partyPin = MapPin(
                    id = map.pins.find { it.isPartyLocation }?.id ?: UUID.randomUUID().toString(),
                    title = title,
                    note = "Posizione attuale del gruppo sulla mappa.",
                    normX = cleanX,
                    normY = cleanY,
                    isPartyLocation = true
                )
                map.copy(pins = listOf(partyPin) + otherPins)
            }
        }
        persistVault(v.copy(maps = updatedMaps), statusMessage = "Posizione gruppo aggiornata")
    }

    fun addMapPin(mapId: String, title: String, note: String, normX: Float, normY: Float, isParty: Boolean) {
        if (isParty) {
            setPartyLocation(mapId, normX, normY, title)
            return
        }
        val v = _uiState.value.vault
        val newPin = MapPin(
            title = title.ifBlank { "Segnaposto" },
            note = note.trim(),
            normX = normX.coerceIn(0.01f, 0.99f),
            normY = normY.coerceIn(0.01f, 0.99f),
            isPartyLocation = false
        )
        val updatedMaps = v.maps.map { map ->
            if (map.id == mapId) map.copy(pins = map.pins + newPin) else map
        }
        persistVault(v.copy(maps = updatedMaps), statusMessage = "Aggiunto segnaposto: ${newPin.title}")
    }

    fun deleteMapPin(mapId: String, pinId: String) {
        val v = _uiState.value.vault
        val updatedMaps = v.maps.map { map ->
            if (map.id == mapId) map.copy(pins = map.pins.filterNot { it.id == pinId }) else map
        }
        persistVault(v.copy(maps = updatedMaps), statusMessage = "Segnaposto rimosso")
    }

    fun importCustomMap(uri: Uri, name: String, subtitle: String) {
        viewModelScope.launch {
            repository.importCustomMapImage(uri, name, subtitle)
                .onSuccess { newMap ->
                    val v = _uiState.value.vault
                    persistVault(
                        v.copy(activeMapId = newMap.id, maps = v.maps + newMap),
                        statusMessage = "Mappa \"${newMap.name}\" importata in locale"
                    )
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusMessage = "Errore importazione mappa: ${err.message ?: "file non valido"}")
                    }
                }
        }
    }

    fun renameMap(mapId: String, newName: String, newSubtitle: String) {
        val cleanName = newName.trim()
        if (cleanName.isBlank()) return
        val v = _uiState.value.vault
        val updatedMaps = v.maps.map { map ->
            if (map.id == mapId) map.copy(name = cleanName, regionSubtitle = newSubtitle.trim()) else map
        }
        persistVault(v.copy(maps = updatedMaps), statusMessage = "Mappa rinominata in \"$cleanName\"")
    }

    fun deleteCustomMap(mapId: String) {
        val v = _uiState.value.vault
        val target = v.maps.find { it.id == mapId } ?: return
        if (target.builtInKey != null) return
        repository.deleteCustomMapFile(target.localImagePath)
        val remaining = v.maps.filterNot { it.id == mapId }
        val nextActive = if (v.activeMapId == mapId) remaining.firstOrNull()?.id else v.activeMapId
        persistVault(
            v.copy(activeMapId = nextActive, maps = remaining),
            statusMessage = "Mappa \"${target.name}\" eliminata"
        )
    }

    // --- Spell Compendium ---

    fun addCompendiumSpellToActiveCharacter(spell: CompendiumSpell) {
        val active = _uiState.value.activeCharacter ?: return
        val existingSc = active.spellcasting ?: SpellcastingProfile(
            enabled = true,
            classLabel = active.classes.firstOrNull()?.className ?: "Incantatore",
            ability = Ability.CHA
        )
        val alreadyExists = existingSc.spells.any {
            it.name.trim().equals(spell.name.trim(), ignoreCase = true)
        }
        if (alreadyExists) {
            _uiState.update {
                it.copy(statusMessage = "${spell.name} è già nel Grimorio di ${active.name}")
            }
            return
        }
        val entry = spell.toSpellEntry(active)
        updateActiveCharacter("Aggiunto ${spell.name} al Grimorio di ${active.name}") { ch ->
            val sc = ch.spellcasting ?: SpellcastingProfile(
                enabled = true,
                classLabel = ch.classes.firstOrNull()?.className ?: "Incantatore",
                ability = Ability.CHA
            )
            val updatedSpells = (sc.spells + entry).sortedWith(
                compareBy<SpellEntry> { it.level }.thenBy { it.name }
            )
            ch.copy(spellcasting = sc.copy(enabled = true, spells = updatedSpells))
        }
    }

    fun importCompendiumSpellsJson(rawJson: String) {
        viewModelScope.launch {
            compendiumRepository.importCustomSpells(rawJson)
                .onSuccess { (count, merged) ->
                    _uiState.update {
                        it.copy(
                            compendiumSpells = merged,
                            isCompendiumLoading = false,
                            statusMessage = if (count == 1) {
                                "Importato 1 incantesimo nel Compendio"
                            } else {
                                "Importati $count incantesimi nel Compendio"
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            statusMessage = "Errore importazione Compendio: ${err.message ?: "JSON non valido"}"
                        )
                    }
                }
        }
    }

    fun addCompendiumItemToInventory(item: CompendiumItem) {
        val active = _uiState.value.activeCharacter ?: return
        updateActiveCharacter("Aggiunto ${item.name} allo Zaino di ${active.name}") { ch ->
            val existing = ch.inventory.items.find { it.name.trim().equals(item.name.trim(), ignoreCase = true) }
            val updatedItems = if (existing != null) {
                ch.inventory.items.map {
                    if (it.id == existing.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                ch.inventory.items + item.toInventoryItem()
            }
            ch.copy(inventory = ch.inventory.copy(items = updatedItems))
        }
    }

    fun addCompendiumWeaponToAttacks(item: CompendiumItem) {
        val active = _uiState.value.activeCharacter ?: return
        val newAttack = item.toAttackAction(active)
        updateActiveCharacter("Aggiunto attacco ${item.name} a ${active.name}") { ch ->
            ch.copy(attacks = ch.attacks + newAttack)
        }
    }

    fun addClassOptionToFeatures(option: ClassOptionEntry) {
        val active = _uiState.value.activeCharacter ?: return
        val alreadyExists = active.features.any {
            it.name.trim().equals(option.name.trim(), ignoreCase = true)
        }
        if (alreadyExists) {
            _uiState.update {
                it.copy(statusMessage = "${option.name} è già nei Tratti di ${active.name}")
            }
            return
        }
        val feat = option.toFeatureTrait()
        updateActiveCharacter("Aggiunto ${option.name} ai Tratti di ${active.name}") { ch ->
            ch.copy(features = ch.features + feat)
        }
    }

    // --- JSON Export / Import ---

    fun exportActiveCharacterJson(): String? {
        val active = _uiState.value.activeCharacter ?: return null
        return repository.exportCharacterJson(active)
    }

    fun exportFullVaultJson(): String = repository.exportVaultJson(_uiState.value.vault)

    fun importFromJson(rawJson: String) {
        repository.parseImportedCharacters(rawJson)
            .onSuccess { imported ->
                val currentVault = _uiState.value.vault
                val merged = currentVault.characters.toMutableList()
                var lastAddedId: String? = null

                for (incoming in imported) {
                    val existingIdx = merged.indexOfFirst { it.id == incoming.id }
                    if (existingIdx >= 0) {
                        val copyWithFreshId = incoming.copy(
                            id = UUID.randomUUID().toString(),
                            name = "${incoming.name} (Importato)"
                        )
                        merged.add(copyWithFreshId)
                        lastAddedId = copyWithFreshId.id
                    } else {
                        merged.add(incoming)
                        lastAddedId = incoming.id
                    }
                }
                persistVault(
                    currentVault.copy(
                        activeCharacterId = lastAddedId ?: currentVault.activeCharacterId,
                        characters = merged
                    ),
                    statusMessage = if (imported.size == 1) {
                        "Importato ${imported.first().name}"
                    } else {
                        "Importati ${imported.size} personaggi"
                    }
                )
            }
            .onFailure { err ->
                _uiState.update {
                    it.copy(statusMessage = "Errore importazione JSON: ${err.message ?: "formato non valido"}")
                }
            }
    }
}
