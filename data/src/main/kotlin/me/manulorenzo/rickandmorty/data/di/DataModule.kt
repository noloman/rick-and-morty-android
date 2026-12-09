package me.manulorenzo.rickandmorty.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import java.time.Clock
import me.manulorenzo.rickandmorty.data.database.RickAndMortyDatabase
import me.manulorenzo.rickandmorty.data.export.CsvCharacterExporter
import me.manulorenzo.rickandmorty.data.repository.CharacterRepositoryImpl
import me.manulorenzo.rickandmorty.data.repository.EpisodeRepositoryImpl
import me.manulorenzo.rickandmorty.domain.export.CharacterExporter
import me.manulorenzo.rickandmorty.domain.repository.CharacterRepository
import me.manulorenzo.rickandmorty.domain.repository.EpisodeRepository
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
