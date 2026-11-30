package mx.uanl.fime.voley.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opponentCode: String,
    val opponentName: String,
    val opponentMascot: String,
    val opponentColorHex: Long,
    val matchDate: String,
    val matchTime: String,
    val venue: String,
    val tournamentPhase: String,
    val fimeSets: Int,
    val opponentSets: Int,
    val setScores: String,
    val durationSeconds: Int,
    val fimePossessionPct: Int,
    val opponentPossessionPct: Int,
    val fimeAces: Int,
    val opponentAces: Int,
    val fimeKills: Int,
    val opponentKills: Int,
    val fimeBlocks: Int,
    val opponentBlocks: Int,
    val fimeDigs: Int,
    val opponentDigs: Int,
    val fimeErrors: Int,
    val opponentErrors: Int,
    val fimeAttackEffPct: Int,
    val opponentAttackEffPct: Int,
    val mvpName: String,
    val isOfficialSchedule: Boolean = false,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val isWin: Boolean get() = fimeSets > opponentSets
    val formattedDuration: String
        get() {
            val h = durationSeconds / 3600
            val m = (durationSeconds % 3600) / 60
            val s = durationSeconds % 60
            return if (h > 0) "%dh %02dm".format(h, m) else "%02d:%02d".format(m, s)
        }
}

@Entity(
    tableName = "match_events",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId")]
)
data class MatchEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val setNumber: Int,
    val elapsedSeconds: Int,
    val teamSide: String,
    val eventType: String,
    val description: String,
    val scoreSnapshot: String
)

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val jerseyNumber: Int,
    val position: String,
    val career: String,
    val matricula: String,
    val heightCm: Int,
    val verticalJumpCm: Int,
    val isStarter: Boolean = true,
    val pointsTotal: Int = 0,
    val acesTotal: Int = 0,
    val blocksTotal: Int = 0
)

@Entity(tableName = "workout_routines")
data class WorkoutRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val difficulty: String,
    val description: String,
    val defaultRestSeconds: Int,
    val estimatedCalories: Int,
    val accentColorHex: Long
)

@Entity(
    tableName = "workout_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutRoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("routineId")]
)
data class WorkoutExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val orderIndex: Int,
    val name: String,
    val durationSeconds: Int,
    val instruction: String,
    val focusArea: String
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val routineTitle: String,
    val completedDurationSeconds: Int,
    val exercisesCompleted: Int,
    val completedAtFormatted: String,
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val matricula: String,
    val career: String,
    val role: String,
    val position: String,
    val jerseyNumber: Int,
    val heightCm: Int,
    val verticalReachCm: Int,
    val bio: String,
    val preferredRestSeconds: Int = 15
)
