package fr.gemsofrod.encyclopedie.ui.motion

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlin.math.abs

/**
 * Inclinaison du téléphone par rapport à la façon dont il est tenu, de -1 à 1
 * sur chaque axe (x : gauche/droite, y : avant/arrière). La position neutre
 * suit lentement la main : couché ou debout, l'image revient au centre. Le
 * capteur n'est écouté que pendant que l'écran est affiché. Reste à zéro sans
 * capteur ou quand les animations 3D sont coupées.
 */
@Composable
fun rememberDeviceTilt(): State<Offset> {
    val tilt = remember { mutableStateOf(Offset.Zero) }
    val enabled = LocalMotion3D.current
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    DisposableEffect(enabled, owner) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_GRAVITY) ?: manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (!enabled || manager == null || sensor == null) {
            tilt.value = Offset.Zero
            return@DisposableEffect onDispose { }
        }
        val listener = TiltListener { tilt.value = it }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
                Lifecycle.Event.ON_PAUSE -> manager.unregisterListener(listener)
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            manager.unregisterListener(listener)
        }
    }
    return tilt
}

private class TiltListener(private val onTilt: (Offset) -> Unit) : SensorEventListener {
    private var neutral: Offset? = null
    private var smooth = Offset.Zero
    private var published = Offset.Zero

    override fun onSensorChanged(event: SensorEvent) {
        val now = Offset(-event.values[0], event.values[1]) / SensorManager.GRAVITY_EARTH
        val rest = neutral ?: now
        neutral = rest + (now - rest) * 0.015f
        val raw = (now - rest) * 2.6f
        val target = Offset(raw.x.coerceIn(-1f, 1f), raw.y.coerceIn(-1f, 1f))
        smooth += (target - smooth) * 0.14f
        // Téléphone posé : le bruit du capteur ne doit pas redessiner l'écran en continu.
        if (abs(smooth.x - published.x) > 0.004f || abs(smooth.y - published.y) > 0.004f) {
            published = smooth
            onTilt(smooth)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
