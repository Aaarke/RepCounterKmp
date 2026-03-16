package com.example.repcounter.android.wear

import android.util.Log
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

object WearRepsEvents {
    val repsFlow = MutableSharedFlow<Int>(extraBufferCapacity = 1)
}

class WearRepsListenerService : WearableListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        Log.d("WearSync", "onDataChanged triggered with ${dataEvents.count} events")
        for (event in dataEvents) {
            if (event.type == DataEvent.TYPE_CHANGED) {
                val uri = event.dataItem.uri
                Log.d("WearSync", "Data changed at path: ${uri.path}")
                if (uri.path == "/reps") {
                    val dataMapItem = DataMapItem.fromDataItem(event.dataItem)
                    val reps = dataMapItem.dataMap.getInt("reps", 0)
                    Log.d("WearSync", "Received reps from watch: $reps")
                    scope.launch {
                        WearRepsEvents.repsFlow.emit(reps)
                    }
                }
            }
        }
    }
}
