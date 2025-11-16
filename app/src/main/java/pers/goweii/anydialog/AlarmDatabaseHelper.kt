package pers.goweii.anydialog

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AlarmDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "alarm.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_NAME = "alarms"
        const val COLUMN_ID = "id"
        const val COLUMN_HOUR = "hour"
        const val COLUMN_MINUTE = "minute"
        const val COLUMN_ENABLED = "enabled"
        const val COLUMN_LABEL = "label"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_NAME (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_HOUR INTEGER NOT NULL," +
                "$COLUMN_MINUTE INTEGER NOT NULL," +
                "$COLUMN_ENABLED INTEGER NOT NULL," +
                "$COLUMN_LABEL TEXT)"
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }
}
