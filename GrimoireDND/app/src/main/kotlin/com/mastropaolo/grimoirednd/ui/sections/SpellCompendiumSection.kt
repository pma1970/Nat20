package com.mastropaolo.grimoirednd.ui.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mastropaolo.grimoirednd.data.CompendiumSpell
import com.mastropaolo.grimoirednd.data.SpellCompendiumRepository
import com.mastropaolo.grimoirednd.model.CharacterSheet
import com.mastropaolo.grimoirednd.model.formatSigned
import com.mastropaolo.grimoirednd.ui.theme.HpAmberDark
import com.mastropaolo.grimoirednd.ui.theme.HpGreenDark
import com.mastropaolo.grimoirednd.ui.theme.PactViolet
import com.mastropaolo.grimoirednd.ui.theme.TempHpCyan

@Composable
fun SpellCompendiumSectionContent(
    spells: List<CompendiumSpell>,
    isLoading: Boolean,
    activeCharacter: CharacterSheet,
    onAddSpellToCharacter: (CompendiumSpell) -> Unit,
    onRollFormula: (title: String, formula: String) -> Unit,
    onRollSpellAttack: (title: String, bonus: Int) -> Unit,
    onTriggerImportCompendiumJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf<String?>(null) } // null = all
    var onlyCharacterClasses by remember { mutableStateOf(false) }
    var selectedLevel by remember { mutableStateOf<Int?>(null) } // null = all, 0..9
    var selectedSchool by remember { mutableStateOf<String?>(null) }
    var onlyBonusActions by remember { mutableStateOf(false) }
    var onlyReactions by remember { mutableStateOf(false) }
    var onlyRituals by remember { mutableStateOf(false) }
    var onlyConcentration by remember { mutableStateOf(false) }
    var schoolMenuExpanded by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(showFilters) {
        if (showFilters) {
            listState.animateScrollToItem(0)
        }
    }

    val activeFilterCount = listOf(
        selectedClass != null || onlyCharacterClasses,
        selectedLevel != null,
        selectedSchool != null,
        onlyBonusActions,
        onlyReactions,
        onlyRituals,
        onlyConcentration
    ).count { it }

    val characterClasses = remember(activeCharacter.id, activeCharacter.classes, activeCharacter.spellcasting?.classLabel) {
        SpellCompendiumRepository.matchingCompendiumClasses(activeCharacter)
    }

    val knownSpellNames = remember(activeCharacter.id, activeCharacter.spellcasting?.spells) {
        activeCharacter.spellcasting?.spells
            ?.map { it.name.trim().lowercase() }
            ?.toSet()
            ?: emptySet()
    }

    val hasActiveFilters = searchQuery.isNotBlank() ||
        selectedClass != null ||
        onlyCharacterClasses ||
        selectedLevel != null ||
        selectedSchool != null ||
        onlyBonusActions ||
        onlyReactions ||
        onlyRituals ||
        onlyConcentration

    val filteredSpells = remember(
        spells,
        searchQuery,
        selectedClass,
        onlyCharacterClasses,
        characterClasses,
        selectedLevel,
        selectedSchool,
        onlyBonusActions,
        onlyReactions,
        onlyRituals,
        onlyConcentration
    ) {
        val q = searchQuery.trim().lowercase()
        spells.filter { sp ->
            val matchesQuery = q.isEmpty() ||
                sp.name.lowercase().contains(q) ||
                sp.nameIt.lowercase().contains(q) ||
                sp.schoolIt.lowercase().contains(q) ||
                sp.damageTypeIt.lowercase().contains(q) ||
                sp.descriptionIt.lowercase().contains(q) ||
                sp.descriptionEn.lowercase().contains(q) ||
                sp.higherLevelEn.lowercase().contains(q) ||
                sp.classesIt.any { it.lowercase().contains(q) }

            val matchesClass = when {
                onlyCharacterClasses && characterClasses.isNotEmpty() ->
                    sp.classesIt.any { it in characterClasses }
                selectedClass != null ->
                    selectedClass in sp.classesIt
                else -> true
            }

            val matchesLevel = selectedLevel == null || sp.level == selectedLevel
            val matchesSchool = selectedSchool == null || sp.schoolIt.equals(selectedSchool, ignoreCase = true)
            val matchesBonus = !onlyBonusActions || sp.isBonusAction
            val matchesReaction = !onlyReactions || sp.isReaction
            val matchesRitual = !onlyRituals || sp.ritual
            val matchesConc = !onlyConcentration || sp.concentration

            matchesQuery && matchesClass && matchesLevel && matchesSchool &&
                matchesBonus && matchesReaction && matchesRitual && matchesConc
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Compact Single-Row Search + Collapsible Filters Toggle + Import JSON
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        if (isLoading) "Caricamento..." else "Cerca incantesimo (${filteredSpells.size}/${spells.size})...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Search, null, Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, "Pulisci ricerca", Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = showFilters || activeFilterCount > 0,
                onClick = { showFilters = !showFilters },
                leadingIcon = { Icon(Icons.Outlined.Tune, null, Modifier.size(16.dp)) },
                label = {
                    Text(
                        if (activeFilterCount > 0) "Filtri ($activeFilterCount)" else "Filtri",
                        maxLines = 1
                    )
                }
            )
            FilledTonalIconButton(onClick = onTriggerImportCompendiumJson) {
                Icon(Icons.Outlined.UploadFile, contentDescription = "Importa incantesimi JSON", modifier = Modifier.size(18.dp))
            }
        }

        // Spell List (with filters scrolling smoothly inside the LazyColumn when expanded!)
        if (isLoading) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator()
                    Text("Caricamento Compendio...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (showFilters) {
                    item(key = "spell_filters_drawer") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Row 1: Class Filter Chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilterChip(
                                        selected = selectedClass == null && !onlyCharacterClasses,
                                        onClick = {
                                            selectedClass = null
                                            onlyCharacterClasses = false
                                        },
                                        label = { Text("Tutte le classi") }
                                    )
                                    if (characterClasses.isNotEmpty()) {
                                        val pgLabel = characterClasses.sorted().joinToString("/")
                                        FilterChip(
                                            selected = onlyCharacterClasses,
                                            onClick = {
                                                onlyCharacterClasses = !onlyCharacterClasses
                                                if (onlyCharacterClasses) selectedClass = null
                                            },
                                            leadingIcon = {
                                                Icon(Icons.Outlined.Person, null, Modifier.size(16.dp))
                                            },
                                            label = { Text("Solo ${activeCharacter.name} ($pgLabel)") }
                                        )
                                    }
                                    SpellCompendiumRepository.ALL_CLASSES_IT.forEach { cls ->
                                        FilterChip(
                                            selected = !onlyCharacterClasses && selectedClass == cls,
                                            onClick = {
                                                onlyCharacterClasses = false
                                                selectedClass = if (selectedClass == cls) null else cls
                                            },
                                            label = { Text(cls) }
                                        )
                                    }
                                }

                                // Row 2: Level Filters
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilterChip(
                                        selected = selectedLevel == null,
                                        onClick = { selectedLevel = null },
                                        label = { Text("Tutti i liv.") }
                                    )
                                    for (lvl in 0..9) {
                                        FilterChip(
                                            selected = selectedLevel == lvl,
                                            onClick = { selectedLevel = if (selectedLevel == lvl) null else lvl },
                                            label = { Text(if (lvl == 0) "Trucchetti" else "${lvl}°") }
                                        )
                                    }
                                }

                                // Row 3: School, Action Tags & Reset
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box {
                                        FilterChip(
                                            selected = selectedSchool != null,
                                            onClick = { schoolMenuExpanded = true },
                                            leadingIcon = { Icon(Icons.Outlined.AutoFixHigh, null, Modifier.size(16.dp)) },
                                            trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, null, Modifier.size(16.dp)) },
                                            label = { Text(selectedSchool ?: "Scuola") }
                                        )
                                        DropdownMenu(
                                            expanded = schoolMenuExpanded,
                                            onDismissRequest = { schoolMenuExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Tutte le scuole") },
                                                onClick = {
                                                    selectedSchool = null
                                                    schoolMenuExpanded = false
                                                }
                                            )
                                            SpellCompendiumRepository.ALL_SCHOOLS_IT.forEach { school ->
                                                DropdownMenuItem(
                                                    text = { Text(school) },
                                                    onClick = {
                                                        selectedSchool = school
                                                        schoolMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    FilterChip(
                                        selected = onlyBonusActions,
                                        onClick = {
                                            onlyBonusActions = !onlyBonusActions
                                            if (onlyBonusActions) onlyReactions = false
                                        },
                                        label = { Text("Azione Bonus") }
                                    )
                                    FilterChip(
                                        selected = onlyReactions,
                                        onClick = {
                                            onlyReactions = !onlyReactions
                                            if (onlyReactions) onlyBonusActions = false
                                        },
                                        label = { Text("Reazione") }
                                    )
                                    FilterChip(
                                        selected = onlyRituals,
                                        onClick = { onlyRituals = !onlyRituals },
                                        label = { Text("Rituale [R]") }
                                    )
                                    FilterChip(
                                        selected = onlyConcentration,
                                        onClick = { onlyConcentration = !onlyConcentration },
                                        label = { Text("Concentrazione [C]") }
                                    )

                                    if (hasActiveFilters) {
                                        AssistChip(
                                            onClick = {
                                                searchQuery = ""
                                                selectedClass = null
                                                onlyCharacterClasses = false
                                                selectedLevel = null
                                                selectedSchool = null
                                                onlyBonusActions = false
                                                onlyReactions = false
                                                onlyRituals = false
                                                onlyConcentration = false
                                            },
                                            leadingIcon = { Icon(Icons.Outlined.FilterAltOff, null, Modifier.size(16.dp)) },
                                            label = { Text("Reset") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (filteredSpells.isEmpty()) {
                    item(key = "spells_empty") {
                        EmptySectionCard(
                            "Nessun incantesimo corrisponde ai filtri selezionati. Tocca \"Filtri\" per modificare o azzerare la ricerca."
                        )
                    }
                } else {
                    items(filteredSpells, key = { it.id.ifBlank { it.name } }) { spell ->
                        val alreadyKnown = spell.name.trim().lowercase() in knownSpellNames
                        CompendiumSpellCard(
                            spell = spell,
                            activeCharacter = activeCharacter,
                            alreadyKnown = alreadyKnown,
                            onAddToCharacter = { onAddSpellToCharacter(spell) },
                            onRollFormula = onRollFormula,
                            onRollSpellAttack = onRollSpellAttack
                        )
                    }

                    item(key = "srd_attribution_footer") {
                        Text(
                            text = "Compendio offline: include i 319 incantesimi ufficiali del System Reference Document 5.1 (Wizards of the Coast, licenza CC-BY-4.0) e gli incantesimi delle schede precaricate.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp, start = 4.dp, end = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompendiumSpellCard(
    spell: CompendiumSpell,
    activeCharacter: CharacterSheet,
    alreadyKnown: Boolean,
    onAddToCharacter: () -> Unit,
    onRollFormula: (title: String, formula: String) -> Unit,
    onRollSpellAttack: (title: String, bonus: Int) -> Unit
) {
    var expanded by remember(spell.id) { mutableStateOf(false) }

    val borderColor = when {
        alreadyKnown -> HpGreenDark.copy(alpha = 0.5f)
        spell.isBonusAction -> TempHpCyan.copy(alpha = 0.55f)
        spell.isReaction -> HpAmberDark.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Level badge
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (spell.level == 0) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (spell.level == 0) "T" else "${spell.level}°",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (spell.level == 0) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = spell.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (spell.isBonusAction) {
                                CompendiumBadge("BONUS", TempHpCyan)
                            } else if (spell.isReaction) {
                                CompendiumBadge("REAZ.", HpAmberDark)
                            }
                            if (spell.concentration) {
                                CompendiumBadge("C", PactViolet)
                            }
                            if (spell.ritual) {
                                CompendiumBadge("R", MaterialTheme.colorScheme.secondary)
                            }
                        }

                        val metaSummary = buildList {
                            if (spell.schoolIt.isNotBlank()) add(spell.schoolIt)
                            add(spell.castingTimeLabel)
                            if (spell.range.isNotBlank()) add(spell.range)
                            if (spell.damageFormula.isNotBlank()) {
                                val dmgPart = if (spell.damageTypeIt.isNotBlank()) {
                                    "${spell.damageFormula} ${spell.damageTypeIt}"
                                } else {
                                    spell.damageFormula
                                }
                                add(dmgPart)
                            }
                        }.joinToString(" • ")

                        Text(
                            text = metaSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (alreadyKnown) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = "Già nel Grimorio",
                            tint = HpGreenDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(
                        if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (expanded) "Chiudi" else "Espandi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (spell.classesIt.isNotEmpty() && !expanded) {
                Text(
                    text = spell.classesIt.joinToString(", "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp, start = 38.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Detailed Properties Grid
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${spell.levelLabel} • ${spell.schoolIt.ifBlank { "Magia" }}" +
                                    if (spell.ritual) " (Rituale)" else "",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Tempo: ${spell.castingTimeLabel}  |  Gittata: ${spell.range.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Componenti: ${spell.components.ifBlank { "-" }}  |  Durata: ${spell.duration}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (spell.material.isNotBlank()) {
                                Text(
                                    text = "Materiali: ${spell.material}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (spell.classesIt.isNotEmpty()) {
                                Text(
                                    text = "Classi: ${spell.classesIt.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (spell.saveOrAttack.isNotBlank() || spell.damageTypeIt.isNotBlank()) {
                                val combatLine = buildList {
                                    if (spell.saveOrAttack.contains("Attacco", ignoreCase = true)) {
                                        add("${spell.saveOrAttack} (${formatSigned(activeCharacter.spellAttackBonus())} con ${activeCharacter.name})")
                                    } else if (spell.saveOrAttack.isNotBlank()) {
                                        add("Tiro Salvezza: ${spell.saveOrAttack} (CD ${activeCharacter.spellSaveDc()} con ${activeCharacter.name})")
                                    }
                                    if (spell.damageFormula.isNotBlank() || spell.damageTypeIt.isNotBlank()) {
                                        add("Effetto: ${listOf(spell.damageFormula, spell.damageTypeIt).filter { it.isNotBlank() }.joinToString(" ")}")
                                    }
                                }.joinToString(" • ")
                                Text(
                                    text = combatLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Italian summary (when available from character sheets)
                    if (spell.descriptionIt.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Sintesi rapida (IT)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = spell.descriptionIt,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    // Full official SRD rules text
                    if (spell.descriptionEn.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (spell.descriptionIt.isNotBlank()) "Testo completo (${spell.source})" else "Descrizione (${spell.source})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = spell.descriptionEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // At Higher Levels
                    if (spell.higherLevelEn.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Ai Livelli Superiori",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = spell.higherLevelEn,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    // Action Buttons Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (alreadyKnown) {
                            OutlinedButton(
                                onClick = onAddToCharacter,
                                enabled = false,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.Check, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Già nel Grimorio di ${activeCharacter.name}")
                            }
                        } else {
                            Button(
                                onClick = onAddToCharacter,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Aggiungi a ${activeCharacter.name}")
                            }
                        }

                        if (spell.saveOrAttack.contains("Attacco", ignoreCase = true)) {
                            FilledTonalButton(
                                onClick = {
                                    onRollSpellAttack(
                                        "Attacco: ${spell.name}",
                                        activeCharacter.spellAttackBonus()
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.GpsFixed, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Attacco ${formatSigned(activeCharacter.spellAttackBonus())}")
                            }
                        }

                        if (spell.damageFormula.isNotBlank()) {
                            FilledTonalButton(
                                onClick = {
                                    onRollFormula(
                                        "${spell.name}${if (spell.damageTypeIt.isNotBlank()) " (${spell.damageTypeIt})" else ""}",
                                        spell.damageFormula
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.Casino, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tira ${spell.damageFormula}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompendiumBadge(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}
