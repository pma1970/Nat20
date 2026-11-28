package com.mastropaolo.grimoirednd.ui.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mastropaolo.grimoirednd.model.*
import com.mastropaolo.grimoirednd.ui.theme.*

private val COMMON_CONDITIONS = listOf(
    "Avvelenato", "Accecato", "Affascinato", "Assordato", "Afferrato",
    "Incapacitato", "Invisibile", "Paralizzato", "Pietrificato",
    "Prono", "Spaventato", "Stordito", "Trattenuto", "Privo di sensi"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CombatSectionContent(
    character: CharacterSheet,
    onAdjustHp: (Int) -> Unit,
    onSetTempHp: (Int) -> Unit,
    onToggleInspiration: () -> Unit,
    onSetConcentration: (String?) -> Unit,
    onToggleCondition: (String) -> Unit,
    onSetDeathSaves: (Int, Int) -> Unit,
    onRollD20: (title: String, mod: Int) -> Unit,
    onRollFormula: (title: String, formula: String) -> Unit,
    onAdjustResource: (String, Int) -> Unit,
    onAddAttack: () -> Unit,
    onEditAttack: (AttackAction) -> Unit,
    onAddResource: () -> Unit,
    onEditResource: (ClassResource) -> Unit,
    modifier: Modifier = Modifier
) {
    var showHpCustomDialog by remember { mutableStateOf(false) }
    var showConditionsDialog by remember { mutableStateOf(false) }
    val combat = character.combat
    val hpRatio = if (combat.maxHp > 0) combat.currentHp.toFloat() / combat.maxHp.toFloat() else 0f
    val hpColor = when {
        hpRatio > 0.5f -> HpGreenDark
        hpRatio > 0.25f -> HpAmberDark
        else -> HpRedDark
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Core Vitals Row: AC, Initiative, Speed, Inspiration
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VitalTile(
                label = "CA",
                value = combat.armorClass.toString(),
                subtitle = combat.armorClassNote.ifBlank { "Difesa" },
                modifier = Modifier.weight(1f)
            )
            VitalTile(
                label = "Iniziativa",
                value = formatSigned(character.initiativeBonus),
                subtitle = "Tocca: tira",
                highlighted = true,
                onClick = { onRollD20("Iniziativa", character.initiativeBonus) },
                modifier = Modifier.weight(1f)
            )
            VitalTile(
                label = "Velocità",
                value = combat.speedText.substringBefore(" "),
                subtitle = combat.speedText.substringAfter(" ", "ft."),
                modifier = Modifier.weight(1f)
            )
            VitalTile(
                label = "Ispirazione",
                value = if (character.heroicInspiration) "★" else "☆",
                subtitle = if (character.heroicInspiration) "Attiva" else "No",
                highlighted = character.heroicInspiration,
                onClick = onToggleInspiration,
                modifier = Modifier.weight(1f)
            )
        }

        // HP & Temp HP Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Punti Ferita", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Dadi Vita: ${character.hitDiceAvailable}/${character.totalLevel} (${character.hitDiceSummary})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (combat.tempHp > 0) {
                            Surface(
                                color = TempHpCyan.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { showHpCustomDialog = true }
                            ) {
                                Text(
                                    "+${combat.tempHp} Temp",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TempHpCyan,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            "${combat.currentHp} / ${combat.maxHp}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = hpColor
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { hpRatio.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = hpColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )

                // Quick damage / heal buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickHpChip("-5", HpRedDark, Modifier.weight(1f)) { onAdjustHp(-5) }
                    QuickHpChip("-1", HpRedDark, Modifier.weight(1f)) { onAdjustHp(-1) }
                    QuickHpChip("+1", HpGreenDark, Modifier.weight(1f)) { onAdjustHp(+1) }
                    QuickHpChip("+5", HpGreenDark, Modifier.weight(1f)) { onAdjustHp(+5) }
                    FilledTonalButton(
                        onClick = { showHpCustomDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.weight(1.4f).height(36.dp)
                    ) {
                        Text("Danno / Temp", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }

                // Concentration & Conditions strip
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!combat.concentratingOn.isNullOrBlank()) {
                        InputChip(
                            selected = true,
                            onClick = { onSetConcentration(null) },
                            label = { Text("Conc: ${combat.concentratingOn}", maxLines = 1) },
                            leadingIcon = { Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(16.dp)) },
                            trailingIcon = { Icon(Icons.Outlined.Close, "Termina", Modifier.size(15.dp)) }
                        )
                    }
                    combat.conditions.forEach { cond ->
                        InputChip(
                            selected = true,
                            onClick = { onToggleCondition(cond) },
                            label = { Text(cond) },
                            trailingIcon = { Icon(Icons.Outlined.Close, null, Modifier.size(15.dp)) }
                        )
                    }
                    AssistChip(
                        onClick = { showConditionsDialog = true },
                        label = { Text("Condizioni / Conc.") },
                        leadingIcon = { Icon(Icons.Outlined.Shield, null, Modifier.size(16.dp)) }
                    )
                }

                // Death Saves (shown clearly when HP == 0 or any saves marked)
                if (combat.currentHp == 0 || combat.deathSaveSuccesses > 0 || combat.deathSaveFailures > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TS Morte", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            DeathSavePips("Succ.", combat.deathSaveSuccesses, HpGreenDark) { n ->
                                onSetDeathSaves(n, combat.deathSaveFailures)
                            }
                            DeathSavePips("Fall.", combat.deathSaveFailures, HpRedDark) { n ->
                                onSetDeathSaves(combat.deathSaveSuccesses, n)
                            }
                        }
                    }
                }

                // Defenses
                if (combat.defenses.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Resistenze & Difese",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        combat.defenses.forEach { def ->
                            Text("• $def", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Attacks & Cantrips
        SectionHeader(
            title = "Attacchi & Trucchetti",
            subtitle = "Tocca Colpire o Danni per lanciare i dadi",
            trailing = {
                FilledTonalIconButton(onClick = onAddAttack) {
                    Icon(Icons.Outlined.Add, contentDescription = "Aggiungi attacco")
                }
            }
        )

        if (character.attacks.isEmpty()) {
            EmptySectionCard("Nessun attacco configurato. Premi + per aggiungerne uno.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                character.attacks.forEach { attack ->
                    AttackCard(
                        attack = attack,
                        onRollHit = { onRollFormula("${attack.name} (Colpire)", attack.hitBonus) },
                        onRollDamage = { onRollFormula("${attack.name} (Danni)", attack.damage) },
                        onEdit = { onEditAttack(attack) }
                    )
                }
            }
        }

        // Class Resources & Limited Uses
        SectionHeader(
            title = "Risorse & Usi Limitati",
            subtitle = "Punti Stregoneria, Invocazioni, Cariche & Homebrew",
            trailing = {
                FilledTonalIconButton(onClick = onAddResource) {
                    Icon(Icons.Outlined.Add, contentDescription = "Aggiungi risorsa")
                }
            }
        )

        if (character.resources.isEmpty()) {
            EmptySectionCard("Nessuna risorsa tracciata. Premi + per aggiungerne una personalizzata.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                character.resources.forEach { res ->
                    ResourceCard(
                        resource = res,
                        onDecrement = { onAdjustResource(res.id, -1) },
                        onIncrement = { onAdjustResource(res.id, +1) },
                        onEdit = { onEditResource(res) }
                    )
                }
            }
        }
    }

    if (showHpCustomDialog) {
        HpCustomDialog(
            currentHp = combat.currentHp,
            maxHp = combat.maxHp,
            currentTempHp = combat.tempHp,
            onDismiss = { showHpCustomDialog = false },
            onApplyDelta = { delta ->
                onAdjustHp(delta)
                showHpCustomDialog = false
            },
            onSetTemp = { temp ->
                onSetTempHp(temp)
                showHpCustomDialog = false
            }
        )
    }

    if (showConditionsDialog) {
        ConditionsAndConcentrationDialog(
            activeConditions = combat.conditions,
            concentratingOn = combat.concentratingOn.orEmpty(),
            onToggleCondition = onToggleCondition,
            onSetConcentration = onSetConcentration,
            onDismiss = { showConditionsDialog = false }
        )
    }
}

@Composable
private fun VitalTile(
    label: String,
    value: String,
    subtitle: String,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickHpChip(
    text: String,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = tint.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelLarge, color = tint)
        }
    }
}

@Composable
private fun DeathSavePips(
    label: String,
    count: Int,
    color: androidx.compose.ui.graphics.Color,
    onChange: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        for (i in 1..3) {
            val filled = i <= count
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (filled) color else MaterialTheme.colorScheme.surfaceContainerHighest)
                    .clickable { onChange(if (filled && i == count) i - 1 else i) }
            )
        }
    }
}

@Composable
private fun AttackCard(
    attack: AttackAction,
    onRollHit: () -> Unit,
    onRollDamage: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(attack.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        attack.category.label + if (attack.damageType.isNotBlank()) " • ${attack.damageType}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Modifica", modifier = Modifier.size(18.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Roll Hit Button
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onRollHit)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Colpire", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(attack.hitBonus, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }

                // Roll Damage Button
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onRollDamage)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Danni", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(attack.damage, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (attack.notes.isNotBlank()) {
                Text(
                    attack.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResourceCard(
    resource: ClassResource,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Full-width readable title row (no truncation!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = resource.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        val isReactionRes = resource.description.contains("reazione", ignoreCase = true)
                        val isBonusRes = resource.description.contains("azione bonus", ignoreCase = true)
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                resource.recovery.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                        if (isBonusRes) {
                            Surface(
                                color = TempHpCyan.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "AZIONE BONUS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TempHpCyan,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        if (isReactionRes) {
                            Surface(
                                color = HpAmberDark.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "REAZIONE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HpAmberDark,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            listOfNotNull(
                                resource.category.ifBlank { null },
                                resource.recovery.label
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Modifica", modifier = Modifier.size(17.dp))
                }
            }

            // Second row: Visual pips on left + Counter controls on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (resource.max in 1..12) {
                    FlowRow(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 1..resource.max) {
                            val filled = i <= resource.current
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (filled) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerHighest
                                    )
                                    .clickable {
                                        if (filled) onDecrement() else onIncrement()
                                    }
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = onDecrement,
                        enabled = resource.current > 0,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Usa", modifier = Modifier.size(16.dp))
                    }
                    Text(
                        "${resource.current}/${resource.max}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (resource.current > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalIconButton(
                        onClick = onIncrement,
                        enabled = resource.current < resource.max,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Recupera", modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (resource.description.isNotBlank()) {
                Text(
                    resource.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HpCustomDialog(
    currentHp: Int,
    maxHp: Int,
    currentTempHp: Int,
    onDismiss: () -> Unit,
    onApplyDelta: (Int) -> Unit,
    onSetTemp: (Int) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var tempText by remember { mutableStateOf(currentTempHp.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gestione PF ($currentHp / $maxHp)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Quantità danno o cura") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { amountText.toIntOrNull()?.let { onApplyDelta(-it) } },
                        colors = ButtonDefaults.buttonColors(containerColor = HpRedDark),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Subisci Danno")
                    }
                    Button(
                        onClick = { amountText.toIntOrNull()?.let { onApplyDelta(+it) } },
                        colors = ButtonDefaults.buttonColors(containerColor = HpGreenDark),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cura PF")
                    }
                }
                HorizontalDivider()
                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("PF Temporanei (es. 15 per Dark One's Blessing)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSetTemp(15) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+15 Temp")
                    }
                    FilledTonalButton(
                        onClick = { onSetTemp(tempText.toIntOrNull() ?: 0) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Imposta Temp")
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
private fun ConditionsAndConcentrationDialog(
    activeConditions: List<String>,
    concentratingOn: String,
    onToggleCondition: (String) -> Unit,
    onSetConcentration: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    var concText by remember { mutableStateOf(concentratingOn) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Concentrazione & Condizioni") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = concText,
                    onValueChange = { concText = it },
                    label = { Text("Incantesimo in concentrazione") },
                    placeholder = { Text("Es. Haste, Darkness, Fly...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { onSetConcentration(concText) }) {
                        Text("Imposta Conc.")
                    }
                    if (concentratingOn.isNotBlank()) {
                        OutlinedButton(onClick = {
                            concText = ""
                            onSetConcentration(null)
                        }) {
                            Text("Rimuovi")
                        }
                    }
                }
                HorizontalDivider()
                Text("Condizioni attive", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    COMMON_CONDITIONS.forEach { cond ->
                        FilterChip(
                            selected = cond in activeConditions,
                            onClick = { onToggleCondition(cond) },
                            label = { Text(cond, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Fatto") }
        }
    )
}

@Composable
fun EmptySectionCard(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    }
}
