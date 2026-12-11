package bg.tu_varna.sit.si.abtmu.projectzar.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.sqrt

@Composable
internal fun ShakeEffect(onShake: () -> Unit) {
    val currentOnShake = rememberUpdatedState(onShake)
    val context = LocalContext.current

    LifecycleResumeEffect(context) {
        val manager = context.getSystemService((SensorManager::class.java))
        val sensor = manager?.getDefaultSensor((Sensor.TYPE_ACCELEROMETER))

        val listener = object : SensorEventListener {

            private val shakeDetector = ShakeDetector()
            override  fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val axisZ = event.values[2]
                val total = sqrt(x * x + y * y + axisZ * axisZ)

                if(shakeDetector.recordSample(total, event.timestamp)) {
                    currentOnShake.value()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

            }
        }

        if(manager != null && sensor != null) {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }

        onPauseOrDispose {
            manager?.unregisterListener(listener)
        }
    }
}