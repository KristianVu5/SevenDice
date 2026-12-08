package bg.tu_varna.sit.si.abtmu.projectzar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import bg.tu_varna.sit.si.abtmu.projectzar.ui.theme.ProjectZarTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableStateOf
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.sqrt
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.sp
import bg.tu_varna.sit.si.abtmu.projectzar.sensors.ShakeDetector
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import bg.tu_varna.sit.si.abtmu.projectzar.ui.DiceQuantitySelector
import bg.tu_varna.sit.si.abtmu.projectzar.ui.RollViewModel
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import bg.tu_varna.sit.si.abtmu.projectzar.dice.supportedDiceSides
import bg.tu_varna.sit.si.abtmu.projectzar.ui.DiceCatalogScreen

private enum class DiceDestination {
    PREPARATION,
    CATALOG,
    TABLE
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val sensorManager = getSystemService(SensorManager::class.java)
        val hasAccelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
        val rollViewModel = ViewModelProvider(this)[RollViewModel::class.java]
        setContent {
            ProjectZarTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DiceRoute(
                        viewModel = rollViewModel,
                        hasAccelerometer = hasAccelerometer,
                        modifier = Modifier.padding(innerPadding )
                    )
                }
            }
        }
    }
}

@Composable
fun DiceRoute(
    viewModel: RollViewModel,
    hasAccelerometer: Boolean,
    modifier: Modifier = Modifier) {

    val destination = rememberSaveable {
        mutableStateOf(DiceDestination.PREPARATION)
    }

    val backToPreparation: () -> Unit = {
        destination.value = DiceDestination.PREPARATION
    }

    BackHandler(
        enabled = destination.value != DiceDestination.PREPARATION,
        onBack = backToPreparation
    )

    if (destination.value == DiceDestination.CATALOG) {
        Column(modifier = modifier) {
            Button(onClick = backToPreparation) {
                Text("Към подготовката")
            }

            DiceCatalogScreen()
        }
        return
    }

    if(destination.value == DiceDestination.TABLE) {
        val faces = viewModel.faces.collectAsStateWithLifecycle()
        val rollCount = viewModel.rollCount.collectAsStateWithLifecycle()


        Column(modifier = modifier) {
            Button(onClick = backToPreparation) {
                Text("Промени избора")
            }

            DiceScreen(
                sidesPerDie = viewModel.sidesPerDie,
                faces = faces.value,
                rollCount = rollCount.value,
                onRoll = viewModel::roll,
                hasAccelerometer = hasAccelerometer
            )
        }
        return
    }

    val quantities = supportedDiceSides.associateWith { sides ->
        viewModel.quantityFor(sides).collectAsStateWithLifecycle().value
    }
    val totalDice = quantities.values.sum()

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(onClick = { destination.value = DiceDestination.CATALOG }) {
            Text("Каталог на заровете")
        }

        for (pair in supportedDiceSides.chunked(2)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (sides in pair) {
                    DiceQuantitySelector(
                        sides = sides,
                        quantity = quantities.getValue(sides),
                        onQuantityChange = { viewModel.setQuantity(sides, it) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Button(
            enabled = totalDice > 0,
            onClick = {
                viewModel.prepareTable()
                destination.value = DiceDestination.TABLE
            }
        ) {
            Text("Към масата ($totalDice)")
        }
    }


}

@Composable
fun DiceScreen(
    sidesPerDie: List<Int>,
    faces: IntArray,
    rollCount: Int,
    onRoll: () -> Unit,
    hasAccelerometer: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {

        LazyRow {
            itemsIndexed(sidesPerDie) { index, sides ->
                Column {
                    Text(text = "$sides страни ")
                    AnimatedDie(
                        sides = sides,
                        face = faces[index],
                        rollCount = rollCount
                    )
                }
            }
        }

        if(rollCount > 0) {
            Text(text = "Общ сбор: ${faces.sum()}")
        }

        Button(onClick = onRoll) {
            Text(text = "Хвърли")
        }

        Text(text = "Брой хвърляния: $rollCount")

        val sensorMessage = if (hasAccelerometer) {
            "Акселерометърът е наличен."
        } else {
            "Устройството няма акселерометър. Използвай бутона \"Хвърли\"."
        }

        Text(text = sensorMessage)

        if(hasAccelerometer && !LocalInspectionMode.current) {
            AccelerometerZReading(onShake = onRoll)
        }

    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ProjectZarTheme {
        DiceScreen(
            sidesPerDie = listOf(6, 6, 20),
            faces = intArrayOf(3, 5, 17),
            rollCount = 1,
            onRoll = {},
            hasAccelerometer = true)
    }
}

@Composable
private fun AccelerometerZReading(onShake: () -> Unit) {
    val currentOnShake = rememberUpdatedState(onShake)
    val context = LocalContext.current
    val z = remember { mutableStateOf<Float?>(null) }
    val magnitude = remember { mutableStateOf<Float?>(null) }

    LifecycleResumeEffect(context) {
        val manager = context.getSystemService((SensorManager::class.java))
        val sensor = manager?.getDefaultSensor((Sensor.TYPE_ACCELEROMETER))

        val listener = object : SensorEventListener {

            private val shakeDetector = ShakeDetector()
            override  fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val axisZ = event.values[2]

                z.value = axisZ
                val total = sqrt(x * x + y * y + axisZ * axisZ)
                magnitude.value = total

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

    val reading = z.value
    if(reading == null) {
        Text(text = "Изчаквам първото измерване...")
    } else {
        Text(text = "z: %.1f m/s²".format(reading))
    }

    val total = magnitude.value
    if(total != null) {
        Text(text = "Общо ускорение: %.1f m/s²".format(total))
    }

}

@Composable
private fun AnimatedDie(sides: Int, face: Int, rollCount: Int) {
    val symbols = remember { listOf("⚀", "⚁", "⚂", "⚃", "⚄", "⚅") }

    val angle = animateFloatAsState(
        targetValue = rollCount * 1_080f,
        animationSpec = tween(durationMillis = 2_400, easing = LinearEasing),
        label = "Завъртане на зара"
    )

    Text(
        text = if (sides == 6) symbols[face - 1] else face.toString(),
        fontSize = 64.sp,
        modifier = Modifier.rotate(angle.value)
    )
}
