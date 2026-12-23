package fr.gemsofrod.encyclopedie.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.webkit.WebView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import fr.gemsofrod.encyclopedie.data.FacetMaterial
import fr.gemsofrod.encyclopedie.data.FacetRenderSettings
import fr.gemsofrod.encyclopedie.data.FacetSide
import fr.gemsofrod.encyclopedie.data.ZoneField
import fr.gemsofrod.encyclopedie.data.ZoneLayout
import fr.gemsofrod.encyclopedie.ui.motion.LocalMotion3D
import org.json.JSONObject
import java.util.Locale

/** Vues 3D professionnelles du moteur embarqué (android/ring3d/src/gemlab.js). */
enum class Pro3DMode(val key: String) { MACHINE("machine"), LIGHT("light"), ASET("aset"), HAND("hand") }

/** Demande d'affichage envoyée au moteur. [planes] vient de FacetPro.enginePlanes. */
fun pro3DJson(
    mode: Pro3DMode,
    planes: String,
    material: FacetMaterial,
    side: FacetSide = FacetSide.PAVILION,
    angleDeg: Double = 0.0,
    /** Position sur le tour, ramenée à une roue de 96 dents. */
    index96: Double = 0.0,
    cutting: Boolean = false,
    tiltDeg: Double? = null,
    /** Réglages du rendu, s'ils s'écartent de ceux de la matière. */
    look: FacetRenderSettings? = null
): String {
    val v = look ?: FacetRenderSettings.forMaterial(material)
    val c = v.transmission()
    fun n(v: Double) = String.format(Locale.US, "%.5f", v)
    return buildString {
        append("{\"mode\":\"${mode.key}\",\"planes\":$planes")
        append(",\"rgb\":[${n(c[0])},${n(c[1])},${n(c[2])}],\"ior\":${n(v.ri)},\"disp\":${n(v.dispersion)},\"lamp\":${v.lighting.ordinal},\"depth\":${n(v.density / 0.9)}")
        v.zones?.let { z ->
            val a = ZoneField.axisOf(z)
            append(",\"zones\":{\"core\":${z.layout == ZoneLayout.CORE},\"axis\":[${n(a.x)},${n(a.y)},${n(a.z)}],\"width\":${n(z.width)}")
            append(",\"cuts\":[${z.cuts.joinToString(",") { n(it) }}]")
            append(",\"rgb\":[${z.others.joinToString(",") { o -> o.transmission().joinToString(",", "[", "]") { n(it) } }}]}")
        }
        append(",\"side\":\"${when (side) { FacetSide.PAVILION -> "P"; FacetSide.GIRDLE -> "G"; FacetSide.CROWN -> "C" }}\"")
        append(",\"angle\":${n(angleDeg)},\"index\":${n(index96)},\"cutting\":$cutting")
        if (tiltDeg != null) append(",\"tilt\":${n(tiltDeg)}")
        append("}")
    }
}

/**
 * Pierre, machine ou carte ASET en 3D. [onTilt] : la pierre a été inclinée au
 * doigt (vue ASET). [onUnavailable] : pas de WebGL 2 sur ce téléphone.
 */
@Composable
fun FacetPro3DView(json: String, modifier: Modifier = Modifier, sensors: Boolean = false, onTilt: (Double) -> Unit = {},
    /** Chaque nouvelle valeur au-dessus de 0 demande une image de la pierre, rendue par [onSnapshot]. */
    snapshot: Int = 0, onSnapshot: (Bitmap) -> Unit = {}, onUnavailable: () -> Unit = {}) {
    var ready by remember { mutableStateOf(false) }
    var web by remember { mutableStateOf<WebView?>(null) }
    val tilt by rememberUpdatedState(onTilt)
    val picture by rememberUpdatedState(onSnapshot)
    val lost by rememberUpdatedState(onUnavailable)
    AndroidView(
        factory = { context ->
            createEngineWebView(
                context, onReady = { ready = true }, onSheet = { picture(it) }, onView = { tilt(it) }, page = "gemlab.html",
                background = android.graphics.Color.rgb(11, 21, 18), onError = { lost() }
            ).also { web = it }
        },
        modifier = modifier.fillMaxSize()
    )
    LaunchedEffect(ready, json) {
        if (ready) web?.evaluateJavascript("window.lab.show(${JSONObject.quote(json)})", null)
    }
    LaunchedEffect(ready, snapshot) { if (ready && snapshot > 0) web?.evaluateJavascript("window.lab.snap(1440)", null) }
    // la lumière suit l'inclinaison du téléphone, sauf si les animations 3D sont coupées
    val context = LocalContext.current
    val motion = LocalMotion3D.current
    DisposableEffect(ready, sensors, motion) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
        if (!ready || !sensors || !motion || sensor == null) return@DisposableEffect onDispose { }
        val listener = object : SensorEventListener {
            private var x0 = Float.NaN
            private var y0 = 0f
            override fun onSensorChanged(e: SensorEvent) {
                val g = SensorManager.GRAVITY_EARTH
                val x = e.values[0] / g
                val y = e.values[1] / g
                // position de repos : celle où l'on tenait le téléphone en ouvrant la vue
                if (x0.isNaN()) { x0 = x; y0 = y }
                web?.evaluateJavascript(String.format(Locale.US, "window.lab.tilt(%.3f,%.3f)", (x - x0).coerceIn(-1f, 1f), (y - y0).coerceIn(-1f, 1f)), null)
            }
            override fun onAccuracyChanged(s: Sensor?, accuracy: Int) = Unit
        }
        manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        onDispose { manager.unregisterListener(listener) }
    }
    DisposableEffect(Unit) {
        onDispose { web?.apply { removeJavascriptInterface("AndroidRing"); destroy() } }
    }
}
