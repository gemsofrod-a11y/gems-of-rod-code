package fr.gemsofrod.cad

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** État de la bague renvoyé par le moteur après chaque construction. */
data class EngineState(
    /** Rangs de pierres posés sur le corps d’une bague : nombre, maximum, écart réel. */
    val rows: List<fr.gemsofrod.cad.ui.HoopRow> = emptyList(),
    val bracelet: fr.gemsofrod.cad.ui.BraceInfo? = null,
    val parts: Int = 0,
    val checking: Boolean = true,
    val floating: List<String> = emptyList(),
    val stones: Map<Double, Int> = emptyMap(),
    val rin: Double = 0.0,
    val splitGap: Double = 0.0,
    val size: List<Double> = listOf(0.0, 0.0, 0.0),
    val headWidth: Double = 0.0,
    val headHeight: Double = 0.0,
    /** Griffes réellement posées et choix possibles pour cette taille et ce serti (moteur : prongPlan). */
    val prongCount: Int = 0,
    val prongChoices: List<Int> = emptyList(),
    /** Fabrication : plus petit écart entre deux pierres (mm, négatif = chevauchement), pierres qui se touchent. */
    val gemGap: Double? = null,
    val gemCollisions: Int = 0,
    /** Pierres qui coupent le métal d'une autre pièce (corps, motif, bélière) : le fichier de fonte serait entamé. */
    val gemCuts: List<GemCut> = emptyList(),
    /** Carte des épaisseurs (si affichée) : épaisseur mini du métal fusionné et part de la surface sous le minimum. */
    val thickMin: Double? = null,
    val thickShare: Double = 0.0,
    /** Pièces de métal réellement évidées (0 : corps trop fin pour l'évidement demandé). */
    val hollowed: Int = 0,
    /** Collier (05/12/2026) : nomenclature de montage, longueurs des rangs, largeur et tombée. */
    val necklace: NeckInfo? = null,
    /** Oreille composée (13/12/2026) : bijoux posés et ce que le moteur mesure à chaque trou. */
    val ear: fr.gemsofrod.cad.ui.EarInfo? = null,
    /** Créole (22/12/2026) : pierres posées, maximum et écart réel de chaque rang, cotes hors tout. */
    val hoop: fr.gemsofrod.cad.ui.HoopInfo? = null,
    val drop: fr.gemsofrod.cad.ui.DropInfo? = null,
    val climb: fr.gemsofrod.cad.ui.ClimbInfo? = null,
)

/** Collier : lignes de nomenclature (élément, description, quantité), poids des perles, encombrement. */
/** Un rang tel que posé par le moteur : perles posées, maximum que sa longueur contient, longueur couverte de perles (mm). */
data class NeckRow(val beads: Int, val max: Int, val cover: Double, val gap: Double? = null)
data class NeckInfo(val lines: List<Triple<String, String, String>>, val lengths: List<Double>, val width: Double, val drop: Double, val beads: Int, val stoneGrams: Double = 0.0,
                    val rows: List<NeckRow> = emptyList()) {
    /** Pierres serties des rivières (un rang de perles n'a pas d'écart mesuré). */
    val stones: Int get() = rows.filter { it.gap != null }.sumOf { it.beads }
    companion object {
        fun parse(o: JSONObject?): NeckInfo? = o?.let { n -> NeckInfo(
            lines = n.optJSONArray("lines")?.let { a -> (0 until a.length()).map { a.getJSONArray(it).let { l -> Triple(trName(l.optString(0)), trName(l.optString(1)), l.optString(2)) } } } ?: emptyList(),
            lengths = n.optJSONArray("lengths")?.let { a -> (0 until a.length()).map { a.getDouble(it) } } ?: emptyList(),
            width = n.optDouble("width", 0.0), drop = n.optDouble("drop", 0.0), beads = n.optInt("beads"), stoneGrams = n.optDouble("stoneGrams", 0.0),
            rows = n.optJSONArray("rows")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { r -> NeckRow(r.optInt("beads"), r.optInt("max"), r.optDouble("cover", 0.0), if (r.isNull("gap")) null else r.optDouble("gap")) } } } ?: emptyList()) }
    }
}

/** Un déplacement au gizmo : décalage X/Y/Z (mm) et, pour ce qui tourne, rotation X/Y/Z (degrés). */
/** Pièce touchée ; anchor (collier) : point d'accroche le plus proche — { row, s }, { item } (bout d'une chaîne droite) ou { on, t } (point d'un pont). */
/** `near` : à côté du doigt, le bijou ou la chaîne le plus proche (oreille) — {tag, name, anchor}. */
data class Pick(val tag: String, val name: String, val anchor: JSONObject? = null, val near: JSONObject? = null)
data class Move(val path: String, val off: List<Double>, val rot: List<Double>?, val final: Boolean, val neck: JSONObject? = null)

data class Report(
    val volume: Double, val grams: Double, val metal: String, val triangles: Int, val parts: Int,
    val floating: List<String>, val stones: List<Double>, val topT: Double, val prongD: Double,
    /** Poids par métal quand la bague en mélange plusieurs (une seule ligne sinon). */
    val metals: List<MetalWeight> = emptyList(),
    val gemGap: Double? = null, val gemCollisions: Int = 0,
    val gemCuts: List<GemCut> = emptyList(),
    /** Morceaux de métal après les sièges des pierres (1 attendu) ; sièges creusés ou non. */
    val pieces: Int = 1, val seats: Boolean = true,
    val necklace: NeckInfo? = null,
    val ear: fr.gemsofrod.cad.ui.EarInfo? = null,
    /** Créole : pièces coulées séparément (partie avant, partie arrière, breloque) ; vide pour un bijou d’un seul bloc. */
    val cast: List<String> = emptyList(),
)
/** Pierre qui coupe le métal d'une pièce (`left` : métal restant sous elle en mm, 0 = pièce tranchée). */
data class GemCut(val gem: String, val into: String, val left: Double) {
    companion object {
        fun list(a: org.json.JSONArray?) = a?.let { (0 until it.length()).map { i -> it.getJSONObject(i).let { j -> GemCut(trName(j.getString("gem")), trName(j.getString("into")), j.optDouble("left", 0.0)) } } } ?: emptyList()
    }
}
/** Une image de la vidéo 360° (JPEG). */
class VideoFrame(val index: Int, val total: Int, val w: Int, val h: Int, val jpeg: ByteArray)
data class MetalWeight(val key: String, val label: String, val grams: Double)

data class Dim(val ax: Float, val ay: Float, val bx: Float, val by: Float, val text: String, val vertical: Boolean)
data class OrthoView(val name: String, val png: ByteArray, val w: Int, val h: Int, val dims: List<Dim>)

sealed class EngineFile {
    /** Métal fusionné pour l'impression 3D : format « stl », « obj » ou « 3mf » (l'OBJ reçu du moteur, converti par l'app). */
    class Mesh(val bytes: ByteArray, val format: String, val triangles: Int, val volume: Double, val pieces: Int = 1, val cuts: List<GemCut> = emptyList()) : EngineFile()
    class Png(val bytes: ByteArray, val purpose: String) : EngineFile()
}

/** Messages venant du moteur (interface « Android » côté JavaScript). Appelés hors du fil principal. */
class EngineBridge(private val engine: Engine) {
    @JavascriptInterface fun onReady(json: String) = engine.post { engine.ready.value = true; engine.flush() }
    @JavascriptInterface fun onState(json: String) = engine.post { engine.state.value = parseState(JSONObject(json)) }
    @JavascriptInterface fun onPick(json: String) = engine.post { JSONObject(json).let { engine.picks.tryEmit(Pick(it.optString("tag"), it.optString("name"), it.optJSONObject("anchor"), it.optJSONObject("near"))) } }
    @JavascriptInterface fun onStroke(json: String) = engine.post { engine.strokes.tryEmit(JSONObject(json)) }
    @JavascriptInterface fun onMove(json: String) = engine.post { JSONObject(json).let { o ->
        fun vec(k: String) = o.optJSONArray(k)?.let { a -> listOf(a.getDouble(0), a.getDouble(1), a.getDouble(2)) }
        engine.moves.tryEmit(Move(o.getString("path"), vec("value") ?: listOf(0.0, 0.0, 0.0), vec("rot"), o.optBoolean("final"), o.optJSONObject("neck"))) } }
    @JavascriptInterface fun onReport(json: String) = engine.post("rapport") { engine.reports.tryEmit(parseReport(JSONObject(json))) }
    @JavascriptInterface fun onFile(json: String) = engine.post("export") {
        val o = JSONObject(json); val bytes = android.util.Base64.decode(o.getString("data"), android.util.Base64.DEFAULT)
        if (o.optString("kind") == "frame") { engine.frames.tryEmit(VideoFrame(o.getInt("index"), o.getInt("total"), o.getInt("w"), o.getInt("h"), bytes)); return@post }
        engine.files.tryEmit(if (o.getString("kind") in listOf("stl", "mesh")) EngineFile.Mesh(bytes, o.optString("format", "stl"), o.optInt("triangles"), o.optDouble("volume"), o.optInt("pieces", 1), GemCut.list(o.optJSONArray("gemCuts"))) else EngineFile.Png(bytes, o.optString("purpose")))
    }
    @JavascriptInterface fun onViews(json: String) = engine.post("vues") {
        val a = JSONArray(json)
        engine.views.tryEmit((0 until a.length()).map { i -> a.getJSONObject(i).let { v ->
            val dims = v.getJSONArray("dims").let { d -> (0 until d.length()).map { k -> d.getJSONObject(k).let { x ->
                val p = x.getJSONArray("a"); val q = x.getJSONArray("b")
                Dim(p.getDouble(0).toFloat(), p.getDouble(1).toFloat(), q.getDouble(0).toFloat(), q.getDouble(1).toFloat(), x.getString("t").replace('.', ','), x.optBoolean("v")) } } }
            OrthoView(trName(v.getString("name")), android.util.Base64.decode(v.getString("png"), android.util.Base64.DEFAULT), v.getInt("w"), v.getInt("h"), dims) } })
    }
    @JavascriptInterface fun onError(msg: String) = engine.post { engine.errors.tryEmit(msg) }

    companion object {
        fun parseState(o: JSONObject): EngineState {
            val st = o.optJSONObject("stones") ?: JSONObject()
            return EngineState(
                parts = o.optInt("total", o.optInt("parts")), checking = o.optBoolean("checking"),
                floating = o.optJSONArray("floating")?.let { a -> (0 until a.length()).map { trName(a.getString(it)) } } ?: emptyList(),
                stones = st.keys().asSequence().associate { it.toDouble() to st.getInt(it) },
                rin = o.optDouble("rin"), splitGap = o.optDouble("splitGap", 0.0),
                size = o.optJSONArray("size")?.let { a -> (0 until a.length()).map { a.getDouble(it) } } ?: listOf(0.0, 0.0, 0.0),
                headWidth = o.optDouble("headWidth", 0.0), headHeight = o.optDouble("headHeight", 0.0),
                prongCount = o.optJSONObject("prongs")?.optInt("count") ?: 0,
                prongChoices = o.optJSONObject("prongs")?.optJSONArray("choices")?.let { a -> (0 until a.length()).map { a.getInt(it) } } ?: emptyList(),
                gemGap = if (o.isNull("gemGap") || !o.has("gemGap")) null else o.optDouble("gemGap"), gemCollisions = o.optInt("gemCollisions"), gemCuts = GemCut.list(o.optJSONArray("gemCuts")),
                thickMin = o.optJSONObject("thickness")?.let { t -> if (t.isNull("min")) null else t.optDouble("min") }, thickShare = o.optJSONObject("thickness")?.optDouble("thinShare") ?: 0.0,
                hollowed = o.optInt("hollowed"), rows = fr.gemsofrod.cad.ui.HoopInfo.rows(o.optJSONArray("rows")), bracelet = fr.gemsofrod.cad.ui.BraceInfo.parse(o.optJSONObject("bracelet")), necklace = NeckInfo.parse(o.optJSONObject("necklace")), ear = fr.gemsofrod.cad.ui.EarInfo.parse(o.optJSONObject("ear")), hoop = fr.gemsofrod.cad.ui.HoopInfo.parse(o.optJSONObject("hoop")), drop = fr.gemsofrod.cad.ui.DropInfo.parse(o.optJSONObject("drop")), climb = fr.gemsofrod.cad.ui.ClimbInfo.parse(o.optJSONObject("climb")),
            )
        }
        fun parseReport(o: JSONObject) = Report(
            volume = o.getDouble("volume"), grams = o.getDouble("grams"), metal = trName(o.getString("metal")), triangles = o.optInt("triangles"),
            parts = o.optInt("parts"), floating = o.optJSONArray("floating")?.let { a -> (0 until a.length()).map { trName(a.getString(it)) } } ?: emptyList(),
            stones = o.getJSONArray("stones").let { a -> (0 until a.length()).map { a.getDouble(it) } }, topT = o.optDouble("topT"), prongD = o.optDouble("prongD"),
            metals = o.optJSONArray("metals")?.let { a -> (0 until a.length()).map { a.getJSONObject(it).let { j -> MetalWeight(j.getString("key"), trName(j.getString("label")), j.getDouble("grams")) } } } ?: emptyList(),
            gemGap = if (o.isNull("gemGap") || !o.has("gemGap")) null else o.optDouble("gemGap"), gemCollisions = o.optInt("gemCollisions"), gemCuts = GemCut.list(o.optJSONArray("gemCuts")),
            cast = o.optJSONArray("cast")?.let { a -> (0 until a.length()).map { trName(a.getString(it)) } } ?: emptyList(), pieces = o.optInt("pieces", 1), seats = o.optBoolean("seats", true), necklace = NeckInfo.parse(o.optJSONObject("necklace")), ear = fr.gemsofrod.cad.ui.EarInfo.parse(o.optJSONObject("ear")),
        )
    }
}

/**
 * Le moteur 3D : une seule WebView pour toute l'app (la vue 3D de l'atelier, les rendus,
 * les vues cotées, l'export). Servie par WebViewAssetLoader depuis les assets : https local,
 * ce qui permet au moteur de charger son WASM ; aucun accès réseau.
 */
class Engine(context: Context) {
    private val main = Handler(Looper.getMainLooper())
    val ready = MutableStateFlow(false)
    val state = MutableStateFlow(EngineState())
    val picks = MutableSharedFlow<Pick>(extraBufferCapacity = 8)
    /** Trait dessiné sur la bague (mode Dessin) : points et normales de la surface touchée. */
    val strokes = MutableSharedFlow<JSONObject>(extraBufferCapacity = 8)
    val moves = MutableSharedFlow<Move>(extraBufferCapacity = 64)
    val reports = MutableSharedFlow<Report>(replay = 1, extraBufferCapacity = 2)
    val files = MutableSharedFlow<EngineFile>(extraBufferCapacity = 4)
    /** Vidéo 360° : images du tour complet, envoyées une à une par le moteur (lot 5). */
    val frames = MutableSharedFlow<VideoFrame>(extraBufferCapacity = 512)
    val views = MutableSharedFlow<List<OrthoView>>(replay = 1, extraBufferCapacity = 2)
    val errors = MutableSharedFlow<String>(extraBufferCapacity = 8)
    private val pending = ArrayList<String>()

    /**
     * La WebView du moteur. Si son processus de rendu s'arrête (mémoire du téléphone, pilote
     * graphique), Android fermerait toute l'app : on la remplace par une neuve et la bague se
     * reconstruit d'elle-même (ready repasse à vrai, l'écran recharge la configuration).
     */
    val view = MutableStateFlow(create(context.applicationContext))
    val webView: WebView get() = view.value
    val restarts = MutableStateFlow(0)

    @SuppressLint("SetJavaScriptEnabled")
    private fun create(ctx: Context): WebView = WebView(ctx).apply {
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        setBackgroundColor(0)
        settings.javaScriptEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        val loader = WebViewAssetLoader.Builder().addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(ctx)).build()
        webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? = loader.shouldInterceptRequest(request.url)
            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                post {
                    ready.value = false; pending.clear()
                    (view.parent as? ViewGroup)?.removeView(view); view.destroy()
                    this@Engine.view.value = create(ctx); restarts.value++
                }
                return true
            }
        }
        addJavascriptInterface(EngineBridge(this@Engine), "Android")
        loadUrl("https://appassets.androidplatform.net/assets/engine/index.html")
    }

    /**
     * Les messages du moteur sont lus sur le fil principal : une valeur inattendue (poids non calculable envoyé en null,
     * champ manquant) levait une JSONException qui fermait toute l'app (audit du 19/12/2026). Elle est maintenant
     * attrapée et signalée comme une erreur du moteur ; l'atelier reste ouvert.
     */
    fun post(what: String = "", block: () -> Unit) {
        main.post {
            try { block() } catch (e: Exception) {
                android.util.Log.e("StudioCAO", "message du moteur illisible ($what)", e)
                // « rapport » / « export » en tête : l'écran concerné arrête d'attendre (voir App.kt, engine.errors)
                errors.tryEmit((if (what.isEmpty()) "" else "$what : ") + tr("réponse illisible ({0})", e.message ?: e.javaClass.simpleName))
            }
        }
    }

    private fun js(code: String) {
        if (!ready.value) { pending += code; return }
        webView.evaluateJavascript(code, null)
    }
    internal fun flush() { pending.forEach { webView.evaluateJavascript(it, null) }; pending.clear() }
    private fun q(s: String) = JSONObject.quote(s)

    fun load(ring: Ring, stage: Int, view: JSONObject = JSONObject()) =
        js("cad.load(${q(JSONObject().put("cfg", ring.json().put("stage", stage)).put("view", view).toString())})")
    fun setView(view: JSONObject) = js("cad.setView(${q(view.toString())})")
    fun camera(preset: String) = js("cad.camera(${q(preset)})")
    /** Téléphone penché (degrés) : la pesanteur suit. */
    fun lean(deg: Double) { if (ready.value) js("cad.lean($deg)") }
    fun report() = js("cad.report()")
    fun exportMesh(format: String, shrink: Boolean, sprue: Boolean) = js("cad.exportStl(${q(JSONObject().put("format", format).put("shrink", shrink).put("sprue", sprue).toString())})")
    fun render(w: Int, h: Int, ambiance: String, purpose: String) =
        js("cad.render(${q(JSONObject().put("w", w).put("h", h).put("ambiance", ambiance).put("purpose", purpose).toString())})")
    fun views() = js("cad.views()")
    fun turntable(w: Int, h: Int, frames: Int, ambiance: String) = js("cad.turntable(${q(JSONObject().put("w", w).put("h", h).put("frames", frames).put("ambiance", ambiance).toString())})")
}

