package com.mastropaolo.grimoirednd.ui.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mastropaolo.grimoirednd.model.*
import com.mastropaolo.grimoirednd.ui.theme.HpAmberDark
import com.mastropaolo.grimoirednd.ui.theme.PactViolet
import com.mastropaolo.grimoirednd.ui.theme.TempHpCyan

private fun SpellEntry.isBonusAction(): Boolean {
    val t = castingTime.trim().lowercase()
    return t == "1ba" || t == "ba" || t.contains("bonus")
}

private fun SpellEntry.isReaction(): Boolean {
    val t = castingTime.trim().lowercase()
    return t == "1r" || t == "r" || t.contains("reaz") || t.contains("react")
}

private fun SpellEntry.castingTimeLabel(): String = when (castingTime.trim().uppercase()) {
    "1A" -> "1 Azione"
    "1BA", "BA" -> "Azione Bonus"
    "1R", "R" -> "Reazione"
    else -> castingTime
}

@Composable
fun SpellsSectionContent(
    character: CharacterSheet,
    onTogglePactSlot: (Int) -> Unit,
    onToggleStandardSlot: (level: Int, index: Int) -> Unit,
    onCastSpell: (SpellEntry, usePact: Boolean, castLevel: Int) -> Unit,
    onTogglePrepared: (String) -> Unit,
    onRollSpellAttack: (title: String, formula: String) -> Unit,
    onAddSpell: () -> Unit,
    onEditSpell: (SpellEntry) -> Unit,
    onConfigureSpellcasting: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sc = character.spellcasting
    var searchQuery by remember { mutableStateOf("") }
    var selectedLevelFilter by remember { mutableStateOf<Int?>(null) } // null = all, 0..9
    var onlyBonusActions by remember { mutableStateOf(false) }
    var onlyReactions by remember { mutableStateOf(false) }
    var onlyRituals by remember { mutableStateOf(false) }
    var onlyConcentration by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "Grimorio & Magia",
            subtitle = if (sc != null && sc.enabled) {
                "${sc.classLabel.ifBlank { "Incantatore" }} • ${sc.ability.nameIt}"
            } else {
                "Incantatore non attivo (puoi abilitarlo per multiclasse/homebrew)"
            },
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onConfigureSpellcasting) {
                        Icon(Icons.Outlined.Tune, contentDescription = "Configura slot")
                    }
                    FilledTonalIconButton(onClick = onAddSpell) {
                        Icon(Icons.Outlined.Add, contentDescription = "Aggiungi incantesimo")
                    }
                }
            }
        )

        if (sc == null || (!sc.enabled && sc.spells.isEmpty())) {
            EmptySectionCard("Questo personaggio non ha incantesimi attivi. Usa l'icona ingranaggio per configurare slot (Standard o Pact Magic) o + per aggiungere incantesimi.")
            return
        }

        // Spellcasting Summary Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpellStatTile("Caratteristica", sc.ability.shortIt, Modifier.weight(1f))
            SpellStatTile("CD Salvezza", character.spellSaveDc().toString(), Modifier.weight(1f))
            SpellStatTile(
                label = "Bonus Attacco",
                value = formatSigned(character.spellAttackBonus()),
                modifier = Modifier.weight(1f),
                clickable = true,
                onClick = { onRollSpellAttack("Attacco con Incantesimo", formatSigned(character.spellAttackBonus())) }
            )
        }

        // Pact Magic Tracker (Warlock - Short Rest!)
        sc.pactMagic?.let { pact ->
            if (pact.maxSlots > 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, PactViolet.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Pact Magic — Slot di ${pact.slotLevel}° Livello",
                                style = MaterialTheme.typography.titleMedium,
                                color = PactViolet
                            )
                            Text(
                                "Recupera al Riposo Breve • ${pact.available}/${pact.maxSlots} disponibili",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (i in 0 until pact.maxSlots) {
                                val available = i < pact.available
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (available) PactViolet else MaterialTheme.colorScheme.surfaceContainerHighest
                                        )
                                        .clickable { onTogglePactSlot(i) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${pact.slotLevel}°",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (available) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Standard Spell Slots Tracker (Long Rest)
        if (sc.standardSlots.any { it.maxSlots > 0 }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Slot Incantesimo (Riposo Lungo)", style = MaterialTheme.typography.titleMedium)
                    sc.standardSlots.filter { it.maxSlots > 0 }.sortedBy { it.level }.forEach { slot ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${slot.level}° Livello (${slot.available}/${slot.maxSlots})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (i in 0 until slot.maxSlots) {
                                    val available = i < slot.available
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (available) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceContainerHighest
                                            )
                                            .clickable { onToggleStandardSlot(slot.level, i) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search & Filter Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cerca incantesimo, fonte o note...") },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Outlined.Close, "Pulisci")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        val presentLevels = sc.spells.map { it.level }.distinct().sorted()
        val bonusCount = sc.spells.count { it.isBonusAction() }
        val reactionCount = sc.spells.count { it.isReaction() }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedLevelFilter == null && !onlyBonusActions && !onlyReactions && !onlyRituals && !onlyConcentration,
                onClick = {
                    selectedLevelFilter = null
                    onlyBonusActions = false
                    onlyReactions = false
                    onlyRituals = false
                    onlyConcentration = false
                },
                label = { Text("Tutti (${sc.spells.size})") }
            )
            FilterChip(
                selected = onlyBonusActions,
                onClick = {
                    onlyBonusActions = !onlyBonusActions
                    if (onlyBonusActions) onlyReactions = false
                },
                label = { Text("Azione Bonus ($bonusCount)") }
            )
            FilterChip(
                selected = onlyReactions,
                onClick = {
                    onlyReactions = !onlyReactions
                    if (onlyReactions) onlyBonusActions = false
                },
                label = { Text("Reazioni ($reactionCount)") }
            )
            FilterChip(
                selected = onlyRituals,
                onClick = { onlyRituals = !onlyRituals },
                label = { Text("Rituali [R]") }
            )
            FilterChip(
                selected = onlyConcentration,
                onClick = { onlyConcentration = !onlyConcentration },
                label = { Text("Conc.") }
            )
            presentLevels.forEach { lvl ->
                FilterChip(
                    selected = selectedLevelFilter == lvl,
                    onClick = { selectedLevelFilter = if (selectedLevelFilter == lvl) null else lvl },
                    label = { Text(if (lvl == 0) "Trucchetti" else "${lvl}°") }
                )
            }
        }

        val filteredSpells = sc.spells.filter { sp ->
            val matchQuery = searchQuery.isBlank() ||
                sp.name.contains(searchQuery, ignoreCase = true) ||
                sp.source.contains(searchQuery, ignoreCase = true) ||
                sp.notes.contains(searchQuery, ignoreCase = true)
            val matchLevel = selectedLevelFilter == null || sp.level == selectedLevelFilter
            val matchBonus = !onlyBonusActions || sp.isBonusAction()
            val matchReaction = !onlyReactions || sp.isReaction()
            val matchRitual = !onlyRituals || sp.ritual
            val matchConc = !onlyConcentration || sp.concentration
            matchQuery && matchLevel && matchBonus && matchReaction && matchRitual && matchConc
        }.sortedWith(compareBy<SpellEntry> { it.level }.thenBy { it.name })

        if (filteredSpells.isEmpty()) {
            EmptySectionCard("Nessun incantesimo corrisponde ai filtri attuali.")
        } else {
            val grouped = filteredSpells.groupBy { it.level }
            grouped.forEach { (level, spellsAtLevel) ->
                Text(
                    text = if (level == 0) "TRUCCHETTI (A VOLONTÀ)" else "LIVELLO $level",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    spellsAtLevel.forEach { spell ->
                        SpellCard(
                            spell = spell,
                            hasPactSlot = (sc.pactMagic?.available ?: 0) > 0,
                            pactSlotLevel = sc.pactMagic?.slotLevel ?: 0,
                            hasStandardSlot = sc.standardSlots.any { it.level >= spell.level && it.available > 0 },
                            onCastWithPact = { onCastSpell(spell, true, sc.pactMagic?.slotLevel ?: spell.level) },
                            onCastStandard = {
                                val slotLvl = sc.standardSlots.firstOrNull { it.level >= spell.level && it.available > 0 }?.level ?: spell.level
                                onCastSpell(spell, false, slotLvl)
                            },
                            onCastFree = { onCastSpell(spell.copy(level = 0), false, 0) },
                            onTogglePrepared = { onTogglePrepared(spell.id) },
                            onRollAttack = {
                                if (spell.saveOrAttack.startsWith("+")) {
                                    onRollSpellAttack(spell.name, spell.saveOrAttack)
                                }
                            },
                            onRollDamage = {
                                if (spell.damageFormula.isNotBlank()) {
                                    onRollSpellAttack("${spell.name} (Danni)", spell.damageFormula)
                                }
                            },
                            onEdit = { onEditSpell(spell) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpellStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    clickable: Boolean = false,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .then(if (clickable) Modifier.clickable(onClick = onClick) else Modifier),
        color = if (clickable) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (clickable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpellCard(
    spell: SpellEntry,
    hasPactSlot: Boolean,
    pactSlotLevel: Int,
    hasStandardSlot: Boolean,
    onCastWithPact: () -> Unit,
    onCastStandard: () -> Unit,
    onCastFree: () -> Unit,
    onTogglePrepared: () -> Unit,
    onRollAttack: () -> Unit,
    onRollDamage: () -> Unit,
    onEdit: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var confirmPreparedToggle by remember { mutableStateOf(false) }

    if (confirmPreparedToggle) {
        AlertDialog(
            onDismissRequest = { confirmPreparedToggle = false },
            title = { Text(spell.name) },
            text = {
                Text(
                    if (spell.prepared) {
                        "Vuoi rimuovere \"${spell.name}\" dagli incantesimi preparati?"
                    } else {
                        "Vuoi segnare \"${spell.name}\" come incantesimo preparato?"
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onTogglePrepared()
                    confirmPreparedToggle = false
                }) { Text("Conferma") }
            },
            dismissButton = {
                TextButton(onClick = { confirmPreparedToggle = false }) { Text("Annulla") }
            }
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Prepared marker
                Surface(
                    color = when {
                        spell.alwaysPrepared -> MaterialTheme.colorScheme.primaryContainer
                        spell.prepared -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = !spell.alwaysPrepared) { confirmPreparedToggle = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when {
                                spell.alwaysPrepared -> "P"
                                spell.prepared -> "●"
                                else -> "○"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(spell.name, style = MaterialTheme.typography.titleMedium)
                        if (spell.isBonusAction()) {
                            SmallTag("AZIONE BONUS", TempHpCyan.copy(alpha = 0.22f), TempHpCyan)
                        }
                        if (spell.isReaction()) {
                            SmallTag("REAZIONE", HpAmberDark.copy(alpha = 0.22f), HpAmberDark)
                        }
                        if (spell.ritual) SmallTag("R", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                        if (spell.concentration) SmallTag("C", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Text(
                        listOfNotNull(
                            spell.source.ifBlank { null },
                            spell.castingTimeLabel().ifBlank { null },
                            spell.range.ifBlank { null }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (spell.notes.isNotBlank() && !expanded) {
                        Text(
                            spell.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2
                        )
                    }
                }

                if (spell.saveOrAttack.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = spell.saveOrAttack.startsWith("+"), onClick = onRollAttack)
                    ) {
                        Text(
                            spell.saveOrAttack,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        "Componenti: ${spell.components} • Durata: ${spell.duration}" +
                            if (spell.pageRef.isNotBlank()) " • ${spell.pageRef}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (spell.notes.isNotBlank()) {
                        Text(
                            spell.notes,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (spell.description.isNotBlank()) {
                        Text(spell.description, style = MaterialTheme.typography.bodyMedium)
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (spell.damageFormula.isNotBlank()) {
                            Button(onClick = onRollDamage) {
                                Icon(Icons.Outlined.Casino, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tira ${spell.damageFormula}")
                            }
                        }
                        if (spell.level > 0 && hasPactSlot && pactSlotLevel >= spell.level) {
                            FilledTonalButton(onClick = onCastWithPact) {
                                Text("Lancia (Pact ${pactSlotLevel}°)")
                            }
                        }
                        if (spell.level > 0 && hasStandardSlot) {
                            FilledTonalButton(onClick = onCastStandard) {
                                Text("Lancia (Slot)")
                            }
                        }
                        if (spell.level == 0 || spell.ritual || spell.concentration) {
                            OutlinedButton(onClick = onCastFree) {
                                Text(if (spell.ritual) "Lancia Rituale" else if (spell.concentration) "Attiva Conc." else "Lancia")
                            }
                        }
                        TextButton(onClick = onEdit) {
                            Icon(Icons.Outlined.Edit, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Modifica")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallTag(
    text: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color
) {
    Surface(color = bg, shape = RoundedCornerShape(5.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}
