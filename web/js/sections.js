// Main Character Sheet Sections: Stats, Combat, Spells, Features, Inventory & Campaign Journal (1:1 parity with Android)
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
  const senses = (ch.combat && ch.combat.senses) || [];

  const abilitiesHtml = ABILITIES.map(ab => {
    const score = (ch.abilityScores && ch.abilityScores[ab.key]) ?? 10;
    const mod = abilityModifier(ch, ab.key);
    return `
      <button class="ability-tile" data-action="roll-d20" data-title="Prova di ${esc(ab.nameIt)}" data-bonus="${mod}">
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
          <button class="prof-dot ${dotCls}" title="Modifica competenza abilità" data-action="cycle-skill-prof" data-skill="${sk.key}"></button>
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
          <div class="section-sub">Tocca una caratteristica per tirare 1d20 + mod</div>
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

      <div class="card stack-sm">
        <div class="row-between">
          <strong>Valori Passivi &amp; Sensi</strong>
        </div>
        <div class="form-grid-3" style="text-align:center">
          <div class="subcard"><div style="font-size:11px;color:var(--text-muted)">Percezione</div><strong>${passiveScore(ch, 'PERCEPTION')}</strong></div>
          <div class="subcard"><div style="font-size:11px;color:var(--text-muted)">Intuizione</div><strong>${passiveScore(ch, 'INSIGHT')}</strong></div>
          <div class="subcard"><div style="font-size:11px;color:var(--text-muted)">Indagare</div><strong>${passiveScore(ch, 'INVESTIGATION')}</strong></div>
        </div>
        ${senses.length ? `<div style="font-size:12px;color:var(--text-muted)">${esc(senses.join(' • '))}</div>` : ''}
      </div>

      <div class="card stack-sm">
        <div class="row-between">
          <strong>Abilità</strong>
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
  const tempHp = c.tempHp || 0;
  const pct = Math.min(100, Math.max(0, Math.round((curHp / Math.max(1, effMax)) * 100)));
  const hpColor = pct > 50 ? 'var(--green)' : pct > 25 ? 'var(--amber)' : 'var(--red)';
  const effAc = effectiveArmorClass(ch);
  const init = initiativeBonus(ch);
  const speedRaw = c.speedText || '9 m (30 ft.)';
  const speedParts = speedRaw.split(' ');
  const speedVal = speedParts[0] || '9';
  const speedSub = speedParts.slice(1).join(' ') || 'm';

  const showDeathSaves = curHp <= 0 || (c.deathSaveSuccesses || 0) > 0 || (c.deathSaveFailures || 0) > 0;
  const isStabilized = (c.deathSaveSuccesses || 0) >= 3;
  const isDead = (c.deathSaveFailures || 0) >= 3;
  const dsCls = isDead ? 'dead' : isStabilized ? 'stabilized' : '';
  const dsBadgeCls = isDead ? 'red' : isStabilized ? 'green' : 'amber';
  const dsLabel = isDead ? '3 FALLIMENTI' : isStabilized ? 'STABILIZZATO' : 'A TERRA (0 PF)';

  const deathSavesHtml = showDeathSaves ? `
    <div class="death-saves-box ${dsCls}">
      <div class="row-between">
        <div class="row" style="gap:6px">
          <strong>TS Morte</strong>
          <span class="badge ${dsBadgeCls}">${dsLabel}</span>
        </div>
        <button class="btn ${isDead ? 'danger-solid' : 'tonal'} sm" data-action="roll-death-save">${icon('dice', 14)} Tira 1d20</button>
      </div>
      <div class="row-between" style="font-size:12.5px">
        <div class="row" style="gap:6px">
          <span>Successi:</span>
          ${[1, 2, 3].map(i => `<button class="prof-dot ${(c.deathSaveSuccesses || 0) >= i ? 'prof' : ''}" style="${(c.deathSaveSuccesses || 0) >= i ? 'background:var(--green);border-color:var(--green)' : ''}" data-action="set-death-saves" data-succ="${(c.deathSaveSuccesses || 0) === i ? i - 1 : i}" data-fail="${c.deathSaveFailures || 0}"></button>`).join('')}
        </div>
        <div class="row" style="gap:6px">
          <span>Fallimenti:</span>
          ${[1, 2, 3].map(i => `<button class="prof-dot ${(c.deathSaveFailures || 0) >= i ? 'prof' : ''}" style="${(c.deathSaveFailures || 0) >= i ? 'background:var(--red);border-color:var(--red)' : ''}" data-action="set-death-saves" data-succ="${c.deathSaveSuccesses || 0}" data-fail="${(c.deathSaveFailures || 0) === i ? i - 1 : i}"></button>`).join('')}
        </div>
      </div>
    </div>` : '';

  const quickActions = [];
  if (isWarlockFiend(ch)) {
    const dob = darkOnesBlessingTempHp(ch);
    quickActions.push(`<button class="btn tonal sm" data-action="set-temp-hp" data-val="${Math.max(tempHp, dob)}">${icon('flame', 14)} +${dob} PF Temp (Dark One)</button>`);
    quickActions.push(`<button class="btn sm" data-action="open-fiendish">${icon('shield', 14)} ${c.fiendishResilienceType ? `Resilienza: ${esc(c.fiendishResilienceType)}` : 'Scegli Fiendish Resilience'}</button>`);
  }
  if (isSorcerer(ch)) {
    quickActions.push(`<button class="btn tonal sm" data-action="open-font-of-magic">${icon('sparkles', 14)} Font of Magic (SP ↔ Slot)</button>`);
  }
  if (isClockworkSoul(ch)) {
    const wardDice = ((ch.resources || []).find(r => (r.name || '').toLowerCase().includes('bastion of law'))?.current) || 0;
    quickActions.push(`<button class="btn sm" data-action="open-bastion">${icon('shield', 14)} ${wardDice > 0 ? `Bastion of Law (${wardDice}d8)` : 'Bastion of Law'}</button>`);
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

  const acSubtitle = c.tempAcBonus
    ? (c.tempAcLabel ? `${formatSigned(c.tempAcBonus)} ${c.tempAcLabel}` : `Base ${c.armorClass} (${formatSigned(c.tempAcBonus)})`)
    : 'Tocca: bonus CA';

  return `
    <div class="stack">
      <div class="vitals-row">
        <div class="vital-tile clickable ${c.tempAcBonus ? 'highlight' : ''}" data-action="open-temp-ac">
          <div class="vital-lbl">CA</div>
          <div class="vital-val">${effAc}</div>
          <div class="vital-sub">${esc(acSubtitle)}</div>
        </div>
        <div class="vital-tile clickable highlight" data-action="roll-d20" data-title="Iniziativa" data-bonus="${init}">
          <div class="vital-lbl">Iniziativa</div>
          <div class="vital-val" style="color:var(--accent)">${formatSigned(init)}</div>
          <div class="vital-sub">Tocca: tira</div>
        </div>
        <div class="vital-tile">
          <div class="vital-lbl">Velocità</div>
          <div class="vital-val">${esc(speedVal)}</div>
          <div class="vital-sub">${esc(speedSub)}</div>
        </div>
        <div class="vital-tile clickable ${ch.heroicInspiration ? 'highlight' : ''}" data-action="toggle-inspiration">
          <div class="vital-lbl">Ispirazione</div>
          <div class="vital-val" style="color:${ch.heroicInspiration ? 'var(--gold)' : 'var(--text-muted)'}">${ch.heroicInspiration ? '★' : '☆'}</div>
          <div class="vital-sub">${ch.heroicInspiration ? 'Attiva' : 'No'}</div>
        </div>
      </div>

      <div class="card">
        <div class="row-between">
          <div style="min-width:0">
            <strong style="font-size:15.5px">Punti Ferita</strong>
            <div style="font-size:11.5px;color:var(--text-muted)">Dadi Vita: ${hitDiceAvailable(ch)}/${(ch.classes || []).reduce((a, b) => a + b.level, 0)} (${hitDiceSummary(ch)})</div>
          </div>
          <div class="row" style="gap:6px;flex-shrink:0">
            ${(c.tempMaxHpBonus || 0) > 0 ? `<button class="badge green" style="border:0;cursor:pointer" data-action="open-hp-modal">+${c.tempMaxHpBonus} Max</button>` : ''}
            <div style="font-size:21px;font-weight:800;color:${hpColor}">${curHp} / ${effMax}</div>
          </div>
        </div>

        <div class="hp-bar-track"><div class="hp-bar-fill" style="width:${pct}%;background:${hpColor}"></div></div>

        <div class="hp-quick-grid">
          <button class="btn red sm" data-action="hp-delta" data-delta="-5">-5</button>
          <button class="btn red sm" data-action="hp-delta" data-delta="-1">-1</button>
          <button class="btn green sm" data-action="hp-delta" data-delta="1">+1</button>
          <button class="btn green sm" data-action="hp-delta" data-delta="5">+5</button>
          <button class="btn tonal sm" data-action="open-hp-modal">Danno/Cura</button>
        </div>

        <div class="temp-hp-strip ${tempHp > 0 ? 'active' : ''}">
          <div style="cursor:pointer;flex:1;min-width:0" data-action="open-hp-modal">
            <div style="font-weight:700;color:${tempHp > 0 ? 'var(--cyan)' : 'var(--text)'};font-size:13px;display:flex;align-items:center;gap:5px"><span style="color:var(--cyan);display:inline-flex">${icon('shield', 15)}</span> PF Temporanei</div>
            <div style="font-size:11px;color:var(--text-muted)">Assorbiti prima dei PF reali</div>
          </div>
          <div class="row" style="gap:4px;flex-shrink:0">
            <button class="icon-btn sm" ${tempHp <= 0 ? 'disabled' : ''} data-action="temp-hp-delta" data-delta="-1" title="Riduci PF Temp">${icon('minus', 14)}</button>
            <strong style="color:${tempHp > 0 ? 'var(--cyan)' : 'var(--text-muted)'};font-size:15.5px;min-width:30px;text-align:center">+${tempHp}</strong>
            <button class="icon-btn sm" data-action="temp-hp-delta" data-delta="1" title="Aumenta PF Temp">${icon('plus', 14)}</button>
            <button class="btn tonal sm" data-action="open-hp-modal">Imposta</button>
          </div>
        </div>

        <div class="row-wrap" style="margin-top:10px">
          ${c.concentratingOn ? `
            <button class="chip active" data-action="clear-conc" title="Termina concentrazione">
              ${icon('sparkles', 13)} Conc: ${esc(c.concentratingOn)} ${icon('close', 13)}
            </button>` : ''}
          ${(c.conditions || []).map(cd => `
            <button class="chip active" style="border-color:var(--red);color:var(--red);background:var(--red-dim)" data-action="toggle-condition" data-cond="${esc(cd)}" title="Rimuovi condizione">
              ${esc(cd)} ${icon('close', 13)}
            </button>`).join('')}
          <button class="chip" data-action="open-conditions">
            ${icon('shield', 14)} Condizioni / Conc.
          </button>
          <button class="chip ${(c.exhaustionLevel || 0) > 0 ? 'active' : ''}" style="${(c.exhaustionLevel || 0) > 0 ? 'border-color:var(--red);color:var(--red);background:var(--red-dim)' : ''}" data-action="open-exhaustion">
            ${(c.exhaustionLevel || 0) > 0 ? `Indebolimento ${c.exhaustionLevel}/6` : 'Indebolimento'}
          </button>
        </div>

        ${quickActions.length ? `<div class="row-wrap" style="margin-top:8px">${quickActions.join('')}</div>` : ''}

        ${deathSavesHtml}
      </div>

      <div class="card stack-sm">
        <div class="row-between">
          <strong>Attacchi &amp; Azioni</strong>
          <button class="icon-btn sm active" data-action="add-attack" title="Nuovo attacco">${icon('plus', 16)}</button>
        </div>
        ${attacksHtml}
      </div>

      <div class="card stack-sm">
        <div class="row-between">
          <strong>Risorse &amp; Cariche</strong>
          <button class="icon-btn sm active" data-action="add-resource" title="Nuova risorsa">${icon('plus', 16)}</button>
        </div>
        ${resourcesHtml}
      </div>

      ${(c.defenses || []).length || c.fiendishResilienceType || (c.senses || []).length ? `
        <div class="card stack-sm">
          <strong>Difese &amp; Sensi</strong>
          ${((c.defenses || []).length || c.fiendishResilienceType) ? `<div style="font-size:12.5px"><span style="color:var(--text-muted)">Resistenze/Immunità:</span> ${esc([...(c.defenses || []), ...(c.fiendishResilienceType ? [`Fiendish Resilience: ${c.fiendishResilienceType}`] : [])].join(' • '))}</div>` : ''}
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
          <div><h2 class="section-title">Grimorio &amp; Magia</h2><div class="section-sub">Incantatore non attivo</div></div>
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
    if (q && !(sp.name.toLowerCase().includes(q) || (sp.source || '').toLowerCase().includes(q) || (sp.description || '').toLowerCase().includes(q) || (sp.notes || '').toLowerCase().includes(q))) return false;
    if (f.level !== null && sp.level !== f.level) return false;
    if (f.bonus && !isSpellBonusAction(sp)) return false;
    if (f.reaction && !isSpellReaction(sp)) return false;
    if (f.ritual && !sp.ritual) return false;
    if (f.conc && !sp.concentration) return false;
    return true;
  }).sort((a, b) => (a.level - b.level) || a.name.localeCompare(b.name));

  const grouped = new Map();
  for (const sp of filtered) {
    const k = sp.level || 0;
    if (!grouped.has(k)) grouped.set(k, []);
    grouped.get(k).push(sp);
  }
  const levels = [...grouped.keys()].sort((a, b) => a - b);
  const presentLevels = [...new Set(allSpells.map(s => s.level || 0))].sort((a, b) => a - b);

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
        <div style="font-size:11.5px;font-weight:800;color:var(--accent);letter-spacing:0.6px;margin-top:4px">${lvl === 0 ? 'TRUCCHETTI (A VOLONTÀ)' : `LIVELLO ${lvl}`}</div>
        ${grouped.get(lvl).map(sp => {
          const isExp = ui.expandedSpellIds.has(sp.id);
          const isBa = isSpellBonusAction(sp);
          const isRe = isSpellReaction(sp);
          const borderCls = isBa ? 'cyan-border' : isRe ? 'amber-border' : '';
          const isAttackSpell = (sp.saveOrAttack || '').trim().startsWith('+');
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
                      ${sp.level > 0 && !sp.alwaysPrepared && !sp.prepared ? '<span class="badge muted">Non prep.</span>' : ''}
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
                    ${isAttackSpell ? `<button class="btn tonal sm" data-action="roll-formula" data-title="${esc(sp.name)}" data-formula="${esc(sp.saveOrAttack)}">${icon('target', 14)} Colpisci ${esc(sp.saveOrAttack)}</button>` : ''}
                    ${sp.damageFormula ? `<button class="btn sm" data-action="roll-formula" data-title="${esc(sp.name)} (Danni)" data-formula="${esc(sp.damageFormula)}">${icon('dice', 14)} Tira ${esc(sp.damageFormula)}</button>` : ''}
                    ${sp.level > 0 && !sp.alwaysPrepared ? `<button class="btn sm ${sp.prepared ? 'tonal' : ''}" data-action="toggle-spell-prepared" data-id="${esc(sp.id)}">${sp.prepared ? 'Preparato ✓' : 'Prepara'}</button>` : ''}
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
          <h2 class="section-title">Grimorio &amp; Magia</h2>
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
        <button class="chip ${f.ritual ? 'active' : ''}" data-action="toggle-spell-filter" data-key="ritual">Rituali [R]</button>
        <button class="chip ${f.conc ? 'active' : ''}" data-action="toggle-spell-filter" data-key="conc">Conc.</button>
        ${presentLevels.map(lvl => `<button class="chip ${f.level === lvl ? 'active' : ''}" data-action="set-spell-level" data-level="${lvl}">${lvl === 0 ? 'Trucchetti' : `${lvl}°`}</button>`).join('')}
      </div>

      ${spellsHtml}
    </div>`;
}

// =========================================================================
// 4. FEATURES & TRAITS
// =========================================================================
const FEATURE_CATS = [
  { key: 'CLASS', label: 'Classe' },
  { key: 'SUBCLASS', label: 'Sottoclasse' },
  { key: 'INVOCATION_METAMAGIC', label: 'Invocazioni / Metamagia' },
  { key: 'SPECIES', label: 'Specie / Razza' },
  { key: 'FEAT', label: 'Talenti' },
  { key: 'HOMEBREW', label: 'Homebrew' }
];
const FEATURE_CAT_MAP = {
  ...Object.fromEntries(FEATURE_CATS.map(c => [c.key, c.label])),
  INVOCATION: 'Invocazioni / Metamagia',
  METAMAGIC: 'Invocazioni / Metamagia'
};

export function renderFeaturesSection(ch, ui = {}) {
  const feats = ch.features || [];
  const ff = ui.featureFilter || { query: '', category: null };
  const q = (ff.query || '').trim().toLowerCase();
  const p = ch.proficiencies || {};

  const filtered = feats.filter(ft => {
    const normCat = (ft.category === 'INVOCATION' || ft.category === 'METAMAGIC') ? 'INVOCATION_METAMAGIC' : ft.category;
    if (ff.category && normCat !== ff.category) return false;
    if (q && !(
      (ft.name || '').toLowerCase().includes(q) ||
      (ft.description || '').toLowerCase().includes(q) ||
      (ft.source || '').toLowerCase().includes(q)
    )) return false;
    return true;
  });

  return `
    <div class="stack">
      <div class="section-header">
        <div>
          <h2 class="section-title">Capacità, Tratti &amp; Talenti</h2>
          <div class="section-sub">Classe, Invocazioni, Metamagia, Specie &amp; Homebrew</div>
        </div>
        <button class="icon-btn active" data-action="add-feature" title="Nuovo tratto">${icon('plus', 18)}</button>
      </div>

      <div class="search-wrap">
        <span class="search-ico">${icon('search', 16)}</span>
        <input class="input" id="feature-search-input" value="${esc(ff.query || '')}" placeholder="Cerca capacità, talento o homebrew..." data-input="feature-query" />
        ${ff.query ? `<button class="icon-btn sm clear-btn" data-action="clear-feature-query">${icon('close', 14)}</button>` : ''}
      </div>

      <div class="row-scroll">
        <button class="chip ${!ff.category ? 'active' : ''}" data-action="set-feature-cat" data-val="">Tutti (${feats.length})</button>
        ${FEATURE_CATS.map(cat => {
          const count = feats.filter(f => {
            const nc = (f.category === 'INVOCATION' || f.category === 'METAMAGIC') ? 'INVOCATION_METAMAGIC' : f.category;
            return nc === cat.key;
          }).length;
          if (count === 0 && cat.key !== 'HOMEBREW') return '';
          return `<button class="chip ${ff.category === cat.key ? 'active' : ''}" data-action="set-feature-cat" data-val="${cat.key}">${cat.label} (${count})</button>`;
        }).join('')}
      </div>

      ${filtered.length === 0 ? `<div class="card" style="color:var(--text-muted)">Nessun tratto trovato. Premi + per aggiungere capacità di classe o regole homebrew.</div>` : filtered.map(ft => `
        <div class="card stack-sm">
          <div class="row-between">
            <div>
              <strong>${esc(ft.name)}</strong>
              <div style="font-size:11.5px;color:var(--accent)">${FEATURE_CAT_MAP[ft.category] || ft.category}${ft.source ? ` • ${esc(ft.source)}` : ''}${ft.actionType ? ` • ${esc(ft.actionType)}` : ''}</div>
            </div>
            <button class="icon-btn sm" data-action="edit-feature" data-id="${esc(ft.id)}">${icon('edit', 14)}</button>
          </div>
          ${ft.description ? `<div style="font-size:12.5px;white-space:pre-line">${esc(ft.description)}</div>` : ''}
        </div>`).join('')}

      <div class="card stack-sm">
        <strong>Competenze &amp; Linguaggi</strong>
        ${p.armor ? `<div style="font-size:12.5px"><strong style="color:var(--accent)">Armature:</strong> ${esc(p.armor)}</div>` : ''}
        ${p.weapons ? `<div style="font-size:12.5px"><strong style="color:var(--accent)">Armi:</strong> ${esc(p.weapons)}</div>` : ''}
        ${p.tools ? `<div style="font-size:12.5px"><strong style="color:var(--accent)">Strumenti:</strong> ${esc(p.tools)}</div>` : ''}
        <div style="font-size:12.5px"><strong style="color:var(--accent)">Linguaggi:</strong> ${esc(p.languages || 'Comune')}</div>
      </div>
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
  const jFilter = ui.journalFilter || '';
  const normJCat = (j) => j.category || j.type || 'SESSION';
  const filteredJournal = journal.filter(j => !jFilter || normJCat(j) === jFilter);

  return `
    <div class="stack">
      <div class="card stack-sm" style="cursor:pointer" data-action="open-coins">
        <div class="row-between">
          <strong>Borsello &amp; Monete</strong>
          <span style="font-size:11.5px;color:var(--accent);font-weight:600">Tocca per modificare</span>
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
          <strong>Ingombro &amp; Peso</strong>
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
          <div class="section-sub">Appunti di sessione, PNG incontrati e Missioni attive</div>
        </div>
        <button class="icon-btn active" data-action="add-journal" title="Nuova voce diario">${icon('plus', 18)}</button>
      </div>

      <div class="row-scroll">
        <button class="chip ${!jFilter ? 'active' : ''}" data-action="set-journal-filter" data-val="">Tutti (${journal.length})</button>
        <button class="chip ${jFilter === 'SESSION' ? 'active' : ''}" data-action="set-journal-filter" data-val="SESSION">Sessione (${journal.filter(j => normJCat(j) === 'SESSION').length})</button>
        <button class="chip ${jFilter === 'NPC' ? 'active' : ''}" data-action="set-journal-filter" data-val="NPC">PNG (${journal.filter(j => normJCat(j) === 'NPC').length})</button>
        <button class="chip ${jFilter === 'QUEST' ? 'active' : ''}" data-action="set-journal-filter" data-val="QUEST">Missione (${journal.filter(j => normJCat(j) === 'QUEST').length})</button>
      </div>

      ${filteredJournal.length === 0 ? `<div class="card" style="color:var(--text-muted)">Nessuna voce nel diario. Premi + per aggiungere una Sessione, un PNG o una Missione.</div>` : filteredJournal.map(j => {
        const cat = normJCat(j);
        return `
        <div class="card stack-sm">
          <div class="row-between">
            <div class="row" style="gap:6px;flex-wrap:wrap">
              <span class="badge ${cat === 'QUEST' ? 'amber' : cat === 'NPC' ? 'cyan' : 'violet'}">${cat === 'QUEST' ? 'MISSIONE' : cat === 'NPC' ? 'PNG' : 'SESSIONE'}</span>
              <strong style="${j.completed ? 'text-decoration:line-through;opacity:0.65' : ''}">${esc(j.title)}</strong>
              ${j.dateLabel ? `<span style="font-size:11px;color:var(--accent)">${esc(j.dateLabel)}</span>` : ''}
            </div>
            <div class="row" style="gap:2px">
              ${cat === 'QUEST' ? `<button class="icon-btn sm" data-action="toggle-journal-done" data-id="${esc(j.id)}" title="Segna completata">${icon('check', 14)}</button>` : ''}
              <button class="icon-btn sm" data-action="edit-journal" data-id="${esc(j.id)}" title="Modifica voce">${icon('edit', 14)}</button>
            </div>
          </div>
          ${j.content ? `<div style="font-size:12.5px;white-space:pre-line">${esc(j.content)}</div>` : ''}
        </div>`;
      }).join('')}

      <div class="section-header" style="margin-top:6px">
        <div>
          <h2 class="section-title">Storia &amp; Appunti Rapidi</h2>
        </div>
        <button class="icon-btn active" data-action="open-notes" title="Modifica note">${icon('edit', 16)}</button>
      </div>
      <div class="card stack-sm">
        ${ch.profile?.sessionNotes ? `<div><div style="font-size:12px;font-weight:700;color:var(--accent);margin-bottom:3px">Appunti Rapidi</div><div style="font-size:12.5px;white-space:pre-line">${esc(ch.profile.sessionNotes)}</div></div>` : ''}
        ${ch.profile?.backstory ? `${ch.profile?.sessionNotes ? '<hr style="border:0;border-top:1px solid var(--border);margin:2px 0">' : ''}<div><div style="font-size:12px;font-weight:700;color:var(--accent);margin-bottom:3px">Storia Personale</div><div style="font-size:12.5px;white-space:pre-line">${esc(ch.profile.backstory)}</div></div>` : ''}
        ${!ch.profile?.sessionNotes && !ch.profile?.backstory ? `<div style="font-size:12.5px;color:var(--text-muted)">Nessuna nota salvata. Tocca la matita per scrivere appunti di campagna o il background.</div>` : ''}
      </div>
    </div>`;
}
