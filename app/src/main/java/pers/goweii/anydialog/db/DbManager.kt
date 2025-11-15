package pers.goweii.anydialog.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import org.greenrobot.greendao.database.Database

class DbManager private constructor(context: Context) {

    companion object {
        private var instance: DbManager? = null

        fun init(context: Context) {
            if (instance == null) {
                synchronized(DbManager::class.java) {
                    if (instance == null) {
                        instance = DbManager(context.applicationContext)
                    }
                }
            }
        }

        fun get(): DbManager {
            return instance ?: throw IllegalStateException("DbManager not initialized")
        }
    }

    // GreenDAO相关代码暂时注释，待Dao类生成后恢复
    /*
private val daoMaster: DaoMaster
private val daoSession: DaoSession

init {
    val helper = DaoMaster.DevOpenHelper(context, "gobang-db", null)
    val db: SQLiteDatabase = helper.writableDatabase
    daoMaster = DaoMaster(db)
    daoSession = daoMaster.newSession()
}

fun getDaoSession(): DaoSession {
    return daoSession
}
*/
}