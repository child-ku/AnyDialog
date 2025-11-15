package pers.goweii.tetris.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import pers.goweii.tetris.model.GameRecord

class GameRecordDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "tetris_records.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "game_records"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TIME = "time"
        private const val COLUMN_SCORE = "score"
        private const val COLUMN_LEVEL = "level"
        private const val COLUMN_LINES = "lines"
        private const val COLUMN_DATA = "data"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_NAME (" +
            "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "$COLUMN_TIME INTEGER, " +
            "$COLUMN_SCORE INTEGER, " +
            "$COLUMN_LEVEL INTEGER, " +
            "$COLUMN_LINES INTEGER, " +
            "$COLUMN_DATA TEXT)"
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertRecord(record: GameRecord): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TIME, record.time)
            put(COLUMN_SCORE, record.score)
            put(COLUMN_LEVEL, record.level)
            put(COLUMN_LINES, record.lines)
            put(COLUMN_DATA, record.data)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    fun getAllRecords(): List<GameRecord> {
        val records = mutableListOf<GameRecord>()
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_NAME ORDER BY $COLUMN_TIME DESC"
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                val record = GameRecord(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    time = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIME)),
                    score = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SCORE)),
                    level = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LEVEL)),
                    lines = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LINES)),
                    data = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATA))
                )
                records.add(record)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return records
    }

    fun deleteRecord(id: Long): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_NAME, "$COLUMN_ID=?", arrayOf(id.toString()))
    }
}