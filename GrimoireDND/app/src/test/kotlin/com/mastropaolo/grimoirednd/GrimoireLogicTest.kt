package com.mastropaolo.grimoirednd

import com.mastropaolo.grimoirednd.data.SeedCharacters
import com.mastropaolo.grimoirednd.data.SeedMaps
import com.mastropaolo.grimoirednd.model.*
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class GrimoireLogicTest {

    @Test
    fun xamWarlockStatsMatchPdf() {
        val xam = SeedCharacters.createXamWarlock()
        assertEquals(10, xam.totalLevel)
        assertEquals(4, xam.proficiencyBonus)
        assertEquals(-1, xam.abilityModifier(Ability.STR))
        assertEquals(2, xam.abilityModifier(Ability.DEX))
        assertEquals(5, xam.abilityModifier(Ability.CHA))
        assertEquals(9, xam.savingThrowBonus(Ability.CHA))
        assertEquals(4, xam.savingThrowBonus(Ability.WIS))
        assertEquals(9, xam.skillBonus(Skill.DECEPTION))
        assertEquals(9, xam.skillBonus(Skill.INTIMIDATION))
        assertEquals(4, xam.skillBonus(Skill.ARCANA))
        assertEquals(17, xam.spellSaveDc())
        assertEquals(9, xam.spellAttackBonus())
        assertEquals(73, xam.combat.maxHp)
        assertEquals(14, xam.combat.armorClass)
        assertEquals(2, xam.spellcasting?.pactMagic?.maxSlots)
        assertEquals(5, xam.spellcasting?.pactMagic?.slotLevel)
        assertEquals(951, xam.inventory.gp)
        assertEquals(111.5, xam.inventory.totalWeightLb, 0.01)
    }

    @Test
    fun cronoSorcererStatsMatchPdf() {
        val crono = SeedCharacters.createCronoSorcerer()
        assertEquals(10, crono.totalLevel)
        assertEquals(4, crono.proficiencyBonus)
        assertEquals(6, crono.savingThrowBonus(Ability.CON))
        assertEquals(9, crono.savingThrowBonus(Ability.CHA))
        assertEquals(9, crono.skillBonus(Skill.PERSUASION))
        assertEquals(14, crono.passiveSkill(Skill.INSIGHT))
        assertEquals(17, crono.spellSaveDc())
        assertEquals(9, crono.spellAttackBonus())
        assertEquals(62, crono.combat.maxHp)
        assertEquals(12, crono.combat.armorClass)
        assertEquals(25, crono.inventory.gp)
        assertEquals(92.0, crono.inventory.totalWeightLb, 0.01)
        assertTrue(crono.profile.backstory.contains("Crono Lancetti"))
    }

    @Test
    fun shortRestRestoresWarlockPactSlotsAndShortRestResources() {
        val xam = SeedCharacters.createXamWarlock()
        val spent = xam.copy(
            combat = xam.combat.copy(currentHp = 40),
            spellcasting = xam.spellcasting!!.copy(
                pactMagic = xam.spellcasting.pactMagic!!.copy(usedSlots = 2)
            ),
            resources = xam.resources.map {
                if (it.id == "xam-res-luck" || it.id == "xam-res-protectors") it.copy(current = 0) else it
            }
        )
        val rested = spent.applyShortRest(healAmount = 15, hitDiceUsedNow = 2)
        assertEquals(55, rested.combat.currentHp)
        assertEquals(8, rested.hitDiceAvailable)
        assertEquals(2, rested.spellcasting?.pactMagic?.available)
        // Dark One's Own Luck (SR) recovered, Gift of the Protectors (LR) stays 0
        assertEquals(1, rested.resources.first { it.id == "xam-res-luck" }.current)
        assertEquals(0, rested.resources.first { it.id == "xam-res-protectors" }.current)
    }

    @Test
    fun longRestRestoresSorcererSlotsPointsAndResetsBastion() {
        val crono = SeedCharacters.createCronoSorcerer()
        val spent = crono.copy(
            combat = crono.combat.copy(currentHp = 10, tempHp = 8, hitDiceSpent = 6, concentratingOn = "Haste"),
            spellcasting = crono.spellcasting!!.copy(
                standardSlots = crono.spellcasting.standardSlots.map { it.copy(usedSlots = it.maxSlots) }
            ),
            resources = crono.resources.map {
                if (it.id == "crono-res-bastion") it.copy(current = 4) else it.copy(current = 0)
            }
        )
        val rested = spent.applyLongRest()
        assertEquals(62, rested.combat.currentHp)
        assertEquals(0, rested.combat.tempHp)
        assertNull(rested.combat.concentratingOn)
        assertEquals(9, rested.hitDiceAvailable) // 6 spent - 5 recovered = 1 spent -> 9 available
        assertTrue(rested.spellcasting!!.standardSlots.all { it.usedSlots == 0 })
        assertEquals(10, rested.resources.first { it.id == "crono-res-sp" }.current)
        assertEquals(0, rested.resources.first { it.id == "crono-res-bastion" }.current)
    }

    @Test
    fun vaultJsonRoundTripPreservesAllCharacters() {
        val json = Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true }
        val vault = GrimoireVault(
            activeCharacterId = "xam-tiefling-warlock-10",
            darkTheme = true,
            characters = SeedCharacters.defaultCharacters()
        )
        val encoded = json.encodeToString(GrimoireVault.serializer(), vault)
        val decoded = json.decodeFromString(GrimoireVault.serializer(), encoded)
        assertEquals(2, decoded.characters.size)
        assertEquals("Xam", decoded.characters[0].name)
        assertEquals("Crono Lancetti", decoded.characters[1].name)
    }

    @Test
    fun diceRollerHandlesFormulasAndModifiers() {
        val res = DiceRoller.rollFormula("Eldritch Blast", "1d10+5")
        assertTrue(res.total in 6..15)
        val hit = DiceRoller.rollFormula("Attack", "+9", RollMode.ADVANTAGE)
        assertEquals(2, hit.rolls.size)
        assertEquals(hit.rolls.max() + 9, hit.total)
    }

    @Test
    fun forgottenRealmsMapsAndPinsSerializeCleanly() {
        val maps = SeedMaps.defaultMaps()
        assertEquals(3, maps.size)
        assertNotNull(SeedMaps.assetPathFor(maps[0].builtInKey))
        assertNotNull(SeedMaps.specFor(maps[1].builtInKey))
        assertNotNull(SeedMaps.specFor(maps[2].builtInKey))
        assertTrue(SeedMaps.specFor(SeedMaps.KEY_SWORD_COAST)!!.landmarks.any { it.name == "Waterdeep" })
        assertTrue(SeedMaps.specFor(SeedMaps.KEY_FAERUN)!!.landmarks.any { it.name.contains("Cormyr") })
        assertTrue(SeedMaps.searchableLandmarksFor(SeedMaps.KEY_FAERUN_ILLUSTRATED).any { it.name == "Waterdeep" })

        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val vault = GrimoireVault(
            activeCharacterId = "xam-tiefling-warlock-10",
            activeMapId = maps.first().id,
            characters = SeedCharacters.defaultCharacters(),
            maps = maps
        )
        val decoded = json.decodeFromString(GrimoireVault.serializer(), json.encodeToString(GrimoireVault.serializer(), vault))
        assertEquals(3, decoded.maps.size)
        assertEquals("Faerûn HD (Illustrata)", decoded.maps[0].name)
        assertTrue(decoded.maps[0].pins.any { it.isPartyLocation })
    }

    @Test
    fun tempAcAndTempMaxHpWorkAndResetOnLongRest() {
        val crono = SeedCharacters.createCronoSorcerer()
        val buffed = crono.copy(
            combat = crono.combat.copy(
                tempAcBonus = 8,
                tempAcLabel = "Mage Armor + Shield",
                tempMaxHpBonus = 10,
                currentHp = 72,
                tempHp = 15
            )
        )
        assertEquals(20, buffed.combat.effectiveArmorClass)
        assertEquals(72, buffed.combat.effectiveMaxHp)

        val rested = buffed.applyLongRest()
        assertEquals(12, rested.combat.effectiveArmorClass)
        assertEquals("", rested.combat.tempAcLabel)
        assertEquals(62, rested.combat.effectiveMaxHp)
        assertEquals(62, rested.combat.currentHp)
        assertEquals(0, rested.combat.tempHp)
    }

    @Test
    fun deathSaveRollsFollow5eRules() {
        val xamDown = SeedCharacters.createXamWarlock().let {
            it.copy(combat = it.combat.copy(currentHp = 0))
        }
        val afterSuccess = xamDown.applyDeathSaveRoll(14)
        assertEquals(1, afterSuccess.combat.deathSaveSuccesses)
        assertEquals(0, afterSuccess.combat.deathSaveFailures)

        val afterFail = afterSuccess.applyDeathSaveRoll(6)
        assertEquals(1, afterFail.combat.deathSaveFailures)

        val afterNat1 = afterFail.applyDeathSaveRoll(1)
        assertEquals(3, afterNat1.combat.deathSaveFailures)

        val afterNat20 = afterFail.applyDeathSaveRoll(20)
        assertEquals(1, afterNat20.combat.currentHp)
        assertEquals(0, afterNat20.combat.deathSaveSuccesses)
        assertEquals(0, afterNat20.combat.deathSaveFailures)
    }

    @Test
    fun levelUpFontOfMagicAndExhaustionWorkCorrectly() {
        // Warlock 10 -> 11 gains 3rd Pact Slot + HP
        val xam = SeedCharacters.createXamWarlock()
        assertTrue(xam.hasConcentrationAdvantage)
        val xam11 = xam.applyLevelUp(classIndex = 0, hpGain = 7, autoUpdateSlots = true)
        assertEquals(11, xam11.totalLevel)
        assertEquals(80, xam11.combat.maxHp)
        assertEquals(3, xam11.spellcasting?.pactMagic?.maxSlots)
        assertEquals(5, xam11.spellcasting?.pactMagic?.slotLevel)

        // Sorcerer 10 -> 11 gains 6th-level slot + 11 SP
        val crono = SeedCharacters.createCronoSorcerer()
        assertFalse(crono.hasConcentrationAdvantage)
        val crono11 = crono.applyLevelUp(classIndex = 0, hpGain = 6, autoUpdateSlots = true)
        assertEquals(11, crono11.totalLevel)
        assertEquals(68, crono11.combat.maxHp)
        assertEquals(1, crono11.spellcasting?.standardSlots?.find { it.level == 6 }?.maxSlots)
        assertEquals(11, crono11.resources.first { it.id == "crono-res-sp" }.max)

        // Font of Magic: spend 5 SP to create/restore 3rd-level slot, then sacrifice a 2nd-level slot -> +2 SP
        val afterCreate = crono.createSlotFromSorceryPoints(3)!!
        assertEquals(5, afterCreate.resources.first { it.id == "crono-res-sp" }.current)
        val afterConvert = afterCreate.convertSlotToSorceryPoints(2)!!
        assertEquals(7, afterConvert.resources.first { it.id == "crono-res-sp" }.current)
        assertEquals(1, afterConvert.spellcasting!!.standardSlots.first { it.level == 2 }.usedSlots)

        // Exhaustion decreases by 1 on Long Rest
        val exhausted = crono.copy(combat = crono.combat.copy(exhaustionLevel = 3))
        assertEquals(2, exhausted.applyLongRest().combat.exhaustionLevel)
    }

    @Test
    fun spellCompendium_assetParsesAndConvertsToCharacterSpell() {
        val assetFile = java.io.File("src/main/assets/spells/srd_5e_spells.json")
        assertTrue("SRD spell asset should exist at ${assetFile.absolutePath}", assetFile.exists())

        val parsed = com.mastropaolo.grimoirednd.data.SpellCompendiumRepository
            .parseSpellsJson(assetFile.readText(Charsets.UTF_8))
            .getOrThrow()

        assertTrue("Expected 320+ spells, got ${parsed.size}", parsed.size >= 320)

        val fireball = parsed.first { it.name.equals("Fireball", ignoreCase = true) }
        assertEquals(3, fireball.level)
        assertEquals("Palla di Fuoco", fireball.nameIt)
        assertEquals("Fireball (Palla di Fuoco)", fireball.displayName)
        assertEquals("Invocazione", fireball.schoolIt)
        assertTrue(parsed.all { it.nameIt.isNotBlank() })
        assertTrue("Stregone" in fireball.classesIt)
        assertTrue("Mago" in fireball.classesIt)
        assertEquals("8d6", fireball.damageFormula)
        assertTrue(fireball.descriptionEn.isNotBlank())

        val mistyStep = parsed.first { it.name.equals("Misty Step", ignoreCase = true) }
        assertTrue(mistyStep.isBonusAction)

        val shield = parsed.first { it.name.equals("Shield", ignoreCase = true) }
        assertTrue(shield.isReaction)

        val eldritch = parsed.first { it.name.equals("Eldritch Blast", ignoreCase = true) }
        assertTrue(eldritch.descriptionIt.isNotBlank())

        assertTrue(parsed.any { it.name.equals("Wish", ignoreCase = true) && it.level == 9 })
        assertTrue(parsed.any { it.name.equals("Synaptic Static", ignoreCase = true) })
        assertTrue(parsed.any { it.name.equals("Toll the Dead", ignoreCase = true) })

        val xam = SeedCharacters.createXamWarlock()
        val crono = SeedCharacters.createCronoSorcerer()
        assertEquals(
            setOf("Warlock"),
            com.mastropaolo.grimoirednd.data.SpellCompendiumRepository.matchingCompendiumClasses(xam)
        )
        assertEquals(
            setOf("Stregone"),
            com.mastropaolo.grimoirednd.data.SpellCompendiumRepository.matchingCompendiumClasses(crono)
        )

        val xamFireball = fireball.toSpellEntry(xam)
        assertEquals("DES 17", xamFireball.saveOrAttack)
        assertEquals("8d6", xamFireball.damageFormula)

        val xamBlast = eldritch.toSpellEntry(xam)
        assertEquals("+9", xamBlast.saveOrAttack)
        assertEquals("1d10", xamBlast.damageFormula)
    }

    @Test
    fun compendiumExtras_creaturesItemsRulesAndOptionsWorkCorrectly() {
        val creaturesFile = java.io.File("src/main/assets/compendium/srd_5e_creatures.json")
        assertTrue(creaturesFile.exists())
        val creatures = com.mastropaolo.grimoirednd.data.CompendiumExtrasRepository
            .parseCreaturesJson(creaturesFile.readText(Charsets.UTF_8))
            .getOrThrow()
        assertTrue("Expected 330+ creatures, got ${creatures.size}", creatures.size >= 330)

        val bear = creatures.first { it.name == "Brown Bear" }
        assertEquals("Orso Bruno", bear.nameIt)
        assertEquals("Brown Bear (Orso Bruno)", bear.displayName)
        assertTrue(creatures.all { it.nameIt.isNotBlank() })
        assertTrue("Forma Selvatica" in bear.tags)
        assertEquals(1.0, bear.cr, 0.001)
        assertFalse(bear.canFly)
        assertTrue(bear.actions.any { it.name == "Bite" && it.attackBonus == 5 })

        val owl = creatures.first { it.name == "Owl" }
        assertTrue("Famiglio" in owl.tags)
        assertTrue(owl.canFly)

        assertTrue(creatures.any { it.id == "sheet-construct-spirit" && "Evocazione" in it.tags })
        assertTrue(creatures.any { it.name == "Skeleton" && "Evocazione" in it.tags })

        val itemsFile = java.io.File("src/main/assets/compendium/srd_5e_items.json")
        assertTrue(itemsFile.exists())
        val items = com.mastropaolo.grimoirednd.data.CompendiumExtrasRepository
            .parseItemsJson(itemsFile.readText(Charsets.UTF_8))
            .getOrThrow()
        assertTrue("Expected 590+ items, got ${items.size}", items.size >= 590)

        val longsword = items.first { it.name == "Longsword" && it.kind == "WEAPON" }
        assertEquals("Spada Lunga", longsword.nameIt)
        assertEquals("Longsword (Spada Lunga)", longsword.displayName)
        assertTrue(items.all { it.nameIt.isNotBlank() })
        val xam = SeedCharacters.createXamWarlock()
        val invItem = longsword.toInventoryItem()
        assertEquals("Longsword", invItem.name)
        assertEquals(3.0, invItem.weightLb, 0.01)
        val atk = longsword.toAttackAction(xam)
        assertEquals("Longsword", atk.name)
        assertTrue(atk.damage.startsWith("1d8"))

        assertTrue(items.any { it.name.contains("Bag of Holding", ignoreCase = true) && it.kind == "MAGIC" })

        // Quick rules & Class options
        assertTrue(com.mastropaolo.grimoirednd.data.CompendiumExtrasRepository.QUICK_RULES.count { it.category == "Condizioni" } >= 15)
        val agonizing = com.mastropaolo.grimoirednd.data.CompendiumExtrasRepository.CLASS_OPTIONS
            .first { it.id == "inv-agonizing" }
        val trait = agonizing.toFeatureTrait()
        assertTrue(trait.name.startsWith("Agonizing Blast"))
        assertTrue(trait.name.contains("Deflagrazione Agonizzante"))
        assertEquals(FeatureCategory.CLASS, trait.category)
    }
}
