package bg.tu_varna.sit.si.abtmu.projectzar

import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import bg.tu_varna.sit.si.abtmu.projectzar.ui.RollViewModel
import bg.tu_varna.sit.si.abtmu.projectzar.ui.navigation.DiceRoute
import bg.tu_varna.sit.si.abtmu.projectzar.ui.theme.ProjectZarTheme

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
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
