package mx.uanl.fime.voley

import mx.uanl.fime.voley.data.local.MatchEntity
import mx.uanl.fime.voley.domain.StatsCalculator
import mx.uanl.fime.voley.domain.UanlFaculties
import org.junit.Assert.*
import org.junit.Test

class StatsAndUanlCatalogTest {

    @Test
    fun `catalog has 10 distinct UANL rival faculties against FIME`() {
        assertEquals(10, UanlFaculties.RIVALS.size)
        val codes = UanlFaculties.RIVALS.map { it.code }.toSet()
        assertEquals(10, codes.size)
        assertFalse(codes.contains("FIME"))
        assertTrue(codes.contains("FACPYA"))
        assertTrue(codes.contains("FOD"))
        assertTrue(codes.contains("FIC"))
        assertTrue(codes.contains("FCQ"))
        assertTrue(codes.contains("MEDICINA"))
    }

    @Test
    fun `stats calculator aggregates season totals accurately`() {
        val sample = listOf(
            MatchEntity(
                opponentCode = "FACPYA", opponentName = "FACPYA", opponentMascot = "Elefantes",
                opponentColorHex = 0xFFE53935, matchDate = "Jue 19 Nov", matchTime = "17:30",
                venue = "Gimnasio FIME", tournamentPhase = "Oficial",
                fimeSets = 3, opponentSets = 1, setScores = "25-21, 22-25, 25-19, 25-18",
                durationSeconds = 5400, fimePossessionPct = 60, opponentPossessionPct = 40,
                fimeAces = 10, opponentAces = 4, fimeKills = 50, opponentKills = 40,
                fimeBlocks = 12, opponentBlocks = 6, fimeDigs = 40, opponentDigs = 35,
                fimeErrors = 12, opponentErrors = 18, fimeAttackEffPct = 50, opponentAttackEffPct = 30,
                mvpName = "Jugador #10"
            ),
            MatchEntity(
                opponentCode = "FOD", opponentName = "FOD", opponentMascot = "Guerreros",
                opponentColorHex = 0xFF00B0FF, matchDate = "Jue 19 Nov", matchTime = "19:30",
                venue = "Gimnasio FIME", tournamentPhase = "Oficial",
                fimeSets = 2, opponentSets = 3, setScores = "25-23, 21-25, 25-20, 20-25, 13-15",
                durationSeconds = 7000, fimePossessionPct = 50, opponentPossessionPct = 50,
                fimeAces = 6, opponentAces = 8, fimeKills = 60, opponentKills = 62,
                fimeBlocks = 10, opponentBlocks = 12, fimeDigs = 50, opponentDigs = 48,
                fimeErrors = 18, opponentErrors = 16, fimeAttackEffPct = 40, opponentAttackEffPct = 42,
                mvpName = "Jugador #4"
            )
        )

        val summary = StatsCalculator.summarize(sample)
        assertEquals(2, summary.totalMatches)
        assertEquals(1, summary.wins)
        assertEquals(1, summary.losses)
        assertEquals(50, summary.winRatePct)
        assertEquals(5, summary.setsWon)
        assertEquals(4, summary.setsLost)
        assertEquals(55, summary.avgPossessionPct)
        assertEquals(16, summary.totalAces)
        assertEquals(110, summary.totalKills)
        assertEquals(22, summary.totalBlocks)
        assertEquals(45, summary.avgAttackEffPct)
    }
}
