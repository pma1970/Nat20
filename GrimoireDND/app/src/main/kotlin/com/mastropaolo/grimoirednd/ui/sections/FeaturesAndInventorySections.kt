package com.mastropaolo.grimoirednd.ui.sections

import androidx.compose.foundation.BorderStroke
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
import com.mastropaolo.grimoirednd.ui.theme.GoldHighlight
import com.mastropaolo.grimoirednd.ui.theme.HpAmberDark
import com.mastropaolo.grimoirednd.ui.theme.HpRedDark
import java.util.Locale

@Composable
fun FeaturesSectionContent(
    character: CharacterSheet,
    onAddFeature: () -> Unit,
    onEditFeature: (FeatureTrait) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<FeatureCategory?>(null) }
    var search by remember { mutableStateOf("") }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "Capacità, Tratti & Talenti",
            subtitle = "Classe, Invocazioni, Metamagia, Specie & Homebrew",
            trailing = {
                FilledTonalIconButton(onClick = onAddFeature) {
                    Icon(Icons.Outlined.Add, contentDescription = "Aggiungi tratto")
                }
            }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Cerca capacità, talento o homebrew...") },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("Tutti (${character.features.size})") }
            )
            FeatureCategory.entries.forEach { cat ->
                val count = character.features.count { it.category == cat }
                if (count > 0 || cat == FeatureCategory.HOMEBREW) {
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text("${cat.label} ($count)") }
                    )
                }
            }
        }

        val filtered = character.features.filter { f ->
            val matchCat = selectedCategory == null || f.category == selectedCategory
            val matchQuery = search.isBlank() ||
                f.name.contains(search, ignoreCase = true) ||
                f.description.contains(search, ignoreCase = true) ||
                f.source.contains(search, ignoreCase = true)
            matchCat && matchQuery
        }

        if (filtered.isEmpty()) {
            EmptySectionCard("Nessun tratto trovato. Premi + per aggiungere capacità di classe o regole homebrew.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filtered.forEach { feat ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(feat.name, style = MaterialTheme.typography.titleMedium)
                                    val meta = listOfNotNull(
                                        feat.category.label,
                                        feat.source.ifBlank { null },
                                        feat.actionType.ifBlank { null }
                                    ).joinToString(" • ")
                                    Text(
                                        meta,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onEditFeature(feat) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Modifica", modifier = Modifier.size(18.dp))
                                }
                            }
                            if (feat.description.isNotBlank()) {
                                Text(feat.description, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Proficiencies & Languages Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Competenze & Linguaggi", style = MaterialTheme.typography.titleMedium)
                val prof = character.proficiencies
                if (prof.armor.isNotBlank()) ProfLine("Armature", prof.armor)
                if (prof.weapons.isNotBlank()) ProfLine("Armi", prof.weapons)
                if (prof.tools.isNotBlank()) ProfLine("Strumenti", prof.tools)
                if (prof.languages.isNotBlank()) ProfLine("Linguaggi", prof.languages)
            }
        }
    }
}

@Composable
private fun ProfLine(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("$label:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private enum class InventoryFilter(val label: String) {
    ALL("Tutti"),
    EQUIPPED("Equipaggiati"),
    ATTUNED("Sintonizzati")
}

@Composable
fun InventoryAndNotesSectionContent(
    character: CharacterSheet,
    onEditCoins: () -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (InventoryItem) -> Unit,
    onAdjustItemQty: (String, Int) -> Unit,
    onEditNotes: () -> Unit,
    onAddJournalEntry: () -> Unit,
    onEditJournalEntry: (CampaignJournalEntry) -> Unit,
    onToggleJournalCompleted: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val inv = character.inventory
    var itemFilter by remember { mutableStateOf(InventoryFilter.ALL) }
    var journalFilter by remember { mutableStateOf<JournalCategory?>(null) }
    val carried = inv.totalWeightLb
    val maxCarry = character.encumberedLimitLb.coerceAtLeast(1.0)
    val weightRatio = (carried / maxCarry).toFloat().coerceIn(0f, 1f)
    val weightColor = when {
        carried > maxCarry -> HpRedDark
        carried > maxCarry * 0.85 -> HpAmberDark
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Coins Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onEditCoins)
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
                    Text("Borsello & Monete", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tocca per modificare",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoinPill("CP", inv.cp, Modifier.weight(1f))
                    CoinPill("SP", inv.sp, Modifier.weight(1f))
                    CoinPill("EP", inv.ep, Modifier.weight(1f))
                    CoinPill("GP", inv.gp, Modifier.weight(1f), highlight = true)
                    CoinPill("PP", inv.pp, Modifier.weight(1f))
                }
            }
        }

        // Weight / Encumbrance Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Ingombro & Peso", style = MaterialTheme.typography.titleSmall)
                    Text(
                        String.format(Locale.US, "%.1f / %.0f lb.", carried, maxCarry),
                        style = MaterialTheme.typography.titleSmall,
                        color = weightColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { weightRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = weightColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
                Text(
                    String.format(Locale.US, "Spingere/Trascinare/Sollevare: %.0f lb.", character.pushDragLiftLb),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Equipment List + Attunement Counter & Filters
        SectionHeader(
            title = "Equipaggiamento (${inv.items.size})",
            subtitle = "Sintonizzazione Oggetti Magici: ${character.attunedItemCount} / 3",
            trailing = {
                FilledTonalIconButton(onClick = onAddItem) {
                    Icon(Icons.Outlined.Add, contentDescription = "Aggiungi oggetto")
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            InventoryFilter.entries.forEach { flt ->
                val count = when (flt) {
                    InventoryFilter.ALL -> inv.items.size
                    InventoryFilter.EQUIPPED -> inv.items.count { it.equipped }
                    InventoryFilter.ATTUNED -> character.attunedItemCount
                }
                FilterChip(
                    selected = itemFilter == flt,
                    onClick = { itemFilter = flt },
                    label = {
                        Text(
                            if (flt == InventoryFilter.ATTUNED) "${flt.label} ($count/3)"
                            else "${flt.label} ($count)"
                        )
                    }
                )
            }
        }

        val displayedItems = when (itemFilter) {
            InventoryFilter.ALL -> inv.items
            InventoryFilter.EQUIPPED -> inv.items.filter { it.equipped }
            InventoryFilter.ATTUNED -> inv.items.filter { it.attuned }
        }

        if (displayedItems.isEmpty()) {
            EmptySectionCard(
                if (inv.items.isEmpty()) "Zaino vuoto. Premi + per aggiungere oggetti o equipaggiamento magico."
                else "Nessun oggetto corrisponde al filtro selezionato."
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                displayedItems.forEach { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    if (item.equipped) {
                                        Text("• Eq", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    if (item.attuned) {
                                        Text("• Sint.", style = MaterialTheme.typography.labelSmall, color = GoldHighlight)
                                    }
                                }
                                val totalW = item.weightLb * item.quantity
                                val weightStr = if (totalW > 0.0) String.format(Locale.US, "%.1f lb.", totalW) else "Peso trascurabile"
                                Text(
                                    weightStr + if (item.notes.isNotBlank()) " • ${item.notes}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(onClick = { onAdjustItemQty(item.id, -1) }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Outlined.Remove, null, Modifier.size(16.dp))
                                }
                                Text(
                                    "x${item.quantity}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onAdjustItemQty(item.id, +1) }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onEditItem(item) }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Outlined.Edit, null, Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Structured Campaign Journal (Sessions, NPCs, Quests)
        SectionHeader(
            title = "Diario di Campagna (${character.journalEntries.size})",
            subtitle = "Appunti di sessione, PNG incontrati e Missioni attive",
            trailing = {
                FilledTonalIconButton(onClick = onAddJournalEntry) {
                    Icon(Icons.Outlined.Add, contentDescription = "Nuova voce diario")
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = journalFilter == null,
                onClick = { journalFilter = null },
                label = { Text("Tutti (${character.journalEntries.size})") }
            )
            JournalCategory.entries.forEach { cat ->
                val count = character.journalEntries.count { it.category == cat }
                FilterChip(
                    selected = journalFilter == cat,
                    onClick = { journalFilter = if (journalFilter == cat) null else cat },
                    label = { Text("${cat.label} ($count)") }
                )
            }
        }

        val filteredJournal = character.journalEntries.filter {
            journalFilter == null || it.category == journalFilter
        }
        if (filteredJournal.isEmpty()) {
            EmptySectionCard("Nessuna voce nel diario. Premi + per aggiungere una Sessione, un PNG o una Missione.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredJournal.forEach { entry ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (entry.category == JournalCategory.QUEST) {
                                Checkbox(
                                    checked = entry.completed,
                                    onCheckedChange = { onToggleJournalCompleted(entry.id) },
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            entry.category.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                if (entry.dateLabel.isNotBlank()) {
                                    Text(entry.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                if (entry.content.isNotBlank()) {
                                    Text(entry.content, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            IconButton(onClick = { onEditJournalEntry(entry) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Modifica voce", modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }

        // Backstory & Session Notes
        SectionHeader(
            title = "Storia & Appunti Rapidi",
            trailing = {
                FilledTonalIconButton(onClick = onEditNotes) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Modifica note")
                }
            }
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (character.profile.sessionNotes.isNotBlank()) {
                    Text("Appunti Rapidi", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(character.profile.sessionNotes, style = MaterialTheme.typography.bodyMedium)
                }
                if (character.profile.backstory.isNotBlank()) {
                    if (character.profile.sessionNotes.isNotBlank()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    Text("Storia Personale", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(character.profile.backstory, style = MaterialTheme.typography.bodyMedium)
                }
                if (character.profile.sessionNotes.isBlank() && character.profile.backstory.isBlank()) {
                    Text(
                        "Nessuna nota salvata. Tocca la matita per scrivere appunti di campagna o il background.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CoinPill(label: String, value: Int, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Surface(
        modifier = modifier,
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value.toString(),
                style = MaterialTheme.typography.titleSmall,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
