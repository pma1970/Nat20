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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mastropaolo.grimoirednd.data.*
import com.mastropaolo.grimoirednd.model.CharacterSheet
import com.mastropaolo.grimoirednd.model.formatSigned
import com.mastropaolo.grimoirednd.ui.theme.*

private enum class CompendiumTab(val label: String, val icon: ImageVector) {
    SPELLS("Incantesimi", Icons.Outlined.AutoAwesome),
    CREATURES("Creature", Icons.Outlined.Pets),
    ITEMS("Oggetti", Icons.Outlined.Inventory2),
    RULES("Regole", Icons.Outlined.Gavel),
    OPTIONS("Opzioni PG", Icons.Outlined.Extension)
}

@Composable
fun CompendiumHubSectionContent(
    spells: List<CompendiumSpell>,
    creatures: List<CompendiumCreature>,
    items: List<CompendiumItem>,
    isLoading: Boolean,
    activeCharacter: CharacterSheet,
    onAddSpellToCharacter: (CompendiumSpell) -> Unit,
    onAddItemToInventory: (CompendiumItem) -> Unit,
    onAddWeaponToAttacks: (CompendiumItem) -> Unit,
    onAddClassOptionToFeatures: (ClassOptionEntry) -> Unit,
    onToggleCondition: (String) -> Unit,
    onRollFormula: (title: String, formula: String) -> Unit,
    onRollD20: (title: String, bonus: Int) -> Unit,
    onTriggerImportCompendiumJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(CompendiumTab.SPELLS) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Unified Sub-Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompendiumTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                val countBadge = when (tab) {
                    CompendiumTab.SPELLS -> if (spells.isNotEmpty()) " (${spells.size})" else ""
                    CompendiumTab.CREATURES -> if (creatures.isNotEmpty()) " (${creatures.size})" else ""
                    CompendiumTab.ITEMS -> if (items.isNotEmpty()) " (${items.size})" else ""
                    CompendiumTab.RULES -> " (${CompendiumExtrasRepository.QUICK_RULES.size})"
                    CompendiumTab.OPTIONS -> " (${CompendiumExtrasRepository.CLASS_OPTIONS.size})"
                }
                FilterChip(
                    selected = selected,
                    onClick = { selectedTab = tab },
                    leadingIcon = { Icon(tab.icon, null, Modifier.size(16.dp)) },
                    label = {
                        Text(
                            "${tab.label}$countBadge",
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedTab) {
                CompendiumTab.SPELLS -> SpellCompendiumSectionContent(
                    spells = spells,
                    isLoading = isLoading,
                    activeCharacter = activeCharacter,
                    onAddSpellToCharacter = onAddSpellToCharacter,
                    onRollFormula = onRollFormula,
                    onRollSpellAttack = onRollD20,
                    onTriggerImportCompendiumJson = onTriggerImportCompendiumJson
                )
                CompendiumTab.CREATURES -> CreaturesCompendiumTab(
                    creatures = creatures,
                    isLoading = isLoading,
                    onRollD20 = onRollD20,
                    onRollFormula = onRollFormula
                )
                CompendiumTab.ITEMS -> ItemsCompendiumTab(
                    items = items,
                    isLoading = isLoading,
                    activeCharacter = activeCharacter,
                    onAddToInventory = onAddItemToInventory,
                    onAddWeaponToAttacks = onAddWeaponToAttacks,
                    onRollFormula = onRollFormula
                )
                CompendiumTab.RULES -> RulesCompendiumTab(
                    activeCharacter = activeCharacter,
                    onToggleCondition = onToggleCondition
                )
                CompendiumTab.OPTIONS -> ClassOptionsCompendiumTab(
                    activeCharacter = activeCharacter,
                    onAddOption = onAddClassOptionToFeatures
                )
            }
        }
    }
}

// =========================================================================
// TAB 2: CREATURE, FORMA SELVATICA (DRUIDO), FAMIGLI & EVOCAZIONI
// =========================================================================

private enum class CreatureMode(val label: String) {
    ALL("Tutte"),
    WILD_SHAPE("Forma Selvatica"),
    FAMILIAR("Famigli"),
    SUMMON("Evocazioni"),
    STEED("Destrieri"),
    POLYMORPH("Polymorph")
}

@Composable
private fun CreaturesCompendiumTab(
    creatures: List<CompendiumCreature>,
    isLoading: Boolean,
    onRollD20: (title: String, bonus: Int) -> Unit,
    onRollFormula: (title: String, formula: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(CreatureMode.WILD_SHAPE) }
    var maxCr by remember { mutableStateOf<Double?>(null) } // e.g. 0.25, 0.5, 1.0, 2.0, 3.0
    var excludeFly by remember { mutableStateOf(false) }
    var excludeSwim by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var typeMenuExpanded by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    LaunchedEffect(showFilters) {
        if (showFilters) listState.animateScrollToItem(0)
    }
    val activeFilterCount = listOf(mode != CreatureMode.ALL, maxCr != null, excludeFly, excludeSwim, selectedType != null).count { it }

    val availableTypes = remember(creatures) {
        creatures.map { it.typeIt }.distinct().sorted()
    }

    val filtered = remember(creatures, searchQuery, mode, maxCr, excludeFly, excludeSwim, selectedType) {
        val q = searchQuery.trim().lowercase()
        creatures.filter { c ->
            val matchesMode = when (mode) {
                CreatureMode.ALL -> true
                CreatureMode.WILD_SHAPE -> "Forma Selvatica" in c.tags
                CreatureMode.FAMILIAR -> "Famiglio" in c.tags
                CreatureMode.SUMMON -> "Evocazione" in c.tags
                CreatureMode.STEED -> "Destriero" in c.tags
                CreatureMode.POLYMORPH -> "Polymorph" in c.tags
            }
            val matchesCr = maxCr == null || c.cr <= maxCr!!
            val matchesFly = !excludeFly || !c.canFly
            val matchesSwim = !excludeSwim || !c.canSwim
            val matchesType = selectedType == null || c.typeIt.equals(selectedType, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                c.name.lowercase().contains(q) ||
                c.nameIt.lowercase().contains(q) ||
                c.typeIt.lowercase().contains(q) ||
                c.tags.any { it.lowercase().contains(q) } ||
                c.traits.any { it.name.lowercase().contains(q) || it.desc.lowercase().contains(q) } ||
                c.actions.any { it.name.lowercase().contains(q) }

            matchesMode && matchesCr && matchesFly && matchesSwim && matchesType && matchesQuery
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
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
                        if (isLoading) "Caricamento..." else "Cerca creatura (${filtered.size}/${creatures.size} • ${mode.label})...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Search, null, Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, "Pulisci", Modifier.size(18.dp))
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
                label = { Text(if (activeFilterCount > 0) "Filtri ($activeFilterCount)" else "Filtri") }
            )
        }

        if (isLoading) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (showFilters) {
                    item(key = "creature_filters_drawer") {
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
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CreatureMode.entries.forEach { m ->
                                        FilterChip(
                                            selected = mode == m,
                                            onClick = {
                                                mode = m
                                                if (m != CreatureMode.ALL) selectedType = null
                                            },
                                            label = { Text(m.label) }
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val crOptions = listOf(
                                        null to "Ogni GS",
                                        0.25 to "GS ≤ 1/4",
                                        0.5 to "GS ≤ 1/2",
                                        1.0 to "GS ≤ 1",
                                        2.0 to "GS ≤ 2",
                                        4.0 to "GS ≤ 4",
                                        8.0 to "GS ≤ 8"
                                    )
                                    crOptions.forEach { (crVal, label) ->
                                        FilterChip(
                                            selected = maxCr == crVal,
                                            onClick = { maxCr = crVal },
                                            label = { Text(label) }
                                        )
                                    }
                                    FilterChip(
                                        selected = excludeFly,
                                        onClick = { excludeFly = !excludeFly },
                                        label = { Text("No Volo") }
                                    )
                                    FilterChip(
                                        selected = excludeSwim,
                                        onClick = { excludeSwim = !excludeSwim },
                                        label = { Text("No Nuoto") }
                                    )
                                    if (mode == CreatureMode.ALL && availableTypes.isNotEmpty()) {
                                        Box {
                                            FilterChip(
                                                selected = selectedType != null,
                                                onClick = { typeMenuExpanded = true },
                                                trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, null, Modifier.size(16.dp)) },
                                                label = { Text(selectedType ?: "Tipo") }
                                            )
                                            DropdownMenu(
                                                expanded = typeMenuExpanded,
                                                onDismissRequest = { typeMenuExpanded = false }
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("Tutti i tipi") },
                                                    onClick = { selectedType = null; typeMenuExpanded = false }
                                                )
                                                availableTypes.forEach { t ->
                                                    DropdownMenuItem(
                                                        text = { Text(t) },
                                                        onClick = { selectedType = t; typeMenuExpanded = false }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    item(key = "creatures_empty") {
                        EmptySectionCard("Nessuna creatura corrisponde ai filtri attuali.")
                    }
                } else {
                    items(filtered, key = { it.id }) { creature ->
                        CreatureStatCard(
                            creature = creature,
                            onRollD20 = onRollD20,
                            onRollFormula = onRollFormula
                        )
                    }
                    item(key = "creatures_srd_footer") {
                        Text(
                            text = "Bestiario offline basato su D&D 5e SRD 5.1 (CC-BY-4.0) + Construct Spirit (Summon Construct).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatureStatCard(
    creature: CompendiumCreature,
    onRollD20: (title: String, bonus: Int) -> Unit,
    onRollFormula: (title: String, formula: String) -> Unit
) {
    var expanded by remember(creature.id) { mutableStateOf(false) }
    var trackedHp by remember(creature.id) { mutableIntStateOf(creature.hitPoints) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 38.dp, minHeight = 30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "GS ${creature.crLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = creature.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${creature.typeIt} ${creature.sizeIt} • CA ${creature.armorClass} • PF ${creature.hitPoints} • ${creature.speedText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (creature.tags.isNotEmpty() && !expanded) {
                Text(
                    text = creature.tags.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp, start = 46.dp)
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

                    // Mini Live HP Tracker for Wild Shape / Summoned Creature!
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "PF Creatura: $trackedHp / ${creature.hitPoints}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (trackedHp > 0) HpGreenDark else HpRedDark
                                )
                                Text(
                                    "CA ${creature.armorClass}" + if (creature.armorNote.isNotBlank()) " (${creature.armorNote})" else "" +
                                        if (creature.hitDice.isNotBlank()) " • DV ${creature.hitDice}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = { trackedHp = (trackedHp - 5).coerceAtLeast(0) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) { Text("-5", style = MaterialTheme.typography.labelSmall) }
                                OutlinedButton(
                                    onClick = { trackedHp = (trackedHp - 1).coerceAtLeast(0) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) { Text("-1", style = MaterialTheme.typography.labelSmall) }
                                OutlinedButton(
                                    onClick = { trackedHp = (trackedHp + 1).coerceAtMost(creature.hitPoints) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) { Text("+1", style = MaterialTheme.typography.labelSmall) }
                                if (trackedHp != creature.hitPoints) {
                                    TextButton(
                                        onClick = { trackedHp = creature.hitPoints },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) { Text("Reset", style = MaterialTheme.typography.labelSmall) }
                                }
                            }
                        }
                    }

                    // 6 Ability Scores Row (clickable to roll ability check!)
                    val stats = listOf(
                        "FOR" to creature.str,
                        "DES" to creature.dex,
                        "COS" to creature.con,
                        "INT" to creature.intl,
                        "SAG" to creature.wis,
                        "CAR" to creature.cha
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        stats.forEach { (label, score) ->
                            val mod = creature.mod(score)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onRollD20("${creature.name} ($label)", mod) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        formatSigned(mod),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text("$score", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    // Details
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Velocità: ${creature.speedText}", style = MaterialTheme.typography.bodySmall)
                        if (creature.senses.isNotBlank()) {
                            Text("Sensi: ${creature.senses}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (creature.resistances.isNotBlank()) {
                            Text("Resistenze: ${creature.resistances}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (creature.immunities.isNotBlank()) {
                            Text("Immunità: ${creature.immunities}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (creature.languages.isNotBlank() && creature.languages != "—") {
                            Text("Linguaggi: ${creature.languages}", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    // Special Traits
                    if (creature.traits.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Tratti Speciali",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            creature.traits.forEach { tr ->
                                Text(
                                    text = "• ${tr.name}: ${tr.desc}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    // Actions with direct dice roll buttons!
                    if (creature.actions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Azioni & Attacchi",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            creature.actions.forEach { act ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(act.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(act.desc, style = MaterialTheme.typography.bodySmall)
                                        if (act.attackBonus != null || act.damageFormula.isNotBlank()) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                act.attackBonus?.let { atk ->
                                                    FilledTonalButton(
                                                        onClick = { onRollD20("${creature.name} — ${act.name}", atk) },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        modifier = Modifier.height(32.dp)
                                                    ) {
                                                        Icon(Icons.Outlined.GpsFixed, null, Modifier.size(14.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("Colpisci ${formatSigned(atk)}", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                                if (act.damageFormula.isNotBlank()) {
                                                    FilledTonalButton(
                                                        onClick = {
                                                            onRollFormula(
                                                                "${creature.name} — ${act.name} (${act.damageTypeIt})",
                                                                act.damageFormula
                                                            )
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        modifier = Modifier.height(32.dp)
                                                    ) {
                                                        Icon(Icons.Outlined.Casino, null, Modifier.size(14.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("Danni ${act.damageFormula}", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 3: OGGETTI MAGICI, ARMI, ARMATURE & ATTREZZATURA
// =========================================================================

@Composable
private fun ItemsCompendiumTab(
    items: List<CompendiumItem>,
    isLoading: Boolean,
    activeCharacter: CharacterSheet,
    onAddToInventory: (CompendiumItem) -> Unit,
    onAddWeaponToAttacks: (CompendiumItem) -> Unit,
    onRollFormula: (title: String, formula: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedKind by remember { mutableStateOf<String?>(null) } // null, MAGIC, WEAPON, ARMOR, GEAR
    var selectedRarity by remember { mutableStateOf<String?>(null) }
    var onlyAttunement by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    LaunchedEffect(showFilters) {
        if (showFilters) listState.animateScrollToItem(0)
    }
    val activeFilterCount = listOf(selectedKind != null, selectedRarity != null, onlyAttunement).count { it }

    val rarities = listOf("Comune", "Non Comune", "Raro", "Molto Raro", "Leggendario")

    val filtered = remember(items, searchQuery, selectedKind, selectedRarity, onlyAttunement) {
        val q = searchQuery.trim().lowercase()
        items.filter { it ->
            val matchesKind = selectedKind == null || it.kind == selectedKind
            val matchesRarity = selectedRarity == null || it.rarityIt.equals(selectedRarity, ignoreCase = true)
            val matchesAttune = !onlyAttunement || it.requiresAttunement
            val matchesQuery = q.isEmpty() ||
                it.name.lowercase().contains(q) ||
                it.nameIt.lowercase().contains(q) ||
                it.categoryIt.lowercase().contains(q) ||
                it.rarityIt.lowercase().contains(q) ||
                it.propertiesIt.lowercase().contains(q) ||
                it.description.lowercase().contains(q)
            matchesKind && matchesRarity && matchesAttune && matchesQuery
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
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
                        if (isLoading) "Caricamento..." else "Cerca oggetto o arma (${filtered.size}/${items.size})...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Search, null, Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, "Pulisci", Modifier.size(18.dp))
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
                label = { Text(if (activeFilterCount > 0) "Filtri ($activeFilterCount)" else "Filtri") }
            )
        }

        if (isLoading) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (showFilters) {
                    item(key = "items_filters_drawer") {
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
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        null to "Tutti",
                                        "MAGIC" to "Oggetti Magici",
                                        "WEAPON" to "Armi",
                                        "ARMOR" to "Armature",
                                        "GEAR" to "Attrezzatura"
                                    ).forEach { (k, label) ->
                                        FilterChip(
                                            selected = selectedKind == k,
                                            onClick = {
                                                selectedKind = k
                                                if (k != null && k != "MAGIC") {
                                                    selectedRarity = null
                                                    onlyAttunement = false
                                                }
                                            },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                                if (selectedKind == null || selectedKind == "MAGIC") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilterChip(
                                            selected = selectedRarity == null && !onlyAttunement,
                                            onClick = { selectedRarity = null; onlyAttunement = false },
                                            label = { Text("Ogni rarità") }
                                        )
                                        rarities.forEach { r ->
                                            FilterChip(
                                                selected = selectedRarity == r,
                                                onClick = { selectedRarity = if (selectedRarity == r) null else r },
                                                label = { Text(r) }
                                            )
                                        }
                                        FilterChip(
                                            selected = onlyAttunement,
                                            onClick = { onlyAttunement = !onlyAttunement },
                                            label = { Text("Richiede Sintonizzazione") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    item(key = "items_empty") {
                        EmptySectionCard("Nessun oggetto corrisponde ai filtri.")
                    }
                } else {
                    items(filtered, key = { it.id }) { item ->
                        ItemCompendiumCard(
                            item = item,
                            characterName = activeCharacter.name,
                            onAddToInventory = { onAddToInventory(item) },
                            onAddWeaponToAttacks = { onAddWeaponToAttacks(item) },
                            onRollFormula = onRollFormula
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemCompendiumCard(
    item: CompendiumItem,
    characterName: String,
    onAddToInventory: () -> Unit,
    onAddWeaponToAttacks: () -> Unit,
    onRollFormula: (title: String, formula: String) -> Unit
) {
    var expanded by remember(item.id) { mutableStateOf(false) }

    val rarityColor = when (item.rarityIt) {
        "Non Comune" -> HpGreenDark
        "Raro" -> TempHpCyan
        "Molto Raro" -> PactViolet
        "Leggendario", "Artefatto" -> GoldHighlight
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (item.kind == "MAGIC") rarityColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        ),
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
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (item.requiresAttunement) {
                            Surface(
                                color = PactViolet.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "SINT.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PactViolet,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    val subLine = buildList {
                        add(item.categoryIt)
                        if (item.rarityIt.isNotBlank()) add(item.rarityIt)
                        if (item.damageFormula.isNotBlank()) add("${item.damageFormula} ${item.damageTypeIt}")
                        if (item.armorClassText.isNotBlank()) add(item.armorClassText)
                        if (item.costText.isNotBlank()) add(item.costText)
                        if (item.weightLb > 0.0) add("${item.weightLb} lb")
                    }.joinToString(" • ")

                    Text(
                        text = subLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.rarityIt.isNotBlank()) rarityColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    if (item.propertiesIt.isNotBlank()) {
                        Text(
                            "Proprietà: ${item.propertiesIt}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (item.description.isNotBlank()) {
                        Text(item.description, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onAddToInventory,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Outlined.Backpack, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Zaino di $characterName")
                        }
                        if (item.kind == "WEAPON" && item.damageFormula.isNotBlank()) {
                            FilledTonalButton(
                                onClick = onAddWeaponToAttacks,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Aggiungi Attacco")
                            }
                            FilledTonalButton(
                                onClick = { onRollFormula("${item.name} (${item.damageTypeIt})", item.damageFormula) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Outlined.Casino, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tira ${item.damageFormula}")
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 4: REGOLE RAPIDE, CONDIZIONI & SCHERMO DEL GIOCATORE
// =========================================================================

@Composable
private fun RulesCompendiumTab(
    activeCharacter: CharacterSheet,
    onToggleCondition: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val rules = CompendiumExtrasRepository.QUICK_RULES
    val filtered = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        rules.filter { r ->
            val matchesCat = selectedCategory == null || r.category == selectedCategory
            val matchesQuery = q.isEmpty() ||
                r.title.lowercase().contains(q) ||
                r.englishName.lowercase().contains(q) ||
                r.summary.lowercase().contains(q) ||
                r.bullets.any { it.lowercase().contains(q) }
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cerca regola o condizione (${filtered.size}/${rules.size})...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Outlined.Search, null, Modifier.size(18.dp)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Outlined.Close, "Pulisci", Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item(key = "rules_cats") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Tutte (${rules.size})") }
                    )
                    CompendiumExtrasRepository.RULE_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
            items(filtered, key = { it.id }) { rule ->
                val isConditionActive = rule.conditionKey != null && rule.conditionKey in activeCharacter.combat.conditions
                var expanded by remember(rule.id) { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (isConditionActive) HpRedDark.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = rule.title + if (rule.englishName.isNotBlank()) " (${rule.englishName})" else "",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (isConditionActive) {
                                        Surface(
                                            color = HpRedDark.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                "ATTIVA",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = HpRedDark,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = rule.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                rule.bullets.forEach { bullet ->
                                    Text("• $bullet", style = MaterialTheme.typography.bodySmall)
                                }
                                rule.conditionKey?.let { condKey ->
                                    FilledTonalButton(
                                        onClick = { onToggleCondition(condKey) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            if (isConditionActive) Icons.Outlined.RemoveCircleOutline else Icons.Outlined.AddCircleOutline,
                                            null,
                                            Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            if (isConditionActive) "Rimuovi \"$condKey\" da ${activeCharacter.name}"
                                            else "Applica \"$condKey\" a ${activeCharacter.name}"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 5: OPZIONI DI CLASSE (INVOCAZIONI, METAMAGIA, TALENTI, STILI, MANOVRE)
// =========================================================================

@Composable
private fun ClassOptionsCompendiumTab(
    activeCharacter: CharacterSheet,
    onAddOption: (ClassOptionEntry) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val knownFeatureNames = remember(activeCharacter.id, activeCharacter.features) {
        activeCharacter.features.map { it.name.trim().lowercase() }.toSet()
    }

    val options = CompendiumExtrasRepository.CLASS_OPTIONS
    val filtered = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        options.filter { opt ->
            val matchesCat = selectedCategory == null || opt.category == selectedCategory
            val matchesQuery = q.isEmpty() ||
                opt.name.lowercase().contains(q) ||
                opt.category.lowercase().contains(q) ||
                opt.sourceClass.lowercase().contains(q) ||
                opt.prerequisite.lowercase().contains(q) ||
                opt.summary.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cerca invocazione, metamagia, talento (${filtered.size}/${options.size})...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Outlined.Search, null, Modifier.size(18.dp)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Outlined.Close, "Pulisci", Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item(key = "options_cats") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Tutte (${options.size})") }
                    )
                    CompendiumExtrasRepository.CLASS_OPTION_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
            items(filtered, key = { it.id }) { opt ->
                val alreadyHas = opt.name.trim().lowercase() in knownFeatureNames ||
                    knownFeatureNames.any { it.contains(opt.name.substringBefore(" (").trim().lowercase()) }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (alreadyHas) HpGreenDark.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    opt.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                val meta = listOfNotNull(
                                    opt.category,
                                    opt.prerequisite.takeIf { it.isNotBlank() }?.let { "Prereq: $it" }
                                ).joinToString(" • ")
                                Text(
                                    meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (alreadyHas) {
                                Icon(Icons.Outlined.CheckCircle, "Già nei Tratti", tint = HpGreenDark, modifier = Modifier.size(20.dp))
                            }
                        }

                        Text(opt.summary, style = MaterialTheme.typography.bodySmall)

                        if (!alreadyHas) {
                            FilledTonalButton(
                                onClick = { onAddOption(opt) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Aggiungi ai Tratti di ${activeCharacter.name}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
