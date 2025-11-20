package com.rut.mobile.lordoftherings

import android.app.Application
import com.rut.mobile.lordoftherings.di.AppModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class LordOfTheRingsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.NONE)
            androidContext(this@LordOfTheRingsApp)
            modules(AppModules.all)
        }
    }
}
