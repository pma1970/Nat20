// All Modals & Editors for Nat20 Web SPA
export const APP_VERSION = '1.2.3';
import { icon } from './icons.js';
import { esc } from './sections.js';
import {
  ABILITIES, ABILITY_MAP, SKILLS, ACCENTS, RULESET_LABELS, STANDARD_CONDITIONS, DAMAGE_TYPES,
  CHARACTER_TEMPLATES, SORCERY_SLOT_COST,
  classSummary, effectiveMaxHp, effectiveArmorClass, hitDiceAvailable, hitDiceSummary,
  abilityModifier, proficiencyBonus, formatSigned,
  savingThrowBonus, skillBonus, passiveScore, initiativeBonus, totalLevel,
  spellSaveDc, spellAttackBonus, totalWeightLb, carryCapacityLb, attunedItemCount
} from './dnd-logic.js';
import { getLandmarksForMap } from './maps-ui.js';

function modalShell(title, bodyHtml, footHtml = `<button class="btn" type="button" data-action="close-modal">Chiudi</button>`) {
  return `
    <div class="modal-backdrop" data-action="backdrop-close">
      <div class="modal-card">
        <div class="modal-head">
          <h3>${title}</h3>
          <button class="icon-btn sm" type="button" data-action="close-modal">${icon('close', 18)}</button>
        </div>
        <div class="modal-body">${bodyHtml}</div>
        <div class="modal-foot">${footHtml}</div>
      </div>
    </div>`;
}

export function renderModal(state) {
  const m = state.modal;
  if (!m) return '';
  const ch = state.activeCharacter;
  const vault = state.vault;

  switch (m.type) {
    case 'VAULT': {
      const listHtml = vault.characters.map(c => {
        const active = c.id === vault.activeCharacterId;
        return `
          <div class="card ${active ? 'accent-border' : ''} row-between" style="${active ? 'background:var(--accent-dim)' : ''}">
            <div style="flex:1;min-width:0;cursor:pointer" data-action="select-char" data-id="${esc(c.id)}">
              <strong>${esc(c.name)}</strong>
              <div style="font-size:12px">${esc(c.species)} • ${esc(classSummary(c))}</div>
              <div style="font-size:11px;color:var(--text-muted)">PF ${c.combat.currentHp}/${effectiveMaxHp(c)} • CA ${effectiveArmorClass(c)} • ${RULESET_LABELS[c.ruleset] || c.ruleset}</div>
            </div>
            <div class="row" style="gap:2px">
              <button class="icon-btn sm" data-action="open-rename-char" data-id="${esc(c.id)}" title="Rinomina">${icon('edit', 16)}</button>
              <button class="icon-btn sm" data-action="duplicate-char" data-id="${esc(c.id)}" title="Duplica">${icon('copy', 16)}</button>
              ${vault.characters.length > 1 ? `<button class="icon-btn sm danger" data-action="open-delete-char" data-id="${esc(c.id)}" title="Elimina">${icon('trash', 16)}</button>` : ''}
            </div>
          </div>`;
      }).join('');
      return modalShell(
        `Archivio Personaggi <button class="btn tonal sm" style="margin-left:8px" data-action="open-create-char">${icon('plus', 14)} Nuovo</button>`,
        `<div class="stack-sm">${listHtml}</div>
         <hr style="border:0;border-top:1px solid var(--border);margin:4px 0">
         <div class="form-grid-2">
           <button class="btn tonal" data-action="open-level-up">${icon('arrowUp', 15)} Sali di Livello</button>
           <button class="btn" data-action="print-pdf">${icon('printer', 15)} Stampa / PDF A4</button>
           <button class="btn" data-action="export-char-json">${icon('download', 15)} Esporta PG (.json)</button>
           <button class="btn" data-action="export-vault-json">${icon('download', 15)} Backup Archivio</button>
         </div>
         <button class="btn full" data-action="trigger-import-json">${icon('upload', 15)} Importa Scheda / Backup JSON (anche da Android!)</button>`,
        `<span style="margin-right:auto;font-size:11.5px;color:var(--text-muted);align-self:center">Nat20 v${APP_VERSION} (Web PWA) • 100% Offline</span><button class="btn" type="button" data-action="close-modal">Chiudi</button>`
      );
    }

    case 'CREATE_CHAR':
      return modalShell(
        'Nuovo Personaggio',
        `<form id="modal-form" data-submit="create-char" class="stack">
          <div class="field"><label>Nome</label><input class="input" name="name" required placeholder="Es. Lyra, Thorin..." /></div>
          <div class="field"><label>Specie / Razza</label><input class="input" name="species" placeholder="Es. Elfo dei Boschi, Nano..." value="Umano" /></div>
          <div class="field"><label>Archetipo iniziale</label>
            <select class="select" name="templateId">${CHARACTER_TEMPLATES.map(t => `<option value="${t.id}">${esc(t.label)}</option>`).join('')}</select>
          </div>
          <div class="field"><label>Regolamento</label>
            <select class="select" name="ruleset">
              <option value="HYBRID_HOMEBREW">2014 / 2024 + Homebrew</option>
              <option value="DND_2014">D&D 5e (2014)</option>
              <option value="DND_2024">D&D 5.5e (2024)</option>
            </select>
          </div>
        </form>`,
        `<button class="btn" data-action="open-vault">Indietro</button><button class="btn primary" type="submit" form="modal-form">Crea Personaggio</button>`
      );

    case 'RENAME_CHAR': {
      const t = vault.characters.find(c => c.id === m.id);
      if (!t) return '';
      return modalShell(
        'Rinomina Personaggio',
        `<form id="modal-form" data-submit="rename-char" class="stack">
          <input type="hidden" name="id" value="${esc(t.id)}" />
          <div class="field"><label>Nuovo Nome</label><input class="input" name="name" required value="${esc(t.name)}" /></div>
        </form>`,
        `<button class="btn" data-action="open-vault">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'DELETE_CHAR': {
      const t = vault.characters.find(c => c.id === m.id);
      if (!t) return '';
      return modalShell(
        'Elimina Personaggio',
        `<p style="margin:0">Vuoi eliminare definitivamente <strong>${esc(t.name)}</strong> (${esc(t.species)} • ${esc(classSummary(t))})?</p><p style="margin:0;color:var(--text-muted);font-size:12.5px">L'operazione non può essere annullata.</p>`,
        `<button class="btn" data-action="open-vault">Annulla</button><button class="btn danger-solid" data-action="confirm-delete-char" data-id="${esc(t.id)}">Elimina</button>`
      );
    }

    case 'DICE': {
      const mode = state.rollMode;
      const hist = state.rollHistory || [];
      return modalShell(
        'Lancia-Dadi',
        `<div class="row-wrap">
          <button class="chip ${mode === 'NORMAL' ? 'active' : ''}" data-action="set-roll-mode" data-mode="NORMAL">Normale</button>
          <button class="chip ${mode === 'ADVANTAGE' ? 'active' : ''}" data-action="set-roll-mode" data-mode="ADVANTAGE">Vantaggio</button>
          <button class="chip ${mode === 'DISADVANTAGE' ? 'active' : ''}" data-action="set-roll-mode" data-mode="DISADVANTAGE">Svantaggio</button>
        </div>
        <div class="row-wrap">
          ${[4, 6, 8, 10, 12, 20, 100].map(d => `<button class="btn tonal" data-action="roll-formula" data-title="1d${d}" data-formula="1d${d}">d${d}</button>`).join('')}
        </div>
        <form id="dice-formula-form" data-submit="roll-custom-formula" class="row">
          <input class="input" name="formula" placeholder="Formula libera (es. 8d6, 2d8+5, 1d20+9)..." required />
          <button class="btn primary" type="submit">Tira</button>
        </form>
        <div class="stack-sm">
          <strong style="font-size:12px;color:var(--text-muted)">Cronologia tiri</strong>
          ${hist.length === 0 ? `<div style="font-size:12px;color:var(--text-muted)">Nessun tiro recente.</div>` : hist.slice(0, 10).map(r => `
            <div class="subcard row-between">
              <div>
                <strong>${esc(r.title)}</strong> <span style="font-size:11px;color:var(--text-muted)">(${r.timestamp})</span>
                <div style="font-size:11.5px;color:var(--text-muted)">${esc(r.formula)} → [${r.rolls.join(', ')}]</div>
              </div>
              <strong style="font-size:18px;color:${r.isNat20 ? 'var(--gold)' : r.isNat1 ? 'var(--red)' : 'var(--accent)'}">${r.total}</strong>
            </div>`).join('')}
        </div>`
      );
    }

    case 'REST': {
      const availHd = hitDiceAvailable(ch);
      return modalShell(
        `Riposo — ${esc(ch.name)}`,
        `<div class="subcard stack-sm">
          <strong style="color:var(--accent)">Riposo Breve (1 ora)</strong>
          <div style="font-size:12px;color:var(--text-muted)">Recupera Pact Magic (Warlock) e risorse da Riposo Breve. Dadi Vita disponibili: ${availHd} (${hitDiceSummary(ch)}).</div>
          <form id="short-rest-form" data-submit="short-rest" class="form-grid-2">
            <div class="field"><label>Dadi Vita usati</label><input class="input" type="number" name="hd" min="0" max="${availHd}" value="0" /></div>
            <div class="field"><label>PF curati</label><input class="input" type="number" name="heal" min="0" value="0" /></div>
            <button class="btn tonal full" style="grid-column:1/-1" type="submit">Fai Riposo Breve</button>
          </form>
        </div>
        <div class="subcard stack-sm" style="border-color:var(--accent-border)">
          <strong style="color:var(--green)">Riposo Lungo (8 ore)</strong>
          <div style="font-size:12px;color:var(--text-muted)">• Ripristina tutti i PF al massimo (${ch.combat.maxHp}), azzera PF temp e TS Morte<br>• Ripristina tutti gli Slot Incantesimo, Pact Magic e risorse<br>• Recupera metà Dadi Vita e riduce Indebolimento di 1</div>
          <button class="btn primary full" data-action="long-rest">Fai Riposo Lungo</button>
        </div>`
      );
    }

    case 'HP_MODAL': {
      const c = ch.combat;
      return modalShell(
        'Punti Ferita, PF Temporanei & Aid',
        `<form id="modal-form" data-submit="save-hp-modal" class="stack">
          <div class="form-grid-2">
            <div class="field"><label>Applica Danno (-)</label><input class="input" type="number" name="dmg" min="0" placeholder="0" /></div>
            <div class="field"><label>Applica Cura (+)</label><input class="input" type="number" name="heal" min="0" placeholder="0" /></div>
          </div>
          <div class="form-grid-2">
            <div class="field"><label>PF Temporanei</label><input class="input" type="number" name="tempHp" min="0" value="${c.tempHp || 0}" /></div>
            <div class="field"><label>Bonus PF Max (es. Aid)</label><input class="input" type="number" name="tempMax" min="0" value="${c.tempMaxHpBonus || 0}" /></div>
          </div>
          <div class="stack-sm">
            <strong style="font-size:12px;color:var(--text-muted)">Scorciatoie PF Temp &amp; Aid</strong>
            <div class="row-wrap">
              <button class="btn sm" type="button" data-action="preset-temp-hp" data-val="15">+15 (Dark One's Blessing)</button>
              <button class="btn sm" type="button" data-action="preset-temp-hp" data-val="25">+25 (Armor of Agathys 5°)</button>
              ${(c.tempHp || 0) > 0 ? `<button class="btn red sm" type="button" data-action="preset-temp-hp" data-val="0">Azzera Temp</button>` : ''}
            </div>
            <div class="row-wrap">
              <button class="btn sm" type="button" data-action="preset-temp-max" data-val="5">Aid 2° (+5 Max)</button>
              <button class="btn sm" type="button" data-action="preset-temp-max" data-val="10">Aid 3° (+10 Max)</button>
              <button class="btn sm" type="button" data-action="preset-temp-max" data-val="15">Aid 4° (+15 Max)</button>
              ${(c.tempMaxHpBonus || 0) > 0 ? `<button class="btn red sm" type="button" data-action="preset-temp-max" data-val="0">Azzera Aid</button>` : ''}
            </div>
          </div>
        </form>`,
        `<button class="btn" type="button" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Applica</button>`
      );
    }

    case 'TEMP_AC': {
      const c = ch.combat;
      return modalShell(
        'Classe Armatura Temporanea',
        `<div class="row-wrap">
          <button class="btn tonal sm" data-action="preset-temp-ac" data-bonus="3" data-label="Mage Armor">Mage Armor (+3)</button>
          <button class="btn tonal sm" data-action="preset-temp-ac" data-bonus="5" data-label="Shield">Shield (+5)</button>
          <button class="btn tonal sm" data-action="preset-temp-ac" data-bonus="2" data-label="Haste / Copertura ½">+2</button>
          <button class="btn sm" data-action="preset-temp-ac" data-bonus="0" data-label="">Azzera</button>
        </div>
        <form id="modal-form" data-submit="save-temp-ac" class="form-grid-2">
          <div class="field"><label>Bonus CA (+/-)</label><input class="input" type="number" name="bonus" value="${c.tempAcBonus || 0}" /></div>
          <div class="field"><label>Etichetta</label><input class="input" name="label" value="${esc(c.tempAcLabel || '')}" placeholder="Es. Shield of Faith" /></div>
        </form>`,
        `<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'CONDITIONS': {
      const c = ch.combat;
      const active = new Set(c.conditions || []);
      return modalShell(
        'Condizioni & Concentrazione',
        `<form id="conc-form" data-submit="save-conc" class="row">
          <input class="input" name="conc" value="${esc(c.concentratingOn || '')}" placeholder="Incantesimo in Concentrazione (lascia vuoto per togliere)..." />
          <button class="btn primary" type="submit">Imposta</button>
        </form>
        <div class="row-wrap">
          ${STANDARD_CONDITIONS.map(cd => `<button class="chip ${active.has(cd) ? 'active' : ''}" style="${active.has(cd) ? 'border-color:var(--red);color:var(--red)' : ''}" data-action="toggle-condition" data-cond="${esc(cd)}">${esc(cd)}</button>`).join('')}
        </div>`
      );
    }

    case 'EXHAUSTION': {
      const lvl = ch.combat.exhaustionLevel || 0;
      const desc = ['Nessun effetto', '2014: Svantaggio prove | 2024: -2 d20', '2014: Velocità dimezzata | 2024: -4 d20', '2014: Svantaggio attacchi/TS | 2024: -6 d20', '2014: PF Max dimezzati | 2024: -8 d20', '2014: Velocità 0 | 2024: -10 d20', 'Morte'];
      return modalShell(
        'Livello Indebolimento (0–6)',
        `<div class="stack-sm">
          ${desc.map((d, i) => `<button class="btn ${lvl === i ? 'primary' : ''} full" style="justify-content:flex-start" data-action="set-exhaustion" data-val="${i}"><strong>Liv. ${i}</strong> — ${d}</button>`).join('')}
        </div>`
      );
    }

    case 'FIENDISH':
      return modalShell(
        'Fiendish Resilience (Resistenza)',
        `<div class="row-wrap">
          <button class="chip ${!ch.combat.fiendishResilienceType ? 'active' : ''}" data-action="set-fiendish" data-val="">Nessuna</button>
          ${DAMAGE_TYPES.map(d => `<button class="chip ${ch.combat.fiendishResilienceType === d ? 'active' : ''}" data-action="set-fiendish" data-val="${esc(d)}">${esc(d)}</button>`).join('')}
        </div>`
      );

    case 'FONT_OF_MAGIC': {
      const spRes = (ch.resources || []).find(r => (r.name || '').toLowerCase().includes('stregoneria') || (r.name || '').toLowerCase().includes('sorcery'));
      const curSp = spRes ? spRes.current : 0;
      const maxSp = spRes ? spRes.max : 0;
      const slots = (ch.spellcasting && ch.spellcasting.standardSlots) || [];
      return modalShell(
        `Font of Magic — ${curSp}/${maxSp} Punti Stregoneria`,
        `<div class="subcard stack-sm">
          <strong>Crea / Recupera Slot da SP</strong>
          <div class="row-wrap">
            ${Object.entries(SORCERY_SLOT_COST).map(([lvl, cost]) => `<button class="btn tonal sm" ${curSp < cost ? 'disabled' : ''} data-action="create-slot-sp" data-level="${lvl}">Slot ${lvl}° (-${cost} SP)</button>`).join('')}
          </div>
        </div>
        <div class="subcard stack-sm">
          <strong>Converti Slot in SP</strong>
          <div class="row-wrap">
            ${slots.filter(s => (s.maxSlots - s.usedSlots) > 0).map(s => `<button class="btn sm" data-action="convert-slot-sp" data-level="${s.level}">Sacrifica ${s.level}° (+${s.level} SP)</button>`).join('') || '<span style="font-size:12px;color:var(--text-muted)">Nessuno slot disponibile.</span>'}
          </div>
        </div>`
      );
    }

    case 'BASTION': {
      const spRes = (ch.resources || []).find(r => (r.name || '').toLowerCase().includes('stregoneria') || (r.name || '').toLowerCase().includes('sorcery'));
      const wardRes = (ch.resources || []).find(r => (r.name || '').toLowerCase().includes('bastion'));
      const curSp = spRes ? spRes.current : 0;
      const curWard = wardRes ? wardRes.current : 0;
      const maxWard = wardRes ? wardRes.max : 5;
      return modalShell(
        'Bastion of Law (Clockwork Soul)',
        `<div class="stack">
          <div class="subcard row-between">
            <span>Punti Stregoneria disponibili: <strong>${curSp}</strong></span>
            <span>Dadi Scudo attivi: <strong style="color:var(--cyan)">${curWard}/${maxWard} d8</strong></span>
          </div>
          <div class="subcard stack-sm">
            <strong>1. Carica lo Scudo (spendi 1–5 SP)</strong>
            <div class="row-wrap">
              ${[1, 2, 3, 4, 5].map(n => `<button class="btn tonal sm" ${curSp < n ? 'disabled' : ''} data-action="charge-bastion" data-n="${n}">Carica ${n} d8 (-${n} SP)</button>`).join('')}
            </div>
          </div>
          <div class="subcard stack-sm">
            <strong>2. Riduci danno subito (tira d8)</strong>
            <div class="row-wrap">
              ${[1, 2, 3, 4, 5].map(n => `<button class="btn ${curWard >= n ? 'primary' : ''} sm" data-action="roll-bastion-ward" data-n="${n}">Tira ${n}d8</button>`).join('')}
            </div>
          </div>
        </div>`
      );
    }

    case 'EDIT_SPELLCASTING': {
      const sc = ch.spellcasting || { enabled: true, classLabel: ch.classes[0]?.className || 'Incantatore', ability: 'CHA', saveDcOverride: null, attackBonusOverride: null, pactMagic: null, standardSlots: [], spells: [] };
      const pm = sc.pactMagic || { slotLevel: 1, maxSlots: 0, usedSlots: 0 };
      const stdMap = Object.fromEntries((sc.standardSlots || []).map(s => [s.level, s.maxSlots]));
      return modalShell(
        'Configura Slot & Magia',
        `<form id="modal-form" data-submit="save-spellcasting" class="stack">
          <label class="row"><input type="checkbox" name="enabled" ${sc.enabled ? 'checked' : ''} /> Incantatore attivo</label>
          <div class="form-grid-2">
            <div class="field"><label>Etichetta Classe</label><input class="input" name="classLabel" value="${esc(sc.classLabel || '')}" /></div>
            <div class="field"><label>Caratteristica Magia</label>
              <select class="select" name="ability">${ABILITIES.map(a => `<option value="${a.key}" ${sc.ability === a.key ? 'selected' : ''}>${a.nameIt} (${a.shortIt})</option>`).join('')}</select>
            </div>
          </div>
          <div class="form-grid-2">
            <div class="field"><label>Override CD (opz.)</label><input class="input" type="number" name="dcOverride" value="${sc.saveDcOverride ?? ''}" placeholder="Auto" /></div>
            <div class="field"><label>Override Attacco (opz.)</label><input class="input" type="number" name="atkOverride" value="${sc.attackBonusOverride ?? ''}" placeholder="Auto" /></div>
          </div>
          <div class="subcard stack-sm">
            <strong style="color:var(--violet)">Pact Magic (Warlock — Riposo Breve)</strong>
            <div class="form-grid-2">
              <div class="field"><label>Max Slot Pact (0 = disattivo)</label><input class="input" type="number" name="pactMax" min="0" max="6" value="${pm.maxSlots || 0}" /></div>
              <div class="field"><label>Livello Slot Pact (1–5)</label><input class="input" type="number" name="pactLevel" min="1" max="5" value="${pm.slotLevel || 1}" /></div>
            </div>
          </div>
          <div class="subcard stack-sm">
            <strong>Slot Standard (Riposo Lungo) — Max per Livello</strong>
            <div class="form-grid-3">
              ${[1, 2, 3, 4, 5, 6, 7, 8, 9].map(l => `<div class="field"><label>${l}° Liv.</label><input class="input" type="number" name="slot_${l}" min="0" max="9" value="${stdMap[l] || 0}" /></div>`).join('')}
            </div>
          </div>
        </form>`,
        `<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva Slot</button>`
      );
    }

    case 'LEVEL_UP': {
      const c0 = ch.classes[0];
      const avgHp = Math.floor((c0.hitDie || 8) / 2) + 1 + abilityModifier(ch, 'CON');
      return modalShell(
        `Sali di Livello — ${esc(ch.name)}`,
        `<form id="modal-form" data-submit="level-up" class="stack">
          <div class="field"><label>Classe da far salire</label>
            <select class="select" name="classIdx">${ch.classes.map((c, i) => `<option value="${i}">${esc(c.className)} (Liv. ${c.level} → ${c.level + 1}, d${c.hitDie})</option>`).join('')}</select>
          </div>
          <div class="field"><label>Aumento PF Max (media suggerita: +${Math.max(1, avgHp)})</label>
            <input class="input" type="number" name="hpGain" min="1" value="${Math.max(1, avgHp)}" required />
          </div>
          <label class="row" style="font-size:13px"><input type="checkbox" name="autoSlots" checked /> Aggiorna automaticamente Slot Incantesimo / SP</label>
        </form>`,
        `<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Conferma Level Up</button>`
      );
    }

    case 'EDIT_CHAR': {
      const classes = m.draftClasses || ch.classes || [{ className: 'Avventuriero', subclass: '', level: 1, hitDie: 8 }];
      return modalShell(
        'Modifica Scheda Personaggio',
        `<form id="modal-form" data-submit="edit-char" class="stack">
          <input type="hidden" name="classCount" value="${classes.length}" />
          <div class="form-grid-2">
            <div class="field"><label>Nome</label><input class="input" name="name" value="${esc(ch.name)}" required /></div>
            <div class="field"><label>Specie</label><input class="input" name="species" value="${esc(ch.species)}" /></div>
          </div>
          <div class="subcard stack-sm">
            <div class="row-between">
              <strong>Classi & Multiclasse (${classes.length})</strong>
              <button class="btn tonal sm" type="button" data-action="add-multiclass-row">${icon('plus', 14)} Multiclasse</button>
            </div>
            ${classes.map((cls, i) => `
              <div class="row" style="gap:6px;align-items:flex-end">
                <div class="field" style="flex:1.2"><label>Classe ${i + 1}</label><input class="input" name="cls_name_${i}" value="${esc(cls.className)}" required /></div>
                <div class="field" style="flex:1.2"><label>Sottoclasse</label><input class="input" name="cls_sub_${i}" value="${esc(cls.subclassName || cls.subclass || '')}" /></div>
                <div class="field" style="width:62px"><label>Liv.</label><input class="input" type="number" name="cls_lvl_${i}" min="1" max="20" value="${cls.level}" /></div>
                <div class="field" style="width:62px"><label>DV</label><input class="input" type="number" name="cls_hd_${i}" min="4" max="12" step="2" value="${cls.hitDie || 8}" /></div>
                ${classes.length > 1 ? `<button class="icon-btn sm danger" type="button" data-action="remove-multiclass-row" data-idx="${i}" title="Rimuovi classe">${icon('close', 15)}</button>` : ''}
              </div>`).join('')}
          </div>
          <div class="form-grid-3">
            ${ABILITIES.map(a => `<div class="field"><label>${a.shortIt}</label><input class="input" type="number" name="ab_${a.key}" min="1" max="30" value="${ch.abilityScores[a.key] ?? 10}" /></div>`).join('')}
          </div>
          <div class="form-grid-3">
            <div class="field"><label>CA Base</label><input class="input" type="number" name="ac" value="${ch.combat.armorClass}" /></div>
            <div class="field"><label>PF Max</label><input class="input" type="number" name="maxHp" value="${ch.combat.maxHp}" /></div>
            <div class="field"><label>Velocità</label><input class="input" name="speed" value="${esc(ch.combat.speedText)}" /></div>
          </div>
          <div class="form-grid-2">
            <div class="field"><label>Colore Tema</label>
              <select class="select" name="accent">${Object.entries(ACCENTS).map(([k, v]) => `<option value="${k}" ${ch.accent === k ? 'selected' : ''}>${v.label}</option>`).join('')}</select>
            </div>
            <div class="field"><label>Edizione</label>
              <select class="select" name="ruleset">${Object.entries(RULESET_LABELS).map(([k, v]) => `<option value="${k}" ${ch.ruleset === k ? 'selected' : ''}>${v}</option>`).join('')}</select>
            </div>
          </div>
        </form>`,
        `<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva Scheda</button>`
      );
    }

    case 'EDIT_ATTACK': {
      const a = m.item || { id: '', name: '', hitBonus: '+5', damage: '1d8+3', damageType: 'Tagliente', notes: '' };
      return modalShell(
        a.id ? 'Modifica Attacco' : 'Nuovo Attacco',
        `<form id="modal-form" data-submit="save-attack" class="stack">
          <input type="hidden" name="id" value="${esc(a.id)}" />
          <div class="field"><label>Nome</label><input class="input" name="name" required value="${esc(a.name)}" /></div>
          <div class="form-grid-3">
            <div class="field"><label>Colpire</label><input class="input" name="hitBonus" value="${esc(a.hitBonus)}" /></div>
            <div class="field"><label>Danni</label><input class="input" name="damage" value="${esc(a.damage)}" /></div>
            <div class="field"><label>Tipo</label><input class="input" name="damageType" value="${esc(a.damageType)}" /></div>
          </div>
          <div class="field"><label>Note</label><input class="input" name="notes" value="${esc(a.notes)}" /></div>
        </form>`,
        `${a.id ? `<button class="btn red" data-action="delete-attack" data-id="${esc(a.id)}">Elimina</button>` : ''}<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'EDIT_RESOURCE': {
      const r = m.item || { id: '', name: '', current: 1, max: 1, recovery: 'LONG_REST', description: '' };
      return modalShell(
        r.id ? 'Modifica Risorsa' : 'Nuova Risorsa',
        `<form id="modal-form" data-submit="save-resource" class="stack">
          <input type="hidden" name="id" value="${esc(r.id)}" />
          <div class="field"><label>Nome</label><input class="input" name="name" required value="${esc(r.name)}" /></div>
          <div class="form-grid-3">
            <div class="field"><label>Attuali</label><input class="input" type="number" name="current" value="${r.current}" /></div>
            <div class="field"><label>Massime</label><input class="input" type="number" name="max" value="${r.max}" /></div>
            <div class="field"><label>Recupero</label>
              <select class="select" name="recovery">
                <option value="SHORT_REST" ${r.recovery === 'SHORT_REST' ? 'selected' : ''}>Riposo Breve</option>
                <option value="LONG_REST" ${r.recovery === 'LONG_REST' ? 'selected' : ''}>Riposo Lungo</option>
                <option value="DAWN" ${r.recovery === 'DAWN' ? 'selected' : ''}>Alba</option>
                <option value="MANUAL" ${r.recovery === 'MANUAL' ? 'selected' : ''}>Manuale</option>
              </select>
            </div>
          </div>
          <div class="field"><label>Descrizione</label><input class="input" name="description" value="${esc(r.description || '')}" /></div>
        </form>`,
        `${r.id ? `<button class="btn red" data-action="delete-resource" data-id="${esc(r.id)}">Elimina</button>` : ''}<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'EDIT_SPELL': {
      const s = m.item || { id: '', name: '', level: 1, castingTime: '1A', range: '18 m', components: 'V, S', duration: 'Istantanea', saveOrAttack: '', damageFormula: '', concentration: false, ritual: false, description: '' };
      return modalShell(
        s.id ? 'Modifica Incantesimo' : 'Nuovo Incantesimo',
        `<form id="modal-form" data-submit="save-spell" class="stack">
          <input type="hidden" name="id" value="${esc(s.id)}" />
          <div class="form-grid-2">
            <div class="field"><label>Nome</label><input class="input" name="name" required value="${esc(s.name)}" /></div>
            <div class="field"><label>Livello (0 = Trucchetto)</label><input class="input" type="number" name="level" min="0" max="9" value="${s.level}" /></div>
          </div>
          <div class="form-grid-3">
            <div class="field"><label>Tempo (1A/1BA/1R)</label><input class="input" name="castingTime" value="${esc(s.castingTime)}" /></div>
            <div class="field"><label>Gittata</label><input class="input" name="range" value="${esc(s.range)}" /></div>
            <div class="field"><label>Durata</label><input class="input" name="duration" value="${esc(s.duration)}" /></div>
          </div>
          <div class="form-grid-3">
            <div class="field"><label>Componenti</label><input class="input" name="components" value="${esc(s.components)}" /></div>
            <div class="field"><label>TS / Attacco</label><input class="input" name="saveOrAttack" value="${esc(s.saveOrAttack || '')}" /></div>
            <div class="field"><label>Dadi Danno</label><input class="input" name="damageFormula" value="${esc(s.damageFormula || '')}" placeholder="Es. 8d6" /></div>
          </div>
          <div class="row-wrap">
            <label class="row"><input type="checkbox" name="concentration" ${s.concentration ? 'checked' : ''} /> Concentrazione</label>
            <label class="row"><input type="checkbox" name="ritual" ${s.ritual ? 'checked' : ''} /> Rituale</label>
          </div>
          <div class="field"><label>Descrizione</label><textarea class="textarea" name="description">${esc(s.description || '')}</textarea></div>
        </form>`,
        `${s.id ? `<button class="btn red" data-action="delete-spell" data-id="${esc(s.id)}">Elimina</button>` : ''}<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'EDIT_FEATURE': {
      const f = m.item || { id: '', name: '', category: 'CLASS', source: '', actionType: '', description: '' };
      return modalShell(
        f.id ? 'Modifica Tratto' : 'Nuovo Tratto / Talento',
        `<form id="modal-form" data-submit="save-feature" class="stack">
          <input type="hidden" name="id" value="${esc(f.id)}" />
          <div class="field"><label>Nome</label><input class="input" name="name" required value="${esc(f.name)}" /></div>
          <div class="form-grid-2">
            <div class="field"><label>Categoria</label>
              <select class="select" name="category">
                ${[['CLASS', 'Classe'], ['SPECIES', 'Specie'], ['FEAT', 'Talento'], ['INVOCATION', 'Invocazione'], ['METAMAGIC', 'Metamagia'], ['HOMEBREW', 'Homebrew']].map(([k, v]) => `<option value="${k}" ${f.category === k ? 'selected' : ''}>${v}</option>`).join('')}
              </select>
            </div>
            <div class="field"><label>Fonte</label><input class="input" name="source" value="${esc(f.source || '')}" /></div>
          </div>
          <div class="field"><label>Descrizione</label><textarea class="textarea" name="description">${esc(f.description || '')}</textarea></div>
        </form>`,
        `${f.id ? `<button class="btn red" data-action="delete-feature" data-id="${esc(f.id)}">Elimina</button>` : ''}<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'EDIT_ITEM': {
      const it = m.item || { id: '', name: '', quantity: 1, weightLb: 0, equipped: false, attuned: false, notes: '' };
      return modalShell(
        it.id ? 'Modifica Oggetto' : 'Nuovo Oggetto Zaino',
        `<form id="modal-form" data-submit="save-item" class="stack">
          <input type="hidden" name="id" value="${esc(it.id)}" />
          <div class="field"><label>Nome</label><input class="input" name="name" required value="${esc(it.name)}" /></div>
          <div class="form-grid-2">
            <div class="field"><label>Quantità</label><input class="input" type="number" name="quantity" min="0" value="${it.quantity}" /></div>
            <div class="field"><label>Peso (lb.)</label><input class="input" type="number" step="0.1" name="weightLb" min="0" value="${it.weightLb}" /></div>
          </div>
          <div class="row-wrap">
            <label class="row"><input type="checkbox" name="equipped" ${it.equipped ? 'checked' : ''} /> Equipaggiato</label>
            <label class="row"><input type="checkbox" name="attuned" ${it.attuned ? 'checked' : ''} /> Sintonizzato</label>
          </div>
          <div class="field"><label>Note</label><textarea class="textarea" name="notes">${esc(it.notes || '')}</textarea></div>
        </form>`,
        `${it.id ? `<button class="btn red" data-action="delete-item" data-id="${esc(it.id)}">Elimina</button>` : ''}<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'COINS': {
      const inv = ch.inventory || {};
      return modalShell(
        'Modifica Monete',
        `<form id="modal-form" data-submit="save-coins" class="form-grid-3">
          <div class="field"><label>CP (Rame)</label><input class="input" type="number" name="cp" value="${inv.cp || 0}" /></div>
          <div class="field"><label>SP (Argento)</label><input class="input" type="number" name="sp" value="${inv.sp || 0}" /></div>
          <div class="field"><label>EP (Electrum)</label><input class="input" type="number" name="ep" value="${inv.ep || 0}" /></div>
          <div class="field"><label>GP (Oro)</label><input class="input" type="number" name="gp" value="${inv.gp || 0}" /></div>
          <div class="field"><label>PP (Platino)</label><input class="input" type="number" name="pp" value="${inv.pp || 0}" /></div>
        </form>`,
        `<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'NOTES':
      return modalShell(
        'Storia & Appunti',
        `<form id="modal-form" data-submit="save-notes" class="stack">
          <div class="field"><label>Storia Personale</label><textarea class="textarea" style="min-height:140px" name="backstory">${esc(ch.profile?.backstory || '')}</textarea></div>
          <div class="field"><label>Appunti di Sessione</label><textarea class="textarea" style="min-height:110px" name="sessionNotes">${esc(ch.profile?.sessionNotes || '')}</textarea></div>
        </form>`,
        `<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );

    case 'EDIT_JOURNAL': {
      const j = m.item || { id: '', category: 'SESSION', title: '', dateLabel: '', content: '' };
      const jCat = j.category || j.type || 'SESSION';
      return modalShell(
        j.id ? 'Modifica Voce Diario' : 'Nuova Voce Diario',
        `<form id="modal-form" data-submit="save-journal" class="stack">
          <input type="hidden" name="id" value="${esc(j.id)}" />
          <div class="form-grid-2">
            <div class="field"><label>Categoria</label>
              <select class="select" name="category">
                <option value="SESSION" ${jCat === 'SESSION' ? 'selected' : ''}>Sessione</option>
                <option value="NPC" ${jCat === 'NPC' ? 'selected' : ''}>PNG (Personaggio)</option>
                <option value="QUEST" ${jCat === 'QUEST' ? 'selected' : ''}>Missione</option>
              </select>
            </div>
            <div class="field"><label>Data / Etichetta</label><input class="input" name="dateLabel" value="${esc(j.dateLabel || '')}" placeholder="Es. Sessione 14" /></div>
          </div>
          <div class="field"><label>Titolo</label><input class="input" name="title" required value="${esc(j.title)}" /></div>
          <div class="field"><label>Contenuto</label><textarea class="textarea" name="content">${esc(j.content || '')}</textarea></div>
        </form>`,
        `${j.id ? `<button class="btn red" type="button" data-action="delete-journal" data-id="${esc(j.id)}">Elimina</button>` : ''}<button class="btn" type="button" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'CONFIRM_TOGGLE_PREPARED': {
      const sp = (ch.spellcasting?.spells || []).find(x => x.id === m.id);
      if (!sp) return '';
      return modalShell(
        sp.prepared ? 'Rimuovi dai Preparati' : 'Prepara Incantesimo',
        `<p style="margin:0">${sp.prepared
          ? `Vuoi rimuovere <strong>${esc(sp.name)}</strong> dagli incantesimi preparati?`
          : `Vuoi segnare <strong>${esc(sp.name)}</strong> come preparato?`}</p>`,
        `<button class="btn" type="button" data-action="close-modal">Annulla</button><button class="btn primary" type="button" data-action="confirm-toggle-spell-prepared" data-id="${esc(sp.id)}">Conferma</button>`
      );
    }

    case 'MAP_PIN':
      return modalShell(
        'Posiziona Segnaposto sulla Mappa',
        `<form id="modal-form" data-submit="add-map-pin" class="stack">
          <input type="hidden" name="nx" value="${m.nx}" />
          <input type="hidden" name="ny" value="${m.ny}" />
          <div class="field"><label>Nome Luogo / Pin</label><input class="input" name="title" required placeholder="Es. Waterdeep, Dungeon, Accampamento..." /></div>
          <div class="field"><label>Note (opzionale)</label><input class="input" name="note" placeholder="Appunti..." /></div>
          <label class="row"><input type="checkbox" name="isParty" checked /> Imposta come posizione attuale del gruppo ("Siamo qui")</label>
        </form>`,
        `<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Posiziona</button>`
      );

    case 'RENAME_MAP': {
      const mp = state.activeMap;
      if (!mp) return '';
      return modalShell(
        'Rinomina Mappa',
        `<form id="modal-form" data-submit="rename-map" class="stack">
          <div class="field"><label>Nome Mappa</label><input class="input" name="name" required value="${esc(mp.name)}" /></div>
          <div class="field"><label>Sottotitolo / Regione</label><input class="input" name="subtitle" value="${esc(mp.regionSubtitle || '')}" /></div>
        </form>`,
        `<button class="btn" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Salva</button>`
      );
    }

    case 'MAP_SEARCH': {
      const mp = state.activeMap;
      const pins = (mp && mp.pins) || [];
      const landmarks = getLandmarksForMap(mp);
      return modalShell(
        'Luoghi & Segnaposto',
        `<div class="stack-sm">
          <strong style="font-size:12px;color:var(--accent)">Segnaposto su questa mappa (${pins.length})</strong>
          ${pins.map(p => `
            <div class="subcard row-between">
              <div style="cursor:pointer;flex:1" data-action="focus-map-point" data-x="${p.normX}" data-y="${p.normY}">
                <strong>${esc(p.title)}</strong>${p.isPartyLocation ? ' <span class="badge red">Gruppo</span>' : ''}
                ${p.note ? `<div style="font-size:11.5px;color:var(--text-muted)">${esc(p.note)}</div>` : ''}
              </div>
              <button class="icon-btn sm danger" data-action="delete-map-pin" data-id="${esc(p.id)}">${icon('trash', 14)}</button>
            </div>`).join('') || '<div style="font-size:12px;color:var(--text-muted)">Nessun pin salvato. Fai doppio clic sulla mappa per aggiungerne uno.</div>'}
          ${landmarks.length ? `<strong style="font-size:12px;color:var(--accent);margin-top:6px">Città & Regioni di Faerûn</strong>
            ${landmarks.map(lm => `
              <div class="subcard row-between" style="cursor:pointer" data-action="focus-map-point" data-x="${lm.x}" data-y="${lm.y}">
                <div><strong>${esc(lm.name)}</strong><div style="font-size:11.5px;color:var(--text-muted)">${esc(lm.subtitle)}</div></div>
                <button class="btn tonal sm" data-action="move-party-landmark" data-x="${lm.x}" data-y="${lm.y}" data-name="${esc(lm.name)}">Siamo qui</button>
              </div>`).join('')}` : ''}
        </div>`
      );
    }

    case 'CONFIRM_SAVE_PROF': {
      const ab = ABILITY_MAP[m.ability];
      if (!ab) return '';
      const isProf = (ch.savingThrowProficiencies || []).includes(m.ability);
      const pb = proficiencyBonus(ch);
      return modalShell(
        `Competenza TS — ${ab.nameIt}`,
        `<p style="margin:0">Vuoi ${isProf ? 'rimuovere' : 'aggiungere'} la competenza nei Tiri Salvezza su <strong>${ab.nameIt}</strong> (${isProf ? '-' : '+'}${pb})?</p>`,
        `<button class="btn" type="button" data-action="close-modal">Annulla</button><button class="btn primary" type="button" data-action="confirm-toggle-save-prof" data-ability="${esc(m.ability)}">Conferma</button>`
      );
    }

    case 'EDIT_SKILL_PROF': {
      const sk = SKILLS.find(s => s.key === m.skill);
      if (!sk) return '';
      const cur = (ch.skillProficiencies && ch.skillProficiencies[sk.key]) || 'NONE';
      const pb = proficiencyBonus(ch);
      const opts = [
        ['NONE', 'Nessuna (+0)'],
        ['HALF', `Mezza Competenza (+${Math.floor(pb / 2)})`],
        ['PROFICIENT', `Competenza (+${pb})`],
        ['EXPERTISE', `Maestria (+${pb * 2})`]
      ];
      return modalShell(
        `Abilità — ${esc(sk.nameIt)}`,
        `<form id="modal-form" data-submit="save-skill-prof" class="stack-sm">
          <input type="hidden" name="skill" value="${esc(sk.key)}" />
          <div style="font-size:12px;color:var(--text-muted)">Seleziona il livello di competenza per evitare modifiche accidentali:</div>
          ${opts.map(([val, lbl]) => `
            <label class="subcard row" style="cursor:pointer;${cur === val ? 'border-color:var(--accent);background:var(--accent-dim)' : ''}">
              <input type="radio" name="level" value="${val}" ${cur === val ? 'checked' : ''} />
              <span style="font-weight:${cur === val ? '700' : '500'}">${lbl}</span>
            </label>`).join('')}
        </form>`,
        `<button class="btn" type="button" data-action="close-modal">Annulla</button><button class="btn primary" type="submit" form="modal-form">Conferma</button>`
      );
    }

    case 'CONFIRM_DELETE_MAP': {
      const mp = (vault.maps || []).find(x => x.id === m.id);
      if (!mp) return '';
      return modalShell(
        'Elimina Mappa',
        `<p style="margin:0">Vuoi eliminare definitivamente la mappa <strong>${esc(mp.name)}</strong> e tutti i suoi segnaposto?</p>`,
        `<button class="btn" type="button" data-action="close-modal">Annulla</button><button class="btn danger-solid" type="button" data-action="confirm-delete-map" data-id="${esc(mp.id)}">Elimina</button>`
      );
    }

    default:
      return '';
  }
}

const RECOVERY_LABELS_PRINT = { SHORT_REST: 'Riposo Breve', LONG_REST: 'Riposo Lungo', DAWN: "All'Alba", MANUAL: 'Manuale' };
const FEATURE_CAT_LABELS_PRINT = { CLASS: 'Classe', SUBCLASS: 'Sottoclasse', INVOCATION_METAMAGIC: 'Invocazioni / Metamagia', SPECIES: 'Specie / Razza', FEAT: 'Talenti', HOMEBREW: 'Homebrew' };
const ATTACK_CAT_LABELS_PRINT = { WEAPON: 'Arma', CANTRIP: 'Trucchetto', SPECIAL: 'Speciale' };
const JOURNAL_CAT_LABELS_PRINT = { SESSION: 'Sessione', NPC: 'PNG', QUEST: 'Missione' };

function printSkillSym(level) {
  if (level === 'EXPERTISE') return '★';
  if (level === 'PROFICIENT') return '●';
  if (level === 'HALF') return '½';
  return '○';
}

export function renderPrintSheet(ch) {
  if (!ch) return '';
  const c = ch.combat || {};
  const sc = ch.spellcasting;
  const inv = ch.inventory || { cp: 0, sp: 0, ep: 0, gp: 0, pp: 0, items: [] };
  const prof = ch.proficiencies || {};
  const p = ch.profile || {};
  const nowStr = new Date().toLocaleString('it-IT', { dateStyle: 'short', timeStyle: 'short' });

  const classesDetailed = (ch.classes || []).map(cl => {
    const sub = cl.subclassName || cl.subclass || '';
    return `${cl.className} ${cl.level}${sub ? ` (${sub})` : ''} [d${cl.hitDie || 8}]`;
  }).join(' / ');
  const metaLine = [
    ch.background ? `Background: ${ch.background}` : '',
    ch.alignment ? `Allineamento: ${ch.alignment}` : '',
    ch.faith ? `Fede: ${ch.faith}` : '',
    ch.size ? `Taglia: ${ch.size}` : '',
    ch.experienceText ? `PE: ${ch.experienceText}` : ''
  ].filter(Boolean).join(' • ');

  const combatDetails = [];
  if (c.armorClassNote || c.tempAcBonus) {
    const parts = [
      `CA base ${c.armorClass ?? 10}`,
      c.armorClassNote || '',
      c.tempAcBonus ? `Bonus temp ${formatSigned(c.tempAcBonus)}${c.tempAcLabel ? ` (${c.tempAcLabel})` : ''}` : ''
    ].filter(Boolean);
    combatDetails.push(`<div><strong>Dettaglio CA:</strong> ${esc(parts.join(' • '))}</div>`);
  }
  if (c.tempMaxHpBonus || c.tempHp) {
    const parts = [
      `PF Max base ${c.maxHp ?? 10}`,
      c.tempMaxHpBonus ? `Bonus Max/Aid ${formatSigned(c.tempMaxHpBonus)}` : '',
      c.tempHp ? `PF Temporanei +${c.tempHp}` : ''
    ].filter(Boolean);
    combatDetails.push(`<div><strong>Dettaglio PF:</strong> ${esc(parts.join(' • '))}</div>`);
  }
  if ((c.speedText || '').includes('(') || (c.speedText || '').includes(',')) {
    combatDetails.push(`<div><strong>Velocità completa:</strong> ${esc(c.speedText)}</div>`);
  }
  if (c.concentratingOn) {
    combatDetails.push(`<div class="print-alert">CONCENTRAZIONE ATTIVA: ${esc(c.concentratingOn)}</div>`);
  }
  if ((c.conditions || []).length) {
    combatDetails.push(`<div class="print-alert">Condizioni attive: ${esc(c.conditions.join(', '))}</div>`);
  }
  if ((c.exhaustionLevel || 0) > 0) {
    combatDetails.push(`<div class="print-alert">Indebolimento attivo: Livello ${c.exhaustionLevel}/6</div>`);
  }
  if ((c.currentHp ?? 1) <= 0 || (c.deathSaveSuccesses || 0) > 0 || (c.deathSaveFailures || 0) > 0) {
    combatDetails.push(`<div><strong>TS contro la Morte:</strong> Successi ${c.deathSaveSuccesses || 0}/3 • Fallimenti ${c.deathSaveFailures || 0}/3</div>`);
  }

  const defenses = [...(c.defenses || [])];
  if (c.fiendishResilienceType) defenses.push(`Fiendish Resilience attiva: ${c.fiendishResilienceType}`);

  // Spells grouped by level
  let spellSectionHtml = '';
  if (sc && (sc.enabled || (sc.spells || []).length)) {
    const spells = [...(sc.spells || [])].sort((a, b) => (a.level - b.level) || a.name.localeCompare(b.name));
    const groups = new Map();
    for (const sp of spells) {
      if (!groups.has(sp.level)) groups.set(sp.level, []);
      groups.get(sp.level).push(sp);
    }
    const pactHtml = sc.pactMagic
      ? `<div><strong>Pact Magic (Riposo Breve):</strong> ${Math.max(0, sc.pactMagic.maxSlots - (sc.pactMagic.usedSlots || 0))}/${sc.pactMagic.maxSlots} slot di ${sc.pactMagic.slotLevel}° livello</div>`
      : '';
    const stdSlots = (sc.standardSlots || []).filter(s => s.maxSlots > 0);
    const stdHtml = stdSlots.length
      ? `<div><strong>Slot Incantesimo Standard (Riposo Lungo):</strong> ${stdSlots.map(s => `${s.level}° liv.: ${Math.max(0, s.maxSlots - (s.usedSlots || 0))}/${s.maxSlots}`).join(' | ')}</div>`
      : '';
    const groupsHtml = [...groups.entries()].map(([lvl, list]) => `
      <div class="print-subhead">${lvl === 0 ? `Trucchetti (${list.length})` : `Incantesimi di ${lvl}° Livello (${list.length})`}</div>
      ${list.map(sp => {
        const prepTag = sp.level === 0 ? '' : sp.alwaysPrepared ? ' [Sempre Prep.]' : sp.prepared ? ' [Prep.]' : ' [Non prep.]';
        const flags = [sp.ritual ? '[Rituale]' : '', sp.concentration ? '[Conc.]' : ''].filter(Boolean).join(' ');
        const meta = [
          sp.castingTime ? `Lancio: ${sp.castingTime}` : '',
          sp.range ? `Gittata: ${sp.range}` : '',
          sp.components ? `Comp.: ${sp.components}` : '',
          sp.duration ? `Durata: ${sp.duration}` : '',
          sp.saveOrAttack ? `TS/Att.: ${sp.saveOrAttack}` : '',
          sp.damageFormula ? `Dadi: ${sp.damageFormula}` : ''
        ].filter(Boolean).join(' • ');
        const notesDiff = sp.notes && sp.notes.trim() !== (sp.description || '').trim();
        return `
          <div class="print-entry">
            <div class="print-entry-head">• ${esc(sp.name)}${prepTag}${flags ? ` ${flags}` : ''}${sp.source ? ` — ${esc(sp.source)}` : ''}</div>
            ${meta ? `<div class="print-entry-meta">${esc(meta)}</div>` : ''}
            ${notesDiff ? `<div class="print-entry-desc"><strong>Sintesi:</strong> ${esc(sp.notes)}</div>` : ''}
            ${sp.description ? `<div class="print-entry-desc">${esc(sp.description)}</div>` : ''}
          </div>`;
      }).join('')}
    `).join('');

    spellSectionHtml = `
      <div class="print-section-title">Grimorio Completo — ${esc(sc.classLabel || 'Magia')} (${ABILITY_MAP[sc.ability]?.shortIt || sc.ability} • CD ${spellSaveDc(ch)} • Attacco ${formatSigned(spellAttackBonus(ch))} • ${spells.length} incantesimi)</div>
      ${pactHtml}${stdHtml}${groupsHtml}`;
  }

  // Profile blocks
  const profileBlocks = [
    ['Aspetto Fisico', p.appearance],
    ['Tratti di Personalità', p.personalityTraits],
    ['Ideali', p.ideals],
    ['Legami', p.bonds],
    ['Difetti', p.flaws],
    ['Alleati & Organizzazioni', p.allies],
    ['Storia del Personaggio', p.backstory],
    ['Appunti di Sessione', p.sessionNotes]
  ].filter(([, val]) => val && val.trim());

  const journal = ch.journalEntries || [];

  return `
    <div class="print-header">
      <div>
        <h1>${esc(ch.name)}${ch.heroicInspiration ? ' ★' : ''}</h1>
        <div><strong>${esc(classesDetailed)}${ch.species ? ` • ${esc(ch.species)}` : ''}</strong></div>
        ${metaLine ? `<div class="print-muted">${esc(metaLine)}</div>` : ''}
      </div>
      <div style="text-align:right">
        <div class="print-muted">Nat20 v${APP_VERSION} • ${esc(RULESET_LABELS[ch.ruleset] || ch.ruleset)}${ch.playerName ? ` • ${esc(ch.playerName)}` : ''}</div>
        ${ch.heroicInspiration ? `<div class="print-alert">★ Ispirazione Eroica attiva</div>` : ''}
        <div class="print-muted">Esportato il ${esc(nowStr)}</div>
      </div>
    </div>

    <div class="print-vitals">
      <div class="print-tile"><div class="lbl">CA</div><div class="val">${effectiveArmorClass(ch)}${c.tempAcBonus ? ` (${formatSigned(c.tempAcBonus)})` : ''}</div></div>
      <div class="print-tile"><div class="lbl">PF</div><div class="val">${c.currentHp ?? 0}/${effectiveMaxHp(ch)}${c.tempHp ? ` (+${c.tempHp})` : ''}</div></div>
      <div class="print-tile"><div class="lbl">Iniziativa</div><div class="val">${formatSigned(initiativeBonus(ch))}</div></div>
      <div class="print-tile"><div class="lbl">Velocità</div><div class="val">${esc((c.speedText || '9 m').split(' (')[0])}</div></div>
      <div class="print-tile"><div class="lbl">Competenza</div><div class="val">${formatSigned(proficiencyBonus(ch))}</div></div>
      <div class="print-tile"><div class="lbl">Dadi Vita</div><div class="val">${hitDiceAvailable(ch)}/${totalLevel(ch)} (${esc(hitDiceSummary(ch))})</div></div>
    </div>
    ${combatDetails.join('')}

    <div class="print-section-title">Caratteristiche, Tiri Salvezza, Difese &amp; Sensi</div>
    <div class="print-abilities">
      ${ABILITIES.map(a => {
        const isProf = (ch.savingThrowProficiencies || []).includes(a.key);
        return `
          <div class="print-tile">
            <div class="lbl">${a.shortIt} (${ch.abilityScores?.[a.key] ?? 10})</div>
            <div class="val">${formatSigned(abilityModifier(ch, a.key))}</div>
            <div>TS ${isProf ? '●' : '○'} ${formatSigned(savingThrowBonus(ch, a.key))}</div>
          </div>`;
      }).join('')}
    </div>
    ${ch.savingThrowNotes ? `<div><strong>Note Tiri Salvezza:</strong> ${esc(ch.savingThrowNotes)}</div>` : ''}
    ${defenses.length ? `<div><strong>Difese &amp; Resistenze:</strong> ${esc(defenses.join(' • '))}</div>` : ''}
    <div class="print-muted">
      <strong>Passivi:</strong> Percezione ${passiveScore(ch, 'PERCEPTION')} • Intuizione ${passiveScore(ch, 'INSIGHT')} • Indagare ${passiveScore(ch, 'INVESTIGATION')}
      ${(c.senses || []).length ? ` | <strong>Sensi:</strong> ${esc(c.senses.join(', '))}` : ''}
    </div>

    <div class="print-section-title">Abilità</div>
    <div class="print-skills">
      ${SKILLS.map(s => {
        const lvl = ch.skillProficiencies?.[s.key] || 'NONE';
        const extra = ch.customSkillBonuses?.[s.key];
        return `<div>${printSkillSym(lvl)} ${esc(s.nameIt)} (${ABILITY_MAP[s.ability]?.shortIt || s.ability}): <strong>${formatSigned(skillBonus(ch, s))}</strong>${extra ? ` <span class="print-muted">[extra ${formatSigned(extra)}]</span>` : ''}</div>`;
      }).join('')}
    </div>
    <div class="print-muted">Legenda: ○ Nessuna • ½ Mezza • ● Competenza • ★ Maestria</div>

    ${(ch.attacks || []).length ? `
      <div class="print-section-title">Attacchi &amp; Trucchetti (${ch.attacks.length})</div>
      ${ch.attacks.map(a => `
        <div class="print-entry">
          <div class="print-entry-head">• ${esc(a.name)} [${ATTACK_CAT_LABELS_PRINT[a.category] || a.category || 'Arma'}] — Colpire: ${esc(a.hitBonus)} | Danni: ${esc(a.damage)} ${esc(a.damageType || '')}</div>
          ${a.notes ? `<div class="print-entry-desc">${esc(a.notes)}</div>` : ''}
        </div>`).join('')}
    ` : ''}

    ${(ch.resources || []).length ? `
      <div class="print-section-title">Risorse &amp; Usi Limitati (${ch.resources.length})</div>
      ${ch.resources.map(r => `
        <div class="print-entry">
          <div class="print-entry-head">• ${esc(r.name)}${r.category ? ` [${esc(r.category)}]` : ''} — ${r.current}/${r.max} (${RECOVERY_LABELS_PRINT[r.recovery] || r.recovery || 'Riposo Lungo'})</div>
          ${r.description ? `<div class="print-entry-desc">${esc(r.description)}</div>` : ''}
        </div>`).join('')}
    ` : ''}

    ${spellSectionHtml}

    ${(ch.features || []).length ? `
      <div class="print-section-title">Capacità, Tratti, Invocazioni &amp; Talenti (${ch.features.length})</div>
      ${ch.features.map(f => {
        const meta = [FEATURE_CAT_LABELS_PRINT[f.category] || f.category, f.source, f.actionType].filter(Boolean).join(' • ');
        return `
          <div class="print-entry">
            <div class="print-entry-head">• ${esc(f.name)}${meta ? ` [${esc(meta)}]` : ''}</div>
            ${f.description ? `<div class="print-entry-desc">${esc(f.description)}</div>` : ''}
          </div>`;
      }).join('')}
    ` : ''}

    <div class="print-section-title">Competenze, Monete &amp; Zaino</div>
    ${prof.armor ? `<div><strong>Armature:</strong> ${esc(prof.armor)}</div>` : ''}
    ${prof.weapons ? `<div><strong>Armi:</strong> ${esc(prof.weapons)}</div>` : ''}
    ${prof.tools ? `<div><strong>Strumenti:</strong> ${esc(prof.tools)}</div>` : ''}
    ${prof.languages ? `<div><strong>Linguaggi:</strong> ${esc(prof.languages)}</div>` : ''}
    <div style="margin-top:4px"><strong>Monete:</strong> ${inv.pp || 0} PP • ${inv.gp || 0} MO (GP) • ${inv.ep || 0} ME (EP) • ${inv.sp || 0} MA (SP) • ${inv.cp || 0} MR (CP)</div>
    <div class="print-muted" style="margin-bottom:4px">Peso trasportato: ${totalWeightLb(ch).toFixed(1)} / ${Math.round(carryCapacityLb(ch))} lb. | Oggetti Sintonizzati: ${attunedItemCount(ch)}/3 | Totale voci: ${(inv.items || []).length}</div>
    ${(inv.items || []).map(i => {
      const w = (i.weightLb || 0) > 0 ? ` (${((i.weightLb || 0) * Math.max(1, i.quantity || 1)).toFixed(1)} lb.)` : '';
      const tags = `${i.equipped ? ' [Equip.]' : ''}${i.attuned ? ' [Sint.]' : ''}`;
      return `
        <div class="print-entry">
          <div class="print-entry-head">• ${esc(i.name)} ×${i.quantity || 1}${w}${tags}</div>
          ${i.notes ? `<div class="print-entry-desc">${esc(i.notes)}</div>` : ''}
        </div>`;
    }).join('')}

    ${profileBlocks.length ? `
      <div class="print-section-title">Profilo, Personalità &amp; Storia del Personaggio</div>
      ${profileBlocks.map(([title, val]) => `
        <div class="print-entry">
          <div class="print-entry-head">${esc(title)}</div>
          <div class="print-entry-desc">${esc(val)}</div>
        </div>`).join('')}
    ` : ''}

    ${journal.length ? `
      <div class="print-section-title">Diario di Campagna (${journal.length} voci)</div>
      ${journal.map(e => `
        <div class="print-entry">
          <div class="print-entry-head">• [${JOURNAL_CAT_LABELS_PRINT[e.category] || e.category}] ${esc(e.title)}${e.dateLabel ? ` • ${esc(e.dateLabel)}` : ''}${e.completed ? ' [Completata]' : ''}</div>
          ${e.content ? `<div class="print-entry-desc">${esc(e.content)}</div>` : ''}
        </div>`).join('')}
    ` : ''}

    <div class="print-footer">
      <span>Nat20 v${APP_VERSION} • ${esc(ch.name)} (${esc(classSummary(ch))})</span>
      <span>Esportato il ${esc(nowStr)}</span>
    </div>`;
}
