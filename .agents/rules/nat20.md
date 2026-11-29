---
trigger: always_on
---
# Contesto Progetto — Nat20 (App Android D&D 5e)

## Obiettivo e Vincoli
- **App**: **Nat20** — app Android nativa per smartphone e tablet (Android 8.0+ / `minSdk = 26`) per gestire schede personaggio di D&D 5e (**2014 + 2024 + Homebrew**).
- **100% Locale e Offline**: **nessun server esterno**, **nessun permesso `INTERNET`** nel `AndroidManifest.xml`. Persistenza locale in `context.filesDir/grimoire_vault.json` tramite `kotlinx.serialization.json` + **Export/Import JSON** (singolo personaggio o intero archivio) ed **Export PDF A4** (via `android.graphics.pdf.PdfDocument`) tramite Android Storage Access Framework.
- **Lingua**: Interfaccia, etichette di gioco, oggetti, tipi di danno, gittate in metri e descrizioni incantesimi/capacità in **Italiano**, mantenendo in **Inglese** solo i nomi originali di incantesimi e talenti/tratti per ritrovarli facilmente su D&D Beyond.
- **Giocatore**: `MastroPaolo` (testata dal vivo su **Samsung Galaxy Tab A7 Lite `SM-T220`** — `800×1340 @ 213 dpi`, ~`601 dp` / `1007 dp` — e **Redmi Pad Pro `2405CRPFDG`** — `1600×2560 @ 320 dpi`, `800×1280 dp`).

## Stack & Struttura
- **Stack**: Kotlin + Jetpack Compose + Material 3 + `kotlinx.serialization.json` + Android Gradle Plugin 9.x + Gradle 9.1.0 + JDK 17 (progetto Gradle in `GrimoireDND/`).
- **Package / Application ID**: `com.mastropaolo.grimoirednd`, nome visibile app: `Nat20`, icona adattiva **Minimalismo Grafico (Flat Modern)** (`ic_nat20_foreground.png` + `ic_launcher_background.xml` `#131419` + `ic_launcher_monochrome.xml`) e **splash screen scuro** coordinato (`values/themes.xml` + `values-v31/themes.xml` `#131419`).
- **Moduli principali** (`GrimoireDND/app/src/main/kotlin/com/mastropaolo/grimoirednd/`):
  - `model/CharacterModels.kt` — Modello `@Serializable` completo e retrocompatibile: multiclasse, caratteristiche, TS, abilità (`NONE/HALF/PROFICIENT/EXPERTISE`), combattimento (`tempHp`, `tempMaxHpBonus` per *Aid*, `tempAcBonus`/`tempAcLabel` per *Mage Armor/Shield/Haste*, `exhaustionLevel 0..6`, `fiendishResilienceType`, `concentratingOn`, condizioni, TS Morte), attacchi, risorse personalizzate (`SHORT_REST/LONG_REST/DAWN/MANUAL`), `PactMagicSlots`, `SpellSlotLevel`, `SpellEntry` (con `damageFormula`), tratti/homebrew, inventario/peso/sintonizzazione (`attunedItemCount`), `CampaignJournalEntry` (`SESSION/NPC/QUEST`), `WorldMapEntry`/`MapPin`, `GrimoireVault` (con `keepScreenOn`, `darkTheme`, `maps`). Logica pura: `applyShortRest()`, `applyLongRest()`, `applyDeathSaveRoll()`, `applyLevelUp()`, `convertSlotToSorceryPoints()`, `createSlotFromSorceryPoints()`.
  - `model/DiceRoller.kt` — Parser formule dadi (`1d20+9`, `1d10+5`, `8d6`, Vantaggio/Svantaggio, Nat 20 / Nat 1).
  - `data/SeedCharacters.kt` — Schede precaricate da `Warlock.pdf` (**Xam**, Tiefling Warlock 10 — L'Immondo / Patto del Tomo) e `Sorcerer.pdf` (**Crono Lancetti**, Lignaggio Personalizzato Stregone 10 — Clockwork Soul, inclusa storia personale), con descrizioni italiane complete e `damageFormula` su tutti i 58 incantesimi + template per creare nuovi PG.
  - `data/SeedMaps.kt` + `assets/maps/faerun_5e.jpg` — Mappe interattive offline dei **Forgotten Realms** (**Faerûn HD (Illustrata)**, **Costa della Spada** e **Faerûn (Atlante)**) con città/regioni cliccabili, rinomina mappe e segnalino *"Siamo qui"*.
  - `data/SpellCompendiumRepository.kt` + `assets/spells/srd_5e_spells.json` — Compendio offline di **327 incantesimi D&D 5e** (319 ufficiali SRD 5.1 CC-BY-4.0 + 8 extra dalle schede PG, con 50 sintesi italiane già abbinate), conversione automatica in `SpellEntry` (con CD/Attacco del PG attivo) e importazione locale JSON per pacchetti Homebrew (`filesDir/custom_compendium_spells.json`).
  - `data/CompendiumExtrasRepository.kt` + `assets/compendium/srd_5e_creatures.json` + `assets/compendium/srd_5e_items.json` — Archivi offline per **335 Creature** (Bestiario SRD 5.1 + *Construct Spirit*, taggati per Forma Selvatica Druido con GS/Volo/Nuoto, Famigli, Evocazioni, Destrieri e Polymorph), **599 Oggetti** (362 Oggetti Magici + 237 Armi/Armature/Attrezzatura convertibili in `InventoryItem` e `AttackAction`), **26 Regole Rapide & 15 Condizioni** in Italiano e **60 Opzioni di Classe & Talenti** (Invocazioni, Metamagia, Talenti, Stili, Manovre).
  - `data/PdfSheetExporter.kt` — Generatore PDF A4 multipagina offline (Android `PdfDocument`).
  - `data/CharacterRepository.kt` — Lettura/scrittura atomica di `grimoire_vault.json`, migrazione/enrichment non distruttivo (`version = 2`), gestione immagini mappe locali in `filesDir/maps/`, export/import JSON.
  - `ui/GrimoireViewModel.kt` — Stato reattivo (`StateFlow<GrimoireUiState>`), banner automatico `ConcentrationCheckPrompt` sui danni (con Vantaggio auto su *Eldritch Mind*), TS Morte automatici, Font of Magic, Bastion of Law, Fiendish Resilience, Level Up, Diario, Mappe/Pin/Rinomina, Compendio Incantesimi e `keepScreenOn`.
  - `ui/GrimoireApp.kt` — Layout adattivo (`< 600 dp` Smartphone 5 tab + vitals strip + icone `Compendio` e `Mappe`; `600..839 dp` Tablet 2 colonne; `>= 840 dp` Tablet Vista Tavolo 3 colonne + `Compendio` e `Mappe` nel `NavigationRail` sinistro), `FLAG_KEEP_SCREEN_ON`, SAF Export/Import JSON, Export PDF, importazione mappe e importazione incantesimi Compendio.
  - `ui/sections/StatsSection.kt`, `CombatSection.kt`, `SpellsSection.kt`, `SpellCompendiumSection.kt`, `CompendiumHubSection.kt`, `FeaturesAndInventorySections.kt`, `MapsSection.kt` — Sezioni UI con barra PF Temporanei sempre visibile, CA cliccabile, pannello TS Morte automatico, azioni rapide di classe, badge `AZIONE BONUS` / `REAZIONE`, Compendio multi-tab a 5 schede (`LazyColumn`), filtri Zaino/Sintonizzazione, Diario di Campagna e visualizzatore Mappe `Canvas` (zoom 12×, pin, rinomina, ricerca `Luoghi & Pin`).
  - `ui/dialogs/GrimoireDialogs.kt`, `ItemEditors.kt`, `TabletopExtrasDialogs.kt` — Lancia-dadi, Riposo Breve/Lungo, Archivio Personaggi (con *Rinomina*, *Conferma Eliminazione*, *Sali di Livello* ed *Esporta PDF*), Font of Magic, Bastion of Law, Fiendish Resilience, Indebolimento, Diario ed editor CRUD completi.
  - `app/src/test/.../GrimoireLogicTest.kt` — 12 test unitari su statistiche di Xam/Crono, pesi, riposi, TS Morte, CA/PF temp, Level Up, Font of Magic, Indebolimento, Mappe/Pin, Compendio completo (Incantesimi, Creature, Oggetti, Regole, Opzioni), round-trip JSON e dadi.

## Convenzioni di Sviluppo, Build & Sync Multi-PC
- **Repository GitHub**: `https://github.com/pma1970/Nat20.git` (branch `main`). Prima di lavorare su un PC: `git pull`; al termine: `git add -A && git commit && git push`.
- **Verifica obbligatoria**: prima di consegnare modifiche al codice, eseguire sempre dentro `GrimoireDND/`:
  ```powershell
  .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
  ```
- **APK locale**: copiare `GrimoireDND/app/build/outputs/apk/debug/app-debug.apk` in `Nat20-v1.0.apk` nella root del progetto (file ignorato da Git) quando si prepara una build per i dispositivi o per caricarla su GitHub Releases / Dropbox.
- **Compatibilità JSON**: quando si aggiungono nuovi campi ai modelli `@Serializable`, assegnare sempre valori di default retrocompatibili per non rompere i backup JSON esistenti (inclusi `scheda_xam.json` e `scheda_crono_lancetti.json`), e aggiornare `enrichVaultWithSeedDetails()` se si arricchiscono i personaggi precaricati.
