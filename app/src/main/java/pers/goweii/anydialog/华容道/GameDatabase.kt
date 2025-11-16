package pers.goweii.anydialog.华容道

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context

@Database(entities = [GameRecordEntity::class], version = 1, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {

    abstract fun recordDao(): RecordDao

    companion object {
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            if (INSTANCE == null) {
                synchronized(GameDatabase::class.java) {
                    if (INSTANCE == null) {
                        INSTANCE = Room.databaseBuilder(
                            context.applicationContext,
                            GameDatabase::class.java,
                            "game_record.db"
                        ).build()
                    }
                }
            }
            return INSTANCE!!
        }
    }
}

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete

@Dao
interface RecordDao {

    @Insert
    suspend fun insert(record: GameRecordEntity)

    @Query("SELECT * FROM game_record ORDER BY timestamp DESC")
    suspend fun getAllRecords(): List<GameRecordEntity>

    @Query("DELETE FROM game_record WHERE id = :id")
    suspend fun deleteRecord(id: Long)

    @Query("DELETE FROM game_record")
    suspend fun deleteAllRecords()
}
