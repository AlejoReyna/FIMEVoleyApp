package mx.uanl.fime.voley.domain

enum class TeamSide {
    FIME, OPPONENT
}

enum class LiveActionType(val label: String, val shortTag: String) {
    KILL("Remate Exitoso", "REMATE"),
    ACE("Saque Directo (Ace)", "ACE"),
    BLOCK("Bloqueo Punto", "BLOQUEO"),
    OPPONENT_ERROR("Error del Rival", "ERROR"),
    DIG("Defensa / Recepción", "DEFENSA")
}

data class SetScore(
    val setNumber: Int,
    val fimePoints: Int,
    val opponentPoints: Int
)

data class LivePlayEvent(
    val id: Long,
    val setNumber: Int,
    val elapsedSeconds: Int,
    val teamSide: TeamSide,
    val actionType: LiveActionType,
    val description: String,
    val scoreSnapshot: String,
    val ballTargetX: Float, // 0f..1f across court (0..0.5 FIME side, 0.5..1.0 Opponent side)
    val ballTargetY: Float  // 0f..1f vertically
)

data class LiveMatchState(
    val opponent: UanlFaculty = UanlFaculties.RIVALS.first(),
    val venue: String = UanlFaculties.RIVALS.first().defaultVenue,
    val currentSet: Int = 1,
    val fimeSets: Int = 0,
    val opponentSets: Int = 0,
    val fimePoints: Int = 0,
    val opponentPoints: Int = 0,
    val completedSets: List<SetScore> = emptyList(),
    val possession: TeamSide = TeamSide.FIME,
    val fimeRotationIndex: Int = 0,
    val opponentRotationIndex: Int = 0,
    val elapsedSeconds: Int = 0,
    val isTimerRunning: Boolean = false,
    val isMatchFinished: Boolean = false,
    val fimePossessionTicks: Int = 12,
    val opponentPossessionTicks: Int = 10,
    val fimeAces: Int = 0,
    val opponentAces: Int = 0,
    val fimeKills: Int = 0,
    val opponentKills: Int = 0,
    val fimeBlocks: Int = 0,
    val opponentBlocks: Int = 0,
    val fimeDigs: Int = 0,
    val opponentDigs: Int = 0,
    val fimeErrors: Int = 0,
    val opponentErrors: Int = 0,
    val fimeStreak: Int = 0,
    val opponentStreak: Int = 0,
    val ballX: Float = 0.22f,
    val ballY: Float = 0.50f,
    val lastBallOriginX: Float = 0.14f,
    val lastBallOriginY: Float = 0.50f,
    val tickerMessage: String = "SAQUE INICIAL · OSOS FIME LISTOS EN CANCHA",
    val tickerHighlightSide: TeamSide = TeamSide.FIME,
    val playByPlay: List<LivePlayEvent> = emptyList(),
    val isAutoSimulating: Boolean = false,
    val savedFeedback: String? = null
) {
    val fimePossessionPct: Int
        get() {
            val total = (fimePossessionTicks + opponentPossessionTicks).coerceAtLeast(1)
            return ((fimePossessionTicks * 100f) / total).toInt().coerceIn(5, 95)
        }

    val opponentPossessionPct: Int
        get() = 100 - fimePossessionPct

    val fimeAttackEffPct: Int
        get() {
            val attempts = (fimeKills + fimeAces + fimeBlocks + fimeErrors).coerceAtLeast(1)
            return (((fimeKills + fimeAces + fimeBlocks - fimeErrors).coerceAtLeast(0) * 100f) / attempts)
                .toInt()
                .coerceIn(0, 100)
        }

    val opponentAttackEffPct: Int
        get() {
            val attempts = (opponentKills + opponentAces + opponentBlocks + opponentErrors).coerceAtLeast(1)
            return (((opponentKills + opponentAces + opponentBlocks - opponentErrors).coerceAtLeast(0) * 100f) / attempts)
                .toInt()
                .coerceIn(0, 100)
        }

    val formattedTimer: String
        get() {
            val mins = elapsedSeconds / 60
            val secs = elapsedSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }

    val setScoresSummary: String
        get() {
            val all = completedSets.toMutableList()
            if (!isMatchFinished && (fimePoints > 0 || opponentPoints > 0)) {
                all.add(SetScore(currentSet, fimePoints, opponentPoints))
            }
            return if (all.isEmpty()) "0-0" else all.joinToString(", ") { "${it.fimePoints}-${it.opponentPoints}" }
        }
}

object VolleyballMatchEngine {

    fun targetPointsForSet(setNumber: Int): Int = if (setNumber >= 5) 15 else 25

    fun isSetWon(pointsA: Int, pointsB: Int, setNumber: Int): Boolean {
        val target = targetPointsForSet(setNumber)
        return pointsA >= target && (pointsA - pointsB) >= 2
    }

    fun recordAction(
        state: LiveMatchState,
        beneficiary: TeamSide,
        action: LiveActionType,
        playerHint: String? = null,
        zoneSeed: Int = state.playByPlay.size + 1
    ): LiveMatchState {
        if (state.isMatchFinished) return state

        // DIG does not award a point; it keeps/transfers possession & boosts defense stat
        if (action == LiveActionType.DIG) {
            val targetX = if (beneficiary == TeamSide.FIME) 0.24f else 0.76f
            val targetY = 0.22f + ((zoneSeed * 19) % 56) / 100f
            val actor = if (beneficiary == TeamSide.FIME) (playerHint ?: "Líbero FIME") else state.opponent.code
            val event = LivePlayEvent(
                id = System.nanoTime(),
                setNumber = state.currentSet,
                elapsedSeconds = state.elapsedSeconds,
                teamSide = beneficiary,
                actionType = action,
                description = "Recepción clave de $actor — mantiene posesión",
                scoreSnapshot = "${state.fimePoints} - ${state.opponentPoints}",
                ballTargetX = targetX,
                ballTargetY = targetY
            )
            return state.copy(
                possession = beneficiary,
                fimeDigs = state.fimeDigs + if (beneficiary == TeamSide.FIME) 1 else 0,
                opponentDigs = state.opponentDigs + if (beneficiary == TeamSide.OPPONENT) 1 else 0,
                fimePossessionTicks = state.fimePossessionTicks + if (beneficiary == TeamSide.FIME) 3 else 0,
                opponentPossessionTicks = state.opponentPossessionTicks + if (beneficiary == TeamSide.OPPONENT) 3 else 0,
                lastBallOriginX = state.ballX,
                lastBallOriginY = state.ballY,
                ballX = targetX,
                ballY = targetY,
                tickerMessage = "DEFENSA · ${event.description.uppercase()}",
                tickerHighlightSide = beneficiary,
                playByPlay = (listOf(event) + state.playByPlay).take(40)
            )
        }

        val previousPossession = state.possession
        val newFimePoints = state.fimePoints + if (beneficiary == TeamSide.FIME) 1 else 0
        val newOppPoints = state.opponentPoints + if (beneficiary == TeamSide.OPPONENT) 1 else 0

        val newFimeRotation = if (beneficiary == TeamSide.FIME && previousPossession != TeamSide.FIME) {
            (state.fimeRotationIndex + 1) % 6
        } else state.fimeRotationIndex

        val newOppRotation = if (beneficiary == TeamSide.OPPONENT && previousPossession != TeamSide.OPPONENT) {
            (state.opponentRotationIndex + 1) % 6
        } else state.opponentRotationIndex

        val (originX, targetX) = when {
            beneficiary == TeamSide.FIME && action == LiveActionType.ACE -> 0.08f to 0.84f
            beneficiary == TeamSide.FIME && action == LiveActionType.BLOCK -> 0.48f to 0.62f
            beneficiary == TeamSide.FIME && action == LiveActionType.KILL -> 0.38f to 0.80f
            beneficiary == TeamSide.FIME -> 0.68f to 0.92f
            action == LiveActionType.ACE -> 0.92f to 0.16f
            action == LiveActionType.BLOCK -> 0.52f to 0.38f
            action == LiveActionType.KILL -> 0.62f to 0.20f
            else -> 0.32f to 0.08f
        }
        val originY = 0.25f + ((zoneSeed * 13) % 50) / 100f
        val targetY = 0.20f + ((zoneSeed * 29) % 60) / 100f

        val teamLabel = if (beneficiary == TeamSide.FIME) "FIME" else state.opponent.code
        val actionDesc = when (action) {
            LiveActionType.KILL -> if (playerHint != null) "Remate contundente de $playerHint ($teamLabel)" else "Remate ganador de $teamLabel"
            LiveActionType.ACE -> if (playerHint != null) "¡ACE! Saque directo de $playerHint ($teamLabel)" else "¡ACE! Saque imparable de $teamLabel"
            LiveActionType.BLOCK -> if (playerHint != null) "Bloqueo en red de $playerHint ($teamLabel)" else "Muro defensivo — Bloqueo de $teamLabel"
            LiveActionType.OPPONENT_ERROR -> {
                val faulty = if (beneficiary == TeamSide.FIME) state.opponent.code else "FIME"
                "Error no forzado de $faulty · Punto para $teamLabel"
            }
            LiveActionType.DIG -> "Recepción de $teamLabel"
        }

        val setWonByFime = isSetWon(newFimePoints, newOppPoints, state.currentSet)
        val setWonByOpp = isSetWon(newOppPoints, newFimePoints, state.currentSet)

        val updatedCompletedSets = state.completedSets.toMutableList()
        var nextFimeSets = state.fimeSets
        var nextOppSets = state.opponentSets
        var nextSet = state.currentSet
        var finalFimePoints = newFimePoints
        var finalOppPoints = newOppPoints
        var matchFinished = false
        var bannerMsg = "${action.shortTag} $teamLabel · $actionDesc"

        if (setWonByFime) {
            updatedCompletedSets.add(SetScore(state.currentSet, newFimePoints, newOppPoints))
            nextFimeSets += 1
            if (nextFimeSets >= 3) {
                matchFinished = true
                bannerMsg = "¡VICTORIA DE OSOS FIME ($nextFimeSets - $nextOppSets)!"
            } else {
                nextSet += 1
                finalFimePoints = 0
                finalOppPoints = 0
                bannerMsg = "¡SET ${state.currentSet} PARA FIME ($newFimePoints-$newOppPoints)!"
            }
        } else if (setWonByOpp) {
            updatedCompletedSets.add(SetScore(state.currentSet, newFimePoints, newOppPoints))
            nextOppSets += 1
            if (nextOppSets >= 3) {
                matchFinished = true
                bannerMsg = "FIN DEL PARTIDO · ${state.opponent.code} GANA ($nextFimeSets - $nextOppSets)"
            } else {
                nextSet += 1
                finalFimePoints = 0
                finalOppPoints = 0
                bannerMsg = "SET ${state.currentSet} PARA ${state.opponent.code} ($newFimePoints-$newOppPoints)"
            }
        }

        val event = LivePlayEvent(
            id = System.nanoTime(),
            setNumber = state.currentSet,
            elapsedSeconds = state.elapsedSeconds,
            teamSide = beneficiary,
            actionType = action,
            description = actionDesc,
            scoreSnapshot = "$newFimePoints - $newOppPoints",
            ballTargetX = targetX,
            ballTargetY = targetY
        )

        return state.copy(
            currentSet = nextSet,
            fimeSets = nextFimeSets,
            opponentSets = nextOppSets,
            fimePoints = finalFimePoints,
            opponentPoints = finalOppPoints,
            completedSets = updatedCompletedSets,
            possession = beneficiary,
            fimeRotationIndex = newFimeRotation,
            opponentRotationIndex = newOppRotation,
            isMatchFinished = matchFinished,
            isTimerRunning = if (matchFinished) false else state.isTimerRunning,
            isAutoSimulating = if (matchFinished) false else state.isAutoSimulating,
            fimePossessionTicks = state.fimePossessionTicks + if (beneficiary == TeamSide.FIME) 4 else 1,
            opponentPossessionTicks = state.opponentPossessionTicks + if (beneficiary == TeamSide.OPPONENT) 4 else 1,
            fimeAces = state.fimeAces + if (beneficiary == TeamSide.FIME && action == LiveActionType.ACE) 1 else 0,
            opponentAces = state.opponentAces + if (beneficiary == TeamSide.OPPONENT && action == LiveActionType.ACE) 1 else 0,
            fimeKills = state.fimeKills + if (beneficiary == TeamSide.FIME && action == LiveActionType.KILL) 1 else 0,
            opponentKills = state.opponentKills + if (beneficiary == TeamSide.OPPONENT && action == LiveActionType.KILL) 1 else 0,
            fimeBlocks = state.fimeBlocks + if (beneficiary == TeamSide.FIME && action == LiveActionType.BLOCK) 1 else 0,
            opponentBlocks = state.opponentBlocks + if (beneficiary == TeamSide.OPPONENT && action == LiveActionType.BLOCK) 1 else 0,
            // Opponent error increments the faulty team's errors
            fimeErrors = state.fimeErrors + if (beneficiary == TeamSide.OPPONENT && action == LiveActionType.OPPONENT_ERROR) 1 else 0,
            opponentErrors = state.opponentErrors + if (beneficiary == TeamSide.FIME && action == LiveActionType.OPPONENT_ERROR) 1 else 0,
            fimeStreak = if (beneficiary == TeamSide.FIME) state.fimeStreak + 1 else 0,
            opponentStreak = if (beneficiary == TeamSide.OPPONENT) state.opponentStreak + 1 else 0,
            lastBallOriginX = originX,
            lastBallOriginY = originY,
            ballX = targetX,
            ballY = targetY,
            tickerMessage = bannerMsg,
            tickerHighlightSide = beneficiary,
            playByPlay = (listOf(event) + state.playByPlay).take(40),
            savedFeedback = null
        )
    }

    fun togglePossession(state: LiveMatchState): LiveMatchState {
        val next = if (state.possession == TeamSide.FIME) TeamSide.OPPONENT else TeamSide.FIME
        val nextX = if (next == TeamSide.FIME) 0.16f else 0.84f
        val label = if (next == TeamSide.FIME) "OSOS FIME" else state.opponent.code
        return state.copy(
            possession = next,
            lastBallOriginX = state.ballX,
            lastBallOriginY = state.ballY,
            ballX = nextX,
            ballY = 0.50f,
            tickerMessage = "CAMBIO DE POSESIÓN · SAQUE PARA $label",
            tickerHighlightSide = next
        )
    }

    fun tickTimer(state: LiveMatchState): LiveMatchState {
        if (!state.isTimerRunning || state.isMatchFinished) return state
        return state.copy(
            elapsedSeconds = state.elapsedSeconds + 1,
            fimePossessionTicks = state.fimePossessionTicks + if (state.possession == TeamSide.FIME) 1 else 0,
            opponentPossessionTicks = state.opponentPossessionTicks + if (state.possession == TeamSide.OPPONENT) 1 else 0
        )
    }
}
