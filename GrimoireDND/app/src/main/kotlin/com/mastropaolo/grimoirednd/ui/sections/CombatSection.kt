package com.mastropaolo.grimoirednd.ui.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
    onSetTempMaxHpBonus: (Int) -> Unit,
    onSetTempAcBonus: (Int, String) -> Unit,
    onToggleInspiration: () -> Unit,
    onSetConcentration: (String?) -> Unit,
    onToggleCondition: (String) -> Unit,
    onSetExhaustion: (Int) -> Unit,
    onSetFiendishResilience: (String) -> Unit,
    onConvertSlotToSp: (Int) -> Unit,
    onCreateSlotFromSp: (Int) -> Unit,
    onChargeBastion: (Int) -> Unit,
    onRollBastionWard: (Int) -> Unit,
    onSetDeathSaves: (Int, Int) -> Unit,
    onRollDeathSave: () -> Unit,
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
    var showTempAcDialog by remember { mutableStateOf(false) }
    var showConditionsDialog by remember { mutableStateOf(false) }
    var showExhaustionDialog by remember { mutableStateOf(false) }
    var showFiendishDialog by remember { mutableStateOf(false) }
    var showFontOfMagicDialog by remember { mutableStateOf(false) }
    var showBastionDialog by remember { mutableStateOf(false) }
    val combat = character.combat
    val effMaxHp = combat.effectiveMaxHp
    val hpRatio = if (effMaxHp > 0) combat.currentHp.toFloat() / effMaxHp.toFloat() else 0f
    val hpColor = when {
        hpRatio > 0.5f -> HpGreenDark
        hpRatio > 0.25f -> HpAmberDark
        else -> HpRedDark
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Core Vitals Row: AC (tappable for Mage Armor / Shield / Haste!), Initiative, Speed, Inspiration
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val acSubtitle = when {
                combat.tempAcBonus != 0 && combat.tempAcLabel.isNotBlank() ->
                    "${formatSigned(combat.tempAcBonus)} ${combat.tempAcLabel}"
                combat.tempAcBonus != 0 ->
                    "Base ${combat.armorClass} (${formatSigned(combat.tempAcBonus)})"
                else -> "Tocca: bonus CA"
            }
            VitalTile(
                label = "CA",
                value = combat.effectiveArmorClass.toString(),
                subtitle = acSubtitle,
                highlighted = combat.tempAcBonus != 0,
                onClick = { showTempAcDialog = true },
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
                    Column(modifier = Modifier.weight(1f)) {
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
                        if (combat.tempMaxHpBonus > 0) {
                            Surface(
                                color = HpGreenDark.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { showHpCustomDialog = true }
                            ) {
                                Text(
                                    "+${combat.tempMaxHpBonus} Max",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HpGreenDark,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            "${combat.currentHp} / $effMaxHp",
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
                        modifier = Modifier.weight(1.3f).height(36.dp)
                    ) {
                        Text("Danno/Cura", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }

                // Dedicated always-visible Temporary HP bar!
                Surface(
                    color = if (combat.tempHp > 0) TempHpCyan.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (combat.tempHp > 0) TempHpCyan.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showHpCustomDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Security,
                                contentDescription = null,
                                tint = TempHpCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    "PF Temporanei",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (combat.tempHp > 0) TempHpCyan else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "Assorbiti prima dei PF reali",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { onSetTempHp((combat.tempHp - 1).coerceAtLeast(0)) },
                                enabled = combat.tempHp > 0,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Outlined.Remove, "Riduci PF Temp", Modifier.size(16.dp))
                            }
                            Text(
                                "+${combat.tempHp}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (combat.tempHp > 0) TempHpCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { onSetTempHp(combat.tempHp + 1) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Outlined.Add, "Aumenta PF Temp", Modifier.size(16.dp))
                            }
                            FilledTonalButton(
                                onClick = { showHpCustomDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Imposta", style = MaterialTheme.typography.labelSmall)
                            }
                        }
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
                    FilterChip(
                        selected = combat.exhaustionLevel > 0,
                        onClick = { showExhaustionDialog = true },
                        label = {
                            Text(
                                if (combat.exhaustionLevel > 0) "Indebolimento ${combat.exhaustionLevel}/6"
                                else "Indebolimento"
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.BatteryAlert, null, Modifier.size(16.dp)) }
                    )
                }

                // Quick Class Actions Strip (Dark One's Blessing, Fiendish Resilience, Font of Magic, Bastion of Law)
                val showQuickClassBar = character.hasDarkOnesBlessing ||
                    character.hasFiendishResilience ||
                    character.hasFontOfMagic ||
                    character.hasBastionOfLaw
                if (showQuickClassBar) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (character.hasDarkOnesBlessing) {
                            val dobTemp = character.darkOnesBlessingTempHp
                            FilledTonalButton(
                                onClick = { onSetTempHp(maxOf(combat.tempHp, dobTemp)) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Outlined.LocalFireDepartment, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("+$dobTemp PF Temp (Dark One)", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (character.hasFiendishResilience) {
                            OutlinedButton(
                                onClick = { showFiendishDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Outlined.Shield, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (combat.fiendishResilienceType.isNotBlank()) "Resilienza: ${combat.fiendishResilienceType}"
                                    else "Scegli Fiendish Resilience",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        if (character.hasFontOfMagic) {
                            FilledTonalButton(
                                onClick = { showFontOfMagicDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Font of Magic (SP ↔ Slot)", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (character.hasBastionOfLaw) {
                            val wardDice = character.resources.firstOrNull {
                                it.name.contains("Bastion of Law", ignoreCase = true)
                            }?.current ?: 0
                            OutlinedButton(
                                onClick = { showBastionDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Outlined.Security, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (wardDice > 0) "Bastion of Law (${wardDice}d8)" else "Bastion of Law",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                // Death Saves (shown automatically when HP == 0 or any saves marked)
                if (combat.currentHp == 0 || combat.deathSaveSuccesses > 0 || combat.deathSaveFailures > 0) {
                    val isStabilized = combat.deathSaveSuccesses >= 3
                    val isDead = combat.deathSaveFailures >= 3
                    val statusColor = when {
                        isDead -> HpRedDark
                        isStabilized -> HpGreenDark
                        else -> HpAmberDark
                    }
                    val statusLabel = when {
                        isDead -> "3 FALLIMENTI"
                        isStabilized -> "STABILIZZATO"
                        else -> "A TERRA (0 PF)"
                    }
                    Surface(
                        color = statusColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("TS Morte", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Surface(
                                        color = statusColor.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            statusLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (combat.deathSaveSuccesses > 0 || combat.deathSaveFailures > 0) {
                                    TextButton(
                                        onClick = { onSetDeathSaves(0, 0) },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Azzera", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    DeathSavePips("Succ.", combat.deathSaveSuccesses, HpGreenDark) { n ->
                                        onSetDeathSaves(n, combat.deathSaveFailures)
                                    }
                                    DeathSavePips("Fall.", combat.deathSaveFailures, HpRedDark) { n ->
                                        onSetDeathSaves(combat.deathSaveSuccesses, n)
                                    }
                                }
                                FilledTonalButton(
                                    onClick = onRollDeathSave,
                                    enabled = combat.currentHp == 0 && !isStabilized && !isDead
                                ) {
                                    Icon(Icons.Outlined.Casino, null, Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Tira 1d20")
                                }
                            }
                        }
                    }
                }

                // Defenses
                if (combat.defenses.isNotEmpty() || combat.fiendishResilienceType.isNotBlank()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Resistenze & Difese",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (combat.fiendishResilienceType.isNotBlank()) {
                            Text(
                                "• Fiendish Resilience attiva: Resistenza a ${combat.fiendishResilienceType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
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
            baseMaxHp = combat.maxHp,
            currentTempHp = combat.tempHp,
            currentTempMaxHpBonus = combat.tempMaxHpBonus,
            onDismiss = { showHpCustomDialog = false },
            onApplyDelta = { delta ->
                onAdjustHp(delta)
                showHpCustomDialog = false
            },
            onSetTemp = { temp ->
                onSetTempHp(temp)
                showHpCustomDialog = false
            },
            onSetTempMaxBonus = { bonus ->
                onSetTempMaxHpBonus(bonus)
                showHpCustomDialog = false
            }
        )
    }

    if (showTempAcDialog) {
        TempAcBonusDialog(
            baseAc = combat.armorClass,
            baseAcNote = combat.armorClassNote,
            currentBonus = combat.tempAcBonus,
            currentLabel = combat.tempAcLabel,
            onApply = { bonus, label ->
                onSetTempAcBonus(bonus, label)
                showTempAcDialog = false
            },
            onDismiss = { showTempAcDialog = false }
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

    if (showExhaustionDialog) {
        com.mastropaolo.grimoirednd.ui.dialogs.ExhaustionDialog(
            currentLevel = combat.exhaustionLevel,
            ruleset = character.ruleset,
            onSelectLevel = onSetExhaustion,
            onDismiss = { showExhaustionDialog = false }
        )
    }

    if (showFiendishDialog) {
        com.mastropaolo.grimoirednd.ui.dialogs.FiendishResilienceDialog(
            currentType = combat.fiendishResilienceType,
            onSelect = onSetFiendishResilience,
            onDismiss = { showFiendishDialog = false }
        )
    }

    if (showFontOfMagicDialog) {
        com.mastropaolo.grimoirednd.ui.dialogs.FontOfMagicDialog(
            character = character,
            onConvertSlotToSp = onConvertSlotToSp,
            onCreateSlotFromSp = onCreateSlotFromSp,
            onDismiss = { showFontOfMagicDialog = false }
        )
    }

    if (showBastionDialog) {
        com.mastropaolo.grimoirednd.ui.dialogs.BastionOfLawDialog(
            character = character,
            onChargeWard = onChargeBastion,
            onRollWardDice = onRollBastionWard,
            onDismiss = { showBastionDialog = false }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HpCustomDialog(
    currentHp: Int,
    baseMaxHp: Int,
    currentTempHp: Int,
    currentTempMaxHpBonus: Int,
    onDismiss: () -> Unit,
    onApplyDelta: (Int) -> Unit,
    onSetTemp: (Int) -> Unit,
    onSetTempMaxBonus: (Int) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var tempText by remember { mutableStateOf(currentTempHp.toString()) }
    var maxBonusText by remember { mutableStateOf(currentTempMaxHpBonus.toString()) }
    val effMax = baseMaxHp + currentTempMaxHpBonus

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gestione PF ($currentHp / $effMax)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                Text("PF Temporanei", style = MaterialTheme.typography.labelLarge, color = TempHpCyan)
                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Valore PF Temporanei (non si sommano in 5e)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(onClick = { onSetTemp(15) }) {
                        Text("+15 (Dark One's Blessing)")
                    }
                    OutlinedButton(onClick = { onSetTemp(25) }) {
                        Text("+25 (Armor of Agathys 5°)")
                    }
                    if (currentTempHp > 0) {
                        OutlinedButton(onClick = { onSetTemp(0) }) { Text("Azzera (0)") }
                    }
                    FilledTonalButton(onClick = { onSetTemp(tempText.toIntOrNull() ?: 0) }) {
                        Text("Imposta")
                    }
                }

                HorizontalDivider()
                Text("Bonus PF Massimi Temporanei (es. Aid)", style = MaterialTheme.typography.labelLarge, color = HpGreenDark)
                OutlinedTextField(
                    value = maxBonusText,
                    onValueChange = { maxBonusText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Bonus PF Max (Base $baseMaxHp)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(5, 10, 15, 20).forEach { preset ->
                        FilterChip(
                            selected = currentTempMaxHpBonus == preset,
                            onClick = { onSetTempMaxBonus(preset) },
                            label = { Text("+$preset") }
                        )
                    }
                    if (currentTempMaxHpBonus > 0) {
                        OutlinedButton(onClick = { onSetTempMaxBonus(0) }) { Text("Azzera") }
                    }
                    FilledTonalButton(onClick = { onSetTempMaxBonus(maxBonusText.toIntOrNull() ?: 0) }) {
                        Text("Applica")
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
private fun TempAcBonusDialog(
    baseAc: Int,
    baseAcNote: String,
    currentBonus: Int,
    currentLabel: String,
    onApply: (bonus: Int, label: String) -> Unit,
    onDismiss: () -> Unit
) {
    var bonus by remember { mutableIntStateOf(currentBonus) }
    var label by remember { mutableStateOf(currentLabel) }
    val effectiveAc = (baseAc + bonus).coerceAtLeast(1)

    val presets = listOf(
        "Mage Armor" to 3,
        "Haste" to 2,
        "Shield" to 5,
        "Copertura ½" to 2,
        "Copertura ¾" to 5
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Classe Armatura Temporanea") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Text("CA Base: $baseAc", style = MaterialTheme.typography.labelMedium)
                            if (baseAcNote.isNotBlank()) {
                                Text(baseAcNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                            }
                        }
                        Text(
                            "CA $effectiveAc",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text("Incantesimi / Effetti Rapidi (tocca per sommare)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { (presetName, delta) ->
                        val active = label.contains(presetName, ignoreCase = true)
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active) {
                                    bonus -= delta
                                    label = label.split(" + ")
                                        .filterNot { it.equals(presetName, ignoreCase = true) }
                                        .joinToString(" + ")
                                } else {
                                    bonus += delta
                                    label = listOfNotNull(label.ifBlank { null }, presetName).joinToString(" + ")
                                }
                            },
                            label = { Text("$presetName (+$delta)") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bonus totale CA:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilledTonalIconButton(onClick = { bonus-- }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Remove, null, Modifier.size(16.dp))
                        }
                        Text(formatSigned(bonus), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        FilledTonalIconButton(onClick = { bonus++ }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Etichetta (es. Mage Armor, Scudo...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onApply(bonus, label) }) { Text("Applica") }
        },
        dismissButton = {
            Row {
                if (bonus != 0) {
                    TextButton(onClick = { onApply(0, "") }) { Text("Ripristina Base") }
                }
                TextButton(onClick = onDismiss) { Text("Annulla") }
            }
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
