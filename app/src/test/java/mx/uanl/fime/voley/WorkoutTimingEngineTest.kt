package mx.uanl.fime.voley

import mx.uanl.fime.voley.data.local.RoutineWithExercises
import mx.uanl.fime.voley.data.local.WorkoutExerciseEntity
import mx.uanl.fime.voley.data.local.WorkoutRoutineEntity
import mx.uanl.fime.voley.domain.WorkoutTimingEngine
import org.junit.Assert.*
import org.junit.Test

class WorkoutTimingEngineTest {

    private fun sampleRoutine(): RoutineWithExercises {
        val routine = WorkoutRoutineEntity(
            id = 1L,
            title = "Activación Pre-Partido FIME",
            category = "Calentamiento",
            difficulty = "Básico",
            description = "Prueba de timing",
            defaultRestSeconds = 10,
            estimatedCalories = 100,
            accentColorHex = 0xFF00E676
        )
        val exercises = listOf(
            WorkoutExerciseEntity(1L, 1L, 0, "Ejercicio A", 30, "Instrucción A", "Cardio"),
            WorkoutExerciseEntity(2L, 1L, 1, "Ejercicio B", 20, "Instrucción B", "Agilidad")
        )
        return RoutineWithExercises(routine, exercises)
    }

    @Test
    fun `clamp helpers keep rest and work adjustments within safe bounds`() {
        assertEquals(5, WorkoutTimingEngine.clampRestSeconds(5, -5))
        assertEquals(60, WorkoutTimingEngine.clampRestSeconds(60, 5))
        assertEquals(20, WorkoutTimingEngine.clampRestSeconds(15, 5))

        assertEquals(-15, WorkoutTimingEngine.clampWorkDeltaSeconds(-15, -5))
        assertEquals(30, WorkoutTimingEngine.clampWorkDeltaSeconds(30, 5))
        assertEquals(5, WorkoutTimingEngine.clampWorkDeltaSeconds(0, 5))
    }

    @Test
    fun `starting routine applies custom timing and starts at exercise 0`() {
        val state = WorkoutTimingEngine.startRoutine(
            routine = sampleRoutine(),
            restSeconds = 15,
            workDeltaSeconds = 5,
            autoStart = true
        )
        assertNotNull(state)
        assertEquals(0, state!!.currentIndex)
        assertFalse(state.isRestPhase)
        assertEquals(35, state.secondsRemaining)
        assertEquals(35, state.phaseTotalSeconds)
        assertEquals("00:35", state.formattedRemaining)
        assertTrue(state.isRunning)
    }

    @Test
    fun `countdown ticks decrement remaining time and progress fraction increases`() {
        var state = WorkoutTimingEngine.startRoutine(sampleRoutine(), 10, 0, autoStart = true)!!
        val r1 = WorkoutTimingEngine.tickOneSecond(state)
        assertFalse(r1.justCompletedSession)
        assertEquals(29, r1.state.secondsRemaining)
        assertEquals(1, r1.state.totalElapsedSeconds)
        assertTrue(r1.state.progressFraction > 0f)
    }

    @Test
    fun `completing work phase transitions to rest and then to next exercise`() {
        var state = WorkoutTimingEngine.startRoutine(sampleRoutine(), restSeconds = 12, workDeltaSeconds = 0)!!
            .copy(secondsRemaining = 1)

        // Last second of exercise 0 -> enters rest phase
        val toRest = WorkoutTimingEngine.tickOneSecond(state)
        assertFalse(toRest.justCompletedSession)
        assertTrue(toRest.state.isRestPhase)
        assertEquals(12, toRest.state.secondsRemaining)
        assertEquals(0, toRest.state.currentIndex)

        // Last second of rest -> enters exercise 1 work phase
        val toEx2 = WorkoutTimingEngine.tickOneSecond(toRest.state.copy(secondsRemaining = 1))
        assertFalse(toEx2.justCompletedSession)
        assertFalse(toEx2.state.isRestPhase)
        assertEquals(1, toEx2.state.currentIndex)
        assertEquals(20, toEx2.state.secondsRemaining)
        assertEquals("Ejercicio B", toEx2.state.currentExercise?.name)
    }

    @Test
    fun `completing last exercise marks routine completed and signals session save`() {
        val nearEnd = WorkoutTimingEngine.startRoutine(sampleRoutine(), restSeconds = 10, workDeltaSeconds = 0)!!
            .copy(currentIndex = 1, isRestPhase = false, secondsRemaining = 1, totalElapsedSeconds = 59)

        val finished = WorkoutTimingEngine.tickOneSecond(nearEnd)
        assertTrue(finished.justCompletedSession)
        assertTrue(finished.state.isCompleted)
        assertFalse(finished.state.isRunning)
        assertEquals(0, finished.state.secondsRemaining)
        assertEquals(60, finished.state.totalElapsedSeconds)
    }

    @Test
    fun `previous exercise rewinds cleanly out of rest phase`() {
        val state = WorkoutTimingEngine.startRoutine(sampleRoutine(), restSeconds = 10, workDeltaSeconds = 5)!!
            .copy(currentIndex = 1, isRestPhase = true, secondsRemaining = 4)

        val rewound = WorkoutTimingEngine.previousExercise(state)
        assertEquals(0, rewound.currentIndex)
        assertFalse(rewound.isRestPhase)
        assertEquals(35, rewound.secondsRemaining)
        assertFalse(rewound.isCompleted)
    }
}
