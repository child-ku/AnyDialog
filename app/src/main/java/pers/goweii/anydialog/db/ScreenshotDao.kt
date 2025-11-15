package pers.goweii.anydialog.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

class ScreenshotDao(context: Context) {
    private val dbHelper = ScreenshotDatabaseHelper(context)

    fun insertRecord(timestamp: Long, imagePath: String): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(ScreenshotDatabaseHelper.COLUMN_TIMESTAMP, timestamp)
            put(ScreenshotDatabaseHelper.COLUMN_IMAGE_PATH, imagePath)
        }
        val id = db.insert(ScreenshotDatabaseHelper.TABLE_NAME, null, values)
        db.close()
        return id
    }

    fun getAllRecords(): List<ScreenshotRecord> {
        val records = mutableListOf<ScreenshotRecord>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            ScreenshotDatabaseHelper.TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            "${ScreenshotDatabaseHelper.COLUMN_TIMESTAMP} DESC"
        )
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(ScreenshotDatabaseHelper.COLUMN_ID))
                val timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(ScreenshotDatabaseHelper.COLUMN_TIMESTAMP))
                val imagePath = cursor.getString(cursor.getColumnIndexOrThrow(ScreenshotDatabaseHelper.COLUMN_IMAGE_PATH))
                records.add(ScreenshotRecord(id, timestamp, imagePath))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return records
    }

    fun deleteRecord(id: Long): Int {
        val db = dbHelper.writableDatabase
        val deletedRows = db.delete(
            ScreenshotDatabaseHelper.TABLE_NAME,
            "${ScreenshotDatabaseHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return deletedRows
    }
}