package pers.goweii.sudoku.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.greenrobot.greendao.AbstractDaoMaster;
import org.greenrobot.greendao.AbstractDaoSession;
import org.greenrobot.greendao.database.Database;
import org.greenrobot.greendao.database.DatabaseOpenHelper;
import org.greenrobot.greendao.database.StandardDatabase;
import org.greenrobot.greendao.identityscope.IdentityScopeType;

import pers.goweii.sudoku.model.GameRecord;
import pers.goweii.sudoku.model.GameRecordDao;

public class DaoManager {
    private static final String DB_NAME = "sudoku_game.db";
    private static volatile DaoManager instance;
    private DaoMaster.DevOpenHelper helper;
    private DaoSession daoSession;
    private Context context;

    private DaoManager(Context context) {
        this.context = context.getApplicationContext();
        helper = new DaoMaster.DevOpenHelper(this.context, DB_NAME);
    }

    public static DaoManager getInstance(Context context) {
        if (instance == null) {
            synchronized (DaoManager.class) {
                if (instance == null) {
                    instance = new DaoManager(context);
                }
            }
        }
        return instance;
    }

    public void initDatabase() {
        // 初始化数据库
        getWritableDatabase();
        getDaoSession();
    }

    public SQLiteDatabase getReadableDatabase() {
        if (helper == null) {
            helper = new DaoMaster.DevOpenHelper(context, DB_NAME);
        }
        return helper.getReadableDatabase();
    }

    public SQLiteDatabase getWritableDatabase() {
        if (helper == null) {
            helper = new DaoMaster.DevOpenHelper(context, DB_NAME);
        }
        return helper.getWritableDatabase();
    }

    public DaoSession getDaoSession() {
        if (daoSession == null) {
            if (helper == null) {
                getWritableDatabase();
            }
            daoSession = new DaoMaster(getWritableDatabase()).newSession();
        }
        return daoSession;
    }

    public GameRecordDao getGameRecordDao() {
        return getDaoSession().getGameRecordDao();
    }

    public void closeDatabase() {
        if (helper != null) {
            helper.close();
        }
        if (daoSession != null) {
            daoSession.clear();
        }
    }
}
