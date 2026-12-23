<p align="center">
  <img src="web/assets/icon-512.png" alt="Nat20 Logo" width="140" />
</p>

<h1 align="center">Nat20 — Scheda Personaggio D&amp;D 5e (Android + Web PWA)</h1>

<p align="center">
  🇮🇹 <strong>Italiano</strong> &nbsp;|&nbsp; 🇬🇧 <a href="README.en.md">English</a>
</p>

Ecosistema **100% locale e offline** per gestire le schede personaggio di D&D 5e (**2014 + 2024 + Homebrew**) su **Android** (app nativa in Kotlin + Jetpack Compose Material 3) e su **iPhone, iPad, PC e Mac** (Web App / PWA offline su **[https://pma1970.github.io/Nat20/](https://pma1970.github.io/Nat20/)**), senza alcun server esterno.

- **Ultima Release APK Android (`v1.2.3`)**: [Scarica da GitHub Releases](https://github.com/pma1970/Nat20/releases/latest)
- **Web App / PWA (iOS, iPadOS, PC, Mac, Android)**: [https://pma1970.github.io/Nat20/](https://pma1970.github.io/Nat20/)

---

## Versione Web SPA / PWA Offline (`web/`) — iPhone, iPad, PC, Mac e Android
Nella cartella [`web/`](web/) è presente la **Single Page Application / Progressive Web App** di **Nat20** con parità 1:1 rispetto all'app Android (Vista Tavolo 3 colonne, Compendio bilingue a 5 schede, **Atlante Dettagliato dei Forgotten Realms** — *Faerûn* 40 luoghi + *Costa della Spada* 32 luoghi — con zoom 12× e dettaglio progressivo, Lancia-dadi, Riposi, TS Morte, Concentrazione automatica, Export/Import JSON 100% compatibile con Android, Stampa PDF A4 integrale, avviso aggiornamento automatico e Service Worker offline).

- **Live su GitHub Pages**: **[https://pma1970.github.io/Nat20/](https://pma1970.github.io/Nat20/)** (installabile offline su iPhone/iPad/PC tramite *"Aggiungi a schermata Home"* / *"Installa app"*).
- **Deploy automatico**: il workflow [`.github/workflows/deploy-pages.yml`](.github/workflows/deploy-pages.yml) aggiorna automaticamente GitHub Pages ad ogni `git push` su `main`.

---

## Funzionalità principali
- **100% Locale & Offline**: nessun permesso `INTERNET`, nessuna dipendenza CDN esterna, archivio salvato in locale (`grimoire_vault.json` su Android / `localStorage` + `IndexedDB` su Web) con **Export / Import JSON 1:1 intercambiabile tra Android e Web** ed **Export Dossier PDF A4 integrale** (senza dati troncati: identità completa, stato combattimento, caratteristiche, TS, tutte le 18 abilità, attacchi, risorse, grimorio completo con componenti e descrizioni integrali, tratti/talenti, competenze, zaino con pesi/note, profilo completo e Diario di Campagna).
- **Layout adattivo Smartphone + Tablet**:
  - **Smartphone (`< 600 dp`)**: barra vitale sempre visibile + 5 tab (*Scheda, Azione, Magia, Tratti, Zaino*) + icone **Compendio** e **Mappe** in alto.
  - **Tablet (`>= 600 dp` / `>= 840 dp`)**: menu laterale sinistro (`NavigationRail`) con **icona Nat20** per aprire l'*Archivio Personaggi* (con versione app sempre visibile), **Vista Tavolo panoramica a 2 o 3 colonne**, Grimorio, **Compendio**, Tratti, Zaino & Storia e **Mappe**.
- **Sicurezza anti-tocco accidentale**: conferme esplicite prima di cambiare competenze dei **Tiri Salvezza**, delle **Abilità**, lo stato **Preparato** degli incantesimi, o prima di eliminare personaggi e mappe personalizzate.
- **Personaggi precaricati (più creazione/importazione illimitata)**:
  - **Xam** — *Tiefling Warlock 10 (L'Immondo / Patto del Tomo)* da [Warlock.pdf](Warlock.pdf) (esempio JSON: [scheda_xam.json](scheda_xam.json))
  - **Crono Lancetti** — *Lignaggio Personalizzato Stregone 10 (Clockwork Soul)* da [Sorcerer.pdf](Sorcerer.pdf) (esempio JSON: [scheda_crono_lancetti.json](scheda_crono_lancetti.json))
- **Combattimento & Strumenti da Tavolo**:
  - **PF, PF Temporanei sempre visibili e Bonus PF Max (*Aid*)** con assorbimento automatico dei danni.
  - **CA Temporanea cliccabile** (*Mage Armor +3*, *Haste +2*, *Shield +5*, Copertura, o bonus libero).
  - **TS contro la Morte automatici (`Tira 1d20`)** a `0 PF` con regole 5e complete e azzeramento alla cura.
  - **Avviso automatico TS Concentrazione** quando subisci danni (calcola `max(10, danno/2)` e applica **Vantaggio** automatico per *Eldritch Mind* / *War Caster*).
  - **Azioni Rapide di Classe**: *Font of Magic* (SP ↔ Slot), *Bastion of Law* (carica e tira d8), *Dark One's Blessing* (+15 PF Temp), *Fiendish Resilience* (selettore resistenza), **Indebolimento (0–6)** (regole 2014 e 2024).
  - **Lancia-dadi integrato** (tocca qualsiasi caratteristica, TS, abilità, iniziativa, attacco o formula danni incantesimo).
  - **Riposo Breve / Riposo Lungo** automatico + **Salita di Livello guidata (*Level Up*)**.
  - **Grimorio in italiano** con descrizioni complete, badge colorati **`AZIONE BONUS`** / **`REAZIONE`** e filtri rapidi.
  - **Compendio D&D 5e Bilingue completo offline (5 sotto-schede — 1.261 voci + 60 opzioni)**:
    - **Nomi bilingui `Inglese (Italiano)`** e ricerca istantanea in entrambe le lingue, con intestazione compatta in orizzontale sui tablet e **scroll automatico in cima** all'apertura dei *Filtri*.
    - **Incantesimi (`327`)**: tutti i 319 ufficiali SRD 5.1 + 8 extra delle schede, filtri per classe (*Solo PG attivo*), livello (`Trucchetti–9°`), scuola, Azione Bonus/Reazione/Rituale/Concentrazione, aggiunta al Grimorio 1-tap con calcolo automatico CD/Attacco, tiro dadi diretto e **Importa JSON** Homebrew.
    - **Creature, Forma Selvatica & Evocazioni (`335`)**: Bestiario SRD 5.1 + *Construct Spirit*, filtri dedicati per **Forma Selvatica (Druido)** (GS + *No Volo* / *No Nuoto*), **Famigli**, **Evocazioni** (*Danse Macabre*, *Conjure*, *Summon Construct*), **Destrieri** e **Polymorph**, con **tracker PF live** della creatura e **attacchi/caratteristiche cliccabili** sul lancia-dadi.
    - **Oggetti Magici & Equipaggiamento (`599`)**: 362 Oggetti Magici (con filtri Rarità e Sintonizzazione) + 237 Armi, Armature e Attrezzatura, con aggiunta 1-tap allo **Zaino** e agli **Attacchi** del PG.
    - **Regole Rapide & Condizioni (`28`)**: tutte le **15 Condizioni 5e** in Italiano (con pulsante per applicarle/rimuoverle subito sul PG attivo), Azioni in Combattimento, Copertura, Luce/Oscurità, Caduta, Concentrazione e Indebolimento (2014 vs 2024).
    - **Opzioni di Classe & Talenti (`60`)**: Invocazioni Occulte (Warlock), Metamagia (Stregone), Talenti, Stili di Combattimento e Manovre, con aggiunta 1-tap ai **Tratti** del PG.
  - **Zaino con Sintonizzazione (`X/3`)**, filtri Equipaggiati/Sintonizzati e **Diario di Campagna** (*Sessioni, PNG, Missioni*).
  - **Sezione Mappe & Atlante Dettagliato dei Forgotten Realms (offline)**: **Faerûn (Atlante Dettagliato — 40 luoghi)** e **Costa della Spada (Dettagliata — 32 luoghi)** in cartografia vettoriale ad alta nitidezza (alone marino costiero, picchi ombreggiati, foreste, deserti, ghiacciai, mari interni, fiumi, rotte commerciali e dettaglio progressivo allo zoom fino a **12×**), ricerca **Luoghi & Pin**, segnalino **"Siamo qui"**, segnaposto custom, **Rinomina Mappa** e **Importa Mappa** da immagini locali (PNG/JPG).
  - **Tema Scuro / Chiaro**, accenti per personaggio e **Schermo sempre acceso** (*Keep Screen On*).

---

## Lavorare sul progetto da un altro PC (con Antigravity)
Il file [.agents/rules/nat20.md](.agents/rules/nat20.md) contiene tutta l'architettura, la regola di parità Android ↔ Web PWA e le convenzioni di build/rilascio: **Antigravity lo carica automaticamente** appena apri questa cartella su qualsiasi PC.

### 1. Prima configurazione su un nuovo PC Windows
1. Clona il repository:
   ```powershell
   git clone https://github.com/pma1970/Nat20.git
   cd Nat20
   ```
2. Installa **JDK 17** (es. Eclipse Temurin 17):
   ```powershell
   winget install --id EclipseAdoptium.Temurin.17.JDK -e
   ```
3. Installa **Android SDK** (tramite Android Studio oppure **Android CLI** con `android sdk install platforms/android-36 platforms/android-37.0 build-tools/36.0.0 build-tools/37.0.0 platform-tools`).
4. Crea `GrimoireDND/local.properties` indicando il percorso del tuo SDK Android:
   ```properties
   sdk.dir=C\:\\Users\\<TUO_UTENTE>\\AppData\\Local\\Android\\Sdk
   ```
5. *(Opzionale, per pubblicare GitHub Releases da terminale)* Installa **GitHub CLI**:
   ```powershell
   winget install --id GitHub.cli -e
   gh auth login --web -h github.com -p https
   ```

### 2. Compilazione, Test e Installazione su Tablet/Smartphone
```powershell
cd GrimoireDND
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```
- L'APK generato si trova in `GrimoireDND/app/build/outputs/apk/debug/app-debug.apk`.
- Per copiarlo nella root come APK pronto alla distribuzione:
  ```powershell
  Copy-Item "app\build\outputs\apk\debug\app-debug.apk" "..\Nat20-v1.0.apk" -Force
  ```
- Per installarlo via cavo USB (con Debug USB attivo):
  ```powershell
  adb install -r "..\Nat20-v1.0.apk"
  ```

### 3. Pubblicare l'APK su GitHub Releases (per scaricarlo da smartphone/tablet)
Gli `.apk` sono esclusi da Git (`.gitignore`) per non appesantire il repository. Con **GitHub CLI (`gh`)** la pubblicazione è automatica in un comando (es. per `v1.2.3`):
```powershell
gh release create v1.2.3 "Nat20-v1.2.3.apk" --repo pma1970/Nat20 --title "Nat20 v1.2.3" --latest
```
Dal browser del tuo smartphone o tablet ti basterà aprire **[https://github.com/pma1970/Nat20/releases/latest](https://github.com/pma1970/Nat20/releases/latest)** per scaricare e installare l'APK con un tocco!

---

## Licenza & Attribuzioni D&D 5e
- **Codice & Applicazione Nat20**: **Uso gratuito personale e non commerciale — Tutti i diritti riservati** (`Copyright © 2026 MastroPaolo`). Vedi il file [LICENSE](LICENSE) per i dettagli completi.
- **SRD 5.1 (Compendio)**: *This work includes material taken from the System Reference Document 5.1 ("SRD 5.1") by Wizards of the Coast LLC and available at `https://dnd.wizards.com/resources/systems-reference-document`. The SRD 5.1 is licensed under the Creative Commons Attribution 4.0 International License (`CC-BY-4.0`).*
- **Fan Content Policy**: *Nat20 è un contenuto non ufficiale realizzato da fan, gratuito e senza fini di lucro, non approvato né sponsorizzato da Wizards of the Coast. Parti dei materiali utilizzati sono proprietà di Wizards of the Coast (`©Wizards of the Coast LLC`).*
