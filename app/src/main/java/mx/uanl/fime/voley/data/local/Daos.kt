package mx.uanl.fime.voley.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class RoutineWithExercises(
    @Embedded val routine: WorkoutRoutineEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "routineId"
    )
    val exercises: List<WorkoutExerciseEntity>
) {
    val orderedExercises: List<WorkoutExerciseEntity>
        get() = exercises.sortedBy { it.orderIndex }

    val totalWorkSeconds: Int
        get() = exercises.sumOf { it.durationSeconds }

    val totalEstimatedSeconds: Int
        get() = totalWorkSeconds + (exercises.size - 1).coerceAtLeast(0) * routine.defaultRestSeconds
}

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY createdAtMillis DESC, id ASC")
    fun observeAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT COUNT(*) FROM matches")
    suspend fun countMatches(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<MatchEventEntity>)

    @Query("SELECT * FROM match_events WHERE matchId = :matchId ORDER BY setNumber ASC, elapsedSeconds ASC, id ASC")
    fun observeEventsForMatch(matchId: Long): Flow<List<MatchEventEntity>>

    @Delete
    suspend fun deleteMatch(match: MatchEntity)
}

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY isStarter DESC, jerseyNumber ASC")
    fun observeAllPlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT COUNT(*) FROM players")
    suspend fun countPlayers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayer(player: PlayerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayers(players: List<PlayerEntity>)

    @Delete
    suspend fun deletePlayer(player: PlayerEntity)
}

@Dao
interface WorkoutDao {
    @Transaction
    @Query("SELECT * FROM workout_routines ORDER BY id ASC")
    fun observeRoutinesWithExercises(): Flow<List<RoutineWithExercises>>

    @Query("SELECT COUNT(*) FROM workout_routines")
    suspend fun countRoutines(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<WorkoutExerciseEntity>)

    @Query("SELECT * FROM workout_sessions ORDER BY completedAtMillis DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT COUNT(*) FROM user_profile")
    suspend fun countProfiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)
}
