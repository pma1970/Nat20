// Exact 1:1 JS port of Nat20 Android CharacterModels.kt + DiceRoller.kt
// Ensures 100% JSON interoperability with scheda_xam.json, scheda_crono_lancetti.json, and grimoire_vault.json

export const ABILITIES = [
  { key: 'STR', shortIt: 'FOR', nameIt: 'Forza' },
  { key: 'DEX', shortIt: 'DES', nameIt: 'Destrezza' },
  { key: 'CON', shortIt: 'COS', nameIt: 'Costituzione' },
  { key: 'INT', shortIt: 'INT', nameIt: 'Intelligenza' },
  { key: 'WIS', shortIt: 'SAG', nameIt: 'Saggezza' },
  { key: 'CHA', shortIt: 'CAR', nameIt: 'Carisma' }
];

export const ABILITY_MAP = Object.fromEntries(ABILITIES.map(a => [a.key, a]));

export const SKILLS = [
  { key: 'ACROBATICS', nameIt: 'Acrobazia', ability: 'DEX' },
  { key: 'ANIMAL_HANDLING', nameIt: 'Addestrare Animali', ability: 'WIS' },
  { key: 'ARCANA', nameIt: 'Arcano', ability: 'INT' },
  { key: 'ATHLETICS', nameIt: 'Atletica', ability: 'STR' },
  { key: 'STEALTH', nameIt: 'Furtività', ability: 'DEX' },
  { key: 'INVESTIGATION', nameIt: 'Indagare', ability: 'INT' },
  { key: 'DECEPTION', nameIt: 'Inganno', ability: 'CHA' },
  { key: 'INTIMIDATION', nameIt: 'Intimidire', ability: 'CHA' },
  { key: 'PERFORMANCE', nameIt: 'Intrattenere', ability: 'CHA' },
  { key: 'INSIGHT', nameIt: 'Intuizione', ability: 'WIS' },
  { key: 'MEDICINE', nameIt: 'Medicina', ability: 'WIS' },
  { key: 'NATURE', nameIt: 'Natura', ability: 'INT' },
  { key: 'PERCEPTION', nameIt: 'Percezione', ability: 'WIS' },
  { key: 'PERSUASION', nameIt: 'Persuasione', ability: 'CHA' },
  { key: 'SLEIGHT_OF_HAND', nameIt: 'Rapidità di Mano', ability: 'DEX' },
  { key: 'RELIGION', nameIt: 'Religione', ability: 'INT' },
  { key: 'SURVIVAL', nameIt: 'Sopravvivenza', ability: 'WIS' },
  { key: 'HISTORY', nameIt: 'Storia', ability: 'INT' }
];

export const RULESET_LABELS = {
  DND_2014: '2014 (5e)',
  DND_2024: '2024 (5.5e)',
  HYBRID_HOMEBREW: '2014 / 2024 + Homebrew'
};

export const ACCENTS = {
  CRIMSON_FIEND: { label: 'Cremisi Immondo', primary: '#E05A6D', primaryDim: 'rgba(224,90,109,0.16)', border: 'rgba(224,90,109,0.5)' },
  ARCANE_VIOLET: { label: 'Viola Arcano', primary: '#A78BFA', primaryDim: 'rgba(167,139,250,0.16)', border: 'rgba(167,139,250,0.5)' },
  EMERALD_DRUID: { label: 'Smeraldo Druido', primary: '#34D399', primaryDim: 'rgba(52,211,153,0.16)', border: 'rgba(52,211,153,0.5)' },
  GOLD_PALADIN: { label: 'Oro Paladino', primary: '#FBBF24', primaryDim: 'rgba(251,191,36,0.16)', border: 'rgba(251,191,36,0.5)' },
  STEEL_MARTIAL: { label: 'Acciaio Marziale', primary: '#60A5FA', primaryDim: 'rgba(96,165,250,0.16)', border: 'rgba(96,165,250,0.5)' },
  CLOCKWORK_BRONZE: { label: 'Bronzo Clockwork', primary: '#E8A855', primaryDim: 'rgba(232,168,85,0.16)', border: 'rgba(232,168,85,0.5)' }
};

export const STANDARD_CONDITIONS = [
  'Accecato', 'Affascinato', 'Afferrato', 'Assordato', 'Avvelenato',
  'Incapacitato', 'Invisibile', 'Paralizzato', 'Pietrificato',
  'Privo di Sensi', 'Prono', 'Spaventato', 'Stordito', 'Trattenuto'
];

export const DAMAGE_TYPES = [
  'Acido', 'Contundente', 'Freddo', 'Fuoco', 'Forza', 'Fulmine',
  'Necrotico', 'Perforante', 'Psichico', 'Radioso', 'Tagliente', 'Tuono', 'Veleno'
];

export const FULL_CASTER_SLOTS = {
  1: [2], 2: [3], 3: [4, 2], 4: [4, 3], 5: [4, 3, 2],
  6: [4, 3, 3], 7: [4, 3, 3, 1], 8: [4, 3, 3, 2], 9: [4, 3, 3, 3, 1], 10: [4, 3, 3, 3, 2],
  11: [4, 3, 3, 3, 2, 1], 12: [4, 3, 3, 3, 2, 1], 13: [4, 3, 3, 3, 2, 1, 1], 14: [4, 3, 3, 3, 2, 1, 1],
  15: [4, 3, 3, 3, 2, 1, 1, 1], 16: [4, 3, 3, 3, 2, 1, 1, 1], 17: [4, 3, 3, 3, 2, 1, 1, 1, 1],
  18: [4, 3, 3, 3, 3, 1, 1, 1, 1], 19: [4, 3, 3, 3, 3, 2, 1, 1, 1], 20: [4, 3, 3, 3, 3, 2, 2, 1, 1]
};

export const SORCERY_SLOT_COST = { 1: 2, 2: 3, 3: 5, 4: 6, 5: 7 };

export function uid() {
  if (typeof crypto !== 'undefined' && crypto.randomUUID) return crypto.randomUUID();
  return 'id-' + Math.random().toString(36).slice(2, 10) + Date.now().toString(36);
}

export function formatSigned(v) {
  const n = Number(v) || 0;
  return n >= 0 ? `+${n}` : `${n}`;
}

export function scoreToMod(score) {
  return Math.floor(((Number(score) || 10) - 10) / 2);
}

export function totalLevel(ch) {
  const sum = (ch.classes || []).reduce((acc, c) => acc + Math.max(0, Number(c.level) || 0), 0);
  return Math.max(1, sum);
}

export function proficiencyBonus(ch) {
  if (ch.proficiencyBonusOverride != null) return ch.proficiencyBonusOverride;
  return Math.floor((totalLevel(ch) - 1) / 4) + 2;
}

export function abilityModifier(ch, abilityKey) {
  const score = (ch.abilityScores && ch.abilityScores[abilityKey]) ?? 10;
  return scoreToMod(score);
}

export function savingThrowBonus(ch, abilityKey) {
  const prof = (ch.savingThrowProficiencies || []).includes(abilityKey) ? proficiencyBonus(ch) : 0;
  return abilityModifier(ch, abilityKey) + prof;
}

export function skillBonus(ch, skill) {
  const lvl = (ch.skillProficiencies && ch.skillProficiencies[skill.key]) || 'NONE';
  const pb = proficiencyBonus(ch);
  const mult = lvl === 'EXPERTISE' ? 2 : lvl === 'PROFICIENT' ? 1 : lvl === 'HALF' ? 0.5 : 0;
  const custom = (ch.customSkillBonuses && ch.customSkillBonuses[skill.key]) || 0;
  return abilityModifier(ch, skill.ability) + Math.floor(pb * mult) + custom;
}

export function passiveScore(ch, skillKey) {
  const sk = SKILLS.find(s => s.key === skillKey);
  return 10 + (sk ? skillBonus(ch, sk) : 0);
}

export function initiativeBonus(ch) {
  const c = ch.combat || {};
  if (c.initiativeOverride != null) return c.initiativeOverride;
  return abilityModifier(ch, 'DEX') + (c.initiativeMisc || 0);
}

export function effectiveMaxHp(ch) {
  const c = ch.combat || {};
  return Math.max(1, (c.maxHp || 10) + (c.tempMaxHpBonus || 0));
}

export function effectiveArmorClass(ch) {
  const c = ch.combat || {};
  return Math.max(1, (c.armorClass || 10) + (c.tempAcBonus || 0));
}

export function classSummary(ch) {
  return (ch.classes || []).map(c => {
    const subVal = c.subclassName || c.subclass || '';
    const sub = subVal ? ` (${subVal})` : '';
    return `${c.className} ${c.level}${sub}`;
  }).join(' / ');
}

export function hitDiceAvailable(ch) {
  return Math.max(0, totalLevel(ch) - ((ch.combat && ch.combat.hitDiceSpent) || 0));
}

export function hitDiceSummary(ch) {
  const byDie = {};
  for (const c of (ch.classes || [])) {
    const d = c.hitDie || 8;
    byDie[d] = (byDie[d] || 0) + (c.level || 1);
  }
  return Object.entries(byDie).map(([d, n]) => `${n}d${d}`).join(' + ') || '1d8';
}

export function spellSaveDc(ch) {
  const sc = ch.spellcasting;
  if (!sc) return 8 + proficiencyBonus(ch);
  if (sc.saveDcOverride != null) return sc.saveDcOverride;
  return 8 + proficiencyBonus(ch) + abilityModifier(ch, sc.ability || 'CHA');
}

export function spellAttackBonus(ch) {
  const sc = ch.spellcasting;
  if (!sc) return proficiencyBonus(ch);
  if (sc.attackBonusOverride != null) return sc.attackBonusOverride;
  return proficiencyBonus(ch) + abilityModifier(ch, sc.ability || 'CHA');
}

export function hasConcentrationAdvantage(ch) {
  const notes = (ch.savingThrowNotes || '').toLowerCase();
  if (notes.includes('concentr') && notes.includes('vantaggio')) return true;
  return (ch.features || []).some(f => {
    const n = (f.name || '').toLowerCase();
    return n.includes('eldritch mind') || n.includes('war caster');
  });
}

export function isWarlockFiend(ch) {
  return (ch.classes || []).some(c => {
    const cn = (c.className || '').toLowerCase();
    const sc = (c.subclassName || c.subclass || '').toLowerCase();
    return cn.includes('warlock') && (sc.includes('immondo') || sc.includes('fiend'));
  });
}

export function isSorcerer(ch) {
  return (ch.classes || []).some(c => {
    const cn = (c.className || '').toLowerCase();
    return cn.includes('stregone') || cn.includes('sorcerer');
  });
}

export function isClockworkSoul(ch) {
  return (ch.classes || []).some(c => (c.subclassName || c.subclass || '').toLowerCase().includes('clockwork'));
}

export function darkOnesBlessingTempHp(ch) {
  const wl = (ch.classes || []).find(c => (c.className || '').toLowerCase().includes('warlock'));
  if (!wl) return 0;
  return Math.max(1, abilityModifier(ch, 'CHA') + (wl.level || 1));
}

export function totalWeightLb(ch) {
  return ((ch.inventory && ch.inventory.items) || []).reduce((acc, it) => acc + (Number(it.weightLb) || 0) * Math.max(0, Number(it.quantity) || 0), 0);
}

export function carryCapacityLb(ch) {
  return ((ch.abilityScores && ch.abilityScores.STR) || 10) * 15;
}

export function attunedItemCount(ch) {
  return ((ch.inventory && ch.inventory.items) || []).filter(it => it.attuned).length;
}

export function isSpellBonusAction(sp) {
  const t = (sp.castingTime || '').trim().toLowerCase();
  return t === '1ba' || t === 'ba' || t.includes('bonus');
}

export function isSpellReaction(sp) {
  const t = (sp.castingTime || '').trim().toLowerCase();
  return t === '1r' || t === 'r' || t.includes('reaz') || t.includes('react');
}

export function castingTimeLabel(ct) {
  const u = (ct || '').trim().toUpperCase();
  if (u === '1A') return '1 Azione';
  if (u === '1BA' || u === 'BA') return 'Azione Bonus';
  if (u === '1R' || u === 'R') return 'Reazione';
  return ct || '1 Azione';
}

export function matchingCompendiumClasses(ch) {
  const raw = (ch.classes || []).map(c => (c.className || '').toLowerCase());
  if (ch.spellcasting && ch.spellcasting.classLabel) raw.push(ch.spellcasting.classLabel.toLowerCase());
  const joined = raw.join(' ');
  const set = new Set();
  if (joined.includes('bard')) set.add('Bardo');
  if (joined.includes('chieric') || joined.includes('cleric')) set.add('Chierico');
  if (joined.includes('druid')) set.add('Druido');
  if (joined.includes('mag') || joined.includes('wizard')) set.add('Mago');
  if (joined.includes('paladin')) set.add('Paladino');
  if (joined.includes('ranger')) set.add('Ranger');
  if (joined.includes('stregon') || joined.includes('sorcer')) set.add('Stregone');
  if (joined.includes('warlock')) set.add('Warlock');
  return set;
}

export function applyHpDelta(ch, delta) {
  const next = structuredClone(ch);
  const c = next.combat;
  const maxHp = effectiveMaxHp(next);
  let damageToHp = 0;

  if (delta < 0) {
    let remaining = -delta;
    const absorbed = Math.min(c.tempHp || 0, remaining);
    c.tempHp = (c.tempHp || 0) - absorbed;
    remaining -= absorbed;
    damageToHp = remaining;
    c.currentHp = Math.max(0, (c.currentHp || 0) - remaining);
  } else if (delta > 0) {
    c.currentHp = Math.min(maxHp, (c.currentHp || 0) + delta);
    if (c.currentHp > 0) {
      c.deathSaveSuccesses = 0;
      c.deathSaveFailures = 0;
    }
  }
  return { character: next, actualDamageTaken: delta < 0 ? -delta : 0, damageToHp };
}

export function applyShortRest(ch, healAmount = 0, hitDiceUsed = 0) {
  const next = structuredClone(ch);
  const maxHp = effectiveMaxHp(next);
  next.combat.currentHp = Math.min(maxHp, Math.max(0, (next.combat.currentHp || 0) + Math.max(0, healAmount)));
  if (next.combat.currentHp > 0) {
    next.combat.deathSaveSuccesses = 0;
    next.combat.deathSaveFailures = 0;
  }
  next.combat.hitDiceSpent = Math.min(totalLevel(next), (next.combat.hitDiceSpent || 0) + Math.max(0, hitDiceUsed));
  if (next.spellcasting && next.spellcasting.pactMagic) {
    next.spellcasting.pactMagic.usedSlots = 0;
  }
  next.resources = (next.resources || []).map(r => {
    if (r.recovery === 'SHORT_REST') {
      return { ...r, current: r.resetToZeroOnRest ? 0 : r.max };
    }
    return r;
  });
  return next;
}

export function applyLongRest(ch) {
  const next = structuredClone(ch);
  next.combat.tempMaxHpBonus = 0;
  next.combat.tempHp = 0;
  next.combat.tempAcBonus = 0;
  next.combat.tempAcLabel = '';
  next.combat.currentHp = next.combat.maxHp;
  next.combat.deathSaveSuccesses = 0;
  next.combat.deathSaveFailures = 0;
  next.combat.concentratingOn = null;
  next.combat.exhaustionLevel = Math.max(0, (next.combat.exhaustionLevel || 0) - 1);
  const recoverDice = Math.max(1, Math.floor(totalLevel(next) / 2));
  next.combat.hitDiceSpent = Math.max(0, (next.combat.hitDiceSpent || 0) - recoverDice);
  if (next.spellcasting) {
    if (next.spellcasting.pactMagic) next.spellcasting.pactMagic.usedSlots = 0;
    next.spellcasting.standardSlots = (next.spellcasting.standardSlots || []).map(s => ({ ...s, usedSlots: 0 }));
  }
  next.resources = (next.resources || []).map(r => {
    if (r.recovery === 'SHORT_REST' || r.recovery === 'LONG_REST' || r.recovery === 'DAWN') {
      return { ...r, current: r.resetToZeroOnRest ? 0 : r.max };
    }
    return r;
  });
  return next;
}

export function applyDeathSaveRoll(ch, d20) {
  const next = structuredClone(ch);
  const c = next.combat;
  let outcome = '';
  if (d20 === 20) {
    c.currentHp = 1;
    c.deathSaveSuccesses = 0;
    c.deathSaveFailures = 0;
    outcome = '20 NATURALE! Torni cosciente con 1 PF!';
  } else if (d20 === 1) {
    c.deathSaveFailures = Math.min(3, (c.deathSaveFailures || 0) + 2);
    outcome = c.deathSaveFailures >= 3 ? '1 NATURALE (2 fallimenti) — Personaggio deceduto!' : '1 NATURALE! +2 Fallimenti TS Morte!';
  } else if (d20 >= 10) {
    c.deathSaveSuccesses = Math.min(3, (c.deathSaveSuccesses || 0) + 1);
    outcome = c.deathSaveSuccesses >= 3 ? '3° Successo! Il personaggio è STABILE.' : `Successo (${c.deathSaveSuccesses}/3)`;
  } else {
    c.deathSaveFailures = Math.min(3, (c.deathSaveFailures || 0) + 1);
    outcome = c.deathSaveFailures >= 3 ? '3° Fallimento — Personaggio deceduto!' : `Fallimento (${c.deathSaveFailures}/3)`;
  }
  return { character: next, outcome };
}

export function applyLevelUp(ch, classIndex, hpGain, autoUpdateSlots = true) {
  const next = structuredClone(ch);
  const cls = next.classes[classIndex];
  if (!cls) return next;
  cls.level = Math.min(20, (cls.level || 1) + 1);
  next.combat.maxHp = (next.combat.maxHp || 10) + Math.max(1, hpGain);
  next.combat.currentHp = Math.min(effectiveMaxHp(next), (next.combat.currentHp || 0) + Math.max(1, hpGain));

  const cn = (cls.className || '').toLowerCase();
  if (autoUpdateSlots && next.spellcasting) {
    if (cn.includes('warlock') && next.spellcasting.pactMagic) {
      const lvl = cls.level;
      next.spellcasting.pactMagic.slotLevel = Math.min(5, Math.ceil(lvl / 2));
      next.spellcasting.pactMagic.maxSlots = lvl === 1 ? 1 : lvl <= 10 ? 2 : lvl <= 16 ? 3 : 4;
      next.spellcasting.pactMagic.usedSlots = 0;
    } else if (['stregone', 'sorcerer', 'mago', 'wizard', 'chierico', 'cleric', 'druido', 'druid', 'bardo', 'bard'].some(k => cn.includes(k))) {
      const table = FULL_CASTER_SLOTS[cls.level] || [];
      next.spellcasting.standardSlots = table.map((maxS, i) => {
        const existing = (next.spellcasting.standardSlots || []).find(s => s.level === i + 1);
        return { level: i + 1, maxSlots: maxS, usedSlots: existing ? Math.min(existing.usedSlots, maxS) : 0 };
      });
    }
  }
  if (cn.includes('stregone') || cn.includes('sorcerer')) {
    next.resources = (next.resources || []).map(r => {
      if ((r.name || '').toLowerCase().includes('stregoneria') || (r.name || '').toLowerCase().includes('sorcery')) {
        return { ...r, max: cls.level, current: Math.min(cls.level, r.current + 1) };
      }
      return r;
    });
  }
  return next;
}

export function convertSlotToSp(ch, slotLevel) {
  const next = structuredClone(ch);
  const slots = next.spellcasting && next.spellcasting.standardSlots;
  if (!slots) return null;
  const slot = slots.find(s => s.level === slotLevel);
  if (!slot || (slot.maxSlots - slot.usedSlots) <= 0) return null;
  const spRes = (next.resources || []).find(r => (r.name || '').toLowerCase().includes('stregoneria') || (r.name || '').toLowerCase().includes('sorcery'));
  if (!spRes) return null;
  slot.usedSlots += 1;
  spRes.current = Math.min(spRes.max, spRes.current + slotLevel);
  return next;
}

export function createSlotFromSp(ch, slotLevel) {
  const cost = SORCERY_SLOT_COST[slotLevel];
  if (!cost) return null;
  const next = structuredClone(ch);
  const spRes = (next.resources || []).find(r => (r.name || '').toLowerCase().includes('stregoneria') || (r.name || '').toLowerCase().includes('sorcery'));
  if (!spRes || spRes.current < cost) return null;
  const slots = next.spellcasting && next.spellcasting.standardSlots;
  if (!slots) return null;
  spRes.current -= cost;
  const existing = slots.find(s => s.level === slotLevel);
  if (existing) {
    if (existing.usedSlots > 0) existing.usedSlots -= 1;
    else existing.maxSlots += 1;
  } else {
    slots.push({ level: slotLevel, maxSlots: 1, usedSlots: 0 });
    slots.sort((a, b) => a.level - b.level);
  }
  return next;
}

// --- Dice Roller ---

function randInt(sides) {
  return Math.floor(Math.random() * sides) + 1;
}

export function rollD20(title, modifier = 0, mode = 'NORMAL') {
  const r1 = randInt(20);
  const r2 = mode === 'NORMAL' ? null : randInt(20);
  const kept = mode === 'ADVANTAGE' ? Math.max(r1, r2) : mode === 'DISADVANTAGE' ? Math.min(r1, r2) : r1;
  const total = kept + modifier;
  const modText = modifier === 0 ? '' : formatSigned(modifier);
  const modeTag = mode === 'ADVANTAGE' ? ' (Vant.)' : mode === 'DISADVANTAGE' ? ' (Svant.)' : '';
  return {
    id: uid(),
    title,
    formula: `1d20${modText}${modeTag}`,
    rolls: r2 != null ? [r1, r2] : [r1],
    kept,
    modifier,
    total,
    isNat20: kept === 20,
    isNat1: kept === 1,
    timestamp: new Date().toLocaleTimeString('it-IT', { hour: '2-digit', minute: '2-digit' })
  };
}

export function rollFormula(title, formulaStr) {
  const clean = (formulaStr || '').trim().replace(/\s+/g, '');
  if (!clean) return rollD20(title, 0, 'NORMAL');
  if (/^[+-]\d+$/.test(clean)) return rollD20(title, parseInt(clean, 10), 'NORMAL');

  const tokenRe = /([+-]?)(\d*d\d+|\d+)/gi;
  let total = 0;
  const rolls = [];
  let modifier = 0;
  let match;
  let matched = false;
  while ((match = tokenRe.exec(clean)) !== null) {
    matched = true;
    const sign = match[1] === '-' ? -1 : 1;
    const part = match[2].toLowerCase();
    if (part.includes('d')) {
      const [cntStr, sidesStr] = part.split('d');
      const count = Math.min(50, Math.max(1, parseInt(cntStr || '1', 10)));
      const sides = Math.min(1000, Math.max(2, parseInt(sidesStr, 10)));
      for (let i = 0; i < count; i++) {
        const r = randInt(sides);
        rolls.push(sign * r);
        total += sign * r;
      }
    } else {
      const val = sign * parseInt(part, 10);
      modifier += val;
      total += val;
    }
  }
  if (!matched) return rollD20(title, 0, 'NORMAL');
  return {
    id: uid(),
    title,
    formula: clean,
    rolls,
    modifier,
    total,
    isNat20: rolls.length === 1 && clean.toLowerCase().startsWith('1d20') && rolls[0] === 20,
    isNat1: rolls.length === 1 && clean.toLowerCase().startsWith('1d20') && rolls[0] === 1,
    timestamp: new Date().toLocaleTimeString('it-IT', { hour: '2-digit', minute: '2-digit' })
  };
}

// --- Character Creation Templates ---
export const CHARACTER_TEMPLATES = [
  { id: 'WARLOCK', label: 'Warlock (Pact Magic)', cls: 'Warlock', hitDie: 8, ability: 'CHA', pact: true, accent: 'CRIMSON_FIEND', scores: { STR: 8, DEX: 14, CON: 14, INT: 10, WIS: 10, CHA: 16 }, saves: ['WIS', 'CHA'] },
  { id: 'SORCERER', label: 'Stregone (Incantatore)', cls: 'Stregone', hitDie: 6, ability: 'CHA', pact: false, accent: 'CLOCKWORK_BRONZE', scores: { STR: 8, DEX: 14, CON: 14, INT: 10, WIS: 10, CHA: 16 }, saves: ['CON', 'CHA'] },
  { id: 'WIZARD', label: 'Mago (Incantatore)', cls: 'Mago', hitDie: 6, ability: 'INT', pact: false, accent: 'ARCANE_VIOLET', scores: { STR: 8, DEX: 14, CON: 14, INT: 16, WIS: 12, CHA: 10 }, saves: ['INT', 'WIS'] },
  { id: 'DRUID', label: 'Druido (Forma Selvatica)', cls: 'Druido', hitDie: 8, ability: 'WIS', pact: false, accent: 'EMERALD_DRUID', scores: { STR: 10, DEX: 14, CON: 14, INT: 10, WIS: 16, CHA: 10 }, saves: ['INT', 'WIS'] },
  { id: 'CLERIC', label: 'Chierico (Incantatore)', cls: 'Chierico', hitDie: 8, ability: 'WIS', pact: false, accent: 'GOLD_PALADIN', scores: { STR: 14, DEX: 10, CON: 14, INT: 10, WIS: 16, CHA: 10 }, saves: ['WIS', 'CHA'] },
  { id: 'FIGHTER', label: 'Guerriero (Marziale)', cls: 'Guerriero', hitDie: 10, ability: null, pact: false, accent: 'STEEL_MARTIAL', scores: { STR: 16, DEX: 14, CON: 15, INT: 10, WIS: 10, CHA: 10 }, saves: ['STR', 'CON'] },
  { id: 'ROGUE', label: 'Ladro (Esperto)', cls: 'Ladro', hitDie: 8, ability: null, pact: false, accent: 'STEEL_MARTIAL', scores: { STR: 10, DEX: 16, CON: 14, INT: 12, WIS: 12, CHA: 10 }, saves: ['DEX', 'INT'] },
  { id: 'CUSTOM', label: 'Personalizzato / Homebrew', cls: 'Avventuriero', hitDie: 8, ability: 'CHA', pact: false, accent: 'ARCANE_VIOLET', scores: { STR: 10, DEX: 10, CON: 10, INT: 10, WIS: 10, CHA: 10 }, saves: [] }
];

export function createCharacterFromTemplate({ name, species, templateId, ruleset = 'HYBRID_HOMEBREW', playerName = 'MastroPaolo' }) {
  const tpl = CHARACTER_TEMPLATES.find(t => t.id === templateId) || CHARACTER_TEMPLATES[0];
  const conMod = scoreToMod(tpl.scores.CON);
  const startHp = Math.max(4, tpl.hitDie + conMod);
  const spellcasting = tpl.ability ? {
    enabled: true,
    classLabel: tpl.cls,
    ability: tpl.ability,
    saveDcOverride: null,
    attackBonusOverride: null,
    pactMagic: tpl.pact ? { slotLevel: 1, maxSlots: 1, usedSlots: 0 } : null,
    standardSlots: tpl.pact ? [] : [{ level: 1, maxSlots: 2, usedSlots: 0 }],
    spells: []
  } : null;

  return {
    id: uid(),
    name: name.trim() || 'Nuovo Eroe',
    playerName,
    species: species.trim() || 'Umano',
    background: '',
    alignment: '',
    faith: '',
    size: 'Media',
    ruleset,
    accent: tpl.accent,
    classes: [{ className: tpl.cls, subclassName: '', level: 1, hitDie: tpl.hitDie }],
    experienceText: 'Traguardi',
    proficiencyBonusOverride: null,
    heroicInspiration: false,
    abilityScores: { ...tpl.scores },
    savingThrowProficiencies: [...tpl.saves],
    savingThrowNotes: '',
    skillProficiencies: {},
    customSkillBonuses: {},
    combat: {
      armorClass: 10 + scoreToMod(tpl.scores.DEX),
      armorClassNote: '',
      tempAcBonus: 0,
      tempAcLabel: '',
      initiativeOverride: null,
      initiativeMisc: 0,
      speedText: '9 m (30 ft.)',
      maxHp: startHp,
      tempMaxHpBonus: 0,
      currentHp: startHp,
      tempHp: 0,
      hitDiceSpent: 0,
      deathSaveSuccesses: 0,
      deathSaveFailures: 0,
      exhaustionLevel: 0,
      fiendishResilienceType: '',
      concentratingOn: null,
      conditions: [],
      defenses: [],
      senses: []
    },
    attacks: [],
    resources: [],
    spellcasting,
    features: [],
    proficiencies: { armor: '', weapons: '', tools: '', languages: 'Comune' },
    inventory: { cp: 0, sp: 0, ep: 0, gp: 15, pp: 0, items: [] },
    profile: { appearance: '', personalityTraits: '', ideals: '', bonds: '', flaws: '', allies: '', backstory: '', sessionNotes: '' },
    journalEntries: []
  };
}

export function compendiumSpellToEntry(sp, ch) {
  let computedSave = sp.saveOrAttack || '';
  if (computedSave.toLowerCase().includes('attacco')) {
    computedSave = formatSigned(spellAttackBonus(ch));
  } else if (['FOR', 'DES', 'COS', 'INT', 'SAG', 'CAR'].includes(computedSave.trim().toUpperCase())) {
    computedSave = `${computedSave.trim().toUpperCase()} ${spellSaveDc(ch)}`;
  }
  const descParts = [];
  if (sp.descriptionIt) descParts.push(sp.descriptionIt.trim());
  else if (sp.descriptionEn) descParts.push(sp.descriptionEn.trim());
  if (!sp.descriptionIt && sp.higherLevelEn) descParts.push(`Ai livelli superiori: ${sp.higherLevelEn.trim()}`);
  if (sp.material) descParts.push(`Materiali: ${sp.material}`);

  return {
    id: uid(),
    name: sp.name,
    level: sp.level || 0,
    source: `Compendio (${sp.source || 'SRD 5.1'})`,
    saveOrAttack: computedSave,
    castingTime: sp.castingTime || '1A',
    range: sp.range || 'Incantatore',
    components: sp.components || 'V, S',
    duration: sp.duration || 'Istantanea',
    concentration: !!sp.concentration,
    ritual: !!sp.ritual,
    prepared: true,
    alwaysPrepared: false,
    pageRef: '',
    notes: [sp.schoolIt, sp.damageTypeIt].filter(Boolean).join(' • '),
    description: descParts.join('\n\n'),
    damageFormula: sp.damageFormula || ''
  };
}

export function compendiumItemToInventory(item) {
  const catLabel = item.rarityIt ? `${item.categoryIt} • ${item.rarityIt}` : item.categoryIt;
  const bits = [`[${catLabel}]`];
  if (item.armorClassText) bits.push(item.armorClassText);
  if (item.damageFormula) bits.push(`Danni: ${item.damageFormula} ${item.damageTypeIt || ''}`.trim());
  if (item.propertiesIt) bits.push(`Proprietà: ${item.propertiesIt}`);
  if (item.costText) bits.push(`Valore: ${item.costText}`);
  if (item.requiresAttunement) bits.push('Richiede Sintonizzazione');
  let notes = bits.join('. ');
  if (item.description) notes += `\n${item.description.slice(0, 500)}`;
  return {
    id: uid(),
    name: item.name,
    quantity: 1,
    weightLb: Number(item.weightLb) || 0,
    equipped: item.kind === 'WEAPON' || item.kind === 'ARMOR',
    attuned: false,
    notes
  };
}

export function compendiumWeaponToAttack(item, ch) {
  const props = (item.propertiesIt || '').toLowerCase();
  const isRanged = props.includes('distanza');
  const isFinesse = props.includes('accurata');
  const strM = abilityModifier(ch, 'STR');
  const dexM = abilityModifier(ch, 'DEX');
  const mod = isRanged ? dexM : isFinesse ? Math.max(strM, dexM) : strM;
  const atk = mod + proficiencyBonus(ch);
  const modStr = mod !== 0 ? formatSigned(mod) : '';
  return {
    id: uid(),
    name: item.name,
    hitBonus: formatSigned(atk),
    damage: `${item.damageFormula || '1d4'}${modStr}`,
    damageType: item.damageTypeIt || 'Contundente',
    notes: item.propertiesIt || '',
    category: 'WEAPON'
  };
}
