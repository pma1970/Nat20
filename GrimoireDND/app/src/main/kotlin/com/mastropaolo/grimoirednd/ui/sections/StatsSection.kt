package com.mastropaolo.grimoirednd.ui.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mastropaolo.grimoirednd.model.*

@Composable
fun StatsSectionContent(
    character: CharacterSheet,
    onRollD20: (title: String, modifier: Int) -> Unit,
    onToggleSaveProf: (Ability) -> Unit,
    onSetSkillProf: (Skill, ProficiencyLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingSaveToggle by remember { mutableStateOf<Ability?>(null) }
    var editingSkillProf by remember { mutableStateOf<Skill?>(null) }

    pendingSaveToggle?.let { ab ->
        val isProf = ab in character.savingThrowProficiencies
        AlertDialog(
            onDismissRequest = { pendingSaveToggle = null },
            title = { Text("Competenza TS — ${ab.nameIt}") },
            text = {
                Text(
                    if (isProf) {
                        "Vuoi rimuovere la competenza nei Tiri Salvezza su ${ab.nameIt} (-${character.proficiencyBonus})?"
                    } else {
                        "Vuoi aggiungere la competenza nei Tiri Salvezza su ${ab.nameIt} (+${character.proficiencyBonus})?"
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onToggleSaveProf(ab)
                    pendingSaveToggle = null
                }) { Text("Conferma") }
            },
            dismissButton = {
                TextButton(onClick = { pendingSaveToggle = null }) { Text("Annulla") }
            }
        )
    }

    editingSkillProf?.let { skill ->
        val currentLevel = character.skillProficiencies[skill] ?: ProficiencyLevel.NONE
        var selectedLevel by remember(skill, currentLevel) { mutableStateOf(currentLevel) }
        val pb = character.proficiencyBonus
        val options = listOf(
            ProficiencyLevel.NONE to "Nessuna (+0)",
            ProficiencyLevel.HALF to "Mezza Competenza (+${pb / 2})",
            ProficiencyLevel.PROFICIENT to "Competenza (+$pb)",
            ProficiencyLevel.EXPERTISE to "Maestria (+${pb * 2})"
        )
        AlertDialog(
            onDismissRequest = { editingSkillProf = null },
            title = { Text("Abilità — ${skill.nameIt}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Seleziona il livello di competenza per evitare modifiche accidentali:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    options.forEach { (lvl, label) ->
                        val isSelected = selectedLevel == lvl
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedLevel = lvl }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RadioButton(selected = isSelected, onClick = { selectedLevel = lvl })
                                Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (selectedLevel != currentLevel) {
                        onSetSkillProf(skill, selectedLevel)
                    }
                    editingSkillProf = null
                }) { Text("Conferma") }
            },
            dismissButton = {
                TextButton(onClick = { editingSkillProf = null }) { Text("Annulla") }
            }
        )
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 6 Ability Scores in 2 rows of 3
        SectionHeader(
            title = "Caratteristiche",
            subtitle = "Tocca una caratteristica per tirare 1d20 + mod"
        )
        val abilities = Ability.entries
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (ab in abilities.take(3)) {
                    AbilityScoreCard(
                        ability = ab,
                        score = character.abilityScore(ab),
                        modifierValue = character.abilityModifier(ab),
                        onClick = { onRollD20("Prova di ${ab.nameIt}", character.abilityModifier(ab)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (ab in abilities.drop(3)) {
                    AbilityScoreCard(
                        ability = ab,
                        score = character.abilityScore(ab),
                        modifierValue = character.abilityModifier(ab),
                        onClick = { onRollD20("Prova di ${ab.nameIt}", character.abilityModifier(ab)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Saving Throws
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tiri Salvezza", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Comp. ${formatSigned(character.proficiencyBonus)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // 2 columns of 3 saving throws
                val leftSaves = listOf(Ability.STR, Ability.DEX, Ability.CON)
                val rightSaves = listOf(Ability.INT, Ability.WIS, Ability.CHA)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        leftSaves.forEach { ab ->
                            SavingThrowRow(
                                ability = ab,
                                isProficient = ab in character.savingThrowProficiencies,
                                bonus = character.savingThrowBonus(ab),
                                onRoll = { onRollD20("TS ${ab.nameIt}", character.savingThrowBonus(ab)) },
                                onToggleProf = { pendingSaveToggle = ab }
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rightSaves.forEach { ab ->
                            SavingThrowRow(
                                ability = ab,
                                isProficient = ab in character.savingThrowProficiencies,
                                bonus = character.savingThrowBonus(ab),
                                onRoll = { onRollD20("TS ${ab.nameIt}", character.savingThrowBonus(ab)) },
                                onToggleProf = { pendingSaveToggle = ab }
                            )
                        }
                    }
                }

                if (character.savingThrowNotes.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = character.savingThrowNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Passives & Senses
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("Valori Passivi & Sensi", style = MaterialTheme.typography.titleMedium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PassiveBadge("Percezione", character.passiveSkill(Skill.PERCEPTION), Modifier.weight(1f))
                    PassiveBadge("Intuizione", character.passiveSkill(Skill.INSIGHT), Modifier.weight(1f))
                    PassiveBadge("Indagare", character.passiveSkill(Skill.INVESTIGATION), Modifier.weight(1f))
                }
                if (character.combat.senses.isNotEmpty()) {
                    Text(
                        text = character.combat.senses.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Skills list
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Abilità", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Pallino = Modifica • Riga = Tira",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
                Skill.entries.forEach { skill ->
                    val prof = character.skillProficiencies[skill] ?: ProficiencyLevel.NONE
                    val bonus = character.skillBonus(skill)
                    SkillRow(
                        skill = skill,
                        proficiency = prof,
                        bonus = bonus,
                        onRoll = { onRollD20(skill.nameIt, bonus) },
                        onCycleProf = { editingSkillProf = skill }
                    )
                }
            }
        }
    }
}

@Composable
private fun AbilityScoreCard(
    ability: Ability,
    score: Int,
    modifierValue: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = ability.shortIt,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = formatSigned(modifierValue),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = score.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SavingThrowRow(
    ability: Ability,
    isProficient: Boolean,
    bonus: Int,
    onRoll: () -> Unit,
    onToggleProf: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onRoll)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleProf),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(
                            if (isProficient) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
            Text(
                text = ability.shortIt,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatSigned(bonus),
                style = MaterialTheme.typography.titleSmall,
                color = if (isProficient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PassiveBadge(label: String, value: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SkillRow(
    skill: Skill,
    proficiency: ProficiencyLevel,
    bonus: Int,
    onRoll: () -> Unit,
    onCycleProf: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onRoll)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Proficiency indicator chip
        val badgeText = when (proficiency) {
            ProficiencyLevel.NONE -> "○"
            ProficiencyLevel.HALF -> "½"
            ProficiencyLevel.PROFICIENT -> "●"
            ProficiencyLevel.EXPERTISE -> "★"
        }
        Surface(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .clickable(onClick = onCycleProf),
            color = if (proficiency != ProficiencyLevel.NONE) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            shape = CircleShape
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (proficiency != ProficiencyLevel.NONE) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = skill.nameIt,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (proficiency != ProficiencyLevel.NONE) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${skill.ability.nameIt} (${skill.ability.shortIt})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = formatSigned(bonus),
                style = MaterialTheme.typography.titleSmall,
                color = if (proficiency != ProficiencyLevel.NONE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Icon(
                Icons.Outlined.Casino,
                contentDescription = "Tira ${skill.nameIt}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) trailing()
    }
}
