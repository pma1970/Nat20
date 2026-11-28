---
trigger: always_on
---
# Contesto Progetto — Nat20 (App Android D&D 5e)

## Obiettivo e Vincoli
- **App**: **Nat20** — app Android nativa per smartphone e tablet (Android 8.0+ / `minSdk = 26`) per gestire schede personaggio di D&D 5e (**2014 + 2024 + Homebrew**).
- **100% Locale e Offline**: **nessun server esterno**, **nessun permesso `INTERNET`** nel `AndroidManifest.xml`. Persistenza locale in `context.filesDir/grimoire_vault.json` tramite `kotlinx.serialization.json` + **Export/Import JSON** (singolo personaggio o intero archivio) via Android Storage Access Framework.
- **Lingua**: Interfaccia e descrizioni incantesimi/capacità in **Italiano**, mantenendo i nomi originali inglesi degli incantesimi/tratti come sulle schede D&D Beyond dell'utente.
- **Giocatore**: `MastroPaolo` (dispositivi Android, testata dal vivo su **Samsung Galaxy Tab A7 Lite `SM-T220`** — `800×1340 @ 213 dpi`, ~`601 dp` portrait / ~`1007 dp` landscape).

## Stack & Struttura
- **Stack**: Kotlin + Jetpack Compose + Material 3 + `kotlinx.serialization.json` + Android Gradle Plugin 9.x (progetto Gradle in `GrimoireDND/`).
- **Package / Application ID**: `com.mastropaolo.grimoirednd`, nome visibile app: `Nat20`, icona adattiva **Minimalismo Grafico (Flat Modern)** (`ic_nat20_foreground.png` + `ic_launcher_background.xml` `#131419` + `ic_launcher_monochrome.xml`).
- **Moduli principali** (`GrimoireDND/app/src/main/kotlin/com/mastropaolo/grimoirednd/`):
  - `model/CharacterModels.kt` — Modello `@Serializable` completo (multiclasse, caratteristiche, TS, abilità con `NONE/HALF/PROFICIENT/EXPERTISE`, combattimento, attacchi, risorse personalizzate con recupero `SHORT_REST/LONG_REST/DAWN/MANUAL`, `PactMagicSlots`, `SpellSlotLevel`, `SpellEntry` con `damageFormula`, tratti/homebrew, inventario/peso, note, `applyShortRest()`, `applyLongRest()`).
  - `model/DiceRoller.kt` — Parser formule dadi (`1d20+9`, `1d10+5`, `8d6`, Vantaggio/Svantaggio, Nat 20 / Nat 1).
  - `data/SeedCharacters.kt` — Schede precaricate da `Warlock.pdf` (**Xam**, Tiefling Warlock 10 — The Fiend / Pact of the Tome) e `Sorcerer.pdf` (**Crono Lancetti**, Custom Lineage Sorcerer 10 — Clockwork Soul, inclusa storia personale), con descrizioni italiane complete e `damageFormula` su tutti i 58 incantesimi + template per creare nuovi PG.
  - `data/SeedMaps.kt` — Mappe interattive offline dei **Forgotten Realms** (**Costa della Spada** e **Faerûn**) con punti di interesse cliccabili, segnalino *"Siamo qui"* e supporto per importare mappe locali (immagini PNG/JPG in `filesDir/maps/`).
  - `data/CharacterRepository.kt` — Lettura/scrittura atomica di `grimoire_vault.json`, enrichment non distruttivo delle descrizioni seed esistenti, gestione mappe locali, export/import JSON.
  - `ui/GrimoireViewModel.kt` — Stato reattivo (`StateFlow<GrimoireUiState>`) e azioni da tavolo (schede + mappe/pin).
  - `ui/GrimoireApp.kt` — Layout adattivo (`< 600 dp` Smartphone 5 tab + vitals strip + icona Mappe; `600..839 dp` Tablet 2 colonne; `>= 840 dp` Tablet Vista Tavolo 3 colonne + voce `Mappe` nel menu sinistro), SAF Export/Import JSON e importazione mappe, banner tiri dadi.
  - `ui/sections/StatsSection.kt`, `CombatSection.kt`, `SpellsSection.kt`, `FeaturesAndInventorySections.kt`, `MapsSection.kt` — Sezioni UI con badge colorati `AZIONE BONUS` / `REAZIONE`, filtri rapidi nel Grimorio, nomi risorse/attacchi mai troncati e visualizzatore mappe con pinch-to-zoom fino a 8× e pin.
  - `ui/dialogs/GrimoireDialogs.kt`, `ItemEditors.kt` — Lancia-dadi, Riposo Breve/Lungo, Archivio Personaggi, editor CRUD completi.
  - `app/src/test/.../GrimoireLogicTest.kt` — Test unitari su statistiche di Xam/Crono, pesi, riposi, round-trip JSON e dadi.

## Convenzioni di Sviluppo e Build
- Prima di consegnare modifiche al codice, eseguire sempre `.\gradlew.bat testDebugUnitTest assembleDebug` dentro `GrimoireDND/`.
- Copiare l'APK risultante in `Nat20-v1.0.apk` nella root (ignorato da Git) quando si prepara una build per i dispositivi.
- Quando si aggiungono nuovi campi al modello `@Serializable`, dare sempre valori di default compatibili all'indietro per non rompere i backup JSON esistenti, e aggiornare `enrichVaultWithSeedDetails()` se si arricchiscono i personaggi precaricati.
