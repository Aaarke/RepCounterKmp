package com.example.repcounter

import kotlin.math.PI
import kotlin.math.sin

class FakeMotionSource(
    private val amplitude: Float = 5f,
    private val base: Float = 9.8f,
    private val frequencyHz: Float = 1.5f,
    private val dtSeconds: Float = 0.02f
) : MotionSource {

    private var t: Float = 0f

    override fun nextSample(): Float {
        val value = base + amplitude * sin(2f * PI.toFloat() * frequencyHz * t)
        t += dtSeconds
        return value
    }
}

