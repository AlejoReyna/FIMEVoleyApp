package mx.uanl.fime.voley.domain

import mx.uanl.fime.voley.data.local.RoutineWithExercises
import mx.uanl.fime.voley.data.local.WorkoutExerciseEntity

data class ActiveWorkoutState(
    val routineWithExercises: RoutineWithExercises,
    val currentIndex: Int = 0,
    val isRestPhase: Boolean = false,
    val secondsRemaining: Int = 0,
    val phaseTotalSeconds: Int = 1,
    val restSecondsConfigured: Int = 15,
    val workBonusSeconds: Int = 0,
    val isRunning: Boolean = false,
    val isCompleted: Boolean = false,
    val totalElapsedSeconds: Int = 0
) {
    val currentExercise: WorkoutExerciseEntity?
        get() = routineWithExercises.orderedExercises.getOrNull(currentIndex)

    val nextExercise: WorkoutExerciseEntity?
        get() = routineWithExercises.orderedExercises.getOrNull(currentIndex + 1)

    val progressFraction: Float
        get() = if (phaseTotalSeconds <= 0) 0f
        else (1f - (secondsRemaining.toFloat() / phaseTotalSeconds.toFloat())).coerceIn(0f, 1f)

    val formattedRemaining: String
        get() = "%02d:%02d".format(secondsRemaining / 60, secondsRemaining % 60)
}

data class WorkoutTransitionResult(
    val state: ActiveWorkoutState,
    val justCompletedSession: Boolean = false
)

object WorkoutTimingEngine {

    fun clampRestSeconds(current: Int, delta: Int): Int =
        (current + delta).coerceIn(5, 60)

    fun clampWorkDeltaSeconds(current: Int, delta: Int): Int =
        (current + delta).coerceIn(-15, 30)

    fun startRoutine(
        routine: RoutineWithExercises,
        restSeconds: Int,
        workDeltaSeconds: Int,
        autoStart: Boolean = true
    ): ActiveWorkoutState? {
        val exercises = routine.orderedExercises
        if (exercises.isEmpty()) return null
        val firstDuration = (exercises.first().durationSeconds + workDeltaSeconds).coerceAtLeast(10)
        return ActiveWorkoutState(
            routineWithExercises = routine,
            currentIndex = 0,
            isRestPhase = false,
            secondsRemaining = firstDuration,
            phaseTotalSeconds = firstDuration,
            restSecondsConfigured = restSeconds.coerceIn(5, 60),
            workBonusSeconds = workDeltaSeconds.coerceIn(-15, 30),
            isRunning = autoStart,
            isCompleted = false,
            totalElapsedSeconds = 0
        )
    }

    fun tickOneSecond(current: ActiveWorkoutState): WorkoutTransitionResult {
        if (!current.isRunning || current.isCompleted) {
            return WorkoutTransitionResult(current, justCompletedSession = false)
        }
        return if (current.secondsRemaining > 1) {
            WorkoutTransitionResult(
                state = current.copy(
                    secondsRemaining = current.secondsRemaining - 1,
                    totalElapsedSeconds = current.totalElapsedSeconds + 1
                ),
                justCompletedSession = false
            )
        } else {
            advancePhase(current)
        }
    }

    fun advancePhase(current: ActiveWorkoutState): WorkoutTransitionResult {
        val exercises = current.routineWithExercises.orderedExercises
        if (current.isCompleted || exercises.isEmpty()) {
            return WorkoutTransitionResult(current, justCompletedSession = false)
        }

        return if (!current.isRestPhase) {
            val isLast = current.currentIndex >= exercises.lastIndex
            if (isLast) {
                WorkoutTransitionResult(
                    state = current.copy(
                        secondsRemaining = 0,
                        isRunning = false,
                        isCompleted = true,
                        totalElapsedSeconds = current.totalElapsedSeconds + 1
                    ),
                    justCompletedSession = true
                )
            } else {
                val rest = current.restSecondsConfigured.coerceAtLeast(5)
                WorkoutTransitionResult(
                    state = current.copy(
                        isRestPhase = true,
                        secondsRemaining = rest,
                        phaseTotalSeconds = rest,
                        totalElapsedSeconds = current.totalElapsedSeconds + 1
                    ),
                    justCompletedSession = false
                )
            }
        } else {
            val nextIdx = (current.currentIndex + 1).coerceAtMost(exercises.lastIndex)
            val nextDuration = (exercises[nextIdx].durationSeconds + current.workBonusSeconds).coerceAtLeast(10)
            WorkoutTransitionResult(
                state = current.copy(
                    currentIndex = nextIdx,
                    isRestPhase = false,
                    secondsRemaining = nextDuration,
                    phaseTotalSeconds = nextDuration,
                    totalElapsedSeconds = current.totalElapsedSeconds + 1
                ),
                justCompletedSession = false
            )
        }
    }

    fun previousExercise(current: ActiveWorkoutState): ActiveWorkoutState {
        val exercises = current.routineWithExercises.orderedExercises
        if (exercises.isEmpty()) return current
        val prevIndex = (current.currentIndex - 1).coerceAtLeast(0)
        val duration = (exercises[prevIndex].durationSeconds + current.workBonusSeconds).coerceAtLeast(10)
        return current.copy(
            currentIndex = prevIndex,
            isRestPhase = false,
            secondsRemaining = duration,
            phaseTotalSeconds = duration,
            isCompleted = false
        )
    }
}
