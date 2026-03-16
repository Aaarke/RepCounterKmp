package com.example.repcounter.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.repcounter.FakeMotionSource
import com.example.repcounter.RepCounter
import com.example.repcounter.WorkoutState
import com.example.repcounter.android.wear.WearRepsEvents
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val state by viewModel.state.collectAsState()
                    LaunchedEffect(Unit) {
                        viewModel.observeWearReps()
                    }
                    PhoneMainScreen(
                        state = state,
                        onReset = { viewModel.reset() },
                        onToggleDebug = { enabled -> viewModel.setDebug(enabled) }
                    )
                }
            }
        }
    }
}

data class PhoneUiState(
    val workoutState: WorkoutState = WorkoutState(),
    val connected: Boolean = false,
    val debugEnabled: Boolean = false
)

class MainViewModel : ViewModel() {

    private val _state = MutableStateFlow(PhoneUiState())
    val state: StateFlow<PhoneUiState> = _state

    private val repCounter = RepCounter()
    private var debugJob: Job? = null

    fun observeWearReps() {
        viewModelScope.launch {
            WearRepsEvents.repsFlow.collect { reps ->
                // Only update from watch if we aren't in local debug mode
                if (!_state.value.debugEnabled) {
                    updateReps(reps)
                    setConnection(true)
                }
            }
        }
    }

    private fun updateReps(reps: Int) {
        _state.value = _state.value.copy(workoutState = _state.value.workoutState.copy(reps = reps))
    }

    fun setConnection(connected: Boolean) {
        _state.value = _state.value.copy(connected = connected)
    }

    fun reset() {
        repCounter.reset()
        updateReps(0)
    }

    fun setDebug(enabled: Boolean) {
        _state.value = _state.value.copy(debugEnabled = enabled)
        if (enabled) {
            startFakeMotion()
        } else {
            stopFakeMotion()
        }
    }

    private fun startFakeMotion() {
        debugJob?.cancel()
        val fakeSource = FakeMotionSource()
        debugJob = viewModelScope.launch {
            while (isActive) {
                val sample = fakeSource.nextSample()
                val reps = repCounter.onSample(sample, System.currentTimeMillis())
                updateReps(reps)
                delay(20L)
            }
        }
    }

    private fun stopFakeMotion() {
        debugJob?.cancel()
        debugJob = null
    }
}

@Composable
fun PhoneMainScreen(
    state: PhoneUiState,
    onReset: () -> Unit,
    onToggleDebug: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Reps: ${state.workoutState.reps}", style = MaterialTheme.typography.displayMedium)
        Text(text = if (state.connected) "Watch connected" else if (state.debugEnabled) "Debug Mode Active" else "Waiting for watch...")
        Button(onClick = onReset) {
            Text("Reset")
        }
        Text(text = "Debug (fake reps locally)")
        Switch(
            checked = state.debugEnabled,
            onCheckedChange = onToggleDebug
        )
    }
}
