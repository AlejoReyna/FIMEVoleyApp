package mx.uanl.fime.voley.data.repository

import kotlinx.coroutines.flow.Flow
import mx.uanl.fime.voley.data.local.*
import mx.uanl.fime.voley.domain.LiveMatchState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VoleyRepository(private val db: FimeVoleyDatabase) {
    private val matchDao = db.matchDao()
    private val playerDao = db.playerDao()
    private val workoutDao = db.workoutDao()
    private val profileDao = db.userProfileDao()

    fun observeMatches(): Flow<List<MatchEntity>> = matchDao.observeAllMatches()
    fun observeMatchEvents(matchId: Long): Flow<List<MatchEventEntity>> = matchDao.observeEventsForMatch(matchId)
    fun observePlayers(): Flow<List<PlayerEntity>> = playerDao.observeAllPlayers()
    fun observeRoutines(): Flow<List<RoutineWithExercises>> = workoutDao.observeRoutinesWithExercises()
    fun observeWorkoutSessions(): Flow<List<WorkoutSessionEntity>> = workoutDao.observeSessions()
    fun observeProfile(): Flow<UserProfileEntity?> = profileDao.observeProfile()

    suspend fun ensureSeeded() {
        DatabaseSeeder.seedIfEmpty(db)
    }

    private val mxLocale: Locale = Locale.Builder().setLanguage("es").setRegion("MX").build()

    suspend fun saveLiveMatch(state: LiveMatchState): Long {
        val now = Date()
        val dateStr = SimpleDateFormat("EEE dd MMM yyyy", mxLocale).format(now)
            .replaceFirstChar { it.uppercase() }
        val timeStr = SimpleDateFormat("HH:mm 'hrs'", mxLocale).format(now)

        val resolvedFimeSets = if (state.fimeSets == 0 && state.opponentSets == 0) {
            if (state.fimePoints >= state.opponentPoints) 1 else 0
        } else state.fimeSets

        val resolvedOppSets = if (state.fimeSets == 0 && state.opponentSets == 0) {
            if (state.opponentPoints > state.fimePoints) 1 else 0
        } else state.opponentSets

        val matchEntity = MatchEntity(
            opponentCode = state.opponent.code,
            opponentName = state.opponent.fullName,
            opponentMascot = state.opponent.mascot,
            opponentColorHex = state.opponent.colorHex,
            matchDate = dateStr,
            matchTime = timeStr,
            venue = state.venue,
            tournamentPhase = if (state.isMatchFinished) "Partido En Vivo (Finalizado)" else "Partido En Vivo (Guardado)",
            fimeSets = resolvedFimeSets,
            opponentSets = resolvedOppSets,
            setScores = state.setScoresSummary,
            durationSeconds = state.elapsedSeconds.coerceAtLeast(60),
            fimePossessionPct = state.fimePossessionPct,
            opponentPossessionPct = state.opponentPossessionPct,
            fimeAces = state.fimeAces,
            opponentAces = state.opponentAces,
            fimeKills = state.fimeKills,
            opponentKills = state.opponentKills,
            fimeBlocks = state.fimeBlocks,
            opponentBlocks = state.opponentBlocks,
            fimeDigs = state.fimeDigs,
            opponentDigs = state.opponentDigs,
            fimeErrors = state.fimeErrors,
            opponentErrors = state.opponentErrors,
            fimeAttackEffPct = state.fimeAttackEffPct,
            opponentAttackEffPct = state.opponentAttackEffPct,
            mvpName = "Osos FIME (${state.fimeKills} remates, ${state.fimeAces} aces)",
            isOfficialSchedule = false,
            notes = "Registrado desde el tablero en vivo con cronómetro (${state.formattedTimer})."
        )

        val newId = matchDao.insertMatch(matchEntity)
        if (state.playByPlay.isNotEmpty()) {
            val entities = state.playByPlay.reversed().map { ev ->
                MatchEventEntity(
                    matchId = newId,
                    setNumber = ev.setNumber,
                    elapsedSeconds = ev.elapsedSeconds,
                    teamSide = ev.teamSide.name,
                    eventType = ev.actionType.name,
                    description = ev.description,
                    scoreSnapshot = ev.scoreSnapshot
                )
            }
            matchDao.insertEvents(entities)
        }
        return newId
    }

    suspend fun deleteMatch(match: MatchEntity) = matchDao.deleteMatch(match)

    suspend fun addPlayer(player: PlayerEntity): Long = playerDao.insertPlayer(player)
    suspend fun deletePlayer(player: PlayerEntity) = playerDao.deletePlayer(player)

    suspend fun saveProfile(profile: UserProfileEntity) = profileDao.upsertProfile(profile)

    suspend fun recordWorkoutSession(
        routineId: Long,
        routineTitle: String,
        completedDurationSeconds: Int,
        exercisesCompleted: Int
    ): Long {
        val formatted = SimpleDateFormat("dd MMM · HH:mm", mxLocale).format(Date())
        return workoutDao.insertSession(
            WorkoutSessionEntity(
                routineId = routineId,
                routineTitle = routineTitle,
                completedDurationSeconds = completedDurationSeconds,
                exercisesCompleted = exercisesCompleted,
                completedAtFormatted = formatted
            )
        )
    }
}
