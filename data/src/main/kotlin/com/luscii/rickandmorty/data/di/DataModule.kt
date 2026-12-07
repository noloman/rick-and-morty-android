package com.luscii.rickandmorty.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.luscii.rickandmorty.data.database.RickAndMortyDatabase
import com.luscii.rickandmorty.data.export.CsvCharacterExporter
import com.luscii.rickandmorty.data.repository.CharacterRepositoryImpl
import com.luscii.rickandmorty.data.repository.EpisodeRepositoryImpl
import com.luscii.rickandmorty.domain.export.CharacterExporter
import com.luscii.rickandmorty.domain.repository.CharacterRepository
import com.luscii.rickandmorty.domain.repository.EpisodeRepository
import java.time.Clock
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    includes(networkModule)

    single {
        // The database only caches what the API returns, so it can be rebuilt after a schema change.
        Room.databaseBuilder(
            androidContext(),
            RickAndMortyDatabase::class.java,
            "rick_and_morty.db",
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<RickAndMortyDatabase>().episodeDao() }
    single { get<RickAndMortyDatabase>().characterDao() }
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { androidContext().preferencesDataStoreFile("refresh") },
        )
    }
    // One clock for the app: the repository stores refresh times with it and the episode list reads them with it.
    single<Clock> { Clock.systemUTC() }
    single<EpisodeRepository> { EpisodeRepositoryImpl(get(), get(), get(), get()) }
    single<CharacterRepository> { CharacterRepositoryImpl(get(), get()) }
    single<CharacterExporter> { CsvCharacterExporter(androidContext()) }
}
