package bg.tu_varna.sit.si.abtmu.projectzar

import android.content.Intent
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
import bg.tu_varna.sit.si.abtmu.projectzar.data.repository.RollRepository
import bg.tu_varna.sit.si.abtmu.projectzar.quickroll.EXTRA_ROLL_ID
import bg.tu_varna.sit.si.abtmu.projectzar.quickroll.QuickRollService
import bg.tu_varna.sit.si.abtmu.projectzar.ui.RollViewModel
import bg.tu_varna.sit.si.abtmu.projectzar.ui.navigation.DiceRoute
import bg.tu_varna.sit.si.abtmu.projectzar.ui.theme.ProjectZarTheme
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class MainActivity : ComponentActivity() {
    private val audioSettings by lazy { AudioSettings(applicationContext) }
    private val openResults = Channel<Long>(Channel.CONFLATED)

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_ProjectZar)
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) openNotificationResult(intent)
        enableEdgeToEdge()
        val sensorManager = getSystemService(SensorManager::class.java)
        val hasAccelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
        val factory = viewModelFactory {
            initializer {
                val repository = RollRepository.from(applicationContext)
                RollViewModel(
                    savedState = createSavedStateHandle(),
                    historyFlow = repository.observeRollHistory(),
                    statisticsFlow = repository.observeStatistics(),
                    getRoll = repository::getRoll,
                    deleteHistory = repository::deleteHistory,
                    saveRoll = repository::saveRoll
                )
            }
        }
        val rollViewModel = ViewModelProvider(this, factory)[RollViewModel::class.java]
        val resultRequests = openResults.receiveAsFlow()
        setContent {
            ProjectZarTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DiceRoute(
                        viewModel = rollViewModel,
                        audioSettings = audioSettings,
                        resultRequests = resultRequests,
                        hasAccelerometer = hasAccelerometer,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openNotificationResult(intent)
    }

    private fun openNotificationResult(intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ROLL_ID, 0)
        if (id > 0) openResults.trySend(id)
    }

    override fun onStart() {
        super.onStart()
        QuickRollService.setGameVisible(true)
        audioSettings.startMusicIfEnabled()
    }

    override fun onStop() {
        // A rotation replaces the activity while the game stays visible.
        if (!isChangingConfigurations) {
            QuickRollService.setGameVisible(false)
            audioSettings.stopMusicForBackground()
        }
        super.onStop()
    }
}
