package fr.gemsofrod.cad

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Configuration d'une bague, au format lu par le moteur 3D (engine/src/ring.js, objet `cfg`).
 * Immuable : chaque modification renvoie une copie (historique annuler / rétablir).
 */
class Ring(private val o: JSONObject = JSONObject()) {
    fun json(): JSONObject = JSONObject(o.toString())
    override fun toString(): String = o.toString()
    override fun equals(other: Any?) = other is Ring && other.toString() == toString()
    override fun hashCode() = toString().hashCode()

    fun str(key: String, def: String): String = o.optString(key, def).ifEmpty { def }
    fun num(key: String, def: Double): Double = if (o.has(key)) o.optDouble(key, def) else def
    fun int(key: String, def: Int): Int = if (o.has(key)) o.optInt(key, def) else def
    fun bool(key: String, def: Boolean): Boolean = if (o.has(key)) o.optBoolean(key, def) else def

    /** Valeur sous un chemin « a.b.c » (objets imbriqués), ou null. */
    fun at(path: String): Any? {
        var cur: Any? = o
        for (k in path.split('.')) cur = (cur as? JSONObject)?.opt(k) ?: return null
        return cur
    }
    fun vec(path: String): List<Double> = (at(path) as? JSONArray)?.let { a -> (0 until a.length()).map { a.optDouble(it, 0.0) } } ?: listOf(0.0, 0.0, 0.0)
    fun numAt(path: String, def: Double): Double = (at(path) as? Number)?.toDouble() ?: def

    /** Copie avec la valeur remplacée sous le chemin (créé au besoin) ; null retire la clé. */
    fun with(path: String, value: Any?): Ring {
        val root = json(); val keys = path.split('.')
        var cur = root
        for (k in keys.dropLast(1)) cur = cur.optJSONObject(k) ?: JSONObject().also { cur.put(k, it) }
        if (value == null) cur.remove(keys.last()) else cur.put(keys.last(), if (value is List<*>) JSONArray(value) else value)
        return Ring(root)
    }

    val sides: List<JSONObject> get() = o.optJSONArray("sides")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
    fun withSides(list: List<JSONObject>): Ring = Ring(json().put("sides", JSONArray(list)))

    /** « bague » (chaton, corps, décor), « chevaliere » (plateau, corps, gravure) ou « libre » (corps, éléments, décor). */
    val mode: String get() = str("mode", "bague")
    /** Bijou (lot 4) : bague, jonc, créole ou pendentif ; jonc et créole se dessinent en création libre. */
    val jewel: String get() = str("jewel", "bague")
    /** Bijou dont une partie pend (chaîne, bélière, pampille) : il bouge avec la vue et le téléphone. */
    val hangs: Boolean get() = jewel in setOf("oreille", "pendentif", "collier", "creole", "boucle")
    val stageNames: List<String> get() = when (jewel) { "collier" -> if (at("necklace.mode") == "libre") listOf(tr("Chaîne"), tr("Éléments"), tr("Finitions")) else listOf(tr("Rangs de perles"), tr("Festons et pampilles"), tr("Pièce centrale et éléments")); "pendentif" -> listOf(tr("Chaton"), tr("Bélière"), tr("Décor")); "dessin" -> listOf(tr("Dessin"), tr("Attache"), tr("Décor")); "boucle" -> if (at("climb.kind") != null) listOf(tr("Contour"), tr("Pierre par pierre"), tr("Décor")) else if (at("drop.tiers") != null) listOf(tr("Attache"), tr("Étages"), tr("Décor")) else listOf(tr("Chaton"), tr("Attache"), tr("Décor")); "oreille" -> if (at("ear.free") == true) listOf(tr("Attache"), tr("Éléments"), tr("Finitions")) else listOf(tr("Trous"), tr("Bijoux"), tr("Finitions")); "creole" -> listOf(tr("Créole"), tr("Éléments"), tr("Pierres et breloque")); else -> stageNames(mode) }

    /**
     * Taille selon le bijou (demande de Sébastien, 01/12/2026 : pas de « tour de doigt » sur un pendentif) :
     * bague → tour de doigt ; jonc → diamètre intérieur et tour de poignet ; créole → diamètre intérieur ; pendentif → rien.
     * (libellé, valeur longue, valeur courte)
     */
    val sizeInfo: Triple<String, String, String>? get() {
        fun f(v: Double, d: Int = 1) = String.format(fr.gemsofrod.cad.I18n.locale, "%.${d}f", v)
        val size = num("size", 54.0); val d = num("innerD", 60.0)
        return when (jewel) {
            "pendentif", "boucle", "dessin", "oreille" -> null
            "collier" -> (at("necklace.rows") as? JSONArray)?.optJSONObject(0)?.optInt("length", 420)?.let { Triple(tr("Longueur"), tr("{0} mm, fermoir compris", it), tr("{0} mm", it)) }
            "jonc" -> Triple(tr("Diamètre intérieur"), tr("{0} mm (tour de poignet ≈ {1} mm)", f(d), f(d * PI, 0)), tr("Ø int. {0} mm", f(d)))
            "creole" -> Triple(tr("Diamètre intérieur"), tr("{0} mm (une paire)", f(d)), tr("Ø int. {0} mm", f(d)))
            else -> Triple(tr("Tour de doigt"), tr("{0} (Ø intérieur {1} mm · US {2} · UK {3})", f(size), f(RingSizes.diameterMm(size), 2), RingSizes.usLabel(size), RingSizes.uk(size)), tr("tour de doigt {0}", f(size)))
        }
    }

    /** Motifs posés sur le corps (feuilles, fleurs, volutes…), lus par le moteur : cfg.elements. */
    val elements: List<JSONObject> get() = o.optJSONArray("elements")?.let { a -> (0 until a.length()).map { a.getJSONObject(it) } } ?: emptyList()
    fun withElements(list: List<JSONObject>): Ring = Ring(json().put("elements", JSONArray(list)))
    /**
     * Mise à niveau d'un dessin enregistré par une version précédente (demande de Sébastien : ses designs
     * profitent des mises à jour sans recommencer). La géométrie est toujours recalculée par le moteur à
     * l'ouverture ; seul ce qui changeait de sens est repris ici : une copie « Dupliquer en symétrie »
     * d'avant le 29/11/2026 n'était que tournée, elle devient un vrai miroir.
     */
    fun upgraded(): Ring {
        if (elements.none { it.optString("label").endsWith("(symétrie)") && !it.has("mirror") }) return this
        return withElements(elements.map { e -> if (e.optString("label").endsWith("(symétrie)") && !e.has("mirror")) JSONObject(e.toString()).put("mirror", true) else e })
    }
    fun withElement(k: Int, key: String, value: Any?): Ring =
        withElements(elements.mapIndexed { i, e -> if (i == k) JSONObject(e.toString()).also { if (value == null) it.remove(key) else it.put(key, value) } else e })

    companion object {
        /** Bague de départ : solitaire halo, corps fendu, or jaune, taille 54. */
        fun default() = Ring(JSONObject("""{"size":54,"metal":"jaune","shankStyle":"fendu","profile":"confort","gem":"diamant","cut":"rond","center":6.5,
            "setting":"griffes","prongs":4,"halo":1,"haloStone":1.3,"accentGem":"diamant","accentCut":"rond","pave":true,"paveStone":1.2,"accent":"grains",
            "bottomW":2.2,"topW":1.7,"bottomT":1.8,"topT":1.5}"""))

        /** Modèles de l'écran Projets (mêmes réglages que les vignettes assets/thumbs/templates). */
        val TEMPLATES: List<Triple<String, String, Ring>> by lazy {
            val d = default()
            listOf(
                Triple("solitaire", tr("Solitaire"), d.with("halo", 0).with("pave", false).with("shankStyle", "effile")),
                Triple("halo", tr("Halo"), d.with("shankStyle", "effile").with("pave", false)),
                Triple("halo-pave", tr("Halo pavé"), d.with("shankStyle", "effile")),
                Triple("corps-fendu", tr("Corps fendu"), d),
                Triple("double-halo", tr("Double halo"), d.with("halo", 2).with("metal", "gris")),
                Triple("trilogie", tr("Trilogie"), d.with("shankStyle", "effile").with("halo", 0).with("pave", false)
                    .withSides(listOf(side(-0.5, 4.0, tr("Chaton gauche")), side(0.5, 4.0, tr("Chaton droit"))))),
                Triple("toi-et-moi", tr("Toi et moi"), d.with("shankStyle", "toi-et-moi").with("gem2", "saphir").with("cut", "poire")),
                Triple("saphir-cathedrale", tr("Saphir cathédrale"), d.with("metal", "platine").with("gem", "saphir").with("cut", "coussin").with("center", 7.0).with("shankStyle", "cathedrale")),
                Triple("emeraude", tr("Émeraude"), d.with("gem", "emeraude").with("cut", "emeraude").with("halo", 0).with("setting", "griffes-doubles").with("shankStyle", "effile").with("accent", "rail")),
            ) + fr.gemsofrod.cad.ui.ROW_MODELS
        }

        /** Chevalière : plateau ovale gravé, corps chevalière, or jaune. */
        fun signet() = default().with("mode", "chevaliere").with("shankStyle", "chevaliere").with("halo", 0).with("pave", false)
            .with("signet", JSONObject().put("shape", "ovale").put("w", 11.0).put("l", 13.0).put("h", 2.4).put("bevel", 0.7).put("face", "gravure").put("text", "GR")
                .put("font", "serif").put("textMode", "creux").put("mirror", false).put("textSize", 0.85).put("depth", 0.45).put("gem", "onyx").put("cut", "cabochon-ovale").put("stoneD", 7.0))
        /** Création libre : un anneau seul ; chaque élément s'ajoute ensuite à la demande (demande de Sébastien). */
        fun free() = default().with("mode", "libre").with("shankStyle", "effile").with("halo", 0).with("pave", false).withElements(emptyList())
        fun element(type: String, th: Double, label: String): JSONObject = JSONObject().put("type", type).put("th", th).put("label", label)
        fun stageNames(mode: String) = when (mode) {
            "chevaliere" -> listOf(tr("Plateau"), tr("Corps"), tr("Gravure et décor"))
            "libre" -> listOf(tr("Corps"), tr("Éléments"), tr("Pierres de décoration"))
            else -> listOf(tr("Chaton"), tr("Corps"), tr("Pierres de décoration"))
        }

        /** « Créer de A à Z » : section à part sur l'écran Projets (vignettes assets/thumbs/templates). */
        // lot 4 (d'après Drakon) : autres bijoux. Jonc et créole : diamètre intérieur au lieu du tour de doigt.
        fun bangle() = free().with("jewel", "jonc").with("innerD", 60.0).with("shankStyle", "bombe").with("bottomW", 3.0).with("topW", 2.4).with("bottomT", 2.0).with("topT", 2.2)
        /** Créole portable (22/12/2026) : premier modèle de `HOOP_MODELS` ; un projet sans cfg.hoop reste l’anneau fermé d’avant. */
        fun hoop() = fr.gemsofrod.cad.ui.HOOP_MODELS.first().third
        /** Mode Dessin (01/12/2026) : bijou à plat né des tracés au stylet ; le métal est construit par engine/src/draw.js. */
        fun drawing() = free().with("jewel", "dessin").with("noHead", true).with("drawing", JSONObject().put("strokes", JSONArray()).put("profile", "rond").put("thick", 1.0).put("use", "pendentif").put("w", 1.0))
        /** Boucles d'oreilles (phase 3, 01/12/2026) : chaton + attache (puce, dormeuse, pendante) ; vendues par paire. */
        fun earring() = default().with("jewel", "boucle").with("halo", 0).with("pave", false).with("center", 5.0).with("earring", JSONObject().put("type", "puce"))
        fun pendant() = default().with("jewel", "pendentif").with("halo", 1).with("pave", false).with("cut", "poire").with("gem", "saphir").with("center", 8.0)
        /**
         * Collier monté (05/12/2026, demande de Sébastien d'après des colliers de créatrice) : rangs de perles de pierre
         * sur clous à œil, festons, pampilles, cabochon serti ou breloque. Lu par engine/src/necklace.js (cfg.necklace).
         */
        fun necklace() = Ring(JSONObject().put("jewel", "collier").put("metal", "acier-dore").put("necklace", JSONObject("""{
            "rows":[{"type":"chapelet","length":420,"front":0.62,"chain":"forcat","spacer":false,"step":14,
              "pattern":[{"gem":"perle","d":6,"shape":"ronde"},{"gem":"cornaline","d":6,"shape":"ronde"}]}],
            "swags":{"count":4,"drop":12,"levels":2,"span":0.45,"style":"chaine","chain":"fine","row":0,"beads":1,"gem":"perle","d":4},
            "dangles":{"count":0,"len":30,"graded":true,"at":"centre","chain":"fine","gem":"perle","d":5,"shape":"goutte"},
            "focal":{"type":"cabochon","gem":"labradorite","cut":"cabochon-poire","w":10,"frame":"dentelle","motif":"libellule","size":22,"turn":0,"row":0},
            "deco":{"type":"aucun","size":7,"at":"festons"},"clasp":{"ext":50},"bust":true}""")))
        /**
         * Collier libre (05/12/2026, demande de Sébastien : « partir d'une chaîne vierge et placer ce que je veux ») :
         * une chaîne seule, sans festons ni pièce centrale ; tout se pose ensuite élément par élément (cfg.necklace.items).
         */
        fun necklaceFree() = Ring(JSONObject().put("jewel", "collier").put("metal", "acier-dore").put("necklace", JSONObject("""{"mode":"libre",
            "rows":[{"type":"chaine","length":450,"front":0.6,"chain":"forcat","pattern":[{"gem":"perle","d":6,"shape":"ronde"}]}],
            "swags":{"count":0},"dangles":{"count":0},"focal":{"type":"aucun"},"deco":{"type":"aucun"},"clasp":{"ext":50},"bust":true,"items":[]}""")))
        /**
         * Oreille composée (13/12/2026, demande de Sébastien : « un support oreille avec plusieurs trous ») : une oreille
         * de présentation en 3D et un bijou par trou (puce, fleur, grimpeur, anneau, barre industrielle…), posés de part
         * et d'autre de la peau. Lu par engine/src/piercing.js (cfg.ear) ; l'oreille n'est ni pesée ni exportée.
         */
        fun ear() = Ring(JSONObject().put("jewel", "oreille").put("metal", "jaune").put("ear", JSONObject("""{"side": "droite", "skin": "claire", "see": false, "holes": [{"at": "lobe1", "type": "grappe", "gem": "saphir", "cut": "rond", "size": 2.8, "set": "griffes", "back": "papillon", "off": [0, 0], "rot": 0, "petalGem": "diamant", "petal": 2.1, "n": 6}, {"at": "lobe2", "type": "puce", "gem": "diamant", "cut": "rond", "size": 3.2, "set": "griffes", "back": "papillon", "off": [0, 0], "rot": 0}, {"at": "helix", "type": "grimpeur", "gem": "diamant", "cut": "rond", "size": 2.6, "set": "griffes", "back": "disque", "off": [0, 0], "rot": 0, "n": 5, "small": 1.6, "len": 12, "dir": -96, "bend": 10, "middle": "poire"}, {"at": "tragus", "type": "puce", "gem": "saphir", "cut": "rond", "size": 2.8, "set": "griffes", "back": "disque", "off": [0, 0], "rot": 0}]}""")))
        /** Boucle libre (23/12/2026, demande de Sébastien) : une seule boucle composée pièce par pièce sur une oreille ; `back` = attache de départ (« sans » : oreille nue). */
        fun freeEarring(back: String = "papillon") = Ring(JSONObject().put("jewel", "oreille").put("metal", "jaune").put("ear", JSONObject("""{"free":true,"pair":true,"side":"droite","skin":"claire","see":false,"chains":[],"holes":[{"at":"lobe1","type":"libre","off":[0,0],"rot":0,"els":[]}]}""").also { it.getJSONArray("holes").getJSONObject(0).put("back", back) }))
        /** Cases de l'accueil. Le mode Dessin en est retiré (22/12/2026, demande de Sébastien) ; les projets dessinés déjà enregistrés s'ouvrent toujours. */
        val CREATIONS: List<Triple<String, String, Ring>> by lazy { listOf(Triple("libre", tr("Création libre"), free()), Triple("chevaliere", tr("Chevalière"), signet()),
            Triple("pendentif", tr("Pendentif"), pendant()), Triple("jonc", tr("Jonc ou bracelet"), bangle()), Triple("creole", tr("Créole (boucle)"), hoop()), Triple("boucle", tr("Puces d’oreilles"), earring()), Triple("pendante", tr("Boucles pendantes"), fr.gemsofrod.cad.ui.DROP_MODELS.first().third), Triple("boucle-libre", tr("Boucle libre"), freeEarring()), Triple("contour", tr("Contours d’oreille"), fr.gemsofrod.cad.ui.CLIMB_MODELS.first().third), Triple("collier", tr("Collier"), necklace()), Triple("collier-libre", tr("Collier libre"), necklaceFree()), Triple("oreille", tr("Oreille et piercings"), ear())) }

        fun side(th: Double, d: Double, label: String): JSONObject = JSONObject().put("th", th).put("d", d).put("label", label).put("cut", "rond")
    }
}

/** Tour de doigt : taille française = tour en mm ; équivalents US et UK (tables de bijouterie usuelles). */
object RingSizes {
    fun diameterMm(fr: Double) = fr / PI
    /** US : diamètre (mm) = 11,63 + 0,8128 × taille US, arrondi au demi. */
    fun us(fr: Double): Double = (((diameterMm(fr) - 11.63) / 0.8128) * 2).roundToInt() / 2.0
    /** UK : A = 37,8 mm de tour, puis une lettre tous les 1,25 mm (demi-tailles). */
    fun uk(fr: Double): String {
        val steps = ((fr - 37.8) / 1.25 * 2).roundToInt() / 2.0
        if (steps < 0) return "—"
        val idx = floor(steps).toInt().coerceAtMost(25)
        return ('A' + idx).toString() + if (steps - idx >= 0.5) "½" else ""
    }
    fun usLabel(fr: Double): String { val u = us(fr); return if (u % 1.0 == 0.0) u.toInt().toString() else u.toString().replace('.', ',') }
}

/**
 * Écrit un fichier d'un seul coup (audit du 19/12/2026) : le texte part d'abord dans un fichier temporaire, qui remplace
 * l'ancien seulement une fois complet. Avant, une app fermée pendant l'écriture laissait un projet tronqué, illisible,
 * qui disparaissait de la liste sans prévenir (et la bibliothèque entière était effacée au prochain ajout).
 */
fun writeAtomically(f: File, text: String) {
    val tmp = File(f.parentFile, f.name + ".tmp")
    tmp.writeText(text)
    if (!tmp.renameTo(f)) { f.delete(); if (!tmp.renameTo(f)) { f.writeText(text); tmp.delete() } }
}

/** Projet enregistré sur le téléphone (filesDir/projets/<id>.json + vignette <id>.png). */
data class Project(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val client: String = "",
    val ring: Ring = Ring.default(),
    val stage: Int = 1,
    val ready: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
) {
    fun toJson(): JSONObject = JSONObject().put("id", id).put("name", name).put("client", client).put("ring", ring.json())
        .put("stage", stage).put("ready", ready).put("updatedAt", updatedAt)

    companion object {
        fun fromJson(o: JSONObject) = Project(
            id = o.getString("id"), name = o.optString("name", tr("Sans nom")), client = o.optString("client"),
            ring = Ring(o.optJSONObject("ring") ?: Ring.default().json()).upgraded(), stage = o.optInt("stage", 1),
            ready = o.optBoolean("ready"), updatedAt = o.optLong("updatedAt"),
        )
    }
}

class ProjectStore(private val dir: File) {
    init { dir.mkdirs() }
    fun list(): List<Project> = dir.listFiles { f -> f.extension == "json" }.orEmpty()
        .mapNotNull { f -> runCatching { Project.fromJson(JSONObject(f.readText())) }.getOrNull() }
        .sortedByDescending { it.updatedAt }
    fun save(p: Project) { writeAtomically(File(dir, "${p.id}.json"), p.toJson().toString()) }
    fun delete(p: Project) { File(dir, "${p.id}.json").delete(); thumb(p).delete() }
    fun thumb(p: Project) = File(dir, "${p.id}.png")
}

/**
 * Tarifs de l'utilisateur pour le chiffrage indicatif (écran « Mes tarifs », gardés dans les préférences).
 * Variante atelier : grille Gems of Rod préremplie (TariffDefaults, src/atelier). Version Play : tout est
 * vierge, chacun saisit ses propres prix — la grille de Gems of Rod n'est jamais dans l'APK publique.
 * null = « à chiffrer ».
 */
data class Tariffs(
    /** Cours de l'or 18 ct (€/g) : les autres titres d'or s'en déduisent (585 ‰, 375 ‰). */
    val gold18: Double? = null,
    val platine: Double? = null,
    val palladium: Double? = null,
    val argent: Double? = null,
    /** Serti de la pierre centrale à griffes : moins de 5 mm, 5 à 10 mm, plus de 10 mm. */
    val prongSmall: Double? = null,
    val prongMid: Double? = null,
    val prongLarge: Double? = null,
    /** Serti clos : moins de 8 mm, 8 mm et plus. */
    val bezelSmall: Double? = null,
    val bezelLarge: Double? = null,
    /** Main d'œuvre fixe ajoutée à chaque chiffrage (impression, fonte, polissage). */
    val labour: Double? = null,
    /** Pierres (demande de Sébastien, 09/12/2026) : pierre centrale et pierres d'accompagnement au carat
     *  (poids équivalent diamant d'après le diamètre), serti de chaque pierre d'accompagnement. */
    val centerPerCt: Double? = null,
    val accentPerCt: Double? = null,
    val accentSetting: Double? = null,
    /** Perles de pierre d'un collier (€ la perle) et montage d'un collier (clous, anneaux, fermoir, forfait). */
    val bead: Double? = null,
    val neckMounting: Double? = null,
    val depositPercent: Int = 30,
    val validityDays: Int = 15,
    /** Date du relevé, affichée sous le chiffrage (« cours du … »). */
    val date: String = "",
    /** Nom affiché sous le chiffrage (« Mes tarifs », « Grille tarifaire Gems of Rod »…). */
    val label: String = tr("Mes tarifs"),
) {
    val isEmpty get() = listOf(gold18, platine, palladium, argent, prongSmall, prongMid, prongLarge, bezelSmall, bezelLarge, labour, centerPerCt, accentPerCt, accentSetting, bead, neckMounting).all { it == null }

    fun toJson(): JSONObject = JSONObject().apply {
        fun opt(k: String, v: Double?) { if (v != null) put(k, v) }
        opt("gold18", gold18); opt("platine", platine); opt("palladium", palladium); opt("argent", argent)
        opt("prongSmall", prongSmall); opt("prongMid", prongMid); opt("prongLarge", prongLarge)
        opt("bezelSmall", bezelSmall); opt("bezelLarge", bezelLarge); opt("labour", labour)
        opt("centerPerCt", centerPerCt); opt("accentPerCt", accentPerCt); opt("accentSetting", accentSetting); opt("bead", bead); opt("neckMounting", neckMounting)
        put("depositPercent", depositPercent); put("validityDays", validityDays); put("date", date); put("label", label)
    }

    companion object {
        fun fromJson(o: JSONObject): Tariffs {
            fun d(k: String) = if (o.has(k) && !o.isNull(k)) o.optDouble(k).takeIf { !it.isNaN() } else null
            return Tariffs(d("gold18"), d("platine"), d("palladium"), d("argent"), d("prongSmall"), d("prongMid"), d("prongLarge"),
                d("bezelSmall"), d("bezelLarge"), d("labour"), d("centerPerCt"), d("accentPerCt"), d("accentSetting"), d("bead"), d("neckMounting"),
                o.optInt("depositPercent", 30), o.optInt("validityDays", 15), o.optString("date", ""), o.optString("label", tr("Mes tarifs")))
        }
    }
}

/** Chiffrage indicatif d'après les tarifs de l'utilisateur. */
object Pricing {
    /** Or : prix au gramme d'après le cours de l'or 18 ct, ramené au titre (585 ‰ pour le 14 ct, 375 ‰ pour le 9 ct). */
    val goldFineness = mapOf("jaune" to 750, "gris" to 750, "rose" to 750, "vert" to 750, "jaune14" to 585, "jaune9" to 375)

    /** €/g d'un métal, null s'il n'a pas de prix (« à chiffrer »). */
    fun pricePerGram(metal: String, t: Tariffs): Double? = goldFineness[metal]?.let { f -> t.gold18?.let { it * f / 750 } } ?: when (metal) {
        "platine" -> t.platine; "palladium" -> t.palladium; "argent" -> t.argent; else -> null
    }

    /** Serti de la pierre centrale (main d'œuvre), null si non couvert par les tarifs. */
    fun centerSetting(setting: String, diameterMm: Double, t: Tariffs): Double? = when (setting) {
        "griffes", "griffes-doubles", "griffes-v", "griffe-aigle", "couronne" -> when {
            diameterMm < 5 -> t.prongSmall; diameterMm <= 10 -> t.prongMid; else -> t.prongLarge
        }
        "clos", "demi-clos", "clos-ras" -> if (diameterMm < 8) t.bezelSmall else t.bezelLarge
        else -> null
    }
}
