package com.example.repcounter.wear

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Switch
import androidx.wear.compose.material.Text
import com.example.repcounter.FakeMotionSource
import com.example.repcounter.RepCounter
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private val repCounter = RepCounter()
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private lateinit var dataClient: DataClient

    private var fakeSource: FakeMotionSource? = null
    private var fakeJob: Job? = null

    private var currentRepsState: MutableState<Int>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        dataClient = Wearable.getDataClient(this)

        setContent {
            val repsState = remember { mutableStateOf(0) }
            currentRepsState = repsState

            val debugEnabled = remember { mutableStateOf(false) }

            LaunchedEffect(debugEnabled.value) {
                if (debugEnabled.value) {
                    stopSensor()
                    startFakeMotion()
                } else {
                    stopFakeMotion()
                    startSensor()
                }
            }

            MaterialTheme {
                WearMainScreen(
                    reps = repsState.value,
                    debugEnabled = debugEnabled.value,
                    onToggleDebug = { debugEnabled.value = it },
                    onReset = {
                        repCounter.reset()
                        repsState.value = 0
                        sendReps(0)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        startSensor()
    }

    override fun onPause() {
        super.onPause()
        stopSensor()
        stopFakeMotion()
    }

    private fun startSensor() {
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    private fun stopSensor() {
        sensorManager.unregisterListener(this)
    }

    private fun startFakeMotion() {
        if (fakeJob != null) return
        fakeSource = FakeMotionSource()
        fakeJob = scope.launch {
            while (isActive) {
                val sample = fakeSource?.nextSample() ?: 0f
                val reps = repCounter.onSample(sample, System.currentTimeMillis())
                currentRepsState?.value = reps
                sendReps(reps)
                delay(20L)
            }
        }
    }

    private fun stopFakeMotion() {
        fakeJob?.cancel()
        fakeJob = null
        fakeSource = null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            val magnitude = sqrt(x * x + y * y + z * z)
            val reps = repCounter.onSample(magnitude, System.currentTimeMillis())
            currentRepsState?.value = reps
            sendReps(reps)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun sendReps(reps: Int) {
        val request = PutDataMapRequest.create("/reps").apply {
            dataMap.putInt("reps", reps)
            dataMap.putLong("timestamp", System.currentTimeMillis())
        }.asPutDataRequest().setUrgent()

        dataClient.putDataItem(request)
    }
}

@Composable
fun WearMainScreen(
    reps: Int,
    debugEnabled: Boolean,
    onToggleDebug: (Boolean) -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Reps", style = MaterialTheme.typography.title2)
        Text(text = "$reps", style = MaterialTheme.typography.title1)
        Button(onClick = onReset) {
            Text("Reset")
        }
        Text(text = "Debug")
        Switch(
            checked = debugEnabled,
            onCheckedChange = onToggleDebug
        )
    }
}
