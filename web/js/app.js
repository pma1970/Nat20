// Nat20 Web SPA — Main Reactive Controller & Event Router (100% Local & Offline)
import { icon } from './icons.js';
import {
  ACCENTS, classSummary, effectiveMaxHp, effectiveArmorClass, initiativeBonus, spellSaveDc,
  hasConcentrationAdvantage, savingThrowBonus, applyHpDelta, applyShortRest, applyLongRest,
  applyDeathSaveRoll, applyLevelUp, convertSlotToSp, createSlotFromSp,
  rollD20, rollFormula, createCharacterFromTemplate,
  compendiumSpellToEntry, compendiumItemToInventory, compendiumWeaponToAttack,
  formatSigned, uid
} from './dnd-logic.js';
import { CLASS_OPTIONS } from './compendium-data.js';
import {
  loadInitialVault, saveVault, loadCompendiumAssets, loadCustomCompendiumSpells,
  saveCustomCompendiumSpells, mergeCompendiumSpells, parseImportedCharactersJson,
  downloadJsonFile, duplicateCharacterObj, saveMapImageDataUrl, deleteMapImageDataUrl
} from './storage.js';
import {
  esc, renderStatsSection, renderCombatSection, renderSpellsSection,
  renderFeaturesSection, renderInventorySection
} from './sections.js';
import { renderCompendiumHub } from './compendium-ui.js';
import { renderMapsSection, MapCanvasController } from './maps-ui.js';
import { renderModal, renderPrintSheet } from './modals.js';

const state = {
  loaded: false,
  vault: null,
  compendium: { spells: [], creatures: [], items: [] },
  tab: 'TABLETOP',       // Desktop/Tablet rail: TABLETOP, SPELLS, COMPENDIUM, FEATURES, INVENTORY, MAPS
  phoneTab: 'COMBAT',    // Phone bottom bar: STATS, COMBAT, SPELLS, FEATURES, INVENTORY
  phoneOverlay: 'NONE',  // Phone top icons: NONE, COMPENDIUM, MAPS
  rollMode: 'NORMAL',
  rollHistory: [],
  latestRoll: null,
  concPrompt: null,
  modal: null,
  toast: null,
  toastTimer: null,
  ui: {
    spellFilter: { query: '', level: null, bonus: false, reaction: false, ritual: false, conc: false },
    expandedSpellIds: new Set(),
    featureFilter: { query: '', category: null },
    invFilter: 'ALL',
    journalFilter: '',
    compendiumTab: 'SPELLS',
    expandedCompIds: new Set(),
    creatureHp: new Map(),
    compSpell: { query: '', cls: '', onlyPg: false, level: null, school: '', bonus: false, reaction: false, ritual: false, conc: false, limit: 80, showFilters: false },
    compCreature: { query: '', mode: 'WILD_SHAPE', maxCr: null, noFly: false, noSwim: false, limit: 80, showFilters: false },
    compItem: { query: '', kind: '', rarity: '', attune: false, limit: 80, showFilters: false },
    compRule: { query: '', cat: '' },
    compOption: { query: '', cat: '' }
  }
};

let pendingMapFocus = null;
let wakeLockSentinel = null;

async function syncWakeLock(enabled) {
  try {
    if (enabled && 'wakeLock' in navigator) {
      if (!wakeLockSentinel) {
        wakeLockSentinel = await navigator.wakeLock.request('screen');
        wakeLockSentinel.addEventListener('release', () => { wakeLockSentinel = null; });
      }
    } else if (wakeLockSentinel) {
      await wakeLockSentinel.release();
      wakeLockSentinel = null;
    }
  } catch { /* unsupported or background tab */ }
}

document.addEventListener('visibilitychange', () => {
  if (document.visibilityState === 'visible' && state.vault?.keepScreenOn) {
    syncWakeLock(true);
  }
});
const mapController = new MapCanvasController({
  onRequestPinAt: (nx, ny) => {
    state.modal = { type: 'MAP_PIN', nx, ny };
    render();
  }
});

function getActiveChar() {
  if (!state.vault) return null;
  return state.vault.characters.find(c => c.id === state.vault.activeCharacterId) || state.vault.characters[0] || null;
}

function getActiveMap() {
  if (!state.vault) return null;
  return (state.vault.maps || []).find(m => m.id === state.vault.activeMapId) || (state.vault.maps || [])[0] || null;
}

function showToast(msg) {
  state.toast = msg;
  clearTimeout(state.toastTimer);
  state.toastTimer = setTimeout(() => { state.toast = null; render(); }, 2800);
}

function persistVault(newVault, toastMsg = null) {
  state.vault = newVault;
  saveVault(newVault);
  if (toastMsg) showToast(toastMsg);
  render();
}

function updateActiveChar(fn, toastMsg = null) {
  const ch = getActiveChar();
  if (!ch) return;
  const updated = fn(structuredClone(ch));
  const chars = state.vault.characters.map(c => c.id === ch.id ? updated : c);
  persistVault({ ...state.vault, characters: chars }, toastMsg);
}

function pushRoll(result) {
  state.rollHistory = [result, ...state.rollHistory].slice(0, 25);
  state.latestRoll = result;
  render();
}

function applyTheme(ch) {
  document.body.classList.toggle('theme-light', !state.vault?.darkTheme);
  const acc = ACCENTS[ch?.accent] || ACCENTS.CRIMSON_FIEND;
  document.documentElement.style.setProperty('--accent', acc.primary);
  document.documentElement.style.setProperty('--accent-dim', acc.primaryDim);
  document.documentElement.style.setProperty('--accent-border', acc.border);
}

function isPhoneViewport() {
  return window.innerWidth <= 720;
}

function render() {
  const root = document.getElementById('app');
  if (!state.loaded || !state.vault) {
    root.innerHTML = `<div style="display:grid;place-items:center;height:100vh;color:var(--text-muted)">Caricamento Nat20...</div>`;
    return;
  }

  // Preserve search focus + caret across re-renders
  const activeEl = document.activeElement;
  const focusId = activeEl && activeEl.id && (activeEl.tagName === 'INPUT' || activeEl.tagName === 'TEXTAREA') ? activeEl.id : null;
  const selStart = focusId ? activeEl.selectionStart : null;
  const selEnd = focusId ? activeEl.selectionEnd : null;

  const ch = getActiveChar();
  const activeMap = getActiveMap();
  applyTheme(ch);

  const railTabs = [
    { id: 'TABLETOP', label: 'Tavolo', ico: 'dashboard' },
    { id: 'SPELLS', label: 'Grimorio', ico: 'sparkles' },
    { id: 'COMPENDIUM', label: 'Compendio', ico: 'bookOpen' },
    { id: 'FEATURES', label: 'Tratti', ico: 'menuBook' },
    { id: 'INVENTORY', label: 'Zaino & Storia', ico: 'backpack' },
    { id: 'MAPS', label: 'Mappe', ico: 'map' }
  ];

  const phoneTabs = [
    { id: 'STATS', label: 'Scheda', ico: 'badge' },
    { id: 'COMBAT', label: 'Azione', ico: 'shield' },
    { id: 'SPELLS', label: 'Magia', ico: 'sparkles' },
    { id: 'FEATURES', label: 'Tratti', ico: 'menuBook' },
    { id: 'INVENTORY', label: 'Zaino', ico: 'backpack' }
  ];

  const concBanner = state.concPrompt ? `
    <div class="banner banner-conc">
      <div class="banner-left">
        ${icon('sparkles', 18)}
        <div>
          <strong>TS Concentrazione: ${esc(state.concPrompt.spellName)} (CD ${state.concPrompt.dc})</strong>
          <div style="font-size:11.5px">Danno subito: ${state.concPrompt.damageTaken}${state.concPrompt.hasAdv ? ' • Vantaggio automatico!' : ''}</div>
        </div>
      </div>
      <div class="row">
        <button class="btn tonal sm" data-action="roll-conc-check">Tira TS COS</button>
        <button class="icon-btn sm" data-action="dismiss-conc">${icon('close', 16)}</button>
      </div>
    </div>` : '';

  const rollBanner = state.latestRoll ? `
    <div class="banner banner-roll">
      <div class="banner-left" style="cursor:pointer" data-action="open-dice">
        ${icon('dice', 20)}
        <div>
          <strong>${esc(state.latestRoll.title)}${state.latestRoll.isNat20 ? ' • CRITICO (20)!' : state.latestRoll.isNat1 ? ' • FALLIMENTO CRITICO (1)!' : ''}</strong>
          <div style="font-size:11.5px;color:var(--text-muted)">${esc(state.latestRoll.formula)} → dadi [${state.latestRoll.rolls.join(', ')}]</div>
        </div>
      </div>
      <div class="row">
        <div class="banner-total ${state.latestRoll.isNat20 ? 'nat20' : state.latestRoll.isNat1 ? 'nat1' : ''}">${state.latestRoll.total}</div>
        <button class="icon-btn sm" data-action="dismiss-roll">${icon('close', 16)}</button>
      </div>
    </div>` : '';

  const effMax = effectiveMaxHp(ch);
  const hpPct = Math.round(((ch.combat.currentHp || 0) / effMax) * 100);
  const hpCol = hpPct > 50 ? 'var(--green)' : hpPct > 25 ? 'var(--amber)' : 'var(--red)';

  let mainContent = '';
  const phone = isPhoneViewport();

  if (phone) {
    if (state.phoneOverlay === 'MAPS') {
      mainContent = renderMapsSection(state.vault, activeMap);
    } else if (state.phoneOverlay === 'COMPENDIUM') {
      mainContent = renderCompendiumHub(ch, state.compendium, state.ui);
    } else {
      const inner = state.phoneTab === 'STATS' ? renderStatsSection(ch)
        : state.phoneTab === 'COMBAT' ? renderCombatSection(ch)
        : state.phoneTab === 'SPELLS' ? renderSpellsSection(ch, state.ui)
        : state.phoneTab === 'FEATURES' ? renderFeaturesSection(ch, state.ui)
        : renderInventorySection(ch, state.ui);
      mainContent = `<div class="scroll-pane">${inner}</div>`;
    }
  } else {
    if (state.tab === 'TABLETOP') {
      mainContent = `
        <div class="tabletop-grid">
          <div class="tabletop-col">${renderStatsSection(ch)}</div>
          <div class="tabletop-col">${renderCombatSection(ch)}</div>
          <div class="tabletop-col col-spells">${renderSpellsSection(ch, state.ui)}</div>
        </div>`;
    } else if (state.tab === 'SPELLS') {
      mainContent = `
        <div class="two-col-grid">
          <div class="tabletop-col">${renderSpellsSection(ch, state.ui)}</div>
          <div class="tabletop-col">${renderFeaturesSection(ch, state.ui)}</div>
        </div>`;
    } else if (state.tab === 'COMPENDIUM') {
      mainContent = renderCompendiumHub(ch, state.compendium, state.ui);
    } else if (state.tab === 'FEATURES') {
      mainContent = `<div class="scroll-pane">${renderFeaturesSection(ch, state.ui)}</div>`;
    } else if (state.tab === 'INVENTORY') {
      mainContent = `<div class="scroll-pane">${renderInventorySection(ch, state.ui)}</div>`;
    } else if (state.tab === 'MAPS') {
      mainContent = renderMapsSection(state.vault, activeMap);
    }
  }

  root.innerHTML = `
    <div class="app-shell">
      <header class="topbar">
        <button class="char-switcher" data-action="open-vault">
          <div class="char-badge"><img src="./assets/icon-192.png" alt="Nat20" class="brand-logo-img" /></div>
          <div class="char-title-wrap">
            <div class="char-name-row"><span>${esc(ch.name)}</span>${icon('chevronDown', 16)}</div>
            <div class="char-sub">${esc(ch.species)} • ${esc(classSummary(ch))}</div>
          </div>
        </button>
        <div class="topbar-actions">
          <button class="icon-btn phone-only ${state.phoneOverlay === 'COMPENDIUM' ? 'active' : ''}" data-action="toggle-phone-overlay" data-val="COMPENDIUM" title="Compendio">${icon('bookOpen', 19)}</button>
          <button class="icon-btn phone-only ${state.phoneOverlay === 'MAPS' ? 'active' : ''}" data-action="toggle-phone-overlay" data-val="MAPS" title="Mappe">${icon('map', 19)}</button>
          <button class="icon-btn" data-action="open-dice" title="Lancia dadi">${icon('dice', 19)}</button>
          <button class="icon-btn" data-action="open-rest" title="Riposo">${icon('moon', 19)}</button>
          <button class="icon-btn" data-action="open-edit-char" title="Modifica scheda">${icon('edit', 19)}</button>
          <button class="icon-btn" data-action="toggle-keep-screen-on" title="Schermo sempre acceso" style="color:${state.vault.keepScreenOn ? 'var(--gold)' : 'var(--text-muted)'}">${icon('bulb', 19)}</button>
          <button class="icon-btn" data-action="toggle-theme" title="Cambia tema">${icon(state.vault.darkTheme ? 'sun' : 'moon', 19)}</button>
        </div>
      </header>

      ${concBanner}
      ${rollBanner}

      <div class="vitals-strip">
        <div class="row" style="gap:4px">
          <button class="icon-btn sm" style="color:var(--red)" data-action="hp-delta" data-delta="-1">${icon('minus', 14)}</button>
          <span style="color:${hpCol}">PF ${ch.combat.currentHp}/${effMax}${ch.combat.tempHp ? ` (+${ch.combat.tempHp})` : ''}</span>
          <button class="icon-btn sm" style="color:var(--green)" data-action="hp-delta" data-delta="1">${icon('plus', 14)}</button>
        </div>
        <div class="row" style="gap:10px">
          <span>CA ${effectiveArmorClass(ch)}</span>
          <span style="color:var(--accent);cursor:pointer" data-action="roll-d20" data-title="Iniziativa" data-bonus="${initiativeBonus(ch)}">Init ${formatSigned(initiativeBonus(ch))}</span>
          <span>CD ${spellSaveDc(ch)}</span>
        </div>
      </div>

      <div class="workspace">
        <nav class="nav-rail" aria-label="Navigazione principale">
          <button class="rail-vault-btn" data-action="open-vault" title="Archivio Personaggi"><img src="./assets/icon-192.png" alt="Nat20" style="width:28px;height:28px;border-radius:7px;display:block" /></button>
          ${railTabs.map(t => `
            <button class="rail-item ${state.tab === t.id ? 'active' : ''}" data-action="set-tab" data-tab="${t.id}">
              <span class="rail-pill">${icon(t.ico, 19)}</span>
              <span>${t.label}</span>
            </button>`).join('')}
        </nav>
        <main class="content-pane">${mainContent}</main>
      </div>

      <nav class="bottom-nav" aria-label="Navigazione mobile">
        ${phoneTabs.map(t => `
          <button class="bottom-item ${state.phoneOverlay === 'NONE' && state.phoneTab === t.id ? 'active' : ''}" data-action="set-phone-tab" data-tab="${t.id}">
            ${icon(t.ico, 18)}
            <span>${t.label}</span>
          </button>`).join('')}
      </nav>
    </div>

    ${renderModal({ ...state, activeCharacter: ch, activeMap })}
    ${state.toast ? `<div class="toast">${esc(state.toast)}</div>` : ''}
    <div class="print-sheet">${renderPrintSheet(ch)}</div>
  `;

  if (focusId) {
    const el = document.getElementById(focusId);
    if (el) {
      el.focus();
      if (selStart != null && el.setSelectionRange) el.setSelectionRange(selStart, selEnd);
    }
  }

  // Attach interactive canvas if Maps view is visible
  const mapCanvas = document.getElementById('nat20-map-canvas');
  if (mapCanvas && activeMap) {
    mapController.attach(mapCanvas, activeMap, pendingMapFocus);
    pendingMapFocus = null;
  }
}

// =========================================================================
// GLOBAL EVENT DELEGATION
// =========================================================================
document.addEventListener('click', (e) => {
  const target = e.target.closest('[data-action]');
  if (!target) return;
  const act = target.dataset.action;
  const ch = getActiveChar();
  const activeMap = getActiveMap();

  switch (act) {
    case 'set-tab': state.tab = target.dataset.tab; render(); break;
    case 'set-phone-tab': state.phoneOverlay = 'NONE'; state.phoneTab = target.dataset.tab; render(); break;
    case 'toggle-phone-overlay':
      state.phoneOverlay = state.phoneOverlay === target.dataset.val ? 'NONE' : target.dataset.val;
      render();
      break;
    case 'toggle-theme': persistVault({ ...state.vault, darkTheme: !state.vault.darkTheme }); break;
    case 'toggle-keep-screen-on': {
      const next = !state.vault.keepScreenOn;
      syncWakeLock(next);
      persistVault({ ...state.vault, keepScreenOn: next }, next ? 'Schermo sempre acceso attivo' : 'Schermo sempre acceso disattivato');
      break;
    }
    case 'close-modal': state.modal = null; render(); break;
    case 'backdrop-close':
      if (e.target === target) {
        state.modal = null;
        render();
      }
      break;
    case 'open-vault': state.modal = { type: 'VAULT' }; render(); break;
    case 'open-create-char': state.modal = { type: 'CREATE_CHAR' }; render(); break;
    case 'open-rename-char': state.modal = { type: 'RENAME_CHAR', id: target.dataset.id }; render(); break;
    case 'open-delete-char': state.modal = { type: 'DELETE_CHAR', id: target.dataset.id }; render(); break;
    case 'open-dice': state.modal = { type: 'DICE' }; render(); break;
    case 'open-rest': state.modal = { type: 'REST' }; render(); break;
    case 'open-edit-char': state.modal = { type: 'EDIT_CHAR', draftClasses: structuredClone(ch.classes || [{ className: 'Avventuriero', subclassName: '', level: 1, hitDie: 8 }]) }; render(); break;
    case 'open-edit-spellcasting': state.modal = { type: 'EDIT_SPELLCASTING' }; render(); break;
    case 'add-multiclass-row': {
      if (state.modal?.type === 'EDIT_CHAR') {
        const form = document.getElementById('modal-form');
        const current = readDraftClassesFromForm(form, state.modal.draftClasses);
        state.modal.draftClasses = [...current, { className: 'Guerriero', subclassName: '', level: 1, hitDie: 10 }];
        render();
      }
      break;
    }
    case 'remove-multiclass-row': {
      if (state.modal?.type === 'EDIT_CHAR') {
        const idx = parseInt(target.dataset.idx, 10);
        const form = document.getElementById('modal-form');
        const current = readDraftClassesFromForm(form, state.modal.draftClasses);
        if (current.length > 1) {
          state.modal.draftClasses = current.filter((_, i) => i !== idx);
          render();
        }
      }
      break;
    }
    case 'open-hp-modal': state.modal = { type: 'HP_MODAL' }; render(); break;
    case 'open-temp-ac': state.modal = { type: 'TEMP_AC' }; render(); break;
    case 'open-conditions': state.modal = { type: 'CONDITIONS' }; render(); break;
    case 'open-exhaustion': state.modal = { type: 'EXHAUSTION' }; render(); break;
    case 'open-fiendish': state.modal = { type: 'FIENDISH' }; render(); break;
    case 'open-font-of-magic': state.modal = { type: 'FONT_OF_MAGIC' }; render(); break;
    case 'open-bastion': state.modal = { type: 'BASTION' }; render(); break;
    case 'open-level-up': state.modal = { type: 'LEVEL_UP' }; render(); break;
    case 'open-coins': state.modal = { type: 'COINS' }; render(); break;
    case 'open-notes': state.modal = { type: 'NOTES' }; render(); break;
    case 'open-rename-map': state.modal = { type: 'RENAME_MAP' }; render(); break;
    case 'open-map-search': state.modal = { type: 'MAP_SEARCH' }; render(); break;

    case 'select-char':
      state.modal = null;
      persistVault({ ...state.vault, activeCharacterId: target.dataset.id });
      break;
    case 'duplicate-char': {
      const src = state.vault.characters.find(c => c.id === target.dataset.id);
      if (src) {
        const copy = duplicateCharacterObj(src);
        persistVault({ ...state.vault, activeCharacterId: copy.id, characters: [...state.vault.characters, copy] }, `Duplicato ${copy.name}`);
      }
      break;
    }
    case 'confirm-delete-char': {
      if (state.vault.characters.length <= 1) return;
      const rem = state.vault.characters.filter(c => c.id !== target.dataset.id);
      const nextId = state.vault.activeCharacterId === target.dataset.id ? rem[0].id : state.vault.activeCharacterId;
      state.modal = { type: 'VAULT' };
      persistVault({ ...state.vault, activeCharacterId: nextId, characters: rem }, 'Personaggio rimosso');
      break;
    }

    case 'print-pdf':
      state.modal = null;
      render();
      setTimeout(() => window.print(), 120);
      break;
    case 'export-char-json': {
      const safe = ch.name.toLowerCase().replace(/[^a-z0-9]+/g, '_');
      downloadJsonFile(`scheda_${safe}.json`, ch);
      showToast('Scheda esportata in JSON');
      render();
      break;
    }
    case 'export-vault-json':
      downloadJsonFile('nat20_archivio_dnd.json', state.vault);
      showToast('Archivio completo esportato');
      render();
      break;
    case 'trigger-import-json': document.getElementById('import-json-input').click(); break;
    case 'trigger-import-compendium': document.getElementById('import-compendium-input').click(); break;
    case 'trigger-import-map': document.getElementById('import-map-input').click(); break;

    case 'roll-d20':
      pushRoll(rollD20(target.dataset.title || 'Tiro d20', parseInt(target.dataset.bonus || '0', 10), state.rollMode));
      break;
    case 'roll-formula':
      pushRoll(rollFormula(target.dataset.title || 'Tiro dadi', target.dataset.formula || '1d20'));
      break;
    case 'set-roll-mode': state.rollMode = target.dataset.mode; render(); break;
    case 'dismiss-roll': state.latestRoll = null; render(); break;
    case 'dismiss-conc': state.concPrompt = null; render(); break;
    case 'roll-conc-check': {
      if (!state.concPrompt) break;
      const p = state.concPrompt;
      const res = rollD20(`TS Concentrazione (${p.spellName}, CD ${p.dc})`, savingThrowBonus(ch, 'CON'), p.hasAdv ? 'ADVANTAGE' : state.rollMode);
      const passed = res.total >= p.dc;
      state.concPrompt = null;
      pushRoll(res);
      if (!passed) updateActiveChar(c => { c.combat.concentratingOn = null; return c; }, `Concentrazione persa su ${p.spellName}!`);
      else { showToast(`Concentrazione mantenuta! (${res.total} vs CD ${p.dc})`); render(); }
      break;
    }

    case 'toggle-save-prof':
      state.modal = { type: 'CONFIRM_SAVE_PROF', ability: target.dataset.ability };
      render();
      break;
    case 'confirm-toggle-save-prof': {
      const ab = target.dataset.ability;
      state.modal = null;
      updateActiveChar(c => {
        const set = new Set(c.savingThrowProficiencies || []);
        set.has(ab) ? set.delete(ab) : set.add(ab);
        c.savingThrowProficiencies = [...set];
        return c;
      }, 'Competenza TS aggiornata');
      break;
    }
    case 'cycle-skill-prof':
      state.modal = { type: 'EDIT_SKILL_PROF', skill: target.dataset.skill };
      render();
      break;
    case 'toggle-inspiration':
      updateActiveChar(c => { c.heroicInspiration = !c.heroicInspiration; return c; });
      break;
    case 'hp-delta': {
      const delta = parseInt(target.dataset.delta, 10);
      const { character: next, actualDamageTaken } = applyHpDelta(ch, delta);
      if (actualDamageTaken > 0 && next.combat.concentratingOn) {
        const dc = Math.max(10, Math.floor(actualDamageTaken / 2));
        state.concPrompt = { spellName: next.combat.concentratingOn, damageTaken: actualDamageTaken, dc, hasAdv: hasConcentrationAdvantage(next) };
      }
      updateActiveChar(() => next);
      break;
    }
    case 'temp-hp-delta': {
      const d = parseInt(target.dataset.delta, 10);
      updateActiveChar(c => { c.combat.tempHp = Math.max(0, (c.combat.tempHp || 0) + d); return c; });
      break;
    }
    case 'set-temp-hp': {
      const val = parseInt(target.dataset.val, 10);
      updateActiveChar(c => { c.combat.tempHp = Math.max(0, val); return c; }, `PF Temporanei: +${val}`);
      break;
    }
    case 'preset-temp-ac': {
      const b = parseInt(target.dataset.bonus, 10);
      const lbl = target.dataset.label || '';
      state.modal = null;
      updateActiveChar(c => { c.combat.tempAcBonus = b; c.combat.tempAcLabel = lbl; return c; }, b ? `CA temporanea ${formatSigned(b)} (${lbl})` : 'CA temporanea azzerata');
      break;
    }
    case 'toggle-condition': {
      const cond = target.dataset.cond;
      updateActiveChar(c => {
        const list = c.combat.conditions || [];
        c.combat.conditions = list.includes(cond) ? list.filter(x => x !== cond) : [...list, cond];
        return c;
      });
      break;
    }
    case 'set-exhaustion': {
      const v = parseInt(target.dataset.val, 10);
      state.modal = null;
      updateActiveChar(c => { c.combat.exhaustionLevel = v; return c; }, `Indebolimento: Livello ${v}`);
      break;
    }
    case 'set-fiendish': {
      const v = target.dataset.val;
      state.modal = null;
      updateActiveChar(c => { c.combat.fiendishResilienceType = v; return c; }, v ? `Resistenza attiva: ${v}` : 'Resistenza rimossa');
      break;
    }
    case 'create-slot-sp': {
      const lvl = parseInt(target.dataset.level, 10);
      const next = createSlotFromSp(ch, lvl);
      if (next) updateActiveChar(() => next, `Creato/recuperato Slot ${lvl}° liv.`);
      break;
    }
    case 'convert-slot-sp': {
      const lvl = parseInt(target.dataset.level, 10);
      const next = convertSlotToSp(ch, lvl);
      if (next) updateActiveChar(() => next, `Slot ${lvl}° convertito in +${lvl} SP`);
      break;
    }
    case 'charge-bastion': {
      const n = parseInt(target.dataset.n, 10);
      updateActiveChar(c => {
        const sp = (c.resources || []).find(r => (r.name || '').toLowerCase().includes('stregoneria') || (r.name || '').toLowerCase().includes('sorcery'));
        if (!sp || sp.current < n) return c;
        sp.current -= n;
        let ward = (c.resources || []).find(r => (r.name || '').toLowerCase().includes('bastion'));
        if (ward) {
          ward.current = Math.min(ward.max, n);
        } else {
          c.resources = [...(c.resources || []), { id: uid(), name: 'Bastion of Law (d8)', current: n, max: 5, recovery: 'LONG_REST', category: 'Classe', description: 'Scudo Clockwork Soul', resetToZeroOnRest: true }];
        }
        return c;
      }, `Bastion of Law caricato con ${n} d8 (-${n} SP)`);
      break;
    }
    case 'roll-bastion-ward': {
      const n = parseInt(target.dataset.n, 10);
      pushRoll(rollFormula(`Bastion of Law (${n}d8)`, `${n}d8`));
      updateActiveChar(c => {
        const ward = (c.resources || []).find(r => (r.name || '').toLowerCase().includes('bastion'));
        if (ward) ward.current = Math.max(0, ward.current - n);
        return c;
      });
      break;
    }
    case 'set-death-saves':
      updateActiveChar(c => {
        c.combat.deathSaveSuccesses = parseInt(target.dataset.succ, 10);
        c.combat.deathSaveFailures = parseInt(target.dataset.fail, 10);
        return c;
      });
      break;
    case 'roll-death-save': {
      const r = rollD20('TS contro la Morte', 0, 'NORMAL');
      const { character: next, outcome } = applyDeathSaveRoll(ch, r.kept);
      pushRoll(r);
      updateActiveChar(() => next, outcome);
      break;
    }
    case 'long-rest':
      state.modal = null;
      state.concPrompt = null;
      updateActiveChar(c => applyLongRest(c), 'Riposo Lungo completato!');
      break;

    case 'adjust-resource': {
      const id = target.dataset.id;
      const d = parseInt(target.dataset.delta, 10);
      updateActiveChar(c => {
        c.resources = (c.resources || []).map(r => r.id === id ? { ...r, current: Math.max(0, Math.min(r.max, r.current + d)) } : r);
        return c;
      });
      break;
    }
    case 'toggle-pact-slot': {
      const idx = parseInt(target.dataset.idx, 10);
      updateActiveChar(c => {
        const p = c.spellcasting.pactMagic;
        const avail = p.maxSlots - p.usedSlots;
        p.usedSlots = idx < avail ? p.maxSlots - idx : p.maxSlots - (idx + 1);
        return c;
      });
      break;
    }
    case 'toggle-std-slot': {
      const lvl = parseInt(target.dataset.level, 10);
      const idx = parseInt(target.dataset.idx, 10);
      updateActiveChar(c => {
        const s = c.spellcasting.standardSlots.find(x => x.level === lvl);
        if (s) {
          const avail = s.maxSlots - s.usedSlots;
          s.usedSlots = idx < avail ? s.maxSlots - idx : s.maxSlots - (idx + 1);
        }
        return c;
      });
      break;
    }
    case 'cast-spell': {
      const sp = (ch.spellcasting?.spells || []).find(s => s.id === target.dataset.id);
      if (!sp) break;
      updateActiveChar(c => {
        const sc = c.spellcasting;
        const pm = sc.pactMagic;
        if (pm && (pm.maxSlots - pm.usedSlots) > 0 && pm.slotLevel >= sp.level) {
          pm.usedSlots += 1;
        } else {
          const slot = (sc.standardSlots || []).find(s => s.level >= sp.level && (s.maxSlots - s.usedSlots) > 0);
          if (slot) slot.usedSlots += 1;
        }
        if (sp.concentration) c.combat.concentratingOn = sp.name;
        return c;
      }, `Lanciato ${sp.name}${sp.concentration ? ' (Concentrazione attiva)' : ''}`);
      break;
    }
    case 'set-conc':
      updateActiveChar(c => { c.combat.concentratingOn = target.dataset.name; return c; }, `Concentrazione: ${target.dataset.name}`);
      break;
    case 'clear-conc':
      updateActiveChar(c => { c.combat.concentratingOn = null; return c; }, 'Concentrazione terminata');
      break;
    case 'preset-temp-hp': {
      const val = Math.max(0, parseInt(target.dataset.val, 10) || 0);
      state.modal = null;
      updateActiveChar(c => { c.combat.tempHp = val; return c; }, val > 0 ? `PF Temporanei: +${val}` : 'PF Temporanei azzerati');
      break;
    }
    case 'preset-temp-max': {
      const val = Math.max(0, parseInt(target.dataset.val, 10) || 0);
      state.modal = null;
      updateActiveChar(c => {
        const prevBonus = c.combat.tempMaxHpBonus || 0;
        c.combat.tempMaxHpBonus = val;
        if (val > prevBonus) c.combat.currentHp = Math.min(c.combat.maxHp + val, (c.combat.currentHp || 0) + (val - prevBonus));
        else c.combat.currentHp = Math.min(c.combat.maxHp + val, c.combat.currentHp || 0);
        return c;
      }, val > 0 ? `Bonus PF Max (Aid): +${val}` : 'Bonus PF Max azzerato');
      break;
    }

    // Spell filters, prepared toggle & expand
    case 'toggle-expand-spell': {
      const id = target.dataset.id;
      state.ui.expandedSpellIds.has(id) ? state.ui.expandedSpellIds.delete(id) : state.ui.expandedSpellIds.add(id);
      render();
      break;
    }
    case 'clear-spell-query': state.ui.spellFilter.query = ''; render(); break;
    case 'reset-spell-filter':
      state.ui.spellFilter = { query: state.ui.spellFilter.query, level: null, bonus: false, reaction: false, ritual: false, conc: false };
      render();
      break;
    case 'toggle-spell-filter':
      state.ui.spellFilter[target.dataset.key] = !state.ui.spellFilter[target.dataset.key];
      if (target.dataset.key === 'bonus' && state.ui.spellFilter.bonus) state.ui.spellFilter.reaction = false;
      if (target.dataset.key === 'reaction' && state.ui.spellFilter.reaction) state.ui.spellFilter.bonus = false;
      render();
      break;
    case 'set-spell-level': {
      const lvl = parseInt(target.dataset.level, 10);
      state.ui.spellFilter.level = state.ui.spellFilter.level === lvl ? null : lvl;
      render();
      break;
    }
    case 'toggle-spell-prepared':
      state.modal = { type: 'CONFIRM_TOGGLE_PREPARED', id: target.dataset.id };
      render();
      break;
    case 'confirm-toggle-spell-prepared': {
      const id = target.dataset.id;
      state.modal = null;
      updateActiveChar(c => {
        if (c.spellcasting?.spells) {
          c.spellcasting.spells = c.spellcasting.spells.map(sp => sp.id === id ? { ...sp, prepared: !sp.prepared } : sp);
        }
        return c;
      }, 'Stato incantesimo aggiornato');
      break;
    }
    case 'clear-feature-query': state.ui.featureFilter.query = ''; render(); break;
    case 'set-feature-cat': {
      const v = target.dataset.val || null;
      state.ui.featureFilter.category = state.ui.featureFilter.category === v ? null : v;
      render();
      break;
    }
    case 'set-journal-filter':
      state.ui.journalFilter = target.dataset.val || '';
      render();
      break;

    // CRUD Modals
    case 'add-attack': state.modal = { type: 'EDIT_ATTACK', item: null }; render(); break;
    case 'edit-attack': state.modal = { type: 'EDIT_ATTACK', item: (ch.attacks || []).find(x => x.id === target.dataset.id) }; render(); break;
    case 'delete-attack': state.modal = null; updateActiveChar(c => { c.attacks = c.attacks.filter(x => x.id !== target.dataset.id); return c; }, 'Attacco rimosso'); break;
    case 'add-resource': state.modal = { type: 'EDIT_RESOURCE', item: null }; render(); break;
    case 'edit-resource': state.modal = { type: 'EDIT_RESOURCE', item: (ch.resources || []).find(x => x.id === target.dataset.id) }; render(); break;
    case 'delete-resource': state.modal = null; updateActiveChar(c => { c.resources = c.resources.filter(x => x.id !== target.dataset.id); return c; }, 'Risorsa rimossa'); break;
    case 'add-spell': state.modal = { type: 'EDIT_SPELL', item: null }; render(); break;
    case 'edit-spell': state.modal = { type: 'EDIT_SPELL', item: (ch.spellcasting?.spells || []).find(x => x.id === target.dataset.id) }; render(); break;
    case 'delete-spell': state.modal = null; updateActiveChar(c => { c.spellcasting.spells = c.spellcasting.spells.filter(x => x.id !== target.dataset.id); return c; }, 'Incantesimo rimosso'); break;
    case 'add-feature': state.modal = { type: 'EDIT_FEATURE', item: null }; render(); break;
    case 'edit-feature': state.modal = { type: 'EDIT_FEATURE', item: (ch.features || []).find(x => x.id === target.dataset.id) }; render(); break;
    case 'delete-feature': state.modal = null; updateActiveChar(c => { c.features = c.features.filter(x => x.id !== target.dataset.id); return c; }, 'Tratto rimosso'); break;
    case 'add-item': state.modal = { type: 'EDIT_ITEM', item: null }; render(); break;
    case 'edit-item': state.modal = { type: 'EDIT_ITEM', item: (ch.inventory?.items || []).find(x => x.id === target.dataset.id) }; render(); break;
    case 'delete-item': state.modal = null; updateActiveChar(c => { c.inventory.items = c.inventory.items.filter(x => x.id !== target.dataset.id); return c; }, 'Oggetto rimosso'); break;
    case 'set-inv-filter': state.ui.invFilter = target.dataset.val; render(); break;
    case 'item-qty': {
      const id = target.dataset.id;
      const d = parseInt(target.dataset.delta, 10);
      updateActiveChar(c => {
        c.inventory.items = c.inventory.items.map(it => it.id === id ? { ...it, quantity: Math.max(0, it.quantity + d) } : it);
        return c;
      });
      break;
    }
    case 'add-journal': state.modal = { type: 'EDIT_JOURNAL', item: null }; render(); break;
    case 'edit-journal': state.modal = { type: 'EDIT_JOURNAL', item: (ch.journalEntries || []).find(x => x.id === target.dataset.id) }; render(); break;
    case 'delete-journal': state.modal = null; updateActiveChar(c => { c.journalEntries = (c.journalEntries || []).filter(x => x.id !== target.dataset.id); return c; }, 'Voce eliminata'); break;
    case 'toggle-journal-done':
      updateActiveChar(c => {
        c.journalEntries = (c.journalEntries || []).map(j => j.id === target.dataset.id ? { ...j, completed: !j.completed } : j);
        return c;
      });
      break;

    // Compendium Actions
    case 'set-comp-tab': state.ui.compendiumTab = target.dataset.tab; render(); break;
    case 'toggle-comp-filters': {
      const t = target.dataset.target;
      let opened = false;
      if (t === 'spell') { state.ui.compSpell.showFilters = !state.ui.compSpell.showFilters; opened = state.ui.compSpell.showFilters; }
      else if (t === 'creature') { state.ui.compCreature.showFilters = !state.ui.compCreature.showFilters; opened = state.ui.compCreature.showFilters; }
      else if (t === 'item') { state.ui.compItem.showFilters = !state.ui.compItem.showFilters; opened = state.ui.compItem.showFilters; }
      render();
      if (opened) {
        document.querySelector('.scroll-pane')?.scrollTo({ top: 0, behavior: 'smooth' });
      }
      break;
    }
    case 'toggle-comp-expand': {
      const id = target.dataset.id;
      state.ui.expandedCompIds.has(id) ? state.ui.expandedCompIds.delete(id) : state.ui.expandedCompIds.add(id);
      render();
      break;
    }
    case 'clear-comp-spell-query': state.ui.compSpell.query = ''; render(); break;
    case 'comp-spell-cls': state.ui.compSpell.onlyPg = false; state.ui.compSpell.cls = target.dataset.val; render(); break;
    case 'comp-spell-only-pg': state.ui.compSpell.onlyPg = !state.ui.compSpell.onlyPg; if (state.ui.compSpell.onlyPg) state.ui.compSpell.cls = ''; render(); break;
    case 'comp-spell-lvl': state.ui.compSpell.level = target.dataset.val === '' ? null : parseInt(target.dataset.val, 10); render(); break;
    case 'comp-spell-flag': state.ui.compSpell[target.dataset.key] = !state.ui.compSpell[target.dataset.key]; render(); break;
    case 'comp-spell-reset':
      state.ui.compSpell = { query: '', cls: '', onlyPg: false, level: null, school: '', bonus: false, reaction: false, ritual: false, conc: false, limit: 80, showFilters: state.ui.compSpell.showFilters };
      render();
      break;
    case 'clear-comp-creature-query': state.ui.compCreature.query = ''; render(); break;
    case 'comp-creature-mode': state.ui.compCreature.mode = target.dataset.val; render(); break;
    case 'comp-creature-cr': state.ui.compCreature.maxCr = target.dataset.val === '' ? null : parseFloat(target.dataset.val); render(); break;
    case 'comp-creature-flag': state.ui.compCreature[target.dataset.key] = !state.ui.compCreature[target.dataset.key]; render(); break;
    case 'creature-hp': {
      const id = target.dataset.id;
      const max = parseInt(target.dataset.max, 10);
      const cur = state.ui.creatureHp.has(id) ? state.ui.creatureHp.get(id) : max;
      if (target.dataset.reset) state.ui.creatureHp.set(id, max);
      else state.ui.creatureHp.set(id, Math.max(0, Math.min(max, cur + parseInt(target.dataset.delta, 10))));
      render();
      break;
    }
    case 'clear-comp-item-query': state.ui.compItem.query = ''; render(); break;
    case 'comp-item-kind': state.ui.compItem.kind = target.dataset.val; render(); break;
    case 'comp-item-rarity': state.ui.compItem.rarity = target.dataset.val; if (!target.dataset.val) state.ui.compItem.attune = false; render(); break;
    case 'comp-item-attune': state.ui.compItem.attune = !state.ui.compItem.attune; render(); break;
    case 'comp-rule-cat': state.ui.compRule.cat = target.dataset.val; render(); break;
    case 'comp-opt-cat': state.ui.compOption.cat = target.dataset.val; render(); break;
    case 'comp-more': {
      const t = target.dataset.target;
      if (t === 'spell') state.ui.compSpell.limit += 100;
      else if (t === 'creature') state.ui.compCreature.limit += 100;
      else if (t === 'item') state.ui.compItem.limit += 100;
      render();
      break;
    }
    case 'add-comp-spell': {
      const sp = state.compendium.spells.find(s => s.id === target.dataset.id);
      if (!sp) break;
      const entry = compendiumSpellToEntry(sp, ch);
      updateActiveChar(c => {
        if (!c.spellcasting) c.spellcasting = { enabled: true, classLabel: c.classes[0]?.className || 'Incantatore', ability: 'CHA', pactMagic: null, standardSlots: [], spells: [] };
        c.spellcasting.enabled = true;
        c.spellcasting.spells = [...(c.spellcasting.spells || []), entry].sort((a, b) => (a.level - b.level) || a.name.localeCompare(b.name));
        return c;
      }, `Aggiunto ${sp.name} al Grimorio di ${ch.name}`);
      break;
    }
    case 'add-comp-item': {
      const it = state.compendium.items.find(x => x.id === target.dataset.id);
      if (!it) break;
      updateActiveChar(c => {
        const list = c.inventory.items || [];
        const ex = list.find(x => x.name.trim().toLowerCase() === it.name.trim().toLowerCase());
        c.inventory.items = ex ? list.map(x => x.id === ex.id ? { ...x, quantity: x.quantity + 1 } : x) : [...list, compendiumItemToInventory(it)];
        return c;
      }, `Aggiunto ${it.name} allo Zaino di ${ch.name}`);
      break;
    }
    case 'add-comp-weapon': {
      const it = state.compendium.items.find(x => x.id === target.dataset.id);
      if (!it) break;
      updateActiveChar(c => { c.attacks = [...(c.attacks || []), compendiumWeaponToAttack(it, c)]; return c; }, `Aggiunto attacco ${it.name}`);
      break;
    }
    case 'add-class-option': {
      const opt = CLASS_OPTIONS.find(o => o.id === target.dataset.id);
      if (!opt) break;
      updateActiveChar(c => {
        c.features = [...(c.features || []), {
          id: uid(), name: opt.name, category: opt.category === 'Talenti' ? 'FEAT' : 'CLASS',
          source: [opt.sourceClass, opt.category].filter(Boolean).join(' • '),
          actionType: opt.prerequisite ? `Prereq: ${opt.prerequisite}` : '',
          description: opt.summary
        }];
        return c;
      }, `Aggiunto ${opt.name} ai Tratti di ${ch.name}`);
      break;
    }

    // Maps Actions
    case 'select-map':
      persistVault({ ...state.vault, activeMapId: target.dataset.id });
      break;
    case 'delete-map':
      state.modal = { type: 'CONFIRM_DELETE_MAP', id: target.dataset.id };
      render();
      break;
    case 'confirm-delete-map': {
      const id = target.dataset.id;
      state.modal = null;
      deleteMapImageDataUrl(id);
      const rem = state.vault.maps.filter(m => m.id !== id);
      persistVault({ ...state.vault, activeMapId: rem[0]?.id || null, maps: rem }, 'Mappa eliminata');
      break;
    }
    case 'focus-map-point':
      state.modal = null;
      pendingMapFocus = { x: parseFloat(target.dataset.x), y: parseFloat(target.dataset.y), zoom: 3.4 };
      render();
      break;
    case 'move-party-landmark': {
      const nx = parseFloat(target.dataset.x);
      const ny = parseFloat(target.dataset.y);
      const name = target.dataset.name;
      state.modal = null;
      pendingMapFocus = { x: nx, y: ny, zoom: 3.2 };
      const maps = state.vault.maps.map(m => {
        if (m.id !== activeMap.id) return m;
        const others = (m.pins || []).filter(p => !p.isPartyLocation);
        return { ...m, pins: [{ id: uid(), title: `Gruppo (${name})`, note: 'Posizione attuale del gruppo.', normX: nx, normY: ny, isPartyLocation: true }, ...others] };
      });
      persistVault({ ...state.vault, maps }, `Gruppo spostato a ${name}`);
      break;
    }
    case 'delete-map-pin': {
      const pinId = target.dataset.id;
      const maps = state.vault.maps.map(m => m.id === activeMap.id ? { ...m, pins: (m.pins || []).filter(p => p.id !== pinId) } : m);
      persistVault({ ...state.vault, maps }, 'Segnaposto rimosso');
      break;
    }
  }
});

// Live search inputs & dropdowns
document.addEventListener('input', (e) => {
  const k = e.target.dataset.input;
  if (!k) return;
  const v = e.target.value;
  if (k === 'spell-query') state.ui.spellFilter.query = v;
  else if (k === 'feature-query') state.ui.featureFilter.query = v;
  else if (k === 'comp-spell-query') state.ui.compSpell.query = v;
  else if (k === 'comp-creature-query') state.ui.compCreature.query = v;
  else if (k === 'comp-item-query') state.ui.compItem.query = v;
  else if (k === 'comp-rule-query') state.ui.compRule.query = v;
  else if (k === 'comp-opt-query') state.ui.compOption.query = v;
  render();
});

document.addEventListener('change', (e) => {
  if (e.target.dataset.change === 'comp-spell-school') {
    state.ui.compSpell.school = e.target.value;
    render();
  }
});

// Form submissions
document.addEventListener('submit', (e) => {
  const form = e.target;
  const kind = form.dataset.submit;
  if (!kind) return;
  e.preventDefault();
  const fd = new FormData(form);
  const ch = getActiveChar();

  switch (kind) {
    case 'create-char': {
      const created = createCharacterFromTemplate({
        name: fd.get('name'), species: fd.get('species'), templateId: fd.get('templateId'), ruleset: fd.get('ruleset')
      });
      state.modal = null;
      persistVault({ ...state.vault, activeCharacterId: created.id, characters: [...state.vault.characters, created] }, `Creato ${created.name}`);
      break;
    }
    case 'rename-char': {
      const id = fd.get('id');
      const name = String(fd.get('name') || '').trim();
      if (!name) break;
      state.modal = { type: 'VAULT' };
      const chars = state.vault.characters.map(c => c.id === id ? { ...c, name } : c);
      persistVault({ ...state.vault, characters: chars }, `Rinominato in "${name}"`);
      break;
    }
    case 'roll-custom-formula': {
      const f = String(fd.get('formula') || '').trim();
      if (f) pushRoll(rollFormula(`Tiro ${f}`, f));
      break;
    }
    case 'short-rest': {
      const hd = parseInt(fd.get('hd') || '0', 10);
      const heal = parseInt(fd.get('heal') || '0', 10);
      state.modal = null;
      updateActiveChar(c => applyShortRest(c, heal, hd), 'Riposo Breve completato!');
      break;
    }
    case 'save-hp-modal': {
      const dmg = parseInt(fd.get('dmg') || '0', 10);
      const heal = parseInt(fd.get('heal') || '0', 10);
      const tempHp = Math.max(0, parseInt(fd.get('tempHp') || '0', 10));
      const tempMax = Math.max(0, parseInt(fd.get('tempMax') || '0', 10));
      state.modal = null;
      updateActiveChar(c => {
        c.combat.tempHp = tempHp;
        c.combat.tempMaxHpBonus = tempMax;
        let cur = c;
        if (dmg > 0) {
          const res = applyHpDelta(cur, -dmg);
          cur = res.character;
          if (cur.combat.concentratingOn) {
            state.concPrompt = { spellName: cur.combat.concentratingOn, damageTaken: dmg, dc: Math.max(10, Math.floor(dmg / 2)), hasAdv: hasConcentrationAdvantage(cur) };
          }
        }
        if (heal > 0) cur = applyHpDelta(cur, heal).character;
        return cur;
      }, 'PF aggiornati');
      break;
    }
    case 'save-temp-ac':
      state.modal = null;
      updateActiveChar(c => {
        c.combat.tempAcBonus = parseInt(fd.get('bonus') || '0', 10);
        c.combat.tempAcLabel = String(fd.get('label') || '').trim();
        return c;
      }, 'CA temporanea salvata');
      break;
    case 'save-conc':
      updateActiveChar(c => {
        const v = String(fd.get('conc') || '').trim();
        c.combat.concentratingOn = v || null;
        return c;
      }, 'Concentrazione aggiornata');
      break;
    case 'level-up': {
      const idx = parseInt(fd.get('classIdx') || '0', 10);
      const gain = parseInt(fd.get('hpGain') || '5', 10);
      const auto = fd.get('autoSlots') === 'on';
      state.modal = null;
      updateActiveChar(c => applyLevelUp(c, idx, gain, auto), 'Salita di livello completata!');
      break;
    }
    case 'edit-char':
      state.modal = null;
      updateActiveChar(c => {
        c.name = String(fd.get('name') || c.name).trim();
        c.species = String(fd.get('species') || '').trim();
        const cnt = Math.max(1, parseInt(fd.get('classCount') || '1', 10));
        const newClasses = [];
        for (let i = 0; i < cnt; i++) {
          const cn = String(fd.get(`cls_name_${i}`) || '').trim();
          if (cn) {
            newClasses.push({
              className: cn,
              subclassName: String(fd.get(`cls_sub_${i}`) || '').trim(),
              level: Math.max(1, Math.min(20, parseInt(fd.get(`cls_lvl_${i}`) || '1', 10))),
              hitDie: Math.max(4, Math.min(12, parseInt(fd.get(`cls_hd_${i}`) || '8', 10)))
            });
          }
        }
        if (newClasses.length > 0) c.classes = newClasses;
        for (const ab of ['STR', 'DEX', 'CON', 'INT', 'WIS', 'CHA']) {
          c.abilityScores[ab] = Math.max(1, Math.min(30, parseInt(fd.get(`ab_${ab}`) || '10', 10)));
        }
        c.combat.armorClass = parseInt(fd.get('ac') || '10', 10);
        c.combat.maxHp = Math.max(1, parseInt(fd.get('maxHp') || '10', 10));
        c.combat.speedText = String(fd.get('speed') || '9 m (30 ft.)').trim();
        c.accent = fd.get('accent') || c.accent;
        c.ruleset = fd.get('ruleset') || c.ruleset;
        return c;
      }, 'Scheda aggiornata');
      break;
    case 'save-spellcasting': {
      state.modal = null;
      const enabled = fd.get('enabled') === 'on';
      const classLabel = String(fd.get('classLabel') || '').trim();
      const ability = fd.get('ability') || 'CHA';
      const dcRaw = String(fd.get('dcOverride') || '').trim();
      const atkRaw = String(fd.get('atkOverride') || '').trim();
      const pactMax = Math.max(0, parseInt(fd.get('pactMax') || '0', 10));
      const pactLevel = Math.max(1, Math.min(5, parseInt(fd.get('pactLevel') || '1', 10)));
      updateActiveChar(c => {
        const prev = c.spellcasting || { spells: [], standardSlots: [] };
        const stdSlots = [];
        for (let l = 1; l <= 9; l++) {
          const mx = Math.max(0, parseInt(fd.get(`slot_${l}`) || '0', 10));
          if (mx > 0) {
            const old = (prev.standardSlots || []).find(s => s.level === l);
            stdSlots.push({ level: l, maxSlots: mx, usedSlots: old ? Math.min(old.usedSlots, mx) : 0 });
          }
        }
        c.spellcasting = {
          enabled,
          classLabel,
          ability,
          saveDcOverride: dcRaw === '' ? null : parseInt(dcRaw, 10),
          attackBonusOverride: atkRaw === '' ? null : parseInt(atkRaw, 10),
          pactMagic: pactMax > 0 ? { slotLevel: pactLevel, maxSlots: pactMax, usedSlots: Math.min(prev.pactMagic?.usedSlots || 0, pactMax) } : null,
          standardSlots: stdSlots,
          spells: prev.spells || []
        };
        return c;
      }, 'Slot magia aggiornati');
      break;
    }
    case 'save-attack': {
      const id = String(fd.get('id') || '');
      const item = { id: id || uid(), name: String(fd.get('name')).trim(), hitBonus: String(fd.get('hitBonus')).trim(), damage: String(fd.get('damage')).trim(), damageType: String(fd.get('damageType')).trim(), notes: String(fd.get('notes')).trim(), category: 'WEAPON' };
      state.modal = null;
      updateActiveChar(c => {
        c.attacks = id ? c.attacks.map(x => x.id === id ? item : x) : [...(c.attacks || []), item];
        return c;
      }, 'Attacco salvato');
      break;
    }
    case 'save-resource': {
      const id = String(fd.get('id') || '');
      const max = Math.max(1, parseInt(fd.get('max') || '1', 10));
      const cur = Math.max(0, Math.min(max, parseInt(fd.get('current') || '0', 10)));
      const item = { id: id || uid(), name: String(fd.get('name')).trim(), current: cur, max, recovery: fd.get('recovery'), category: 'Classe', description: String(fd.get('description') || '').trim(), resetToZeroOnRest: false };
      state.modal = null;
      updateActiveChar(c => {
        c.resources = id ? c.resources.map(x => x.id === id ? item : x) : [...(c.resources || []), item];
        return c;
      }, 'Risorsa salvata');
      break;
    }
    case 'save-spell': {
      const id = String(fd.get('id') || '');
      const item = {
        id: id || uid(), name: String(fd.get('name')).trim(), level: parseInt(fd.get('level') || '0', 10),
        source: 'Manuale', saveOrAttack: String(fd.get('saveOrAttack') || '').trim(),
        castingTime: String(fd.get('castingTime') || '1A').trim(), range: String(fd.get('range') || '').trim(),
        components: String(fd.get('components') || '').trim(), duration: String(fd.get('duration') || '').trim(),
        concentration: fd.get('concentration') === 'on', ritual: fd.get('ritual') === 'on', prepared: true,
        damageFormula: String(fd.get('damageFormula') || '').trim(), description: String(fd.get('description') || '').trim()
      };
      state.modal = null;
      updateActiveChar(c => {
        if (!c.spellcasting) c.spellcasting = { enabled: true, classLabel: c.classes[0]?.className || 'Incantatore', ability: 'CHA', pactMagic: null, standardSlots: [], spells: [] };
        c.spellcasting.enabled = true;
        c.spellcasting.spells = (id ? c.spellcasting.spells.map(x => x.id === id ? item : x) : [...c.spellcasting.spells, item]).sort((a, b) => (a.level - b.level) || a.name.localeCompare(b.name));
        return c;
      }, 'Incantesimo salvato');
      break;
    }
    case 'save-feature': {
      const id = String(fd.get('id') || '');
      const item = { id: id || uid(), name: String(fd.get('name')).trim(), category: fd.get('category'), source: String(fd.get('source') || '').trim(), actionType: '', description: String(fd.get('description') || '').trim() };
      state.modal = null;
      updateActiveChar(c => { c.features = id ? c.features.map(x => x.id === id ? item : x) : [...(c.features || []), item]; return c; }, 'Tratto salvato');
      break;
    }
    case 'save-item': {
      const id = String(fd.get('id') || '');
      const item = { id: id || uid(), name: String(fd.get('name')).trim(), quantity: parseInt(fd.get('quantity') || '1', 10), weightLb: parseFloat(fd.get('weightLb') || '0'), equipped: fd.get('equipped') === 'on', attuned: fd.get('attuned') === 'on', notes: String(fd.get('notes') || '').trim() };
      state.modal = null;
      updateActiveChar(c => { c.inventory.items = id ? c.inventory.items.map(x => x.id === id ? item : x) : [...(c.inventory.items || []), item]; return c; }, 'Oggetto salvato');
      break;
    }
    case 'save-coins':
      state.modal = null;
      updateActiveChar(c => {
        for (const k of ['cp', 'sp', 'ep', 'gp', 'pp']) c.inventory[k] = Math.max(0, parseInt(fd.get(k) || '0', 10));
        return c;
      }, 'Monete aggiornate');
      break;
    case 'save-notes':
      state.modal = null;
      updateActiveChar(c => {
        c.profile = c.profile || {};
        c.profile.backstory = String(fd.get('backstory') || '');
        c.profile.sessionNotes = String(fd.get('sessionNotes') || '');
        return c;
      }, 'Note salvate');
      break;
    case 'save-journal': {
      const id = String(fd.get('id') || '');
      const cat = String(fd.get('category') || 'SESSION');
      const dateStr = String(fd.get('dateLabel') || '').trim() || new Date().toLocaleDateString('it-IT');
      const item = { id: id || uid(), category: cat, title: String(fd.get('title')).trim(), content: String(fd.get('content') || '').trim(), dateLabel: dateStr, completed: false };
      state.modal = null;
      updateActiveChar(c => { c.journalEntries = id ? (c.journalEntries || []).map(x => x.id === id ? { ...x, ...item, completed: !!x.completed } : x) : [item, ...(c.journalEntries || [])]; return c; }, 'Voce diario salvata');
      break;
    }
    case 'add-map-pin': {
      const mp = getActiveMap();
      if (!mp) break;
      const nx = parseFloat(fd.get('nx'));
      const ny = parseFloat(fd.get('ny'));
      const title = String(fd.get('title') || 'Segnaposto').trim();
      const note = String(fd.get('note') || '').trim();
      const isParty = fd.get('isParty') === 'on';
      state.modal = null;
      const maps = state.vault.maps.map(m => {
        if (m.id !== mp.id) return m;
        const others = isParty ? (m.pins || []).filter(p => !p.isPartyLocation) : (m.pins || []);
        const pin = { id: uid(), title: isParty ? `Gruppo (${title})` : title, note, normX: nx, normY: ny, isPartyLocation: isParty };
        return { ...m, pins: isParty ? [pin, ...others] : [...others, pin] };
      });
      persistVault({ ...state.vault, maps }, isParty ? 'Posizione gruppo aggiornata' : `Pin "${title}" aggiunto`);
      break;
    }
    case 'save-skill-prof': {
      const sk = String(fd.get('skill') || '');
      const lvl = String(fd.get('level') || 'NONE');
      state.modal = null;
      updateActiveChar(c => {
        c.skillProficiencies = c.skillProficiencies || {};
        if (lvl === 'NONE') delete c.skillProficiencies[sk];
        else c.skillProficiencies[sk] = lvl;
        return c;
      }, 'Competenza abilità aggiornata');
      break;
    }
    case 'rename-map': {
      const mp = getActiveMap();
      if (!mp) break;
      const name = String(fd.get('name') || '').trim();
      const sub = String(fd.get('subtitle') || '').trim();
      if (!name) break;
      state.modal = null;
      const maps = state.vault.maps.map(m => m.id === mp.id ? { ...m, name, regionSubtitle: sub } : m);
      persistVault({ ...state.vault, maps }, `Mappa rinominata in "${name}"`);
      break;
    }
  }
});

// Hidden file inputs for JSON Import, Compendium JSON Import, and Local Map Image Import
function wireFileInputs() {
  document.getElementById('import-json-input').addEventListener('change', async (e) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const text = await file.text();
      const imported = parseImportedCharactersJson(text);
      const merged = [...state.vault.characters];
      let lastId = state.vault.activeCharacterId;
      for (const inc of imported) {
        if (merged.some(c => c.id === inc.id)) {
          const copy = { ...inc, id: uid(), name: `${inc.name} (Importato)` };
          merged.push(copy);
          lastId = copy.id;
        } else {
          merged.push(inc);
          lastId = inc.id;
        }
      }
      state.modal = null;
      persistVault({ ...state.vault, activeCharacterId: lastId, characters: merged }, imported.length === 1 ? `Importato ${imported[0].name}` : `Importati ${imported.length} personaggi`);
    } catch (err) {
      showToast(`Errore JSON: ${err.message}`);
      render();
    }
  });

  document.getElementById('import-compendium-input').addEventListener('change', async (e) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const parsed = JSON.parse(await file.text());
      const list = Array.isArray(parsed) ? parsed : [parsed];
      const valid = list.filter(s => s && s.name).map(s => ({ ...s, id: s.id || `custom-${uid()}`, source: s.source || 'Homebrew' }));
      if (!valid.length) throw new Error('Nessun incantesimo valido nel JSON');
      const existing = loadCustomCompendiumSpells();
      const mergedCustom = mergeCompendiumSpells(existing, valid);
      saveCustomCompendiumSpells(mergedCustom);
      state.compendium.spells = mergeCompendiumSpells(state.compendium.spells, valid);
      showToast(`Importati ${valid.length} incantesimi nel Compendio`);
      render();
    } catch (err) {
      showToast(`Errore importazione: ${err.message}`);
      render();
    }
  });

  document.getElementById('import-map-input').addEventListener('change', async (e) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    const reader = new FileReader();
    reader.onload = async () => {
      const mapId = `custom-map-${uid()}`;
      const cleanName = file.name.replace(/\.[^.]+$/, '') || 'Mappa Locale';
      await saveMapImageDataUrl(mapId, reader.result);
      const newMap = { id: mapId, name: cleanName, regionSubtitle: 'Mappa locale offline', builtInKey: null, assetPath: null, localImagePath: mapId, pins: [] };
      persistVault({ ...state.vault, activeMapId: mapId, maps: [...state.vault.maps, newMap] }, `Mappa "${cleanName}" importata in locale`);
    };
    reader.readAsDataURL(file);
  });
}

window.addEventListener('resize', () => render());

// Smooth mouse-wheel horizontal scrolling on chip bars (since horizontal scrollbars are hidden)
document.addEventListener('wheel', (e) => {
  const scroller = e.target.closest('.row-scroll');
  if (!scroller || scroller.scrollWidth <= scroller.clientWidth) return;
  if (Math.abs(e.deltaY) > Math.abs(e.deltaX)) {
    scroller.scrollLeft += e.deltaY;
    e.preventDefault();
  }
}, { passive: false });

function readDraftClassesFromForm(form, fallback) {
  if (!form) return fallback || [];
  const fd = new FormData(form);
  const cnt = Math.max(1, parseInt(fd.get('classCount') || '1', 10));
  const out = [];
  for (let i = 0; i < cnt; i++) {
    out.push({
      className: String(fd.get(`cls_name_${i}`) || ''),
      subclassName: String(fd.get(`cls_sub_${i}`) || ''),
      level: Math.max(1, parseInt(fd.get(`cls_lvl_${i}`) || '1', 10)),
      hitDie: Math.max(4, parseInt(fd.get(`cls_hd_${i}`) || '8', 10))
    });
  }
  return out;
}

// Bootstrap App
async function init() {
  wireFileInputs();
  const [vault, compendium] = await Promise.all([loadInitialVault(), loadCompendiumAssets()]);
  state.vault = vault;
  state.compendium = compendium;
  state.loaded = true;
  if (vault.keepScreenOn) syncWakeLock(true);
  render();

  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('./sw.js').then((reg) => {
      reg.addEventListener('updatefound', () => {
        const nw = reg.installing;
        if (!nw) return;
        nw.addEventListener('statechange', () => {
          if (nw.state === 'installed' && navigator.serviceWorker.controller) {
            showToast('Nuova versione di Nat20 pronta! Ricarica la pagina per aggiornare.');
            render();
          }
        });
      });
    }).catch(() => {});
  }
}

init();
