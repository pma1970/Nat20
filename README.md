# Nat20 — Scheda Personaggio D&D (Android)

App nativa **Android** in **Kotlin + Jetpack Compose (Material 3)** per gestire le schede personaggio di D&D 5e (2014, 2024 e Homebrew) **100% offline in locale**, senza alcun server esterno.

## Caratteristiche principali
- **100% Locale & Offline**: nessun permesso `INTERNET`, archivio salvato in locale (`grimoire_vault.json`) con **Export / Import JSON** (singolo personaggio o intero archivio) tramite file manager Android.
- **Layout adattivo Smartphone + Tablet**:
  - **Smartphone (`< 600 dp`)**: barra vitale sempre visibile + 5 tab (*Scheda, Azione, Magia, Tratti, Zaino*).
  - **Tablet (`>= 600 dp` / `>= 840 dp`)**: `NavigationRail` + **Vista Tavolo panoramica a 2 o 3 colonne**.
- **Personaggi precaricati**:
  - **Xam** — *Tiefling Warlock 10 (The Fiend / Pact of the Tome)* da `Warlock.pdf`
  - **Crono Lancetti** — *Custom Lineage Sorcerer 10 (Clockwork Soul)* da `Sorcerer.pdf`
  - Supporto completo per creare, duplicare, modificare ed esportare infiniti altri personaggi (incluso multiclasse e homebrew).
- **Strumenti al tavolo**:
  - Lancia-dadi integrato (tocca qualsiasi caratteristica, TS, abilità, iniziativa, attacco o pulsante danni incantesimo).
  - Riposo Breve / Riposo Lungo automatico (Pact Magic, slot standard, Punti Stregoneria, risorse personalizzate, Dadi Vita).
  - Grimorio completo in italiano con descrizioni, badge colorati **AZIONE BONUS** / **REAZIONE** e filtri rapidi.
  - Tema Scuro (Grimorio) / Chiaro (Pergamena) e accento cromatico per personaggio.

## Compilazione su un nuovo PC
1. Installa **JDK 17** (es. Eclipse Temurin 17) e **Android SDK** (Platform 36/37 + Build-Tools, gestibili con `android sdk install`).
2. Assicurati che `GrimoireDND/local.properties` punti al tuo Android SDK (`sdk.dir=...`).
3. Compila e testa:
   ```powershell
   cd GrimoireDND
   .\gradlew.bat testDebugUnitTest assembleDebug
   ```
4. L'APK compilato si trova in `GrimoireDND/app/build/outputs/apk/debug/app-debug.apk`.
