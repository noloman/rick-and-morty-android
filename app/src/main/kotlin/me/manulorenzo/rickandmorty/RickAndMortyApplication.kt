package me.manulorenzo.rickandmorty

import android.app.Application
import me.manulorenzo.rickandmorty.di.appModule
import me.manulorenzo.rickandmorty.refresh.RefreshEpisodesWorker
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin

class RickAndMortyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            if (BuildConfig.DEBUG) androidLogger()
            androidContext(this@RickAndMortyApplication)
            workManagerFactory()
            modules(appModule)
        }
        RefreshEpisodesWorker.schedule(this)
    }
}
