package com.mastropaolo.grimoirednd.model

import kotlinx.serialization.Serializable
import java.util.UUID
import kotlin.math.floor

@Serializable
enum class RulesetEdition(val label: String) {
    DND_2014("5e (2014)"),
    DND_2024("5e (2024)"),
    HYBRID_HOMEBREW("5e + Homebrew")
}

@Serializable
enum class CharacterAccent(val label: String) {
    CRIMSON_FIEND("Fiamma Infernale"),
    CLOCKWORK_BRONZE("Bronzo Planare"),
    ARCANE_VIOLET("Viola Arcano"),
    EMERALD_WILD("Smeraldo Silvano"),
    SAPPHIRE_STEEL("Acciaio Zaffiro"),
    GOLD_RADIANT("Oro Radioso")
}

@Serializable
enum class Ability(val shortIt: String, val nameIt: String, val shortEn: String) {
    STR("FOR", "Forza", "STR"),
    DEX("DES", "Destrezza", "DEX"),
    CON("COS", "Costituzione", "CON"),
    INT("INT", "Intelligenza", "INT"),
    WIS("SAG", "Saggezza", "WIS"),
    CHA("CAR", "Carisma", "CHA")
}

@Serializable
enum class ProficiencyLevel(val label: String) {
    NONE("Nessuna"),
    HALF("Mezza"),
    PROFICIENT("Competenza"),
    EXPERTISE("Maestria");

    fun next(): ProficiencyLevel = when (this) {
        NONE -> PROFICIENT
        PROFICIENT -> EXPERTISE
        EXPERTISE -> HALF
        HALF -> NONE
    }
}

@Serializable
enum class Skill(val nameIt: String, val nameEn: String, val ability: Ability) {
    ACROBATICS("Acrobazia", "Acrobatics", Ability.DEX),
    ANIMAL_HANDLING("Addestrare Animali", "Animal Handling", Ability.WIS),
    ARCANA("Arcano", "Arcana", Ability.INT),
    ATHLETICS("Atletica", "Athletics", Ability.STR),
    DECEPTION("Inganno", "Deception", Ability.CHA),
    HISTORY("Storia", "History", Ability.INT),
    INSIGHT("Intuizione", "Insight", Ability.WIS),
    INTIMIDATION("Intimidire", "Intimidation", Ability.CHA),
    INVESTIGATION("Indagare", "Investigation", Ability.INT),
    MEDICINE("Medicina", "Medicine", Ability.WIS),
    NATURE("Natura", "Nature", Ability.INT),
    PERCEPTION("Percezione", "Perception", Ability.WIS),
    PERFORMANCE("Intrattenere", "Performance", Ability.CHA),
    PERSUASION("Persuasione", "Persuasion", Ability.CHA),
    RELIGION("Religione", "Religion", Ability.INT),
    SLEIGHT_OF_HAND("Rapidità di Mano", "Sleight of Hand", Ability.DEX),
    STEALTH("Furtività", "Stealth", Ability.DEX),
    SURVIVAL("Sopravvivenza", "Survival", Ability.WIS)
}

@Serializable
enum class RecoveryType(val label: String, val shortLabel: String) {
    SHORT_REST("Riposo Breve", "RB"),
    LONG_REST("Riposo Lungo", "RL"),
    DAWN("All'Alba", "Alba"),
    MANUAL("Manuale", "Man.")
}

@Serializable
enum class FeatureCategory(val label: String) {
    CLASS("Classe"),
    SUBCLASS("Sottoclasse"),
    INVOCATION_METAMAGIC("Invocazioni / Metamagia"),
    SPECIES("Specie / Razza"),
    FEAT("Talenti"),
    HOMEBREW("Homebrew")
}

@Serializable
enum class AttackCategory(val label: String) {
    WEAPON("Arma"),
    CANTRIP("Trucchetto"),
    SPECIAL("Speciale")
}

@Serializable
data class CharacterClassEntry(
    val id: String = UUID.randomUUID().toString(),
    val className: String,
    val subclassName: String = "",
    val level: Int = 1,
    val hitDie: Int = 8
)

@Serializable
data class CombatStats(
    val armorClass: Int = 10,
    val armorClassNote: String = "",
    val tempAcBonus: Int = 0,
    val tempAcLabel: String = "",
    val initiativeOverride: Int? = null,
    val initiativeMisc: Int = 0,
    val speedText: String = "9 m (30 ft.)",
    val maxHp: Int = 10,
    val tempMaxHpBonus: Int = 0,
    val currentHp: Int = 10,
    val tempHp: Int = 0,
    val hitDiceSpent: Int = 0,
    val deathSaveSuccesses: Int = 0,
    val deathSaveFailures: Int = 0,
    val concentratingOn: String? = null,
    val conditions: List<String> = emptyList(),
    val defenses: List<String> = emptyList(),
    val senses: List<String> = emptyList()
) {
    val effectiveArmorClass: Int
        get() = (armorClass + tempAcBonus).coerceAtLeast(1)

    val effectiveMaxHp: Int
        get() = (maxHp + tempMaxHpBonus).coerceAtLeast(1)
}

@Serializable
data class AttackAction(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val hitBonus: String = "+0",
    val damage: String = "1d4",
    val damageType: String = "",
    val notes: String = "",
    val category: AttackCategory = AttackCategory.WEAPON
)

@Serializable
data class ClassResource(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val current: Int,
    val max: Int,
    val recovery: RecoveryType = RecoveryType.LONG_REST,
    val category: String = "Classe",
    val description: String = "",
    val resetToZeroOnRest: Boolean = false
)

@Serializable
data class PactMagicSlots(
    val slotLevel: Int = 1,
    val maxSlots: Int = 2,
    val usedSlots: Int = 0
) {
    val available: Int get() = (maxSlots - usedSlots).coerceIn(0, maxSlots)
}

@Serializable
data class SpellSlotLevel(
    val level: Int,
    val maxSlots: Int,
    val usedSlots: Int = 0
) {
    val available: Int get() = (maxSlots - usedSlots).coerceIn(0, maxSlots)
}

@Serializable
data class SpellEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val level: Int = 0,
    val source: String = "",
    val saveOrAttack: String = "",
    val castingTime: String = "1A",
    val range: String = "Incantatore",
    val components: String = "V, S",
    val duration: String = "Istantanea",
    val concentration: Boolean = false,
    val ritual: Boolean = false,
    val prepared: Boolean = true,
    val alwaysPrepared: Boolean = false,
    val pageRef: String = "",
    val notes: String = "",
    val description: String = "",
    val damageFormula: String = ""
)

@Serializable
data class SpellcastingProfile(
    val enabled: Boolean = true,
    val classLabel: String = "",
    val ability: Ability = Ability.CHA,
    val saveDcOverride: Int? = null,
    val attackBonusOverride: Int? = null,
    val pactMagic: PactMagicSlots? = null,
    val standardSlots: List<SpellSlotLevel> = emptyList(),
    val spells: List<SpellEntry> = emptyList()
)

@Serializable
data class FeatureTrait(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: FeatureCategory = FeatureCategory.CLASS,
    val source: String = "",
    val actionType: String = "",
    val description: String = ""
)

@Serializable
data class ProficienciesBlock(
    val armor: String = "",
    val weapons: String = "",
    val tools: String = "",
    val languages: String = "Comune"
)

@Serializable
data class InventoryItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val quantity: Int = 1,
    val weightLb: Double = 0.0,
    val equipped: Boolean = false,
    val attuned: Boolean = false,
    val notes: String = ""
)

@Serializable
data class InventoryBlock(
    val cp: Int = 0,
    val sp: Int = 0,
    val ep: Int = 0,
    val gp: Int = 0,
    val pp: Int = 0,
    val items: List<InventoryItem> = emptyList()
) {
    val totalWeightLb: Double
        get() = items.sumOf { it.weightLb * it.quantity.coerceAtLeast(0) }
}

@Serializable
data class CharacterProfileNotes(
    val appearance: String = "",
    val personalityTraits: String = "",
    val ideals: String = "",
    val bonds: String = "",
    val flaws: String = "",
    val allies: String = "",
    val backstory: String = "",
    val sessionNotes: String = ""
)

@Serializable
data class CharacterSheet(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val playerName: String = "",
    val species: String = "",
    val background: String = "",
    val alignment: String = "",
    val faith: String = "",
    val size: String = "Media",
    val ruleset: RulesetEdition = RulesetEdition.HYBRID_HOMEBREW,
    val accent: CharacterAccent = CharacterAccent.ARCANE_VIOLET,
    val classes: List<CharacterClassEntry> = listOf(CharacterClassEntry(className = "Avventuriero", level = 1, hitDie = 8)),
    val experienceText: String = "Traguardi",
    val proficiencyBonusOverride: Int? = null,
    val heroicInspiration: Boolean = false,
    val abilityScores: Map<Ability, Int> = Ability.entries.associateWith { 10 },
    val savingThrowProficiencies: Set<Ability> = emptySet(),
    val savingThrowNotes: String = "",
    val skillProficiencies: Map<Skill, ProficiencyLevel> = emptyMap(),
    val customSkillBonuses: Map<Skill, Int> = emptyMap(),
    val combat: CombatStats = CombatStats(),
    val attacks: List<AttackAction> = emptyList(),
    val resources: List<ClassResource> = emptyList(),
    val spellcasting: SpellcastingProfile? = null,
    val features: List<FeatureTrait> = emptyList(),
    val proficiencies: ProficienciesBlock = ProficienciesBlock(),
    val inventory: InventoryBlock = InventoryBlock(),
    val profile: CharacterProfileNotes = CharacterProfileNotes()
) {
    val totalLevel: Int
        get() = classes.sumOf { it.level }.coerceAtLeast(1)

    val proficiencyBonus: Int
        get() = proficiencyBonusOverride ?: (2 + (totalLevel - 1) / 4)

    val classSummary: String
        get() = classes.joinToString(" / ") { entry ->
            val sub = if (entry.subclassName.isNotBlank()) " (${entry.subclassName})" else ""
            "${entry.className} ${entry.level}$sub"
        }

    val hitDiceSummary: String
        get() = classes.groupBy { it.hitDie }.entries.joinToString(" + ") { (die, list) ->
            "${list.sumOf { it.level }}d$die"
        }

    val hitDiceAvailable: Int
        get() = (totalLevel - combat.hitDiceSpent).coerceIn(0, totalLevel)

    fun abilityScore(ability: Ability): Int = abilityScores[ability] ?: 10

    fun abilityModifier(ability: Ability): Int = floor((abilityScore(ability) - 10) / 2.0).toInt()

    fun savingThrowBonus(ability: Ability): Int {
        val base = abilityModifier(ability)
        return if (ability in savingThrowProficiencies) base + proficiencyBonus else base
    }

    fun skillBonus(skill: Skill): Int {
        val base = abilityModifier(skill.ability)
        val profBonus = when (skillProficiencies[skill] ?: ProficiencyLevel.NONE) {
            ProficiencyLevel.NONE -> 0
            ProficiencyLevel.HALF -> proficiencyBonus / 2
            ProficiencyLevel.PROFICIENT -> proficiencyBonus
            ProficiencyLevel.EXPERTISE -> proficiencyBonus * 2
        }
        val misc = customSkillBonuses[skill] ?: 0
        return base + profBonus + misc
    }

    fun passiveSkill(skill: Skill): Int = 10 + skillBonus(skill)

    val initiativeBonus: Int
        get() = combat.initiativeOverride ?: (abilityModifier(Ability.DEX) + combat.initiativeMisc)

    val encumberedLimitLb: Double
        get() = abilityScore(Ability.STR) * 15.0

    val pushDragLiftLb: Double
        get() = abilityScore(Ability.STR) * 30.0

    fun spellSaveDc(): Int {
        val sc = spellcasting ?: return 8 + proficiencyBonus
        return sc.saveDcOverride ?: (8 + proficiencyBonus + abilityModifier(sc.ability))
    }

    fun spellAttackBonus(): Int {
        val sc = spellcasting ?: return proficiencyBonus
        return sc.attackBonusOverride ?: (proficiencyBonus + abilityModifier(sc.ability))
    }

    fun applyShortRest(healAmount: Int = 0, hitDiceUsedNow: Int = 0): CharacterSheet {
        val updatedResources = resources.map { res ->
            if (res.recovery == RecoveryType.SHORT_REST) {
                res.copy(current = if (res.resetToZeroOnRest) 0 else res.max)
            } else res
        }
        val updatedSpellcasting = spellcasting?.let { sc ->
            sc.copy(pactMagic = sc.pactMagic?.copy(usedSlots = 0))
        }
        val newHp = (combat.currentHp + healAmount).coerceIn(0, combat.effectiveMaxHp)
        val newSpent = (combat.hitDiceSpent + hitDiceUsedNow).coerceIn(0, totalLevel)
        return copy(
            combat = combat.copy(
                currentHp = newHp,
                hitDiceSpent = newSpent,
                deathSaveSuccesses = if (newHp > 0) 0 else combat.deathSaveSuccesses,
                deathSaveFailures = if (newHp > 0) 0 else combat.deathSaveFailures
            ),
            resources = updatedResources,
            spellcasting = updatedSpellcasting
        )
    }

    fun applyDeathSaveRoll(d20: Int): CharacterSheet {
        val c = combat
        return when {
            d20 >= 20 -> copy(
                combat = c.copy(
                    currentHp = maxOf(c.currentHp, 1),
                    deathSaveSuccesses = 0,
                    deathSaveFailures = 0
                )
            )
            d20 <= 1 -> copy(
                combat = c.copy(deathSaveFailures = (c.deathSaveFailures + 2).coerceAtMost(3))
            )
            d20 >= 10 -> copy(
                combat = c.copy(deathSaveSuccesses = (c.deathSaveSuccesses + 1).coerceAtMost(3))
            )
            else -> copy(
                combat = c.copy(deathSaveFailures = (c.deathSaveFailures + 1).coerceAtMost(3))
            )
        }
    }

    fun applyLongRest(): CharacterSheet {
        val updatedResources = resources.map { res ->
            if (res.recovery == RecoveryType.SHORT_REST ||
                res.recovery == RecoveryType.LONG_REST ||
                res.recovery == RecoveryType.DAWN
            ) {
                res.copy(current = if (res.resetToZeroOnRest) 0 else res.max)
            } else res
        }
        val updatedSpellcasting = spellcasting?.let { sc ->
            sc.copy(
                pactMagic = sc.pactMagic?.copy(usedSlots = 0),
                standardSlots = sc.standardSlots.map { it.copy(usedSlots = 0) }
            )
        }
        val recoveredHitDice = (totalLevel / 2).coerceAtLeast(1)
        val newSpent = (combat.hitDiceSpent - recoveredHitDice).coerceAtLeast(0)
        return copy(
            combat = combat.copy(
                currentHp = combat.maxHp,
                tempHp = 0,
                tempMaxHpBonus = 0,
                tempAcBonus = 0,
                tempAcLabel = "",
                hitDiceSpent = newSpent,
                deathSaveSuccesses = 0,
                deathSaveFailures = 0,
                concentratingOn = null
            ),
            resources = updatedResources,
            spellcasting = updatedSpellcasting
        )
    }
}

@Serializable
data class MapPin(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val normX: Float,
    val normY: Float,
    val isPartyLocation: Boolean = false
)

@Serializable
data class WorldMapEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val regionSubtitle: String = "",
    val builtInKey: String? = null,
    val localImagePath: String? = null,
    val pins: List<MapPin> = emptyList()
)

@Serializable
data class GrimoireVault(
    val version: Int = 2,
    val activeCharacterId: String? = null,
    val activeMapId: String? = null,
    val darkTheme: Boolean = true,
    val characters: List<CharacterSheet> = emptyList(),
    val maps: List<WorldMapEntry> = emptyList()
)

fun formatSigned(value: Int): String = if (value >= 0) "+$value" else value.toString()
