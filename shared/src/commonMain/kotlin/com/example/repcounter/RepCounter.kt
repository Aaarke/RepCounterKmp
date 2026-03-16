package com.example.repcounter

class RepCounter(
    private val threshold: Float = 12.0f,
    private val hysteresis: Float = 2.0f,
    private val minIntervalMs: Long = 400L
) {
    var reps: Int = 0
        private set

    private var lastPeakTime: Long = 0L
    private var aboveThreshold: Boolean = false

    fun reset() {
        reps = 0
        lastPeakTime = 0L
        aboveThreshold = false
    }

    fun onSample(magnitude: Float, timestampMs: Long): Int {
        val upper = threshold
        val lower = threshold - hysteresis

        if (!aboveThreshold && magnitude >= upper) {
            aboveThreshold = true
        } else if (aboveThreshold && magnitude <= lower) {
            val sinceLast = timestampMs - lastPeakTime
            if (sinceLast >= minIntervalMs) {
                reps += 1
                lastPeakTime = timestampMs
            }
            aboveThreshold = false
        }

        return reps
    }
}

