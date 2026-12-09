package me.manulorenzo.rickandmorty.di

import me.manulorenzo.rickandmorty.characters.charactersModule
import me.manulorenzo.rickandmorty.data.di.dataModule
import me.manulorenzo.rickandmorty.episodes.episodesModule
import me.manulorenzo.rickandmorty.refresh.refreshModule
import org.koin.dsl.module

val appModule = module {
    includes(dataModule, episodesModule, charactersModule, refreshModule)
}
