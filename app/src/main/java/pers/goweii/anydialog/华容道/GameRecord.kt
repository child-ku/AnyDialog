package pers.goweii.anydialog.华容道

import androidx.room.Entity
import androidx.room.PrimaryKey

data class GameRecord(
    var time: Long = 0,
    var moves: Int = 0,
    var timestamp: Long = 0,
    var isWin: Boolean = false
)

@Entity(tableName = "game_record")
class GameRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val time: Long,
    val moves: Int,
    val timestamp: Long,
    val isWin: Boolean
) {
    fun toGameRecord(): GameRecord {
        return GameRecord(time, moves, timestamp, isWin)
    }
}