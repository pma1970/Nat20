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
    const val KEY_FAERUN_ILLUSTRATED = "forgotten_realms_faerun_illustrated"
    const val KEY_SWORD_COAST = "forgotten_realms_sword_coast"
    const val KEY_FAERUN = "forgotten_realms_faerun"

    fun assetPathFor(key: String?): String? = when (key) {
        KEY_FAERUN_ILLUSTRATED -> "maps/faerun_5e.jpg"
        else -> null
    }

    fun defaultMaps(): List<WorldMapEntry> = listOf(
        WorldMapEntry(
            id = "map-fr-faerun-hd",
            name = "Faerûn HD (Illustrata)",
            regionSubtitle = "Forgotten Realms • Mappa Illustrata del Continente",
            builtInKey = KEY_FAERUN_ILLUSTRATED,
            pins = listOf(
                MapPin(
                    id = "pin-party-faerun-hd",
                    title = "Gruppo (Waterdeep)",
                    note = "Pizzica o fai doppio tap per ingrandire fino al 1200%. Tieni premuto ovunque per spostare qui il gruppo o aggiungere un pin.",
                    normX = 0.453f,
                    normY = 0.372f,
                    isPartyLocation = true
                )
            )
        ),
        WorldMapEntry(
            id = "map-fr-sword-coast",
            name = "Costa della Spada",
            regionSubtitle = "Forgotten Realms • Atlante Interattivo",
            builtInKey = KEY_SWORD_COAST,
            pins = listOf(
                MapPin(
                    id = "pin-party-sc",
                    title = "Gruppo (Waterdeep)",
                    note = "Tieni premuto in qualsiasi punto della mappa per spostare qui il gruppo o aggiungere un segnaposto.",
                    normX = 0.485f,
                    normY = 0.505f,
                    isPartyLocation = true
                )
            )
        ),
        WorldMapEntry(
            id = "map-fr-faerun",
            name = "Faerûn (Atlante)",
            regionSubtitle = "Mappa Continentale • Regioni Principali",
            builtInKey = KEY_FAERUN,
            pins = listOf(
                MapPin(
                    id = "pin-party-faerun",
                    title = "Gruppo (Costa della Spada)",
                    note = "Posizione attuale del gruppo sul continente del Faerûn.",
                    normX = 0.255f,
                    normY = 0.435f,
                    isPartyLocation = true
                )
            )
        )
    )

    fun specFor(key: String?): BuiltInMapSpec? = when (key) {
        KEY_SWORD_COAST -> swordCoastSpec
        KEY_FAERUN -> faerunSpec
        else -> null
    }

    fun searchableLandmarksFor(key: String?): List<MapLandmark> = when (key) {
        KEY_FAERUN_ILLUSTRATED -> faerunIllustratedLandmarks
        KEY_SWORD_COAST -> swordCoastSpec.landmarks
        KEY_FAERUN -> faerunSpec.landmarks
        else -> emptyList()
    }

    private val faerunIllustratedLandmarks = listOf(
        MapLandmark("hd-icewind", "Icewind Dale", "Estremo Nord", "Tundra ghiacciata a nord della Spina del Mondo.", 0.351f, 0.048f, LandmarkKind.REGION),
        MapLandmark("hd-luskan", "Luskan", "Città delle Vele", "Porto del Nord alla foce del fiume Mirar.", 0.382f, 0.135f, LandmarkKind.CITY),
        MapLandmark("hd-neverwinter", "Neverwinter", "Gioiello del Nord", "Città portuale costiera ai piedi del Bosco di Neverwinter.", 0.398f, 0.204f, LandmarkKind.METROPOLIS),
        MapLandmark("hd-silverymoon", "Silverymoon", "Marche d'Argento", "Splendida città della magia nel Nord.", 0.542f, 0.145f, LandmarkKind.METROPOLIS),
        MapLandmark("hd-waterdeep", "Waterdeep", "Città degli Splendori", "La grande metropoli della Costa della Spada.", 0.453f, 0.372f, LandmarkKind.METROPOLIS),
        MapLandmark("hd-highmoor", "The High Moor", "Brughiera Alta", "Vasto altopiano nebbioso a sud-est di Waterdeep.", 0.565f, 0.452f, LandmarkKind.REGION),
        MapLandmark("hd-baldurs", "Baldur's Gate", "Porta di Baldur", "Potente città portuale sul fiume Chionthar.", 0.515f, 0.646f, LandmarkKind.METROPOLIS),
        MapLandmark("hd-elturel", "Elturel (Elturgard)", "Valle del Chionthar", "Capitale di Elturgard a est di Baldur's Gate.", 0.592f, 0.648f, LandmarkKind.CITY),
        MapLandmark("hd-candlekeep", "Candlekeep", "Fortezza-Biblioteca", "La più grande biblioteca del Faerûn sulla costa.", 0.507f, 0.720f, LandmarkKind.LANDMARK),
        MapLandmark("hd-moonshae", "Moonshae Isles", "Arcipelago Occidentale", "Isole selvagge nel Mare delle Spade.", 0.312f, 0.580f, LandmarkKind.REGION),
        MapLandmark("hd-anauroch", "Anauroch", "Grande Deserto", "Sconfinato deserto a est dell'Alta Foresta.", 0.755f, 0.405f, LandmarkKind.REGION),
        MapLandmark("hd-cormyr", "Cormyr", "Regno della Foresta", "Potente regno a sud del deserto e delle Storm Horns.", 0.808f, 0.640f, LandmarkKind.CITY),
        MapLandmark("hd-dalelands", "The Dalelands", "Le Valli", "Regione delle valli libere intorno a Cormanthor.", 0.885f, 0.562f, LandmarkKind.REGION),
        MapLandmark("hd-sembia", "Sembia", "Nazione Mercantile", "Ricca nazione sulla costa del Mare delle Stelle Cadute.", 0.922f, 0.640f, LandmarkKind.CITY),
        MapLandmark("hd-amn", "Amn", "Terre d'Intrigo", "Potenza commerciale a sud della Costa della Spada.", 0.600f, 0.838f, LandmarkKind.CITY)
    )

    // Faithful stylized cartography of the Sword Coast (West = Sea of Swords, East = Inland)
    private val swordCoastSpec = BuiltInMapSpec(
        key = KEY_SWORD_COAST,
        aspectRatio = 0.78f,
        landMasses = listOf(
            // Main Sword Coast mainland
            MapPoly(
                listOf(
                    0.22f to 0.00f, 1.00f to 0.00f, 1.00f to 1.00f, 0.48f to 1.00f,
                    0.46f to 0.94f, 0.52f to 0.89f, 0.56f to 0.85f, 0.50f to 0.80f,
                    0.47f to 0.74f, 0.52f to 0.70f, 0.46f to 0.65f, 0.44f to 0.60f,
                    0.47f to 0.55f, 0.44f to 0.50f, 0.40f to 0.44f, 0.36f to 0.38f,
                    0.33f to 0.32f, 0.31f to 0.26f, 0.28f to 0.20f, 0.24f to 0.14f,
                    0.18f to 0.08f
                )
            ),
            // Moonshae Isles (West offshore)
            MapPoly(
                listOf(0.11f to 0.68f, 0.18f to 0.66f, 0.21f to 0.73f, 0.16f to 0.79f, 0.10f to 0.75f)
            ),
            MapPoly(
                listOf(0.19f to 0.79f, 0.25f to 0.77f, 0.27f to 0.83f, 0.21f to 0.86f, 0.17f to 0.83f)
            ),
            // Ruathym Island
            MapPoly(
                listOf(0.14f to 0.26f, 0.19f to 0.25f, 0.20f to 0.30f, 0.15f to 0.31f)
            )
        ),
        forests = listOf(
            // Neverwinter Wood
            MapPoly(listOf(0.39f to 0.23f, 0.52f to 0.22f, 0.54f to 0.30f, 0.43f to 0.31f)),
            // Kryptgarden Forest
            MapPoly(listOf(0.45f to 0.39f, 0.54f to 0.38f, 0.55f to 0.44f, 0.47f to 0.45f)),
            // High Forest (huge eastern forest)
            MapPoly(listOf(0.67f to 0.29f, 0.88f to 0.27f, 0.92f to 0.45f, 0.75f to 0.49f, 0.65f to 0.40f)),
            // Cloak Wood & Wood of Sharp Teeth
            MapPoly(listOf(0.57f to 0.75f, 0.69f to 0.76f, 0.67f to 0.83f, 0.55f to 0.81f))
        ),
        deserts = listOf(
            // High Moor (rocky/misty moorland tint)
            MapPoly(listOf(0.56f to 0.55f, 0.73f to 0.54f, 0.75f to 0.64f, 0.59f to 0.65f))
        ),
        mountains = listOf(
            // Spine of the World (North)
            0.27f to 0.10f, 0.34f to 0.11f, 0.41f to 0.10f, 0.49f to 0.11f, 0.57f to 0.10f, 0.66f to 0.11f, 0.75f to 0.12f,
            // Sword Mountains
            0.40f to 0.34f, 0.44f to 0.36f, 0.48f to 0.35f,
            // Nether & Rauvin Mountains (North-East)
            0.73f to 0.19f, 0.80f to 0.20f, 0.87f to 0.22f,
            // Greypeak & Sunset Mountains (East/South-East)
            0.84f to 0.52f, 0.88f to 0.57f, 0.85f to 0.63f, 0.82f to 0.71f, 0.86f to 0.76f,
            // Cloud Peaks (South)
            0.61f to 0.89f, 0.68f to 0.90f, 0.74f to 0.89f
        ),
        rivers = listOf(
            // River Dessarin
            MapPoly(listOf(0.68f to 0.24f, 0.62f to 0.33f, 0.58f to 0.42f, 0.54f to 0.49f, 0.46f to 0.52f), closed = false),
            // Delimbiyr River
            MapPoly(listOf(0.82f to 0.47f, 0.72f to 0.51f, 0.61f to 0.54f, 0.50f to 0.58f), closed = false),
            // River Chionthar (to Baldur's Gate)
            MapPoly(listOf(0.84f to 0.72f, 0.72f to 0.72f, 0.62f to 0.73f, 0.51f to 0.74f), closed = false)
        ),
        roads = listOf(
            // High Road & Trade Way (North-South coastal highway)
            MapPoly(
                listOf(
                    0.30f to 0.18f, 0.35f to 0.28f, 0.41f to 0.38f, 0.47f to 0.50f,
                    0.50f to 0.57f, 0.55f to 0.66f, 0.52f to 0.74f, 0.56f to 0.82f, 0.56f to 0.93f
                ),
                closed = false
            ),
            // Long Road (Inland trade route)
            MapPoly(
                listOf(
                    0.46f to 0.17f, 0.52f to 0.25f, 0.58f to 0.33f, 0.56f to 0.42f, 0.48f to 0.50f
                ),
                closed = false
            ),
            // Evermoor Way (Yartar -> Silverymoon)
            MapPoly(listOf(0.58f to 0.33f, 0.68f to 0.26f, 0.76f to 0.22f), closed = false)
        ),
        landmarks = listOf(
            MapLandmark("sc-icewind", "Icewind Dale / Ten-Towns", "Estremo Nord", "Tundra ghiacciata oltre la Spina del Mondo, dimora delle Dieci Città.", 0.29f, 0.055f, LandmarkKind.REGION),
            MapLandmark("sc-luskan", "Luskan", "Città delle Vele", "Porto settentrionale dominato dai Capitani Supremi e dalla Confraternita Arcana.", 0.30f, 0.185f, LandmarkKind.CITY),
            MapLandmark("sc-mirabar", "Mirabar", "Città Mineraria", "Ricca roccaforte di nani e umani alle pendici della Spina del Mondo.", 0.46f, 0.165f, LandmarkKind.CITY),
            MapLandmark("sc-silverymoon", "Silverymoon", "Gemma del Nord", "Città leggendaria di magia, cultura e armonia nelle Marche d'Argento.", 0.77f, 0.22f, LandmarkKind.METROPOLIS),
            MapLandmark("sc-neverwinter", "Neverwinter", "Gioiello del Nord", "Città portuale dal clima mite grazie al fiume scaldato da fuochi elementali.", 0.355f, 0.285f, LandmarkKind.METROPOLIS),
            MapLandmark("sc-phandalin", "Phandalin", "Villaggio di Frontiera", "Piccolo insediamento minerario vicino alle Montagne della Spada e alla Grotta dell'Onda Tonante.", 0.435f, 0.315f, LandmarkKind.TOWN),
            MapLandmark("sc-triboar", "Triboar", "Crocevia Mercantile", "Snodo carovaniero strategico lungo la Lunga Strada verso il Nord.", 0.57f, 0.33f, LandmarkKind.TOWN),
            MapLandmark("sc-yartar", "Yartar", "Città Fortificata", "Fiorente città fluviale alla confluenza dei fiumi Dessarin e Surbrin.", 0.635f, 0.305f, LandmarkKind.CITY),
            MapLandmark("sc-leilon", "Leilon", "Avamposto Costiero", "Cittadina ricostruita lungo la Strada Alta a sud delle Paludi dei Morti.", 0.405f, 0.375f, LandmarkKind.TOWN),
            MapLandmark("sc-waterdeep", "Waterdeep", "Città degli Splendori", "La metropoli più grande e cosmopolita della Costa della Spada, governata dai Lord Mascherati.", 0.475f, 0.505f, LandmarkKind.METROPOLIS),
            MapLandmark("sc-daggerford", "Daggerford", "Ducato Fluviale", "Cittadina murata sul fiume Delimbiyr, snodo della Via Commerciale a sud di Waterdeep.", 0.505f, 0.575f, LandmarkKind.TOWN),
            MapLandmark("sc-loudwater", "Loudwater", "Città delle Cascate", "Insediamento pittoresco ai margini dell'Alta Foresta lungo il fiume Delimbiyr.", 0.73f, 0.505f, LandmarkKind.TOWN),
            MapLandmark("sc-highmoor", "High Moor", "Brughiera Alta", "Vasto altopiano nebbioso pieno di rovine antiche, troll e dungeon dimenticati.", 0.65f, 0.595f, LandmarkKind.REGION),
            MapLandmark("sc-baldursgate", "Baldur's Gate", "Porta di Baldur", "Potente città portuale di mercanti, intrighi, Pugno Fiammante e Gilda dei Ladri sul fiume Chionthar.", 0.515f, 0.74f, LandmarkKind.METROPOLIS),
            MapLandmark("sc-elturel", "Elturel", "Città del Compagno", "Capitale di Elturgard lungo il fiume Chionthar, celebre per gli Hellriders.", 0.655f, 0.725f, LandmarkKind.CITY),
            MapLandmark("sc-candlekeep", "Candlekeep", "Fortezza-Biblioteca", "La più grande biblioteca del Faerûn, arroccata su una scogliera sul Mare delle Spade.", 0.485f, 0.81f, LandmarkKind.LANDMARK),
            MapLandmark("sc-beregost", "Beregost", "Città dei Maghi e Fabbri", "Cittadina commerciale lungo la Via della Costa a est di Candlekeep.", 0.56f, 0.815f, LandmarkKind.TOWN),
            MapLandmark("sc-athkatla", "Athkatla (Amn)", "Città delle Monete", "Ricchissima capitale dell'Amn, dove la magia arcana non autorizzata è controllata dai Maghi Incappucciati.", 0.565f, 0.935f, LandmarkKind.METROPOLIS),
            MapLandmark("sc-sea", "Mare delle Spade", "Sea of Swords", "L'oceano occidentale solcato da mercanti, pirati di Luskan e navi dirette alle Isole Moonshae.", 0.17f, 0.45f, LandmarkKind.SEA),
            MapLandmark("sc-moonshae", "Isole Moonshae", "Arcipelago Occidentale", "Isole selvagge di clan Ffolk, druidi e antiche forze fatate.", 0.16f, 0.73f, LandmarkKind.REGION)
        )
    )

    // Continental map of Faerûn (Forgotten Realms)
    private val faerunSpec = BuiltInMapSpec(
        key = KEY_FAERUN,
        aspectRatio = 1.38f,
        landMasses = listOf(
            // Main Faerûn continent
            MapPoly(
                listOf(
                    0.18f to 0.08f, 0.94f to 0.08f, 0.96f to 0.76f, 0.82f to 0.84f,
                    0.69f to 0.86f, 0.60f to 0.80f, 0.51f to 0.83f, 0.44f to 0.76f,
                    0.35f to 0.72f, 0.28f to 0.72f, 0.24f to 0.64f, 0.27f to 0.56f,
                    0.24f to 0.47f, 0.22f to 0.36f, 0.20f to 0.22f
                )
            ),
            // Chult peninsula (South-West)
            MapPoly(
                listOf(0.22f to 0.77f, 0.34f to 0.76f, 0.38f to 0.89f, 0.28f to 0.94f, 0.20f to 0.87f)
            ),
            // Evermeet (Far West island)
            MapPoly(
                listOf(0.05f to 0.39f, 0.10f to 0.37f, 0.11f to 0.43f, 0.06f to 0.44f)
            ),
            // Moonshae Isles
            MapPoly(
                listOf(0.15f to 0.51f, 0.19f to 0.50f, 0.20f to 0.56f, 0.16f to 0.57f)
            )
        ),
        forests = listOf(
            // High Forest
            MapPoly(listOf(0.32f to 0.31f, 0.39f to 0.30f, 0.40f to 0.39f, 0.33f to 0.39f)),
            // Cormanthor / Dalelands woods
            MapPoly(listOf(0.52f to 0.36f, 0.60f to 0.35f, 0.61f to 0.43f, 0.53f to 0.43f)),
            // Chult Jungles
            MapPoly(listOf(0.23f to 0.80f, 0.34f to 0.79f, 0.35f to 0.90f, 0.24f to 0.90f))
        ),
        deserts = listOf(
            // Anauroch Great Desert
            MapPoly(listOf(0.42f to 0.18f, 0.55f to 0.17f, 0.56f to 0.35f, 0.43f to 0.36f)),
            // Calim Desert (Calimshan)
            MapPoly(listOf(0.26f to 0.64f, 0.35f to 0.63f, 0.36f to 0.70f, 0.27f to 0.70f)),
            // Raurin / East desert
            MapPoly(listOf(0.79f to 0.60f, 0.89f to 0.58f, 0.90f to 0.72f, 0.80f to 0.72f))
        ),
        mountains = listOf(
            // Spine of the World
            0.22f to 0.17f, 0.28f to 0.17f, 0.34f to 0.17f,
            // Earthspur & Galena Mountains
            0.61f to 0.23f, 0.66f to 0.24f, 0.71f to 0.26f,
            // Sunset & Giantspire Mountains
            0.41f to 0.50f, 0.45f to 0.52f,
            // Plateau of Thay
            0.76f to 0.42f, 0.81f to 0.43f, 0.79f to 0.48f,
            // Halruaan Mountains
            0.57f to 0.78f, 0.63f to 0.79f
        ),
        rivers = listOf(
            // Sea of Fallen Stars outline (drawn as blue inland sea!)
            MapPoly(
                listOf(
                    0.50f to 0.47f, 0.59f to 0.44f, 0.68f to 0.46f, 0.72f to 0.54f,
                    0.67f to 0.62f, 0.57f to 0.61f, 0.49f to 0.56f
                ),
                closed = true
            ),
            // Moonsea
            MapPoly(
                listOf(0.56f to 0.29f, 0.64f to 0.28f, 0.65f to 0.33f, 0.57f to 0.34f),
                closed = true
            )
        ),
        roads = listOf(
            // Coast Way / Sword Coast Trade Way
            MapPoly(listOf(0.24f to 0.29f, 0.25f to 0.42f, 0.28f to 0.54f, 0.29f to 0.66f), closed = false),
            // Golden Way (West to East trade route)
            MapPoly(listOf(0.47f to 0.44f, 0.57f to 0.42f, 0.69f to 0.41f, 0.82f to 0.39f), closed = false)
        ),
        landmarks = listOf(
            MapLandmark("fr-icewind", "Icewind Dale", "Estremo Nord", "Terra di ghiacci perenni, barbari delle tribù e delle Dieci Città.", 0.24f, 0.13f, LandmarkKind.REGION),
            MapLandmark("fr-silver", "Marche d'Argento", "Silverymoon", "Lega di città libere del Nord guidate dalla splendida Silverymoon.", 0.35f, 0.24f, LandmarkKind.CITY),
            MapLandmark("fr-neverwinter", "Neverwinter", "Costa della Spada", "Città portuale del Nord, rinata dopo l'eruzione del Monte Hotenow.", 0.235f, 0.31f, LandmarkKind.CITY),
            MapLandmark("fr-waterdeep", "Waterdeep", "Città degli Splendori", "Cuore mercantile e politico della Costa della Spada.", 0.255f, 0.425f, LandmarkKind.METROPOLIS),
            MapLandmark("fr-baldurs", "Baldur's Gate", "Costa della Spada", "Grande città-stato fluviale di mercanti, gilde e intrighi.", 0.28f, 0.53f, LandmarkKind.METROPOLIS),
            MapLandmark("fr-anauroch", "Deserto di Anauroch", "Grande Deserto", "Sconfinato deserto che nasconde le rovine dell'antico impero volante di Netheril.", 0.49f, 0.26f, LandmarkKind.REGION),
            MapLandmark("fr-moonsea", "Mare della Luna", "Moonsea", "Regione aspra e pericolosa: Zhentil Keep, Hillsfar, Phlan e Mulmaster.", 0.61f, 0.31f, LandmarkKind.REGION),
            MapLandmark("fr-cormyr", "Cormyr (Suzail)", "Regno della Foresta", "Potente monarchia feudale dei Draghi Purpurei e dei Maghi da Guerra.", 0.47f, 0.45f, LandmarkKind.CITY),
            MapLandmark("fr-dalelands", "Valli (Dalelands)", "Cuore Verde", "Confederazione di valli libere intorno alla foresta elfica di Cormanthor (Shadowdale).", 0.56f, 0.395f, LandmarkKind.REGION),
            MapLandmark("fr-sembia", "Sembia", "Nazione Mercantile", "Ricca lega commerciale sulla costa settentrionale del Mare delle Stelle Cadute.", 0.54f, 0.47f, LandmarkKind.CITY),
            MapLandmark("fr-innersea", "Mare delle Stelle Cadute", "Sea of Fallen Stars", "Immense acque interne al centro del Faerûn, crocevia di tutte le rotte commerciali.", 0.60f, 0.53f, LandmarkKind.SEA),
            MapLandmark("fr-amn", "Amn (Athkatla)", "Terre d'Intrigo", "Potenza commerciale a sud della Costa della Spada.", 0.295f, 0.595f, LandmarkKind.CITY),
            MapLandmark("fr-calimshan", "Calimshan (Calimport)", "Terre del Deserto", "Antico impero desertico di pascià, geni e spezie sul Mare Splendente.", 0.305f, 0.68f, LandmarkKind.CITY),
            MapLandmark("fr-chult", "Chult (Port Nyanzaru)", "Penisola della Giungla", "Giungla primordiale piena di dinosauri, non morti, antichi templi e tesori.", 0.285f, 0.835f, LandmarkKind.REGION),
            MapLandmark("fr-thay", "Thay", "Magocrazia dei Maghi Rossi", "Altopiano governato dai temuti Maghi Rossi e dagli Zulkir necromanti.", 0.785f, 0.45f, LandmarkKind.REGION),
            MapLandmark("fr-rashemen", "Rashemen", "Terra dei Berserker", "Nazione fiera protetta dalle Streghe Wychlaran e dagli spiriti della natura.", 0.80f, 0.33f, LandmarkKind.REGION),
            MapLandmark("fr-mulhorand", "Mulhorand", "Antico Impero", "Impero antico di piramidi, fiumi fertili e discendenti di divinità incarnate.", 0.75f, 0.66f, LandmarkKind.REGION),
            MapLandmark("fr-halruaa", "Halruaa", "Regno delle Aeronavi", "Regno meridionale di arcimaghi celebri per le loro navi volanti.", 0.61f, 0.81f, LandmarkKind.CITY),
            MapLandmark("fr-evermeet", "Evermeet", "Isola degli Elfi", "L'isola leggendaria a occidente, rifugio sacro del popolo elfico.", 0.08f, 0.41f, LandmarkKind.LANDMARK),
            MapLandmark("fr-trackless", "Mare Senza Tracce", "Trackless Sea", "Grande oceano a ovest della Costa della Spada.", 0.10f, 0.24f, LandmarkKind.SEA)
        )
    )
}
