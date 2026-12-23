<p align="center">
  <img src="web/assets/icon-512.png" alt="Nat20 Logo" width="140" />
</p>

<h1 align="center">Nat20 — D&amp;D 5e Character Sheet (Android + Web PWA)</h1>

<p align="center">
  🇮🇹 <a href="README.md">Italiano</a> &nbsp;|&nbsp; 🇬🇧 <strong>English</strong>
</p>

A **100% local and offline** ecosystem for managing D&D 5e (**2014 + 2024 + Homebrew**) character sheets on **Android** (native Kotlin + Jetpack Compose Material 3 app) and on **iPhone, iPad, PC, and Mac** (offline Web App / PWA at **[https://pma1970.github.io/Nat20/](https://pma1970.github.io/Nat20/)**), with zero external servers.

> **Language note:** The app UI, game labels, and spell/feature descriptions are in **Italian**, while original **English** names for spells, creatures, items, and class options are preserved side by side with their Italian translations (`English Name (Italiano)`) and are searchable in both languages.

- **Latest Android APK Release (`v1.2.3`)**: [Download from GitHub Releases](https://github.com/pma1970/Nat20/releases/latest)
- **Web App / PWA (iOS, iPadOS, PC, Mac, Android)**: [https://pma1970.github.io/Nat20/](https://pma1970.github.io/Nat20/)

---

## Offline Web SPA / PWA (`web/`) — iPhone, iPad, PC, Mac & Android
The [`web/`](web/) folder hosts the **Nat20 Single Page Application / Progressive Web App** with full 1:1 feature parity with the Android app (3-column Tabletop View, 5-tab bilingual Compendium, **Detailed Forgotten Realms Atlas** — *Faerûn* 40 locations + *Sword Coast* 32 locations — with 12× zoom and progressive LOD, Dice Roller, Short/Long Rests, Death Saving Throws, automatic Concentration checks, 100% Android-compatible JSON Export/Import, full A4 PDF Print export, automatic update toast, and offline Service Worker).

- **Live on GitHub Pages**: **[https://pma1970.github.io/Nat20/](https://pma1970.github.io/Nat20/)** (installable offline on iPhone/iPad/desktop via *"Add to Home Screen"* / *"Install app"*).
- **Automated deployment**: [`.github/workflows/deploy-pages.yml`](.github/workflows/deploy-pages.yml) automatically deploys updates to GitHub Pages on every `git push` to `main`.

---

## Key Features
- **100% Local & Offline**: no `INTERNET` permission on Android, zero external CDN dependencies in the Web PWA, local-only persistence (`grimoire_vault.json` on Android / `localStorage` + `IndexedDB` on Web) with **1:1 interchangeable JSON Export / Import between Android and Web** and **Full A4 PDF Dossier Export** (no truncated fields: complete identity, combat status, ability scores, saving throws, all 18 skills, attacks, resources, full grimoire with components and complete descriptions, traits/feats, proficiencies, inventory with weights/notes, full profile, and Campaign Journal).
- **Adaptive Smartphone + Tablet Layout**:
  - **Smartphone (`< 600 dp`)**: always-visible vitals strip + 5 tabs (*Sheet, Combat, Spells, Traits, Inventory*) + top bar shortcuts for **Compendium** and **Maps**.
  - **Tablet (`>= 600 dp` / `>= 840 dp`)**: left `NavigationRail` with the **Nat20 icon** to open the *Character Archive* (with app version always visible), panoramic **2- or 3-column Tabletop View**, Grimoire, **Compendium**, Traits, Inventory & Bio, and **Maps**.
- **Accidental-Tap Protection**: explicit confirmation prompts before toggling **Saving Throw** or **Skill** proficiencies, **Prepared** spell states, or deleting characters and custom maps.
- **Preloaded Characters (plus unlimited creation & import)**:
  - **Xam** — *Tiefling Warlock 10 (The Fiend / Pact of the Tome)* from [Warlock.pdf](Warlock.pdf) (sample JSON: [scheda_xam.json](scheda_xam.json))
  - **Crono Lancetti** — *Custom Lineage Sorcerer 10 (Clockwork Soul)* from [Sorcerer.pdf](Sorcerer.pdf) (sample JSON: [scheda_crono_lancetti.json](scheda_crono_lancetti.json))
- **Combat & Tabletop Tools**:
  - **HP, always-visible Temporary HP, and Max HP Bonus (*Aid*)** with automatic damage absorption.
  - **Clickable Temporary AC** (*Mage Armor +3*, *Haste +2*, *Shield +5*, Cover, or custom bonus).
  - **Automatic Death Saving Throws (`Roll 1d20`)** at `0 HP` following full 5e rules, with automatic reset on healing.
  - **Automatic Concentration Check Prompt** on taking damage (computes `max(10, damage/2)` and automatically applies **Advantage** for *Eldritch Mind* / *War Caster*).
  - **Class Quick Actions**: *Font of Magic* (SP ↔ Spell Slots), *Bastion of Law* (charge and roll d8s), *Dark One's Blessing* (+15 Temp HP), *Fiendish Resilience* (damage resistance selector), and **Exhaustion (0–6)** (both 2014 and 2024 rules).
  - **Built-in Dice Roller** (tap any ability score, saving throw, skill, initiative, attack, or spell damage formula).
  - **Automatic Short Rest / Long Rest** + guided **Level Up** wizard.
  - **Grimoire** with full Italian descriptions, color-coded **`AZIONE BONUS`** / **`REAZIONE`** badges, and quick filters.
  - **Complete Offline Bilingual D&D 5e Compendium (5 tabs — 1,261 entries + 60 options)**:
    - **Bilingual `English (Italiano)` names** with instant search in both languages, compact landscape header on tablets, and **automatic scroll-to-top** when opening *Filters*.
    - **Spells (`327`)**: all 319 official SRD 5.1 spells + 8 extra character-sheet spells, filters by class (*Active PC only*), level (`Cantrips–9th`), school, Bonus Action / Reaction / Ritual / Concentration, 1-tap add to Grimoire with automatic Save DC / Spell Attack calculation, direct damage rolling, and local **Homebrew JSON Import**.
    - **Creatures, Wild Shape & Summons (`335`)**: SRD 5.1 Bestiary + *Construct Spirit*, dedicated filters for **Wild Shape (Druid)** (CR + *No Fly* / *No Swim*), **Familiars**, **Summons** (*Danse Macabre*, *Conjure*, *Summon Construct*), **Steeds**, and **Polymorph**, complete with a **live creature HP tracker** and **clickable attacks/abilities** hooked into the dice roller.
    - **Magic Items & Equipment (`599`)**: 362 Magic Items (filterable by Rarity and Attunement) + 237 Weapons, Armor, and Adventuring Gear, with 1-tap add to the PC's **Inventory** and **Attacks**.
    - **Quick Rules & Conditions (`28`)**: all **15 D&D 5e Conditions** (with a button to apply/remove them directly on the active character), Combat Actions, Cover, Vision & Light, Falling, Concentration, and Exhaustion (2014 vs. 2024).
    - **Class Options & Feats (`60`)**: Eldritch Invocations (Warlock), Metamagic (Sorcerer), Feats, Fighting Styles, and Maneuvers, with 1-tap add to the PC's **Traits**.
  - **Inventory with Attunement Tracking (`X/3`)**, Equipped/Attuned filters, and **Campaign Journal** (*Sessions, NPCs, Quests*).
  - **Maps & Detailed Offline Forgotten Realms Atlas**: **Faerûn (Detailed Atlas — 40 locations)** and **Sword Coast (Detailed — 32 locations)** rendered in crisp vector cartography (coastal sea glow, shaded mountain peaks, forests, deserts, glaciers, inland seas, rivers, trade routes, and progressive detail up to **12× zoom**), **Locations & Pins** search, **"We are here"** marker, custom pins, **Rename Map**, and **Import Map** from local images (PNG/JPG).
  - **Dark / Light Theme**, per-character accent colors, and **Keep Screen On** mode.

---

## Working on the Project from Another PC (with Antigravity)
The file [.agents/rules/nat20.md](.agents/rules/nat20.md) documents the full architecture, the Android ↔ Web PWA parity rule, and build/release conventions: **Antigravity loads it automatically** as soon as you open this folder on any PC.

### 1. First-Time Setup on a New Windows PC
1. Clone the repository:
   ```powershell
   git clone https://github.com/pma1970/Nat20.git
   cd Nat20
   ```
2. Install **JDK 17** (e.g., Eclipse Temurin 17):
   ```powershell
   winget install --id EclipseAdoptium.Temurin.17.JDK -e
   ```
3. Install the **Android SDK** (via Android Studio or **Android CLI** with `android sdk install platforms/android-36 platforms/android-37.0 build-tools/36.0.0 build-tools/37.0.0 platform-tools`).
4. Create `GrimoireDND/local.properties` pointing to your Android SDK path:
   ```properties
   sdk.dir=C\:\\Users\\<YOUR_USER>\\AppData\\Local\\Android\\Sdk
   ```
5. *(Optional, to publish GitHub Releases from the terminal)* Install **GitHub CLI**:
   ```powershell
   winget install --id GitHub.cli -e
   gh auth login --web -h github.com -p https
   ```

### 2. Build, Test, and Install on Tablet/Smartphone
```powershell
cd GrimoireDND
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```
- The generated APK is located at `GrimoireDND/app/build/outputs/apk/debug/app-debug.apk`.
- To copy it to the project root for distribution:
  ```powershell
  Copy-Item "app\build\outputs\apk\debug\app-debug.apk" "..\Nat20-v1.0.apk" -Force
  ```
- To install it over USB (with USB Debugging enabled):
  ```powershell
  adb install -r "..\Nat20-v1.0.apk"
  ```

### 3. Publishing the APK to GitHub Releases (for Mobile/Tablet Downloads)
`.apk` files are excluded from Git (`.gitignore`) to keep the repository lightweight. With **GitHub CLI (`gh`)**, publishing a release takes a single command (e.g., for `v1.2.3`):
```powershell
gh release create v1.2.3 "Nat20-v1.2.3.apk" --repo pma1970/Nat20 --title "Nat20 v1.2.3" --latest
```
From your smartphone or tablet browser, simply open **[https://github.com/pma1970/Nat20/releases/latest](https://github.com/pma1970/Nat20/releases/latest)** to download and install the APK with one tap.

---

## License & D&D 5e Attributions
- **Nat20 Code & Application**: **Free for personal, non-commercial use — All Rights Reserved** (`Copyright © 2026 MastroPaolo`). See [LICENSE](LICENSE) for full details.
- **SRD 5.1 (Compendium)**: *This work includes material taken from the System Reference Document 5.1 ("SRD 5.1") by Wizards of the Coast LLC and available at `https://dnd.wizards.com/resources/systems-reference-document`. The SRD 5.1 is licensed under the Creative Commons Attribution 4.0 International License (`CC-BY-4.0`).*
- **Fan Content Policy**: *Nat20 is unofficial Fan Content permitted under the Fan Content Policy. Not approved/endorsed by Wizards. Portions of the materials used are property of Wizards of the Coast (`©Wizards of the Coast LLC`).*
