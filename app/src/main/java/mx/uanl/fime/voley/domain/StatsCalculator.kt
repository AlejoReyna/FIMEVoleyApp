package mx.uanl.fime.voley.domain

import mx.uanl.fime.voley.data.local.MatchEntity

data class SeasonSummaryStats(
    val totalMatches: Int,
    val wins: Int,
    val losses: Int,
    val winRatePct: Int,
    val setsWon: Int,
    val setsLost: Int,
    val avgPossessionPct: Int,
    val totalAces: Int,
    val totalKills: Int,
    val totalBlocks: Int,
    val avgAttackEffPct: Int
)

object StatsCalculator {
    fun summarize(matches: List<MatchEntity>): SeasonSummaryStats {
        if (matches.isEmpty()) {
            return SeasonSummaryStats(0, 0, 0, 0, 0, 0, 50, 0, 0, 0, 0)
        }
        val wins = matches.count { it.isWin }
        val losses = matches.size - wins
        return SeasonSummaryStats(
            totalMatches = matches.size,
            wins = wins,
            losses = losses,
            winRatePct = (wins * 100) / matches.size,
            setsWon = matches.sumOf { it.fimeSets },
            setsLost = matches.sumOf { it.opponentSets },
            avgPossessionPct = matches.map { it.fimePossessionPct }.average().toInt(),
            totalAces = matches.sumOf { it.fimeAces },
            totalKills = matches.sumOf { it.fimeKills },
            totalBlocks = matches.sumOf { it.fimeBlocks },
            avgAttackEffPct = matches.map { it.fimeAttackEffPct }.average().toInt()
        )
    }
}
