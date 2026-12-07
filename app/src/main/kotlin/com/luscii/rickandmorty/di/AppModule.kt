package com.luscii.rickandmorty.di

import com.luscii.rickandmorty.characters.charactersModule
import com.luscii.rickandmorty.data.di.dataModule
import com.luscii.rickandmorty.episodes.episodesModule
import com.luscii.rickandmorty.refresh.refreshModule
import java.time.Clock
import org.koin.dsl.module

val appModule = module {
    includes(dataModule, episodesModule, charactersModule, refreshModule)
    single<Clock> { Clock.systemUTC() }
}
