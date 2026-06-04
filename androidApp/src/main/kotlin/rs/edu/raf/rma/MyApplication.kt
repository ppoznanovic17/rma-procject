package rs.edu.raf.rma

import android.app.Application
import org.koin.android.ext.koin.androidContext
import rs.edu.raf.rma.di.initKoin

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContextHolder.init(applicationContext)
        initKoin {
            androidContext(this@MyApplication)
        }
    }
}
