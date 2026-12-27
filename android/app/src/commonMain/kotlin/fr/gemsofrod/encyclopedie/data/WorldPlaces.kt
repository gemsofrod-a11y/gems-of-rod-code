package fr.gemsofrod.encyclopedie.data

/** Genre d'un lieu : mine ou zone d'extraction, centre de taille, laboratoire de gemmologie. */
enum class PlaceKind(internal val code: String) { MINE("M"), CUTTING("T"), LABORATORY("L") }

/** Comment on est reçu dans un laboratoire, quand la maison l'a précisé. */
enum class PlaceVisit(internal val code: String) { APPOINTMENT("R"), PROFESSIONALS("P") }

/**
 * Pierre citée pour un lieu : [label] français (clé), et ce qu'elle ouvre dans
 * le catalogue — une fiche ([gemId]) ou toute une famille ([family]).
 */
class PlaceStone(
    val label: String,
    val gemId: String?,
    val family: String?,
    private val translations: List<String>
) {
    fun name(language: String): String {
        val name = translations.getOrNull(PlaceStones.LANGUAGES.indexOf(language)) ?: label
        return name.replaceFirstChar { it.uppercase() }
    }
}

/** Lieu du monde des gemmes, tel que la maison l'a donné (voir [WorldPlacesData]). */
class WorldPlace internal constructor(
    val kind: PlaceKind,
    /** Libellé français du pays, traduit par [LabelLocalization]. */
    val country: String,
    private val latitude: String,
    private val longitude: String,
    val stones: List<PlaceStone>,
    private val postal: String,
    private val french: String,
    private val international: String,
    private val russian: String,
    private val chinese: String,
    val visit: PlaceVisit?
) {
    val point = GeoPoint(longitude.toFloat(), latitude.toFloat())
    val id = "${kind.code}/$country/$french"

    fun name(language: String): String = when (language) {
        "fr" -> french
        "ru" -> russian.ifEmpty { international }
        "zh" -> chinese.ifEmpty { international }
        else -> international
    }

    /** Adresse postale d'un laboratoire, coordonnées « latitude, longitude » d'une mine ou d'une ville. */
    fun address(language: String): String = when {
        kind != PlaceKind.LABORATORY -> "$latitude, $longitude"
        language == "fr" -> postal
        else -> FLOORS.replace(postal) { m -> m.groupValues[1].takeIf { it.isNotEmpty() }?.let { "${ordinal(it)} and ${ordinal(m.groupValues[2])} floors" } ?: "${ordinal(m.groupValues[2])} floor" }
    }

    /** Ce qu'on colle dans une application de cartes. */
    fun copyText(language: String): String =
        if (kind == PlaceKind.LABORATORY) "${address(language)}, ${LabelLocalization.localize(country, language)}" else address(language)

    /** Ce que Google Maps cherche : le laboratoire à son adresse, ou le point exact. */
    val mapQuery: String
        get() = if (kind == PlaceKind.LABORATORY) "$international, ${copyText("en")}" else address("en")

    fun matches(query: String, language: String): Boolean =
        query.isBlank() || french.matchesSearch(query) || name(language).matchesSearch(query) || international.matchesSearch(query) ||
            LabelLocalization.localize(country, language).matchesSearch(query) || country.matchesSearch(query) ||
            stones.any { it.name(language).matchesSearch(query) || it.label.matchesSearch(query) } ||
            postal.matchesSearch(query)

    private companion object {
        val FLOORS = Regex("(?:(\\d+)e et )?(\\d+)e étages?")

        fun ordinal(number: String) = number + when {
            number.endsWith("11") || number.endsWith("12") || number.endsWith("13") -> "th"
            number.endsWith("1") -> "st"
            number.endsWith("2") -> "nd"
            number.endsWith("3") -> "rd"
            else -> "th"
        }
    }
}

object WorldPlaces {
    val all: List<WorldPlace> by lazy {
        (WorldPlacesData.MINES + WorldPlacesData.CUTTING_CENTRES + WorldPlacesData.LABORATORIES)
            .lineSequence().filter { it.isNotBlank() }.map(::read).toList()
    }

    private fun read(line: String): WorldPlace {
        val part = line.split(';')
        val kind = PlaceKind.entries.first { it.code == part[0] }
        val laboratory = kind == PlaceKind.LABORATORY
        fun optional(i: Int) = part.getOrElse(i) { "" }
        return WorldPlace(
            kind = kind, country = part[1], latitude = part[2], longitude = part[3],
            stones = if (laboratory) emptyList() else part[4].split(',').map(PlaceStones::of),
            postal = if (laboratory) part[4] else "",
            french = part[5], international = optional(6).ifEmpty { part[5] }, russian = optional(7), chinese = optional(8),
            visit = PlaceVisit.entries.firstOrNull { it.code == optional(9) }
        )
    }
}

/** Les pierres citées par les lieux, et leur nom dans chaque langue. */
object PlaceStones {
    internal val LANGUAGES = listOf("en", "es", "it", "de", "pt", "ru", "nl", "zh")

    private fun gem(label: String, id: String, vararg names: String) = PlaceStone(label, id, null, names.toList())
    private fun family(label: String, name: String, vararg names: String) = PlaceStone(label, null, name, names.toList())
    private fun plain(label: String, vararg names: String) = PlaceStone(label, null, null, names.toList())

    val all: List<PlaceStone> = listOf(
        gem("agate", "agate", "agate", "ágata", "agata", "Achat", "ágata", "агат", "agaat", "玛瑙"),
        gem("aigue-marine", "aigue-marine", "aquamarine", "aguamarina", "acquamarina", "Aquamarin", "água-marinha", "аквамарин", "aquamarijn", "海蓝宝石"),
        gem("alexandrite", "alexandrite", "alexandrite", "alejandrita", "alessandrite", "Alexandrit", "alexandrita", "александрит", "alexandriet", "亚历山大变石"),
        gem("ambre", "ambre", "amber", "ámbar", "ambra", "Bernstein", "âmbar", "янтарь", "barnsteen", "琥珀"),
        gem("ammolite", "ammolite", "ammolite", "Amolita", "ammolite", "Ammolith", "amolite", "аммолит", "ammoliet", "菊石玉"),
        gem("améthyste", "amethyste", "amethyst", "amatista", "ametista", "Amethyst", "ametista", "аметист", "amethist", "紫水晶"),
        gem("amétrine", "ametrine", "ametrine", "Ametrina", "ametrino", "Ametrin", "Ametrina", "аметрин", "ametrien", "紫黄晶"),
        gem("apatite", "apatite-bleue", "apatite", "apatito", "apatite", "Apatit", "apatite", "апатит", "apatiet", "磷灰石"),
        gem("bénitoïte", "benitoite", "benitoite", "benitoíta", "benitoite", "Benitoit", "benitoíta", "бенитоит", "benitoiet", "蓝锥矿"),
        family("béryl", "Béryl", "beryl", "berilo", "berillo", "Beryll", "berilo", "берилл", "beril", "绿柱石"),
        plain("béryl rouge", "red beryl", "berilo rojo", "berillo rosso", "roter Beryll", "berilo vermelho", "красный берилл", "rode beril", "红色绿柱石"),
        gem("chrysobéryl", "chrysoberyl", "chrysoberyl", "crisoberilo", "crisoberillo", "Chrysoberyll", "crisoberilo", "хризоберилл", "chrysoberil", "金绿宝石"),
        gem("chrysoprase", "chrysoprase", "chrysoprase", "crisoprasa", "crisoprasio", "Chrysopras", "crisoprásio", "хризопраз", "chrysopraas", "绿玉髓"),
        plain("clinohumite", "clinohumite", "clinohumita", "clinohumite", "Klinohumit", "clinohumite", "клиногумит", "clinohumiet", "斜硅镁石"),
        gem("corail", "corail", "coral", "coral", "corallo", "Koralle", "coral", "коралл", "koraal", "珊瑚"),
        gem("diamant", "diamant", "diamond", "diamante", "diamante", "Diamant", "diamante", "алмаз", "diamant", "钻石"),
        gem("fluorine", "fluorine", "fluorite", "fluorita", "fluorite", "Fluorit", "fluorite", "флюорит", "fluoriet", "萤石"),
        family("grenat", "Grenat", "garnet", "granate", "granato", "Granat", "granada", "гранат", "granaat", "石榴石"),
        gem("grenat démantoïde", "demantoide", "demantoid garnet", "granate demantoide", "granato demantoide", "Demantoid-Granat", "granada demantoide", "Гранат демантоид", "Demantoïdgranaat", "翠榴石"),
        gem("grenat pyrope", "grenat-pyrope", "pyrope garnet", "granate piropo", "granato piropo", "Pyrop-Granat", "granada piropo", "Гранат пироп", "Pyroopgranaat", "镁铝榴石"),
        gem("grenat tsavorite", "tsavorite", "Tsavorite", "Tsavorita", "Tsavorite", "Tsavorit", "Tsavorite", "цаворит", "Tsavoriet", "沙弗莱石"),
        gem("hiddenite", "hiddenite", "hiddenite", "hiddenita", "hiddenite", "Hiddenit", "Hiddenita", "Хидденит", "hiddeniet", "翠绿锂辉石"),
        gem("jade", "jade-jadeite", "jade", "jade", "giada", "Jade", "jade", "нефрит и жадеит", "jade", "玉"),
        gem("jade jadéite", "jade-jadeite", "Jade (jadeite)", "Jade (jadeíta)", "Giada (giadeite)", "Jade (Jadeit)", "Jade (jadeíte)", "Жад (жадеит)", "Jade (jadeïet)", "翡翠（硬玉）"),
        gem("jade néphrite", "jade-nephrite", "nephrite jade", "jade nefrita", "giada nefrite", "Nephrit-Jade", "Jade nefrita", "Нефритовый жад", "Nefrietjade", "软玉"),
        gem("jais", "jais", "jet", "azabache", "giaietto", "Gagat", "azeviche", "гагат", "git", "煤玉"),
        gem("jaspe", "jaspe", "jasper", "jaspe", "diaspro", "Jaspis", "jaspe", "яшма", "jaspis", "碧玉"),
        gem("kunzite", "kunzite", "kunzite", "kunzita", "kunzite", "Kunzit", "Kunzita", "кунцит", "kunziet", "紫锂辉石"),
        gem("labradorite", "labradorite", "labradorite", "labradorita", "labradorite", "Labradorit", "labradorite", "лабрадорит", "labradoriet", "拉长石"),
        gem("lapis-lazuli", "lapis-lazuli", "lapis lazuli", "lapislázuli", "lapislazzuli", "Lapislazuli", "lápis-lazúli", "Лазурит (ляпис-лазурь)", "lapis lazuli", "青金石"),
        gem("larimar", "larimar", "larimar", "larimar", "larimar", "Larimar", "larimar", "ларимар", "larimar", "拉利玛"),
        gem("malachite", "malachite", "malachite", "malaquita", "malachite", "Malachit", "malaquite", "малахит", "malachiet", "孔雀石"),
        family("opale", "Opale", "opal", "ópalo", "opale", "Opal", "opala", "опал", "opaal", "欧泊"),
        plain("phénacite", "phenakite", "fenaquita", "fenacite", "Phenakit", "fenacite", "фенакит", "fenakiet", "硅铍石"),
        gem("pierre de lune", "pierre-de-lune", "moonstone", "Piedra lunar", "pietra di luna", "Mondstein", "pedra da lua", "лунный камень", "maansteen", "月光石"),
        gem("pierre de soleil", "pierre-de-soleil", "sunstone", "Piedra de sol", "Pietra di sole", "Sonnenstein", "pedra do sol", "солнечный камень", "zonnesteen", "太阳石"),
        plain("pierres de synthèse", "synthetic stones", "piedras sintéticas", "pietre sintetiche", "synthetische Steine", "pedras sintéticas", "синтетические камни", "synthetische stenen", "合成宝石"),
        gem("péridot", "peridot", "peridot", "peridoto", "peridoto", "Peridot", "peridoto", "перидот", "peridoot", "橄榄石"),
        family("quartz", "Quartz", "quartz", "cuarzo", "quarzo", "Quarz", "quartzo", "кварц", "kwarts", "石英"),
        gem("rhodochrosite", "rhodochrosite", "rhodochrosite", "rodocrosita", "rodocrosite", "Rhodochrosit", "rodocrosite", "родохрозит", "rhodochrosiet", "菱锰矿"),
        gem("rubis", "rubis", "ruby", "rubí", "rubino", "Rubin", "rubi", "рубин", "robijn", "红宝石"),
        gem("saphir", "saphir-bleu", "sapphire", "zafiro", "zaffiro", "Saphir", "safira", "сапфир", "saffier", "蓝宝石"),
        gem("sodalite", "sodalite", "sodalite", "sodalita", "sodalite", "Sodalith", "sodalite", "содалит", "sodaliet", "方钠石"),
        family("spinelle", "Spinelle", "spinel", "espinela", "spinello", "Spinell", "espinela", "шпинель", "spinel", "尖晶石"),
        gem("sugilite", "sugilite", "sugilite", "sugilita", "sugilite", "Sugilith", "sugilite", "сугилит", "sugiliet", "舒俱来石"),
        gem("tanzanite", "tanzanite", "tanzanite", "tanzanita", "tanzanite", "Tansanit", "tanzanite", "танзанит", "tanzaniet", "坦桑石"),
        gem("thulite", "thulite", "thulite", "thulita", "Tulite", "Thulit", "Tulite", "тулит", "thuliet", "粉红黝帘石"),
        family("topaze", "Topaze", "topaz", "topacio", "topazio", "Topas", "topázio", "топаз", "topaas", "托帕石"),
        gem("topaze impériale", "topaze-imperiale", "imperial topaz", "topacio imperial", "topazio imperiale", "Imperialtopas", "topázio imperial", "Топаз империал", "Keizertopaas", "帝王托帕石"),
        family("tourmaline", "Tourmaline", "tourmaline", "turmalina", "tormalina", "Turmalin", "turmalina", "турмалин", "toermalijn", "碧玺"),
        gem("tourmaline paraíba", "paraiba-tourmaline", "Paraíba tourmaline", "turmalina Paraíba", "tormalina Paraíba", "Paraíba-Turmalin", "turmalina Paraíba", "Турмалин парайба", "Paraíba-toermalijn", "帕拉伊巴碧玺"),
        gem("turquoise", "turquoise", "turquoise", "turquesa", "turchese", "Türkis", "turquesa", "бирюза", "turkoois", "绿松石"),
        family("zircon", "Zircon", "zircon", "circón", "zircone", "Zirkon", "zircão", "циркон", "zirkoon", "锆石"),
        gem("émeraude", "emeraude", "emerald", "esmeralda", "smeraldo", "Smaragd", "esmeralda", "изумруд", "smaragd", "祖母绿")
    )

    private val byLabel = all.associateBy { it.label }

    fun of(label: String): PlaceStone = byLabel.getValue(label)
}
