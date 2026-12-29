package com.airenissay.gesture

import android.app.Application
import com.airenissay.gesture.data.local.datastore.SettingsDataStore
import com.airenissay.gesture.data.local.db.AirEnissayDatabase
import com.airenissay.gesture.data.repository.AirEnissayRepository
import com.airenissay.gesture.domain.gesture.GestureConflictDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    private val database = AirEnissayDatabase.getInstance(application)
    private val settingsDataStore = SettingsDataStore(application)
    val repository = AirEnissayRepository(database.airEnissayDao(), settingsDataStore)
    val conflictDetector = GestureConflictDetector()
}

class AirEnissayApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.repository.ensureSeeded()
        }
    }
}
