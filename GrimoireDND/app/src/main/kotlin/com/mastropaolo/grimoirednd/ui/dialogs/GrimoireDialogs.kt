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
import com.mastropaolo.grimoirednd.data.SeedCharacters
import com.mastropaolo.grimoirednd.model.*
import com.mastropaolo.grimoirednd.ui.theme.GoldHighlight
import com.mastropaolo.grimoirednd.ui.theme.HpGreenDark
import com.mastropaolo.grimoirednd.ui.theme.HpRedDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiceRollerDialog(
    rollMode: RollMode,
    history: List<DiceRollResult>,
    onChangeMode: (RollMode) -> Unit,
    onRollCustom: (count: Int, sides: Int, modifier: Int) -> Unit,
    onRollFormula: (title: String, formula: String) -> Unit,
    onDismiss: () -> Unit
) {
    var count by remember { mutableIntStateOf(1) }
    var modifier by remember { mutableIntStateOf(0) }
    var customFormula by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.Casino, null, tint = MaterialTheme.colorScheme.primary)
                Text("Lancia Dadi")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Advantage / Normal / Disadvantage selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RollMode.entries.forEach { mode ->
                        FilterChip(
                            selected = rollMode == mode,
                            onClick = { onChangeMode(mode) },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Count & Modifier steppers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Dadi:", style = MaterialTheme.typography.labelLarge)
                        IconButton(onClick = { if (count > 1) count-- }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Remove, null, Modifier.size(16.dp))
                        }
                        Text("$count", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { if (count < 20) count++ }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Mod:", style = MaterialTheme.typography.labelLarge)
                        IconButton(onClick = { modifier-- }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Remove, null, Modifier.size(16.dp))
                        }
                        Text(formatSigned(modifier), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { modifier++ }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                        }
                    }
                }

                // Quick Dice Buttons
                val diceList = listOf(4, 6, 8, 10, 12, 20, 100)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    diceList.forEach { sides ->
                        FilledTonalButton(
                            onClick = {
                                if (sides == 20 && count == 1) {
                                    onRollFormula("1d20${if (modifier == 0) "" else formatSigned(modifier)}", "1d20${formatSigned(modifier)}")
                                } else {
                                    onRollCustom(count, sides, modifier)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("d$sides", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Custom formula bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customFormula,
                        onValueChange = { customFormula = it },
                        placeholder = { Text("Es. 8d6 o 1d10+5") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (customFormula.isNotBlank()) {
                                onRollFormula("Formula $customFormula", customFormula)
                            }
                        }
                    ) {
                        Text("Tira")
                    }
                }

                // Roll History
                if (history.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Cronologia Tiri", style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        history.take(20).forEach { roll ->
                            val accentColor = when {
                                roll.isNat20 -> GoldHighlight
                                roll.isNat1 -> HpRedDark
                                else -> MaterialTheme.colorScheme.primary
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(roll.title, style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            "${roll.formula} • [${roll.rolls.joinToString(", ")}]" +
                                                if (roll.mode != RollMode.NORMAL) " (${roll.mode.label})" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        roll.total.toString(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = accentColor,
                                        fontWeight = FontWeight.Bold
                                    )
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
fun RestDialog(
    character: CharacterSheet,
    onShortRest: (healAmount: Int, hitDiceUsed: Int) -> Unit,
    onLongRest: () -> Unit,
    onDismiss: () -> Unit
) {
    var hitDiceToUse by remember { mutableIntStateOf(0) }
    var healAmountText by remember { mutableStateOf("0") }
    val srResources = character.resources.filter { it.recovery == RecoveryType.SHORT_REST }
    val hasPact = (character.spellcasting?.pactMagic?.maxSlots ?: 0) > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Riposo — ${character.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Short Rest Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Riposo Breve (1 ora)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        if (hasPact) {
                            Text("• Ripristina tutti i Pact Magic Slot (${character.spellcasting?.pactMagic?.maxSlots} slot)", style = MaterialTheme.typography.bodySmall)
                        }
                        if (srResources.isNotEmpty()) {
                            Text("• Ripristina: ${srResources.joinToString { it.name }}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            "Dadi Vita disponibili: ${character.hitDiceAvailable}/${character.totalLevel} (${character.hitDiceSummary})",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Usa DV:", style = MaterialTheme.typography.labelLarge)
                            IconButton(
                                onClick = { if (hitDiceToUse > 0) hitDiceToUse-- },
                                modifier = Modifier.size(30.dp)
                            ) { Icon(Icons.Outlined.Remove, null, Modifier.size(16.dp)) }
                            Text("$hitDiceToUse", fontWeight = FontWeight.Bold)
                            IconButton(
                                onClick = { if (hitDiceToUse < character.hitDiceAvailable) hitDiceToUse++ },
                                modifier = Modifier.size(30.dp)
                            ) { Icon(Icons.Outlined.Add, null, Modifier.size(16.dp)) }
                            OutlinedTextField(
                                value = healAmountText,
                                onValueChange = { healAmountText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("PF curati") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                onShortRest(healAmountText.toIntOrNull() ?: 0, hitDiceToUse)
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.WbTwilight, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Fai Riposo Breve")
                        }
                    }
                }

                // Long Rest Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Riposo Lungo (8 ore)", style = MaterialTheme.typography.titleMedium, color = HpGreenDark)
                        Text(
                            "• PF ripristinati al massimo (${character.combat.maxHp}), azzera PF temp e TS Morte\n" +
                                "• Tutti gli Slot Incantesimo e Pact Magic ripristinati\n" +
                                "• Tutte le risorse (Riposo Breve, Lungo e Alba) ripristinate\n" +
                                "• Recupera metà dei Dadi Vita totali",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = {
                                onLongRest()
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Bedtime, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Fai Riposo Lungo")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
}

@Composable
fun CharacterVaultDialog(
    vault: GrimoireVault,
    onSelectCharacter: (String) -> Unit,
    onCreateCharacter: (name: String, species: String, template: SeedCharacters.NewCharacterTemplate, ruleset: RulesetEdition) -> Unit,
    onRenameCharacter: (id: String, newName: String) -> Unit,
    onDuplicateCharacter: (String) -> Unit,
    onDeleteCharacter: (String) -> Unit,
    onOpenLevelUp: () -> Unit,
    onExportActivePdf: () -> Unit,
    onExportActiveJson: () -> Unit,
    onExportVaultJson: () -> Unit,
    onImportJson: () -> Unit,
    onDismiss: () -> Unit
) {
    var showCreateForm by remember { mutableStateOf(false) }
    var renamingCharacter by remember { mutableStateOf<CharacterSheet?>(null) }
    var deletingCharacter by remember { mutableStateOf<CharacterSheet?>(null) }

    if (showCreateForm) {
        CreateCharacterDialog(
            onCreate = { name, species, template, ruleset ->
                onCreateCharacter(name, species, template, ruleset)
                showCreateForm = false
                onDismiss()
            },
            onDismiss = { showCreateForm = false }
        )
        return
    }

    renamingCharacter?.let { target ->
        var newName by remember(target.id) { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { renamingCharacter = null },
            title = { Text("Rinomina Personaggio") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nome del personaggio") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameCharacter(target.id, newName.trim())
                        renamingCharacter = null
                    },
                    enabled = newName.isNotBlank()
                ) { Text("Salva") }
            },
            dismissButton = {
                TextButton(onClick = { renamingCharacter = null }) { Text("Annulla") }
            }
        )
    }

    deletingCharacter?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingCharacter = null },
            title = { Text("Elimina Personaggio") },
            text = {
                Text(
                    "Vuoi eliminare definitivamente \"${target.name}\" (${target.species} • ${target.classSummary})?\n\nL'operazione non può essere annullata.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCharacter(target.id)
                        deletingCharacter = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HpRedDark)
                ) { Text("Elimina") }
            },
            dismissButton = {
                TextButton(onClick = { deletingCharacter = null }) { Text("Annulla") }
            }
        )
    }

    val ctx = androidx.compose.ui.platform.LocalContext.current
    val appVersion = remember(ctx) {
        runCatching {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "1.2.2"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Archivio Personaggi")
                    Text(
                        text = "Nat20 v$appVersion (Android) • 100% Offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = { showCreateForm = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Outlined.PersonAdd, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nuovo", style = MaterialTheme.typography.labelMedium)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                vault.characters.forEach { char ->
                    val isActive = char.id == vault.activeCharacterId
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectCharacter(char.id)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(char.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${char.species} • ${char.classSummary}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "PF ${char.combat.currentHp}/${char.combat.effectiveMaxHp} • CA ${char.combat.effectiveArmorClass} • ${char.ruleset.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { renamingCharacter = char }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Outlined.Edit, "Rinomina", Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDuplicateCharacter(char.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Outlined.ContentCopy, "Duplica", Modifier.size(18.dp))
                            }
                            if (vault.characters.size > 1) {
                                IconButton(onClick = { deletingCharacter = char }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Outlined.Delete, "Elimina", tint = HpRedDark, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenLevelUp,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Outlined.ArrowUpward, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sali di Livello", style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = onExportActivePdf,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Esporta PDF", style = MaterialTheme.typography.labelMedium)
                    }
                }

                HorizontalDivider()
                Text("Backup & Trasferimento Locale (JSON)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportActiveJson,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Outlined.UploadFile, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Esporta PG", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onExportVaultJson,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Outlined.Archive, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Esporta Tutto", style = MaterialTheme.typography.labelMedium)
                    }
                }
                FilledTonalButton(
                    onClick = onImportJson,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Outlined.Download, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Importa Scheda o Archivio (.json)", style = MaterialTheme.typography.labelMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Chiudi") }
        }
    )
}

@Composable
private fun CreateCharacterDialog(
    onCreate: (name: String, species: String, template: SeedCharacters.NewCharacterTemplate, ruleset: RulesetEdition) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var species by remember { mutableStateOf("") }
    var selectedTemplate by remember { mutableStateOf(SeedCharacters.NewCharacterTemplate.BLANK) }
    var selectedRuleset by remember { mutableStateOf(RulesetEdition.HYBRID_HOMEBREW) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuovo Personaggio") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome Personaggio") },
                    placeholder = { Text("Es. Lyra, Valen...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = species,
                    onValueChange = { species = it },
                    label = { Text("Specie / Razza") },
                    placeholder = { Text("Es. Elfo, Nano, Custom Lineage...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Edizione / Regole", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RulesetEdition.entries.forEach { edition ->
                        FilterChip(
                            selected = selectedRuleset == edition,
                            onClick = { selectedRuleset = edition },
                            label = { Text(edition.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Text("Modello iniziale", style = MaterialTheme.typography.labelLarge)
                SeedCharacters.NewCharacterTemplate.entries.forEach { tpl ->
                    Surface(
                        color = if (selectedTemplate == tpl) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            if (selectedTemplate == tpl) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTemplate = tpl }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(tpl.label, style = MaterialTheme.typography.titleSmall)
                            Text(tpl.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(name, species, selectedTemplate, selectedRuleset) }) {
                Text("Crea")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Indietro") }
        }
    )
}
