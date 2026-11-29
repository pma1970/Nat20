package com.mastropaolo.grimoirednd.data

import android.content.Context
import com.mastropaolo.grimoirednd.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.util.UUID
import kotlin.math.floor

@Serializable
data class CreatureTrait(
    val name: String = "",
    val desc: String = ""
)

@Serializable
data class CreatureAction(
    val name: String = "",
    val desc: String = "",
    val attackBonus: Int? = null,
    val damageFormula: String = "",
    val damageTypeIt: String = ""
)

@Serializable
data class CompendiumCreature(
    val id: String = "",
    val name: String = "",
    val nameIt: String = "",
    val sizeIt: String = "Media",
    val typeIt: String = "Bestia",
    val cr: Double = 0.0,
    val crLabel: String = "0",
    val xp: Int = 0,
    val armorClass: Int = 10,
    val armorNote: String = "",
    val hitPoints: Int = 1,
    val hitDice: String = "",
    val speedText: String = "9 m",
    val canFly: Boolean = false,
    val canSwim: Boolean = false,
    val str: Int = 10,
    val dex: Int = 10,
    val con: Int = 10,
    val intl: Int = 10,
    val wis: Int = 10,
    val cha: Int = 10,
    val senses: String = "",
    val languages: String = "—",
    val resistances: String = "",
    val immunities: String = "",
    val tags: List<String> = emptyList(),
    val traits: List<CreatureTrait> = emptyList(),
    val actions: List<CreatureAction> = emptyList(),
    val source: String = "SRD 5.1"
) {
    fun mod(score: Int): Int = floor((score - 10) / 2.0).toInt()

    val displayName: String
        get() = if (nameIt.isNotBlank() && !nameIt.equals(name, ignoreCase = true)) "$name ($nameIt)" else name
}

@Serializable
data class CompendiumItem(
    val id: String = "",
    val name: String = "",
    val nameIt: String = "",
    val kind: String = "GEAR", // MAGIC, WEAPON, ARMOR, GEAR
    val categoryIt: String = "Attrezzatura",
    val rarityIt: String = "",
    val requiresAttunement: Boolean = false,
    val costText: String = "",
    val weightLb: Double = 0.0,
    val damageFormula: String = "",
    val damageTypeIt: String = "",
    val armorClassText: String = "",
    val propertiesIt: String = "",
    val description: String = "",
    val source: String = "SRD 5.1"
) {
    val displayName: String
        get() = if (nameIt.isNotBlank() && !nameIt.equals(name, ignoreCase = true)) "$name ($nameIt)" else name

    fun toInventoryItem(): InventoryItem {
        val catLabel = buildString {
            append(categoryIt)
            if (rarityIt.isNotBlank()) append(" • $rarityIt")
        }
        val notes = buildString {
            append("[$catLabel] ")
            if (armorClassText.isNotBlank()) append("$armorClassText. ")
            if (damageFormula.isNotBlank()) append("Danni: $damageFormula $damageTypeIt. ")
            if (propertiesIt.isNotBlank()) append("Proprietà: $propertiesIt. ")
            if (costText.isNotBlank()) append("Valore: $costText. ")
            if (requiresAttunement) append("Richiede Sintonizzazione. ")
            if (description.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                append(description.take(500))
            }
        }.trim()

        return InventoryItem(
            id = UUID.randomUUID().toString(),
            name = name,
            quantity = 1,
            weightLb = weightLb,
            equipped = kind == "WEAPON" || kind == "ARMOR",
            attuned = false,
            notes = notes
        )
    }

    fun toAttackAction(character: CharacterSheet): AttackAction {
        val isRanged = propertiesIt.contains("Distanza", ignoreCase = true)
        val isFinesse = propertiesIt.contains("Accurata", ignoreCase = true)
        val strMod = character.abilityModifier(Ability.STR)
        val dexMod = character.abilityModifier(Ability.DEX)
        val chosenMod = when {
            isRanged -> dexMod
            isFinesse -> maxOf(strMod, dexMod)
            else -> strMod
        }
        val attackBonus = chosenMod + character.proficiencyBonus
        val dmgBonusStr = if (chosenMod != 0) formatSigned(chosenMod) else ""
        val formula = if (damageFormula.isNotBlank()) "$damageFormula$dmgBonusStr" else "1d4$dmgBonusStr"
        return AttackAction(
            id = UUID.randomUUID().toString(),
            name = name,
            hitBonus = formatSigned(attackBonus),
            damage = formula,
            damageType = damageTypeIt.ifBlank { "Contundente" },
            notes = propertiesIt,
            category = AttackCategory.WEAPON
        )
    }
}

data class RuleReferenceEntry(
    val id: String,
    val title: String,
    val englishName: String = "",
    val category: String, // "Condizioni", "Azioni in Combattimento", "Ambiente & Copertura", "Riposi & Regole"
    val conditionKey: String? = null, // Matches character.combat.conditions for 1-tap toggle
    val summary: String,
    val bullets: List<String>
)

data class ClassOptionEntry(
    val id: String,
    val name: String,
    val category: String, // "Invocazioni Occulte", "Metamagia", "Stili di Combattimento", "Manovre", "Talenti"
    val prerequisite: String = "",
    val sourceClass: String = "",
    val summary: String
) {
    fun toFeatureTrait(): FeatureTrait {
        val featCat = when (category) {
            "Talenti" -> FeatureCategory.FEAT
            else -> FeatureCategory.CLASS
        }
        return FeatureTrait(
            id = UUID.randomUUID().toString(),
            name = name,
            category = featCat,
            source = listOf(sourceClass, category).filter { it.isNotBlank() }.joinToString(" • "),
            actionType = if (prerequisite.isNotBlank()) "Prereq: $prerequisite" else "",
            description = summary
        )
    }
}

class CompendiumExtrasRepository(private val context: Context) {

    @Volatile
    private var cachedCreatures: List<CompendiumCreature>? = null

    @Volatile
    private var cachedItems: List<CompendiumItem>? = null

    suspend fun loadCreatures(): List<CompendiumCreature> = withContext(Dispatchers.IO) {
        cachedCreatures ?: runCatching {
            context.assets.open(CREATURES_ASSET_PATH).bufferedReader(Charsets.UTF_8).use { r ->
                parseCreaturesJson(r.readText()).getOrDefault(emptyList())
            }
        }.getOrDefault(emptyList()).also { cachedCreatures = it }
    }

    suspend fun loadItems(): List<CompendiumItem> = withContext(Dispatchers.IO) {
        cachedItems ?: runCatching {
            context.assets.open(ITEMS_ASSET_PATH).bufferedReader(Charsets.UTF_8).use { r ->
                parseItemsJson(r.readText()).getOrDefault(emptyList())
            }
        }.getOrDefault(emptyList()).also { cachedItems = it }
    }

    companion object {
        const val CREATURES_ASSET_PATH = "compendium/srd_5e_creatures.json"
        const val ITEMS_ASSET_PATH = "compendium/srd_5e_items.json"

        val extrasJson = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            encodeDefaults = true
        }

        fun parseCreaturesJson(raw: String): Result<List<CompendiumCreature>> = runCatching {
            extrasJson.decodeFromString(ListSerializer(CompendiumCreature.serializer()), raw.trim())
        }

        fun parseItemsJson(raw: String): Result<List<CompendiumItem>> = runCatching {
            extrasJson.decodeFromString(ListSerializer(CompendiumItem.serializer()), raw.trim())
        }

        val RULE_CATEGORIES = listOf(
            "Condizioni",
            "Azioni in Combattimento",
            "Ambiente & Copertura",
            "Riposi & Regole"
        )

        val CLASS_OPTION_CATEGORIES = listOf(
            "Invocazioni Occulte",
            "Metamagia",
            "Talenti",
            "Stili di Combattimento",
            "Manovre"
        )

        val QUICK_RULES: List<RuleReferenceEntry> = listOf(
            // --- 15 CONDIZIONI D&D 5e ---
            RuleReferenceEntry(
                id = "cond-accecato",
                title = "Accecato",
                englishName = "Blinded",
                category = "Condizioni",
                conditionKey = "Accecato",
                summary = "Non vedi e fallisci automaticamente prove basate sulla vista.",
                bullets = listOf(
                    "Fallisci automaticamente qualsiasi prova di caratteristica che richiede la vista.",
                    "I tiri per colpire contro di te hanno Vantaggio.",
                    "I tuoi tiri per colpire hanno Svantaggio."
                )
            ),
            RuleReferenceEntry(
                id = "cond-affascinato",
                title = "Affascinato",
                englishName = "Charmed",
                category = "Condizioni",
                conditionKey = "Affascinato",
                summary = "Non puoi attaccare chi ti ha affascinato né bersagliarlo con effetti ostili.",
                bullets = listOf(
                    "Non puoi attaccare l'incantatore/creatura che ti ha affascinato né sceglierlo come bersaglio di capacità o incantesimi dannosi.",
                    "Chi ti ha affascinato ha Vantaggio a tutte le prove di Carisma per interagire socialmente con te."
                )
            ),
            RuleReferenceEntry(
                id = "cond-afferrato",
                title = "Afferrato",
                englishName = "Grappled",
                category = "Condizioni",
                conditionKey = "Afferrato",
                summary = "La tua velocità diventa 0 finché non ti liberi.",
                bullets = listOf(
                    "La tua velocità diventa 0 e non può beneficiare di alcun bonus alla velocità.",
                    "Termina se chi ti afferra diventa Incapacitato o se un effetto ti allontana dalla sua portata.",
                    "Puoi usare la tua Azione per tentare di liberarti (Atletica o Acrobazia vs Atletica dell'avversario)."
                )
            ),
            RuleReferenceEntry(
                id = "cond-assordato",
                title = "Assordato",
                englishName = "Deafened",
                category = "Condizioni",
                conditionKey = "Assordato",
                summary = "Non senti nulla e fallisci automaticamente prove basate sull'udito.",
                bullets = listOf(
                    "Non puoi udire e fallisci automaticamente ogni prova di caratteristica che richiede l'udito."
                )
            ),
            RuleReferenceEntry(
                id = "cond-avvelenato",
                title = "Avvelenato",
                englishName = "Poisoned",
                category = "Condizioni",
                conditionKey = "Avvelenato",
                summary = "Svantaggio ai tiri per colpire e alle prove di caratteristica.",
                bullets = listOf(
                    "Hai Svantaggio a tutti i tiri per colpire.",
                    "Hai Svantaggio a tutte le prove di caratteristica (incluse le abilità e Iniziativa)."
                )
            ),
            RuleReferenceEntry(
                id = "cond-incapacitato",
                title = "Incapacitato",
                englishName = "Incapacitated",
                category = "Condizioni",
                conditionKey = "Incapacitato",
                summary = "Non puoi compiere Azioni né Reazioni (perdi Concentrazione!).",
                bullets = listOf(
                    "Non puoi compiere Azioni, Azioni Bonus né Reazioni.",
                    "Perdi immediatamente la Concentrazione su qualsiasi incantesimo attivo."
                )
            ),
            RuleReferenceEntry(
                id = "cond-invisibile",
                title = "Invisibile",
                englishName = "Invisible",
                category = "Condizioni",
                conditionKey = "Invisibile",
                summary = "Impossibile vederti senza sensi speciali; attacchi con Vantaggio.",
                bullets = listOf(
                    "Sei considerato pesantemente oscurato ai fini del nascondersi (ma la posizione può essere intuita da rumori o tracce).",
                    "I tuoi tiri per colpire hanno Vantaggio.",
                    "I tiri per colpire contro di te hanno Svantaggio."
                )
            ),
            RuleReferenceEntry(
                id = "cond-paralizzato",
                title = "Paralizzato",
                englishName = "Paralyzed",
                category = "Condizioni",
                conditionKey = "Paralizzato",
                summary = "Incapacitato, fallisci TS FOR/DES, critico automatico entro 1,5 m!",
                bullets = listOf(
                    "Sei Incapacitato (niente Azioni/Reazioni, perdi Concentrazione) e non puoi muoverti né parlare.",
                    "Fallisci automaticamente i Tiri Salvezza su Forza e Destrezza.",
                    "I tiri per colpire contro di te hanno Vantaggio.",
                    "Qualsiasi attacco che ti colpisce da entro 1,5 m (5 ft.) è automaticamente un Colpo Critico!"
                )
            ),
            RuleReferenceEntry(
                id = "cond-pietrificato",
                title = "Pietrificato",
                englishName = "Petrified",
                category = "Condizioni",
                conditionKey = "Pietrificato",
                summary = "Trasformato in pietra: resistenza a tutti i danni, Incapacitato.",
                bullets = listOf(
                    "Sei trasformato in sostanza inanimata (peso ×10), Incapacitato e inconsapevole dell'ambiente.",
                    "Attacchi contro di te hanno Vantaggio; fallisci automaticamente TS FOR e DES.",
                    "Hai Resistenza a tutti i danni e sei immune a veleno e malattie."
                )
            ),
            RuleReferenceEntry(
                id = "cond-privo-di-sensi",
                title = "Privo di Sensi",
                englishName = "Unconscious",
                category = "Condizioni",
                conditionKey = "Privo di Sensi",
                summary = "Cadi Prono, lasci cadere oggetti, critico automatico entro 1,5 m.",
                bullets = listOf(
                    "Sei Incapacitato, non puoi muoverti né parlare e sei inconsapevole.",
                    "Lasci cadere tutto ciò che impugni e cadi Prono.",
                    "Fallisci automaticamente TS FOR e DES; attacchi contro di te hanno Vantaggio.",
                    "Qualsiasi attacco che ti colpisce da entro 1,5 m è un Colpo Critico (2 fallimenti TS Morte se a 0 PF!)."
                )
            ),
            RuleReferenceEntry(
                id = "cond-prono",
                title = "Prono",
                englishName = "Prone",
                category = "Condizioni",
                conditionKey = "Prono",
                summary = "A terra: rialzarsi costa metà movimento; Vantaggio in mischia, Svantaggio a distanza.",
                bullets = listOf(
                    "Puoi solo strisciare (ogni metro costa 1 m extra) finché non ti rialzi spendendo metà della tua velocità.",
                    "I tuoi tiri per colpire hanno Svantaggio.",
                    "Gli attacchi contro di te da entro 1,5 m hanno Vantaggio; quelli da oltre 1,5 m hanno Svantaggio."
                )
            ),
            RuleReferenceEntry(
                id = "cond-spaventato",
                title = "Spaventato",
                englishName = "Frightened",
                category = "Condizioni",
                conditionKey = "Spaventato",
                summary = "Svantaggio finché vedi la fonte della paura; non puoi avvicinarti.",
                bullets = listOf(
                    "Hai Svantaggio alle prove di caratteristica e ai tiri per colpire finché la fonte della paura è nella tua linea di vista.",
                    "Non puoi muoverti volontariamente più vicino alla fonte della tua paura."
                )
            ),
            RuleReferenceEntry(
                id = "cond-stordito",
                title = "Stordito",
                englishName = "Stunned",
                category = "Condizioni",
                conditionKey = "Stordito",
                summary = "Incapacitato, non puoi muoverti, fallisci TS FOR/DES.",
                bullets = listOf(
                    "Sei Incapacitato (perdi Concentrazione), non puoi muoverti e parli solo farfugliando.",
                    "Fallisci automaticamente i Tiri Salvezza su Forza e Destrezza.",
                    "I tiri per colpire contro di te hanno Vantaggio."
                )
            ),
            RuleReferenceEntry(
                id = "cond-trattenuto",
                title = "Trattenuto",
                englishName = "Restrained",
                category = "Condizioni",
                conditionKey = "Trattenuto",
                summary = "Velocità 0, Svantaggio ai tuoi attacchi e TS DES, Vantaggio contro di te.",
                bullets = listOf(
                    "La tua velocità diventa 0.",
                    "I tiri per colpire contro di te hanno Vantaggio, i tuoi tiri per colpire hanno Svantaggio.",
                    "Hai Svantaggio ai Tiri Salvezza su Destrezza."
                )
            ),
            RuleReferenceEntry(
                id = "cond-indebolimento",
                title = "Indebolimento (Livelli 1–6)",
                englishName = "Exhaustion",
                category = "Condizioni",
                summary = "Penalità cumulative da fatica estrema (2014 vs 2024).",
                bullets = listOf(
                    "Regole 2014: Liv.1 Svantaggio prove • Liv.2 Velocità dimezzata • Liv.3 Svantaggio attacchi e TS • Liv.4 PF Max dimezzati • Liv.5 Velocità 0 • Liv.6 Morte.",
                    "Regole 2024: ogni livello dà -2 a tutti i tiri d20 e -1,5 m alla velocità; a 6 livelli muori.",
                    "Un Riposo Lungo con cibo e acqua riduce l'Indebolimento di 1 livello."
                )
            ),

            // --- AZIONI IN COMBATTIMENTO ---
            RuleReferenceEntry(
                id = "act-dodge",
                title = "Schivata",
                englishName = "Dodge",
                category = "Azioni in Combattimento",
                summary = "1 Azione: gli attacchi contro di te hanno Svantaggio fino al tuo prossimo turno.",
                bullets = listOf(
                    "Fino all'inizio del tuo prossimo turno, ogni tiro per colpire contro di te ha Svantaggio (se vedi l'attaccante).",
                    "Hai Vantaggio ai Tiri Salvezza su Destrezza.",
                    "Perdi questo beneficio se sei Incapacitato o se la tua velocità scende a 0."
                )
            ),
            RuleReferenceEntry(
                id = "act-disengage",
                title = "Disimpegno",
                englishName = "Disengage",
                category = "Azioni in Combattimento",
                summary = "1 Azione: il tuo movimento non provoca Attacchi di Opportunità in questo turno.",
                bullets = listOf(
                    "Per il resto del turno, uscire dalla portata nemica non innesca Attacchi di Opportunità."
                )
            ),
            RuleReferenceEntry(
                id = "act-dash",
                title = "Scatto",
                englishName = "Dash",
                category = "Azioni in Combattimento",
                summary = "1 Azione: ottieni movimento extra pari alla tua velocità attuale.",
                bullets = listOf(
                    "Aggiungi nuovamente la tua velocità al movimento disponibile per il turno (es. da 9 m a 18 m)."
                )
            ),
            RuleReferenceEntry(
                id = "act-help",
                title = "Aiuto",
                englishName = "Help",
                category = "Azioni in Combattimento",
                summary = "1 Azione: dai Vantaggio a un alleato su una prova o sul prossimo attacco.",
                bullets = listOf(
                    "Prova di abilità: l'alleato ottiene Vantaggio alla prossima prova sul compito concordato.",
                    "Combattimento: se sei entro 1,5 m da un nemico, il primo attacco di un alleato contro quel nemico prima del tuo prossimo turno ha Vantaggio."
                )
            ),
            RuleReferenceEntry(
                id = "act-ready",
                title = "Prepararsi",
                englishName = "Ready",
                category = "Azioni in Combattimento",
                summary = "1 Azione + Reazione: dichiara un evento scatenante e agisci quando accade.",
                bullets = listOf(
                    "Scegli un trigger percepibile e un'azione (o movimento fino alla tua velocità) da eseguire con la tua Reazione.",
                    "Attenzione Incantesimi: preparare un incantesimo consuma subito lo slot e richiede Concentrazione finché non lo rilasci (se non scatta, lo slot è perso)."
                )
            ),
            RuleReferenceEntry(
                id = "act-grapple-shove",
                title = "Afferrare & Spingere",
                englishName = "Grapple / Shove",
                category = "Azioni in Combattimento",
                summary = "Sostituisce un attacco dell'azione Attacco (bersaglio max 1 taglia più grande).",
                bullets = listOf(
                    "Regole 2014: tua prova Forza (Atletica) contrapposta ad Atletica o Acrobazia del bersaglio.",
                    "Afferrare: serve una mano libera; il bersaglio diventa Afferrato (velocità 0).",
                    "Spingere: spingi il bersaglio indietro di 1,5 m oppure lo butti Prono a terra."
                )
            ),
            RuleReferenceEntry(
                id = "act-bonus-spell",
                title = "Regola Incantesimo con Azione Bonus",
                englishName = "Bonus Action Spellcasting",
                category = "Azioni in Combattimento",
                summary = "Se lanci un incantesimo con Azione Bonus, con l'Azione puoi lanciare solo un Trucchetto!",
                bullets = listOf(
                    "Quando lanci qualsiasi incantesimo (anche trucchetto) con tempo di lancio 1 Azione Bonus, l'unico altro incantesimo che puoi lanciare in quel turno è un Trucchetto con tempo di lancio 1 Azione.",
                    "Le Reazioni (es. Shield o Counterspell) lanciate fuori dal tuo turno non hanno questa limitazione."
                )
            ),

            // --- AMBIENTE & COPERTURA ---
            RuleReferenceEntry(
                id = "env-cover",
                title = "Copertura (½, ¾ e Totale)",
                englishName = "Cover",
                category = "Ambiente & Copertura",
                summary = "Bonus alla CA e ai Tiri Salvezza su Destrezza dietro ostacoli o creature.",
                bullets = listOf(
                    "Mezza Copertura (½): +2 a CA e TS Destrezza (muretto basso, albero, un'altra creatura in mezzo).",
                    "Tre Quarti di Copertura (¾): +5 a CA e TS Destrezza (feritoia, colonna spessa, saracinesca).",
                    "Copertura Totale: non puoi essere bersagliato direttamente da attacchi o incantesimi (ma gli effetti ad area che girano l'angolo possono colpirti)."
                )
            ),
            RuleReferenceEntry(
                id = "env-light",
                title = "Luce, Oscurità & Scurovisione",
                englishName = "Vision & Light",
                category = "Ambiente & Copertura",
                summary = "Luce fioca = Svantaggio Percezione; Oscurità = Accecato senza Scurovisione.",
                bullets = listOf(
                    "Luce Fioca (oscuramento leggero): Svantaggio alle prove di Saggezza (Percezione) basate sulla vista (-5 Percezione Passiva).",
                    "Oscurità (oscuramento pesante): ti considera effettivamente Accecato verso ciò che vi si trova.",
                    "Scurovisione: vedi nella Luce Fioca come Luce Intensa e nell'Oscurità come Luce Fioca (in bianco e nero, quindi comunque con Svantaggio a Percezione!)."
                )
            ),
            RuleReferenceEntry(
                id = "env-fall-suffocate",
                title = "Caduta, Terreno Difficile & Apnea",
                englishName = "Falling & Suffocating",
                category = "Ambiente & Copertura",
                summary = "1d6 danni ogni 3 m di caduta (max 20d6); Terreno Difficile costa doppio.",
                bullets = listOf(
                    "Caduta: 1d6 danni contundenti ogni 3 m (10 ft.) di caduta, massimo 20d6. Atterri Prono a meno che non eviti i danni.",
                    "Terreno Difficile: ogni metro di movimento costa 1 metro extra (velocità effettiva dimezzata).",
                    "Trattenere il respiro: 1 + mod. Costituzione minuti (min. 30 secondi). Poi sopravvivi mod. COS round (min. 1) prima di scendere a 0 PF."
                )
            ),

            // --- RIPOSI & REGOLE ---
            RuleReferenceEntry(
                id = "rule-concentration",
                title = "Concentrazione sugli Incantesimi",
                englishName = "Concentration",
                category = "Riposi & Regole",
                summary = "Solo 1 incantesimo alla volta; sui danni TS COS CD max(10, danno/2).",
                bullets = listOf(
                    "Puoi mantenere la concentrazione su un solo incantesimo alla volta: lanciarne un secondo interrompe subito il primo.",
                    "Quando subisci danni: effettua un TS Costituzione con CD = 10 oppure metà del danno subito (arrotondato per difetto), quale dei due sia maggiore.",
                    "Perdi automaticamente la concentrazione se diventi Incapacitato o muori."
                )
            ),
            RuleReferenceEntry(
                id = "rule-death-saves",
                title = "Tiri Salvezza contro la Morte",
                englishName = "Death Saving Throws",
                category = "Riposi & Regole",
                summary = "A 0 PF tira 1d20 puro ogni turno: 3 successi = Stabile, 3 fallimenti = Morte.",
                bullets = listOf(
                    "10 o più = 1 Successo • 9 o meno = 1 Fallimento.",
                    "20 Naturale = torni cosciente con 1 PF! • 1 Naturale = 2 Fallimenti.",
                    "Subire danni a 0 PF = 1 Fallimento (2 Fallimenti se è un Colpo Critico, es. attacco da entro 1,5 m).",
                    "Qualsiasi cura azzera subito tutti i successi e fallimenti."
                )
            ),
            RuleReferenceEntry(
                id = "rule-rests",
                title = "Riposo Breve & Riposo Lungo",
                englishName = "Short & Long Rest",
                category = "Riposi & Regole",
                summary = "Breve = 1 ora (Dadi Vita + Pact Magic); Lungo = 8 ore (tutto al massimo).",
                bullets = listOf(
                    "Riposo Breve (almeno 1 ora): puoi spendere Dadi Vita (+ mod. COS ciascuno) per curarti; recupera Pact Magic (Warlock) e risorse da Riposo Breve.",
                    "Riposo Lungo (8 ore, max 1 ogni 24 ore): ripristina tutti i PF, tutti gli Slot Incantesimo, almeno metà dei Dadi Vita massimi e riduce Indebolimento di 1."
                )
            )
        )

        val CLASS_OPTIONS: List<ClassOptionEntry> = listOf(
            // --- INVOCAZIONI OCCULTE (WARLOCK) ---
            ClassOptionEntry("inv-agonizing", "Agonizing Blast (Deflagrazione Agonizzante)", "Invocazioni Occulte", "Eldritch Blast", "Warlock", "Aggiungi il tuo modificatore di Carisma ai danni inflitti da ogni raggio di Eldritch Blast."),
            ClassOptionEntry("inv-repelling", "Repelling Blast (Deflagrazione Respingente)", "Invocazioni Occulte", "Eldritch Blast", "Warlock", "Quando colpisci una creatura con Eldritch Blast, puoi spingerla fino a 3 m (10 ft.) lontano da te in linea retta."),
            ClassOptionEntry("inv-eldritch-mind", "Eldritch Mind (Mente Occulta)", "Invocazioni Occulte", "", "Warlock", "Hai Vantaggio ai Tiri Salvezza su Costituzione per mantenere la Concentrazione su un incantesimo."),
            ClassOptionEntry("inv-devils-sight", "Devil's Sight (Vista del Diavolo)", "Invocazioni Occulte", "", "Warlock", "Vedi normalmente nell'oscurità, sia normale che magica, fino a una distanza di 36 m (120 ft.)."),
            ClassOptionEntry("inv-book-ancient", "Book of Ancient Secrets (Libro degli Antichi Segreti)", "Invocazioni Occulte", "Patto del Tomo", "Warlock", "Trascrivi nel Libro delle Ombre 2 incantesimi rituali di 1° livello di qualsiasi classe e puoi aggiungere qualsiasi altro rituale che trovi."),
            ClassOptionEntry("inv-mask-many-faces", "Mask of Many Faces (Maschera dai Mille Volti)", "Invocazioni Occulte", "", "Warlock", "Puoi lanciare Disguise Self (Camuffare Se Stesso) a volontà, senza spendere slot incantesimo."),
            ClassOptionEntry("inv-misty-visions", "Misty Visions (Visioni Nebbiose)", "Invocazioni Occulte", "", "Warlock", "Puoi lanciare Silent Image (Immagine Silenziosa) a volontà, senza spendere slot incantesimo né componenti materiali."),
            ClassOptionEntry("inv-eldritch-sight", "Eldritch Sight (Vista Occulta)", "Invocazioni Occulte", "", "Warlock", "Puoi lanciare Detect Magic (Individuazione del Magico) a volontà, senza spendere slot incantesimo."),
            ClassOptionEntry("inv-eyes-rune-keeper", "Eyes of the Rune Keeper (Occhi del Custode delle Rune)", "Invocazioni Occulte", "", "Warlock", "Puoi leggere qualsiasi forma di scrittura."),
            ClassOptionEntry("inv-armor-shadows", "Armor of Shadows (Armatura delle Ombre)", "Invocazioni Occulte", "", "Warlock", "Puoi lanciare Mage Armor (Armatura Magica) su te stesso a volontà senza slot né componenti materiali (CA = 13 + DES)."),
            ClassOptionEntry("inv-fiendish-vigor", "Fiendish Vigor (Vigore Immondo)", "Invocazioni Occulte", "", "Warlock", "Puoi lanciare False Life (Vita Falsata) su te stesso a volontà come incantesimo di 1° livello senza slot né componenti materiali."),
            ClassOptionEntry("inv-grasp-hadar", "Grasp of Hadar (Stretta di Hadar)", "Invocazioni Occulte", "Eldritch Blast", "Warlock", "Una volta per turno, quando colpisci una creatura con Eldritch Blast, puoi tirarla fino a 3 m (10 ft.) verso di te."),
            ClassOptionEntry("inv-lance-lethargy", "Lance of Lethargy (Lancia del Letargo)", "Invocazioni Occulte", "Eldritch Blast", "Warlock", "Una volta per turno, quando colpisci una creatura con Eldritch Blast, riduci la sua velocità di 3 m (10 ft.) fino alla fine del tuo prossimo turno."),
            ClassOptionEntry("inv-eldritch-spear", "Eldritch Spear (Lancia Occulta)", "Invocazioni Occulte", "Eldritch Blast", "Warlock", "La gittata di Eldritch Blast diventa 90 m (300 ft.)."),
            ClassOptionEntry("inv-voice-chain", "Voice of the Chain Master (Voce del Maestro delle Catene)", "Invocazioni Occulte", "Patto della Catena", "Warlock", "Comunichi telepaticamente con il tuo famiglio e percepisci attraverso i suoi sensi a qualsiasi distanza sullo stesso piano di esistenza."),
            ClassOptionEntry("inv-thirsting-blade", "Thirsting Blade (Lama Assetata)", "Invocazioni Occulte", "5° liv., Patto della Lama", "Warlock", "Puoi attaccare due volte invece di una quando usi l'azione Attacco con la tua arma del patto."),
            ClassOptionEntry("inv-eldritch-smite", "Eldritch Smite (Punizione Occulta)", "Invocazioni Occulte", "5° liv., Patto della Lama", "Warlock", "Una volta per turno quando colpisci con l'arma del patto, spendi uno slot Warlock per infliggere 1d8 + 1d8/liv. slot danni da forza extra e buttare Prono un bersaglio Enorme o più piccolo."),
            ClassOptionEntry("inv-sculptor-flesh", "Sculptor of Flesh (Scultore della Carne)", "Invocazioni Occulte", "7° liv.", "Warlock", "Puoi lanciare Polymorph (Metamorfosi) una volta spendendo uno slot Warlock; recuperi l'uso dopo un Riposo Lungo."),
            ClassOptionEntry("inv-tomb-levistus", "Tomb of Levistus (Tomba di Levistus)", "Invocazioni Occulte", "5° liv.", "Warlock", "Reazione quando subisci danni: ti avvolgi nel ghiaccio ottenendo 10 PF temporanei per livello da Warlock (assorbono il danno scatenante), vulnerabilità al fuoco e velocità 0 fino a fine turno."),
            ClassOptionEntry("inv-ascendant-step", "Ascendant Step (Passo Ascendente)", "Invocazioni Occulte", "9° liv.", "Warlock", "Puoi lanciare Levitate (Levitazione) su te stesso a volontà senza slot né componenti materiali."),

            // --- METAMAGIA (STREGONE) ---
            ClassOptionEntry("meta-twinned", "Twinned Spell (Incantesimo Raddoppiato)", "Metamagia", "Costo: liv. inc. SP (1 per trucchetto)", "Stregone", "Quando lanci un incantesimo che bersaglia una sola creatura (non Incantatore), spendi Punti Stregoneria pari al livello dell'incantesimo per colpire una seconda creatura entro gittata."),
            ClassOptionEntry("meta-quickened", "Quickened Spell (Incantesimo Rapido)", "Metamagia", "Costo: 2 SP", "Stregone", "Quando lanci un incantesimo con tempo di lancio 1 Azione, spendi 2 SP per cambiarlo in 1 Azione Bonus."),
            ClassOptionEntry("meta-subtle", "Subtle Spell (Incantesimo Celato)", "Metamagia", "Costo: 1 SP", "Stregone", "Spendi 1 SP per lanciare un incantesimo senza componenti Verbali o Somatiche (impossibile da contrastare con Counterspell!)."),
            ClassOptionEntry("meta-careful", "Careful Spell (Incantesimo Accorto)", "Metamagia", "Costo: 1 SP", "Stregone", "Spendi 1 SP e scegli fino a mod. CAR creature (min. 1): superano automaticamente il TS del tuo incantesimo."),
            ClassOptionEntry("meta-empowered", "Empowered Spell (Incantesimo Potenziato)", "Metamagia", "Costo: 1 SP", "Stregone", "Quando tiri i danni di un incantesimo, spendi 1 SP per ritirare fino a mod. CAR dadi di danno (puoi combinarlo con altre Metamagie)."),
            ClassOptionEntry("meta-heightened", "Heightened Spell (Incantesimo Intensificato)", "Metamagia", "Costo: 3 SP", "Stregone", "Spendi 3 SP per imporre Svantaggio al primo Tiro Salvezza di un bersaglio contro l'incantesimo."),
            ClassOptionEntry("meta-extended", "Extended Spell (Incantesimo Esteso)", "Metamagia", "Costo: 1 SP", "Stregone", "Raddoppi la durata di un incantesimo che dura almeno 1 minuto (fino a un massimo di 24 ore)."),
            ClassOptionEntry("meta-distant", "Distant Spell (Incantesimo Distante)", "Metamagia", "Costo: 1 SP", "Stregone", "Raddoppi la gittata di un incantesimo (se è Contatto diventa 9 m / 30 ft.)."),
            ClassOptionEntry("meta-transmuted", "Transmuted Spell (Incantesimo Trasmutato)", "Metamagia", "Costo: 1 SP", "Stregone", "Cambi il tipo di danno dell'incantesimo tra Acido, Freddo, Fuoco, Fulmine, Veleno o Tuono."),
            ClassOptionEntry("meta-seeking", "Seeking Spell (Incantesimo Cercatore)", "Metamagia", "Costo: 2 SP", "Stregone", "Se manchi un tiro per colpire con un incantesimo, spendi 2 SP per ritirare il d20 (combinabile con altre Metamagie)."),

            // --- TALENTI (FEATS) ---
            ClassOptionEntry("feat-war-caster", "War Caster (Incantatore da Guerra)", "Talenti", "Capacità di lanciare almeno 1 incantesimo", "Talento", "1) Vantaggio ai TS COS per Concentrazione sui danni; 2) puoi fare componenti Somatiche con armi/scudo in mano; 3) puoi lanciare un incantesimo a bersaglio singolo (1A) come Attacco di Opportunità."),
            ClassOptionEntry("feat-alert", "Alert (Allerta)", "Talenti", "", "Talento", "+5 a Iniziativa, non puoi essere Sorpreso finché sei cosciente e le creature che non vedi non ottengono Vantaggio ai tiri per colpire contro di te."),
            ClassOptionEntry("feat-lucky", "Lucky (Fortunato)", "Talenti", "", "Talento", "Hai 3 Punti Fortuna per Riposo Lungo: tira un d20 extra su un tuo attacco/prova/TS (o su un attacco contro di te) e scegli quale risultato usare."),
            ClassOptionEntry("feat-resilient", "Resilient (Resiliente)", "Talenti", "", "Talento", "+1 a una caratteristica a scelta e ottieni Competenza nei Tiri Salvezza di quella caratteristica (molto usato su COS per incantatori!)."),
            ClassOptionEntry("feat-tough", "Tough (Robusto)", "Talenti", "", "Talento", "I tuoi PF Massimi aumentano subito di 2 × il tuo livello attuale, e di +2 extra ogni volta che sali di livello."),
            ClassOptionEntry("feat-fey-touched", "Fey Touched (Toccato dai Folletti)", "Talenti", "", "Talento", "+1 a INT/SAG/CAR; impari Misty Step + un incantesimo di 1° liv. di Divinazione o Ammaliamento (1 lancio gratis/Riposo Lungo + lanciabili con slot)."),
            ClassOptionEntry("feat-telekinetic", "Telekinetic (Telecinetico)", "Talenti", "", "Talento", "+1 a INT/SAG/CAR; impari Mage Hand invisibile (+9 m se già nota); Azione Bonus: spingi/tiri una creatura entro 9 m di 1,5 m (TS FOR)."),
            ClassOptionEntry("feat-metamagic-adept", "Metamagic Adept (Adepto della Metamagia)", "Talenti", "Incantatore", "Talento", "Impari 2 opzioni di Metamagia e ottieni 2 Punti Stregoneria extra (recuperati al Riposo Lungo)."),
            ClassOptionEntry("feat-eldritch-adept", "Eldritch Adept (Adepto Occulto)", "Talenti", "Incantatore", "Talento", "Impari 1 Invocazione Occulta da Warlock (senza prerequisiti a meno che tu non sia Warlock)."),
            ClassOptionEntry("feat-sentinel", "Sentinel (Sentinella)", "Talenti", "", "Talento", "Colpire con Attacco di Opportunità azzera la velocità del bersaglio; colpisci anche chi usa Disimpegno; Reazione per attaccare un nemico entro 1,5 m che colpisce un alleato."),
            ClassOptionEntry("feat-gwm", "Great Weapon Master (Maestro d'Armi Possenti)", "Talenti", "", "Talento", "Critico o uccisione in mischia = 1 attacco extra come Azione Bonus; con arma Pesante puoi scegliere -5 al colpire per +10 ai danni."),
            ClassOptionEntry("feat-sharpshooter", "Sharpshooter (Tiratore Scelto)", "Talenti", "", "Talento", "Nessuno svantaggio a lunga gittata, ignori copertura ½ e ¾, puoi scegliere -5 al colpire per +10 ai danni con armi a distanza."),
            ClassOptionEntry("feat-polearm", "Polearm Master (Maestro d'Armi su Asta)", "Talenti", "", "Talento", "Azione Bonus per colpire con l'estremità (1d4 contundente); Attacco di Opportunità quando un nemico ENTRA nella tua portata."),
            ClassOptionEntry("feat-mobile", "Mobile (Mobile)", "Talenti", "", "Talento", "+3 m (10 ft.) alla velocità; Scatto ignora terreno difficile; una creatura che attacchi in mischia non può farti Attacchi di Opportunità in quel turno."),

            // --- STILI DI COMBATTIMENTO ---
            ClassOptionEntry("fs-defense", "Defense (Difesa)", "Stili di Combattimento", "Indossare armatura", "Combattente", "Mentre indossi un'armatura ottieni un bonus di +1 alla Classe Armatura."),
            ClassOptionEntry("fs-dueling", "Dueling (Duellare)", "Stili di Combattimento", "Arma a 1 mano, nessuna altra arma", "Combattente", "Ottieni +2 ai tiri per i danni quando impugni un'arma da mischia in una mano e nessuna altra arma."),
            ClassOptionEntry("fs-archery", "Archery (Tiro con l'Arco)", "Stili di Combattimento", "Armi a distanza", "Combattente", "Ottieni un bonus di +2 ai tiri per colpire effettuati con armi a distanza."),
            ClassOptionEntry("fs-gwf", "Great Weapon Fighting (Combattere con Armi Possenti)", "Stili di Combattimento", "Arma a 2 mani / Versatile", "Combattente", "Quando ottieni 1 o 2 su un dado di danno di un'arma da mischia impugnata a due mani, puoi ritirare il dado una volta."),
            ClassOptionEntry("fs-twf", "Two-Weapon Fighting (Combattere con Due Armi)", "Stili di Combattimento", "Due armi leggere", "Combattente", "Quando combatti con due armi, puoi aggiungere il modificatore di caratteristica anche ai danni del secondo attacco."),
            ClassOptionEntry("fs-protection", "Protection (Protezione)", "Stili di Combattimento", "Scudo", "Combattente", "Reazione: quando un nemico attacca un alleato entro 1,5 m da te, gli imponi Svantaggio al tiro per colpire."),
            ClassOptionEntry("fs-blind", "Blind Fighting (Combattere alla Cieca)", "Stili di Combattimento", "", "Combattente", "Ottieni Vista Cieca (Blindsight) entro 3 m (10 ft.): vedi creature invisibili o nell'oscurità magica in quel raggio."),
            ClassOptionEntry("fs-interception", "Interception (Intercettare)", "Stili di Combattimento", "Arma o scudo", "Combattente", "Reazione: riduci di 1d10 + Bonus Competenza il danno subito da un alleato colpito entro 1,5 m da te."),

            // --- MANOVRE (MAESTRO DI BATTAGLIA) ---
            ClassOptionEntry("man-precision", "Precision Attack (Attacco Preciso)", "Manovre", "Dado Superiorità", "Guerriero", "Aggiungi il Dado di Superiorità a un tiro per colpire con arma (puoi decidere dopo aver visto il d20)."),
            ClassOptionEntry("man-trip", "Trip Attack (Attacco Sbilanciante)", "Manovre", "Dado Superiorità", "Guerriero", "Aggiungi il Dado di Superiorità ai danni; un bersaglio Grande o più piccolo supera TS FOR o cade Prono."),
            ClassOptionEntry("man-menacing", "Menacing Attack (Attacco Minaccioso)", "Manovre", "Dado Superiorità", "Guerriero", "Aggiungi il Dado di Superiorità ai danni; il bersaglio supera TS SAG o è Spaventato da te fino a fine del tuo prossimo turno."),
            ClassOptionEntry("man-riposte", "Riposte (Risposta)", "Manovre", "Reazione, Dado Superiorità", "Guerriero", "Quando un nemico ti manca in mischia, usa la Reazione per fare un attacco in mischia aggiungendo il Dado di Superiorità ai danni."),
            ClassOptionEntry("man-pushing", "Pushing Attack (Attacco Spingente)", "Manovre", "Dado Superiorità", "Guerriero", "Aggiungi il Dado di Superiorità ai danni; un bersaglio Grande o più piccolo supera TS FOR o viene spinto di 4,5 m (15 ft.)."),
            ClassOptionEntry("man-disarming", "Disarming Attack (Attacco Disarmante)", "Manovre", "Dado Superiorità", "Guerriero", "Aggiungi il Dado di Superiorità ai danni; il bersaglio supera TS FOR o lascia cadere un oggetto che impugna."),
            ClassOptionEntry("man-parry", "Parry (Parata)", "Manovre", "Reazione, Dado Superiorità", "Guerriero", "Quando subisci danni in mischia, usa la Reazione per ridurre il danno di 1 Dado di Superiorità + mod. Destrezza."),
            ClassOptionEntry("man-rally", "Rally (Incoraggiare)", "Manovre", "Azione Bonus, Dado Superiorità", "Guerriero", "Un alleato che può vederti o sentirti ottiene PF temporanei pari a 1 Dado di Superiorità + mod. Carisma.")
        )
    }
}
