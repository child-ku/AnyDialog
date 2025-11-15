package pers.goweii.anydialog.db

import android.content.Context
import org.greenrobot.greendao.database.Database
import pers.goweii.anydialog.db.dao.DaoMaster
import pers.goweii.anydialog.db.dao.DaoSession

class DBManager private constructor() {
    private var mDaoSession: DaoSession? = null

    companion object {
        private var instance: DBManager? = null
            get() {
                if (field == null) {
                    synchronized(DBManager::class.java) {
                        if (field == null) {
                            field = DBManager()
                        }
                    }
                }
                return field
            }

        fun init(context: Context) {
            instance?.initDB(context)
        }

        fun getDaoSession(): DaoSession? {
            return instance?.mDaoSession
        }
    }

    private fun initDB(context: Context) {
        val devOpenHelper = DaoMaster.DevOpenHelper(context, "chess_game.db")
        val db: Database = devOpenHelper.writableDb
        mDaoSession = DaoMaster(db).newSession()
    }
}
