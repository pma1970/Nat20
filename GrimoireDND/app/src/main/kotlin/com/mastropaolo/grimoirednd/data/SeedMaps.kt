package com.mastropaolo.grimoirednd.data

import com.mastropaolo.grimoirednd.model.MapPin
import com.mastropaolo.grimoirednd.model.WorldMapEntry

enum class LandmarkKind {
    METROPOLIS,
    CITY,
    TOWN,
    REGION,
    SEA,
    LANDMARK
}

data class MapLandmark(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val normX: Float,
    val normY: Float,
    val kind: LandmarkKind
)

data class MapPoly(
    val points: List<Pair<Float, Float>>,
    val closed: Boolean = true
)

data class BuiltInMapSpec(
    val key: String,
    val aspectRatio: Float, // width / height
    val landMasses: List<MapPoly>,
    val forests: List<MapPoly>,
    val deserts: List<MapPoly>,
    val mountains: List<Pair<Float, Float>>,
    val rivers: List<MapPoly>,
    val roads: List<MapPoly>,
    val landmarks: List<MapLandmark>
)

object SeedMaps {
    const val KEY_FAERUN = "forgotten_realms_faerun"
    const val KEY_SWORD_COAST = "forgotten_realms_sword_coast"
    const val LEGACY_KEY_FAERUN_ILLUSTRATED = "forgotten_realms_faerun_illustrated"

    fun assetPathFor(key: String?): String? = null

    fun defaultMaps(): List<WorldMapEntry> = listOf(
        WorldMapEntry(
            id = "map-fr-faerun",
            name = "Faerûn (Atlante Dettagliato)",
            regionSubtitle = "Forgotten Realms • Atlante Continentale (40 luoghi, zoom 12×)",
            builtInKey = KEY_FAERUN,
            pins = listOf(
                MapPin(
                    id = "pin-party-faerun",
                    title = "Gruppo (Waterdeep)",
                    note = "Posizione attuale del gruppo sul continente del Faerûn. Tieni premuto ovunque per spostare qui il gruppo o aggiungere un pin.",
                    normX = 0.238f,
                    normY = 0.415f,
                    isPartyLocation = true
                )
            )
        ),
        WorldMapEntry(
            id = "map-fr-sword-coast",
            name = "Costa della Spada (Dettagliata)",
            regionSubtitle = "Forgotten Realms • Costa della Spada & Il Nord (32 luoghi, zoom 12×)",
            builtInKey = KEY_SWORD_COAST,
            pins = listOf(
                MapPin(
                    id = "pin-party-sc",
                    title = "Gruppo (Waterdeep)",
                    note = "Tieni premuto in qualsiasi punto della mappa per spostare qui il gruppo o aggiungere un segnaposto.",
                    normX = 0.475f,
                    normY = 0.505f,
                    isPartyLocation = true
                )
            )
        )
    )

    fun specFor(key: String?): BuiltInMapSpec? = when (key) {
        KEY_FAERUN -> faerunSpec
        KEY_SWORD_COAST -> swordCoastSpec
        else -> null
    }

    fun searchableLandmarksFor(key: String?): List<MapLandmark> = when (key) {
        KEY_FAERUN -> faerunSpec.landmarks
        KEY_SWORD_COAST -> swordCoastSpec.landmarks
        else -> emptyList()
    }

    // Detailed Continental Atlas of Faerûn (Forgotten Realms) — 40 interactive landmarks
    private val faerunSpec = BuiltInMapSpec(
        key = KEY_FAERUN,
        aspectRatio = 1.42f,
        landMasses = listOf(
            // Main Faerûn continent with detailed bays, peninsulas and northern glacier edge
            MapPoly(
                listOf(
                    0.16f to 0.06f, 0.34f to 0.05f, 0.56f to 0.04f, 0.78f to 0.06f, 0.95f to 0.08f,
                    0.96f to 0.30f, 0.95f to 0.52f, 0.96f to 0.76f, 0.87f to 0.84f, 0.76f to 0.87f,
                    0.66f to 0.89f, 0.58f to 0.85f, 0.50f to 0.87f, 0.44f to 0.80f, 0.39f to 0.74f,
                    0.32f to 0.73f, 0.25f to 0.71f, 0.22f to 0.65f, 0.26f to 0.60f, 0.24f to 0.54f,
                    0.26f to 0.49f, 0.22f to 0.43f, 0.21f to 0.36f, 0.20f to 0.29f, 0.19f to 0.21f,
                    0.16f to 0.14f
                )
            ),
            // Chult peninsula (South-West jungle peninsula)
            MapPoly(
                listOf(0.21f to 0.76f, 0.33f to 0.75f, 0.37f to 0.83f, 0.35f to 0.91f, 0.26f to 0.95f, 0.19f to 0.88f, 0.18f to 0.81f)
            ),
            // Evermeet (Far West Elven Island)
            MapPoly(
                listOf(0.045f to 0.38f, 0.095f to 0.36f, 0.11f to 0.415f, 0.085f to 0.45f, 0.045f to 0.43f)
            ),
            // Moonshae Isles (North & South islands)
            MapPoly(
                listOf(0.14f to 0.49f, 0.175f to 0.48f, 0.185f to 0.53f, 0.15f to 0.54f)
            ),
            MapPoly(
                listOf(0.165f to 0.545f, 0.198f to 0.535f, 0.205f to 0.575f, 0.17f to 0.585f)
            ),
            // Lantan (Island of Gnomes & Artificers, North of Chult)
            MapPoly(
                listOf(0.19f to 0.715f, 0.22f to 0.71f, 0.225f to 0.74f, 0.195f to 0.745f)
            ),
            // Nelanther Isles (Pirate archipelago off Tethyr/Amn)
            MapPoly(
                listOf(0.185f to 0.625f, 0.212f to 0.62f, 0.215f to 0.645f, 0.19f to 0.65f)
            ),
            // Pirate Isles inside Sea of Fallen Stars
            MapPoly(
                listOf(0.585f to 0.505f, 0.61f to 0.50f, 0.615f to 0.525f, 0.59f to 0.53f)
            )
        ),
        forests = listOf(
            // Lurkwood & Cold Wood (North)
            MapPoly(listOf(0.24f to 0.17f, 0.32f to 0.16f, 0.33f to 0.22f, 0.25f to 0.23f)),
            // High Forest (Central West)
            MapPoly(listOf(0.30f to 0.30f, 0.38f to 0.29f, 0.39f to 0.39f, 0.31f to 0.39f)),
            // Cormanthor / Dalelands woods
            MapPoly(listOf(0.51f to 0.35f, 0.59f to 0.34f, 0.60f to 0.425f, 0.52f to 0.43f)),
            // Forest of Tethir & Wealdath (South-West)
            MapPoly(listOf(0.25f to 0.60f, 0.31f to 0.59f, 0.32f to 0.64f, 0.26f to 0.65f)),
            // Chondalwood (South of Vilhon Reach)
            MapPoly(listOf(0.49f to 0.64f, 0.60f to 0.63f, 0.61f to 0.70f, 0.50f to 0.70f)),
            // Yuirwood (Aglarond peninsula)
            MapPoly(listOf(0.68f to 0.46f, 0.735f to 0.455f, 0.74f to 0.515f, 0.685f to 0.515f)),
            // Chult Jungles
            MapPoly(listOf(0.21f to 0.79f, 0.33f to 0.78f, 0.34f to 0.91f, 0.22f to 0.91f))
        ),
        deserts = listOf(
            // Great Glacier / Reghed Ice Sheet (Far North-Center)
            MapPoly(listOf(0.46f to 0.06f, 0.64f to 0.06f, 0.63f to 0.15f, 0.47f to 0.15f)),
            // Anauroch Great Desert
            MapPoly(listOf(0.41f to 0.18f, 0.54f to 0.17f, 0.55f to 0.35f, 0.42f to 0.36f)),
            // Calim Desert (Calimshan)
            MapPoly(listOf(0.24f to 0.65f, 0.33f to 0.64f, 0.34f to 0.71f, 0.25f to 0.71f)),
            // Raurin / Dust Desert (Far South-East)
            MapPoly(listOf(0.80f to 0.61f, 0.91f to 0.59f, 0.92f to 0.74f, 0.81f to 0.74f)),
            // The Shaar (Great Southern Plains)
            MapPoly(listOf(0.42f to 0.72f, 0.57f to 0.71f, 0.58f to 0.78f, 0.44f to 0.78f))
        ),
        mountains = listOf(
            // Spine of the World (North-West)
            0.20f to 0.15f, 0.25f to 0.15f, 0.30f to 0.15f, 0.36f to 0.16f,
            // Nether Mountains
            0.39f to 0.25f, 0.41f to 0.29f,
            // Earthspur & Galena Mountains (Vaasa / Damara)
            0.61f to 0.19f, 0.65f to 0.21f, 0.69f to 0.23f, 0.64f to 0.26f,
            // Storm Horns & Sunset Mountains (Cormyr / Western Heartlands)
            0.39f to 0.45f, 0.42f to 0.48f, 0.45f to 0.43f,
            // Cloud Peaks (Amn)
            0.28f to 0.56f, 0.32f to 0.57f,
            // Orsraun & Dragon Coast peaks
            0.46f to 0.55f, 0.50f to 0.57f,
            // Plateau of Thay & Sunrise Mountains
            0.76f to 0.40f, 0.80f to 0.41f, 0.83f to 0.45f, 0.78f to 0.47f, 0.86f to 0.39f,
            // Mulhorand / Dragonsword Mountains
            0.74f to 0.60f, 0.78f to 0.62f,
            // Halruaan & Toadsquat Mountains (South)
            0.54f to 0.79f, 0.59f to 0.78f, 0.64f to 0.79f, 0.69f to 0.80f,
            // Peaks of Flame (Chult)
            0.26f to 0.88f, 0.30f to 0.89f
        ),
        rivers = listOf(
            // Sea of Fallen Stars (Inner Sea — drawn as closed inland sea)
            MapPoly(
                listOf(
                    0.47f to 0.48f, 0.55f to 0.44f, 0.65f to 0.44f, 0.72f to 0.49f,
                    0.71f to 0.57f, 0.67f to 0.63f, 0.59f to 0.61f, 0.52f to 0.61f,
                    0.46f to 0.58f, 0.44f to 0.53f
                ),
                closed = true
            ),
            // Moonsea (North-Central inland sea)
            MapPoly(
                listOf(0.55f to 0.28f, 0.63f to 0.27f, 0.65f to 0.325f, 0.57f to 0.335f),
                closed = true
            ),
            // Lake of Steam (South-West inland sea)
            MapPoly(
                listOf(0.35f to 0.68f, 0.41f to 0.67f, 0.42f to 0.71f, 0.36f to 0.715f),
                closed = true
            ),
            // River Dessarin (North -> Waterdeep)
            MapPoly(listOf(0.35f to 0.24f, 0.31f to 0.32f, 0.27f to 0.38f, 0.24f to 0.42f), closed = false),
            // River Chionthar (Heartlands -> Baldur's Gate)
            MapPoly(listOf(0.39f to 0.50f, 0.33f to 0.51f, 0.27f to 0.52f), closed = false),
            // River Lis / Ashaba (Moonsea -> Sea of Fallen Stars)
            MapPoly(listOf(0.58f to 0.33f, 0.57f to 0.39f, 0.56f to 0.44f), closed = false),
            // River Alamber (Mulhorand)
            MapPoly(listOf(0.75f to 0.69f, 0.72f to 0.64f, 0.69f to 0.60f), closed = false)
        ),
        roads = listOf(
            // Coast Way / Trade Way (Luskan -> Neverwinter -> Waterdeep -> Baldur's Gate -> Athkatla -> Calimport)
            MapPoly(
                listOf(0.21f to 0.23f, 0.22f to 0.30f, 0.24f to 0.41f, 0.26f to 0.52f, 0.27f to 0.60f, 0.27f to 0.68f),
                closed = false
            ),
            // Northern Trade Route (Waterdeep -> Silverymoon -> Vaasa / Damara)
            MapPoly(
                listOf(0.24f to 0.41f, 0.32f to 0.31f, 0.35f to 0.23f, 0.48f to 0.20f, 0.66f to 0.24f),
                closed = false
            ),
            // Golden Way (Cormyr -> Sembia -> Thesk -> Thay -> East)
            MapPoly(
                listOf(0.46f to 0.45f, 0.53f to 0.44f, 0.64f to 0.39f, 0.72f to 0.38f, 0.80f to 0.43f, 0.90f to 0.42f),
                closed = false
            ),
            // Heartlands & Southern Route (Baldur's Gate -> Cormyr -> Westgate -> Vilhon -> Halruaa)
            MapPoly(
                listOf(0.27f to 0.52f, 0.37f to 0.49f, 0.46f to 0.45f, 0.48f to 0.56f, 0.52f to 0.63f, 0.58f to 0.74f, 0.61f to 0.82f),
                closed = false
            )
        ),
        landmarks = listOf(
            // Metropolises (always visible)
            MapLandmark("fr-waterdeep", "Waterdeep", "Città degli Splendori", "Cuore mercantile, politico e arcano della Costa della Spada, governato dai Lord Mascherati.", 0.238f, 0.415f, LandmarkKind.METROPOLIS),
            MapLandmark("fr-neverwinter", "Neverwinter", "Gioiello del Nord", "Città portuale costiera risorta dopo l'eruzione del Monte Hotenow.", 0.220f, 0.305f, LandmarkKind.METROPOLIS),
            MapLandmark("fr-silverymoon", "Silverymoon", "Gemma del Nord", "Capitale culturale e magica delle Marche d'Argento lungo il fiume Rauvin.", 0.345f, 0.230f, LandmarkKind.METROPOLIS),
            MapLandmark("fr-baldurs", "Baldur's Gate", "Porta di Baldur", "Grande città-stato portuale sul Chionthar, patria del Pugno Fiammante e di intrighi mercantili.", 0.268f, 0.520f, LandmarkKind.METROPOLIS),
            MapLandmark("fr-amn", "Athkatla (Amn)", "Città delle Monete", "Capitale dell'Amn, potenza commerciale controllata dai Maghi Incappucciati.", 0.272f, 0.595f, LandmarkKind.METROPOLIS),
            MapLandmark("fr-calimshan", "Calimport", "Calimshan", "Antica metropoli desertica di pascià, geni, gilde e spezie sul Mare Splendente.", 0.278f, 0.688f, LandmarkKind.METROPOLIS),
            MapLandmark("fr-cormyr", "Suzail (Cormyr)", "Regno della Foresta", "Capitale del Cormyr, monarchia feudale dei Draghi Purpurei e dei Maghi da Guerra.", 0.468f, 0.452f, LandmarkKind.METROPOLIS),

            // Major Cities (visible from 1.35x zoom)
            MapLandmark("fr-luskan", "Luskan", "Città delle Vele", "Porto settentrionale dominato dai Capitani Supremi e dalla Torre Ospite della Confraternita Arcana.", 0.205f, 0.232f, LandmarkKind.CITY),
            MapLandmark("fr-mirabar", "Mirabar", "Città Mineraria", "Ricca roccaforte di nani e umani ai piedi della Spina del Mondo.", 0.262f, 0.215f, LandmarkKind.CITY),
            MapLandmark("fr-elturel", "Elturel", "Elturgard", "Città santa degli Hellriders lungo il fiume Chionthar.", 0.322f, 0.515f, LandmarkKind.CITY),
            MapLandmark("fr-zhentil", "Zhentil Keep", "Mare della Luna", "Storica roccaforte della Rete Nera (Zhentarim) sulla riva occidentale del Mare della Luna.", 0.562f, 0.305f, LandmarkKind.CITY),
            MapLandmark("fr-phlan", "Phlan", "Mare della Luna", "Città di frontiera più volte distrutta e ricostruita sulla sponda nord del Mare della Luna.", 0.618f, 0.285f, LandmarkKind.CITY),
            MapLandmark("fr-sembia", "Selgaunt (Sembia)", "Nazione Mercantile", "Ricca città portuale della Sembia sulla costa nord del Mare delle Stelle Cadute.", 0.545f, 0.448f, LandmarkKind.CITY),
            MapLandmark("fr-westgate", "Westgate", "Costa del Drago", "Città libera di mercanti, pirati e gilde segrete affacciata sulla Baia del Drago.", 0.482f, 0.558f, LandmarkKind.CITY),
            MapLandmark("fr-hlondeth", "Hlondeth (Vilhon)", "Golfo di Vilhon", "Antica città-stato governata da una casata yuan-ti nel Golfo di Vilhon.", 0.525f, 0.625f, LandmarkKind.CITY),
            MapLandmark("fr-chult", "Port Nyanzaru", "Penisola di Chult", "Vivace porto dei Principi Mercanti all'ingresso delle giungle primordiali di Chult.", 0.268f, 0.788f, LandmarkKind.CITY),
            MapLandmark("fr-thay", "Eltabbar (Thay)", "Maghi Rossi", "Capitale della magocrazia del Thay, dominata dagli Zulkir e dalle loro enclave.", 0.795f, 0.448f, LandmarkKind.CITY),
            MapLandmark("fr-mulhorand", "Skuld (Mulhorand)", "Antico Impero", "Città delle piramidi, dei templi e dei discendenti delle antiche divinità.", 0.745f, 0.665f, LandmarkKind.CITY),
            MapLandmark("fr-halruaa", "Halarahh (Halruaa)", "Regno delle Aeronavi", "Capitale arcana protetta da montagne e celebre per le sue navi volanti.", 0.608f, 0.832f, LandmarkKind.CITY),
            MapLandmark("fr-damara", "Heliogabalus (Damara)", "Terre Fredde", "Capitale del regno settentrionale di Damara tra le Montagne Galena e Impiltur.", 0.678f, 0.245f, LandmarkKind.CITY),
            MapLandmark("fr-thesk", "Telflamm (Thesk)", "Porta d'Oriente", "Porto nevralgico della Via Dorata verso il Kara-Tur, segnato dai Maestri delle Ombre.", 0.715f, 0.392f, LandmarkKind.CITY),

            // Iconic Landmarks & Strongholds (visible from 1.35x zoom)
            MapLandmark("fr-candlekeep", "Candlekeep", "Fortezza-Biblioteca", "La più grande biblioteca del Faerûn, arroccata su una scogliera sul Mare delle Spade.", 0.258f, 0.562f, LandmarkKind.LANDMARK),
            MapLandmark("fr-evermeet", "Evermeet", "Isola degli Elfi", "L'isola leggendaria a occidente, rifugio sacro del popolo elfico nel Mare Senza Tracce.", 0.078f, 0.405f, LandmarkKind.LANDMARK),
            MapLandmark("fr-lantan", "Lantan", "Isola degli Artefici", "Patria degli gnomi inventori, polvere da sparo e meraviglie meccaniche di Gond.", 0.207f, 0.728f, LandmarkKind.LANDMARK),
            MapLandmark("fr-shadowdale", "Shadowdale", "Le Valli (Dalelands)", "Celebre valle rurale dimora dell'arcimago Elminster, ai margini di Cormanthor.", 0.548f, 0.388f, LandmarkKind.LANDMARK),
            MapLandmark("fr-adbar", "Citadel Adbar", "Fortezza Nanica", "Inespugnabile cittadella sotterranea dei nani dello scudo nel Profondo Nord.", 0.398f, 0.192f, LandmarkKind.LANDMARK),
            MapLandmark("fr-mythdrannor", "Myth Drannor", "Rovine Elfiche", "Antica città elfica di magia perduta nascosta nel cuore del bosco di Cormanthor.", 0.568f, 0.372f, LandmarkKind.LANDMARK),

            // Towns / Secondary sites (visible from 1.9x zoom)
            MapLandmark("fr-tethyr", "Darromar (Tethyr)", "Regno del Tethyr", "Capitale del regno del Tethyr tra Amn e Calimshan.", 0.285f, 0.635f, LandmarkKind.TOWN),
            MapLandmark("fr-impiltur", "Lyrabar (Impiltur)", "Costa Nord-Est", "Città costiera del regno di Impiltur sul Mare delle Stelle Cadute.", 0.665f, 0.355f, LandmarkKind.TOWN),
            MapLandmark("fr-chessenta", "Cimbar (Chessenta)", "Terre degli Eroi", "Città-stato di filosofi, gladiatori e dragoni sul Mare di Alamber.", 0.662f, 0.652f, LandmarkKind.TOWN),

            // Regions (always visible in italic subtle serif)
            MapLandmark("fr-icewind", "Icewind Dale", "Estremo Nord", "Tundra ghiacciata oltre la Spina del Mondo, dimora delle Dieci Città e delle tribù Reghed.", 0.228f, 0.115f, LandmarkKind.REGION),
            MapLandmark("fr-glacier", "Grande Ghiacciaio", "Reghed & Vaasa", "Immensa distesa di ghiacci perenni che separa il Nord dalle Terre Fredde.", 0.545f, 0.105f, LandmarkKind.REGION),
            MapLandmark("fr-anauroch", "Deserto di Anauroch", "Grande Deserto", "Sconfinato deserto che cela le rovine dell'antico impero volante di Netheril.", 0.478f, 0.265f, LandmarkKind.REGION),
            MapLandmark("fr-moonsea", "Mare della Luna", "Moonsea", "Regione aspra e pericolosa: Zhentil Keep, Phlan, Hillsfar e Mulmaster.", 0.600f, 0.305f, LandmarkKind.REGION),
            MapLandmark("fr-moonshae", "Isole Moonshae", "Arcipelago Occidentale", "Isole selvagge di clan Ffolk, druidi e antiche forze fatate.", 0.168f, 0.535f, LandmarkKind.REGION),
            MapLandmark("fr-aglarond", "Aglarond", "Bosco di Yuirwood", "Regno di mezzelfi e maghi che da secoli resiste agli assalti dei Maghi Rossi di Thay.", 0.712f, 0.485f, LandmarkKind.REGION),
            MapLandmark("fr-rashemen", "Rashemen", "Terra dei Berserker", "Nazione fiera protetta dalle Streghe Wychlaran e dagli spiriti della natura.", 0.818f, 0.320f, LandmarkKind.REGION),
            MapLandmark("fr-shaar", "Pianure dello Shaar", "Savana Meridionale", "Vaste praterie percorse da tribù nomadi, leoni e carovane verso Halruaa.", 0.495f, 0.745f, LandmarkKind.REGION),

            // Seas (always visible in italic blue)
            MapLandmark("fr-trackless", "Mare Senza Tracce", "Trackless Sea", "Grande oceano occidentale che separa il Faerûn da Evermeet e Maztica.", 0.095f, 0.245f, LandmarkKind.SEA),
            MapLandmark("fr-innersea", "Mare delle Stelle Cadute", "Sea of Fallen Stars", "Immense acque interne al centro del Faerûn, crocevia di tutte le rotte commerciali.", 0.595f, 0.542f, LandmarkKind.SEA)
        )
    )

    // Detailed Sword Coast & The North Atlas — 32 interactive landmarks
    private val swordCoastSpec = BuiltInMapSpec(
        key = KEY_SWORD_COAST,
        aspectRatio = 0.78f,
        landMasses = listOf(
            // Main Sword Coast mainland with detailed coastline
            MapPoly(
                listOf(
                    0.21f to 0.00f, 1.00f to 0.00f, 1.00f to 1.00f, 0.47f to 1.00f,
                    0.46f to 0.94f, 0.52f to 0.89f, 0.55f to 0.85f, 0.49f to 0.80f,
                    0.47f to 0.74f, 0.52f to 0.70f, 0.46f to 0.65f, 0.44f to 0.60f,
                    0.47f to 0.55f, 0.44f to 0.50f, 0.40f to 0.44f, 0.36f to 0.38f,
                    0.33f to 0.32f, 0.31f to 0.26f, 0.28f to 0.20f, 0.24f to 0.14f,
                    0.18f to 0.08f
                )
            ),
            // Moonshae Isles (West offshore)
            MapPoly(listOf(0.10f to 0.68f, 0.18f to 0.66f, 0.21f to 0.73f, 0.16f to 0.79f, 0.09f to 0.75f)),
            MapPoly(listOf(0.19f to 0.79f, 0.25f to 0.77f, 0.27f to 0.83f, 0.21f to 0.86f, 0.17f to 0.83f)),
            // Ruathym Island
            MapPoly(listOf(0.13f to 0.25f, 0.19f to 0.24f, 0.20f to 0.295f, 0.14f to 0.305f)),
            // Mintarn Island (off Waterdeep/Daggerford)
            MapPoly(listOf(0.24f to 0.52f, 0.28f to 0.515f, 0.285f to 0.55f, 0.245f to 0.555f))
        ),
        forests = listOf(
            // Lurkwood (North)
            MapPoly(listOf(0.49f to 0.13f, 0.60f to 0.13f, 0.61f to 0.19f, 0.50f to 0.19f)),
            // Neverwinter Wood
            MapPoly(listOf(0.39f to 0.23f, 0.52f to 0.22f, 0.54f to 0.30f, 0.43f to 0.31f)),
            // Kryptgarden Forest
            MapPoly(listOf(0.45f to 0.39f, 0.54f to 0.38f, 0.55f to 0.44f, 0.47f to 0.45f)),
            // High Forest (huge eastern forest)
            MapPoly(listOf(0.67f to 0.29f, 0.88f to 0.27f, 0.93f to 0.45f, 0.75f to 0.49f, 0.65f to 0.40f)),
            // Misty Forest
            MapPoly(listOf(0.55f to 0.62f, 0.63f to 0.61f, 0.64f to 0.67f, 0.56f to 0.68f)),
            // Cloak Wood & Wood of Sharp Teeth
            MapPoly(listOf(0.56f to 0.75f, 0.69f to 0.76f, 0.67f to 0.83f, 0.54f to 0.81f))
        ),
        deserts = listOf(
            // Mere of Dead Men (coastal swamp)
            MapPoly(listOf(0.36f to 0.35f, 0.42f to 0.35f, 0.43f to 0.42f, 0.38f to 0.42f)),
            // Evermoors (North-East moorland)
            MapPoly(listOf(0.60f to 0.22f, 0.70f to 0.22f, 0.71f to 0.28f, 0.61f to 0.28f)),
            // High Moor (rocky/misty moorland)
            MapPoly(listOf(0.56f to 0.55f, 0.74f to 0.54f, 0.76f to 0.64f, 0.59f to 0.65f))
        ),
        mountains = listOf(
            // Spine of the World (North)
            0.25f to 0.10f, 0.32f to 0.11f, 0.39f to 0.10f, 0.47f to 0.11f, 0.55f to 0.10f, 0.64f to 0.11f, 0.73f to 0.12f, 0.82f to 0.11f,
            // Ice Spires & Rauvin Mountains (North-East)
            0.73f to 0.19f, 0.80f to 0.20f, 0.87f to 0.22f, 0.92f to 0.18f,
            // Sword Mountains (near Phandalin)
            0.40f to 0.34f, 0.44f to 0.36f, 0.48f to 0.35f,
            // Greypeak & Sunset Mountains (East/South-East)
            0.84f to 0.52f, 0.88f to 0.57f, 0.85f to 0.63f, 0.82f to 0.71f, 0.86f to 0.76f,
            // Cloud Peaks (South, near Nashkel/Amn)
            0.60f to 0.88f, 0.67f to 0.89f, 0.74f to 0.88f
        ),
        rivers = listOf(
            // River Mirar (Mirabar -> Luskan)
            MapPoly(listOf(0.46f to 0.16f, 0.38f to 0.18f, 0.30f to 0.19f), closed = false),
            // Neverwinter River
            MapPoly(listOf(0.49f to 0.26f, 0.42f to 0.28f, 0.35f to 0.29f), closed = false),
            // River Dessarin (Silverymoon/Yartar -> Waterdeep coast)
            MapPoly(listOf(0.75f to 0.22f, 0.68f to 0.25f, 0.62f to 0.33f, 0.58f to 0.42f, 0.54f to 0.49f, 0.46f to 0.52f), closed = false),
            // Delimbiyr River (Loudwater -> Secomber -> Daggerford)
            MapPoly(listOf(0.82f to 0.47f, 0.72f to 0.51f, 0.61f to 0.54f, 0.50f to 0.58f), closed = false),
            // River Chionthar (Scornubel -> Elturel -> Baldur's Gate)
            MapPoly(listOf(0.84f to 0.72f, 0.72f to 0.72f, 0.62f to 0.73f, 0.51f to 0.74f), closed = false)
        ),
        roads = listOf(
            // High Road & Trade Way (North-South coastal highway)
            MapPoly(
                listOf(
                    0.30f to 0.18f, 0.35f to 0.28f, 0.41f to 0.38f, 0.47f to 0.50f,
                    0.50f to 0.57f, 0.55f to 0.66f, 0.52f to 0.74f, 0.56f to 0.82f, 0.57f to 0.87f, 0.56f to 0.93f
                ),
                closed = false
            ),
            // Long Road (Mirabar -> Longsaddle -> Triboar -> Red Larch -> Waterdeep)
            MapPoly(
                listOf(0.46f to 0.17f, 0.51f to 0.24f, 0.57f to 0.33f, 0.56f to 0.42f, 0.48f to 0.50f),
                closed = false
            ),
            // Evermoor Way (Triboar -> Yartar -> Everlund -> Silverymoon -> Sundabar)
            MapPoly(listOf(0.57f to 0.33f, 0.635f to 0.305f, 0.72f to 0.25f, 0.77f to 0.22f, 0.88f to 0.20f), closed = false),
            // Triboar Trail (Phandalin -> Conyberry -> Triboar)
            MapPoly(listOf(0.435f to 0.315f, 0.50f to 0.32f, 0.57f to 0.33f), closed = false),
            // Dawn Way / Dusk Road (Baldur's Gate -> Elturel -> Scornubel)
            MapPoly(listOf(0.515f to 0.74f, 0.655f to 0.725f, 0.75f to 0.715f), closed = false)
        ),
        landmarks = listOf(
            // Metropolises (always visible)
            MapLandmark("sc-neverwinter", "Neverwinter", "Gioiello del Nord", "Città portuale dal clima mite grazie al fiume scaldato da fuochi elementali.", 0.355f, 0.285f, LandmarkKind.METROPOLIS),
            MapLandmark("sc-silverymoon", "Silverymoon", "Gemma del Nord", "Città leggendaria di magia, cultura e armonia nelle Marche d'Argento.", 0.77f, 0.22f, LandmarkKind.METROPOLIS),
            MapLandmark("sc-waterdeep", "Waterdeep", "Città degli Splendori", "La metropoli più grande e cosmopolita della Costa della Spada, governata dai Lord Mascherati.", 0.475f, 0.505f, LandmarkKind.METROPOLIS),
            MapLandmark("sc-baldursgate", "Baldur's Gate", "Porta di Baldur", "Potente città portuale di mercanti, intrighi, Pugno Fiammante e Gilda dei Ladri sul fiume Chionthar.", 0.515f, 0.74f, LandmarkKind.METROPOLIS),
            MapLandmark("sc-athkatla", "Athkatla (Amn)", "Città delle Monete", "Ricchissima capitale dell'Amn, dove la magia arcana non autorizzata è controllata dai Maghi Incappucciati.", 0.565f, 0.935f, LandmarkKind.METROPOLIS),

            // Cities (visible from 1.35x zoom)
            MapLandmark("sc-luskan", "Luskan", "Città delle Vele", "Porto settentrionale dominato dai Capitani Supremi e dalla Confraternita Arcana.", 0.30f, 0.185f, LandmarkKind.CITY),
            MapLandmark("sc-mirabar", "Mirabar", "Città Mineraria", "Ricca roccaforte di nani e umani alle pendici della Spina del Mondo.", 0.46f, 0.165f, LandmarkKind.CITY),
            MapLandmark("sc-sundabar", "Sundabar", "Fortezza del Nord", "Città fortificata di guerrieri e fabbri nanici ai confini orientali delle Marche d'Argento.", 0.88f, 0.20f, LandmarkKind.CITY),
            MapLandmark("sc-everlund", "Everlund", "Città dei Ponti", "Fiorente città mercantile sul fiume Rauvin, alleata di Silverymoon.", 0.72f, 0.255f, LandmarkKind.CITY),
            MapLandmark("sc-yartar", "Yartar", "Città Fortificata", "Fiorente città fluviale alla confluenza dei fiumi Dessarin e Surbrin.", 0.635f, 0.305f, LandmarkKind.CITY),
            MapLandmark("sc-loudwater", "Loudwater", "Città delle Cascate", "Insediamento pittoresco ai margini dell'Alta Foresta lungo il fiume Delimbiyr.", 0.73f, 0.505f, LandmarkKind.CITY),
            MapLandmark("sc-elturel", "Elturel", "Città del Compagno", "Capitale di Elturgard lungo il fiume Chionthar, celebre per gli Hellriders.", 0.655f, 0.725f, LandmarkKind.CITY),
            MapLandmark("sc-scornubel", "Scornubel", "Città delle Carovane", "Caotico crocevia commerciale sul Chionthar, attivo giorno e notte.", 0.755f, 0.71f, LandmarkKind.CITY),

            // Iconic Landmarks & Strongholds (visible from 1.35x zoom)
            MapLandmark("sc-mithralhall", "Mithral Hall", "Regno Nanico", "Leggendaria cittadella sotterranea del Clan Battlehammer ricca di mithral.", 0.64f, 0.165f, LandmarkKind.LANDMARK),
            MapLandmark("sc-adbar", "Citadel Adbar", "Fortezza del Nord", "Inespugnabile fortezza nanica scavata sotto le vette innevate del Nord.", 0.84f, 0.135f, LandmarkKind.LANDMARK),
            MapLandmark("sc-dragonspear", "Dragonspear Castle", "Rovine Maledette", "Antica fortezza in rovina ai margini della Brughiera Alta, legata a portali infernali.", 0.545f, 0.635f, LandmarkKind.LANDMARK),
            MapLandmark("sc-candlekeep", "Candlekeep", "Fortezza-Biblioteca", "La più grande biblioteca del Faerûn, arroccata su una scogliera sul Mare delle Spade.", 0.485f, 0.81f, LandmarkKind.LANDMARK),

            // Towns & Villages (visible from 1.9x zoom)
            MapLandmark("sc-brynshander", "Bryn Shander", "Dieci Città (Ten-Towns)", "La più grande e fortificata delle Dieci Città nella tundra di Icewind Dale.", 0.32f, 0.075f, LandmarkKind.TOWN),
            MapLandmark("sc-longsaddle", "Longsaddle", "Villaggio degli Harpell", "Cittadina rurale lungo la Lunga Strada celebre per l'eccentrica famiglia di maghi Harpell.", 0.515f, 0.24f, LandmarkKind.TOWN),
            MapLandmark("sc-phandalin", "Phandalin", "Villaggio di Frontiera", "Piccolo insediamento minerario vicino alle Montagne della Spada e alla Grotta dell'Onda Tonante.", 0.435f, 0.315f, LandmarkKind.TOWN),
            MapLandmark("sc-conyberry", "Conyberry", "Rovine sulla Pista", "Villaggio abbandonato lungo la Pista di Triboar vicino al covo della banshee Agatha.", 0.50f, 0.32f, LandmarkKind.TOWN),
            MapLandmark("sc-triboar", "Triboar", "Crocevia Mercantile", "Snodo carovaniero strategico lungo la Lunga Strada verso il Nord.", 0.57f, 0.33f, LandmarkKind.TOWN),
            MapLandmark("sc-leilon", "Leilon", "Avamposto Costiero", "Cittadina ricostruita lungo la Strada Alta a sud delle Paludi dei Morti.", 0.405f, 0.375f, LandmarkKind.TOWN),
            MapLandmark("sc-redlarch", "Red Larch", "Valle del Dessarin", "Cittadina di cavatori e mercanti lungo la Lunga Strada, porta alle Colline Sumber.", 0.555f, 0.42f, LandmarkKind.TOWN),
            MapLandmark("sc-daggerford", "Daggerford", "Ducato Fluviale", "Cittadina murata sul fiume Delimbiyr, snodo della Via Commerciale a sud di Waterdeep.", 0.505f, 0.575f, LandmarkKind.TOWN),
            MapLandmark("sc-secomber", "Secomber", "Colline del Delimbiyr", "Tranquilla cittadina costruita su tre colline lungo il fiume Delimbiyr.", 0.615f, 0.54f, LandmarkKind.TOWN),
            MapLandmark("sc-beregost", "Beregost", "Città dei Maghi e Fabbri", "Cittadina commerciale lungo la Via della Costa a est di Candlekeep.", 0.56f, 0.815f, LandmarkKind.TOWN),
            MapLandmark("sc-nashkel", "Nashkel", "Miniere del Sud", "Villaggio minerario ai piedi dei Picchi delle Nubi, famoso per le sue miniere di ferro.", 0.57f, 0.875f, LandmarkKind.TOWN),

            // Regions & Seas (always visible)
            MapLandmark("sc-icewind", "Icewind Dale", "Estremo Nord", "Tundra ghiacciata oltre la Spina del Mondo, dimora delle Dieci Città.", 0.26f, 0.045f, LandmarkKind.REGION),
            MapLandmark("sc-highmoor", "High Moor", "Brughiera Alta", "Vasto altopiano nebbioso pieno di rovine antiche, troll e dungeon dimenticati.", 0.655f, 0.595f, LandmarkKind.REGION),
            MapLandmark("sc-moonshae", "Isole Moonshae", "Arcipelago Occidentale", "Isole selvagge di clan Ffolk, druidi e antiche forze fatate.", 0.155f, 0.73f, LandmarkKind.REGION),
            MapLandmark("sc-sea", "Mare delle Spade", "Sea of Swords", "L'oceano occidentale solcato da mercanti, pirati di Luskan e navi dirette alle Isole Moonshae.", 0.165f, 0.45f, LandmarkKind.SEA)
        )
    )
}
