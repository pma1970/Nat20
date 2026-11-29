package com.mastropaolo.grimoirednd.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mastropaolo.grimoirednd.model.*
import com.mastropaolo.grimoirednd.ui.theme.GoldHighlight
import com.mastropaolo.grimoirednd.ui.theme.HpAmberDark
import com.mastropaolo.grimoirednd.ui.theme.HpGreenDark
import com.mastropaolo.grimoirednd.ui.theme.HpRedDark
import com.mastropaolo.grimoirednd.ui.theme.TempHpCyan
import java.util.UUID
import kotlin.random.Random

private val DAMAGE_TYPES_IT = listOf(
    "Fuoco", "Freddo", "Acido", "Fulmine", "Tuono",
    "Veleno", "Necrotici", "Psichici", "Radiosi", "Forza",
    "Taglienti", "Perforanti", "Contundenti"
)

@Composable
fun FontOfMagicDialog(
    character: CharacterSheet,
    onConvertSlotToSp: (slotLevel: Int) -> Unit,
    onCreateSlotFromSp: (slotLevel: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val spRes = character.resources.firstOrNull {
        it.name.contains("Font of Magic", ignoreCase = true) ||
            (it.name.contains("Punti Stregoneria", ignoreCase = true) && !it.name.contains("Adept", ignoreCase = true))
    }
    val currentSp = spRes?.current ?: 0
    val maxSp = spRes?.max ?: 0
    val slots = character.spellcasting?.standardSlots.orEmpty().sortedBy { it.level }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                Text("Font of Magic (SP ↔ Slot)")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Punti Stregoneria", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "$currentSp / $maxSp SP",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text("Crea Slot Incantesimo (Azione Bonus)", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { lvl ->
                        val cost = fontOfMagicSlotCost(lvl) ?: return@forEach
                        val existing = slots.find { it.level == lvl }
                        val canAfford = currentSp >= cost
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Slot ${lvl}° livello", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Costo: $cost SP" + if (existing != null) " • Attuali ${existing.available}/${existing.maxSlots}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { onCreateSlotFromSp(lvl) },
                                    enabled = canAfford,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                ) {
                                    Text("-$cost SP")
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text("Sacrifica Slot → Punti Stregoneria", style = MaterialTheme.typography.labelLarge)
                val availableSlots = slots.filter { it.available > 0 }
                if (availableSlots.isEmpty()) {
                    Text("Nessuno slot disponibile da convertire.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        availableSlots.forEach { slot ->
                            val canGain = currentSp < maxSp
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Slot ${slot.level}° (${slot.available}/${slot.maxSlots})",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    OutlinedButton(
                                        onClick = { onConvertSlotToSp(slot.level) },
                                        enabled = canGain,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                    ) {
                                        Text("+${slot.level} SP")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Chiudi") }
        }
    )
}

@Composable
fun BastionOfLawDialog(
    character: CharacterSheet,
    onChargeWard: (spToSpend: Int) -> Unit,
    onRollWardDice: (diceCount: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val spAvailable = character.resources.firstOrNull {
        it.name.contains("Font of Magic", ignoreCase = true)
    }?.current ?: 0
    val wardDice = character.resources.firstOrNull {
        it.name.contains("Bastion of Law", ignoreCase = true)
    }?.current ?: 0

    var spToSpend by remember { mutableIntStateOf(minOf(3, spAvailable.coerceAtLeast(1))) }
    var diceToRoll by remember { mutableIntStateOf(minOf(2, wardDice.coerceAtLeast(1))) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bastion of Law (Scudo d8)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("d8 attivi nello scudo", style = MaterialTheme.typography.labelMedium)
                            Text("SP disponibili: $spAvailable", style = MaterialTheme.typography.labelSmall)
                        }
                        Text(
                            "${wardDice}d8",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Roll active ward dice to absorb incoming damage
                Text("Riduci Danni Subiti (tira d8 attivi)", style = MaterialTheme.typography.labelLarge)
                if (wardDice > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (diceToRoll > 1) diceToRoll-- }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Outlined.Remove, null, Modifier.size(16.dp))
                            }
                            Text("${diceToRoll.coerceAtMost(wardDice)}d8", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { if (diceToRoll < wardDice) diceToRoll++ }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                            }
                        }
                        Button(onClick = {
                            onRollWardDice(diceToRoll.coerceIn(1, wardDice))
                            onDismiss()
                        }) {
                            Icon(Icons.Outlined.Casino, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tira ${diceToRoll.coerceAtMost(wardDice)}d8")
                        }
                    }
                } else {
                    Text(
                        "Nessun d8 attivo nello scudo. Attiva lo scudo qui sotto spendendo 1–5 SP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider()
                Text("Attiva Scudo (1 Azione, spendi 1–5 SP)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (spToSpend > 1) spToSpend-- }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Remove, null, Modifier.size(16.dp))
                        }
                        Text("$spToSpend SP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { if (spToSpend < 5 && spToSpend < spAvailable) spToSpend++ }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                        }
                    }
                    FilledTonalButton(
                        onClick = {
                            onChargeWard(spToSpend)
                            onDismiss()
                        },
                        enabled = spAvailable >= 1
                    ) {
                        Text("Carica ${spToSpend}d8")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Chiudi") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FiendishResilienceDialog(
    currentType: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Fiendish Resilience") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Scegli un tipo di danno a cui ottenere resistenza fino al prossimo Riposo Breve o Lungo (ignorato da armi magiche o d'argento).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DAMAGE_TYPES_IT.forEach { dmg ->
                        FilterChip(
                            selected = currentType.equals(dmg, ignoreCase = true),
                            onClick = {
                                onSelect(dmg)
                                onDismiss()
                            },
                            label = { Text(dmg) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row {
                if (currentType.isNotBlank()) {
                    TextButton(onClick = {
                        onSelect("")
                        onDismiss()
                    }) { Text("Rimuovi") }
                }
                TextButton(onClick = onDismiss) { Text("Chiudi") }
            }
        }
    )
}

@Composable
fun ExhaustionDialog(
    currentLevel: Int,
    ruleset: RulesetEdition,
    onSelectLevel: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val effects2014 = listOf(
        "Nessuna penalità",
        "1: Svantaggio alle prove di caratteristica",
        "2: Velocità dimezzata",
        "3: Svantaggio a tiri per colpire e Tiri Salvezza",
        "4: PF massimi dimezzati",
        "5: Velocità ridotta a 0",
        "6: Morte"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Indebolimento (Exhaustion)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (0..6).forEach { lvl ->
                        val selected = currentLevel == lvl
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLevel(lvl) },
                            label = { Text("$lvl", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Regole 2024 (semplificate)", style = MaterialTheme.typography.labelLarge, color = TempHpCyan)
                        Text(
                            if (currentLevel == 0) "Nessuna penalità."
                            else if (currentLevel >= 6) "Livello 6: Morte."
                            else "Penalità -${currentLevel * 2} a tutti i test d20 (prove, attacchi, TS) e -${currentLevel * 1.5} m velocità.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Regole 2014 (cumulative)", style = MaterialTheme.typography.labelLarge, color = HpAmberDark)
                        if (currentLevel == 0) {
                            Text(effects2014[0], style = MaterialTheme.typography.bodySmall)
                        } else {
                            for (i in 1..currentLevel) {
                                Text("• ${effects2014[i]}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Text(
                    "Un Riposo Lungo (con cibo e acqua) riduce l'Indebolimento di 1 livello automaticamente.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Fatto") }
        }
    )
}

@Composable
fun LevelUpDialog(
    character: CharacterSheet,
    onConfirmLevelUp: (classIndex: Int, hpGain: Int, autoUpdateSlots: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedClassIdx by remember { mutableIntStateOf(0) }
    val targetClass = character.classes.getOrNull(selectedClassIdx) ?: character.classes.first()
    val conMod = character.abilityModifier(Ability.CON)
    val fixedAvg = (targetClass.hitDie / 2) + 1
    var dieRoll by remember(selectedClassIdx) { mutableIntStateOf(fixedAvg) }
    var autoUpdateSlots by remember { mutableStateOf(true) }

    val totalHpGain = (dieRoll + conMod).coerceAtLeast(1)
    val nextTotalLevel = character.totalLevel + 1
    val nextPb = 2 + (nextTotalLevel - 1) / 4
    val nextClassLevel = (targetClass.level + 1).coerceAtMost(20)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.ArrowUpward, null, tint = GoldHighlight)
                Text("Salita di Livello — ${character.name}")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (character.classes.size > 1) {
                    Text("Scegli la classe da far salire:", style = MaterialTheme.typography.labelLarge)
                    character.classes.forEachIndexed { idx, cls ->
                        FilterChip(
                            selected = selectedClassIdx == idx,
                            onClick = { selectedClassIdx = idx },
                            label = { Text("${cls.className} ${cls.level} → ${cls.level + 1} (d${cls.hitDie})") }
                        )
                    }
                } else {
                    Text(
                        "${targetClass.className}: Livello ${targetClass.level} → $nextClassLevel (Dado Vita d${targetClass.hitDie})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // HP Gain Picker (Average vs Roll)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Nuovi Punti Ferita (d${targetClass.hitDie} + COS ${formatSigned(conMod)})", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { dieRoll = fixedAvg },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Media ($fixedAvg)")
                            }
                            FilledTonalButton(
                                onClick = { dieRoll = Random.nextInt(1, targetClass.hitDie + 1) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Casino, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tira d${targetClass.hitDie}")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dado: $dieRoll  •  COS: ${formatSigned(conMod)}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "+$totalHpGain PF → Max ${character.combat.maxHp + totalHpGain}",
                                style = MaterialTheme.typography.titleSmall,
                                color = HpGreenDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Preview Milestones
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text("Riepilogo Livello $nextTotalLevel", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "• Bonus Competenza: ${formatSigned(character.proficiencyBonus)} → ${formatSigned(nextPb)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (nextTotalLevel in listOf(5, 11, 17)) {
                            Text(
                                "• I Trucchetti scalano di potenza! (es. Eldritch Blast passa a ${if (nextTotalLevel == 11) "3 raggi" else if (nextTotalLevel == 17) "4 raggi" else "2 raggi"})",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldHighlight
                            )
                        }
                        if (targetClass.className.contains("Warlock", ignoreCase = true)) {
                            val (cnt, lvl) = warlockPactProgression(nextClassLevel)
                            Text("• Pact Magic: $cnt slot di ${lvl}° livello" + if (nextClassLevel == 11) " (+ Mystic Arcanum 6°!)" else "", style = MaterialTheme.typography.bodySmall)
                        } else if (targetClass.className.contains("Stregone", ignoreCase = true) || targetClass.className.contains("Sorcerer", ignoreCase = true)) {
                            Text("• Punti Stregoneria (Font of Magic): $nextClassLevel SP", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Aggiorna automaticamente slot / SP", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Switch(checked = autoUpdateSlots, onCheckedChange = { autoUpdateSlots = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmLevelUp(selectedClassIdx, totalHpGain, autoUpdateSlots)
                    onDismiss()
                },
                enabled = targetClass.level < 20
            ) {
                Text("Conferma Livello $nextTotalLevel")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
}

@Composable
fun EditJournalEntryDialog(
    initial: CampaignJournalEntry?,
    onSave: (CampaignJournalEntry) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: JournalCategory.SESSION) }
    var dateLabel by remember { mutableStateOf(initial?.dateLabel ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var completed by remember { mutableStateOf(initial?.completed ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuova Voce Diario" else "Modifica Voce Diario") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    JournalCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titolo (es. Sessione 12, Lord Neverember, Missione...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateLabel,
                    onValueChange = { dateLabel = it },
                    label = { Text("Data / Luogo (opzionale)") },
                    placeholder = { Text("Es. Waterdeep • 29 Nov") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Appunti / Dettagli") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (category == JournalCategory.QUEST) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Missione completata", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = completed, onCheckedChange = { completed = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    onSave(
                        CampaignJournalEntry(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            title = title.trim(),
                            category = category,
                            dateLabel = dateLabel.trim(),
                            content = content.trim(),
                            completed = completed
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
