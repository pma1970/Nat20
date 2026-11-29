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

export const FAERUN_HD_LANDMARKS = [
  { name: 'Waterdeep', subtitle: 'Città degli Splendori', x: 0.51, y: 0.34 },
  { name: 'Neverwinter', subtitle: 'Gioiello del Nord', x: 0.48, y: 0.25 },
  { name: 'Luskan', subtitle: 'Città delle Vele', x: 0.46, y: 0.19 },
  { name: 'Icewind Dale', subtitle: 'Dieci Città del Nord', x: 0.45, y: 0.09 },
  { name: 'Silverymoon', subtitle: 'Gemma del Nord', x: 0.58, y: 0.18 },
  { name: 'Baldur\'s Gate', subtitle: 'Costa della Spada Sud', x: 0.54, y: 0.48 },
  { name: 'Candlekeep', subtitle: 'Fortezza Biblioteca', x: 0.53, y: 0.53 },
  { name: 'Athkatla (Amn)', subtitle: 'Città delle Monete', x: 0.55, y: 0.62 },
  { name: 'Calimport', subtitle: 'Calimshan', x: 0.54, y: 0.78 },
  { name: 'Chult (Port Nyanzaru)', subtitle: 'Giungle del Sud', x: 0.55, y: 0.90 },
  { name: 'Anauroch', subtitle: 'Grande Deserto', x: 0.68, y: 0.26 },
  { name: 'Cormyr (Suzail)', subtitle: 'Regno del Drago Purpureo', x: 0.72, y: 0.43 },
  { name: 'Sembia', subtitle: 'Mare delle Stelle Cadute', x: 0.79, y: 0.46 },
  { name: 'Thay', subtitle: 'Maghi Rossi', x: 0.92, y: 0.47 },
  { name: 'Moonshae Isles', subtitle: 'Arcipelago Occidentale', x: 0.39, y: 0.52 }
];

export function defaultMaps() {
  return [
    {
      id: 'map-faerun-hd',
      name: 'Faerûn HD (Illustrata)',
      regionSubtitle: 'Forgotten Realms • Mappa Illustrata del Continente',
      builtInKey: 'FAERUN_HD',
      assetPath: 'assets/maps/faerun_5e.jpg',
      localImagePath: null,
      pins: [
        {
          id: 'pin-party-faerun-hd',
          title: 'Gruppo (Waterdeep)',
          note: 'Posizione attuale del gruppo sulla mappa di Faerûn.',
          normX: 0.51,
          normY: 0.34,
          isPartyLocation: true
        }
      ]
    }
  ];
}
