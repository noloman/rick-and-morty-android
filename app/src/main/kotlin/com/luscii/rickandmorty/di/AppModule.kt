package com.luscii.rickandmorty.di

import com.luscii.rickandmorty.characters.charactersModule
import com.luscii.rickandmorty.data.di.dataModule
import com.luscii.rickandmorty.episodes.episodesModule
import org.koin.dsl.module

val appModule = module {
    includes(dataModule, episodesModule, charactersModule)
}
