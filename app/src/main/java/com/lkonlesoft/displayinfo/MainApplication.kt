package com.lkonlesoft.displayinfo

import android.app.Application
import android.content.Context
import com.lkonlesoft.displayinfo.di.appModule
import com.lkonlesoft.displayinfo.widget.WidgetUpdateWorker
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.Koin
import org.koin.core.context.GlobalContext
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.logger.Level

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ensureStarted(this)
        try {
            WidgetUpdateWorker.enqueueWork(this@MainApplication)
        }
        catch (_: Exception){ }
    }

    companion object {
        fun ensureStarted(context: Context): Koin {
            GlobalContext.getOrNull()?.let { return it }
            return synchronized(this) {
                GlobalContext.getOrNull() ?: startKoin {
                    androidLogger(Level.ERROR)
                    androidContext(context.applicationContext)
                    modules(appModule)
                }.koin
            }
        }
    }
}