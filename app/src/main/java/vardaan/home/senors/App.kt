package vardaan.home.senors

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import vardaan.home.senors.data.repo.Repository

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        Repository.init(CoroutineScope(SupervisorJob() + Dispatchers.IO))
    }
}