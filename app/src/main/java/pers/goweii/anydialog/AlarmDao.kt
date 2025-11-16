package pers.goweii.anydialog

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

class AlarmDao(context: Context) {
    private val dbHelper: AlarmDatabaseHelper = AlarmDatabaseHelper(context)

    fun getAllAlarms(): List<Alarm> {
        val alarms = mutableListOf<Alarm>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            AlarmDatabaseHelper.TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            "${AlarmDatabaseHelper.COLUMN_HOUR}, ${AlarmDatabaseHelper.COLUMN_MINUTE}"
        )
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndex(AlarmDatabaseHelper.COLUMN_ID))
            val hour = cursor.getInt(cursor.getColumnIndex(AlarmDatabaseHelper.COLUMN_HOUR))
            val minute = cursor.getInt(cursor.getColumnIndex(AlarmDatabaseHelper.COLUMN_MINUTE))
            val enabled = cursor.getInt(cursor.getColumnIndex(AlarmDatabaseHelper.COLUMN_ENABLED)) == 1
            val label = cursor.getString(cursor.getColumnIndex(AlarmDatabaseHelper.COLUMN_LABEL))
            alarms.add(Alarm(id, hour, minute, enabled, label))
        }
        cursor.close()
        db.close()
        return alarms
    }

    fun insertAlarm(alarm: Alarm): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(AlarmDatabaseHelper.COLUMN_HOUR, alarm.hour)
            put(AlarmDatabaseHelper.COLUMN_MINUTE, alarm.minute)
            put(AlarmDatabaseHelper.COLUMN_ENABLED, if (alarm.isEnabled) 1 else 0)
            put(AlarmDatabaseHelper.COLUMN_LABEL, alarm.label)
        }
        val id = db.insert(AlarmDatabaseHelper.TABLE_NAME, null, values)
        db.close()
        return id
    }

    fun updateAlarm(alarm: Alarm): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(AlarmDatabaseHelper.COLUMN_HOUR, alarm.hour)
            put(AlarmDatabaseHelper.COLUMN_MINUTE, alarm.minute)
            put(AlarmDatabaseHelper.COLUMN_ENABLED, if (alarm.isEnabled) 1 else 0)
            put(AlarmDatabaseHelper.COLUMN_LABEL, alarm.label)
        }
        val rowsAffected = db.update(
            AlarmDatabaseHelper.TABLE_NAME,
            values,
            "${AlarmDatabaseHelper.COLUMN_ID} = ?",
            arrayOf(alarm.id.toString())
        )
        db.close()
        return rowsAffected
    }

    fun deleteAlarm(alarmId: Int): Int {
        val db = dbHelper.writableDatabase
        val rowsAffected = db.delete(
            AlarmDatabaseHelper.TABLE_NAME,
            "${AlarmDatabaseHelper.COLUMN_ID} = ?",
            arrayOf(alarmId.toString())
        )
        db.close()
        return rowsAffected
    }
}
