// Main Character Sheet Sections: Stats, Combat, Spells, Features, Inventory & Campaign Journal
import { icon } from './icons.js';
import {
  ABILITIES, SKILLS, ABILITY_MAP,
  abilityModifier, savingThrowBonus, skillBonus, passiveScore,
  proficiencyBonus, initiativeBonus, effectiveMaxHp, effectiveArmorClass,
  hitDiceAvailable, hitDiceSummary, spellSaveDc, spellAttackBonus,
  isWarlockFiend, isSorcerer, isClockworkSoul, darkOnesBlessingTempHp,
  totalWeightLb, carryCapacityLb, attunedItemCount,
  isSpellBonusAction, isSpellReaction, castingTimeLabel, formatSigned
} from './dnd-logic.js';

export function esc(str) {
  return String(str ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

// =========================================================================
// 1. STATS, SAVING THROWS & SKILLS
// =========================================================================
export function renderStatsSection(ch) {
  const pb = proficiencyBonus(ch);
  const savesProf = new Set(ch.savingThrowProficiencies || []);
  const skillProfs = ch.skillProficiencies || {};

  const abilitiesHtml = ABILITIES.map(ab => {
    const score = (ch.abilityScores && ch.abilityScores[ab.key]) ?? 10;
    const mod = abilityModifier(ch, ab.key);
    return `
      <button class="ability-tile" data-action="roll-d20" data-title="${esc(ab.nameIt)}" data-bonus="${mod}">
        <div class="ability-lbl">${ab.shortIt}</div>
        <div class="ability-mod">${formatSigned(mod)}</div>
        <div class="ability-score">${score}</div>
      </button>`;
  }).join('');

  const savesHtml = ABILITIES.map(ab => {
    const isProf = savesProf.has(ab.key);
    const bonus = savingThrowBonus(ch, ab.key);
    return `
      <div class="save-row">
        <div class="row" style="gap:7px">
          <button class="prof-dot ${isProf ? 'prof' : ''}" title="Alterna competenza TS" data-action="toggle-save-prof" data-ability="${ab.key}"></button>
          <span style="font-weight:600;cursor:pointer" data-action="roll-d20" data-title="TS ${esc(ab.nameIt)}" data-bonus="${bonus}">${ab.shortIt}</span>
        </div>
        <strong style="color:${isProf ? 'var(--accent)' : 'var(--text)'};cursor:pointer" data-action="roll-d20" data-title="TS ${esc(ab.nameIt)}" data-bonus="${bonus}">${formatSigned(bonus)}</strong>
      </div>`;
  }).join('');

  const skillsHtml = SKILLS.map(sk => {
    const lvl = skillProfs[sk.key] || 'NONE';
    const dotCls = lvl === 'EXPERTISE' ? 'exp' : lvl === 'PROFICIENT' ? 'prof' : lvl === 'HALF' ? 'half' : '';
    const bonus = skillBonus(ch, sk);
    const abShort = ABILITY_MAP[sk.ability]?.shortIt || sk.ability;
    return `
      <div class="skill-row">
        <div class="row" style="gap:8px;min-width:0">
          <button class="prof-dot ${dotCls}" title="Cicla competenza (Nessuna / Mezza / Competenza / Maestria)" data-action="cycle-skill-prof" data-skill="${sk.key}"></button>
          <span style="cursor:pointer;overflow:hidden;text-overflow:ellipsis;white-space:nowrap" data-action="roll-d20" data-title="${esc(sk.nameIt)}" data-bonus="${bonus}">
            ${esc(sk.nameIt)} <span style="color:var(--text-muted);font-size:11px">(${abShort})</span>
          </span>
        </div>
        <strong style="color:${lvl !== 'NONE' ? 'var(--accent)' : 'var(--text)'};cursor:pointer" data-action="roll-d20" data-title="${esc(sk.nameIt)}" data-bonus="${bonus}">${formatSigned(bonus)}</strong>
      </div>`;
  }).join('');

  return `
    <div class="stack">
      <div class="section-header">
        <div>
          <h2 class="section-title">Caratteristiche</h2>
          <div class="section-sub">Tocca una caratteristica o abilità per tirare 1d20 + mod</div>
        </div>
      </div>

      <div class="ability-grid">${abilitiesHtml}</div>

      <div class="card stack-sm">
        <div class="row-between">
          <strong>Tiri Salvezza</strong>
          <span style="font-size:12px;font-weight:700;color:var(--accent)">Comp. ${formatSigned(pb)}</span>
        </div>
        <div class="saves-grid">${savesHtml}</div>
        ${ch.savingThrowNotes ? `<div class="subcard" style="background:var(--accent-dim);border-color:var(--accent-border);font-size:12px">${esc(ch.savingThrowNotes)}</div>` : ''}
      </div>

      <div class="card">
        <div class="row-between" style="margin-bottom:6px">
          <strong>Sensi Passivi</strong>
        </div>
        <div class="form-grid-3" style="text-align:center">
          <div class="subcard"><div style="font-size:11px;color:var(--text-muted)">Percezione</div><strong>${passiveScore(ch, 'PERCEPTION')}</strong></div>
          <div class="subcard"><div style="font-size:11px;color:var(--text-muted)">Indagare</div><strong>${passiveScore(ch, 'INVESTIGATION')}</strong></div>
          <div class="subcard"><div style="font-size:11px;color:var(--text-muted)">Intuizione</div><strong>${passiveScore(ch, 'INSIGHT')}</strong></div>
        </div>
      </div>

      <div class="card stack-sm">
        <div class="row-between">
          <strong>Abilità (18)</strong>
          <span style="font-size:11px;color:var(--text-muted)">Pallino = Modifica • Riga = Tira</span>
        </div>
        <div>${skillsHtml}</div>
      </div>
    </div>`;
}

// =========================================================================
// 2. COMBAT, HP, TEMP HP, DEATH SAVES, CLASS QUICK ACTIONS, ATTACKS & RESOURCES
// =========================================================================
export function renderCombatSection(ch) {
  const c = ch.combat || {};
  const effMax = effectiveMaxHp(ch);
  const curHp = c.currentHp || 0;
  const pct = Math.min(100, Math.max(0, Math.round((curHp / effMax) * 100)));
  const hpColor = pct > 50 ? 'var(--green)' : pct > 25 ? 'var(--amber)' : 'var(--red)';
  const effAc = effectiveArmorClass(ch);
  const init = initiativeBonus(ch);

  const deathSavesHtml = curHp <= 0 ? `
    <div class="card red-border stack-sm" style="background:var(--red-dim)">
      <div class="row-between">
        <strong style="color:var(--red)">${icon('shield', 16)} Tiri Salvezza contro la Morte (0 PF!)</strong>
        <button class="btn danger-solid sm" data-action="roll-death-save">${icon('dice', 14)} Tira 1d20</button>
      </div>
      <div class="row-between" style="font-size:12.5px">
        <div class="row">
          <span>Successi:</span>
          ${[1, 2, 3].map(i => `<button class="prof-dot ${(c.deathSaveSuccesses || 0) >= i ? 'prof' : ''}" style="${(c.deathSaveSuccesses || 0) >= i ? 'background:var(--green);border-color:var(--green)' : ''}" data-action="set-death-saves" data-succ="${(c.deathSaveSuccesses || 0) === i ? i - 1 : i}" data-fail="${c.deathSaveFailures || 0}"></button>`).join('')}
        </div>
        <div class="row">
          <span>Fallimenti:</span>
          ${[1, 2, 3].map(i => `<button class="prof-dot ${(c.deathSaveFailures || 0) >= i ? 'prof' : ''}" style="${(c.deathSaveFailures || 0) >= i ? 'background:var(--red);border-color:var(--red)' : ''}" data-action="set-death-saves" data-succ="${c.deathSaveSuccesses || 0}" data-fail="${(c.deathSaveFailures || 0) === i ? i - 1 : i}"></button>`).join('')}
        </div>
      </div>
    </div>` : '';

  const quickActions = [];
  if (isWarlockFiend(ch)) {
    const dob = darkOnesBlessingTempHp(ch);
    quickActions.push(`<button class="btn tonal sm" data-action="set-temp-hp" data-val="${Math.max(c.tempHp || 0, dob)}">${icon('flame', 14)} +${dob} PF Temp (Dark One)</button>`);
    quickActions.push(`<button class="btn sm" data-action="open-fiendish">${icon('shield', 14)} ${c.fiendishResilienceType ? `Res.: ${esc(c.fiendishResilienceType)}` : 'Scegli Fiendish Resilience'}</button>`);
  }
  if (isSorcerer(ch)) {
    quickActions.push(`<button class="btn tonal sm" data-action="open-font-of-magic">${icon('sparkles', 14)} Font of Magic (SP ↔ Slot)</button>`);
  }
  if (isClockworkSoul(ch)) {
    quickActions.push(`<button class="btn sm" data-action="open-bastion">${icon('shield', 14)} Bastion of Law</button>`);
  }

  const attacksHtml = (ch.attacks || []).length === 0
    ? `<div class="subcard" style="color:var(--text-muted);font-size:12.5px">Nessun attacco configurato. Usa + per aggiungerlo oppure aggiungilo dal Compendio Oggetti.</div>`
    : (ch.attacks || []).map(atk => `
      <div class="subcard stack-sm">
        <div class="row-between">
          <div>
            <strong>${esc(atk.name)}</strong>
            ${atk.notes ? `<div style="font-size:11.5px;color:var(--text-muted)">${esc(atk.notes)}</div>` : ''}
          </div>
          <button class="icon-btn sm" data-action="edit-attack" data-id="${esc(atk.id)}" title="Modifica">${icon('edit', 14)}</button>
        </div>
        <div class="row-wrap">
          <button class="btn tonal sm" data-action="roll-formula" data-title="Attacco: ${esc(atk.name)}" data-formula="${esc(atk.hitBonus)}">${icon('target', 14)} Colpisci ${esc(atk.hitBonus)}</button>
          <button class="btn sm" data-action="roll-formula" data-title="Danni: ${esc(atk.name)}" data-formula="${esc(atk.damage)}">${icon('dice', 14)} ${esc(atk.damage)} ${esc(atk.damageType)}</button>
        </div>
      </div>`).join('');

  const resourcesHtml = (ch.resources || []).length === 0
    ? `<div class="subcard" style="color:var(--text-muted);font-size:12.5px">Nessuna risorsa tracciata.</div>`
    : (ch.resources || []).map(r => {
      const recLabel = r.recovery === 'SHORT_REST' ? 'Riposo Breve' : r.recovery === 'LONG_REST' ? 'Riposo Lungo' : r.recovery === 'DAWN' ? 'Alba' : 'Manuale';
      return `
        <div class="subcard row-between">
          <div style="min-width:0">
            <strong>${esc(r.name)}</strong>
            <div style="font-size:11px;color:var(--text-muted)">${recLabel}${r.description ? ' • ' + esc(r.description) : ''}</div>
          </div>
          <div class="row" style="gap:4px;flex-shrink:0">
            <button class="icon-btn sm" data-action="adjust-resource" data-id="${esc(r.id)}" data-delta="-1">${icon('minus', 14)}</button>
            <strong style="min-width:44px;text-align:center">${r.current}/${r.max}</strong>
            <button class="icon-btn sm" data-action="adjust-resource" data-id="${esc(r.id)}" data-delta="1">${icon('plus', 14)}</button>
            <button class="icon-btn sm" data-action="edit-resource" data-id="${esc(r.id)}">${icon('edit', 14)}</button>
          </div>
        </div>`;
    }).join('');

  return `
    <div class="stack">
      <div class="vitals-row">
        <div class="vital-tile clickable ${c.tempAcBonus ? 'highlight' : ''}" data-action="open-temp-ac">
          <div class="vital-lbl">CA</div>
          <div class="vital-val">${effAc}</div>
          <div class="vital-sub">${c.tempAcBonus ? `${formatSigned(c.tempAcBonus)} ${esc(c.tempAcLabel || 'Temp')}` : 'Tocca: bonus'}</div>
        </div>
        <div class="vital-tile clickable highlight" data-action="roll-d20" data-title="Iniziativa" data-bonus="${init}">
          <div class="vital-lbl">Iniziativa</div>
          <div class="vital-val" style="color:var(--accent)">${formatSigned(init)}</div>
          <div class="vital-sub">Tocca: tira</div>
        </div>
        <div class="vital-tile">
          <div class="vital-lbl">Velocità</div>
          <div class="vital-val" style="font-size:16px;padding-top:4px">${esc((c.speedText || '9 m').split(' ')[0])}</div>
          <div class="vital-sub">${esc(c.speedText || '9 m (30 ft.)')}</div>
        </div>
        <div class="vital-tile clickable ${ch.heroicInspiration ? 'highlight' : ''}" data-action="toggle-inspiration">
          <div class="vital-lbl">Ispirazione</div>
          <div class="vital-val" style="color:${ch.heroicInspiration ? 'var(--gold)' : 'var(--text-muted)'}">${icon('star', 20)}</div>
          <div class="vital-sub">${ch.heroicInspiration ? 'Attiva!' : 'No'}</div>
        </div>
      </div>

      ${deathSavesHtml}

      <div class="card">
        <div class="row-between">
          <div>
            <strong>Punti Ferita</strong>
            <div style="font-size:11.5px;color:var(--text-muted)">Dadi Vita: ${hitDiceAvailable(ch)}/${(ch.classes || []).reduce((a, b) => a + b.level, 0)} (${hitDiceSummary(ch)})${c.tempMaxHpBonus ? ` • Aid +${c.tempMaxHpBonus} max` : ''}</div>
          </div>
          <div style="font-size:21px;font-weight:800;color:${hpColor}">${curHp} / ${effMax}</div>
        </div>
        <div class="hp-bar-track"><div class="hp-bar-fill" style="width:${pct}%;background:${hpColor}"></div></div>
        <div class="row-wrap" style="justify-content:space-between">
          <div class="row" style="gap:6px">
            <button class="btn red sm" data-action="hp-delta" data-delta="-5">-5</button>
            <button class="btn red sm" data-action="hp-delta" data-delta="-1">-1</button>
            <button class="btn green sm" data-action="hp-delta" data-delta="1">+1</button>
            <button class="btn green sm" data-action="hp-delta" data-delta="5">+5</button>
          </div>
          <button class="btn sm" data-action="open-hp-modal">Danno / Cura / Aid</button>
        </div>

        <div class="temp-hp-strip">
          <div>
            <div style="font-weight:700;color:var(--cyan);font-size:13px">${icon('shield', 14)} PF Temporanei</div>
            <div style="font-size:11px;color:var(--text-muted)">Assorbiti prima dei PF reali</div>
          </div>
          <div class="row" style="gap:4px">
            <button class="icon-btn sm" data-action="temp-hp-delta" data-delta="-1">${icon('minus', 14)}</button>
            <strong style="color:var(--cyan);font-size:16px;min-width:34px;text-align:center">+${c.tempHp || 0}</strong>
            <button class="icon-btn sm" data-action="temp-hp-delta" data-delta="1">${icon('plus', 14)}</button>
            <button class="btn sm" data-action="open-hp-modal">Imposta</button>
          </div>
        </div>

        <div class="row-wrap" style="margin-top:10px">
          <button class="btn sm ${c.concentratingOn || (c.conditions || []).length ? 'tonal' : ''}" data-action="open-conditions">
            ${icon('shield', 14)} ${c.concentratingOn ? `Conc.: ${esc(c.concentratingOn)}` : 'Condizioni / Conc.'}${(c.conditions || []).length ? ` (${c.conditions.length})` : ''}
          </button>
          <button class="btn sm ${(c.exhaustionLevel || 0) > 0 ? 'red' : ''}" data-action="open-exhaustion">
            Indebolimento${(c.exhaustionLevel || 0) > 0 ? `: Liv. ${c.exhaustionLevel}` : ''}
          </button>
          ${quickActions.join('')}
        </div>
        ${(c.conditions || []).length ? `<div class="row-wrap" style="margin-top:8px">${c.conditions.map(cd => `<span class="badge red">${esc(cd)}</span>`).join('')}</div>` : ''}
      </div>

      <div class="card stack-sm">
        <div class="row-between">
          <strong>Attacchi & Azioni</strong>
          <button class="icon-btn sm active" data-action="add-attack" title="Nuovo attacco">${icon('plus', 16)}</button>
        </div>
        ${attacksHtml}
      </div>

      <div class="card stack-sm">
        <div class="row-between">
          <strong>Risorse & Cariche</strong>
          <button class="icon-btn sm active" data-action="add-resource" title="Nuova risorsa">${icon('plus', 16)}</button>
        </div>
        ${resourcesHtml}
      </div>

      ${(c.defenses || []).length || (c.senses || []).length ? `
        <div class="card stack-sm">
          <strong>Difese & Sensi</strong>
          ${(c.defenses || []).length ? `<div style="font-size:12.5px"><span style="color:var(--text-muted)">Resistenze/Immunità:</span> ${esc(c.defenses.join(', '))}</div>` : ''}
          ${(c.senses || []).length ? `<div style="font-size:12.5px"><span style="color:var(--text-muted)">Sensi:</span> ${esc(c.senses.join(', '))}</div>` : ''}
        </div>` : ''}
    </div>`;
}

// =========================================================================
// 3. SPELLS & GRIMOIRE SECTION
// =========================================================================
export function renderSpellsSection(ch, ui) {
  const sc = ch.spellcasting;
  if (!sc || (!sc.enabled && !(sc.spells || []).length)) {
    return `
      <div class="stack">
        <div class="section-header">
          <div><h2 class="section-title">Grimorio & Magia</h2><div class="section-sub">Incantatore non attivo</div></div>
          <div class="row" style="gap:4px">
            <button class="icon-btn" data-action="open-edit-spellcasting" title="Configura slot magia">${icon('tune', 18)}</button>
            <button class="btn tonal sm" data-action="add-spell">${icon('plus', 14)} Aggiungi</button>
          </div>
        </div>
        <div class="card" style="color:var(--text-muted)">Questo personaggio non ha incantesimi attivi. Usa l'icona ingranaggio per configurare slot (Standard o Pact Magic) o aggiungine uno dal <strong>Compendio</strong>.</div>
      </div>`;
  }

  const allSpells = sc.spells || [];
  const f = ui.spellFilter;
  const q = (f.query || '').trim().toLowerCase();
  const filtered = allSpells.filter(sp => {
    if (q && !(sp.name.toLowerCase().includes(q) || (sp.description || '').toLowerCase().includes(q) || (sp.notes || '').toLowerCase().includes(q))) return false;
    if (f.level !== null && sp.level !== f.level) return false;
    if (f.bonus && !isSpellBonusAction(sp)) return false;
    if (f.reaction && !isSpellReaction(sp)) return false;
    if (f.ritual && !sp.ritual) return false;
    if (f.conc && !sp.concentration) return false;
    return true;
  });

  const grouped = new Map();
  for (const sp of filtered) {
    const k = sp.level || 0;
    if (!grouped.has(k)) grouped.set(k, []);
    grouped.get(k).push(sp);
  }
  const levels = [...grouped.keys()].sort((a, b) => a - b);

  const pactHtml = sc.pactMagic && sc.pactMagic.maxSlots > 0 ? (() => {
    const p = sc.pactMagic;
    const avail = Math.max(0, p.maxSlots - (p.usedSlots || 0));
    const boxes = Array.from({ length: p.maxSlots }, (_, i) =>
      `<button class="slot-box pact ${i < avail ? 'avail' : ''}" data-action="toggle-pact-slot" data-idx="${i}">${p.slotLevel}°</button>`
    ).join('');
    return `
      <div class="card violet-border row-between">
        <div>
          <strong style="color:var(--violet)">Pact Magic — Slot di ${p.slotLevel}° Livello</strong>
          <div style="font-size:11.5px;color:var(--text-muted)">Recupera al Riposo Breve • ${avail}/${p.maxSlots} disponibili</div>
        </div>
        <div class="row" style="gap:6px">${boxes}</div>
      </div>`;
  })() : '';

  const stdSlots = (sc.standardSlots || []).filter(s => s.maxSlots > 0).sort((a, b) => a.level - b.level);
  const stdSlotsHtml = stdSlots.length ? `
    <div class="card stack-sm">
      <strong>Slot Incantesimo (Riposo Lungo)</strong>
      ${stdSlots.map(s => {
        const avail = Math.max(0, s.maxSlots - (s.usedSlots || 0));
        const boxes = Array.from({ length: s.maxSlots }, (_, i) =>
          `<button class="slot-box ${i < avail ? 'avail' : ''}" data-action="toggle-std-slot" data-level="${s.level}" data-idx="${i}"></button>`
        ).join('');
        return `<div class="row-between"><span style="font-size:13px">${s.level}° Livello (${avail}/${s.maxSlots})</span><div class="row" style="gap:5px">${boxes}</div></div>`;
      }).join('')}
    </div>` : '';

  const bonusCount = allSpells.filter(isSpellBonusAction).length;
  const reactCount = allSpells.filter(isSpellReaction).length;

  const spellsHtml = levels.length === 0
    ? `<div class="card" style="color:var(--text-muted)">Nessun incantesimo corrisponde ai filtri.</div>`
    : levels.map(lvl => `
      <div class="stack-sm">
        <div style="font-size:11.5px;font-weight:800;color:var(--accent);letter-spacing:0.6px;margin-top:4px">${lvl === 0 ? 'TRUCCHETTI (A VOLONTÀ)' : `INCANTESIMI DI ${lvl}° LIVELLO`}</div>
        ${grouped.get(lvl).map(sp => {
          const isExp = ui.expandedSpellIds.has(sp.id);
          const isBa = isSpellBonusAction(sp);
          const isRe = isSpellReaction(sp);
          const borderCls = isBa ? 'cyan-border' : isRe ? 'amber-border' : '';
          return `
            <div class="expandable-card ${borderCls}">
              <div class="expandable-head" data-action="toggle-expand-spell" data-id="${esc(sp.id)}">
                <div class="row" style="min-width:0;flex:1">
                  <div class="lvl-pill ${lvl === 0 ? 'cantrip' : ''}">${lvl === 0 ? 'T' : `${lvl}°`}</div>
                  <div style="min-width:0;flex:1">
                    <div class="row" style="gap:5px;flex-wrap:wrap">
                      <strong>${esc(sp.name)}</strong>
                      ${isBa ? '<span class="badge cyan">AZIONE BONUS</span>' : ''}
                      ${isRe ? '<span class="badge amber">REAZIONE</span>' : ''}
                      ${sp.concentration ? '<span class="badge violet">C</span>' : ''}
                      ${sp.ritual ? '<span class="badge muted">R</span>' : ''}
                    </div>
                    <div style="font-size:11.5px;color:var(--text-muted)">
                      ${esc(castingTimeLabel(sp.castingTime))} • ${esc(sp.range)}${sp.saveOrAttack ? ` • ${esc(sp.saveOrAttack)}` : ''}
                    </div>
                    ${sp.notes ? `<div style="font-size:11.5px;color:var(--accent)">${esc(sp.notes)}</div>` : ''}
                  </div>
                </div>
                ${icon(isExp ? 'chevronUp' : 'chevronDown', 16)}
              </div>
              ${isExp ? `
                <div class="expandable-body">
                  <div style="font-size:12px;color:var(--text-muted)">Componenti: ${esc(sp.components)} • Durata: ${esc(sp.duration)}${sp.source ? ` • ${esc(sp.source)}` : ''}</div>
                  ${sp.description ? `<div style="font-size:12.5px;white-space:pre-line">${esc(sp.description)}</div>` : ''}
                  <div class="row-wrap">
                    ${sp.level > 0 ? `<button class="btn primary sm" data-action="cast-spell" data-id="${esc(sp.id)}">${icon('sparkles', 14)} Lancia</button>` : ''}
                    ${sp.concentration ? `<button class="btn tonal sm" data-action="set-conc" data-name="${esc(sp.name)}">Concentra</button>` : ''}
                    ${sp.damageFormula ? `<button class="btn sm" data-action="roll-formula" data-title="${esc(sp.name)}" data-formula="${esc(sp.damageFormula)}">${icon('dice', 14)} Tira ${esc(sp.damageFormula)}</button>` : ''}
                    <button class="btn sm" data-action="edit-spell" data-id="${esc(sp.id)}">${icon('edit', 14)} Modifica</button>
                  </div>
                </div>` : ''}
            </div>`;
        }).join('')}
      </div>`).join('');

  return `
    <div class="stack">
      <div class="section-header">
        <div>
          <h2 class="section-title">Grimorio & Magia</h2>
          <div class="section-sub">${esc(sc.classLabel || 'Incantatore')} • ${ABILITY_MAP[sc.ability]?.nameIt || sc.ability}</div>
        </div>
        <div class="row" style="gap:4px">
          <button class="icon-btn" data-action="open-edit-spellcasting" title="Configura slot magia">${icon('tune', 18)}</button>
          <button class="icon-btn active" data-action="add-spell" title="Aggiungi incantesimo">${icon('plus', 18)}</button>
        </div>
      </div>

      <div class="form-grid-3">
        <div class="vital-tile"><div class="vital-lbl">Caratteristica</div><div class="vital-val" style="color:var(--accent);font-size:18px">${ABILITY_MAP[sc.ability]?.shortIt || sc.ability}</div></div>
        <div class="vital-tile"><div class="vital-lbl">CD Salvezza</div><div class="vital-val" style="color:var(--accent)">${spellSaveDc(ch)}</div></div>
        <div class="vital-tile clickable highlight" data-action="roll-d20" data-title="Attacco Incantesimo" data-bonus="${spellAttackBonus(ch)}">
          <div class="vital-lbl">Bonus Attacco</div>
          <div class="vital-val" style="color:var(--accent)">${formatSigned(spellAttackBonus(ch))}</div>
        </div>
      </div>

      ${pactHtml}
      ${stdSlotsHtml}

      <div class="search-wrap">
        <span class="search-ico">${icon('search', 16)}</span>
        <input class="input" id="spell-search-input" value="${esc(f.query)}" placeholder="Cerca incantesimo, fonte o note..." data-input="spell-query" />
        ${f.query ? `<button class="icon-btn sm clear-btn" data-action="clear-spell-query">${icon('close', 14)}</button>` : ''}
      </div>

      <div class="row-scroll">
        <button class="chip ${f.level === null && !f.bonus && !f.reaction && !f.ritual && !f.conc ? 'active' : ''}" data-action="reset-spell-filter">Tutti (${allSpells.length})</button>
        <button class="chip ${f.bonus ? 'active' : ''}" data-action="toggle-spell-filter" data-key="bonus">Azione Bonus (${bonusCount})</button>
        <button class="chip ${f.reaction ? 'active' : ''}" data-action="toggle-spell-filter" data-key="reaction">Reazioni (${reactCount})</button>
        <button class="chip ${f.ritual ? 'active' : ''}" data-action="toggle-spell-filter" data-key="ritual">Rituali</button>
        <button class="chip ${f.conc ? 'active' : ''}" data-action="toggle-spell-filter" data-key="conc">Conc.</button>
      </div>

      ${spellsHtml}
    </div>`;
}

// =========================================================================
// 4. FEATURES & TRAITS
// =========================================================================
export function renderFeaturesSection(ch) {
  const feats = ch.features || [];
  const catNames = { CLASS: 'Classe', SPECIES: 'Specie', FEAT: 'Talento', INVOCATION: 'Invocazione', METAMAGIC: 'Metamagia', HOMEBREW: 'Homebrew' };
  const p = ch.proficiencies || {};

  return `
    <div class="stack">
      <div class="section-header">
        <div>
          <h2 class="section-title">Tratti, Capacità & Talenti</h2>
          <div class="section-sub">${feats.length} tratti registrati</div>
        </div>
        <button class="icon-btn active" data-action="add-feature" title="Nuovo tratto">${icon('plus', 18)}</button>
      </div>

      <div class="card stack-sm">
        <strong>Competenze & Linguaggi</strong>
        <div style="font-size:12.5px"><strong>Armature:</strong> ${esc(p.armor || '—')}</div>
        <div style="font-size:12.5px"><strong>Armi:</strong> ${esc(p.weapons || '—')}</div>
        <div style="font-size:12.5px"><strong>Strumenti:</strong> ${esc(p.tools || '—')}</div>
        <div style="font-size:12.5px"><strong>Linguaggi:</strong> ${esc(p.languages || 'Comune')}</div>
      </div>

      ${feats.length === 0 ? `<div class="card" style="color:var(--text-muted)">Nessun tratto inserito. Puoi aggiungerne uno da <strong>Compendio → Opzioni PG</strong> o con +.</div>` : feats.map(ft => `
        <div class="card stack-sm">
          <div class="row-between">
            <div>
              <strong>${esc(ft.name)}</strong>
              <div style="font-size:11.5px;color:var(--accent)">${catNames[ft.category] || ft.category}${ft.source ? ` • ${esc(ft.source)}` : ''}${ft.actionType ? ` • ${esc(ft.actionType)}` : ''}</div>
            </div>
            <button class="icon-btn sm" data-action="edit-feature" data-id="${esc(ft.id)}">${icon('edit', 14)}</button>
          </div>
          ${ft.description ? `<div style="font-size:12.5px;white-space:pre-line">${esc(ft.description)}</div>` : ''}
        </div>`).join('')}
    </div>`;
}

// =========================================================================
// 5. INVENTORY, COINS, ATTUNEMENT & CAMPAIGN JOURNAL
// =========================================================================
export function renderInventorySection(ch, ui) {
  const inv = ch.inventory || { cp: 0, sp: 0, ep: 0, gp: 0, pp: 0, items: [] };
  const items = inv.items || [];
  const weight = totalWeightLb(ch);
  const cap = carryCapacityLb(ch);
  const pct = Math.min(100, Math.round((weight / Math.max(1, cap)) * 100));
  const attCount = attunedItemCount(ch);
  const filter = ui.invFilter || 'ALL';
  const filtered = items.filter(it => filter === 'EQUIPPED' ? it.equipped : filter === 'ATTUNED' ? it.attuned : true);
  const journal = ch.journalEntries || [];

  return `
    <div class="stack">
      <div class="card stack-sm">
        <div class="row-between">
          <strong>Borsello & Monete</strong>
          <button class="btn sm" data-action="open-coins">Modifica monete</button>
        </div>
        <div class="coins-grid">
          <div class="coin-tile"><strong>${inv.cp || 0}</strong><div style="font-size:10.5px;color:var(--text-muted)">CP</div></div>
          <div class="coin-tile"><strong>${inv.sp || 0}</strong><div style="font-size:10.5px;color:var(--text-muted)">SP</div></div>
          <div class="coin-tile"><strong>${inv.ep || 0}</strong><div style="font-size:10.5px;color:var(--text-muted)">EP</div></div>
          <div class="coin-tile gold"><strong>${inv.gp || 0}</strong><div style="font-size:10.5px;color:var(--accent)">GP</div></div>
          <div class="coin-tile"><strong>${inv.pp || 0}</strong><div style="font-size:10.5px;color:var(--text-muted)">PP</div></div>
        </div>
      </div>

      <div class="card">
        <div class="row-between">
          <strong>Ingombro & Peso</strong>
          <strong style="color:${weight > cap ? 'var(--red)' : 'var(--gold)'}">${weight.toFixed(1)} / ${cap} lb.</strong>
        </div>
        <div class="hp-bar-track"><div class="hp-bar-fill" style="width:${pct}%;background:${weight > cap ? 'var(--red)' : 'var(--gold)'}"></div></div>
        <div style="font-size:11.5px;color:var(--text-muted)">Spingere/Trascinare/Sollevare: ${cap * 2} lb.</div>
      </div>

      <div class="section-header">
        <div>
          <h2 class="section-title">Equipaggiamento (${items.length})</h2>
          <div class="section-sub">Sintonizzazione Oggetti Magici: ${attCount} / 3</div>
        </div>
        <button class="icon-btn active" data-action="add-item" title="Nuovo oggetto">${icon('plus', 18)}</button>
      </div>

      <div class="row-scroll">
        <button class="chip ${filter === 'ALL' ? 'active' : ''}" data-action="set-inv-filter" data-val="ALL">Tutti (${items.length})</button>
        <button class="chip ${filter === 'EQUIPPED' ? 'active' : ''}" data-action="set-inv-filter" data-val="EQUIPPED">Equipaggiati (${items.filter(i => i.equipped).length})</button>
        <button class="chip ${filter === 'ATTUNED' ? 'active' : ''}" data-action="set-inv-filter" data-val="ATTUNED">Sintonizzati (${attCount}/3)</button>
      </div>

      <div class="stack-sm">
        ${filtered.length === 0 ? `<div class="card" style="color:var(--text-muted)">Nessun oggetto in questa vista.</div>` : filtered.map(it => `
          <div class="card row-between">
            <div style="min-width:0;flex:1">
              <div class="row" style="gap:6px;flex-wrap:wrap">
                <strong>${esc(it.name)}</strong>
                ${it.equipped ? '<span class="badge red">Eq</span>' : ''}
                ${it.attuned ? '<span class="badge violet">Sint.</span>' : ''}
              </div>
              <div style="font-size:11.5px;color:var(--text-muted)">${(it.weightLb || 0).toFixed(1)} lb.${it.notes ? ` • ${esc(it.notes)}` : ''}</div>
            </div>
            <div class="row" style="gap:4px;flex-shrink:0">
              <button class="icon-btn sm" data-action="item-qty" data-id="${esc(it.id)}" data-delta="-1">${icon('minus', 14)}</button>
              <strong style="min-width:26px;text-align:center">x${it.quantity}</strong>
              <button class="icon-btn sm" data-action="item-qty" data-id="${esc(it.id)}" data-delta="1">${icon('plus', 14)}</button>
              <button class="icon-btn sm" data-action="edit-item" data-id="${esc(it.id)}">${icon('edit', 14)}</button>
            </div>
          </div>`).join('')}
      </div>

      <div class="section-header" style="margin-top:8px">
        <div>
          <h2 class="section-title">Diario di Campagna (${journal.length})</h2>
          <div class="section-sub">Sessioni, PNG e Missioni</div>
        </div>
        <button class="icon-btn active" data-action="add-journal" title="Nuova nota diario">${icon('plus', 18)}</button>
      </div>
      ${journal.length === 0 ? `<div class="card" style="color:var(--text-muted)">Nessuna voce nel diario. Usa + per annotare sessioni, PNG o missioni.</div>` : journal.map(j => `
        <div class="card stack-sm">
          <div class="row-between">
            <div class="row" style="gap:6px">
              <span class="badge ${j.type === 'QUEST' ? 'amber' : j.type === 'NPC' ? 'cyan' : 'violet'}">${j.type === 'QUEST' ? 'MISSIONE' : j.type === 'NPC' ? 'PNG' : 'SESSIONE'}</span>
              <strong style="${j.completed ? 'text-decoration:line-through;opacity:0.65' : ''}">${esc(j.title)}</strong>
            </div>
            <div class="row" style="gap:2px">
              ${j.type === 'QUEST' ? `<button class="icon-btn sm" data-action="toggle-journal-done" data-id="${esc(j.id)}">${icon('check', 14)}</button>` : ''}
              <button class="icon-btn sm" data-action="edit-journal" data-id="${esc(j.id)}">${icon('edit', 14)}</button>
            </div>
          </div>
          ${j.content ? `<div style="font-size:12.5px;white-space:pre-line">${esc(j.content)}</div>` : ''}
        </div>`).join('')}

      <div class="card stack-sm">
        <div class="row-between">
          <strong>Storia & Note Personaggio</strong>
          <button class="btn sm" data-action="open-notes">Modifica</button>
        </div>
        <div style="font-size:12.5px;white-space:pre-line;color:${ch.profile?.backstory ? 'var(--text)' : 'var(--text-muted)'}">${esc(ch.profile?.backstory || 'Nessuna storia inserita.')}</div>
        ${ch.profile?.sessionNotes ? `<div class="subcard" style="font-size:12px;white-space:pre-line"><strong>Appunti:</strong>\n${esc(ch.profile.sessionNotes)}</div>` : ''}
      </div>
    </div>`;
}
