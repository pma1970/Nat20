// Static Compendium Reference Data: 28 Quick Rules & Conditions (IT), 60 Class Options, and Offline Maps

export const ALL_CLASSES_IT = ['Bardo', 'Chierico', 'Druido', 'Mago', 'Paladino', 'Ranger', 'Stregone', 'Warlock'];
export const ALL_SCHOOLS_IT = ['Abiurazione', 'Ammaliamento', 'Divinazione', 'Evocazione', 'Illusione', 'Invocazione', 'Necromanzia', 'Trasmutazione'];
export const RULE_CATEGORIES = ['Condizioni', 'Azioni in Combattimento', 'Ambiente & Copertura', 'Riposi & Regole'];
export const CLASS_OPTION_CATEGORIES = ['Invocazioni Occulte', 'Metamagia', 'Talenti', 'Stili di Combattimento', 'Manovre'];

export const QUICK_RULES = [
  { id: 'cond-accecato', title: 'Accecato', englishName: 'Blinded', category: 'Condizioni', conditionKey: 'Accecato', summary: 'Non vedi e fallisci automaticamente prove basate sulla vista.', bullets: ['Fallisci automaticamente qualsiasi prova di caratteristica che richiede la vista.', 'I tiri per colpire contro di te hanno Vantaggio.', 'I tuoi tiri per colpire hanno Svantaggio.'] },
  { id: 'cond-affascinato', title: 'Affascinato', englishName: 'Charmed', category: 'Condizioni', conditionKey: 'Affascinato', summary: 'Non puoi attaccare chi ti ha affascinato né bersagliarlo con effetti ostili.', bullets: ['Non puoi attaccare chi ti ha affascinato né sceglierlo come bersaglio di effetti dannosi.', 'Chi ti ha affascinato ha Vantaggio alle prove di Carisma per interagire socialmente con te.'] },
  { id: 'cond-afferrato', title: 'Afferrato', englishName: 'Grappled', category: 'Condizioni', conditionKey: 'Afferrato', summary: 'La tua velocità diventa 0 finché non ti liberi.', bullets: ['La tua velocità diventa 0 e non beneficia di bonus alla velocità.', 'Termina se chi ti afferra è Incapacitato o se vieni allontanato dalla sua portata.', 'Azione per liberarti: Atletica o Acrobazia contrapposta ad Atletica.'] },
  { id: 'cond-assordato', title: 'Assordato', englishName: 'Deafened', category: 'Condizioni', conditionKey: 'Assordato', summary: 'Non senti nulla e fallisci automaticamente prove basate sull\'udito.', bullets: ['Non puoi udire e fallisci automaticamente ogni prova di caratteristica che richiede l\'udito.'] },
  { id: 'cond-avvelenato', title: 'Avvelenato', englishName: 'Poisoned', category: 'Condizioni', conditionKey: 'Avvelenato', summary: 'Svantaggio ai tiri per colpire e alle prove di caratteristica.', bullets: ['Hai Svantaggio a tutti i tiri per colpire.', 'Hai Svantaggio a tutte le prove di caratteristica (incluse abilità e Iniziativa).'] },
  { id: 'cond-incapacitato', title: 'Incapacitato', englishName: 'Incapacitated', category: 'Condizioni', conditionKey: 'Incapacitato', summary: 'Non puoi compiere Azioni né Reazioni (perdi Concentrazione!).', bullets: ['Non puoi compiere Azioni, Azioni Bonus né Reazioni.', 'Perdi immediatamente la Concentrazione su qualsiasi incantesimo attivo.'] },
  { id: 'cond-invisibile', title: 'Invisibile', englishName: 'Invisible', category: 'Condizioni', conditionKey: 'Invisibile', summary: 'Impossibile vederti senza sensi speciali; attacchi con Vantaggio.', bullets: ['Sei pesantemente oscurato ai fini del nascondersi (ma rumori e tracce restano percepibili).', 'I tuoi tiri per colpire hanno Vantaggio.', 'I tiri per colpire contro di te hanno Svantaggio.'] },
  { id: 'cond-paralizzato', title: 'Paralizzato', englishName: 'Paralyzed', category: 'Condizioni', conditionKey: 'Paralizzato', summary: 'Incapacitato, fallisci TS FOR/DES, critico automatico entro 1,5 m!', bullets: ['Sei Incapacitato (perdi Concentrazione) e non puoi muoverti né parlare.', 'Fallisci automaticamente i Tiri Salvezza su Forza e Destrezza.', 'Gli attacchi contro di te hanno Vantaggio.', 'Qualsiasi attacco che ti colpisce da entro 1,5 m (5 ft.) è automaticamente un Colpo Critico!'] },
  { id: 'cond-pietrificato', title: 'Pietrificato', englishName: 'Petrified', category: 'Condizioni', conditionKey: 'Pietrificato', summary: 'Trasformato in pietra: resistenza a tutti i danni, Incapacitato.', bullets: ['Trasformato in sostanza inanimata (peso ×10), Incapacitato e inconsapevole.', 'Attacchi contro di te con Vantaggio; fallisci automaticamente TS FOR e DES.', 'Resistenza a tutti i danni; immune a veleno e malattie.'] },
  { id: 'cond-privo-di-sensi', title: 'Privo di Sensi', englishName: 'Unconscious', category: 'Condizioni', conditionKey: 'Privo di Sensi', summary: 'Cadi Prono, lasci cadere oggetti, critico automatico entro 1,5 m.', bullets: ['Sei Incapacitato, non puoi muoverti né parlare e cadi Prono lasciando cadere gli oggetti.', 'Fallisci automaticamente TS FOR e DES; attacchi contro di te hanno Vantaggio.', 'Ogni colpo da entro 1,5 m è un Colpo Critico (2 fallimenti TS Morte se a 0 PF!).'] },
  { id: 'cond-prono', title: 'Prono', englishName: 'Prone', category: 'Condizioni', conditionKey: 'Prono', summary: 'A terra: rialzarsi costa metà movimento; Vantaggio in mischia, Svantaggio a distanza.', bullets: ['Puoi solo strisciare (costo doppio) finché non ti rialzi spendendo metà della velocità.', 'I tuoi tiri per colpire hanno Svantaggio.', 'Attacchi contro di te da entro 1,5 m hanno Vantaggio; da oltre 1,5 m hanno Svantaggio.'] },
  { id: 'cond-spaventato', title: 'Spaventato', englishName: 'Frightened', category: 'Condizioni', conditionKey: 'Spaventato', summary: 'Svantaggio finché vedi la fonte della paura; non puoi avvicinarti.', bullets: ['Svantaggio a prove di caratteristica e tiri per colpire finché la fonte è nella tua linea di vista.', 'Non puoi muoverti volontariamente più vicino alla fonte della tua paura.'] },
  { id: 'cond-stordito', title: 'Stordito', englishName: 'Stunned', category: 'Condizioni', conditionKey: 'Stordito', summary: 'Incapacitato, non puoi muoverti, fallisci TS FOR/DES.', bullets: ['Sei Incapacitato (perdi Concentrazione), non puoi muoverti e parli solo farfugliando.', 'Fallisci automaticamente TS FOR e DES; attacchi contro di te con Vantaggio.'] },
  { id: 'cond-trattenuto', title: 'Trattenuto', englishName: 'Restrained', category: 'Condizioni', conditionKey: 'Trattenuto', summary: 'Velocità 0, Svantaggio ai tuoi attacchi e TS DES, Vantaggio contro di te.', bullets: ['Velocità 0.', 'Attacchi contro di te con Vantaggio; tuoi attacchi con Svantaggio.', 'Svantaggio ai Tiri Salvezza su Destrezza.'] },
  { id: 'cond-indebolimento', title: 'Indebolimento (Livelli 1–6)', englishName: 'Exhaustion', category: 'Condizioni', summary: 'Penalità cumulative da fatica estrema (2014 vs 2024).', bullets: ['2014: Liv.1 Svantaggio prove • Liv.2 Velocità dimezzata • Liv.3 Svantaggio attacchi/TS • Liv.4 PF Max dimezzati • Liv.5 Velocità 0 • Liv.6 Morte.', '2024: -2 a tutti i d20 e -1,5 m velocità per livello; a 6 livelli muori.', 'Un Riposo Lungo riduce l\'Indebolimento di 1 livello.'] },
  { id: 'act-dodge', title: 'Schivata', englishName: 'Dodge', category: 'Azioni in Combattimento', summary: '1 Azione: gli attacchi contro di te hanno Svantaggio fino al tuo prossimo turno.', bullets: ['Fino al tuo prossimo turno, ogni attacco contro di te ha Svantaggio (se vedi l\'attaccante).', 'Hai Vantaggio ai Tiri Salvezza su Destrezza.'] },
  { id: 'act-disengage', title: 'Disimpegno', englishName: 'Disengage', category: 'Azioni in Combattimento', summary: '1 Azione: il tuo movimento non provoca Attacchi di Opportunità in questo turno.', bullets: ['Uscire dalla portata nemica non innesca Attacchi di Opportunità per tutto il turno.'] },
  { id: 'act-dash', title: 'Scatto', englishName: 'Dash', category: 'Azioni in Combattimento', summary: '1 Azione: ottieni movimento extra pari alla tua velocità attuale.', bullets: ['Raddoppi il movimento disponibile per il turno (es. da 9 m a 18 m).'] },
  { id: 'act-help', title: 'Aiuto', englishName: 'Help', category: 'Azioni in Combattimento', summary: '1 Azione: dai Vantaggio a un alleato su una prova o sul prossimo attacco.', bullets: ['Prova: Vantaggio alla prossima prova dell\'alleato.', 'Combattimento: se sei entro 1,5 m dal nemico, il prossimo attacco di un alleato contro quel nemico ha Vantaggio.'] },
  { id: 'act-ready', title: 'Prepararsi', englishName: 'Ready', category: 'Azioni in Combattimento', summary: '1 Azione + Reazione: dichiara un evento scatenante e agisci quando accade.', bullets: ['Scegli un evento percepibile e l\'azione da eseguire con la tua Reazione.', 'Preparare un incantesimo consuma subito lo slot e richiede Concentrazione fino al rilascio.'] },
  { id: 'act-grapple-shove', title: 'Afferrare & Spingere', englishName: 'Grapple / Shove', category: 'Azioni in Combattimento', summary: 'Sostituisce un attacco dell\'azione Attacco (bersaglio max 1 taglia più grande).', bullets: ['Prova Forza (Atletica) contrapposta ad Atletica o Acrobazia del bersaglio.', 'Afferrare: serve una mano libera -> bersaglio Afferrato.', 'Spingere: spingi di 1,5 m oppure butti Prono.'] },
  { id: 'act-bonus-spell', title: 'Regola Incantesimo Azione Bonus', englishName: 'Bonus Action Spellcasting', category: 'Azioni in Combattimento', summary: 'Se lanci un incantesimo con Azione Bonus, con l\'Azione puoi lanciare solo un Trucchetto!', bullets: ['Dopo un incantesimo in Azione Bonus, l\'unico altro incantesimo lanciabile nel turno è un Trucchetto da 1 Azione.', 'Le Reazioni fuori dal tuo turno non hanno questa limitazione.'] },
  { id: 'env-cover', title: 'Copertura (½, ¾ e Totale)', englishName: 'Cover', category: 'Ambiente & Copertura', summary: 'Bonus alla CA e ai TS Destrezza dietro ostacoli o creature.', bullets: ['Mezza Copertura (½): +2 a CA e TS DES.', 'Tre Quarti (¾): +5 a CA e TS DES.', 'Copertura Totale: non puoi essere bersagliato direttamente.'] },
  { id: 'env-light', title: 'Luce, Oscurità & Scurovisione', englishName: 'Vision & Light', category: 'Ambiente & Copertura', summary: 'Luce fioca = Svantaggio Percezione; Oscurità = Accecato senza Scurovisione.', bullets: ['Luce Fioca: Svantaggio a Percezione visiva (-5 Percezione Passiva).', 'Oscurità: effettivamente Accecato.', 'Scurovisione: vedi l\'Oscurità come Luce Fioca (in bianco e nero -> comunque Svantaggio a Percezione!).'] },
  { id: 'env-fall', title: 'Caduta, Terreno Difficile & Apnea', englishName: 'Falling & Suffocating', category: 'Ambiente & Copertura', summary: '1d6 danni ogni 3 m di caduta (max 20d6); Terreno Difficile costa doppio.', bullets: ['Caduta: 1d6 contundenti ogni 3 m (10 ft.), max 20d6; atterri Prono.', 'Terreno Difficile: ogni metro costa 1 m extra.', 'Apnea: 1 + mod. COS minuti (min. 30 sec), poi mod. COS round prima di scendere a 0 PF.'] },
  { id: 'rule-conc', title: 'Concentrazione sugli Incantesimi', englishName: 'Concentration', category: 'Riposi & Regole', summary: 'Solo 1 incantesimo alla volta; sui danni TS COS CD max(10, danno/2).', bullets: ['Lanciare un secondo incantesimo a Concentrazione termina subito il primo.', 'Sui danni: TS Costituzione CD max(10, danno / 2).', 'Perdi concentrazione se Incapacitato o morto.'] },
  { id: 'rule-death', title: 'Tiri Salvezza contro la Morte', englishName: 'Death Saving Throws', category: 'Riposi & Regole', summary: 'A 0 PF tira 1d20 puro ogni turno: 3 successi = Stabile, 3 fallimenti = Morte.', bullets: ['10+ = 1 Successo • 9- = 1 Fallimento.', '20 Naturale = torni cosciente con 1 PF! • 1 Naturale = 2 Fallimenti.', 'Danno a 0 PF = 1 Fallimento (2 se Critico). Qualsiasi cura azzera tutto.'] },
  { id: 'rule-rest', title: 'Riposo Breve & Riposo Lungo', englishName: 'Short & Long Rest', category: 'Riposi & Regole', summary: 'Breve = 1 ora (Dadi Vita + Pact Magic); Lungo = 8 ore (tutto al massimo).', bullets: ['Riposo Breve (1 ora): spendi Dadi Vita (+ mod. COS), recupera Pact Magic e risorse brevi.', 'Riposo Lungo (8 ore): PF massimi, tutti gli slot, metà Dadi Vita e -1 Indebolimento.'] }
];

export const CLASS_OPTIONS = [
  { id: 'inv-agonizing', name: 'Agonizing Blast (Deflagrazione Agonizzante)', category: 'Invocazioni Occulte', prerequisite: 'Eldritch Blast', sourceClass: 'Warlock', summary: 'Aggiungi il tuo modificatore di Carisma ai danni inflitti da ogni raggio di Eldritch Blast.' },
  { id: 'inv-repelling', name: 'Repelling Blast (Deflagrazione Respingente)', category: 'Invocazioni Occulte', prerequisite: 'Eldritch Blast', sourceClass: 'Warlock', summary: 'Quando colpisci una creatura con Eldritch Blast, puoi spingerla fino a 3 m (10 ft.) lontano da te.' },
  { id: 'inv-eldritch-mind', name: 'Eldritch Mind (Mente Occulta)', category: 'Invocazioni Occulte', prerequisite: '', sourceClass: 'Warlock', summary: 'Hai Vantaggio ai Tiri Salvezza su Costituzione per mantenere la Concentrazione su un incantesimo.' },
  { id: 'inv-devils-sight', name: 'Devil\'s Sight (Vista del Diavolo)', category: 'Invocazioni Occulte', prerequisite: '', sourceClass: 'Warlock', summary: 'Vedi normalmente nell\'oscurità, sia normale che magica, fino a 36 m (120 ft.).' },
  { id: 'inv-book-ancient', name: 'Book of Ancient Secrets (Libro degli Antichi Segreti)', category: 'Invocazioni Occulte', prerequisite: 'Patto del Tomo', sourceClass: 'Warlock', summary: 'Trascrivi nel Libro delle Ombre 2 rituali di 1° liv. di qualsiasi classe e aggiungi altri rituali che trovi.' },
  { id: 'inv-mask-many-faces', name: 'Mask of Many Faces (Maschera dai Mille Volti)', category: 'Invocazioni Occulte', prerequisite: '', sourceClass: 'Warlock', summary: 'Lanci Disguise Self a volontà senza spendere slot incantesimo.' },
  { id: 'inv-misty-visions', name: 'Misty Visions (Visioni Nebbiose)', category: 'Invocazioni Occulte', prerequisite: '', sourceClass: 'Warlock', summary: 'Lanci Silent Image a volontà senza slot né componenti materiali.' },
  { id: 'inv-eldritch-sight', name: 'Eldritch Sight (Vista Occulta)', category: 'Invocazioni Occulte', prerequisite: '', sourceClass: 'Warlock', summary: 'Lanci Detect Magic a volontà senza spendere slot.' },
  { id: 'inv-eyes-rune', name: 'Eyes of the Rune Keeper (Occhi del Custode delle Rune)', category: 'Invocazioni Occulte', prerequisite: '', sourceClass: 'Warlock', summary: 'Puoi leggere qualsiasi forma di scrittura.' },
  { id: 'inv-armor-shadows', name: 'Armor of Shadows (Armatura delle Ombre)', category: 'Invocazioni Occulte', prerequisite: '', sourceClass: 'Warlock', summary: 'Lanci Mage Armor su te stesso a volontà (CA 13 + DES).' },
  { id: 'inv-fiendish-vigor', name: 'Fiendish Vigor (Vigore Immondo)', category: 'Invocazioni Occulte', prerequisite: '', sourceClass: 'Warlock', summary: 'Lanci False Life (1° liv.) su te stesso a volontà senza slot.' },
  { id: 'inv-grasp-hadar', name: 'Grasp of Hadar (Stretta di Hadar)', category: 'Invocazioni Occulte', prerequisite: 'Eldritch Blast', sourceClass: 'Warlock', summary: 'Una volta per turno, quando colpisci con Eldritch Blast, tiri il bersaglio di 3 m verso di te.' },
  { id: 'inv-lance-lethargy', name: 'Lance of Lethargy (Lancia del Letargo)', category: 'Invocazioni Occulte', prerequisite: 'Eldritch Blast', sourceClass: 'Warlock', summary: 'Una volta per turno, riduci di 3 m la velocità di una creatura colpita da Eldritch Blast.' },
  { id: 'inv-eldritch-spear', name: 'Eldritch Spear (Lancia Occulta)', category: 'Invocazioni Occulte', prerequisite: 'Eldritch Blast', sourceClass: 'Warlock', summary: 'La gittata di Eldritch Blast diventa 90 m (300 ft.).' },
  { id: 'inv-voice-chain', name: 'Voice of the Chain Master (Voce del Maestro delle Catene)', category: 'Invocazioni Occulte', prerequisite: 'Patto della Catena', sourceClass: 'Warlock', summary: 'Comunichi telepaticamente e percepisci attraverso il famiglio a qualsiasi distanza sullo stesso piano.' },
  { id: 'inv-thirsting-blade', name: 'Thirsting Blade (Lama Assetata)', category: 'Invocazioni Occulte', prerequisite: '5° liv., Patto della Lama', sourceClass: 'Warlock', summary: 'Attacchi due volte con la tua arma del patto usando l\'azione Attacco.' },
  { id: 'inv-eldritch-smite', name: 'Eldritch Smite (Punizione Occulta)', category: 'Invocazioni Occulte', prerequisite: '5° liv., Patto della Lama', sourceClass: 'Warlock', summary: 'Spendi uno slot Warlock su un colpo con arma del patto per +1d8 + 1d8/liv. danni da forza e butti Prono.' },
  { id: 'inv-sculptor', name: 'Sculptor of Flesh (Scultore della Carne)', category: 'Invocazioni Occulte', prerequisite: '7° liv.', sourceClass: 'Warlock', summary: 'Lanci Polymorph una volta per Riposo Lungo spendendo uno slot Warlock.' },
  { id: 'inv-tomb-levistus', name: 'Tomb of Levistus (Tomba di Levistus)', category: 'Invocazioni Occulte', prerequisite: '5° liv.', sourceClass: 'Warlock', summary: 'Reazione sui danni: 10 PF temp × liv. Warlock, vulnerabilità al fuoco e velocità 0 fino a fine turno.' },
  { id: 'inv-ascendant', name: 'Ascendant Step (Passo Ascendente)', category: 'Invocazioni Occulte', prerequisite: '9° liv.', sourceClass: 'Warlock', summary: 'Lanci Levitate su te stesso a volontà senza slot.' },

  { id: 'meta-twinned', name: 'Twinned Spell (Incantesimo Raddoppiato)', category: 'Metamagia', prerequisite: 'Costo: liv. inc. SP', sourceClass: 'Stregone', summary: 'Colpisci un secondo bersaglio con un incantesimo a bersaglio singolo spendendo SP pari al livello dell\'incantesimo (1 per trucchetto).' },
  { id: 'meta-quickened', name: 'Quickened Spell (Incantesimo Rapido)', category: 'Metamagia', prerequisite: 'Costo: 2 SP', sourceClass: 'Stregone', summary: 'Cambia il tempo di lancio di un incantesimo da 1 Azione a 1 Azione Bonus.' },
  { id: 'meta-subtle', name: 'Subtle Spell (Incantesimo Celato)', category: 'Metamagia', prerequisite: 'Costo: 1 SP', sourceClass: 'Stregone', summary: 'Lancia un incantesimo senza componenti Verbali o Somatiche (impossibile da contrastare con Counterspell!).' },
  { id: 'meta-careful', name: 'Careful Spell (Incantesimo Accorto)', category: 'Metamagia', prerequisite: 'Costo: 1 SP', sourceClass: 'Stregone', summary: 'Fino a mod. CAR creature superano automaticamente il TS del tuo incantesimo.' },
  { id: 'meta-empowered', name: 'Empowered Spell (Incantesimo Potenziato)', category: 'Metamagia', prerequisite: 'Costo: 1 SP', sourceClass: 'Stregone', summary: 'Ritira fino a mod. CAR dadi di danno (combinabile con altre Metamagie).' },
  { id: 'meta-heightened', name: 'Heightened Spell (Incantesimo Intensificato)', category: 'Metamagia', prerequisite: 'Costo: 3 SP', sourceClass: 'Stregone', summary: 'Imponi Svantaggio al primo Tiro Salvezza di un bersaglio contro l\'incantesimo.' },
  { id: 'meta-extended', name: 'Extended Spell (Incantesimo Esteso)', category: 'Metamagia', prerequisite: 'Costo: 1 SP', sourceClass: 'Stregone', summary: 'Raddoppi la durata di un incantesimo di almeno 1 minuto (max 24 ore).' },
  { id: 'meta-distant', name: 'Distant Spell (Incantesimo Distante)', category: 'Metamagia', prerequisite: 'Costo: 1 SP', sourceClass: 'Stregone', summary: 'Raddoppi la gittata di un incantesimo (Contatto diventa 9 m).' },
  { id: 'meta-transmuted', name: 'Transmuted Spell (Incantesimo Trasmutato)', category: 'Metamagia', prerequisite: 'Costo: 1 SP', sourceClass: 'Stregone', summary: 'Cambi il tipo di danno tra Acido, Freddo, Fuoco, Fulmine, Veleno o Tuono.' },
  { id: 'meta-seeking', name: 'Seeking Spell (Incantesimo Cercatore)', category: 'Metamagia', prerequisite: 'Costo: 2 SP', sourceClass: 'Stregone', summary: 'Se manchi un tiro per colpire con incantesimo, ritira il d20 (combinabile).' },

  { id: 'feat-warcaster', name: 'War Caster (Incantatore da Guerra)', category: 'Talenti', prerequisite: 'Incantatore', sourceClass: 'Talento', summary: 'Vantaggio ai TS COS per Concentrazione; componenti Somatiche con armi/scudo; incantesimo a bersaglio singolo come Attacco di Opportunità.' },
  { id: 'feat-alert', name: 'Alert (Allerta)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: '+5 a Iniziativa, non puoi essere Sorpreso, creature non viste non hanno Vantaggio contro di te.' },
  { id: 'feat-lucky', name: 'Lucky (Fortunato)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: '3 Punti Fortuna/Riposo Lungo per tirare un d20 extra su un tuo tiro o contro di te e scegliere quale usare.' },
  { id: 'feat-resilient', name: 'Resilient (Resiliente)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: '+1 a una caratteristica a scelta e Competenza nei Tiri Salvezza di quella caratteristica.' },
  { id: 'feat-tough', name: 'Tough (Robusto)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: '+2 PF Massimi per ogni tuo livello attuale e +2 extra ad ogni futuro passaggio di livello.' },
  { id: 'feat-fey', name: 'Fey Touched (Toccato dai Folletti)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: '+1 INT/SAG/CAR; Misty Step + 1 incantesimo 1° liv. Divinazione/Ammaliamento (1 lancio gratis/Riposo Lungo).' },
  { id: 'feat-telek', name: 'Telekinetic (Telecinetico)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: '+1 INT/SAG/CAR; Mage Hand invisibile; Azione Bonus per spingere/tirare una creatura entro 9 m di 1,5 m (TS FOR).' },
  { id: 'feat-meta-adept', name: 'Metamagic Adept (Adepto della Metamagia)', category: 'Talenti', prerequisite: 'Incantatore', sourceClass: 'Talento', summary: 'Impari 2 opzioni di Metamagia e ottieni 2 Punti Stregoneria extra.' },
  { id: 'feat-eld-adept', name: 'Eldritch Adept (Adepto Occulto)', category: 'Talenti', prerequisite: 'Incantatore', sourceClass: 'Talento', summary: 'Impari 1 Invocazione Occulta da Warlock.' },
  { id: 'feat-sentinel', name: 'Sentinel (Sentinella)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: 'Attacco di Opportunità azzera la velocità; colpisci anche chi usa Disimpegno; Reazione se un nemico entro 1,5 m attacca un alleato.' },
  { id: 'feat-gwm', name: 'Great Weapon Master (Maestro d\'Armi Possenti)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: 'Critico/uccisione = attacco Azione Bonus; con arma Pesante puoi scegliere -5 al colpire per +10 danni.' },
  { id: 'feat-sharp', name: 'Sharpshooter (Tiratore Scelto)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: 'Nessuno svantaggio a lunga gittata, ignori copertura ½ e ¾, puoi scegliere -5 al colpire per +10 danni.' },
  { id: 'feat-polearm', name: 'Polearm Master (Maestro d\'Armi su Asta)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: 'Attacco Azione Bonus 1d4 con l\'estremità; Attacco di Opportunità quando un nemico entra nella tua portata.' },
  { id: 'feat-mobile', name: 'Mobile (Mobile)', category: 'Talenti', prerequisite: '', sourceClass: 'Talento', summary: '+3 m alla velocità; Scatto ignora terreno difficile; chi attacchi in mischia non ti fa Attacchi di Opportunità.' },

  { id: 'fs-defense', name: 'Defense (Difesa)', category: 'Stili di Combattimento', prerequisite: 'Armatura', sourceClass: 'Combattente', summary: '+1 alla Classe Armatura mentre indossi un\'armatura.' },
  { id: 'fs-dueling', name: 'Dueling (Duellare)', category: 'Stili di Combattimento', prerequisite: 'Arma 1 mano', sourceClass: 'Combattente', summary: '+2 ai danni quando impugni un\'arma da mischia in una mano e nessuna altra arma.' },
  { id: 'fs-archery', name: 'Archery (Tiro con l\'Arco)', category: 'Stili di Combattimento', prerequisite: 'Armi a distanza', sourceClass: 'Combattente', summary: '+2 ai tiri per colpire con armi a distanza.' },
  { id: 'fs-gwf', name: 'Great Weapon Fighting (Combattere con Armi Possenti)', category: 'Stili di Combattimento', prerequisite: 'Arma 2 mani', sourceClass: 'Combattente', summary: 'Puoi ritirare una volta gli 1 e i 2 sui dadi di danno con armi da mischia a due mani.' },
  { id: 'fs-twf', name: 'Two-Weapon Fighting (Combattere con Due Armi)', category: 'Stili di Combattimento', prerequisite: 'Due armi leggere', sourceClass: 'Combattente', summary: 'Aggiungi il modificatore di caratteristica ai danni del secondo attacco.' },
  { id: 'fs-protection', name: 'Protection (Protezione)', category: 'Stili di Combattimento', prerequisite: 'Scudo', sourceClass: 'Combattente', summary: 'Reazione: imponi Svantaggio a un attacco contro un alleato entro 1,5 m.' },
  { id: 'fs-blind', name: 'Blind Fighting (Combattere alla Cieca)', category: 'Stili di Combattimento', prerequisite: '', sourceClass: 'Combattente', summary: 'Vista Cieca entro 3 m (10 ft.): vedi creature invisibili o nell\'oscurità magica.' },
  { id: 'fs-interception', name: 'Interception (Intercettare)', category: 'Stili di Combattimento', prerequisite: 'Arma o scudo', sourceClass: 'Combattente', summary: 'Reazione: riduci di 1d10 + Bonus Competenza i danni subiti da un alleato entro 1,5 m.' },

  { id: 'man-precision', name: 'Precision Attack (Attacco Preciso)', category: 'Manovre', prerequisite: 'Dado Superiorità', sourceClass: 'Guerriero', summary: 'Aggiungi il Dado di Superiorità a un tiro per colpire (anche dopo aver visto il d20).' },
  { id: 'man-trip', name: 'Trip Attack (Attacco Sbilanciante)', category: 'Manovre', prerequisite: 'Dado Superiorità', sourceClass: 'Guerriero', summary: 'Aggiungi Dado ai danni; bersaglio Grande o inferiore supera TS FOR o cade Prono.' },
  { id: 'man-menacing', name: 'Menacing Attack (Attacco Minaccioso)', category: 'Manovre', prerequisite: 'Dado Superiorità', sourceClass: 'Guerriero', summary: 'Aggiungi Dado ai danni; bersaglio supera TS SAG o è Spaventato fino a fine del tuo prossimo turno.' },
  { id: 'man-riposte', name: 'Riposte (Risposta)', category: 'Manovre', prerequisite: 'Reazione, Dado Superiorità', sourceClass: 'Guerriero', summary: 'Quando un nemico ti manca in mischia, Reazione per attaccare aggiungendo il Dado di Superiorità ai danni.' },
  { id: 'man-pushing', name: 'Pushing Attack (Attacco Spingente)', category: 'Manovre', prerequisite: 'Dado Superiorità', sourceClass: 'Guerriero', summary: 'Aggiungi Dado ai danni; bersaglio Grande o inferiore supera TS FOR o viene spinto di 4,5 m.' },
  { id: 'man-disarming', name: 'Disarming Attack (Attacco Disarmante)', category: 'Manovre', prerequisite: 'Dado Superiorità', sourceClass: 'Guerriero', summary: 'Aggiungi Dado ai danni; bersaglio supera TS FOR o lascia cadere un oggetto che impugna.' },
  { id: 'man-parry', name: 'Parry (Parata)', category: 'Manovre', prerequisite: 'Reazione, Dado Superiorità', sourceClass: 'Guerriero', summary: 'Reazione quando subisci danni in mischia: riduci il danno di Dado Superiorità + mod. DES.' },
  { id: 'man-rally', name: 'Rally (Incoraggiare)', category: 'Manovre', prerequisite: 'Azione Bonus, Dado Superiorità', sourceClass: 'Guerriero', summary: 'Un alleato ottiene PF temporanei pari a Dado Superiorità + mod. CAR.' }
];

export const KEY_FAERUN = 'forgotten_realms_faerun';
export const KEY_SWORD_COAST = 'forgotten_realms_sword_coast';
export const LEGACY_KEY_FAERUN_ILLUSTRATED = 'forgotten_realms_faerun_illustrated';

export const BUILT_IN_ATLAS_SPECS = {
  [KEY_FAERUN]: {
    key: KEY_FAERUN,
    aspectRatio: 1.42,
    landMasses: [
      { points: [[0.16,0.06],[0.34,0.05],[0.56,0.04],[0.78,0.06],[0.95,0.08],[0.96,0.30],[0.95,0.52],[0.96,0.76],[0.87,0.84],[0.76,0.87],[0.66,0.89],[0.58,0.85],[0.50,0.87],[0.44,0.80],[0.39,0.74],[0.32,0.73],[0.25,0.71],[0.22,0.65],[0.26,0.60],[0.24,0.54],[0.26,0.49],[0.22,0.43],[0.21,0.36],[0.20,0.29],[0.19,0.21],[0.16,0.14]], closed: true },
      { points: [[0.21,0.76],[0.33,0.75],[0.37,0.83],[0.35,0.91],[0.26,0.95],[0.19,0.88],[0.18,0.81]], closed: true },
      { points: [[0.045,0.38],[0.095,0.36],[0.11,0.415],[0.085,0.45],[0.045,0.43]], closed: true },
      { points: [[0.14,0.49],[0.175,0.48],[0.185,0.53],[0.15,0.54]], closed: true },
      { points: [[0.165,0.545],[0.198,0.535],[0.205,0.575],[0.17,0.585]], closed: true },
      { points: [[0.19,0.715],[0.22,0.71],[0.225,0.74],[0.195,0.745]], closed: true },
      { points: [[0.185,0.625],[0.212,0.62],[0.215,0.645],[0.19,0.65]], closed: true },
      { points: [[0.585,0.505],[0.61,0.50],[0.615,0.525],[0.59,0.53]], closed: true }
    ],
    forests: [
      { points: [[0.24,0.17],[0.32,0.16],[0.33,0.22],[0.25,0.23]], closed: true },
      { points: [[0.30,0.30],[0.38,0.29],[0.39,0.39],[0.31,0.39]], closed: true },
      { points: [[0.51,0.35],[0.59,0.34],[0.60,0.425],[0.52,0.43]], closed: true },
      { points: [[0.25,0.60],[0.31,0.59],[0.32,0.64],[0.26,0.65]], closed: true },
      { points: [[0.49,0.64],[0.60,0.63],[0.61,0.70],[0.50,0.70]], closed: true },
      { points: [[0.68,0.46],[0.735,0.455],[0.74,0.515],[0.685,0.515]], closed: true },
      { points: [[0.21,0.79],[0.33,0.78],[0.34,0.91],[0.22,0.91]], closed: true }
    ],
    deserts: [
      { points: [[0.46,0.06],[0.64,0.06],[0.63,0.15],[0.47,0.15]], closed: true },
      { points: [[0.41,0.18],[0.54,0.17],[0.55,0.35],[0.42,0.36]], closed: true },
      { points: [[0.24,0.65],[0.33,0.64],[0.34,0.71],[0.25,0.71]], closed: true },
      { points: [[0.80,0.61],[0.91,0.59],[0.92,0.74],[0.81,0.74]], closed: true },
      { points: [[0.42,0.72],[0.57,0.71],[0.58,0.78],[0.44,0.78]], closed: true }
    ],
    mountains: [
      [0.20,0.15],[0.25,0.15],[0.30,0.15],[0.36,0.16],
      [0.39,0.25],[0.41,0.29],
      [0.61,0.19],[0.65,0.21],[0.69,0.23],[0.64,0.26],
      [0.39,0.45],[0.42,0.48],[0.45,0.43],
      [0.28,0.56],[0.32,0.57],
      [0.46,0.55],[0.50,0.57],
      [0.76,0.40],[0.80,0.41],[0.83,0.45],[0.78,0.47],[0.86,0.39],
      [0.74,0.60],[0.78,0.62],
      [0.54,0.79],[0.59,0.78],[0.64,0.79],[0.69,0.80],
      [0.26,0.88],[0.30,0.89]
    ],
    rivers: [
      { points: [[0.47,0.48],[0.55,0.44],[0.65,0.44],[0.72,0.49],[0.71,0.57],[0.67,0.63],[0.59,0.61],[0.52,0.61],[0.46,0.58],[0.44,0.53]], closed: true },
      { points: [[0.55,0.28],[0.63,0.27],[0.65,0.325],[0.57,0.335]], closed: true },
      { points: [[0.35,0.68],[0.41,0.67],[0.42,0.71],[0.36,0.715]], closed: true },
      { points: [[0.35,0.24],[0.31,0.32],[0.27,0.38],[0.24,0.42]], closed: false },
      { points: [[0.39,0.50],[0.33,0.51],[0.27,0.52]], closed: false },
      { points: [[0.58,0.33],[0.57,0.39],[0.56,0.44]], closed: false },
      { points: [[0.75,0.69],[0.72,0.64],[0.69,0.60]], closed: false }
    ],
    roads: [
      { points: [[0.21,0.23],[0.22,0.30],[0.24,0.41],[0.26,0.52],[0.27,0.60],[0.27,0.68]], closed: false },
      { points: [[0.24,0.41],[0.32,0.31],[0.35,0.23],[0.48,0.20],[0.66,0.24]], closed: false },
      { points: [[0.46,0.45],[0.53,0.44],[0.64,0.39],[0.72,0.38],[0.80,0.43],[0.90,0.42]], closed: false },
      { points: [[0.27,0.52],[0.37,0.49],[0.46,0.45],[0.48,0.56],[0.52,0.63],[0.58,0.74],[0.61,0.82]], closed: false }
    ],
    landmarks: [
      { name: 'Waterdeep', subtitle: 'Città degli Splendori', description: 'Cuore mercantile, politico e arcano della Costa della Spada, governato dai Lord Mascherati.', x: 0.238, y: 0.415, kind: 'METROPOLIS' },
      { name: 'Neverwinter', subtitle: 'Gioiello del Nord', description: 'Città portuale costiera risorta dopo l\'eruzione del Monte Hotenow.', x: 0.220, y: 0.305, kind: 'METROPOLIS' },
      { name: 'Silverymoon', subtitle: 'Gemma del Nord', description: 'Capitale culturale e magica delle Marche d\'Argento lungo il fiume Rauvin.', x: 0.345, y: 0.230, kind: 'METROPOLIS' },
      { name: 'Baldur\'s Gate', subtitle: 'Porta di Baldur', description: 'Grande città-stato portuale sul Chionthar, patria del Pugno Fiammante e di intrighi mercantili.', x: 0.268, y: 0.520, kind: 'METROPOLIS' },
      { name: 'Athkatla (Amn)', subtitle: 'Città delle Monete', description: 'Capitale dell\'Amn, potenza commerciale controllata dai Maghi Incappucciati.', x: 0.272, y: 0.595, kind: 'METROPOLIS' },
      { name: 'Calimport', subtitle: 'Calimshan', description: 'Antica metropoli desertica di pascià, geni, gilde e spezie sul Mare Splendente.', x: 0.278, y: 0.688, kind: 'METROPOLIS' },
      { name: 'Suzail (Cormyr)', subtitle: 'Regno della Foresta', description: 'Capitale del Cormyr, monarchia feudale dei Draghi Purpurei e dei Maghi da Guerra.', x: 0.468, y: 0.452, kind: 'METROPOLIS' },
      { name: 'Luskan', subtitle: 'Città delle Vele', description: 'Porto settentrionale dominato dai Capitani Supremi e dalla Torre Ospite della Confraternita Arcana.', x: 0.205, y: 0.232, kind: 'CITY' },
      { name: 'Mirabar', subtitle: 'Città Mineraria', description: 'Ricca roccaforte di nani e umani ai piedi della Spina del Mondo.', x: 0.262, y: 0.215, kind: 'CITY' },
      { name: 'Elturel', subtitle: 'Elturgard', description: 'Città santa degli Hellriders lungo il fiume Chionthar.', x: 0.322, y: 0.515, kind: 'CITY' },
      { name: 'Zhentil Keep', subtitle: 'Mare della Luna', description: 'Storica roccaforte della Rete Nera (Zhentarim) sulla riva occidentale del Mare della Luna.', x: 0.562, y: 0.305, kind: 'CITY' },
      { name: 'Phlan', subtitle: 'Mare della Luna', description: 'Città di frontiera più volte distrutta e ricostruita sulla sponda nord del Mare della Luna.', x: 0.618, y: 0.285, kind: 'CITY' },
      { name: 'Selgaunt (Sembia)', subtitle: 'Nazione Mercantile', description: 'Ricca città portuale della Sembia sulla costa nord del Mare delle Stelle Cadute.', x: 0.545, y: 0.448, kind: 'CITY' },
      { name: 'Westgate', subtitle: 'Costa del Drago', description: 'Città libera di mercanti, pirati e gilde segrete affacciata sulla Baia del Drago.', x: 0.482, y: 0.558, kind: 'CITY' },
      { name: 'Hlondeth (Vilhon)', subtitle: 'Golfo di Vilhon', description: 'Antica città-stato governata da una casata yuan-ti nel Golfo di Vilhon.', x: 0.525, y: 0.625, kind: 'CITY' },
      { name: 'Port Nyanzaru', subtitle: 'Penisola di Chult', description: 'Vivace porto dei Principi Mercanti all\'ingresso delle giungle primordiali di Chult.', x: 0.268, y: 0.788, kind: 'CITY' },
      { name: 'Eltabbar (Thay)', subtitle: 'Maghi Rossi', description: 'Capitale della magocrazia del Thay, dominata dagli Zulkir e dalle loro enclave.', x: 0.795, y: 0.448, kind: 'CITY' },
      { name: 'Skuld (Mulhorand)', subtitle: 'Antico Impero', description: 'Città delle piramidi, dei templi e dei discendenti delle antiche divinità.', x: 0.745, y: 0.665, kind: 'CITY' },
      { name: 'Halarahh (Halruaa)', subtitle: 'Regno delle Aeronavi', description: 'Capitale arcana protetta da montagne e celebre per le sue navi volanti.', x: 0.608, y: 0.832, kind: 'CITY' },
      { name: 'Heliogabalus (Damara)', subtitle: 'Terre Fredde', description: 'Capitale del regno settentrionale di Damara tra le Montagne Galena e Impiltur.', x: 0.678, y: 0.245, kind: 'CITY' },
      { name: 'Telflamm (Thesk)', subtitle: 'Porta d\'Oriente', description: 'Porto nevralgico della Via Dorata verso il Kara-Tur, segnato dai Maestri delle Ombre.', x: 0.715, y: 0.392, kind: 'CITY' },
      { name: 'Candlekeep', subtitle: 'Fortezza-Biblioteca', description: 'La più grande biblioteca del Faerûn, arroccata su una scogliera sul Mare delle Spade.', x: 0.258, y: 0.562, kind: 'LANDMARK' },
      { name: 'Evermeet', subtitle: 'Isola degli Elfi', description: 'L\'isola leggendaria a occidente, rifugio sacro del popolo elfico nel Mare Senza Tracce.', x: 0.078, y: 0.405, kind: 'LANDMARK' },
      { name: 'Lantan', subtitle: 'Isola degli Artefici', description: 'Patria degli gnomi inventori, polvere da sparo e meraviglie meccaniche di Gond.', x: 0.207, y: 0.728, kind: 'LANDMARK' },
      { name: 'Shadowdale', subtitle: 'Le Valli (Dalelands)', description: 'Celebre valle rurale dimora dell\'arcimago Elminster, ai margini di Cormanthor.', x: 0.548, y: 0.388, kind: 'LANDMARK' },
      { name: 'Citadel Adbar', subtitle: 'Fortezza Nanica', description: 'Inespugnabile cittadella sotterranea dei nani dello scudo nel Profondo Nord.', x: 0.398, y: 0.192, kind: 'LANDMARK' },
      { name: 'Myth Drannor', subtitle: 'Rovine Elfiche', description: 'Antica città elfica di magia perduta nascosta nel cuore del bosco di Cormanthor.', x: 0.568, y: 0.372, kind: 'LANDMARK' },
      { name: 'Darromar (Tethyr)', subtitle: 'Regno del Tethyr', description: 'Capitale del regno del Tethyr tra Amn e Calimshan.', x: 0.285, y: 0.635, kind: 'TOWN' },
      { name: 'Lyrabar (Impiltur)', subtitle: 'Costa Nord-Est', description: 'Città costiera del regno di Impiltur sul Mare delle Stelle Cadute.', x: 0.665, y: 0.355, kind: 'TOWN' },
      { name: 'Cimbar (Chessenta)', subtitle: 'Terre degli Eroi', description: 'Città-stato di filosofi, gladiatori e dragoni sul Mare di Alamber.', x: 0.662, y: 0.652, kind: 'TOWN' },
      { name: 'Icewind Dale', subtitle: 'Estremo Nord', description: 'Tundra ghiacciata oltre la Spina del Mondo, dimora delle Dieci Città e delle tribù Reghed.', x: 0.228, y: 0.115, kind: 'REGION' },
      { name: 'Grande Ghiacciaio', subtitle: 'Reghed & Vaasa', description: 'Immensa distesa di ghiacci perenni che separa il Nord dalle Terre Fredde.', x: 0.545, y: 0.105, kind: 'REGION' },
      { name: 'Deserto di Anauroch', subtitle: 'Grande Deserto', description: 'Sconfinato deserto che cela le rovine dell\'antico impero volante di Netheril.', x: 0.478, y: 0.265, kind: 'REGION' },
      { name: 'Mare della Luna', subtitle: 'Moonsea', description: 'Regione aspra e pericolosa: Zhentil Keep, Phlan, Hillsfar e Mulmaster.', x: 0.600, y: 0.305, kind: 'REGION' },
      { name: 'Isole Moonshae', subtitle: 'Arcipelago Occidentale', description: 'Isole selvagge di clan Ffolk, druidi e antiche forze fatate.', x: 0.168, y: 0.535, kind: 'REGION' },
      { name: 'Aglarond', subtitle: 'Bosco di Yuirwood', description: 'Regno di mezzelfi e maghi che da secoli resiste agli assalti dei Maghi Rossi di Thay.', x: 0.712, y: 0.485, kind: 'REGION' },
      { name: 'Rashemen', subtitle: 'Terra dei Berserker', description: 'Nazione fiera protetta dalle Streghe Wychlaran e dagli spiriti della natura.', x: 0.818, y: 0.320, kind: 'REGION' },
      { name: 'Pianure dello Shaar', subtitle: 'Savana Meridionale', description: 'Vaste praterie percorse da tribù nomadi, leoni e carovane verso Halruaa.', x: 0.495, y: 0.745, kind: 'REGION' },
      { name: 'Mare Senza Tracce', subtitle: 'Trackless Sea', description: 'Grande oceano occidentale che separa il Faerûn da Evermeet e Maztica.', x: 0.095, y: 0.245, kind: 'SEA' },
      { name: 'Mare delle Stelle Cadute', subtitle: 'Sea of Fallen Stars', description: 'Immense acque interne al centro del Faerûn, crocevia di tutte le rotte commerciali.', x: 0.595, y: 0.542, kind: 'SEA' }
    ]
  },
  [KEY_SWORD_COAST]: {
    key: KEY_SWORD_COAST,
    aspectRatio: 0.78,
    landMasses: [
      { points: [[0.21,0.00],[1.00,0.00],[1.00,1.00],[0.47,1.00],[0.46,0.94],[0.52,0.89],[0.55,0.85],[0.49,0.80],[0.47,0.74],[0.52,0.70],[0.46,0.65],[0.44,0.60],[0.47,0.55],[0.44,0.50],[0.40,0.44],[0.36,0.38],[0.33,0.32],[0.31,0.26],[0.28,0.20],[0.24,0.14],[0.18,0.08]], closed: true },
      { points: [[0.10,0.68],[0.18,0.66],[0.21,0.73],[0.16,0.79],[0.09,0.75]], closed: true },
      { points: [[0.19,0.79],[0.25,0.77],[0.27,0.83],[0.21,0.86],[0.17,0.83]], closed: true },
      { points: [[0.13,0.25],[0.19,0.24],[0.20,0.295],[0.14,0.305]], closed: true },
      { points: [[0.24,0.52],[0.28,0.515],[0.285,0.55],[0.245,0.555]], closed: true }
    ],
    forests: [
      { points: [[0.49,0.13],[0.60,0.13],[0.61,0.19],[0.50,0.19]], closed: true },
      { points: [[0.39,0.23],[0.52,0.22],[0.54,0.30],[0.43,0.31]], closed: true },
      { points: [[0.45,0.39],[0.54,0.38],[0.55,0.44],[0.47,0.45]], closed: true },
      { points: [[0.67,0.29],[0.88,0.27],[0.93,0.45],[0.75,0.49],[0.65,0.40]], closed: true },
      { points: [[0.55,0.62],[0.63,0.61],[0.64,0.67],[0.56,0.68]], closed: true },
      { points: [[0.56,0.75],[0.69,0.76],[0.67,0.83],[0.54,0.81]], closed: true }
    ],
    deserts: [
      { points: [[0.36,0.35],[0.42,0.35],[0.43,0.42],[0.38,0.42]], closed: true },
      { points: [[0.60,0.22],[0.70,0.22],[0.71,0.28],[0.61,0.28]], closed: true },
      { points: [[0.56,0.55],[0.74,0.54],[0.76,0.64],[0.59,0.65]], closed: true }
    ],
    mountains: [
      [0.25,0.10],[0.32,0.11],[0.39,0.10],[0.47,0.11],[0.55,0.10],[0.64,0.11],[0.73,0.12],[0.82,0.11],
      [0.73,0.19],[0.80,0.20],[0.87,0.22],[0.92,0.18],
      [0.40,0.34],[0.44,0.36],[0.48,0.35],
      [0.84,0.52],[0.88,0.57],[0.85,0.63],[0.82,0.71],[0.86,0.76],
      [0.60,0.88],[0.67,0.89],[0.74,0.88]
    ],
    rivers: [
      { points: [[0.46,0.16],[0.38,0.18],[0.30,0.19]], closed: false },
      { points: [[0.49,0.26],[0.42,0.28],[0.35,0.29]], closed: false },
      { points: [[0.75,0.22],[0.68,0.25],[0.62,0.33],[0.58,0.42],[0.54,0.49],[0.46,0.52]], closed: false },
      { points: [[0.82,0.47],[0.72,0.51],[0.61,0.54],[0.50,0.58]], closed: false },
      { points: [[0.84,0.72],[0.72,0.72],[0.62,0.73],[0.51,0.74]], closed: false }
    ],
    roads: [
      { points: [[0.30,0.18],[0.35,0.28],[0.41,0.38],[0.47,0.50],[0.50,0.57],[0.55,0.66],[0.52,0.74],[0.56,0.82],[0.57,0.87],[0.56,0.93]], closed: false },
      { points: [[0.46,0.17],[0.51,0.24],[0.57,0.33],[0.56,0.42],[0.48,0.50]], closed: false },
      { points: [[0.57,0.33],[0.635,0.305],[0.72,0.25],[0.77,0.22],[0.88,0.20]], closed: false },
      { points: [[0.435,0.315],[0.50,0.32],[0.57,0.33]], closed: false },
      { points: [[0.515,0.74],[0.655,0.725],[0.75,0.715]], closed: false }
    ],
    landmarks: [
      { name: 'Neverwinter', subtitle: 'Gioiello del Nord', description: 'Città portuale dal clima mite grazie al fiume scaldato da fuochi elementali.', x: 0.355, y: 0.285, kind: 'METROPOLIS' },
      { name: 'Silverymoon', subtitle: 'Gemma del Nord', description: 'Città leggendaria di magia, cultura e armonia nelle Marche d\'Argento.', x: 0.77, y: 0.22, kind: 'METROPOLIS' },
      { name: 'Waterdeep', subtitle: 'Città degli Splendori', description: 'La metropoli più grande e cosmopolita della Costa della Spada, governata dai Lord Mascherati.', x: 0.475, y: 0.505, kind: 'METROPOLIS' },
      { name: 'Baldur\'s Gate', subtitle: 'Porta di Baldur', description: 'Potente città portuale di mercanti, intrighi, Pugno Fiammante e Gilda dei Ladri sul fiume Chionthar.', x: 0.515, y: 0.74, kind: 'METROPOLIS' },
      { name: 'Athkatla (Amn)', subtitle: 'Città delle Monete', description: 'Ricchissima capitale dell\'Amn, dove la magia arcana non autorizzata è controllata dai Maghi Incappucciati.', x: 0.565, y: 0.935, kind: 'METROPOLIS' },
      { name: 'Luskan', subtitle: 'Città delle Vele', description: 'Porto settentrionale dominato dai Capitani Supremi e dalla Confraternita Arcana.', x: 0.30, y: 0.185, kind: 'CITY' },
      { name: 'Mirabar', subtitle: 'Città Mineraria', description: 'Ricca roccaforte di nani e umani alle pendici della Spina del Mondo.', x: 0.46, y: 0.165, kind: 'CITY' },
      { name: 'Sundabar', subtitle: 'Fortezza del Nord', description: 'Città fortificata di guerrieri e fabbri nanici ai confini orientali delle Marche d\'Argento.', x: 0.88, y: 0.20, kind: 'CITY' },
      { name: 'Everlund', subtitle: 'Città dei Ponti', description: 'Fiorente città mercantile sul fiume Rauvin, alleata di Silverymoon.', x: 0.72, y: 0.255, kind: 'CITY' },
      { name: 'Yartar', subtitle: 'Città Fortificata', description: 'Fiorente città fluviale alla confluenza dei fiumi Dessarin e Surbrin.', x: 0.635, y: 0.305, kind: 'CITY' },
      { name: 'Loudwater', subtitle: 'Città delle Cascate', description: 'Insediamento pittoresco ai margini dell\'Alta Foresta lungo il fiume Delimbiyr.', x: 0.73, y: 0.505, kind: 'CITY' },
      { name: 'Elturel', subtitle: 'Città del Compagno', description: 'Capitale di Elturgard lungo il fiume Chionthar, celebre per gli Hellriders.', x: 0.655, y: 0.725, kind: 'CITY' },
      { name: 'Scornubel', subtitle: 'Città delle Carovane', description: 'Caotico crocevia commerciale sul Chionthar, attivo giorno e notte.', x: 0.755, y: 0.71, kind: 'CITY' },
      { name: 'Mithral Hall', subtitle: 'Regno Nanico', description: 'Leggendaria cittadella sotterranea del Clan Battlehammer ricca di mithral.', x: 0.64, y: 0.165, kind: 'LANDMARK' },
      { name: 'Citadel Adbar', subtitle: 'Fortezza del Nord', description: 'Inespugnabile fortezza nanica scavata sotto le vette innevate del Nord.', x: 0.84, y: 0.135, kind: 'LANDMARK' },
      { name: 'Dragonspear Castle', subtitle: 'Rovine Maledette', description: 'Antica fortezza in rovina ai margini della Brughiera Alta, legata a portali infernali.', x: 0.545, y: 0.635, kind: 'LANDMARK' },
      { name: 'Candlekeep', subtitle: 'Fortezza-Biblioteca', description: 'La più grande biblioteca del Faerûn, arroccata su una scogliera sul Mare delle Spade.', x: 0.485, y: 0.81, kind: 'LANDMARK' },
      { name: 'Bryn Shander', subtitle: 'Dieci Città (Ten-Towns)', description: 'La più grande e fortificata delle Dieci Città nella tundra di Icewind Dale.', x: 0.32, y: 0.075, kind: 'TOWN' },
      { name: 'Longsaddle', subtitle: 'Villaggio degli Harpell', description: 'Cittadina rurale lungo la Lunga Strada celebre per l\'eccentrica famiglia di maghi Harpell.', x: 0.515, y: 0.24, kind: 'TOWN' },
      { name: 'Phandalin', subtitle: 'Villaggio di Frontiera', description: 'Piccolo insediamento minerario vicino alle Montagne della Spada e alla Grotta dell\'Onda Tonante.', x: 0.435, y: 0.315, kind: 'TOWN' },
      { name: 'Conyberry', subtitle: 'Rovine sulla Pista', description: 'Villaggio abbandonato lungo la Pista di Triboar vicino al covo della banshee Agatha.', x: 0.50, y: 0.32, kind: 'TOWN' },
      { name: 'Triboar', subtitle: 'Crocevia Mercantile', description: 'Snodo carovaniero strategico lungo la Lunga Strada verso il Nord.', x: 0.57, y: 0.33, kind: 'TOWN' },
      { name: 'Leilon', subtitle: 'Avamposto Costiero', description: 'Cittadina ricostruita lungo la Strada Alta a sud delle Paludi dei Morti.', x: 0.405, y: 0.375, kind: 'TOWN' },
      { name: 'Red Larch', subtitle: 'Valle del Dessarin', description: 'Cittadina di cavatori e mercanti lungo la Lunga Strada, porta alle Colline Sumber.', x: 0.555, y: 0.42, kind: 'TOWN' },
      { name: 'Daggerford', subtitle: 'Ducato Fluviale', description: 'Cittadina murata sul fiume Delimbiyr, snodo della Via Commerciale a sud di Waterdeep.', x: 0.505, y: 0.575, kind: 'TOWN' },
      { name: 'Secomber', subtitle: 'Colline del Delimbiyr', description: 'Tranquilla cittadina costruita su tre colline lungo il fiume Delimbiyr.', x: 0.615, y: 0.54, kind: 'TOWN' },
      { name: 'Beregost', subtitle: 'Città dei Maghi e Fabbri', description: 'Cittadina commerciale lungo la Via della Costa a est di Candlekeep.', x: 0.56, y: 0.815, kind: 'TOWN' },
      { name: 'Nashkel', subtitle: 'Miniere del Sud', description: 'Villaggio minerario ai piedi dei Picchi delle Nubi, famoso per le sue miniere di ferro.', x: 0.57, y: 0.875, kind: 'TOWN' },
      { name: 'Icewind Dale', subtitle: 'Estremo Nord', description: 'Tundra ghiacciata oltre la Spina del Mondo, dimora delle Dieci Città.', x: 0.26, y: 0.045, kind: 'REGION' },
      { name: 'High Moor', subtitle: 'Brughiera Alta', description: 'Vasto altopiano nebbioso pieno di rovine antiche, troll e dungeon dimenticati.', x: 0.655, y: 0.595, kind: 'REGION' },
      { name: 'Isole Moonshae', subtitle: 'Arcipelago Occidentale', description: 'Isole selvagge di clan Ffolk, druidi e antiche forze fatate.', x: 0.155, y: 0.73, kind: 'REGION' },
      { name: 'Mare delle Spade', subtitle: 'Sea of Swords', description: 'L\'oceano occidentale solcato da mercanti, pirati di Luskan e navi dirette alle Isole Moonshae.', x: 0.165, y: 0.45, kind: 'SEA' }
    ]
  }
};

export function defaultMaps() {
  return [
    {
      id: 'map-fr-faerun',
      name: 'Faerûn (Atlante Dettagliato)',
      regionSubtitle: 'Forgotten Realms • Atlante Continentale (40 luoghi, zoom 12×)',
      builtInKey: KEY_FAERUN,
      localImagePath: null,
      pins: [
        {
          id: 'pin-party-faerun',
          title: 'Gruppo (Waterdeep)',
          note: 'Posizione attuale del gruppo sul continente del Faerûn. Doppio clic ovunque per spostare qui il gruppo o aggiungere un pin.',
          normX: 0.238,
          normY: 0.415,
          isPartyLocation: true
        }
      ]
    },
    {
      id: 'map-fr-sword-coast',
      name: 'Costa della Spada (Dettagliata)',
      regionSubtitle: 'Forgotten Realms • Costa della Spada & Il Nord (32 luoghi, zoom 12×)',
      builtInKey: KEY_SWORD_COAST,
      localImagePath: null,
      pins: [
        {
          id: 'pin-party-sc',
          title: 'Gruppo (Waterdeep)',
          note: 'Doppio clic in qualsiasi punto della mappa per spostare qui il gruppo o aggiungere un segnaposto.',
          normX: 0.475,
          normY: 0.505,
          isPartyLocation: true
        }
      ]
    }
  ];
}
