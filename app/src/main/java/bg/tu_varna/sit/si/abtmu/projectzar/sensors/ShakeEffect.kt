package bg.tu_varna.sit.si.abtmu.projectzar.sensors

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
internal fun ShakeEffect(onShake: () -> Unit) {
    val currentOnShake = rememberUpdatedState(onShake)
    val context = LocalContext.current

    LifecycleResumeEffect(context) {
        val sensor = ShakeSensor(context) { currentOnShake.value() }
        sensor.start()
        onPauseOrDispose { sensor.stop() }
    }
}
