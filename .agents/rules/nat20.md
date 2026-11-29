---
trigger: always_on
---
# Contesto Progetto — Nat20 (App Android D&D 5e)

## Obiettivo e Vincoli
- **App**: **Nat20** — ecosistema **multipiattaforma 100% locale e offline** composto da **due client mantenuti sempre allineati 1:1**:
  1. **App Android nativa** (`GrimoireDND/`, Android 8.0+ / `minSdk = 26`, Kotlin + Jetpack Compose + Material 3).
  2. **Web SPA / PWA offline** (`web/`, Native ES Modules + CSS + Service Worker `web/sw.js`, pubblicata automaticamente su `https://pma1970.github.io/Nat20/` via `.github/workflows/deploy-pages.yml`) per **iPhone, iPad, PC, Mac e Android**.
- **Regola di Parità Obbligatoria (Android ↔ Web PWA)**:
  - **Ogni nuova funzionalità, modifica UI, bugfix, aggiornamento dei dati Compendio, mappe o schede precaricate va implementato in parallelo sia su Android (`GrimoireDND/`) che sulla Web PWA (`web/`)**, salvo diversa richiesta esplicita dell'utente.
  - **Compatibilità JSON 1:1 tra Android e Web**: i file esportati (`grimoire_vault.json`, `scheda_*.json`) devono rimanere 100% intercambiabili tra i due client (assegnare sempre valori di default retrocompatibili ai nuovi campi `@Serializable` su Android e gestirli con fallback sicuri in `web/js/dnd-logic.js`).
  - **Aggiornamento asset condivisi**: se si aggiornano `srd_5e_spells.json`, `srd_5e_creatures.json`, `srd_5e_items.json`, `faerun_5e.jpg` o le schede seed (`scheda_xam.json` / `scheda_crono_lancetti.json`), sincronizzarli sempre anche dentro `web/assets/`.
  - **Cache busting PWA obbligatorio**: ad ogni modifica dentro `web/`, incrementare `CACHE_NAME` in `web/sw.js` (es. `nat20-pwa-v7` → `nat20-pwa-v8`) così i dispositivi con la PWA installata scaricano subito l'aggiornamento.
  - **Versione sincronizzata**: mantenere sempre allineati `versionName` (e `versionCode`) in `GrimoireDND/app/build.gradle.kts` e `APP_VERSION` in `web/js/modals.js` (entrambi mostrati in fondo ad *Archivio Personaggi*).
- **100% Locale e Offline**: **nessun server esterno**, **nessun permesso `INTERNET`** nel `AndroidManifest.xml` e **nessuna dipendenza CDN esterna** nella PWA `web/`. Persistenza locale in `context.filesDir/grimoire_vault.json` (Android) e `localStorage` + `IndexedDB` (Web PWA), più **Export/Import JSON** ed **Export PDF A4** (Android `PdfDocument` / Web `@media print`).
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
- **Moduli Web SPA / PWA** (`web/` — zero-build Native ES Modules, nessun `node_modules` richiesto):
  - `web/index.html`, `web/manifest.webmanifest`, `web/sw.js` — Shell PWA offline-first con icona Nat20 (`web/assets/icon-192.png`, `icon-512.png`).
  - `web/styles.css` — Tema *Obsidian Slate* scuro / *Parchment* chiaro, layout adattivo 3 colonne / 2 colonne / smartphone, barre di scorrimento sottili custom (`::-webkit-scrollbar` + `.row-scroll` senza barra orizzontale) e layout stampa PDF A4 (`@media print`).
  - `web/js/dnd-logic.js`, `storage.js`, `compendium-data.js`, `icons.js` — Port 1:1 della logica D&D 5e, dadi, persistenza `localStorage`/`IndexedDB`, regole/opzioni di classe e icone SVG offline.
  - `web/js/sections.js`, `compendium-ui.js`, `maps-ui.js`, `modals.js`, `app.js` — Tutte le sezioni scheda, Compendio a 5 schede, Mappe HD `<canvas>` (zoom 12×, pin, rinomina, importazione immagini), modali CRUD e stato reattivo.
  - `web/assets/data/` + `web/assets/maps/faerun_5e.jpg` — Copie sincronizzate di `srd_5e_spells.json`, `srd_5e_creatures.json`, `srd_5e_items.json`, `seed_characters.json` e mappa Faerûn HD.
  - `.github/workflows/deploy-pages.yml` — Deploy automatico di `web/` su GitHub Pages (`https://pma1970.github.io/Nat20/`) ad ogni push su `main`.

## Convenzioni di Sviluppo, Build & Sync Multi-PC
- **Repository GitHub**: `https://github.com/pma1970/Nat20.git` (branch `main`). Prima di lavorare su un PC: `git pull`; al termine: `git add -A && git commit && git push`.
- **Verifica obbligatoria**: prima di consegnare modifiche:
  1. **Android**: eseguire dentro `GrimoireDND/`:
     ```powershell
     .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
     ```
  2. **Web PWA**: verificare assenza di errori JS/layout in browser locale (`web/`), verificare che `CACHE_NAME` in `web/sw.js` sia stato incrementato e confermare il deploy verde su GitHub Actions dopo il push.
- **APK locale**: copiare `GrimoireDND/app/build/outputs/apk/debug/app-debug.apk` in `Nat20-v1.0.apk` nella root del progetto (file ignorato da Git) quando si prepara una build per i dispositivi o per caricarla su GitHub Releases / Dropbox.
- **Compatibilità JSON**: quando si aggiungono nuovi campi ai modelli `@Serializable`, assegnare sempre valori di default retrocompatibili per non rompere i backup JSON esistenti (inclusi `scheda_xam.json` e `scheda_crono_lancetti.json`), e aggiornare `enrichVaultWithSeedDetails()` se si arricchiscono i personaggi precaricati.
