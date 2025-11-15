package pers.goweii.anydialog

import android.app.Application
import pers.goweii.anydialog.db.DbManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        DbManager.init(this)
    }
}