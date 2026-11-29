// Unified 5-Tab Offline Compendium UI: Spells, Creatures (Wild Shape/Summons), Items, Rules/Conditions, Class Options
import { icon } from './icons.js';
import { esc } from './sections.js';
import {
  ALL_CLASSES_IT, ALL_SCHOOLS_IT, RULE_CATEGORIES, CLASS_OPTION_CATEGORIES,
  QUICK_RULES, CLASS_OPTIONS
} from './compendium-data.js';
import {
  matchingCompendiumClasses, isSpellBonusAction, isSpellReaction, castingTimeLabel,
  spellSaveDc, spellAttackBonus, formatSigned, scoreToMod
} from './dnd-logic.js';

function displayName(obj) {
  const en = obj?.name || '';
  const it = obj?.nameIt || '';
  return it && it.toLowerCase() !== en.toLowerCase() ? `${en} (${it})` : en;
}

export function renderCompendiumHub(ch, data, ui) {
  const tab = ui.compendiumTab || 'SPELLS';
  const tabs = [
    { id: 'SPELLS', label: `Incantesimi (${data.spells.length})`, ico: 'sparkles' },
    { id: 'CREATURES', label: `Creature (${data.creatures.length})`, ico: 'paw' },
    { id: 'ITEMS', label: `Oggetti (${data.items.length})`, ico: 'box' },
    { id: 'RULES', label: `Regole (${QUICK_RULES.length})`, ico: 'gavel' },
    { id: 'OPTIONS', label: `Opzioni PG (${CLASS_OPTIONS.length})`, ico: 'puzzle' }
  ];

  const tabBar = `
    <div class="row-scroll" style="margin-bottom:10px">
      ${tabs.map(t => `
        <button class="chip ${tab === t.id ? 'active' : ''}" data-action="set-comp-tab" data-tab="${t.id}">
          ${icon(t.ico, 15)} ${t.label}
        </button>`).join('')}
    </div>`;

  let body = '';
  if (tab === 'SPELLS') body = renderCompendiumSpells(ch, data.spells, ui);
  else if (tab === 'CREATURES') body = renderCompendiumCreatures(data.creatures, ui);
  else if (tab === 'ITEMS') body = renderCompendiumItems(ch, data.items, ui);
  else if (tab === 'RULES') body = renderCompendiumRules(ch, ui);
  else if (tab === 'OPTIONS') body = renderCompendiumOptions(ch, ui);

  return `<div class="scroll-pane">${tabBar}${body}</div>`;
}

function renderCompendiumSpells(ch, spells, ui) {
  const f = ui.compSpell;
  const q = (f.query || '').trim().toLowerCase();
  const charClasses = matchingCompendiumClasses(ch);
  const known = new Set(((ch.spellcasting && ch.spellcasting.spells) || []).map(s => s.name.trim().toLowerCase()));

  const filtered = spells.filter(sp => {
    if (q) {
      const hay = `${sp.name} ${sp.nameIt || ''} ${sp.schoolIt} ${sp.damageTypeIt} ${(sp.classesIt || []).join(' ')} ${sp.descriptionIt || ''} ${sp.descriptionEn || ''}`.toLowerCase();
      if (!hay.includes(q)) return false;
    }
    if (f.onlyPg && charClasses.size > 0) {
      if (!(sp.classesIt || []).some(c => charClasses.has(c))) return false;
    } else if (f.cls && !(sp.classesIt || []).includes(f.cls)) return false;
    if (f.level !== null && sp.level !== f.level) return false;
    if (f.school && sp.schoolIt !== f.school) return false;
    if (f.bonus && !isSpellBonusAction(sp)) return false;
    if (f.reaction && !isSpellReaction(sp)) return false;
    if (f.ritual && !sp.ritual) return false;
    if (f.conc && !sp.concentration) return false;
    return true;
  });

  const shown = filtered.slice(0, f.limit || 80);
  const pgClsLabel = [...charClasses].sort().join('/');
  const activeCount = [!!(f.cls || f.onlyPg), f.level !== null, !!f.school, f.bonus, f.reaction, f.ritual, f.conc].filter(Boolean).length;

  return `
    <div class="stack-sm">
      <div class="row" style="gap:6px">
        <div class="search-wrap" style="flex:1">
          <span class="search-ico">${icon('search', 16)}</span>
          <input class="input" id="comp-spell-search" value="${esc(f.query)}" placeholder="Cerca incantesimo (${filtered.length}/${spells.length}) — es. Fireball, Palla di Fuoco..." data-input="comp-spell-query" />
          ${f.query ? `<button class="icon-btn sm clear-btn" data-action="clear-comp-spell-query">${icon('close', 14)}</button>` : ''}
        </div>
        <button class="chip ${f.showFilters || activeCount > 0 ? 'active' : ''}" data-action="toggle-comp-filters" data-target="spell">
          ${icon('tune', 14)} Filtri${activeCount > 0 ? ` (${activeCount})` : ''}
        </button>
        <button class="icon-btn" style="background:var(--surface-2);border-color:var(--border)" data-action="trigger-import-compendium" title="Importa incantesimi JSON">${icon('upload', 16)}</button>
      </div>

      ${f.showFilters ? `
        <div class="subcard stack-sm" style="padding:8px 10px">
          <div class="row-scroll">
            <button class="chip ${!f.cls && !f.onlyPg ? 'active' : ''}" data-action="comp-spell-cls" data-val="">Tutte le classi</button>
            ${charClasses.size > 0 ? `<button class="chip ${f.onlyPg ? 'active' : ''}" data-action="comp-spell-only-pg">Solo ${esc(ch.name)} (${esc(pgClsLabel)})</button>` : ''}
            ${ALL_CLASSES_IT.map(c => `<button class="chip ${!f.onlyPg && f.cls === c ? 'active' : ''}" data-action="comp-spell-cls" data-val="${c}">${c}</button>`).join('')}
          </div>
          <div class="row-scroll">
            <button class="chip ${f.level === null ? 'active' : ''}" data-action="comp-spell-lvl" data-val="">Tutti i liv.</button>
            ${Array.from({ length: 10 }, (_, l) => `<button class="chip ${f.level === l ? 'active' : ''}" data-action="comp-spell-lvl" data-val="${l}">${l === 0 ? 'Trucchetti' : `${l}°`}</button>`).join('')}
          </div>
          <div class="row-scroll">
            <select class="select" style="width:auto;padding:5px 10px;font-size:12.5px" data-change="comp-spell-school">
              <option value="">Tutte le scuole</option>
              ${ALL_SCHOOLS_IT.map(s => `<option value="${s}" ${f.school === s ? 'selected' : ''}>${s}</option>`).join('')}
            </select>
            <button class="chip ${f.bonus ? 'active' : ''}" data-action="comp-spell-flag" data-key="bonus">Azione Bonus</button>
            <button class="chip ${f.reaction ? 'active' : ''}" data-action="comp-spell-flag" data-key="reaction">Reazione</button>
            <button class="chip ${f.ritual ? 'active' : ''}" data-action="comp-spell-flag" data-key="ritual">Rituale [R]</button>
            <button class="chip ${f.conc ? 'active' : ''}" data-action="comp-spell-flag" data-key="conc">Conc. [C]</button>
            ${(f.query || activeCount > 0) ? `<button class="chip" style="border-color:var(--red);color:var(--red)" data-action="comp-spell-reset">Reset</button>` : ''}
          </div>
        </div>` : ''}

      <div class="stack-sm">
        ${shown.length === 0 ? `<div class="card" style="color:var(--text-muted)">Nessun incantesimo corrisponde ai filtri.</div>` : shown.map(sp => {
          const isExp = ui.expandedCompIds.has(sp.id);
          const isKnown = known.has(sp.name.trim().toLowerCase());
          const isBa = isSpellBonusAction(sp);
          const isRe = isSpellReaction(sp);
          const borderCls = isKnown ? 'green-border' : isBa ? 'cyan-border' : isRe ? 'amber-border' : '';
          const meta = [sp.schoolIt, castingTimeLabel(sp.castingTime), sp.range, sp.damageFormula ? `${sp.damageFormula} ${sp.damageTypeIt || ''}`.trim() : ''].filter(Boolean).join(' • ');
          const isAtk = (sp.saveOrAttack || '').toLowerCase().includes('attacco');
          return `
            <div class="expandable-card ${borderCls}">
              <div class="expandable-head" data-action="toggle-comp-expand" data-id="${esc(sp.id)}">
                <div class="row" style="min-width:0;flex:1">
                  <div class="lvl-pill ${sp.level === 0 ? 'cantrip' : ''}">${sp.level === 0 ? 'T' : `${sp.level}°`}</div>
                  <div style="min-width:0;flex:1">
                    <div class="row" style="gap:5px;flex-wrap:wrap">
                      <strong>${esc(displayName(sp))}</strong>
                      ${isBa ? '<span class="badge cyan">BONUS</span>' : ''}
                      ${isRe ? '<span class="badge amber">REAZ.</span>' : ''}
                      ${sp.concentration ? '<span class="badge violet">C</span>' : ''}
                      ${sp.ritual ? '<span class="badge muted">R</span>' : ''}
                      ${isKnown ? '<span class="badge green">Nel Grimorio ✓</span>' : ''}
                    </div>
                    <div style="font-size:11.5px;color:var(--text-muted)">${esc(meta)}</div>
                    ${!isExp && (sp.classesIt || []).length ? `<div style="font-size:11px;color:var(--accent)">${esc(sp.classesIt.join(', '))}</div>` : ''}
                  </div>
                </div>
                ${icon(isExp ? 'chevronUp' : 'chevronDown', 16)}
              </div>
              ${isExp ? `
                <div class="expandable-body">
                  <div class="subcard stack-sm" style="font-size:12px">
                    <strong style="color:var(--accent)">${sp.level === 0 ? 'Trucchetto' : `${sp.level}° Livello`} • ${esc(sp.schoolIt)}${sp.ritual ? ' (Rituale)' : ''}</strong>
                    <div>Tempo: ${esc(castingTimeLabel(sp.castingTime))} | Gittata: ${esc(sp.range)}</div>
                    <div>Componenti: ${esc(sp.components)} | Durata: ${esc(sp.duration)}</div>
                    ${sp.material ? `<div style="font-style:italic;color:var(--text-muted)">Materiali: ${esc(sp.material)}</div>` : ''}
                    ${(sp.classesIt || []).length ? `<div style="color:var(--accent)">Classi: ${esc(sp.classesIt.join(', '))}</div>` : ''}
                    ${sp.saveOrAttack ? `<div><strong>${isAtk ? `${esc(sp.saveOrAttack)} (${formatSigned(spellAttackBonus(ch))} con ${esc(ch.name)})` : `Tiro Salvezza: ${esc(sp.saveOrAttack)} (CD ${spellSaveDc(ch)} con ${esc(ch.name)})`}</strong></div>` : ''}
                  </div>
                  ${sp.descriptionIt ? `<div class="subcard" style="background:var(--accent-dim);border-color:var(--accent-border)"><div style="font-size:11px;font-weight:700;color:var(--accent);margin-bottom:3px">Sintesi rapida (IT)</div><div style="font-size:12.5px;white-space:pre-line">${esc(sp.descriptionIt)}</div></div>` : ''}
                  ${sp.descriptionEn ? `<div style="font-size:12.5px;white-space:pre-line">${esc(sp.descriptionEn)}</div>` : ''}
                  ${sp.higherLevelEn ? `<div class="subcard" style="font-size:12px"><strong>Ai Livelli Superiori:</strong> ${esc(sp.higherLevelEn)}</div>` : ''}
                  <div class="row-wrap">
                    <button class="btn ${isKnown ? '' : 'primary'} sm" ${isKnown ? 'disabled' : ''} data-action="add-comp-spell" data-id="${esc(sp.id)}">
                      ${icon(isKnown ? 'check' : 'plus', 14)} ${isKnown ? `Già nel Grimorio di ${esc(ch.name)}` : `Aggiungi a ${esc(ch.name)}`}
                    </button>
                    ${isAtk ? `<button class="btn tonal sm" data-action="roll-d20" data-title="Attacco: ${esc(sp.name)}" data-bonus="${spellAttackBonus(ch)}">${icon('target', 14)} Attacco ${formatSigned(spellAttackBonus(ch))}</button>` : ''}
                    ${sp.damageFormula ? `<button class="btn tonal sm" data-action="roll-formula" data-title="${esc(sp.name)}" data-formula="${esc(sp.damageFormula)}">${icon('dice', 14)} Tira ${esc(sp.damageFormula)}</button>` : ''}
                  </div>
                </div>` : ''}
            </div>`;
        }).join('')}
        ${filtered.length > shown.length ? `<button class="btn full" data-action="comp-more" data-target="spell">Mostra altri (${filtered.length - shown.length} rimanenti)</button>` : ''}
      </div>
      <div style="font-size:11px;color:var(--text-muted);padding-top:4px">Compendio offline basato su D&D 5e SRD 5.1 (Wizards of the Coast, licenza CC-BY-4.0) + incantesimi delle schede precaricate.</div>
    </div>`;
}

function renderCompendiumCreatures(creatures, ui) {
  const f = ui.compCreature;
  const q = (f.query || '').trim().toLowerCase();
  const modes = [
    ['ALL', 'Tutte'], ['WILD_SHAPE', 'Forma Selvatica'], ['FAMILIAR', 'Famigli'],
    ['SUMMON', 'Evocazioni'], ['STEED', 'Destrieri'], ['POLYMORPH', 'Polymorph']
  ];
  const crOpts = [[null, 'Ogni GS'], [0.25, 'GS ≤ 1/4'], [0.5, 'GS ≤ 1/2'], [1, 'GS ≤ 1'], [2, 'GS ≤ 2'], [4, 'GS ≤ 4'], [8, 'GS ≤ 8']];

  const filtered = creatures.filter(c => {
    const tags = c.tags || [];
    if (f.mode === 'WILD_SHAPE' && !tags.includes('Forma Selvatica')) return false;
    if (f.mode === 'FAMILIAR' && !tags.includes('Famiglio')) return false;
    if (f.mode === 'SUMMON' && !tags.includes('Evocazione')) return false;
    if (f.mode === 'STEED' && !tags.includes('Destriero')) return false;
    if (f.mode === 'POLYMORPH' && !tags.includes('Polymorph')) return false;
    if (f.maxCr !== null && c.cr > f.maxCr) return false;
    if (f.noFly && c.canFly) return false;
    if (f.noSwim && c.canSwim) return false;
    if (q) {
      const hay = `${c.name} ${c.nameIt || ''} ${c.typeIt} ${tags.join(' ')} ${(c.traits || []).map(t => t.name).join(' ')} ${(c.actions || []).map(a => a.name).join(' ')}`.toLowerCase();
      if (!hay.includes(q)) return false;
    }
    return true;
  });

  const shown = filtered.slice(0, f.limit || 80);
  const modeLabel = (modes.find(([id]) => id === f.mode) || ['', 'Tutte'])[1];
  const activeCount = [f.mode !== 'ALL', f.maxCr !== null, f.noFly, f.noSwim].filter(Boolean).length;

  return `
    <div class="stack-sm">
      <div class="row" style="gap:6px">
        <div class="search-wrap" style="flex:1">
          <span class="search-ico">${icon('search', 16)}</span>
          <input class="input" id="comp-creature-search" value="${esc(f.query)}" placeholder="Cerca creatura (${filtered.length}/${creatures.length} • ${modeLabel})..." data-input="comp-creature-query" />
          ${f.query ? `<button class="icon-btn sm clear-btn" data-action="clear-comp-creature-query">${icon('close', 14)}</button>` : ''}
        </div>
        <button class="chip ${f.showFilters || activeCount > 0 ? 'active' : ''}" data-action="toggle-comp-filters" data-target="creature">
          ${icon('tune', 14)} Filtri${activeCount > 0 ? ` (${activeCount})` : ''}
        </button>
      </div>

      ${f.showFilters ? `
        <div class="subcard stack-sm" style="padding:8px 10px">
          <div class="row-scroll">
            ${modes.map(([id, lbl]) => `<button class="chip ${f.mode === id ? 'active' : ''}" data-action="comp-creature-mode" data-val="${id}">${lbl}</button>`).join('')}
          </div>
          <div class="row-scroll">
            ${crOpts.map(([v, lbl]) => `<button class="chip ${f.maxCr === v ? 'active' : ''}" data-action="comp-creature-cr" data-val="${v === null ? '' : v}">${lbl}</button>`).join('')}
            <button class="chip ${f.noFly ? 'active' : ''}" data-action="comp-creature-flag" data-key="noFly">No Volo</button>
            <button class="chip ${f.noSwim ? 'active' : ''}" data-action="comp-creature-flag" data-key="noSwim">No Nuoto</button>
          </div>
        </div>` : ''}

      <div class="stack-sm">
        ${shown.length === 0 ? `<div class="card" style="color:var(--text-muted)">Nessuna creatura trovata.</div>` : shown.map(c => {
          const isExp = ui.expandedCompIds.has(c.id);
          const hp = ui.creatureHp.has(c.id) ? ui.creatureHp.get(c.id) : c.hitPoints;
          const stats = [['FOR', c.str], ['DES', c.dex], ['COS', c.con], ['INT', c.intl], ['SAG', c.wis], ['CAR', c.cha]];
          return `
            <div class="expandable-card">
              <div class="expandable-head" data-action="toggle-comp-expand" data-id="${esc(c.id)}">
                <div class="row" style="min-width:0;flex:1">
                  <div class="lvl-pill">GS ${esc(c.crLabel)}</div>
                  <div style="min-width:0;flex:1">
                    <strong>${esc(displayName(c))}</strong>
                    <div style="font-size:11.5px;color:var(--text-muted)">${esc(c.typeIt)} ${esc(c.sizeIt)} • CA ${c.armorClass} • PF ${c.hitPoints} • ${esc(c.speedText)}</div>
                  </div>
                </div>
                ${icon(isExp ? 'chevronUp' : 'chevronDown', 16)}
              </div>
              ${isExp ? `
                <div class="expandable-body">
                  <div class="subcard row-between">
                    <div>
                      <strong style="color:${hp > 0 ? 'var(--green)' : 'var(--red)'}">PF Creatura: ${hp} / ${c.hitPoints}</strong>
                      <div style="font-size:11px;color:var(--text-muted)">CA ${c.armorClass}${c.armorNote ? ` (${esc(c.armorNote)})` : ''}${c.hitDice ? ` • DV ${esc(c.hitDice)}` : ''}</div>
                    </div>
                    <div class="row" style="gap:4px">
                      <button class="btn sm" data-action="creature-hp" data-id="${esc(c.id)}" data-max="${c.hitPoints}" data-delta="-5">-5</button>
                      <button class="btn sm" data-action="creature-hp" data-id="${esc(c.id)}" data-max="${c.hitPoints}" data-delta="-1">-1</button>
                      <button class="btn sm" data-action="creature-hp" data-id="${esc(c.id)}" data-max="${c.hitPoints}" data-delta="1">+1</button>
                      ${hp !== c.hitPoints ? `<button class="btn sm" data-action="creature-hp" data-id="${esc(c.id)}" data-max="${c.hitPoints}" data-reset="1">Reset</button>` : ''}
                    </div>
                  </div>
                  <div class="creature-stats-6">
                    ${stats.map(([lbl, sc]) => {
                      const m = scoreToMod(sc);
                      return `<div class="creature-stat-cell" data-action="roll-d20" data-title="${esc(c.name)} (${lbl})" data-bonus="${m}">
                        <div style="font-size:10px;color:var(--text-muted)">${lbl}</div>
                        <strong style="color:var(--accent)">${formatSigned(m)}</strong>
                        <div style="font-size:10.5px">${sc}</div>
                      </div>`;
                    }).join('')}
                  </div>
                  <div style="font-size:12px">
                    <div><strong>Velocità:</strong> ${esc(c.speedText)}</div>
                    ${c.senses ? `<div><strong>Sensi:</strong> ${esc(c.senses)}</div>` : ''}
                    ${c.resistances ? `<div><strong>Resistenze:</strong> ${esc(c.resistances)}</div>` : ''}
                    ${c.immunities ? `<div><strong>Immunità:</strong> ${esc(c.immunities)}</div>` : ''}
                  </div>
                  ${(c.traits || []).length ? `<div class="stack-sm"><strong style="font-size:12px;color:var(--accent)">Tratti Speciali</strong>${c.traits.map(t => `<div style="font-size:12px">• <strong>${esc(t.name)}:</strong> ${esc(t.desc)}</div>`).join('')}</div>` : ''}
                  ${(c.actions || []).length ? `<div class="stack-sm"><strong style="font-size:12px;color:var(--accent)">Azioni & Attacchi</strong>${c.actions.map(a => `
                    <div class="subcard stack-sm">
                      <strong style="font-size:12.5px">${esc(a.name)}</strong>
                      <div style="font-size:12px">${esc(a.desc)}</div>
                      ${(a.attackBonus != null || a.damageFormula) ? `<div class="row-wrap">
                        ${a.attackBonus != null ? `<button class="btn tonal sm" data-action="roll-d20" data-title="${esc(c.name)} — ${esc(a.name)}" data-bonus="${a.attackBonus}">${icon('target', 14)} Colpisci ${formatSigned(a.attackBonus)}</button>` : ''}
                        ${a.damageFormula ? `<button class="btn tonal sm" data-action="roll-formula" data-title="${esc(c.name)} — ${esc(a.name)}" data-formula="${esc(a.damageFormula)}">${icon('dice', 14)} Danni ${esc(a.damageFormula)}</button>` : ''}
                      </div>` : ''}
                    </div>`).join('')}</div>` : ''}
                </div>` : ''}
            </div>`;
        }).join('')}
        ${filtered.length > shown.length ? `<button class="btn full" data-action="comp-more" data-target="creature">Mostra altre (${filtered.length - shown.length} rimanenti)</button>` : ''}
      </div>
    </div>`;
}

function renderCompendiumItems(ch, items, ui) {
  const f = ui.compItem;
  const q = (f.query || '').trim().toLowerCase();
  const rarities = ['Comune', 'Non Comune', 'Raro', 'Molto Raro', 'Leggendario'];

  const filtered = items.filter(it => {
    if (f.kind && it.kind !== f.kind) return false;
    if (f.rarity && it.rarityIt !== f.rarity) return false;
    if (f.attune && !it.requiresAttunement) return false;
    if (q) {
      const hay = `${it.name} ${it.nameIt || ''} ${it.categoryIt} ${it.rarityIt} ${it.propertiesIt} ${it.description}`.toLowerCase();
      if (!hay.includes(q)) return false;
    }
    return true;
  });
  const shown = filtered.slice(0, f.limit || 80);
  const activeCount = [!!f.kind, !!f.rarity, f.attune].filter(Boolean).length;

  return `
    <div class="stack-sm">
      <div class="row" style="gap:6px">
        <div class="search-wrap" style="flex:1">
          <span class="search-ico">${icon('search', 16)}</span>
          <input class="input" id="comp-item-search" value="${esc(f.query)}" placeholder="Cerca oggetto o arma (${filtered.length}/${items.length})..." data-input="comp-item-query" />
          ${f.query ? `<button class="icon-btn sm clear-btn" data-action="clear-comp-item-query">${icon('close', 14)}</button>` : ''}
        </div>
        <button class="chip ${f.showFilters || activeCount > 0 ? 'active' : ''}" data-action="toggle-comp-filters" data-target="item">
          ${icon('tune', 14)} Filtri${activeCount > 0 ? ` (${activeCount})` : ''}
        </button>
      </div>

      ${f.showFilters ? `
        <div class="subcard stack-sm" style="padding:8px 10px">
          <div class="row-scroll">
            ${[['', 'Tutti'], ['MAGIC', 'Oggetti Magici'], ['WEAPON', 'Armi'], ['ARMOR', 'Armature'], ['GEAR', 'Attrezzatura']].map(([k, lbl]) =>
              `<button class="chip ${f.kind === k ? 'active' : ''}" data-action="comp-item-kind" data-val="${k}">${lbl}</button>`).join('')}
          </div>
          ${(!f.kind || f.kind === 'MAGIC') ? `
            <div class="row-scroll">
              <button class="chip ${!f.rarity && !f.attune ? 'active' : ''}" data-action="comp-item-rarity" data-val="">Ogni rarità</button>
              ${rarities.map(r => `<button class="chip ${f.rarity === r ? 'active' : ''}" data-action="comp-item-rarity" data-val="${r}">${r}</button>`).join('')}
              <button class="chip ${f.attune ? 'active' : ''}" data-action="comp-item-attune">Richiede Sintonizzazione</button>
            </div>` : ''}
        </div>` : ''}

      <div class="stack-sm">
        ${shown.map(it => {
          const isExp = ui.expandedCompIds.has(it.id);
          const sub = [it.categoryIt, it.rarityIt, it.damageFormula ? `${it.damageFormula} ${it.damageTypeIt}` : '', it.armorClassText, it.costText, it.weightLb ? `${it.weightLb} lb` : ''].filter(Boolean).join(' • ');
          return `
            <div class="expandable-card">
              <div class="expandable-head" data-action="toggle-comp-expand" data-id="${esc(it.id)}">
                <div style="min-width:0;flex:1">
                  <div class="row" style="gap:6px;flex-wrap:wrap">
                    <strong>${esc(displayName(it))}</strong>
                    ${it.requiresAttunement ? '<span class="badge violet">SINT.</span>' : ''}
                  </div>
                  <div style="font-size:11.5px;color:${it.rarityIt ? 'var(--green)' : 'var(--text-muted)'}">${esc(sub)}</div>
                </div>
                ${icon(isExp ? 'chevronUp' : 'chevronDown', 16)}
              </div>
              ${isExp ? `
                <div class="expandable-body">
                  ${it.propertiesIt ? `<div style="font-size:12px;color:var(--accent)">Proprietà: ${esc(it.propertiesIt)}</div>` : ''}
                  ${it.description ? `<div style="font-size:12.5px;white-space:pre-line">${esc(it.description)}</div>` : ''}
                  <div class="row-wrap">
                    <button class="btn primary sm" data-action="add-comp-item" data-id="${esc(it.id)}">${icon('backpack', 14)} Zaino di ${esc(ch.name)}</button>
                    ${it.kind === 'WEAPON' && it.damageFormula ? `
                      <button class="btn tonal sm" data-action="add-comp-weapon" data-id="${esc(it.id)}">${icon('plus', 14)} Aggiungi Attacco</button>
                      <button class="btn sm" data-action="roll-formula" data-title="${esc(it.name)}" data-formula="${esc(it.damageFormula)}">${icon('dice', 14)} Tira ${esc(it.damageFormula)}</button>` : ''}
                  </div>
                </div>` : ''}
            </div>`;
        }).join('')}
        ${filtered.length > shown.length ? `<button class="btn full" data-action="comp-more" data-target="item">Mostra altri (${filtered.length - shown.length} rimanenti)</button>` : ''}
      </div>
    </div>`;
}

function renderCompendiumRules(ch, ui) {
  const f = ui.compRule;
  const q = (f.query || '').trim().toLowerCase();
  const activeConds = new Set((ch.combat && ch.combat.conditions) || []);
  const filtered = QUICK_RULES.filter(r => {
    if (f.cat && r.category !== f.cat) return false;
    if (q && !`${r.title} ${r.englishName} ${r.summary} ${r.bullets.join(' ')}`.toLowerCase().includes(q)) return false;
    return true;
  });

  return `
    <div class="stack-sm">
      <div class="search-wrap">
        <span class="search-ico">${icon('search', 16)}</span>
        <input class="input" id="comp-rule-search" value="${esc(f.query)}" placeholder="Cerca regola o condizione (${filtered.length}/${QUICK_RULES.length})..." data-input="comp-rule-query" />
      </div>

      <div class="row-scroll">
        <button class="chip ${!f.cat ? 'active' : ''}" data-action="comp-rule-cat" data-val="">Tutte (${QUICK_RULES.length})</button>
        ${RULE_CATEGORIES.map(c => `<button class="chip ${f.cat === c ? 'active' : ''}" data-action="comp-rule-cat" data-val="${esc(c)}">${esc(c)}</button>`).join('')}
      </div>

      <div class="stack-sm">
        ${filtered.map(r => {
          const isExp = ui.expandedCompIds.has(r.id);
          const isActive = r.conditionKey && activeConds.has(r.conditionKey);
          return `
            <div class="expandable-card ${isActive ? 'red-border' : ''}">
              <div class="expandable-head" data-action="toggle-comp-expand" data-id="${esc(r.id)}">
                <div style="min-width:0;flex:1">
                  <div class="row" style="gap:6px;flex-wrap:wrap">
                    <strong>${esc(r.title)}${r.englishName ? ` (${esc(r.englishName)})` : ''}</strong>
                    ${isActive ? '<span class="badge red">ATTIVA</span>' : ''}
                  </div>
                  <div style="font-size:12px;color:var(--text-muted)">${esc(r.summary)}</div>
                </div>
                ${icon(isExp ? 'chevronUp' : 'chevronDown', 16)}
              </div>
              ${isExp ? `
                <div class="expandable-body">
                  ${r.bullets.map(b => `<div style="font-size:12.5px">• ${esc(b)}</div>`).join('')}
                  ${r.conditionKey ? `<button class="btn ${isActive ? 'red' : 'tonal'} sm" style="align-self:flex-start" data-action="toggle-condition" data-cond="${esc(r.conditionKey)}">
                    ${isActive ? `Rimuovi "${esc(r.conditionKey)}" da ${esc(ch.name)}` : `Applica "${esc(r.conditionKey)}" a ${esc(ch.name)}`}
                  </button>` : ''}
                </div>` : ''}
            </div>`;
        }).join('')}
      </div>
    </div>`;
}

function renderCompendiumOptions(ch, ui) {
  const f = ui.compOption;
  const q = (f.query || '').trim().toLowerCase();
  const knownFeats = new Set((ch.features || []).map(ft => ft.name.trim().toLowerCase()));
  const filtered = CLASS_OPTIONS.filter(o => {
    if (f.cat && o.category !== f.cat) return false;
    if (q && !`${o.name} ${o.category} ${o.sourceClass} ${o.prerequisite} ${o.summary}`.toLowerCase().includes(q)) return false;
    return true;
  });

  return `
    <div class="stack-sm">
      <div class="search-wrap">
        <span class="search-ico">${icon('search', 16)}</span>
        <input class="input" id="comp-opt-search" value="${esc(f.query)}" placeholder="Cerca invocazione, metamagia, talento (${filtered.length}/${CLASS_OPTIONS.length})..." data-input="comp-opt-query" />
      </div>

      <div class="row-scroll">
        <button class="chip ${!f.cat ? 'active' : ''}" data-action="comp-opt-cat" data-val="">Tutte (${CLASS_OPTIONS.length})</button>
        ${CLASS_OPTION_CATEGORIES.map(c => `<button class="chip ${f.cat === c ? 'active' : ''}" data-action="comp-opt-cat" data-val="${esc(c)}">${esc(c)}</button>`).join('')}
      </div>

      <div class="stack-sm">
        ${filtered.map(o => {
          const baseName = o.name.split(' (')[0].trim().toLowerCase();
          const has = knownFeats.has(o.name.toLowerCase()) || [...knownFeats].some(k => k.includes(baseName));
          return `
            <div class="card ${has ? 'green-border' : ''} stack-sm">
              <div class="row-between">
                <div>
                  <strong>${esc(o.name)}</strong>
                  <div style="font-size:11.5px;color:var(--accent)">${esc(o.category)}${o.prerequisite ? ` • Prereq: ${esc(o.prerequisite)}` : ''}</div>
                </div>
                ${has ? '<span class="badge green">Nei Tratti ✓</span>' : ''}
              </div>
              <div style="font-size:12.5px">${esc(o.summary)}</div>
              ${!has ? `<button class="btn tonal sm" style="align-self:flex-start" data-action="add-class-option" data-id="${esc(o.id)}">${icon('plus', 14)} Aggiungi ai Tratti di ${esc(ch.name)}</button>` : ''}
            </div>`;
        }).join('')}
      </div>
    </div>`;
}
