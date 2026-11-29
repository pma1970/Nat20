package com.mastropaolo.grimoirednd.ui

import android.app.Activity
import android.net.Uri
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.mastropaolo.grimoirednd.data.PdfSheetExporter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mastropaolo.grimoirednd.R
import com.mastropaolo.grimoirednd.data.ClassOptionEntry
import com.mastropaolo.grimoirednd.data.CompendiumItem
import com.mastropaolo.grimoirednd.data.CompendiumSpell
import com.mastropaolo.grimoirednd.data.SeedCharacters
import com.mastropaolo.grimoirednd.model.*
import com.mastropaolo.grimoirednd.ui.dialogs.*
import com.mastropaolo.grimoirednd.ui.sections.*
import com.mastropaolo.grimoirednd.ui.theme.*

private enum class PhoneTab(val label: String, val icon: ImageVector) {
    STATS("Scheda", Icons.Outlined.Badge),
    COMBAT("Azione", Icons.Outlined.Shield),
    SPELLS("Magia", Icons.Outlined.AutoAwesome),
    FEATURES("Tratti", Icons.AutoMirrored.Outlined.MenuBook),
    INVENTORY("Zaino", Icons.Outlined.Backpack)
}

private enum class TabletTab(val label: String, val icon: ImageVector) {
    TABLETOP("Tavolo", Icons.Outlined.Dashboard),
    SPELLS("Grimorio", Icons.Outlined.AutoAwesome),
    COMPENDIUM("Compendio", Icons.Outlined.AutoStories),
    FEATURES("Tratti", Icons.AutoMirrored.Outlined.MenuBook),
    INVENTORY("Zaino & Storia", Icons.Outlined.Backpack),
    MAPS("Mappe", Icons.Outlined.Map)
}

private enum class PhoneOverlay { NONE, MAPS, COMPENDIUM }

private enum class ExportTarget { SINGLE_CHARACTER, FULL_VAULT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrimoireApp(viewModel: GrimoireViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val character = state.activeCharacter
    val context = LocalContext.current

    var pendingExportTarget by remember { mutableStateOf(ExportTarget.SINGLE_CHARACTER) }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            val payload = when (pendingExportTarget) {
                ExportTarget.SINGLE_CHARACTER -> viewModel.exportActiveCharacterJson()
                ExportTarget.FULL_VAULT -> viewModel.exportFullVaultJson()
            }
            if (payload != null) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payload.toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                }
            }.onSuccess { text ->
                if (!text.isNullOrBlank()) {
                    viewModel.importFromJson(text)
                }
            }
        }
    }

    var pendingImportMapUri by remember { mutableStateOf<Uri?>(null) }
    val importMapLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            pendingImportMapUri = uri
        }
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        val active = state.activeCharacter
        if (uri != null && active != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    PdfSheetExporter.exportToStream(active, out)
                }
            }
        }
    }

    val importCompendiumLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                }
            }.onSuccess { text ->
                if (!text.isNullOrBlank()) {
                    viewModel.importCompendiumSpellsJson(text)
                }
            }
        }
    }

    // Apply Keep Screen On flag dynamically to the Activity window
    DisposableEffect(state.vault.keepScreenOn) {
        val window = (context as? Activity)?.window
        if (state.vault.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    GrimoireDnDTheme(
        darkTheme = state.vault.darkTheme,
        accent = character?.accent ?: CharacterAccent.CRIMSON_FIEND
    ) {
        if (!state.isLoaded || character == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@GrimoireDnDTheme
        }

        GrimoireMainScreen(
            state = state,
            character = character,
            onToggleTheme = viewModel::toggleDarkTheme,
            onToggleKeepScreenOn = viewModel::toggleKeepScreenOn,
            onSelectCharacter = viewModel::selectCharacter,
            onCreateCharacter = viewModel::createCharacter,
            onRenameCharacter = viewModel::renameCharacter,
            onDuplicateCharacter = viewModel::duplicateCharacter,
            onDeleteCharacter = viewModel::deleteCharacter,
            onUpdateCharacter = { updated -> viewModel.updateActiveCharacter("Scheda aggiornata") { updated } },
            onAdjustHp = viewModel::adjustHp,
            onSetTempHp = viewModel::setTempHp,
            onSetTempMaxHpBonus = viewModel::setTempMaxHpBonus,
            onSetTempAcBonus = viewModel::setTempAcBonus,
            onToggleInspiration = viewModel::toggleInspiration,
            onSetConcentration = viewModel::setConcentration,
            onRollConcentrationCheck = viewModel::rollConcentrationCheck,
            onDismissConcentrationPrompt = viewModel::dismissConcentrationPrompt,
            onToggleCondition = viewModel::toggleCondition,
            onSetExhaustion = viewModel::setExhaustionLevel,
            onSetFiendishResilience = viewModel::setFiendishResilience,
            onConvertSlotToSp = viewModel::convertSlotToSorceryPoints,
            onCreateSlotFromSp = viewModel::createSlotFromSorceryPoints,
            onChargeBastion = viewModel::chargeBastionOfLaw,
            onRollBastionWard = viewModel::rollBastionOfLawWard,
            onLevelUp = viewModel::levelUpClass,
            onSaveJournalEntry = viewModel::saveJournalEntry,
            onToggleJournalCompleted = viewModel::toggleJournalCompleted,
            onDeleteJournalEntry = viewModel::deleteJournalEntry,
            onSetDeathSaves = viewModel::setDeathSaves,
            onRollDeathSave = viewModel::rollDeathSave,
            onToggleSaveProf = viewModel::toggleSavingThrowProficiency,
            onSetSkillProf = viewModel::setSkillProficiency,
            onAdjustResource = viewModel::adjustResource,
            onSaveResource = viewModel::saveResource,
            onDeleteResource = viewModel::deleteResource,
            onTogglePactSlot = viewModel::togglePactSlot,
            onToggleStandardSlot = viewModel::toggleStandardSlot,
            onCastSpell = viewModel::castSpell,
            onToggleSpellPrepared = viewModel::toggleSpellPrepared,
            onSaveSpell = viewModel::saveSpell,
            onDeleteSpell = viewModel::deleteSpell,
            onSaveSpellcasting = { sc -> viewModel.updateActiveCharacter("Slot magia aggiornati") { it.copy(spellcasting = sc) } },
            onSaveAttack = viewModel::saveAttack,
            onDeleteAttack = viewModel::deleteAttack,
            onSaveFeature = viewModel::saveFeature,
            onDeleteFeature = viewModel::deleteFeature,
            onSaveItem = viewModel::saveInventoryItem,
            onDeleteItem = viewModel::deleteInventoryItem,
            onAdjustItemQty = viewModel::adjustItemQuantity,
            onUpdateCoins = viewModel::updateCoins,
            onUpdateNotes = viewModel::updateNotes,
            onShortRest = viewModel::performShortRest,
            onLongRest = viewModel::performLongRest,
            onChangeRollMode = viewModel::setRollMode,
            onRollD20 = viewModel::rollD20,
            onRollFormula = viewModel::rollFormula,
            onRollCustomDice = viewModel::rollCustomDice,
            onDismissRollBanner = viewModel::clearRollBanner,
            onClearStatusMessage = viewModel::clearStatusMessage,
            onTriggerExportSingle = {
                pendingExportTarget = ExportTarget.SINGLE_CHARACTER
                val safeName = character.name.lowercase().replace(Regex("[^a-z0-9]+"), "_")
                exportLauncher.launch("scheda_${safeName}.json")
            },
            onTriggerExportPdf = {
                val safeName = character.name.lowercase().replace(Regex("[^a-z0-9]+"), "_")
                exportPdfLauncher.launch("scheda_${safeName}.pdf")
            },
            onTriggerExportVault = {
                pendingExportTarget = ExportTarget.FULL_VAULT
                exportLauncher.launch("nat20_archivio_dnd.json")
            },
            onTriggerImport = {
                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onSelectMap = viewModel::selectMap,
            onSetPartyLocation = viewModel::setPartyLocation,
            onAddMapPin = viewModel::addMapPin,
            onDeleteMapPin = viewModel::deleteMapPin,
            onTriggerImportMap = {
                importMapLauncher.launch(arrayOf("image/*"))
            },
            onRenameMap = viewModel::renameMap,
            onDeleteCustomMap = viewModel::deleteCustomMap,
            onAddCompendiumSpell = viewModel::addCompendiumSpellToActiveCharacter,
            onAddCompendiumItem = viewModel::addCompendiumItemToInventory,
            onAddCompendiumWeapon = viewModel::addCompendiumWeaponToAttacks,
            onAddClassOption = viewModel::addClassOptionToFeatures,
            onTriggerImportCompendium = {
                importCompendiumLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            }
        )

        pendingImportMapUri?.let { uri ->
            ImportMapNameDialog(
                onConfirm = { mapName, subtitle ->
                    viewModel.importCustomMap(uri, mapName, subtitle)
                    pendingImportMapUri = null
                },
                onDismiss = { pendingImportMapUri = null }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrimoireMainScreen(
    state: GrimoireUiState,
    character: CharacterSheet,
    onToggleTheme: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onSelectCharacter: (String) -> Unit,
    onCreateCharacter: (String, String, SeedCharacters.NewCharacterTemplate, RulesetEdition) -> Unit,
    onRenameCharacter: (String, String) -> Unit,
    onDuplicateCharacter: (String) -> Unit,
    onDeleteCharacter: (String) -> Unit,
    onUpdateCharacter: (CharacterSheet) -> Unit,
    onAdjustHp: (Int) -> Unit,
    onSetTempHp: (Int) -> Unit,
    onSetTempMaxHpBonus: (Int) -> Unit,
    onSetTempAcBonus: (Int, String) -> Unit,
    onToggleInspiration: () -> Unit,
    onSetConcentration: (String?) -> Unit,
    onRollConcentrationCheck: () -> Unit,
    onDismissConcentrationPrompt: () -> Unit,
    onToggleCondition: (String) -> Unit,
    onSetExhaustion: (Int) -> Unit,
    onSetFiendishResilience: (String) -> Unit,
    onConvertSlotToSp: (Int) -> Unit,
    onCreateSlotFromSp: (Int) -> Unit,
    onChargeBastion: (Int) -> Unit,
    onRollBastionWard: (Int) -> Unit,
    onLevelUp: (Int, Int, Boolean) -> Unit,
    onSaveJournalEntry: (CampaignJournalEntry) -> Unit,
    onToggleJournalCompleted: (String) -> Unit,
    onDeleteJournalEntry: (String) -> Unit,
    onSetDeathSaves: (Int, Int) -> Unit,
    onRollDeathSave: () -> Unit,
    onToggleSaveProf: (Ability) -> Unit,
    onSetSkillProf: (Skill, ProficiencyLevel) -> Unit,
    onAdjustResource: (String, Int) -> Unit,
    onSaveResource: (ClassResource) -> Unit,
    onDeleteResource: (String) -> Unit,
    onTogglePactSlot: (Int) -> Unit,
    onToggleStandardSlot: (Int, Int) -> Unit,
    onCastSpell: (SpellEntry, Boolean, Int) -> Unit,
    onToggleSpellPrepared: (String) -> Unit,
    onSaveSpell: (SpellEntry) -> Unit,
    onDeleteSpell: (String) -> Unit,
    onSaveSpellcasting: (SpellcastingProfile) -> Unit,
    onSaveAttack: (AttackAction) -> Unit,
    onDeleteAttack: (String) -> Unit,
    onSaveFeature: (FeatureTrait) -> Unit,
    onDeleteFeature: (String) -> Unit,
    onSaveItem: (InventoryItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onAdjustItemQty: (String, Int) -> Unit,
    onUpdateCoins: (Int, Int, Int, Int, Int) -> Unit,
    onUpdateNotes: (String, String) -> Unit,
    onShortRest: (Int, Int) -> Unit,
    onLongRest: () -> Unit,
    onChangeRollMode: (RollMode) -> Unit,
    onRollD20: (String, Int) -> Unit,
    onRollFormula: (String, String) -> Unit,
    onRollCustomDice: (Int, Int, Int) -> Unit,
    onDismissRollBanner: () -> Unit,
    onClearStatusMessage: () -> Unit,
    onTriggerExportSingle: () -> Unit,
    onTriggerExportPdf: () -> Unit,
    onTriggerExportVault: () -> Unit,
    onTriggerImport: () -> Unit,
    onSelectMap: (String) -> Unit,
    onSetPartyLocation: (String, Float, Float, String) -> Unit,
    onAddMapPin: (String, String, String, Float, Float, Boolean) -> Unit,
    onDeleteMapPin: (String, String) -> Unit,
    onTriggerImportMap: () -> Unit,
    onRenameMap: (String, String, String) -> Unit,
    onDeleteCustomMap: (String) -> Unit,
    onAddCompendiumSpell: (CompendiumSpell) -> Unit,
    onAddCompendiumItem: (CompendiumItem) -> Unit,
    onAddCompendiumWeapon: (CompendiumItem) -> Unit,
    onAddClassOption: (ClassOptionEntry) -> Unit,
    onTriggerImportCompendium: () -> Unit
) {
    var phoneTab by remember { mutableStateOf(PhoneTab.COMBAT) }
    var phoneOverlay by remember { mutableStateOf(PhoneOverlay.NONE) }
    var tabletTab by remember { mutableStateOf(TabletTab.TABLETOP) }

    // Modals state
    var showVaultDialog by remember { mutableStateOf(false) }
    var showDiceDialog by remember { mutableStateOf(false) }
    var showRestDialog by remember { mutableStateOf(false) }
    var showEditCharacterDialog by remember { mutableStateOf(false) }
    var showEditSpellcastingDialog by remember { mutableStateOf(false) }
    var showEditCoinsDialog by remember { mutableStateOf(false) }
    var showEditNotesDialog by remember { mutableStateOf(false) }
    var showLevelUpDialog by remember { mutableStateOf(false) }

    var editingAttack by remember { mutableStateOf<Pair<Boolean, AttackAction?>>(false to null) }
    var editingResource by remember { mutableStateOf<Pair<Boolean, ClassResource?>>(false to null) }
    var editingSpell by remember { mutableStateOf<Pair<Boolean, SpellEntry?>>(false to null) }
    var editingFeature by remember { mutableStateOf<Pair<Boolean, FeatureTrait?>>(false to null) }
    var editingItem by remember { mutableStateOf<Pair<Boolean, InventoryItem?>>(false to null) }
    var editingJournal by remember { mutableStateOf<Pair<Boolean, CampaignJournalEntry?>>(false to null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            onClearStatusMessage()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTabletExpanded = maxWidth >= 840.dp
        val isTabletCompact = maxWidth >= 600.dp && maxWidth < 840.dp
        val isTablet = isTabletExpanded || isTabletCompact

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.clickable { showVaultDialog = true }
                        ) {
                            Surface(
                                color = Color(0xFF131419),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_nat20_foreground),
                                    contentDescription = "Nat20 — Cambia personaggio",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        character.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(Icons.Outlined.ExpandMore, null, Modifier.size(18.dp))
                                }
                                Text(
                                    "${character.species} • ${character.classSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        if (!isTablet) {
                            IconButton(
                                onClick = {
                                    phoneOverlay = if (phoneOverlay == PhoneOverlay.COMPENDIUM) {
                                        PhoneOverlay.NONE
                                    } else {
                                        PhoneOverlay.COMPENDIUM
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.AutoStories,
                                    contentDescription = "Compendio Incantesimi",
                                    tint = if (phoneOverlay == PhoneOverlay.COMPENDIUM) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        LocalContentColor.current
                                    }
                                )
                            }
                            IconButton(
                                onClick = {
                                    phoneOverlay = if (phoneOverlay == PhoneOverlay.MAPS) {
                                        PhoneOverlay.NONE
                                    } else {
                                        PhoneOverlay.MAPS
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.Map,
                                    contentDescription = "Mappe",
                                    tint = if (phoneOverlay == PhoneOverlay.MAPS) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        LocalContentColor.current
                                    }
                                )
                            }
                        }
                        IconButton(onClick = { showDiceDialog = true }) {
                            Icon(Icons.Outlined.Casino, contentDescription = "Lancia dadi")
                        }
                        IconButton(onClick = { showRestDialog = true }) {
                            Icon(Icons.Outlined.Bedtime, contentDescription = "Riposo")
                        }
                        IconButton(onClick = { showEditCharacterDialog = true }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Modifica scheda")
                        }
                        IconButton(onClick = onToggleKeepScreenOn) {
                            Icon(
                                Icons.Outlined.Lightbulb,
                                contentDescription = "Schermo sempre acceso",
                                tint = if (state.vault.keepScreenOn) GoldHighlight else LocalContentColor.current.copy(alpha = 0.65f)
                            )
                        }
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                if (state.vault.darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = "Cambia tema"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!isTablet) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        PhoneTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = phoneOverlay == PhoneOverlay.NONE && phoneTab == tab,
                                onClick = {
                                    phoneOverlay = PhoneOverlay.NONE
                                    phoneTab = tab
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Automatic Concentration Check Banner on Damage!
                AnimatedVisibility(visible = state.concentrationPrompt != null) {
                    state.concentrationPrompt?.let { prompt ->
                        ConcentrationCheckBanner(
                            prompt = prompt,
                            onRollCheck = onRollConcentrationCheck,
                            onDismiss = onDismissConcentrationPrompt
                        )
                    }
                }

                // Live Dice Roll Result Banner (shown whenever user taps a stat/skill/attack)
                AnimatedVisibility(visible = state.latestRollBanner != null) {
                    state.latestRollBanner?.let { roll ->
                        RollResultBanner(
                            roll = roll,
                            onOpenDiceTray = { showDiceDialog = true },
                            onDismiss = onDismissRollBanner
                        )
                    }
                }

                // Compact Persistent Vitals Strip on Smartphone
                if (!isTablet) {
                    CompactVitalsStrip(
                        character = character,
                        onQuickDamage = { onAdjustHp(-1) },
                        onQuickHeal = { onAdjustHp(+1) },
                        onRollInitiative = { onRollD20("Iniziativa", character.initiativeBonus) }
                    )
                }

                if (isTablet) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            header = {
                                FilledTonalIconButton(
                                    onClick = { showVaultDialog = true },
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Icon(Icons.Outlined.SwitchAccount, contentDescription = "Archivio")
                                }
                            }
                        ) {
                            TabletTab.entries.forEach { tab ->
                                NavigationRailItem(
                                    selected = tabletTab == tab,
                                    onClick = { tabletTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }

                        // Tablet Panoramic Multi-Column Workspace
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            when (tabletTab) {
                                TabletTab.TABLETOP -> {
                                    if (isTabletExpanded) {
                                        // 3-column tabletop panoramic dashboard!
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            StatsSectionContent(
                                                character = character,
                                                onRollD20 = onRollD20,
                                                onToggleSaveProf = onToggleSaveProf,
                                                onSetSkillProf = onSetSkillProf,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(bottom = 24.dp)
                                            )
                                            CombatSectionContent(
                                                character = character,
                                                onAdjustHp = onAdjustHp,
                                                onSetTempHp = onSetTempHp,
                                                onSetTempMaxHpBonus = onSetTempMaxHpBonus,
                                                onSetTempAcBonus = onSetTempAcBonus,
                                                onToggleInspiration = onToggleInspiration,
                                                onSetConcentration = onSetConcentration,
                                                onToggleCondition = onToggleCondition,
                                                onSetExhaustion = onSetExhaustion,
                                                onSetFiendishResilience = onSetFiendishResilience,
                                                onConvertSlotToSp = onConvertSlotToSp,
                                                onCreateSlotFromSp = onCreateSlotFromSp,
                                                onChargeBastion = onChargeBastion,
                                                onRollBastionWard = onRollBastionWard,
                                                onSetDeathSaves = onSetDeathSaves,
                                                onRollDeathSave = onRollDeathSave,
                                                onRollD20 = onRollD20,
                                                onRollFormula = onRollFormula,
                                                onAdjustResource = onAdjustResource,
                                                onAddAttack = { editingAttack = true to null },
                                                onEditAttack = { editingAttack = true to it },
                                                onAddResource = { editingResource = true to null },
                                                onEditResource = { editingResource = true to it },
                                                modifier = Modifier
                                                    .weight(1.15f)
                                                    .fillMaxHeight()
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(bottom = 24.dp)
                                            )
                                            SpellsSectionContent(
                                                character = character,
                                                onTogglePactSlot = onTogglePactSlot,
                                                onToggleStandardSlot = onToggleStandardSlot,
                                                onCastSpell = onCastSpell,
                                                onTogglePrepared = onToggleSpellPrepared,
                                                onRollSpellAttack = onRollFormula,
                                                onAddSpell = { editingSpell = true to null },
                                                onEditSpell = { editingSpell = true to it },
                                                onConfigureSpellcasting = { showEditSpellcastingDialog = true },
                                                modifier = Modifier
                                                    .weight(1.1f)
                                                    .fillMaxHeight()
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(bottom = 24.dp)
                                            )
                                        }
                                    } else {
                                        // 2-column Tablet Portrait dashboard
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            StatsSectionContent(
                                                character = character,
                                                onRollD20 = onRollD20,
                                                onToggleSaveProf = onToggleSaveProf,
                                                onSetSkillProf = onSetSkillProf,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(bottom = 24.dp)
                                            )
                                            CombatSectionContent(
                                                character = character,
                                                onAdjustHp = onAdjustHp,
                                                onSetTempHp = onSetTempHp,
                                                onSetTempMaxHpBonus = onSetTempMaxHpBonus,
                                                onSetTempAcBonus = onSetTempAcBonus,
                                                onToggleInspiration = onToggleInspiration,
                                                onSetConcentration = onSetConcentration,
                                                onToggleCondition = onToggleCondition,
                                                onSetExhaustion = onSetExhaustion,
                                                onSetFiendishResilience = onSetFiendishResilience,
                                                onConvertSlotToSp = onConvertSlotToSp,
                                                onCreateSlotFromSp = onCreateSlotFromSp,
                                                onChargeBastion = onChargeBastion,
                                                onRollBastionWard = onRollBastionWard,
                                                onSetDeathSaves = onSetDeathSaves,
                                                onRollDeathSave = onRollDeathSave,
                                                onRollD20 = onRollD20,
                                                onRollFormula = onRollFormula,
                                                onAdjustResource = onAdjustResource,
                                                onAddAttack = { editingAttack = true to null },
                                                onEditAttack = { editingAttack = true to it },
                                                onAddResource = { editingResource = true to null },
                                                onEditResource = { editingResource = true to it },
                                                modifier = Modifier
                                                    .weight(1.15f)
                                                    .fillMaxHeight()
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(bottom = 24.dp)
                                            )
                                        }
                                    }
                                }
                                TabletTab.SPELLS -> {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        SpellsSectionContent(
                                            character = character,
                                            onTogglePactSlot = onTogglePactSlot,
                                            onToggleStandardSlot = onToggleStandardSlot,
                                            onCastSpell = onCastSpell,
                                            onTogglePrepared = onToggleSpellPrepared,
                                            onRollSpellAttack = onRollFormula,
                                            onAddSpell = { editingSpell = true to null },
                                            onEditSpell = { editingSpell = true to it },
                                            onConfigureSpellcasting = { showEditSpellcastingDialog = true },
                                            modifier = Modifier
                                                .weight(1.3f)
                                                .fillMaxHeight()
                                                .verticalScroll(rememberScrollState())
                                                .padding(bottom = 24.dp)
                                        )
                                        FeaturesSectionContent(
                                            character = character,
                                            onAddFeature = { editingFeature = true to null },
                                            onEditFeature = { editingFeature = true to it },
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .verticalScroll(rememberScrollState())
                                                .padding(bottom = 24.dp)
                                        )
                                    }
                                }
                                TabletTab.COMPENDIUM -> {
                                    CompendiumHubSectionContent(
                                        spells = state.compendiumSpells,
                                        creatures = state.compendiumCreatures,
                                        items = state.compendiumItems,
                                        isLoading = state.isCompendiumLoading,
                                        activeCharacter = character,
                                        onAddSpellToCharacter = onAddCompendiumSpell,
                                        onAddItemToInventory = onAddCompendiumItem,
                                        onAddWeaponToAttacks = onAddCompendiumWeapon,
                                        onAddClassOptionToFeatures = onAddClassOption,
                                        onToggleCondition = onToggleCondition,
                                        onRollFormula = onRollFormula,
                                        onRollD20 = onRollD20,
                                        onTriggerImportCompendiumJson = onTriggerImportCompendium,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                                TabletTab.FEATURES -> {
                                    FeaturesSectionContent(
                                        character = character,
                                        onAddFeature = { editingFeature = true to null },
                                        onEditFeature = { editingFeature = true to it },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(16.dp)
                                    )
                                }
                                TabletTab.INVENTORY -> {
                                    InventoryAndNotesSectionContent(
                                        character = character,
                                        onEditCoins = { showEditCoinsDialog = true },
                                        onAddItem = { editingItem = true to null },
                                        onEditItem = { editingItem = true to it },
                                        onAdjustItemQty = onAdjustItemQty,
                                        onEditNotes = { showEditNotesDialog = true },
                                        onAddJournalEntry = { editingJournal = true to null },
                                        onEditJournalEntry = { editingJournal = true to it },
                                        onToggleJournalCompleted = onToggleJournalCompleted,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(16.dp)
                                    )
                                }
                                TabletTab.MAPS -> {
                                    MapsSectionContent(
                                        maps = state.vault.maps,
                                        activeMap = state.activeMap,
                                        darkTheme = state.vault.darkTheme,
                                        onSelectMap = onSelectMap,
                                        onSetPartyLocation = onSetPartyLocation,
                                        onAddPin = onAddMapPin,
                                        onDeletePin = onDeleteMapPin,
                                        onTriggerImportMap = onTriggerImportMap,
                                        onRenameMap = onRenameMap,
                                        onDeleteCustomMap = onDeleteCustomMap,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    }
                } else if (phoneOverlay == PhoneOverlay.MAPS) {
                    MapsSectionContent(
                        maps = state.vault.maps,
                        activeMap = state.activeMap,
                        darkTheme = state.vault.darkTheme,
                        onSelectMap = onSelectMap,
                        onSetPartyLocation = onSetPartyLocation,
                        onAddPin = onAddMapPin,
                        onDeletePin = onDeleteMapPin,
                        onTriggerImportMap = onTriggerImportMap,
                        onRenameMap = onRenameMap,
                        onDeleteCustomMap = onDeleteCustomMap,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                } else if (phoneOverlay == PhoneOverlay.COMPENDIUM) {
                    CompendiumHubSectionContent(
                        spells = state.compendiumSpells,
                        creatures = state.compendiumCreatures,
                        items = state.compendiumItems,
                        isLoading = state.isCompendiumLoading,
                        activeCharacter = character,
                        onAddSpellToCharacter = onAddCompendiumSpell,
                        onAddItemToInventory = onAddCompendiumItem,
                        onAddWeaponToAttacks = onAddCompendiumWeapon,
                        onAddClassOptionToFeatures = onAddClassOption,
                        onToggleCondition = onToggleCondition,
                        onRollFormula = onRollFormula,
                        onRollD20 = onRollD20,
                        onTriggerImportCompendiumJson = onTriggerImportCompendium,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                } else {
                    // Smartphone single-column tabbed view
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        when (phoneTab) {
                            PhoneTab.STATS -> StatsSectionContent(
                                character = character,
                                onRollD20 = onRollD20,
                                onToggleSaveProf = onToggleSaveProf,
                                onSetSkillProf = onSetSkillProf,
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                            PhoneTab.COMBAT -> CombatSectionContent(
                                character = character,
                                onAdjustHp = onAdjustHp,
                                onSetTempHp = onSetTempHp,
                                onSetTempMaxHpBonus = onSetTempMaxHpBonus,
                                onSetTempAcBonus = onSetTempAcBonus,
                                onToggleInspiration = onToggleInspiration,
                                onSetConcentration = onSetConcentration,
                                onToggleCondition = onToggleCondition,
                                onSetExhaustion = onSetExhaustion,
                                onSetFiendishResilience = onSetFiendishResilience,
                                onConvertSlotToSp = onConvertSlotToSp,
                                onCreateSlotFromSp = onCreateSlotFromSp,
                                onChargeBastion = onChargeBastion,
                                onRollBastionWard = onRollBastionWard,
                                onSetDeathSaves = onSetDeathSaves,
                                onRollDeathSave = onRollDeathSave,
                                onRollD20 = onRollD20,
                                onRollFormula = onRollFormula,
                                onAdjustResource = onAdjustResource,
                                onAddAttack = { editingAttack = true to null },
                                onEditAttack = { editingAttack = true to it },
                                onAddResource = { editingResource = true to null },
                                onEditResource = { editingResource = true to it },
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                            PhoneTab.SPELLS -> SpellsSectionContent(
                                character = character,
                                onTogglePactSlot = onTogglePactSlot,
                                onToggleStandardSlot = onToggleStandardSlot,
                                onCastSpell = onCastSpell,
                                onTogglePrepared = onToggleSpellPrepared,
                                onRollSpellAttack = onRollFormula,
                                onAddSpell = { editingSpell = true to null },
                                onEditSpell = { editingSpell = true to it },
                                onConfigureSpellcasting = { showEditSpellcastingDialog = true },
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                            PhoneTab.FEATURES -> FeaturesSectionContent(
                                character = character,
                                onAddFeature = { editingFeature = true to null },
                                onEditFeature = { editingFeature = true to it },
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                            PhoneTab.INVENTORY -> InventoryAndNotesSectionContent(
                                character = character,
                                onEditCoins = { showEditCoinsDialog = true },
                                onAddItem = { editingItem = true to null },
                                onEditItem = { editingItem = true to it },
                                onAdjustItemQty = onAdjustItemQty,
                                onEditNotes = { showEditNotesDialog = true },
                                onAddJournalEntry = { editingJournal = true to null },
                                onEditJournalEntry = { editingJournal = true to it },
                                onToggleJournalCompleted = onToggleJournalCompleted,
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // --- Dialogs ---

    if (showVaultDialog) {
        CharacterVaultDialog(
            vault = state.vault,
            onSelectCharacter = onSelectCharacter,
            onCreateCharacter = onCreateCharacter,
            onRenameCharacter = onRenameCharacter,
            onDuplicateCharacter = onDuplicateCharacter,
            onDeleteCharacter = onDeleteCharacter,
            onOpenLevelUp = {
                showVaultDialog = false
                showLevelUpDialog = true
            },
            onExportActivePdf = {
                showVaultDialog = false
                onTriggerExportPdf()
            },
            onExportActiveJson = {
                showVaultDialog = false
                onTriggerExportSingle()
            },
            onExportVaultJson = {
                showVaultDialog = false
                onTriggerExportVault()
            },
            onImportJson = {
                showVaultDialog = false
                onTriggerImport()
            },
            onDismiss = { showVaultDialog = false }
        )
    }

    if (showDiceDialog) {
        DiceRollerDialog(
            rollMode = state.rollMode,
            history = state.rollHistory,
            onChangeMode = onChangeRollMode,
            onRollCustom = onRollCustomDice,
            onRollFormula = onRollFormula,
            onDismiss = { showDiceDialog = false }
        )
    }

    if (showRestDialog) {
        RestDialog(
            character = character,
            onShortRest = onShortRest,
            onLongRest = onLongRest,
            onDismiss = { showRestDialog = false }
        )
    }

    if (showEditCharacterDialog) {
        EditCharacterDialog(
            character = character,
            onSave = { updated ->
                onUpdateCharacter(updated)
                showEditCharacterDialog = false
            },
            onDismiss = { showEditCharacterDialog = false }
        )
    }

    if (showEditSpellcastingDialog) {
        EditSpellcastingDialog(
            profile = character.spellcasting,
            onSave = { sc ->
                onSaveSpellcasting(sc)
                showEditSpellcastingDialog = false
            },
            onDismiss = { showEditSpellcastingDialog = false }
        )
    }

    if (showEditCoinsDialog) {
        EditCoinsDialog(
            inventory = character.inventory,
            onSave = { cp, sp, ep, gp, pp ->
                onUpdateCoins(cp, sp, ep, gp, pp)
                showEditCoinsDialog = false
            },
            onDismiss = { showEditCoinsDialog = false }
        )
    }

    if (showEditNotesDialog) {
        EditNotesDialog(
            profile = character.profile,
            onSave = { backstory, notes ->
                onUpdateNotes(backstory, notes)
                showEditNotesDialog = false
            },
            onDismiss = { showEditNotesDialog = false }
        )
    }

    if (editingAttack.first) {
        EditAttackDialog(
            initial = editingAttack.second,
            onSave = { atk ->
                onSaveAttack(atk)
                editingAttack = false to null
            },
            onDelete = editingAttack.second?.let { atk ->
                {
                    onDeleteAttack(atk.id)
                    editingAttack = false to null
                }
            },
            onDismiss = { editingAttack = false to null }
        )
    }

    if (editingResource.first) {
        EditResourceDialog(
            initial = editingResource.second,
            onSave = { res ->
                onSaveResource(res)
                editingResource = false to null
            },
            onDelete = editingResource.second?.let { res ->
                {
                    onDeleteResource(res.id)
                    editingResource = false to null
                }
            },
            onDismiss = { editingResource = false to null }
        )
    }

    if (editingSpell.first) {
        EditSpellDialog(
            initial = editingSpell.second,
            onSave = { sp ->
                onSaveSpell(sp)
                editingSpell = false to null
            },
            onDelete = editingSpell.second?.let { sp ->
                {
                    onDeleteSpell(sp.id)
                    editingSpell = false to null
                }
            },
            onDismiss = { editingSpell = false to null }
        )
    }

    if (editingFeature.first) {
        EditFeatureDialog(
            initial = editingFeature.second,
            onSave = { f ->
                onSaveFeature(f)
                editingFeature = false to null
            },
            onDelete = editingFeature.second?.let { f ->
                {
                    onDeleteFeature(f.id)
                    editingFeature = false to null
                }
            },
            onDismiss = { editingFeature = false to null }
        )
    }

    if (editingItem.first) {
        EditInventoryItemDialog(
            initial = editingItem.second,
            onSave = { item ->
                onSaveItem(item)
                editingItem = false to null
            },
            onDelete = editingItem.second?.let { item ->
                {
                    onDeleteItem(item.id)
                    editingItem = false to null
                }
            },
            onDismiss = { editingItem = false to null }
        )
    }

    if (showLevelUpDialog) {
        LevelUpDialog(
            character = character,
            onConfirmLevelUp = onLevelUp,
            onDismiss = { showLevelUpDialog = false }
        )
    }

    if (editingJournal.first) {
        EditJournalEntryDialog(
            initial = editingJournal.second,
            onSave = { entry ->
                onSaveJournalEntry(entry)
                editingJournal = false to null
            },
            onDelete = editingJournal.second?.let { entry ->
                {
                    onDeleteJournalEntry(entry.id)
                    editingJournal = false to null
                }
            },
            onDismiss = { editingJournal = false to null }
        )
    }
}

@Composable
private fun ConcentrationCheckBanner(
    prompt: ConcentrationCheckPrompt,
    onRollCheck: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = HpAmberDark.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, HpAmberDark.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Outlined.AutoAwesome, null, tint = HpAmberDark)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "TS Concentrazione: ${prompt.spellName} (CD ${prompt.dc})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Danno subito: ${prompt.damageTaken}" + if (prompt.hasAdvantage) " • Vantaggio automatico!" else "",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            FilledTonalButton(
                onClick = onRollCheck,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Tira TS COS")
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Outlined.Close, "Ignora", Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun CompactVitalsStrip(
    character: CharacterSheet,
    onQuickDamage: () -> Unit,
    onQuickHeal: () -> Unit,
    onRollInitiative: () -> Unit
) {
    val c = character.combat
    val effMaxHp = c.effectiveMaxHp
    val hpRatio = if (effMaxHp > 0) c.currentHp.toFloat() / effMaxHp.toFloat() else 0f
    val hpColor = when {
        hpRatio > 0.5f -> HpGreenDark
        hpRatio > 0.25f -> HpAmberDark
        else -> HpRedDark
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onQuickDamage, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.Remove, "Danno -1", tint = HpRedDark, modifier = Modifier.size(16.dp))
                }
                Text(
                    "PF ${c.currentHp}/$effMaxHp" + if (c.tempHp > 0) " (+${c.tempHp})" else "",
                    style = MaterialTheme.typography.labelLarge,
                    color = hpColor,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onQuickHeal, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.Add, "Cura +1", tint = HpGreenDark, modifier = Modifier.size(16.dp))
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("CA ${c.effectiveArmorClass}", style = MaterialTheme.typography.labelLarge)
                Text(
                    "Init ${formatSigned(character.initiativeBonus)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onRollInitiative)
                )
                Text("CD ${character.spellSaveDc()}", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun RollResultBanner(
    roll: DiceRollResult,
    onOpenDiceTray: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = when {
        roll.isNat20 -> GoldHighlight
        roll.isNat1 -> HpRedDark
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDiceTray)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.Casino, null, tint = accent)
                Column {
                    Text(
                        roll.title + when {
                            roll.isNat20 -> " • CRITICO (20)!"
                            roll.isNat1 -> " • FALLIMENTO CRITICO (1)!"
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "${roll.formula} → dadi [${roll.rolls.joinToString(", ")}]",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    roll.total.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Outlined.Close, "Chiudi", Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ImportMapNameDialog(
    onConfirm: (name: String, subtitle: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Importa Mappa Locale") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "L'immagine verrà copiata in locale sul dispositivo e resterà disponibile 100% offline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome della Mappa") },
                    placeholder = { Text("Es. Waterdeep, Dungeon, Costa della Spada HD...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Regione / Note (opzionale)") },
                    placeholder = { Text("Es. Forgotten Realms • Campagna") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name.trim(), subtitle.trim()) }) { Text("Importa") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
}

@Preview(name = "Smartphone - Xam Warlock", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
fun GrimoirePhonePreview() {
    val xam = SeedCharacters.createXamWarlock()
    val state = GrimoireUiState(
        isLoaded = true,
        vault = GrimoireVault(activeCharacterId = xam.id, darkTheme = true, characters = listOf(xam, SeedCharacters.createCronoSorcerer()), maps = com.mastropaolo.grimoirednd.data.SeedMaps.defaultMaps())
    )
    GrimoireDnDTheme(darkTheme = true, accent = xam.accent) {
        GrimoireMainScreen(
            state = state, character = xam,
            onToggleTheme = {}, onToggleKeepScreenOn = {}, onSelectCharacter = {}, onCreateCharacter = { _, _, _, _ -> },
            onRenameCharacter = { _, _ -> }, onDuplicateCharacter = {}, onDeleteCharacter = {}, onUpdateCharacter = {},
            onAdjustHp = {}, onSetTempHp = {}, onSetTempMaxHpBonus = {}, onSetTempAcBonus = { _, _ -> }, onToggleInspiration = {}, onSetConcentration = {},
            onRollConcentrationCheck = {}, onDismissConcentrationPrompt = {},
            onToggleCondition = {}, onSetExhaustion = {}, onSetFiendishResilience = {},
            onConvertSlotToSp = {}, onCreateSlotFromSp = {}, onChargeBastion = {}, onRollBastionWard = {},
            onLevelUp = { _, _, _ -> }, onSaveJournalEntry = {}, onToggleJournalCompleted = {}, onDeleteJournalEntry = {},
            onSetDeathSaves = { _, _ -> }, onRollDeathSave = {}, onToggleSaveProf = {},
            onSetSkillProf = { _, _ -> }, onAdjustResource = { _, _ -> }, onSaveResource = {},
            onDeleteResource = {}, onTogglePactSlot = {}, onToggleStandardSlot = { _, _ -> },
            onCastSpell = { _, _, _ -> }, onToggleSpellPrepared = {}, onSaveSpell = {},
            onDeleteSpell = {}, onSaveSpellcasting = {}, onSaveAttack = {}, onDeleteAttack = {},
            onSaveFeature = {}, onDeleteFeature = {}, onSaveItem = {}, onDeleteItem = {},
            onAdjustItemQty = { _, _ -> }, onUpdateCoins = { _, _, _, _, _ -> },
            onUpdateNotes = { _, _ -> }, onShortRest = { _, _ -> }, onLongRest = {},
            onChangeRollMode = {}, onRollD20 = { _, _ -> }, onRollFormula = { _, _ -> },
            onRollCustomDice = { _, _, _ -> }, onDismissRollBanner = {}, onClearStatusMessage = {},
            onTriggerExportSingle = {}, onTriggerExportPdf = {}, onTriggerExportVault = {}, onTriggerImport = {},
            onSelectMap = {}, onSetPartyLocation = { _, _, _, _ -> },
            onAddMapPin = { _, _, _, _, _, _ -> }, onDeleteMapPin = { _, _ -> },
            onTriggerImportMap = {}, onRenameMap = { _, _, _ -> }, onDeleteCustomMap = {},
            onAddCompendiumSpell = {}, onAddCompendiumItem = {}, onAddCompendiumWeapon = {},
            onAddClassOption = {}, onTriggerImportCompendium = {}
        )
    }
}

@Preview(name = "Tablet - Crono Lancetti", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
fun GrimoireTabletPreview() {
    val crono = SeedCharacters.createCronoSorcerer()
    val state = GrimoireUiState(
        isLoaded = true,
        vault = GrimoireVault(activeCharacterId = crono.id, darkTheme = true, characters = listOf(SeedCharacters.createXamWarlock(), crono), maps = com.mastropaolo.grimoirednd.data.SeedMaps.defaultMaps())
    )
    GrimoireDnDTheme(darkTheme = true, accent = crono.accent) {
        GrimoireMainScreen(
            state = state, character = crono,
            onToggleTheme = {}, onToggleKeepScreenOn = {}, onSelectCharacter = {}, onCreateCharacter = { _, _, _, _ -> },
            onRenameCharacter = { _, _ -> }, onDuplicateCharacter = {}, onDeleteCharacter = {}, onUpdateCharacter = {},
            onAdjustHp = {}, onSetTempHp = {}, onSetTempMaxHpBonus = {}, onSetTempAcBonus = { _, _ -> }, onToggleInspiration = {}, onSetConcentration = {},
            onRollConcentrationCheck = {}, onDismissConcentrationPrompt = {},
            onToggleCondition = {}, onSetExhaustion = {}, onSetFiendishResilience = {},
            onConvertSlotToSp = {}, onCreateSlotFromSp = {}, onChargeBastion = {}, onRollBastionWard = {},
            onLevelUp = { _, _, _ -> }, onSaveJournalEntry = {}, onToggleJournalCompleted = {}, onDeleteJournalEntry = {},
            onSetDeathSaves = { _, _ -> }, onRollDeathSave = {}, onToggleSaveProf = {},
            onSetSkillProf = { _, _ -> }, onAdjustResource = { _, _ -> }, onSaveResource = {},
            onDeleteResource = {}, onTogglePactSlot = {}, onToggleStandardSlot = { _, _ -> },
            onCastSpell = { _, _, _ -> }, onToggleSpellPrepared = {}, onSaveSpell = {},
            onDeleteSpell = {}, onSaveSpellcasting = {}, onSaveAttack = {}, onDeleteAttack = {},
            onSaveFeature = {}, onDeleteFeature = {}, onSaveItem = {}, onDeleteItem = {},
            onAdjustItemQty = { _, _ -> }, onUpdateCoins = { _, _, _, _, _ -> },
            onUpdateNotes = { _, _ -> }, onShortRest = { _, _ -> }, onLongRest = {},
            onChangeRollMode = {}, onRollD20 = { _, _ -> }, onRollFormula = { _, _ -> },
            onRollCustomDice = { _, _, _ -> }, onDismissRollBanner = {}, onClearStatusMessage = {},
            onTriggerExportSingle = {}, onTriggerExportPdf = {}, onTriggerExportVault = {}, onTriggerImport = {},
            onSelectMap = {}, onSetPartyLocation = { _, _, _, _ -> },
            onAddMapPin = { _, _, _, _, _, _ -> }, onDeleteMapPin = { _, _ -> },
            onTriggerImportMap = {}, onRenameMap = { _, _, _ -> }, onDeleteCustomMap = {},
            onAddCompendiumSpell = {}, onAddCompendiumItem = {}, onAddCompendiumWeapon = {},
            onAddClassOption = {}, onTriggerImportCompendium = {}
        )
    }
}
