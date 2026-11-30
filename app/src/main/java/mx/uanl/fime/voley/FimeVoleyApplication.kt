package mx.uanl.fime.voley

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import mx.uanl.fime.voley.data.local.FimeVoleyDatabase
import mx.uanl.fime.voley.data.repository.VoleyRepository

class FimeVoleyApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: FimeVoleyDatabase by lazy { FimeVoleyDatabase.getInstance(this) }
    val repository: VoleyRepository by lazy { VoleyRepository(database) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
