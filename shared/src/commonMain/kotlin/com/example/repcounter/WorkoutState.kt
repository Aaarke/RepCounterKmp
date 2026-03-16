package com.example.repcounter

data class WorkoutState(
    val reps: Int = 0,
    val isActive: Boolean = false
) {
    fun start(): WorkoutState = copy(isActive = true)
    fun stop(): WorkoutState = copy(isActive = false)
    fun reset(): WorkoutState = copy(reps = 0)
}

