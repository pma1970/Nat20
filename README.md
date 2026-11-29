# Nat20 — Scheda Personaggio D&D 5e (Android)

App nativa **Android** in **Kotlin + Jetpack Compose (Material 3)** per gestire le schede personaggio di D&D 5e (**2014 + 2024 + Homebrew**) **100% offline in locale**, senza alcun server esterno.

---

## Funzionalità principali
- **100% Locale & Offline**: nessun permesso `INTERNET`, archivio salvato in locale (`grimoire_vault.json`) con **Export / Import JSON** (singolo personaggio o intero archivio) ed **Export Scheda in PDF A4** tramite file manager Android.
- **Layout adattivo Smartphone + Tablet**:
  - **Smartphone (`< 600 dp`)**: barra vitale sempre visibile + 5 tab (*Scheda, Azione, Magia, Tratti, Zaino*) + icone **Compendio Incantesimi** e **Mappe** in alto.
  - **Tablet (`>= 600 dp` / `>= 840 dp`)**: menu laterale sinistro (`NavigationRail`) con **Vista Tavolo panoramica a 2 o 3 colonne**, Grimorio, **Compendio Incantesimi**, Tratti, Zaino & Storia e **Mappe**.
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
  - **Compendio D&D 5e completo offline (5 sotto-schede)**:
    - **Incantesimi (`327`)**: tutti i 319 ufficiali SRD 5.1 + 8 extra delle schede, filtri per classe (*Solo PG attivo*), livello (`Trucchetti–9°`), scuola, Azione Bonus/Reazione/Rituale/Concentrazione, aggiunta al Grimorio 1-tap con calcolo automatico CD/Attacco, tiro dadi diretto e **Importa JSON** Homebrew.
    - **Creature, Forma Selvatica & Evocazioni (`335`)**: Bestiario SRD 5.1 + *Construct Spirit*, filtri dedicati per **Forma Selvatica (Druido)** (GS + *No Volo* / *No Nuoto*), **Famigli**, **Evocazioni** (*Danse Macabre*, *Conjure*, *Summon Construct*), **Destrieri** e **Polymorph**, con **tracker PF live** della creatura e **attacchi/caratteristiche cliccabili** sul lancia-dadi.
    - **Oggetti Magici & Equipaggiamento (`599`)**: 362 Oggetti Magici (con filtri Rarità e Sintonizzazione) + 237 Armi, Armature e Attrezzatura, con aggiunta 1-tap allo **Zaino** e agli **Attacchi** del PG.
    - **Regole Rapide & Condizioni (`26`)**: tutte le **15 Condizioni 5e** in Italiano (con pulsante per applicarle/rimuoverle subito sul PG attivo), Azioni in Combattimento, Copertura, Luce/Oscurità, Caduta, Concentrazione e Indebolimento (2014 vs 2024).
    - **Opzioni di Classe & Talenti (`60`)**: Invocazioni Occulte (Warlock), Metamagia (Stregone), Talenti, Stili di Combattimento e Manovre, con aggiunta 1-tap ai **Tratti** del PG.
  - **Zaino con Sintonizzazione (`X/3`)**, filtri Equipaggiati/Sintonizzati e **Diario di Campagna** (*Sessioni, PNG, Missioni*).
  - **Sezione Mappe interattive offline**: **Faerûn HD (Illustrata)**, **Costa della Spada** e **Faerûn (Atlante)** con zoom fluido fino a **12×**, ricerca **Luoghi & Pin**, segnalino **"Siamo qui"**, segnaposto custom, **Rinomina Mappa** e **Importa Mappa** da immagini locali (PNG/JPG).
  - **Tema Scuro / Chiaro**, accenti per personaggio e **Schermo sempre acceso** (*Keep Screen On*).

---

## Lavorare sul progetto da un altro PC (con Antigravity)
Il file [.agents/rules/nat20.md](.agents/rules/nat20.md) contiene tutta l'architettura, le scelte di design e le convenzioni di build: **Antigravity lo carica automaticamente** appena apri questa cartella su qualsiasi PC.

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
Gli `.apk` sono esclusi da Git (`.gitignore`) per non appesantire il repository. Per renderlo scaricabile direttamente da GitHub:
1. Vai su `https://github.com/pma1970/Nat20/releases/new`.
2. Inserisci un tag (es. `v1.1.0`) e un titolo.
3. Trascina il file `Nat20-v1.0.apk` nel riquadro **"Attach binaries"** e clicca **Publish release**.
4. Dal browser del tuo smartphone o tablet ti basterà aprire `https://github.com/pma1970/Nat20/releases/latest` per scaricare e installare l'APK con un tocco!

---

## Versione Web SPA / PWA Offline (`web/`) — iPhone, iPad, PC, Mac e Android
Nella cartella [`web/`](web/) è presente la **Single Page Application / Progressive Web App** di **Nat20** con le stesse funzionalità dell'app Android (Vista Tavolo 3 colonne, Compendio completo a 5 schede, Mappe HD interattive con zoom 12×, Lancia-dadi, Riposi, TS Morte, Concentrazione automatica, Export/Import JSON 100% compatibile con Android, Stampa PDF A4 e Service Worker offline).

### Attivare la pubblicazione automatica su GitHub Pages
Il workflow [`.github/workflows/deploy-pages.yml`](.github/workflows/deploy-pages.yml) pubblica automaticamente `web/` ad ogni push su `main`:
1. Su GitHub vai su **Settings → Pages**.
2. Alla voce **Build and deployment → Source** seleziona **GitHub Actions**.
3. Dopo il primo deploy l'app sarà raggiungibile su: **`https://pma1970.github.io/Nat20/`** (e installabile offline su iPhone/iPad/PC tramite *"Aggiungi a schermata Home"* / *"Installa app"*).

---

## Licenza & Attribuzioni D&D 5e
- **Codice & Applicazione Nat20**: **Uso gratuito personale e non commerciale — Tutti i diritti riservati** (`Copyright © 2026 MastroPaolo`). Vedi il file [LICENSE](LICENSE) per i dettagli completi.
- **SRD 5.1 (Compendio)**: *This work includes material taken from the System Reference Document 5.1 ("SRD 5.1") by Wizards of the Coast LLC and available at `https://dnd.wizards.com/resources/systems-reference-document`. The SRD 5.1 is licensed under the Creative Commons Attribution 4.0 International License (`CC-BY-4.0`).*
- **Fan Content Policy**: *Nat20 è un contenuto non ufficiale realizzato da fan, gratuito e senza fini di lucro, non approvato né sponsorizzato da Wizards of the Coast. Parti dei materiali utilizzati sono proprietà di Wizards of the Coast (`©Wizards of the Coast LLC`).*
