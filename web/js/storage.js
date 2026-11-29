// 100% Local Offline Persistence: localStorage for vault JSON + IndexedDB for imported custom map images
// Compatible 1:1 with Android Nat20 grimoire_vault.json & single CharacterSheet JSON backups!

import { defaultMaps } from './compendium-data.js';
import { uid } from './dnd-logic.js';

const VAULT_KEY = 'nat20_grimoire_vault_v2';
const CUSTOM_SPELLS_KEY = 'nat20_custom_compendium_spells_v1';
const IDB_NAME = 'nat20_local_media';
const IDB_STORE = 'maps';

function openMediaDb() {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(IDB_NAME, 1);
    req.onupgradeneeded = () => {
      if (!req.result.objectStoreNames.contains(IDB_STORE)) {
        req.result.createObjectStore(IDB_STORE);
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export async function saveMapImageDataUrl(mapId, dataUrl) {
  const db = await openMediaDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(IDB_STORE, 'readwrite');
    tx.objectStore(IDB_STORE).put(dataUrl, mapId);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function loadMapImageDataUrl(mapId) {
  try {
    const db = await openMediaDb();
    return await new Promise((resolve, reject) => {
      const tx = db.transaction(IDB_STORE, 'readonly');
      const req = tx.objectStore(IDB_STORE).get(mapId);
      req.onsuccess = () => resolve(req.result || null);
      req.onerror = () => reject(req.error);
    });
  } catch {
    return null;
  }
}

export async function deleteMapImageDataUrl(mapId) {
  try {
    const db = await openMediaDb();
    await new Promise((resolve) => {
      const tx = db.transaction(IDB_STORE, 'readwrite');
      tx.objectStore(IDB_STORE).delete(mapId);
      tx.oncomplete = () => resolve();
      tx.onerror = () => resolve();
    });
  } catch { /* ignore */ }
}

export async function loadInitialVault() {
  const saved = localStorage.getItem(VAULT_KEY);
  if (saved) {
    try {
      const parsed = JSON.parse(saved);
      if (parsed && Array.isArray(parsed.characters) && parsed.characters.length > 0) {
        const seedMaps = defaultMaps();
        if (!Array.isArray(parsed.maps) || parsed.maps.length === 0) {
          parsed.maps = seedMaps;
          parsed.activeMapId = parsed.maps[0].id;
        } else {
          // Ensure all built-in maps exist (including Costa della Spada & Faerûn Atlante) without duplicating legacy FAERUN_HD
          const existingKeys = new Set(parsed.maps.map(m =>
            m.builtInKey === 'FAERUN_HD' ? 'forgotten_realms_faerun_illustrated' : m.builtInKey
          ).filter(Boolean));
          let changed = false;
          for (const sm of seedMaps) {
            if (!existingKeys.has(sm.builtInKey)) {
              parsed.maps.push(sm);
              changed = true;
            }
          }
          if (!parsed.activeMapId) parsed.activeMapId = parsed.maps[0].id;
          if (changed) saveVault(parsed);
        }
        return parsed;
      }
    } catch { /* fallback to seed */ }
  }
  const resp = await fetch('./assets/data/seed_characters.json');
  const characters = await resp.json();
  const maps = defaultMaps();
  const vault = {
    version: 2,
    activeCharacterId: characters[0]?.id || null,
    activeMapId: maps[0].id,
    darkTheme: true,
    keepScreenOn: true,
    characters,
    maps
  };
  saveVault(vault);
  return vault;
}

export function saveVault(vault) {
  try {
    localStorage.setItem(VAULT_KEY, JSON.stringify(vault));
  } catch (e) {
    console.warn('localStorage quota warning:', e);
  }
}

export function loadCustomCompendiumSpells() {
  try {
    const raw = localStorage.getItem(CUSTOM_SPELLS_KEY);
    return raw ? JSON.parse(raw) : [];
  } catch {
    return [];
  }
}

export function saveCustomCompendiumSpells(list) {
  try {
    localStorage.setItem(CUSTOM_SPELLS_KEY, JSON.stringify(list));
  } catch { /* ignore */ }
}

export async function loadCompendiumAssets() {
  const [spells, creatures, items] = await Promise.all([
    fetch('./assets/data/srd_5e_spells.json').then(r => r.json()).catch(() => []),
    fetch('./assets/data/srd_5e_creatures.json').then(r => r.json()).catch(() => []),
    fetch('./assets/data/srd_5e_items.json').then(r => r.json()).catch(() => [])
  ]);
  const custom = loadCustomCompendiumSpells();
  return {
    spells: mergeCompendiumSpells(spells, custom),
    creatures,
    items
  };
}

export function mergeCompendiumSpells(base, extras) {
  const byName = new Map();
  for (const sp of base) if (sp?.name) byName.set(sp.name.trim().toLowerCase(), sp);
  for (const sp of extras) if (sp?.name) byName.set(sp.name.trim().toLowerCase(), sp);
  return [...byName.values()].sort((a, b) => (a.level - b.level) || a.name.localeCompare(b.name));
}

export function parseImportedCharactersJson(rawText) {
  const parsed = JSON.parse(rawText.trim());
  if (parsed && Array.isArray(parsed.characters) && parsed.characters.length > 0) {
    return parsed.characters;
  }
  if (parsed && typeof parsed.name === 'string' && parsed.abilityScores) {
    return [parsed];
  }
  throw new Error('Formato JSON non riconosciuto (attesa scheda Nat20 o archivio completo).');
}

export function downloadJsonFile(filename, dataObj) {
  const blob = new Blob([JSON.stringify(dataObj, null, 2)], { type: 'application/json;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

export function duplicateCharacterObj(ch) {
  const copy = structuredClone(ch);
  copy.id = uid();
  copy.name = `${ch.name} (Copia)`;
  return copy;
}
