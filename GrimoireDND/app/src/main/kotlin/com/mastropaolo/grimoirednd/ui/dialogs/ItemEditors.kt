package com.mastropaolo.grimoirednd.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mastropaolo.grimoirednd.model.*
import com.mastropaolo.grimoirednd.ui.theme.HpRedDark
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditCharacterDialog(
    character: CharacterSheet,
    onSave: (CharacterSheet) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(character.name) }
    var playerName by remember { mutableStateOf(character.playerName) }
    var species by remember { mutableStateOf(character.species) }
    var background by remember { mutableStateOf(character.background) }
    var alignment by remember { mutableStateOf(character.alignment) }
    var faith by remember { mutableStateOf(character.faith) }
    var ruleset by remember { mutableStateOf(character.ruleset) }
    var accent by remember { mutableStateOf(character.accent) }
    var classes by remember { mutableStateOf(character.classes) }

    var str by remember { mutableStateOf(character.abilityScore(Ability.STR).toString()) }
    var dex by remember { mutableStateOf(character.abilityScore(Ability.DEX).toString()) }
    var con by remember { mutableStateOf(character.abilityScore(Ability.CON).toString()) }
    var intel by remember { mutableStateOf(character.abilityScore(Ability.INT).toString()) }
    var wis by remember { mutableStateOf(character.abilityScore(Ability.WIS).toString()) }
    var cha by remember { mutableStateOf(character.abilityScore(Ability.CHA).toString()) }

    var ac by remember { mutableStateOf(character.combat.armorClass.toString()) }
    var acNote by remember { mutableStateOf(character.combat.armorClassNote) }
    var maxHp by remember { mutableStateOf(character.combat.maxHp.toString()) }
    var speed by remember { mutableStateOf(character.combat.speedText) }
    var initMisc by remember { mutableStateOf(character.combat.initiativeMisc.toString()) }
    var savingThrowNotes by remember { mutableStateOf(character.savingThrowNotes) }
    var defensesText by remember { mutableStateOf(character.combat.defenses.joinToString("\n")) }
    var sensesText by remember { mutableStateOf(character.combat.senses.joinToString(", ")) }
    var armorProf by remember { mutableStateOf(character.proficiencies.armor) }
    var weaponProf by remember { mutableStateOf(character.proficiencies.weapons) }
    var toolProf by remember { mutableStateOf(character.proficiencies.tools) }
    var langProf by remember { mutableStateOf(character.proficiencies.languages) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifica Scheda — ${character.name}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(species, { species = it }, label = { Text("Specie") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(background, { background = it }, label = { Text("Background") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(alignment, { alignment = it }, label = { Text("Allineamento") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(faith, { faith = it }, label = { Text("Fede / Patrono") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(playerName, { playerName = it }, label = { Text("Giocatore") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Edizione & Colore Tema", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    RulesetEdition.entries.forEach { ed ->
                        FilterChip(selected = ruleset == ed, onClick = { ruleset = ed }, label = { Text(ed.label, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CharacterAccent.entries.forEach { acc ->
                        FilterChip(selected = accent == acc, onClick = { accent = acc }, label = { Text(acc.label, style = MaterialTheme.typography.labelSmall) })
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Classi (supporta Multiclasse)", style = MaterialTheme.typography.labelLarge)
                    TextButton(onClick = {
                        classes = classes + CharacterClassEntry(className = "Nuova Classe", level = 1, hitDie = 8)
                    }) {
                        Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                        Text("Classe")
                    }
                }
                classes.forEachIndexed { idx, cls ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = cls.className,
                                onValueChange = { v -> classes = classes.mapIndexed { i, c -> if (i == idx) c.copy(className = v) else c } },
                                label = { Text("Classe") },
                                singleLine = true,
                                modifier = Modifier.weight(1.4f)
                            )
                            OutlinedTextField(
                                value = cls.level.toString(),
                                onValueChange = { v ->
                                    val lv = v.filter { it.isDigit() }.toIntOrNull() ?: 1
                                    classes = classes.mapIndexed { i, c -> if (i == idx) c.copy(level = lv.coerceIn(1, 20)) else c }
                                },
                                label = { Text("Liv") },
                                singleLine = true,
                                modifier = Modifier.weight(0.6f)
                            )
                            OutlinedTextField(
                                value = cls.hitDie.toString(),
                                onValueChange = { v ->
                                    val hd = v.filter { it.isDigit() }.toIntOrNull() ?: 8
                                    classes = classes.mapIndexed { i, c -> if (i == idx) c.copy(hitDie = hd.coerceIn(4, 20)) else c }
                                },
                                label = { Text("DV") },
                                singleLine = true,
                                modifier = Modifier.weight(0.6f)
                            )
                            if (classes.size > 1) {
                                IconButton(onClick = { classes = classes.filterIndexed { i, _ -> i != idx } }) {
                                    Icon(Icons.Outlined.Delete, null, tint = HpRedDark)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = cls.subclassName,
                            onValueChange = { v -> classes = classes.mapIndexed { i, c -> if (i == idx) c.copy(subclassName = v) else c } },
                            label = { Text("Sottoclasse / Patto / Origine") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                HorizontalDivider()
                Text("Caratteristiche", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(str, { str = it.filter(Char::isDigit) }, label = { Text("FOR") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(dex, { dex = it.filter(Char::isDigit) }, label = { Text("DES") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(con, { con = it.filter(Char::isDigit) }, label = { Text("COS") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(intel, { intel = it.filter(Char::isDigit) }, label = { Text("INT") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(wis, { wis = it.filter(Char::isDigit) }, label = { Text("SAG") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(cha, { cha = it.filter(Char::isDigit) }, label = { Text("CAR") }, singleLine = true, modifier = Modifier.weight(1f))
                }

                HorizontalDivider()
                Text("Combattimento", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(ac, { ac = it.filter(Char::isDigit) }, label = { Text("CA") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxHp, { maxHp = it.filter(Char::isDigit) }, label = { Text("PF Max") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(initMisc, { initMisc = it.filter { ch -> ch.isDigit() || ch == '-' } }, label = { Text("Init extra") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(acNote, { acNote = it }, label = { Text("Nota CA (es. Studded Leather)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(speed, { speed = it }, label = { Text("Velocità") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(savingThrowNotes, { savingThrowNotes = it }, label = { Text("Note Tiri Salvezza (es. Vantaggio Concentrazione)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(defensesText, { defensesText = it }, label = { Text("Resistenze / Difese (una per riga)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(sensesText, { sensesText = it }, label = { Text("Sensi (separati da virgola)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                HorizontalDivider()
                Text("Competenze & Linguaggi", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(armorProf, { armorProf = it }, label = { Text("Armature") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(weaponProf, { weaponProf = it }, label = { Text("Armi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(toolProf, { toolProf = it }, label = { Text("Strumenti") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(langProf, { langProf = it }, label = { Text("Linguaggi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val newMaxHp = (maxHp.toIntOrNull() ?: character.combat.maxHp).coerceAtLeast(1)
                onSave(
                    character.copy(
                        name = name.ifBlank { character.name },
                        playerName = playerName,
                        species = species,
                        background = background,
                        alignment = alignment,
                        faith = faith,
                        ruleset = ruleset,
                        accent = accent,
                        classes = classes.ifEmpty { character.classes },
                        abilityScores = mapOf(
                            Ability.STR to (str.toIntOrNull() ?: 10).coerceIn(1, 30),
                            Ability.DEX to (dex.toIntOrNull() ?: 10).coerceIn(1, 30),
                            Ability.CON to (con.toIntOrNull() ?: 10).coerceIn(1, 30),
                            Ability.INT to (intel.toIntOrNull() ?: 10).coerceIn(1, 30),
                            Ability.WIS to (wis.toIntOrNull() ?: 10).coerceIn(1, 30),
                            Ability.CHA to (cha.toIntOrNull() ?: 10).coerceIn(1, 30)
                        ),
                        savingThrowNotes = savingThrowNotes,
                        combat = character.combat.copy(
                            armorClass = (ac.toIntOrNull() ?: character.combat.armorClass).coerceIn(1, 40),
                            armorClassNote = acNote,
                            maxHp = newMaxHp,
                            currentHp = character.combat.currentHp.coerceAtMost(newMaxHp),
                            speedText = speed,
                            initiativeMisc = initMisc.toIntOrNull() ?: 0,
                            defenses = defensesText.lines().map { it.trim() }.filter { it.isNotEmpty() },
                            senses = sensesText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        ),
                        proficiencies = ProficienciesBlock(
                            armor = armorProf,
                            weapons = weaponProf,
                            tools = toolProf,
                            languages = langProf
                        )
                    )
                )
            }) { Text("Salva") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annulla") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditSpellcastingDialog(
    profile: SpellcastingProfile?,
    onSave: (SpellcastingProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val base = profile ?: SpellcastingProfile(enabled = true)
    var enabled by remember { mutableStateOf(base.enabled) }
    var classLabel by remember { mutableStateOf(base.classLabel) }
    var ability by remember { mutableStateOf(base.ability) }
    var pactCount by remember { mutableStateOf((base.pactMagic?.maxSlots ?: 0).toString()) }
    var pactLevel by remember { mutableStateOf((base.pactMagic?.slotLevel ?: 1).toString()) }
    val slotCounts = remember {
        mutableStateMapOf<Int, String>().apply {
            for (lvl in 1..9) {
                put(lvl, (base.standardSlots.find { it.level == lvl }?.maxSlots ?: 0).toString())
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configura Incantesimi & Slot") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Incantatore attivo", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                OutlinedTextField(classLabel, { classLabel = it }, label = { Text("Classe Incantatore") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Caratteristica da Incantatore", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(Ability.INT, Ability.WIS, Ability.CHA).forEach { ab ->
                        FilterChip(selected = ability == ab, onClick = { ability = ab }, label = { Text(ab.nameIt) })
                    }
                }
                HorizontalDivider()
                Text("Pact Magic (Riposo Breve — es. Warlock)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(pactCount, { pactCount = it.filter(Char::isDigit) }, label = { Text("N° Slot Pact") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(pactLevel, { pactLevel = it.filter(Char::isDigit) }, label = { Text("Livello Slot") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                HorizontalDivider()
                Text("Slot Incantesimo Standard (Riposo Lungo)", style = MaterialTheme.typography.labelLarge)
                for (row in 0 until 3) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (col in 1..3) {
                            val lvl = row * 3 + col
                            OutlinedTextField(
                                value = slotCounts[lvl] ?: "0",
                                onValueChange = { slotCounts[lvl] = it.filter(Char::isDigit) },
                                label = { Text("${lvl}° Liv") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val pCount = (pactCount.toIntOrNull() ?: 0).coerceIn(0, 10)
                val pLevel = (pactLevel.toIntOrNull() ?: 1).coerceIn(1, 9)
                val newPact = if (pCount > 0) {
                    PactMagicSlots(
                        slotLevel = pLevel,
                        maxSlots = pCount,
                        usedSlots = (base.pactMagic?.usedSlots ?: 0).coerceAtMost(pCount)
                    )
                } else null
                val newStd = (1..9).mapNotNull { lvl ->
                    val max = (slotCounts[lvl]?.toIntOrNull() ?: 0).coerceIn(0, 12)
                    if (max > 0) {
                        val prevUsed = base.standardSlots.find { it.level == lvl }?.usedSlots ?: 0
                        SpellSlotLevel(lvl, max, prevUsed.coerceAtMost(max))
                    } else null
                }
                onSave(
                    base.copy(
                        enabled = enabled,
                        classLabel = classLabel,
                        ability = ability,
                        pactMagic = newPact,
                        standardSlots = newStd
                    )
                )
            }) { Text("Salva") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annulla") } }
    )
}

@Composable
fun EditAttackDialog(
    initial: AttackAction?,
    onSave: (AttackAction) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var hitBonus by remember { mutableStateOf(initial?.hitBonus ?: "+5") }
    var damage by remember { mutableStateOf(initial?.damage ?: "1d8+3") }
    var damageType by remember { mutableStateOf(initial?.damageType ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: AttackCategory.WEAPON) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuovo Attacco" else "Modifica Attacco") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(hitBonus, { hitBonus = it }, label = { Text("Colpire (es. +9)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(damage, { damage = it }, label = { Text("Danni (es. 1d10+5)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(damageType, { damageType = it }, label = { Text("Tipo danno (Forza, Fuoco, Perforanti...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AttackCategory.entries.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                OutlinedTextField(notes, { notes = it }, label = { Text("Note / Proprietà") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        AttackAction(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            name = name.trim(),
                            hitBonus = hitBonus.trim().ifBlank { "+0" },
                            damage = damage.trim().ifBlank { "1d4" },
                            damageType = damageType.trim(),
                            notes = notes.trim(),
                            category = category
                        )
                    )
                }
            }) { Text("Salva") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Elimina", color = HpRedDark) }
                }
                TextButton(onClick = onDismiss) { Text("Annulla") }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditResourceDialog(
    initial: ClassResource?,
    onSave: (ClassResource) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var maxText by remember { mutableStateOf((initial?.max ?: 1).toString()) }
    var currentText by remember { mutableStateOf((initial?.current ?: 1).toString()) }
    var category by remember { mutableStateOf(initial?.category ?: "Classe") }
    var recovery by remember { mutableStateOf(initial?.recovery ?: RecoveryType.LONG_REST) }
    var description by remember { mutableStateOf(initial?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuova Risorsa / Usi" else "Modifica Risorsa") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Nome (es. Punti Stregoneria, Ki...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(currentText, { currentText = it.filter(Char::isDigit) }, label = { Text("Attuali") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxText, { maxText = it.filter(Char::isDigit) }, label = { Text("Massimo") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(category, { category = it }, label = { Text("Categoria (Classe, Talento, Homebrew...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Recupero automatico", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RecoveryType.entries.forEach { rec ->
                        FilterChip(selected = recovery == rec, onClick = { recovery = rec }, label = { Text(rec.label, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                OutlinedTextField(description, { description = it }, label = { Text("Descrizione") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    val max = (maxText.toIntOrNull() ?: 1).coerceAtLeast(1)
                    val cur = (currentText.toIntOrNull() ?: max).coerceIn(0, max)
                    onSave(
                        ClassResource(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            name = name.trim(),
                            current = cur,
                            max = max,
                            recovery = recovery,
                            category = category.trim(),
                            description = description.trim(),
                            resetToZeroOnRest = initial?.resetToZeroOnRest ?: false
                        )
                    )
                }
            }) { Text("Salva") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Elimina", color = HpRedDark) }
                }
                TextButton(onClick = onDismiss) { Text("Annulla") }
            }
        }
    )
}

@Composable
fun EditSpellDialog(
    initial: SpellEntry?,
    onSave: (SpellEntry) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var levelText by remember { mutableStateOf((initial?.level ?: 0).toString()) }
    var source by remember { mutableStateOf(initial?.source ?: "") }
    var saveOrAttack by remember { mutableStateOf(initial?.saveOrAttack ?: "") }
    var castingTime by remember { mutableStateOf(initial?.castingTime ?: "1A") }
    var range by remember { mutableStateOf(initial?.range ?: "18 m (60 ft.)") }
    var components by remember { mutableStateOf(initial?.components ?: "V, S") }
    var duration by remember { mutableStateOf(initial?.duration ?: "Istantanea") }
    var concentration by remember { mutableStateOf(initial?.concentration ?: false) }
    var ritual by remember { mutableStateOf(initial?.ritual ?: false) }
    var alwaysPrepared by remember { mutableStateOf(initial?.alwaysPrepared ?: false) }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var damageFormula by remember { mutableStateOf(initial?.damageFormula ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuovo Incantesimo" else "Modifica Incantesimo") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(levelText, { levelText = it.filter(Char::isDigit) }, label = { Text("Livello (0-9)") }, singleLine = true, modifier = Modifier.weight(0.7f))
                    OutlinedTextField(source, { source = it }, label = { Text("Fonte / Classe") }, singleLine = true, modifier = Modifier.weight(1.3f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(castingTime, { castingTime = it }, label = { Text("Tempo") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(range, { range = it }, label = { Text("Gittata") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(saveOrAttack, { saveOrAttack = it }, label = { Text("TS / Attacco") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(components, { components = it }, label = { Text("Comp.") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(duration, { duration = it }, label = { Text("Durata") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = concentration, onClick = { concentration = !concentration }, label = { Text("Conc.") })
                    FilterChip(selected = ritual, onClick = { ritual = !ritual }, label = { Text("Rituale") })
                    FilterChip(selected = alwaysPrepared, onClick = { alwaysPrepared = !alwaysPrepared }, label = { Text("Sempre Prep.") })
                }
                OutlinedTextField(damageFormula, { damageFormula = it }, label = { Text("Formula Danni rapida (es. 3d10, 8d6)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text("Riepilogo breve (danni, area...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Descrizione completa") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        SpellEntry(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            name = name.trim(),
                            level = (levelText.toIntOrNull() ?: 0).coerceIn(0, 9),
                            source = source.trim(),
                            saveOrAttack = saveOrAttack.trim(),
                            castingTime = castingTime.trim(),
                            range = range.trim(),
                            components = components.trim(),
                            duration = duration.trim(),
                            concentration = concentration,
                            ritual = ritual,
                            prepared = true,
                            alwaysPrepared = alwaysPrepared,
                            pageRef = initial?.pageRef ?: "",
                            notes = notes.trim(),
                            description = description.trim(),
                            damageFormula = damageFormula.trim()
                        )
                    )
                }
            }) { Text("Salva") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Elimina", color = HpRedDark) }
                }
                TextButton(onClick = onDismiss) { Text("Annulla") }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditFeatureDialog(
    initial: FeatureTrait?,
    onSave: (FeatureTrait) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: FeatureCategory.CLASS) }
    var source by remember { mutableStateOf(initial?.source ?: "") }
    var actionType by remember { mutableStateOf(initial?.actionType ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuova Capacità / Homebrew" else "Modifica Capacità") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FeatureCategory.entries.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(source, { source = it }, label = { Text("Fonte (PHB, TCoE, HB)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(actionType, { actionType = it }, label = { Text("Azione / Costo") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(description, { description = it }, label = { Text("Descrizione") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        FeatureTrait(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            name = name.trim(),
                            category = category,
                            source = source.trim(),
                            actionType = actionType.trim(),
                            description = description.trim()
                        )
                    )
                }
            }) { Text("Salva") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Elimina", color = HpRedDark) }
                }
                TextButton(onClick = onDismiss) { Text("Annulla") }
            }
        }
    )
}

@Composable
fun EditInventoryItemDialog(
    initial: InventoryItem?,
    onSave: (InventoryItem) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var qty by remember { mutableStateOf((initial?.quantity ?: 1).toString()) }
    var weight by remember { mutableStateOf((initial?.weightLb ?: 0.0).toString()) }
    var equipped by remember { mutableStateOf(initial?.equipped ?: false) }
    var attuned by remember { mutableStateOf(initial?.attuned ?: false) }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuovo Oggetto" else "Modifica Oggetto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nome Oggetto") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(qty, { qty = it.filter(Char::isDigit) }, label = { Text("Quantità") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(weight, { weight = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text("Peso unit. (lb.)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = equipped, onClick = { equipped = !equipped }, label = { Text("Equipaggiato") })
                    FilterChip(selected = attuned, onClick = { attuned = !attuned }, label = { Text("Sintonizzato") })
                }
                OutlinedTextField(notes, { notes = it }, label = { Text("Note / Effetti magici") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        InventoryItem(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            name = name.trim(),
                            quantity = (qty.toIntOrNull() ?: 1).coerceAtLeast(1),
                            weightLb = weight.toDoubleOrNull() ?: 0.0,
                            equipped = equipped,
                            attuned = attuned,
                            notes = notes.trim()
                        )
                    )
                }
            }) { Text("Salva") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Elimina", color = HpRedDark) }
                }
                TextButton(onClick = onDismiss) { Text("Annulla") }
            }
        }
    )
}

@Composable
fun EditCoinsDialog(
    inventory: InventoryBlock,
    onSave: (cp: Int, sp: Int, ep: Int, gp: Int, pp: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var cp by remember { mutableStateOf(inventory.cp.toString()) }
    var sp by remember { mutableStateOf(inventory.sp.toString()) }
    var ep by remember { mutableStateOf(inventory.ep.toString()) }
    var gp by remember { mutableStateOf(inventory.gp.toString()) }
    var pp by remember { mutableStateOf(inventory.pp.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifica Monete") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(cp, { cp = it.filter(Char::isDigit) }, label = { Text("CP (Rame)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(sp, { sp = it.filter(Char::isDigit) }, label = { Text("SP (Argento)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(ep, { ep = it.filter(Char::isDigit) }, label = { Text("EP (Electrum)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(gp, { gp = it.filter(Char::isDigit) }, label = { Text("GP (Oro)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(pp, { pp = it.filter(Char::isDigit) }, label = { Text("PP (Platino)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    cp.toIntOrNull() ?: 0,
                    sp.toIntOrNull() ?: 0,
                    ep.toIntOrNull() ?: 0,
                    gp.toIntOrNull() ?: 0,
                    pp.toIntOrNull() ?: 0
                )
            }) { Text("Salva") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annulla") } }
    )
}

@Composable
fun EditNotesDialog(
    profile: CharacterProfileNotes,
    onSave: (backstory: String, sessionNotes: String) -> Unit,
    onDismiss: () -> Unit
) {
    var sessionNotes by remember { mutableStateOf(profile.sessionNotes) }
    var backstory by remember { mutableStateOf(profile.backstory) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Storia & Note di Sessione") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = sessionNotes,
                    onValueChange = { sessionNotes = it },
                    label = { Text("Appunti Rapidi / Campagna") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = backstory,
                    onValueChange = { backstory = it },
                    label = { Text("Storia Personale / Background") },
                    minLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(backstory, sessionNotes) }) { Text("Salva") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annulla") } }
    )
}
