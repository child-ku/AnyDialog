package com.goweii.linkgame.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.goweii.linkgame.dao.DaoMaster;
import com.goweii.linkgame.dao.DaoSession;
import com.goweii.linkgame.entity.GameRecord;
import com.goweii.linkgame.entity.GameRecordDao;

import java.util.List;

public class DBManager {
    private static final String DB_NAME = "link_game.db";
    private static DBManager instance;
    private DaoSession daoSession;

    private DBManager(Context context) {
        DaoMaster.DevOpenHelper helper = new DaoMaster.DevOpenHelper(context, DB_NAME);
        SQLiteDatabase db = helper.getWritableDatabase();
        DaoMaster daoMaster = new DaoMaster(db);
        daoSession = daoMaster.newSession();
    }

    public static synchronized DBManager getInstance(Context context) {
        if (instance == null) {
            instance = new DBManager(context.getApplicationContext());
        }
        return instance;
    }

    public List<GameRecord> getAllGameRecords() {
        return daoSession.getGameRecordDao().queryBuilder()
                .orderDesc(GameRecordDao.Properties.EndTime)
                .list();
    }

    public long insertGameRecord(GameRecord record) {
        return daoSession.getGameRecordDao().insert(record);
    }

    public void deleteGameRecord(GameRecord record) {
        daoSession.getGameRecordDao().delete(record);
    }

    public void deleteAllGameRecords() {
        daoSession.getGameRecordDao().deleteAll();
    }
}