package com.mastropaolo.grimoirednd.data

import com.mastropaolo.grimoirednd.model.*
import java.util.UUID

object SeedCharacters {

    fun defaultCharacters(): List<CharacterSheet> = listOf(
        createXamWarlock(),
        createCronoSorcerer()
    )

    fun createXamWarlock(): CharacterSheet = CharacterSheet(
        id = "xam-tiefling-warlock-10",
        name = "Xam",
        playerName = "MastroPaolo",
        species = "Tiefling",
        background = "Sage",
        alignment = "Chaotic Neutral",
        faith = "",
        size = "Medium",
        ruleset = RulesetEdition.HYBRID_HOMEBREW,
        accent = CharacterAccent.CRIMSON_FIEND,
        classes = listOf(
            CharacterClassEntry(
                id = "xam-class-warlock",
                className = "Warlock",
                subclassName = "The Fiend • Pact of the Tome",
                level = 10,
                hitDie = 8
            )
        ),
        experienceText = "Milestone",
        heroicInspiration = false,
        abilityScores = mapOf(
            Ability.STR to 8,
            Ability.DEX to 14,
            Ability.CON to 14,
            Ability.INT to 11,
            Ability.WIS to 10,
            Ability.CHA to 20
        ),
        savingThrowProficiencies = setOf(Ability.WIS, Ability.CHA),
        savingThrowNotes = "Advantage on CON saving throws to maintain concentration on a spell (Eldritch Mind).",
        skillProficiencies = mapOf(
            Skill.ARCANA to ProficiencyLevel.PROFICIENT,
            Skill.DECEPTION to ProficiencyLevel.PROFICIENT,
            Skill.HISTORY to ProficiencyLevel.PROFICIENT,
            Skill.INTIMIDATION to ProficiencyLevel.PROFICIENT
        ),
        combat = CombatStats(
            armorClass = 14,
            armorClassNote = "Studded Leather (12 + DES)",
            speedText = "30 ft. (Walking)",
            maxHp = 73,
            currentHp = 73,
            tempHp = 0,
            defenses = listOf(
                "Resistenza: Fuoco (Hellish Resistance)",
                "Fiendish Resilience: 1 tipo di danno a scelta dopo Riposo Breve/Lungo (ignorato da armi magiche/argento)"
            ),
            senses = listOf("Darkvision 60 ft.")
        ),
        attacks = listOf(
            AttackAction(
                id = "xam-atk-eb",
                name = "Eldritch Blast",
                hitBonus = "+9",
                damage = "1d10+5",
                damageType = "Force",
                notes = "Count: 2 raggi (3 al liv. 11), 120 ft., V/S • Agonizing Blast (+5), Repelling Blast (spinge 10 ft.)",
                category = AttackCategory.CANTRIP
            ),
            AttackAction(
                id = "xam-atk-dagger",
                name = "Dagger of Venom",
                hitBonus = "+7",
                damage = "1d4+3",
                damageType = "Piercing",
                notes = "+2d10 Poison (1 Charge/Alba), Simple, Finesse, Light, Thrown, Nick, Range (20/60)",
                category = AttackCategory.WEAPON
            ),
            AttackAction(
                id = "xam-atk-xbow",
                name = "Crossbow, Light",
                hitBonus = "+6",
                damage = "1d8+2",
                damageType = "Piercing",
                notes = "Simple, Ammunition, Loading, Range, Two-Handed, Slow, Range (80/320)",
                category = AttackCategory.WEAPON
            ),
            AttackAction(
                id = "xam-atk-unarmed",
                name = "Unarmed Strike",
                hitBonus = "+3",
                damage = "0",
                damageType = "Bludgeoning",
                notes = "Attacco senz'armi base",
                category = AttackCategory.WEAPON
            )
        ),
        resources = listOf(
            ClassResource(
                id = "xam-res-luck",
                name = "Dark One's Own Luck",
                current = 1,
                max = 1,
                recovery = RecoveryType.SHORT_REST,
                category = "The Fiend",
                description = "Aggiungi 1d10 a una prova di caratteristica o tiro salvezza dopo aver visto il tiro ma prima degli effetti."
            ),
            ClassResource(
                id = "xam-res-protectors",
                name = "Gift of the Protectors",
                current = 1,
                max = 1,
                recovery = RecoveryType.LONG_REST,
                category = "Eldritch Invocation",
                description = "Fino a 4 nomi sul Book of Shadows: quando una creatura scende a 0 PF senza morire sul colpo, resta a 1 PF."
            ),
            ClassResource(
                id = "xam-res-venom",
                name = "Dagger of Venom (Veleno)",
                current = 1,
                max = 1,
                recovery = RecoveryType.DAWN,
                category = "Oggetto Magico",
                description = "1 azione per rivestire la lama di veleno per 1 minuto: TS COS CD 15 o 2d10 danni da veleno e condizione Avvelenato per 1 minuto."
            ),
            ClassResource(
                id = "xam-res-fey-misty",
                name = "Fey Touched: Misty Step",
                current = 1,
                max = 1,
                recovery = RecoveryType.LONG_REST,
                category = "Talento",
                description = "1 Azione Bonus (1/RL gratuito): ti teletrasporti fino a 30 ft. in uno spazio libero che puoi vedere, avvolto da nebbia argentea."
            ),
            ClassResource(
                id = "xam-res-fey-whispers",
                name = "Fey Touched: Dissonant Whispers",
                current = 1,
                max = 1,
                recovery = RecoveryType.LONG_REST,
                category = "Talento",
                description = "1 Azione, 60 ft. (1/RL gratuito): TS SAG CD 17. Fallito: 3d6 danni Psichici e usa la Reazione per allontanarsi da te. Superato: metà danni."
            ),
            ClassResource(
                id = "xam-res-inf-rebuke",
                name = "Infernal Legacy: Hellish Rebuke (2°)",
                current = 1,
                max = 1,
                recovery = RecoveryType.LONG_REST,
                category = "Tiefling",
                description = "1 Reazione quando subisci danni entro 60 ft. (1/RL gratuito al 2° liv.): 3d10 danni da Fuoco, TS DES CD 17 (metà se superato)."
            ),
            ClassResource(
                id = "xam-res-inf-darkness",
                name = "Infernal Legacy: Darkness",
                current = 1,
                max = 1,
                recovery = RecoveryType.LONG_REST,
                category = "Tiefling",
                description = "1 Azione, 60 ft. (1/RL gratuito, Conc. 10 min): crea una sfera di oscurità magica di raggio 15 ft. che blocca anche la Scurovisione."
            )
        ),
        spellcasting = SpellcastingProfile(
            enabled = true,
            classLabel = "Warlock",
            ability = Ability.CHA,
            pactMagic = PactMagicSlots(slotLevel = 5, maxSlots = 2, usedSlots = 0),
            standardSlots = emptyList(),
            spells = listOf(
                // Cantrips
                SpellEntry(
                    "xam-sp-eb", "Eldritch Blast", 0, "Warlock", "+9", "1A", "120 ft.", "V, S", "Instantaneous", false, false, true, true, "PHB-2024 267",
                    notes = "2 raggi • 1d10+5 Force ciascuno + spinta 10 ft.",
                    description = "Lanci 2 raggi di energia (3 al liv. 11) sullo stesso bersaglio o su bersagli diversi entro 120 ft. Tiro per colpire separato (+9) per ciascun raggio: ogni colpo infligge 1d10+5 danni da Forza (Agonizing Blast) e puoi spingere il bersaglio fino a 10 ft. lontano da te (Repelling Blast).",
                    damageFormula = "1d10+5"
                ),
                SpellEntry(
                    "xam-sp-msliver", "Mind Sliver", 0, "Warlock", "INT 17", "1A", "60 ft.", "V", "Instantaneous", false, false, true, true, "TCoE 108",
                    notes = "2d6 Psichici + -1d4 al prossimo TS del bersaglio",
                    description = "Una creatura visibile entro 60 ft. fa un TS INT CD 17: se fallisce subisce 2d6 danni Psichici e deve sottrarre 1d4 dal prossimo tiro salvezza che effettua prima della fine del tuo prossimo turno.",
                    damageFormula = "2d6"
                ),
                SpellEntry(
                    "xam-sp-mhand", "Mage Hand", 0, "Warlock", "", "1A", "30 ft.", "V, S", "1 minute", false, false, true, true, "PHB-2024 293",
                    notes = "Mano spettrale (fino a 10 lb., 30 ft.)",
                    description = "Crei una mano spettrale fluttuante per 1 minuto entro 30 ft. Come azione puoi muoverla di 30 ft., manipolare oggetti, aprire porte non chiuse a chiave o versare fiale (max 10 lb.). Non può attaccare né attivare oggetti magici."
                ),
                SpellEntry(
                    "xam-sp-thaum", "Thaumaturgy", 0, "Infernal Legacy", "", "1A", "30 ft.", "V", "1 minute", false, false, true, true, "PHB 282",
                    notes = "Effetti scenici minori (voce x3, fiamme, porte, occhi)",
                    description = "Manifesti un piccolo prodigio per 1 minuto: voce triplicata, fiamme tremolanti/colorate, tremori del suolo, suono istantaneo, apertura/chiusura di porte o finestre non bloccate, o cambio aspetto degli occhi."
                ),
                SpellEntry(
                    "xam-sp-spare", "Spare the Dying", 0, "Pact Boon", "", "1A", "15 ft.", "V, S", "Instantaneous", false, false, true, true, "PHB-2024 318",
                    notes = "Stabilizza una creatura morente a 0 PF",
                    description = "Stabilizzi una creatura vivente a 0 PF entro gittata senza dover fare una prova di Medicina. Nessun effetto su non morti o costrutti."
                ),
                SpellEntry(
                    "xam-sp-guidance", "Guidance", 0, "Pact Boon", "", "1A", "Touch", "V, S", "Concentration, up to 1 minute", true, false, true, true, "PHB-2024 282",
                    notes = "+1d4 a una prova di caratteristica (Conc.)",
                    description = "Tocchi una creatura consenziente: una volta prima che l'incantesimo termini, può aggiungere 1d4 a una prova di caratteristica a scelta.",
                    damageFormula = "1d4"
                ),
                SpellEntry(
                    "xam-sp-toll", "Toll the Dead", 0, "Pact Boon", "WIS 17", "1A", "60 ft.", "V, S", "Instantaneous", false, false, true, true, "XGtE 169",
                    notes = "2d8 Necrotici (2d12 se il bersaglio è già ferito)",
                    description = "Suono lugubre di campana su una creatura entro 60 ft.: TS SAG CD 17 o subisce 2d8 danni Necrotici, oppure 2d12 danni Necrotici se al bersaglio manca almeno 1 PF.",
                    damageFormula = "2d12"
                ),
                // 1st Level
                SpellEntry(
                    "xam-sp-agathys", "Armor of Agathys", 1, "Warlock", "", "1A", "Self", "V, S, M", "1 hour", false, false, true, false, "PHB 215",
                    notes = "Con Pact 5°: +25 PF temp e 25 Freddo a chi ti colpisce",
                    description = "Ti avvolge una brina protettiva per 1 ora: ottieni 5 PF temporanei per livello di slot (25 PF temp con Pact Slot di 5°). Finché hai questi PF temp, chiunque ti colpisca in mischia subisce altrettanti danni da Freddo (25)."
                ),
                SpellEntry(
                    "xam-sp-dissonant", "Dissonant Whispers", 1, "Fey Touched", "WIS 17", "1A", "60 ft.", "V", "Instantaneous", false, false, true, true, "PHB-2024 264",
                    notes = "3d6 Psichici (7d6 Pact 5°) + fuga con Reazione • 1/RL gratis",
                    description = "Sussurri una melodia discordante a una creatura entro 60 ft. (TS SAG CD 17). Fallito: 3d6 danni Psichici (o +1d6 per ogni livello sopra il 1°: 7d6 con Pact 5°) e deve usare subito la sua Reazione per allontanarsi da te alla massima velocità (può provocare attacchi d'opportunità!). Superato: metà danni e non fugge.",
                    damageFormula = "3d6"
                ),
                SpellEntry(
                    "xam-sp-familiar", "Find Familiar", 1, "Eldritch Invocations", "", "1h + 10m", "10 ft.", "V, S, M", "Instantaneous", false, true, true, true, "PHB-2024 272",
                    notes = "Evoca un famiglio fedele (Rituale)",
                    description = "Evochi uno spirito in forma di animale (gufo, corvo, gatto, pipistrello, ecc.) entro 10 ft. Agisce in modo indipendente, puoi comunicare telepaticamente entro 100 ft., vedere attraverso i suoi occhi e lanciare incantesimi a contatto tramite lui (usando la sua reazione)."
                ),
                SpellEntry(
                    "xam-sp-detmagic", "Detect Magic", 1, "Eldritch Invocations", "", "1A + 10m", "Self / 30 ft. Sphere", "V, S", "Concentration, up to 10 minutes", true, true, true, true, "PHB-2024 262",
                    notes = "Percepisci aure magiche e scuole entro 30 ft. (Rituale)",
                    description = "Per 10 minuti percepisci la presenza della magia entro 30 ft. Con 1 azione puoi vedere una debole aura attorno a qualsiasi creatura o oggetto magico visibile e conoscerne la scuola di magia."
                ),
                SpellEntry(
                    "xam-sp-detpoison", "Detect Poison and Disease", 1, "Eldritch Invocations", "", "1A + 10m", "Self / 30 ft. Sphere", "V, S, M", "Concentration, up to 10 minutes", true, true, true, true, "PHB 231",
                    notes = "Individua veleni, creature velenose e malattie entro 30 ft.",
                    description = "Per 10 minuti percepisci la presenza, posizione e natura di veleni, creature velenose e malattie entro 30 ft. da te."
                ),
                SpellEntry(
                    "xam-sp-alarm", "Alarm", 1, "Eldritch Invocations", "", "11m", "30 ft.", "V, S, M", "8 hours", false, true, true, true, "PHB 211",
                    notes = "Allarme mentale o sonoro su un cubo di 20 ft. per 8 ore",
                    description = "Proteggi una porta, finestra o area di max 20 ft. di lato per 8 ore. Quando una creatura non autorizzata entra nell'area, scatta un avviso mentale (entro 1 miglio, ti sveglia) o un campanello udibile entro 60 ft."
                ),
                SpellEntry(
                    "xam-sp-complang", "Comprehend Languages", 1, "Eldritch Invocations", "", "1A + 10m", "Self", "V, S, M", "1 hour", false, true, true, true, "PHB 224",
                    notes = "Comprendi qualsiasi lingua parlata o scritta per 1 ora",
                    description = "Per 1 ora comprendi il significato letterale di qualsiasi lingua parlata che ascolti e di qualsiasi testo scritto che tocchi (1 minuto per pagina). Non decifra codici segreti o glifi magici."
                ),
                // 2nd Level
                SpellEntry(
                    "xam-sp-misty", "Misty Step", 2, "Fey Touched", "", "1BA", "Self", "V", "Instantaneous", false, false, true, true, "PHB 260",
                    notes = "Teletrasporto 30 ft. (Azione Bonus) • 1/RL gratis",
                    description = "Avvolto per un istante da una nebbia argentea, ti teletrasporti come Azione Bonus fino a 30 ft. in uno spazio libero che puoi vedere. Non provoca attacchi di opportunità."
                ),
                SpellEntry(
                    "xam-sp-rebuke", "Hellish Rebuke", 2, "Infernal Legacy", "DEX 17", "1R", "60 ft.", "V, S", "Instantaneous", false, false, true, true, "PHB 250",
                    notes = "3d10 Fuoco (TS DES 17, metà) • 1/RL gratis al 2° liv.",
                    description = "Reazione quando vieni danneggiato da una creatura entro 60 ft. che puoi vedere: la avvolgi di fiamme infernali. TS DES CD 17: subisce 3d10 danni da Fuoco (2° liv. da Infernal Legacy; 6d10 se lanciato con Pact Slot di 5°), o metà se supera il TS.",
                    damageFormula = "3d10"
                ),
                SpellEntry(
                    "xam-sp-darkness", "Darkness", 2, "Infernal Legacy", "", "1A", "60 ft. / 15 ft. Sphere", "V, M", "Concentration, up to 10 minutes", true, false, true, true, "PHB 230",
                    notes = "Sfera 15 ft. di oscurità magica (blocca Scurovisione) • 1/RL",
                    description = "Crea una sfera di oscurità magica di raggio 15 ft. per 10 minuti. Le creature con Scurovisione normale non possono vederci attraverso e la luce non magica non può illuminarla. Dissolve incantesimi di luce di 2° livello o inferiore."
                ),
                // 3rd Level
                SpellEntry(
                    "xam-sp-dispel", "Dispel Magic", 3, "Warlock", "", "1A", "120 ft.", "V, S", "Instantaneous", false, false, true, false, "PHB-2024 265",
                    notes = "Termina incantesimi <= 5° liv. automaticamente (con Pact 5°)",
                    description = "Scegli una creatura, oggetto o effetto magico entro 120 ft.: qualsiasi incantesimo di livello pari o inferiore allo slot usato (5° con Pact Slot!) termina immediatamente. Per livelli superiori, prova di CAR CD 10 + livello incantesimo."
                ),
                SpellEntry(
                    "xam-sp-counter", "Counterspell", 3, "Warlock", "CON 17", "1R", "60 ft.", "S", "Instantaneous", false, false, true, false, "PHB-2024 258",
                    notes = "Reazione: interrompe un incantesimo entro 60 ft.",
                    description = "Reazione quando vedi una creatura entro 60 ft. lanciare un incantesimo. Regole 2024: TS COS CD 17 o l'incantesimo fallisce senza spendere lo slot del nemico. Regole 2014: annulla automaticamente incantesimi <= 5° (con Pact 5°), altrimenti prova CAR CD 10 + liv."
                ),
                SpellEntry(
                    "xam-sp-fly", "Fly", 3, "Warlock", "", "1A", "Touch", "V, S, M", "Concentration, up to 10 minutes", true, false, true, false, "PHB 243",
                    notes = "Velocità di volo 60 ft. (3 bersagli con Pact 5°!)",
                    description = "Tocchi una creatura consenziente che ottiene velocità di volo 60 ft. per 10 minuti. Con il tuo Pact Slot di 5° livello puoi bersagliare fino a 3 creature contemporaneamente!"
                ),
                SpellEntry(
                    "xam-sp-fireball", "Fireball", 3, "Warlock", "DEX 17", "1A", "150 ft. / 20 ft. Sphere", "V, S, M", "Instantaneous", false, false, true, false, "PHB 241",
                    notes = "10d6 Fuoco con Pact 5° (8d6 base), sfera 20 ft., TS DES 17",
                    description = "Esplosione di fuoco in una sfera di raggio 20 ft. entro 150 ft. Ogni creatura nell'area fa un TS DES CD 17: subisce 10d6 danni da Fuoco lanciata con il tuo Pact Slot di 5° livello (8d6 al 3° livello), oppure metà danni se supera il TS.",
                    damageFormula = "10d6"
                ),
                SpellEntry(
                    "xam-sp-wbreath", "Water Breathing", 3, "Eldritch Invocations", "", "1A + 10m", "30 ft.", "V, S, M", "24 hours", false, true, true, true, "PHB-2024 340",
                    notes = "Fino a 10 creature respirano sott'acqua per 24 ore (Rituale)",
                    description = "Fino a 10 creature consenzienti entro 30 ft. possono respirare sott'acqua per 24 ore, mantenendo anche la normale respirazione in aria."
                ),
                SpellEntry(
                    "xam-sp-wwalk", "Water Walk", 3, "Eldritch Invocations", "", "1A + 10m", "30 ft.", "V, S, M", "1 hour", false, true, true, true, "PHB 287",
                    notes = "Fino a 10 creature camminano sui liquidi per 1 ora (Rituale)",
                    description = "Fino a 10 creature consenzienti entro 30 ft. possono camminare su acqua, fango, neve, sabbie mobili o lava (la lava infligge comunque danno da calore) per 1 ora."
                ),
                SpellEntry(
                    "xam-sp-steed", "Phantom Steed", 3, "Eldritch Invocations", "", "11m", "30 ft.", "V, S", "1 hour", false, true, true, true, "PHB",
                    notes = "Destriero quasi reale con velocità 100 ft. (Rituale)",
                    description = "Evochi una cavalcatura quasi reale di taglia Grande per 1 ora con velocità di 100 ft. (10 miglia/ora, 13 al galoppo). Scompare se subisce qualsiasi danno (impiega 1 minuto a svanire per farti scendere sicuro)."
                ),
                // 4th Level
                SpellEntry(
                    "xam-sp-dimdoor", "Dimension Door", 4, "Warlock", "", "1A", "500 ft.", "V", "Instantaneous", false, false, true, false, "PHB 233",
                    notes = "Teletrasporto fino a 500 ft. (+1 alleato consenziente)",
                    description = "Ti teletrasporti istantaneamente in qualsiasi punto entro 500 ft. (che vedi, immagini o descrivi a distanza/direzione). Puoi portare con te 1 creatura consenziente adiacente di taglia pari o inferiore alla tua."
                ),
                SpellEntry(
                    "xam-sp-banish", "Banishment", 4, "Warlock", "CHA 17", "1A", "60 ft.", "V, S, M", "Concentration, up to 1 minute", true, false, true, false, "PHB 217",
                    notes = "Esilia fino a 2 creature (con Pact 5°) • TS CAR 17 (Conc.)",
                    description = "Con il tuo Pact Slot di 5° livello scegli fino a 2 creature entro 60 ft. (TS CAR CD 17). Se falliscono vengono esiliate per 1 minuto: in un semipiano innocuo (incapacitate) se native del piano, oppure sul loro piano d'origine (permanentemente se mantieni concentrazione per l'intero minuto!)."
                ),
                // 5th Level
                SpellEntry(
                    "xam-sp-holdm", "Hold Monster", 5, "Warlock", "WIS 17", "1A", "90 ft.", "V, S, M", "Concentration, up to 1 minute", true, false, true, false, "PHB 251",
                    notes = "Paralizza qualsiasi creatura (non non-morti) • TS SAG 17",
                    description = "Scegli una creatura entro 90 ft. (non ha effetto sui non morti): TS SAG CD 17 o è Paralizzata per 1 minuto (gli attacchi entro 5 ft. sono critici automatici!). Ripete il TS alla fine di ogni suo turno."
                ),
                SpellEntry(
                    "xam-sp-danse", "Danse Macabre", 5, "Warlock", "", "1A", "60 ft.", "V, S", "Concentration, up to 1 hour", true, false, true, false, "XGtE 153",
                    notes = "Anima fino a 5 cadaveri (Zombi/Scheletri) con +5 colpire e danni",
                    description = "Animi fino a 5 cadaveri Piccoli o Medi entro 60 ft. come scheletri o zombi per 1 ora. Ottengono un bonus ai tiri per colpire e ai danni pari al tuo modificatore CAR (+5). Li comandi tutti con 1 Azione Bonus."
                ),
                SpellEntry(
                    "xam-sp-synaptic", "Synaptic Static", 5, "Warlock", "INT 17", "1A", "120 ft. / 20 ft. Sphere", "V, S", "Instantaneous", false, false, true, false, "XGtE 167",
                    notes = "8d6 Psichici, sfera 20 ft. (TS INT 17) + -1d6 colpire/prove (NO conc.!)",
                    description = "Esplosione psichica in una sfera di 20 ft. entro 120 ft. Ogni creatura con INT >= 3 fa TS INT CD 17: subisce 8d6 danni Psichici (metà se superato). Chi fallisce sottrae 1d6 da tutti i tiri per colpire, prove di caratteristica e TS COS per Concentrazione per 1 minuto (senza concentrazione! Ripete il TS a fine turno).",
                    damageFormula = "8d6"
                )
            )
        ),
        features = listOf(
            FeatureTrait("xam-f-patron", "Otherworldly Patron: The Fiend", FeatureCategory.SUBCLASS, "PHB 107", "", "Hai stretto un patto con un'entità immonda (Expanded Spell List inclusa)."),
            FeatureTrait("xam-f-blessing", "Dark One's Blessing", FeatureCategory.SUBCLASS, "PHB 109", "Speciale", "Quando riduci una creatura ostile a 0 PF, ottieni 15 PF temporanei (Mod CAR + Livello Warlock)."),
            FeatureTrait("xam-f-luck", "Dark One's Own Luck", FeatureCategory.SUBCLASS, "PHB 109", "1 / Riposo Breve", "Una volta per riposo breve, quando effettui una prova di caratteristica o un tiro salvezza, puoi aggiungere 1d10 al tiro dopo aver visto il risultato ma prima degli effetti."),
            FeatureTrait("xam-f-resilience", "Fiendish Resilience", FeatureCategory.SUBCLASS, "PHB 109", "Speciale", "Puoi scegliere un tipo di danno a cui ottenere resistenza al termine di un riposo breve o lungo. I danni da armi magiche o d'argento ignorano questa resistenza."),
            FeatureTrait("xam-f-tome", "Pact Boon: Pact of the Tome", FeatureCategory.CLASS, "PHB 107", "", "Il tuo patrono ti dona un grimorio (Book of Shadows) con 3 trucchetti aggiuntivi da qualsiasi classe. Se perso, rito di 1 ora per sostituirlo."),
            FeatureTrait("xam-f-inv-ag", "Agonizing Blast", FeatureCategory.INVOCATION_METAMAGIC, "PHB 110", "Passiva", "Quando lanci Eldritch Blast, aggiungi +5 (modificatore CAR) ai danni di ogni raggio andato a segno."),
            FeatureTrait("xam-f-inv-rep", "Repelling Blast", FeatureCategory.INVOCATION_METAMAGIC, "PHB 110", "Passiva", "Quando colpisci una creatura con Eldritch Blast, puoi spingerla fino a 10 ft. in linea retta lontano da te."),
            FeatureTrait("xam-f-inv-book", "Book of Ancient Secrets", FeatureCategory.INVOCATION_METAMAGIC, "PHB 110", "Rituale", "Puoi trascrivere e lanciare come rituali incantesimi rituali da qualsiasi lista di classe nel tuo Book of Shadows."),
            FeatureTrait("xam-f-inv-mind", "Eldritch Mind", FeatureCategory.INVOCATION_METAMAGIC, "TCoE 71", "Passiva", "Hai vantaggio ai tiri salvezza su Costituzione effettuati per mantenere la concentrazione su un incantesimo."),
            FeatureTrait("xam-f-inv-gift", "Gift of the Protectors", FeatureCategory.INVOCATION_METAMAGIC, "TCoE 71", "1 / Riposo Lungo", "Una pagina del Book of Shadows contiene fino a 4 nomi. Quando una creatura il cui nome è sulla pagina scende a 0 PF senza morire sul colpo, resta invece a 1 PF (1 volta per RL)."),
            FeatureTrait("xam-f-tiefling", "Tratti Tiefling (Darkvision, Hellish Resistance, Infernal Legacy)", FeatureCategory.SPECIES, "BR 43", "", "Scurovisione 60 ft., Resistenza ai danni da Fuoco, Thaumaturgy, Hellish Rebuke (2° liv.) 1/RL, Darkness 1/RL (CAR)."),
            FeatureTrait("xam-f-fey", "Fey Touched (Charisma)", FeatureCategory.FEAT, "TCoE 79", "1 / Riposo Lungo", "CAR +1 (fino a 20). Impari Misty Step e Dissonant Whispers: puoi lanciarli 1 volta ciascuno per riposo lungo senza spendere slot, oppure usando i tuoi slot.")
        ),
        proficiencies = ProficienciesBlock(
            armor = "Light Armor",
            weapons = "Simple Weapons",
            tools = "",
            languages = "Abyssal, Celestial, Common, Infernal"
        ),
        inventory = InventoryBlock(
            cp = 10, sp = 8, ep = 0, gp = 951, pp = 0,
            items = listOf(
                InventoryItem("xam-i-1", "Dagger of Venom", 1, 1.0, equipped = true, notes = "+1 magico, 1 carica veleno 2d10"),
                InventoryItem("xam-i-2", "Studded Leather", 1, 13.0, equipped = true, notes = "CA 12 + DES"),
                InventoryItem("xam-i-3", "Dagger", 1, 1.0),
                InventoryItem("xam-i-4", "Quarterstaff", 1, 4.0),
                InventoryItem("xam-i-5", "Crossbow, Light", 1, 5.0, equipped = true),
                InventoryItem("xam-i-6", "Shortsword", 1, 2.0),
                InventoryItem("xam-i-7", "Crossbow Bolts", 20, 0.075),
                InventoryItem("xam-i-8", "Backpack", 1, 5.0),
                InventoryItem("xam-i-9", "Arcane Focus", 1, 0.0, equipped = true),
                InventoryItem("xam-i-10", "Bedroll", 1, 7.0),
                InventoryItem("xam-i-11", "Mess Kit", 1, 1.0),
                InventoryItem("xam-i-12", "Rations (1 day)", 20, 2.0),
                InventoryItem("xam-i-13", "Rope, Hempen (50 feet)", 1, 10.0),
                InventoryItem("xam-i-14", "Tinderbox", 1, 1.0),
                InventoryItem("xam-i-15", "Torch", 10, 1.0),
                InventoryItem("xam-i-16", "Waterskin", 1, 5.0),
                InventoryItem("xam-i-17", "Book (Book of Shadows)", 1, 5.0, equipped = true),
                InventoryItem("xam-i-18", "Dice", 1, 0.0)
            )
        ),
        profile = CharacterProfileNotes(
            sessionNotes = "Ricorda: Dark One's Blessing = +15 PF temp quando abbatti un nemico. Pact Slot = 2 slot di 5° livello recuperabili con Riposo Breve."
        )
    )

    fun createCronoSorcerer(): CharacterSheet = CharacterSheet(
        id = "crono-lancetti-sorcerer-10",
        name = "Crono Lancetti",
        playerName = "MastroPaolo",
        species = "Custom Lineage",
        background = "Guild Artisan / Guild Merchant",
        alignment = "Lawful Neutral",
        faith = "Primus",
        size = "Medium",
        ruleset = RulesetEdition.HYBRID_HOMEBREW,
        accent = CharacterAccent.CLOCKWORK_BRONZE,
        classes = listOf(
            CharacterClassEntry(
                id = "crono-class-sorcerer",
                className = "Sorcerer",
                subclassName = "Clockwork Soul",
                level = 10,
                hitDie = 6
            )
        ),
        experienceText = "Milestone",
        heroicInspiration = false,
        abilityScores = mapOf(
            Ability.STR to 8,
            Ability.DEX to 14,
            Ability.CON to 14,
            Ability.INT to 10,
            Ability.WIS to 10,
            Ability.CHA to 20
        ),
        savingThrowProficiencies = setOf(Ability.CON, Ability.CHA),
        savingThrowNotes = "",
        skillProficiencies = mapOf(
            Skill.ARCANA to ProficiencyLevel.PROFICIENT,
            Skill.DECEPTION to ProficiencyLevel.PROFICIENT,
            Skill.INSIGHT to ProficiencyLevel.PROFICIENT,
            Skill.PERSUASION to ProficiencyLevel.PROFICIENT
        ),
        combat = CombatStats(
            armorClass = 12,
            armorClassNote = "Base 10 + DES (+2) • Con Mage Armor: CA 15",
            speedText = "30 ft. (Walking)",
            maxHp = 62,
            currentHp = 62,
            tempHp = 0,
            defenses = listOf("Bastion of Law (scudo fino a 5d8 spendendo Punti Stregoneria)"),
            senses = listOf("Darkvision 60 ft.")
        ),
        attacks = listOf(
            AttackAction(
                id = "crono-atk-chill",
                name = "Chill Touch",
                hitBonus = "+9",
                damage = "2d8",
                damageType = "Necrotic",
                notes = "120 ft., D: 1Rnd, V/S • Il bersaglio non può recuperare PF fino all'inizio del tuo prossimo turno",
                category = AttackCategory.CANTRIP
            ),
            AttackAction(
                id = "crono-atk-ray",
                name = "Ray of Frost",
                hitBonus = "+9",
                damage = "2d8",
                damageType = "Cold",
                notes = "60 ft., V/S • Riduce la velocità del bersaglio di 10 ft. fino all'inizio del tuo prossimo turno",
                category = AttackCategory.CANTRIP
            ),
            AttackAction(
                id = "crono-atk-dagger",
                name = "Dagger",
                hitBonus = "+6",
                damage = "1d4+2",
                damageType = "Piercing",
                notes = "Simple, Finesse, Light, Thrown, Nick, Range (20/60) — Ne hai 2",
                category = AttackCategory.WEAPON
            ),
            AttackAction(
                id = "crono-atk-unarmed",
                name = "Unarmed Strike",
                hitBonus = "+3",
                damage = "0",
                damageType = "Bludgeoning",
                notes = "Attacco senz'armi base",
                category = AttackCategory.WEAPON
            )
        ),
        resources = listOf(
            ClassResource(
                id = "crono-res-sp",
                name = "Punti Stregoneria (Font of Magic)",
                current = 10,
                max = 10,
                recovery = RecoveryType.LONG_REST,
                category = "Sorcerer",
                description = "Usati per Metamagia, Bastion of Law (1-5 SP) o convertire/creare slot incantesimo (1 Azione Bonus)."
            ),
            ClassResource(
                id = "crono-res-sp-adept",
                name = "Punti Stregoneria (Metamagic Adept)",
                current = 2,
                max = 2,
                recovery = RecoveryType.LONG_REST,
                category = "Talento",
                description = "2 Punti Stregoneria extra utilizzabili esclusivamente per la Metamagia."
            ),
            ClassResource(
                id = "crono-res-balance",
                name = "Restore Balance",
                current = 4,
                max = 4,
                recovery = RecoveryType.LONG_REST,
                category = "Clockwork Soul",
                description = "1 Reazione (60 ft.): annulli vantaggio o svantaggio su un tiro di d20 di una creatura che vedi."
            ),
            ClassResource(
                id = "crono-res-bastion",
                name = "Bastion of Law (d8 Ward attivi)",
                current = 0,
                max = 5,
                recovery = RecoveryType.LONG_REST,
                category = "Clockwork Soul",
                description = "1 Azione: spendi 1-5 SP per creare uno scudo di altrettanti d8 su di te o un alleato entro 30 ft. Quando subisce danni, tira i d8 per ridurli.",
                resetToZeroOnRest = true
            ),
            ClassResource(
                id = "crono-res-fey-misty",
                name = "Fey Touched: Misty Step",
                current = 1,
                max = 1,
                recovery = RecoveryType.LONG_REST,
                category = "Talento",
                description = "1 Azione Bonus (1/RL gratuito): ti teletrasporti fino a 30 ft. in uno spazio libero che puoi vedere senza provocare attacchi d'opportunità."
            ),
            ClassResource(
                id = "crono-res-fey-cmd",
                name = "Fey Touched: Command",
                current = 1,
                max = 1,
                recovery = RecoveryType.LONG_REST,
                category = "Talento",
                description = "1 Azione, 60 ft. (1/RL gratuito): TS SAG CD 17 o la creatura obbedisce a un comando di 1 parola nel suo prossimo turno (es. Fuggi, Cadi, Molla, Avvicinati, Fermo)."
            )
        ),
        spellcasting = SpellcastingProfile(
            enabled = true,
            classLabel = "Sorcerer",
            ability = Ability.CHA,
            pactMagic = null,
            standardSlots = listOf(
                SpellSlotLevel(1, 4, 0),
                SpellSlotLevel(2, 3, 0),
                SpellSlotLevel(3, 3, 0),
                SpellSlotLevel(4, 3, 0),
                SpellSlotLevel(5, 2, 0)
            ),
            spells = listOf(
                // Cantrips
                SpellEntry(
                    "cr-sp-chill", "Chill Touch", 0, "Sorcerer", "+9", "1A", "120 ft.", "V, S", "1 round", false, false, true, true, "PHB 221",
                    notes = "2d8 Necrotici + impedisce di curarsi per 1 round",
                    description = "Attacco con incantesimo a distanza (+9): infligge 2d8 danni Necrotici e il bersaglio non può recuperare PF fino all'inizio del tuo prossimo turno. Se è un non morto, ha anche svantaggio ai tiri per colpire contro di te.",
                    damageFormula = "2d8"
                ),
                SpellEntry(
                    "cr-sp-poison", "Poison Spray", 0, "Sorcerer", "CON 17", "1A", "10 ft.", "V, S", "Instantaneous", false, false, true, true, "PHB 266",
                    notes = "2d12 Veleno (TS COS 17, gittata 10 ft.)",
                    description = "Sbuffo di gas tossico su una creatura entro 10 ft.: TS COS CD 17 o subisce 2d12 danni da Veleno.",
                    damageFormula = "2d12"
                ),
                SpellEntry(
                    "cr-sp-light", "Light", 0, "Sorcerer", "DEX 17", "1A", "Touch / 20 ft. Sphere", "V, M", "1 hour", false, false, true, true, "PHB 255",
                    notes = "Illumina un oggetto (luce intensa 20 ft. + fioca 20 ft.)",
                    description = "Tocchi un oggetto (max 10 ft.): emette luce intensa in un raggio di 20 ft. e fioca per altri 20 ft. per 1 ora. Se impugnato da una creatura ostile, può evitarlo con TS DES CD 17."
                ),
                SpellEntry(
                    "cr-sp-mhand", "Mage Hand", 0, "Sorcerer", "", "1A", "30 ft.", "V, S", "1 minute", false, false, true, true, "PHB 256",
                    notes = "Mano spettrale (fino a 10 lb., 30 ft.)",
                    description = "Crei una mano spettrale fluttuante per 1 minuto entro 30 ft. Può manipolare oggetti fino a 10 lb., aprire porte non chiuse a chiave o recuperare oggetti a distanza."
                ),
                SpellEntry(
                    "cr-sp-ray", "Ray of Frost", 0, "Sorcerer", "+9", "1A", "60 ft.", "V, S", "Instantaneous", false, false, true, true, "PHB 271",
                    notes = "2d8 Freddo + riduce velocità di 10 ft.",
                    description = "Attacco con incantesimo a distanza (+9): infligge 2d8 danni da Freddo e riduce la velocità del bersaglio di 10 ft. fino all'inizio del tuo prossimo turno.",
                    damageFormula = "2d8"
                ),
                SpellEntry(
                    "cr-sp-prest", "Prestidigitation", 0, "Sorcerer", "", "1A", "10 ft.", "V, S", "1 hour", false, false, true, true, "PHB 267",
                    notes = "Piccoli trucchi arcani (pulire, scaldare, scintille, simboli)",
                    description = "Effetto magico minore entro 10 ft.: scintille/suoni/odori, accendere o spegnere una candela/torcia, pulire o sporcare un oggetto, raffreddare/scaldare/insaporire cibo, creare un piccolo marchio o ninnolo illusorio."
                ),
                // 1st Level
                SpellEntry(
                    "cr-sp-shield", "Shield", 1, "Sorcerer", "", "1R", "Self", "V, S", "1 round", false, false, true, false, "PHB 275",
                    notes = "Reazione: +5 CA (fino al tuo turno) e blocca Dardo Incantato",
                    description = "Reazione quando vieni colpito da un attacco o bersagliato da Magic Missile: ottieni +5 alla CA (anche contro l'attacco scatenante!) e immunità a Magic Missile fino all'inizio del tuo prossimo turno."
                ),
                SpellEntry(
                    "cr-sp-magearmor", "Mage Armor", 1, "Sorcerer", "", "1A", "Touch", "V, S, M", "8 hours", false, false, true, false, "PHB 256",
                    notes = "CA base diventa 13 + DES (per Crono: CA 15) per 8 ore",
                    description = "Tocchi una creatura consenziente senza armatura: la sua CA base diventa 13 + modificatore DES per 8 ore (senza concentrazione). Su Crono porta la CA da 12 a 15."
                ),
                SpellEntry(
                    "cr-sp-command", "Command", 1, "Fey Touched", "WIS 17", "1A", "60 ft.", "V", "1 round", false, false, true, true, "PHB 223",
                    notes = "Ordine di 1 parola (TS SAG 17) • 1/RL gratis",
                    description = "Pronunci un comando di una parola a una creatura entro 60 ft. (TS SAG CD 17): se fallisce, nel suo prossimo turno deve eseguire l'ordine (es. Avvicinati, Molla, Fuggi, Cadi prono, Fermo). +1 bersaglio per ogni livello di slot sopra il 1°."
                ),
                SpellEntry(
                    "cr-sp-alarm", "Alarm", 1, "Clockwork Magic", "", "1m", "30 ft.", "V, S, M", "8 hours", false, true, true, true, "PHB 211",
                    notes = "Always Prepared • Allarme su area 20 ft. per 8 ore",
                    description = "Proteggi una porta o area di 20 ft. di lato per 8 ore con un allarme mentale (entro 1 miglio) o sonoro (entro 60 ft.) quando entra una creatura non autorizzata."
                ),
                SpellEntry(
                    "cr-sp-protgood", "Protection from Evil and Good", 1, "Clockwork Magic", "", "1A", "Touch", "V, S, M", "Concentration, up to 10 minutes", true, false, true, true, "PHB 270",
                    notes = "Always Prepared • Svantaggio attacchi e immunità a charm/paura/possessione",
                    description = "Protegge una creatura consenziente per 10 min contro Aberrazioni, Celestiali, Elementali, Folletti, Immondi e Non Morti: hanno svantaggio ai tiri per colpire contro di lei e non possono affascinarla, spaventarla o possederla."
                ),
                // 2nd Level
                SpellEntry(
                    "cr-sp-web", "Web", 2, "Sorcerer", "DEX 17", "1A", "60 ft. / 20 ft. Cube", "V, S, M", "Concentration, up to 1 hour", true, false, true, false, "PHB 287",
                    notes = "Cubo 20 ft. terreno difficile + Trattenuto (TS DES 17)",
                    description = "Riempie un cubo di 20 ft. di ragnatele appiccicose (terreno difficile, leggermente oscurato). Chi inizia il turno dentro o ci entra fa TS DES CD 17 o è Trattenuto (per liberarsi: Azione + prova FOR CD 17). Se bruciate: 2d4 Fuoco.",
                    damageFormula = "2d4"
                ),
                SpellEntry(
                    "cr-sp-aganazzar", "Aganazzar's Scorcher", 2, "Sorcerer", "DEX 17", "1A", "30 ft. / 30 ft. Line", "V, S, M", "Instantaneous", false, false, true, false, "EE 150",
                    notes = "3d8 Fuoco (+1d8/liv.) in linea 30×5 ft., TS DES 17",
                    description = "Linea di fiamme lunga 30 ft. e larga 5 ft. che parte da te: ogni creatura nella linea fa TS DES CD 17, subendo 3d8 danni da Fuoco (+1d8 per ogni slot sopra il 2°) o metà danni se supera il TS.",
                    damageFormula = "3d8"
                ),
                SpellEntry(
                    "cr-sp-misty", "Misty Step", 2, "Fey Touched", "", "1BA", "Self", "V", "Instantaneous", false, false, true, true, "PHB 260",
                    notes = "Teletrasporto 30 ft. (Azione Bonus) • 1/RL gratis",
                    description = "Avvolto per un istante da una nebbia argentea, ti teletrasporti come Azione Bonus fino a 30 ft. in uno spazio libero che puoi vedere. Non provoca attacchi di opportunità."
                ),
                SpellEntry(
                    "cr-sp-aid", "Aid", 2, "Clockwork Magic", "", "1A", "30 ft.", "V, S, M", "8 hours", false, false, true, true, "PHB 211",
                    notes = "Always Prepared • +5 PF max e attuali a 3 alleati (+5/liv.) per 8h",
                    description = "Fino a 3 creature entro 30 ft. aumentano sia i PF massimi sia i PF attuali di 5 per 8 ore (senza concentrazione! +5 extra per ogni livello di slot sopra il 2°: +20 PF al 5° livello!)."
                ),
                SpellEntry(
                    "cr-sp-lesserrest", "Lesser Restoration", 2, "Clockwork Magic", "", "1A", "Touch", "V, S", "Instantaneous", false, false, true, true, "PHB 255",
                    notes = "Always Prepared • Cura 1 malattia o Accecato/Assordato/Paralizzato/Avvelenato",
                    description = "Tocchi una creatura per porre fine immediatamente a una malattia o a una condizione tra Accecato, Assordato, Paralizzato o Avvelenato."
                ),
                // 3rd Level
                SpellEntry(
                    "cr-sp-counter", "Counterspell", 3, "Sorcerer", "", "1R", "60 ft.", "S", "Instantaneous", false, false, true, false, "PHB 228",
                    notes = "Reazione: annulla un incantesimo entro 60 ft. (auto se <= slot)",
                    description = "Reazione quando vedi una creatura entro 60 ft. lanciare un incantesimo: lo interrompe automaticamente se è di livello <= allo slot usato, altrimenti fai una prova di CAR CD 10 + livello incantesimo (ottimo con Subtle Spell!)."
                ),
                SpellEntry(
                    "cr-sp-hypnotic", "Hypnotic Pattern", 3, "Sorcerer", "WIS 17", "1A", "120 ft. / 30 ft. Cube", "S, M", "Concentration, up to 1 minute", true, false, true, false, "PHB 252",
                    notes = "Cubo 30 ft.: Affascinato + Incapacitato + Vel. 0 (TS SAG 17)",
                    description = "Crea un motivo luminoso in un cubo di 30 ft. entro 120 ft. Chi lo vede fa TS SAG CD 17 o è Affascinato, Incapacitato e con velocità 0 per 1 minuto finché non subisce danni o qualcuno usa 1 azione per scuoterlo. Ottimo con Careful Spell!"
                ),
                SpellEntry(
                    "cr-sp-haste", "Haste", 3, "Sorcerer", "", "1A", "30 ft.", "V, S, M", "Concentration, up to 1 minute", true, false, true, false, "PHB 250",
                    notes = "Vel. x2, +2 CA, Vant. TS DES, +1 Azione (Twinned su 2 alleati!)",
                    description = "Per 1 minuto il bersaglio raddoppia la velocità, ottiene +2 CA, vantaggio ai TS DES e 1 azione extra a turno (1 attacco singolo, Scatto, Disimpegno, Nascondersi o Usare un oggetto). Al termine perde 1 turno per letargia. Con Twinned Spell (3 SP) lo dai a 2 alleati!"
                ),
                SpellEntry(
                    "cr-sp-fireball", "Fireball", 3, "Sorcerer", "DEX 17", "1A", "150 ft. / 20 ft. Sphere", "V, S, M", "Instantaneous", false, false, true, false, "PHB 241",
                    notes = "8d6 Fuoco (+1d6/liv.), sfera 20 ft., TS DES 17",
                    description = "Esplosione infuocata in una sfera di raggio 20 ft. entro 150 ft. Ogni creatura fa TS DES CD 17: subisce 8d6 danni da Fuoco (+1d6 per ogni livello sopra il 3°), o metà se supera il TS. Con Careful Spell proteggi fino a 5 alleati!",
                    damageFormula = "8d6"
                ),
                SpellEntry(
                    "cr-sp-dispel", "Dispel Magic", 3, "Clockwork Magic", "", "1A", "120 ft.", "V, S", "Instantaneous", false, false, true, true, "PHB 234",
                    notes = "Always Prepared • Dissolve incantesimi <= slot (o prova CAR)",
                    description = "Termina automaticamente qualsiasi incantesimo di livello <= allo slot usato su una creatura, oggetto o effetto entro 120 ft. Per incantesimi superiori: prova di CAR CD 10 + livello."
                ),
                SpellEntry(
                    "cr-sp-protenergy", "Protection from Energy", 3, "Clockwork Magic", "", "1A", "Touch", "V, S", "Concentration, up to 1 hour", true, false, true, true, "PHB 270",
                    notes = "Always Prepared • Resistenza a Acido/Freddo/Fuoco/Fulmine/Tuono",
                    description = "Per 1 ora la creatura toccata ottiene resistenza a un tipo di danno a tua scelta tra Acido, Freddo, Fuoco, Fulmine o Tuono."
                ),
                // 4th Level
                SpellEntry(
                    "cr-sp-poly", "Polymorph", 4, "Sorcerer", "WIS 17", "1A", "60 ft.", "V, S, M", "Concentration, up to 1 hour", true, false, true, false, "PHB 266",
                    notes = "Trasforma in una Bestia (GS <= livello) • TS SAG 17 se ostile",
                    description = "Trasforma una creatura entro 60 ft. (TS SAG CD 17 se ostile) in una Bestia con GS <= al suo livello/GS per 1 ora. Assume i PF e statistiche della bestia (ottimo per salvare un alleato ferito trasformandolo in T-Rex o Scimmia Gigante — o in 2 con Twinned Spell!)."
                ),
                SpellEntry(
                    "cr-sp-dimdoor", "Dimension Door", 4, "Sorcerer", "", "1A", "500 ft.", "V", "Instantaneous", false, false, true, false, "PHB 233",
                    notes = "Teletrasporto fino a 500 ft. (+1 alleato consenziente)",
                    description = "Ti teletrasporti istantaneamente in qualsiasi punto entro 500 ft., portando con te fino a 1 creatura consenziente adiacente di taglia pari o inferiore."
                ),
                SpellEntry(
                    "cr-sp-banish", "Banishment", 4, "Sorcerer", "CHA 17", "1A", "60 ft.", "V, S, M", "Concentration, up to 1 minute", true, false, true, false, "PHB 217",
                    notes = "Esilia 1 creatura (2 al 5° liv.) • TS CAR 17 (Conc.)",
                    description = "TS CAR CD 17 o la creatura viene esiliata per 1 minuto (permanentemente se extraplanare e mantieni concentrazione 1 minuto). Al 5° livello bersaglia 2 creature."
                ),
                SpellEntry(
                    "cr-sp-freedom", "Freedom of Movement", 4, "Clockwork Magic", "", "1A", "Touch", "V, S, M", "1 hour", false, false, true, true, "PHB 244",
                    notes = "Always Prepared • Immune a terreno difficile, Paralisi e Trattenuto (1h)",
                    description = "Per 1 ora (senza concentrazione) il bersaglio ignora terreno difficile, la sua velocità non può essere ridotta da magia, è immune a Paralizzato e Trattenuto e può spendere 5 ft. di movimento per liberarsi da prese/lacci non magici."
                ),
                SpellEntry(
                    "cr-sp-construct", "Summon Construct", 4, "Clockwork Magic", "", "1A", "90 ft.", "V, S, M", "Concentration, up to 1 hour", true, false, true, true, "TCoE 111",
                    notes = "Always Prepared • Evoca Spirito Costrutto (Argilla/Metallo/Pietra) per 1h",
                    description = "Evochi uno Spirito Costrutto entro 90 ft. per 1 ora (CA 13+liv. slot, 40 PF + 15/liv. sopra 4°, 2 attacchi a turno con +9 per colpire e 1d8+4+liv. Contundenti). Scegli forma Argilla (berserk), Metallo (corpo rovente 1d10 Fuoco) o Pietra (rallenta nemici entro 10 ft.).",
                    damageFormula = "1d8+8"
                ),
                // 5th Level
                SpellEntry(
                    "cr-sp-grest", "Greater Restoration", 5, "Clockwork Magic", "", "1A", "Touch", "V, S, M", "Instantaneous", false, false, true, true, "PHB 246",
                    notes = "Always Prepared • Rimuove maledizioni, pietrificazione, riduzione stat/PF max, 1 Indebolimento",
                    description = "Rimuove 1 livello di Indebolimento, oppure un effetto di Affascinato o Pietrificato, 1 maledizione (incluse sintonizzazioni maledette), o qualsiasi riduzione di caratteristiche o PF massimi. Richiede polvere di diamante da 100 GP."
                ),
                SpellEntry(
                    "cr-sp-wall", "Wall of Force", 5, "Clockwork Magic", "", "1A", "120 ft.", "V, S, M", "Concentration, up to 10 minutes", true, false, true, true, "PHB 285",
                    notes = "Always Prepared • Barriera invisibile indistruttibile (cupola 10 ft. o 10 pannelli)",
                    description = "Crei un muro di forza invisibile e indistruttibile per 10 minuti (cupola/sfera raggio 10 ft. o 10 pannelli 10×10 ft.). Nulla può attraversarlo fisicamente; immune a tutti i danni e a Dispel Magic (solo Disintegrate o teletrasporto lo superano)."
                )
            )
        ),
        features = listOf(
            FeatureTrait("cr-f-origin", "Sorcerous Origin: Clockwork Soul", FeatureCategory.SUBCLASS, "TCoE 68", "", "La tua magia risuona con l'ordine assoluto di Mechanus (Clockwork Magic: incantesimi sempre preparati)."),
            FeatureTrait("cr-f-balance", "Restore Balance", FeatureCategory.SUBCLASS, "TCoE 69", "1 Reazione • 4/RL", "Quando una creatura che vedi entro 60 ft. sta per tirare 1d20 con vantaggio o svantaggio, puoi usare la tua reazione per annullare vantaggio e svantaggio su quel tiro."),
            FeatureTrait("cr-f-bastion", "Bastion of Law", FeatureCategory.SUBCLASS, "TCoE 69", "1 Azione", "Spendi 1-5 Punti Stregoneria per creare uno scudo magico su di te o un alleato entro 30 ft. fino al Riposo Lungo. Lo scudo contiene altrettanti d8: quando subisce danni, tira uno o più d8 per ridurre il danno."),
            FeatureTrait("cr-f-font", "Font of Magic", FeatureCategory.CLASS, "PHB 101", "1 Azione Bonus", "10 Punti Stregoneria (Riposo Lungo). Come azione bonus puoi trasformare slot in Punti Stregoneria o spendere Punti Stregoneria per creare slot aggiuntivi."),
            FeatureTrait("cr-f-mm-careful", "Metamagic: Careful Spell", FeatureCategory.INVOCATION_METAMAGIC, "PHB 102", "1 SP", "Spendi 1 Punto Stregoneria per far superare automaticamente il tiro salvezza di un tuo incantesimo fino a 5 creature (mod CAR)."),
            FeatureTrait("cr-f-mm-quick", "Metamagic: Quickened Spell", FeatureCategory.INVOCATION_METAMAGIC, "PHB 102", "2 SP", "Spendi 2 Punti Stregoneria per cambiare il tempo di lancio di un incantesimo da 1 Azione a 1 Azione Bonus."),
            FeatureTrait("cr-f-mm-twin", "Metamagic: Twinned Spell", FeatureCategory.INVOCATION_METAMAGIC, "PHB 102", "Liv. Slot SP (1 per trucchetto)", "Spendi SP pari al livello dell'incantesimo (1 per trucchetto) per bersagliare una seconda creatura entro gittata con un incantesimo a bersaglio singolo."),
            FeatureTrait("cr-f-mm-ext", "Metamagic: Extended Spell (Adept)", FeatureCategory.INVOCATION_METAMAGIC, "PHB 102", "1 SP", "Spendi 1 Punto Stregoneria per raddoppiare la durata di un incantesimo con durata >= 1 minuto (massimo 24 ore)."),
            FeatureTrait("cr-f-mm-sub", "Metamagic: Subtle Spell (Adept)", FeatureCategory.INVOCATION_METAMAGIC, "PHB 102", "1 SP", "Spendi 1 Punto Stregoneria per lanciare un incantesimo senza componenti Verbali o Somatiche."),
            FeatureTrait("cr-f-lineage", "Custom Lineage (Darkvision 60 ft.)", FeatureCategory.SPECIES, "TCoE 8", "", "Umanoide (Taglia Media), Scurovisione 60 ft., +2 CAR e Talento iniziale (Metamagic Adept)."),
            FeatureTrait("cr-f-adept", "Metamagic Adept", FeatureCategory.FEAT, "TCoE 80", "", "+2 opzioni di Metamagia (Extended Spell, Subtle Spell) e +2 Punti Stregoneria extra utilizzabili solo per la Metamagia."),
            FeatureTrait("cr-f-fey", "Fey Touched (Charisma)", FeatureCategory.FEAT, "TCoE 79", "1 / Riposo Lungo", "CAR +1 (fino a 20). Impari Misty Step e Command: lanciabili gratis 1/RL ciascuno o con i tuoi slot.")
        ),
        proficiencies = ProficienciesBlock(
            armor = "",
            weapons = "Crossbow (Light), Dagger, Dart, Quarterstaff, Sling",
            tools = "Tinker's Tools",
            languages = "Common, Elvish, Gnomish"
        ),
        inventory = InventoryBlock(
            cp = 0, sp = 0, ep = 0, gp = 25, pp = 0,
            items = listOf(
                InventoryItem("cr-i-1", "Dagger", 2, 1.0, equipped = true),
                InventoryItem("cr-i-2", "Quarterstaff", 1, 4.0),
                InventoryItem("cr-i-3", "Crystal (Arcane Focus)", 1, 1.0, equipped = true),
                InventoryItem("cr-i-4", "Book", 1, 5.0),
                InventoryItem("cr-i-5", "Ink (1 ounce bottle)", 1, 0.0),
                InventoryItem("cr-i-6", "Backpack", 1, 5.0),
                InventoryItem("cr-i-7", "Clothes, Common", 1, 3.0),
                InventoryItem("cr-i-8", "Clothes, Traveler's", 1, 4.0, equipped = true),
                InventoryItem("cr-i-9", "Component Pouch", 1, 2.0, equipped = true),
                InventoryItem("cr-i-10", "Potion of Healing", 2, 0.5, notes = "2d4+2 PF"),
                InventoryItem("cr-i-11", "Pouch", 1, 1.0),
                InventoryItem("cr-i-12", "Small Knife", 1, 0.0),
                InventoryItem("cr-i-13", "Arcane Focus", 1, 0.0),
                InventoryItem("cr-i-14", "Tinker's Tools", 1, 10.0, notes = "Competenza"),
                InventoryItem("cr-i-15", "Bedroll", 1, 7.0),
                InventoryItem("cr-i-16", "Mess Kit", 1, 1.0),
                InventoryItem("cr-i-17", "Rations (1 day)", 10, 2.0),
                InventoryItem("cr-i-18", "Rope, Hempen (50 feet)", 1, 10.0),
                InventoryItem("cr-i-19", "Tinderbox", 1, 1.0),
                InventoryItem("cr-i-20", "Torch", 10, 1.0),
                InventoryItem("cr-i-21", "Waterskin", 1, 5.0)
            )
        ),
        profile = CharacterProfileNotes(
            backstory = """
                Crono Lancetti — L'Orologiaio dell'Anomalia
                Background: Artigiano di Gilda (Guild Artisan — Gilda degli Orologiai e Meccanici di Precisione)

                Il Ritmo del Mondo
                Crono Lancetti non ha mai visto la magia come un fuoco selvaggio o un dono caotico del sangue, bensì come l'ingranaggio più sottile della realtà. Cresciuto tra i banchi da lavoro della Gilda degli Orologiai, passò anni a calibrare scappamenti, molle e astrolabi di precisione, convinto che ogni cosa nell'universo — dal moto degli astri al battito del cuore umano — rispondesse a un'equazione esatta.

                La Risonanza di Mechanus
                Tutto cambiò una notte durante la riparazione di un antico cronometro planare rinvenuto tra i lasciti di un cliente anonimo. Nel momento in cui Crono allineò l'ultimo perno in ottone, il meccanismo non si limitò a ticchettare: emise un'onda silenziosa di pura geometria arcana. In quell'istante, la sua mente entrò in risonanza con l'ordine assoluto di Mechanus e con lo sguardo imperturbabile di Primus. La scarica alterò sottilmente la sua stessa natura, donandogli vista nell'oscurità e la capacità di percepire le "sbavature" nel tessuto della realtà.

                Il Custode dell'Equilibrio
                Da quel giorno, Crono ha abbandonato il laboratorio per operare sul campo. Per lui, un'imboscata, un incantesimo fuori controllo o la furia cieca di un mostro non sono semplici pericoli: sono anomalie che mandano fuori fase il grande orologio del mondo. Con il suo monocolo d'ottone e gli attrezzi della gilda sempre alla cintura, manipola il flusso della trama arcana per rallentare i nemici, proteggere gli alleati con barriere geometriche e rimettere ogni evento sul giusto binario.

                "Il caos è solo un meccanismo montato male. Basta sapere quale ingranaggio fermare."
            """.trimIndent(),
            sessionNotes = "Ricorda: Mage Armor porta la CA da 12 a 15 per 8 ore. Twinned Spell + Haste o Polymorph è potentissimo!"
        )
    )

    enum class NewCharacterTemplate(val label: String, val subtitle: String) {
        BLANK("Scheda Vuota / Homebrew", "Libera al 100%, personalizzabile da zero"),
        FIGHTER("Guerriero (Liv. 1)", "d10, Second Wind, Armi & Armature"),
        WIZARD("Mago (Liv. 1)", "d6, Slot Incantesimi, Recupero Arcano"),
        CLERIC("Chierico (Liv. 1)", "d8, Incantesimi Divini, Armature Medie"),
        ROGUE("Ladro (Liv. 1)", "d8, Attacco Furtivo, Maestria"),
        WARLOCK("Warlock (Liv. 1)", "d8, Pact Magic (Riposo Breve)"),
        SORCERER("Stregone (Liv. 1)", "d6, Incantesimi Innati & Metamagia")
    }

    fun createFromTemplate(
        name: String,
        species: String,
        template: NewCharacterTemplate,
        ruleset: RulesetEdition,
        playerName: String = "MastroPaolo"
    ): CharacterSheet {
        val cleanName = name.ifBlank { "Nuovo Personaggio" }
        val cleanSpecies = species.ifBlank { "Umano" }
        val id = UUID.randomUUID().toString()

        return when (template) {
            NewCharacterTemplate.BLANK -> CharacterSheet(
                id = id,
                name = cleanName,
                playerName = playerName,
                species = cleanSpecies,
                ruleset = ruleset,
                accent = CharacterAccent.ARCANE_VIOLET,
                classes = listOf(CharacterClassEntry(className = "Classe", level = 1, hitDie = 8)),
                combat = CombatStats(armorClass = 10, maxHp = 10, currentHp = 10),
                spellcasting = SpellcastingProfile(enabled = false, ability = Ability.INT)
            )
            NewCharacterTemplate.FIGHTER -> CharacterSheet(
                id = id,
                name = cleanName,
                playerName = playerName,
                species = cleanSpecies,
                ruleset = ruleset,
                accent = CharacterAccent.SAPPHIRE_STEEL,
                classes = listOf(CharacterClassEntry(className = "Fighter", level = 1, hitDie = 10)),
                abilityScores = mapOf(Ability.STR to 16, Ability.DEX to 14, Ability.CON to 15, Ability.INT to 10, Ability.WIS to 12, Ability.CHA to 8),
                savingThrowProficiencies = setOf(Ability.STR, Ability.CON),
                skillProficiencies = mapOf(Skill.ATHLETICS to ProficiencyLevel.PROFICIENT, Skill.PERCEPTION to ProficiencyLevel.PROFICIENT),
                combat = CombatStats(armorClass = 16, armorClassNote = "Chain Mail", maxHp = 12, currentHp = 12),
                attacks = listOf(AttackAction(name = "Spada Lunga", hitBonus = "+5", damage = "1d8+3", damageType = "Slashing")),
                resources = listOf(ClassResource(name = "Second Wind", current = 1, max = 1, recovery = RecoveryType.SHORT_REST, description = "1 Azione Bonus: recuperi 1d10 + livello Guerriero PF.")),
                spellcasting = SpellcastingProfile(enabled = false, ability = Ability.INT)
            )
            NewCharacterTemplate.WIZARD -> CharacterSheet(
                id = id,
                name = cleanName,
                playerName = playerName,
                species = cleanSpecies,
                ruleset = ruleset,
                accent = CharacterAccent.ARCANE_VIOLET,
                classes = listOf(CharacterClassEntry(className = "Wizard", level = 1, hitDie = 6)),
                abilityScores = mapOf(Ability.STR to 8, Ability.DEX to 14, Ability.CON to 14, Ability.INT to 16, Ability.WIS to 12, Ability.CHA to 10),
                savingThrowProficiencies = setOf(Ability.INT, Ability.WIS),
                skillProficiencies = mapOf(Skill.ARCANA to ProficiencyLevel.PROFICIENT, Skill.INVESTIGATION to ProficiencyLevel.PROFICIENT),
                combat = CombatStats(armorClass = 12, armorClassNote = "15 con Mage Armor", maxHp = 8, currentHp = 8),
                resources = listOf(ClassResource(name = "Arcane Recovery", current = 1, max = 1, recovery = RecoveryType.LONG_REST, description = "Una volta al giorno durante un riposo breve recuperi slot di livello complessivo pari a metà livello Mago (arrotondato per eccesso).")),
                spellcasting = SpellcastingProfile(enabled = true, classLabel = "Wizard", ability = Ability.INT, standardSlots = listOf(SpellSlotLevel(1, 2, 0)))
            )
            NewCharacterTemplate.CLERIC -> CharacterSheet(
                id = id,
                name = cleanName,
                playerName = playerName,
                species = cleanSpecies,
                ruleset = ruleset,
                accent = CharacterAccent.GOLD_RADIANT,
                classes = listOf(CharacterClassEntry(className = "Cleric", level = 1, hitDie = 8)),
                abilityScores = mapOf(Ability.STR to 14, Ability.DEX to 10, Ability.CON to 14, Ability.INT to 10, Ability.WIS to 16, Ability.CHA to 12),
                savingThrowProficiencies = setOf(Ability.WIS, Ability.CHA),
                skillProficiencies = mapOf(Skill.INSIGHT to ProficiencyLevel.PROFICIENT, Skill.RELIGION to ProficiencyLevel.PROFICIENT),
                combat = CombatStats(armorClass = 16, armorClassNote = "Scale Mail + Scudo", maxHp = 10, currentHp = 10),
                spellcasting = SpellcastingProfile(enabled = true, classLabel = "Cleric", ability = Ability.WIS, standardSlots = listOf(SpellSlotLevel(1, 2, 0)))
            )
            NewCharacterTemplate.ROGUE -> CharacterSheet(
                id = id,
                name = cleanName,
                playerName = playerName,
                species = cleanSpecies,
                ruleset = ruleset,
                accent = CharacterAccent.EMERALD_WILD,
                classes = listOf(CharacterClassEntry(className = "Rogue", level = 1, hitDie = 8)),
                abilityScores = mapOf(Ability.STR to 8, Ability.DEX to 16, Ability.CON to 14, Ability.INT to 12, Ability.WIS to 12, Ability.CHA to 14),
                savingThrowProficiencies = setOf(Ability.DEX, Ability.INT),
                skillProficiencies = mapOf(Skill.STEALTH to ProficiencyLevel.EXPERTISE, Skill.SLEIGHT_OF_HAND to ProficiencyLevel.EXPERTISE, Skill.PERCEPTION to ProficiencyLevel.PROFICIENT, Skill.ACROBATICS to ProficiencyLevel.PROFICIENT),
                combat = CombatStats(armorClass = 14, armorClassNote = "Leather Armor", maxHp = 10, currentHp = 10),
                attacks = listOf(AttackAction(name = "Stocco + Sneak Attack", hitBonus = "+5", damage = "1d8+3+1d6", damageType = "Piercing")),
                spellcasting = SpellcastingProfile(enabled = false, ability = Ability.INT)
            )
            NewCharacterTemplate.WARLOCK -> CharacterSheet(
                id = id,
                name = cleanName,
                playerName = playerName,
                species = cleanSpecies,
                ruleset = ruleset,
                accent = CharacterAccent.CRIMSON_FIEND,
                classes = listOf(CharacterClassEntry(className = "Warlock", level = 1, hitDie = 8)),
                abilityScores = mapOf(Ability.STR to 8, Ability.DEX to 14, Ability.CON to 14, Ability.INT to 10, Ability.WIS to 12, Ability.CHA to 16),
                savingThrowProficiencies = setOf(Ability.WIS, Ability.CHA),
                combat = CombatStats(armorClass = 13, armorClassNote = "Leather Armor", maxHp = 10, currentHp = 10),
                spellcasting = SpellcastingProfile(enabled = true, classLabel = "Warlock", ability = Ability.CHA, pactMagic = PactMagicSlots(slotLevel = 1, maxSlots = 1, usedSlots = 0))
            )
            NewCharacterTemplate.SORCERER -> CharacterSheet(
                id = id,
                name = cleanName,
                playerName = playerName,
                species = cleanSpecies,
                ruleset = ruleset,
                accent = CharacterAccent.CLOCKWORK_BRONZE,
                classes = listOf(CharacterClassEntry(className = "Sorcerer", level = 1, hitDie = 6)),
                abilityScores = mapOf(Ability.STR to 8, Ability.DEX to 14, Ability.CON to 14, Ability.INT to 10, Ability.WIS to 10, Ability.CHA to 16),
                savingThrowProficiencies = setOf(Ability.CON, Ability.CHA),
                combat = CombatStats(armorClass = 12, armorClassNote = "15 con Mage Armor", maxHp = 8, currentHp = 8),
                spellcasting = SpellcastingProfile(enabled = true, classLabel = "Sorcerer", ability = Ability.CHA, standardSlots = listOf(SpellSlotLevel(1, 2, 0)))
            )
        }
    }
}
