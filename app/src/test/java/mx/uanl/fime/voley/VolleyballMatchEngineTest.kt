package mx.uanl.fime.voley

import mx.uanl.fime.voley.domain.*
import org.junit.Assert.*
import org.junit.Test

class VolleyballMatchEngineTest {

    @Test
    fun `scoring point increments score, stat, and transfers possession`() {
        var state = LiveMatchState(
            opponent = UanlFaculties.findByCode("FACPYA"),
            possession = TeamSide.OPPONENT,
            fimePoints = 10,
            opponentPoints = 10
        )

        state = VolleyballMatchEngine.recordAction(state, TeamSide.FIME, LiveActionType.ACE, "Jugador #7")

        assertEquals(11, state.fimePoints)
        assertEquals(10, state.opponentPoints)
        assertEquals(1, state.fimeAces)
        assertEquals(TeamSide.FIME, state.possession)
        assertEquals(1, state.fimeRotationIndex) // Rotated on side-out
        assertEquals(1, state.playByPlay.size)
    }

    @Test
    fun `set requires 25 points with 2 point margin in sets 1 to 4`() {
        var state = LiveMatchState(fimePoints = 24, opponentPoints = 24, currentSet = 1)
        state = VolleyballMatchEngine.recordAction(state, TeamSide.FIME, LiveActionType.KILL)
        // 25-24 should NOT win the set yet
        assertEquals(0, state.fimeSets)
        assertEquals(1, state.currentSet)
        assertEquals(25, state.fimePoints)

        // 26-24 wins set 1
        state = VolleyballMatchEngine.recordAction(state, TeamSide.FIME, LiveActionType.BLOCK)
        assertEquals(1, state.fimeSets)
        assertEquals(2, state.currentSet)
        assertEquals(0, state.fimePoints)
        assertEquals(0, state.opponentPoints)
        assertEquals(1, state.completedSets.size)
        assertEquals(26, state.completedSets.first().fimePoints)
    }

    @Test
    fun `fifth set is decided at 15 points with 2 point lead and finishes match`() {
        var state = LiveMatchState(
            currentSet = 5,
            fimeSets = 2,
            opponentSets = 2,
            fimePoints = 14,
            opponentPoints = 12,
            isTimerRunning = true
        )
        state = VolleyballMatchEngine.recordAction(state, TeamSide.FIME, LiveActionType.KILL)

        assertTrue(state.isMatchFinished)
        assertEquals(3, state.fimeSets)
        assertFalse(state.isTimerRunning)
    }

    @Test
    fun `timer tick increments elapsed seconds and active team possession ticks`() {
        val state = LiveMatchState(
            elapsedSeconds = 60,
            isTimerRunning = true,
            possession = TeamSide.FIME,
            fimePossessionTicks = 10,
            opponentPossessionTicks = 10
        )
        val next = VolleyballMatchEngine.tickTimer(state)
        assertEquals(61, next.elapsedSeconds)
        assertEquals("01:01", next.formattedTimer)
        assertEquals(11, next.fimePossessionTicks)
        assertEquals(10, next.opponentPossessionTicks)
    }

    @Test
    fun `toggle possession flips active side`() {
        val initial = LiveMatchState(possession = TeamSide.FIME)
        val flipped = VolleyballMatchEngine.togglePossession(initial)
        assertEquals(TeamSide.OPPONENT, flipped.possession)
        val back = VolleyballMatchEngine.togglePossession(flipped)
        assertEquals(TeamSide.FIME, back.possession)
    }

    @Test
    fun `dig action updates defense stat without changing score`() {
        val initial = LiveMatchState(fimePoints = 5, opponentPoints = 7, possession = TeamSide.OPPONENT)
        val next = VolleyballMatchEngine.recordAction(initial, TeamSide.FIME, LiveActionType.DIG)
        assertEquals(5, next.fimePoints)
        assertEquals(7, next.opponentPoints)
        assertEquals(1, next.fimeDigs)
        assertEquals(TeamSide.FIME, next.possession)
    }
}
