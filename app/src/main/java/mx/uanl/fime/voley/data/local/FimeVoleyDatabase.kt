package mx.uanl.fime.voley.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MatchEntity::class,
        MatchEventEntity::class,
        PlayerEntity::class,
        WorkoutRoutineEntity::class,
        WorkoutExerciseEntity::class,
        WorkoutSessionEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FimeVoleyDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
    abstract fun playerDao(): PlayerDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        const val DB_NAME = "fime_voley.db"

        @Volatile
        private var INSTANCE: FimeVoleyDatabase? = null

        fun getInstance(context: Context): FimeVoleyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FimeVoleyDatabase::class.java,
                    DB_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
