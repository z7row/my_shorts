package com.example

import android.app.Application
import com.example.data.db.ReelzyDatabase
import com.example.data.media.DeviceVideoScanner
import com.example.data.repository.ReelzyRepository

class AppContainer(application: Application) {
    private val database: ReelzyDatabase = ReelzyDatabase.getInstance(application)
    val videoScanner: DeviceVideoScanner = DeviceVideoScanner(application)
    val repository: ReelzyRepository = ReelzyRepository(
        context = application,
        dao = database.reelzyDao(),
        scanner = videoScanner,
    )
}

class ReelzyApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
