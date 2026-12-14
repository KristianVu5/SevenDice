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
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import bg.tu_varna.sit.si.abtmu.projectzar.audio.AudioSettings
import bg.tu_varna.sit.si.abtmu.projectzar.data.local.AppDatabase
import bg.tu_varna.sit.si.abtmu.projectzar.data.repository.RollRepository
import bg.tu_varna.sit.si.abtmu.projectzar.ui.RollViewModel
import bg.tu_varna.sit.si.abtmu.projectzar.ui.navigation.DiceRoute
import bg.tu_varna.sit.si.abtmu.projectzar.ui.theme.ProjectZarTheme

class MainActivity : ComponentActivity() {
    private val audioSettings by lazy { AudioSettings(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_ProjectZar)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val sensorManager = getSystemService(SensorManager::class.java)
        val hasAccelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
        val factory = viewModelFactory {
            initializer {
                val database = AppDatabase.getInstance(applicationContext)
                val repository = RollRepository(database.diceTypeDao(), database.rollDao())
                RollViewModel(createSavedStateHandle(),
                    repository.observeRollHistory(),
                    statisticsFlow = repository.observeStatistics(),
                    getRoll = repository::getRoll,
                    deleteHistory = repository::deleteHistory,
                    saveRoll = repository::saveRoll)
            }
        }
        val rollViewModel = ViewModelProvider(this, factory)[RollViewModel::class.java]
        setContent {
            ProjectZarTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DiceRoute(
                        viewModel = rollViewModel,
                        audioSettings = audioSettings,
                        hasAccelerometer = hasAccelerometer,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        audioSettings.startMusicIfEnabled()
    }

    override fun onStop() {
        // A rotation replaces the activity while the game stays visible.
        if (!isChangingConfigurations) audioSettings.stopMusicForBackground()
        super.onStop()
    }
}
